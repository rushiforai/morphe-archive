package app.aqua.patches.locket

import app.aqua.patches.shared.Constants.COMPATIBILITY_LOCKET
import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.addInstruction
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.instructions
import app.morphe.patcher.extensions.InstructionExtensions.replaceInstruction
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.document
import app.morphe.patcher.patch.patch
import app.morphe.patcher.patch.resourceFile
import app.morphe.patcher.util.matchSingle
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod
import com.android.tools.smali.dexlib2.Opcode
import org.w3c.dom.Element
import com.android.tools.smali.dexlib2.builder.instruction.BuilderInstruction11x
import com.android.tools.smali.dexlib2.builder.instruction.BuilderInstruction3rc
import com.android.tools.smali.dexlib2.iface.instruction.FiveRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.NarrowLiteralInstruction
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.instruction.WideLiteralInstruction
import com.android.tools.smali.dexlib2.immutable.reference.ImmutableMethodReference

private object LocketCropResultFingerprint : Fingerprint(
    definingClass = "Lcom/canhub/cropper/CropImageActivity;",
    name = "v",
    parameters = listOf("Landroid/net/Uri;", "Ljava/lang/Exception;", "I"),
    returnType = "V",
)

private val OVERLAY_FRAME_FILES = listOf(
    // Locket.vn & Viral Cute 1-Slot Frames
    "locket_gold_1.webp",
    "locket_news.webp",
    "dom_dom.webp",
    "hello_kitty_1.webp",
    "sweet_cute_1.webp",
    "seal_cute.webp",
    "polaroid_lidi.webp",
    "loopy_1.webp",
    "my_melody_1.webp",
    "cinnamoroll_1.webp",
    // iOS & Viral Trend Frames
    "ios_camera.webp",
    "macos_y2k.webp",
    "fuji_cam_ui.webp",
    "staff_id.webp",
    "love_receipt.webp",
    "cd_player.webp",
    "ig_post.webp",
    "doodle_cute.webp",
    "haru_film.webp",
    "love_letter.webp",
    "vhs_tape.webp",
    "ghibli_sky.webp",
    // Idol & Photoism
    "idol_heart.webp",
    "idol_peace.webp",
    "idol_photocard.webp",
    "idol_concert.webp",
    "idol_fansign.webp",
    "couple_polaroid.webp",
    // Mascots & Cute
    "capybara_chill.webp",
    "bunny_kuromi.webp",
    "cloud_puppy.webp",
    "cat_plushie.webp",
    // Aesthetic & Magazine
    "vogue_mag.webp",
    "camcorder_rec.webp",
    "coquette_bow.webp",
    "y2k_wings.webp",
    "manga_panel.webp",
    "cherry_picnic.webp",
    "matcha_cafe.webp",
    "sparkle_gold.webp",
)

private val RECORDING_DURATION_REFERENCE = ImmutableMethodReference(
    LOCKET_RECORD_VIDEO,
    "effectiveRecordingDurationMs",
    listOf("J"),
    "J",
)

private fun MutableMethod.applyExtraRecordingDuration(register: Int) {
    val mutableImpl = implementation
        ?: throw PatchException("Recording duration site has no mutable implementation.")
    val body = instructions.toList()
    val superCallIndex = body.indices.firstOrNull { index ->
        (body[index] as? ReferenceInstruction)?.reference?.toString()
            ?.contains("-><init>(") == true
    } ?: throw PatchException("Could not locate super constructor call.")

    mutableImpl.addInstruction(
        superCallIndex + 1,
        BuilderInstruction11x(Opcode.MOVE_RESULT_WIDE, register),
    )
    mutableImpl.addInstruction(
        superCallIndex + 1,
        BuilderInstruction3rc(
            Opcode.INVOKE_STATIC_RANGE,
            register,
            2,
            RECORDING_DURATION_REFERENCE,
        ),
    )
}

@Suppress("unused")
val locketCameraProPatch = patch(
    name = "Camera Pro, Film Filters & Photobooth",
    description = "Unlocks 60s video recording, high-quality captures, silent shutter, no-crop photo fit, " +
        "GLES2 live Film & Lens filters, and iOS-style viewfinder Photobooth.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_LOCKET)
    dependsOn(locketSettingsCorePatch)
    extendWith("extensions/extension.mpe")

    execute {
        registerLocketSetting("cameraPatchRegistered")
        registerLocketSetting("photoboothPatchRegistered")

        // 1. Adjust resolved CameraX settings (silent shutter, bitrate)
        run {
            val method = LocketCameraSettingsResolveFingerprint.matchSingle().method
            val insns = method.implementation?.instructions?.toList()
                ?: throw PatchException("Camera settings resolver has no body.")
            val returns = mutableListOf<Pair<Int, Int>>()
            for (index in insns.indices) {
                if (insns[index].opcode != Opcode.RETURN_OBJECT) continue
                val ctorNearby = (index - 1 downTo maxOf(0, index - 3)).any { c ->
                    (insns[c] as? ReferenceInstruction)?.reference?.toString()
                        ?.contains("Lva4;-><init>") == true
                }
                if (ctorNearby) {
                    returns += index to (insns[index] as OneRegisterInstruction).registerA
                }
            }
            if (returns.isEmpty()) {
                throw PatchException("Could not locate camera settings return site.")
            }
            for ((index, reg) in returns.sortedByDescending { it.first }) {
                method.addInstruction(
                    index,
                    """
                        invoke-static/range {v$reg .. v$reg}, $LOCKET_CAMERA_SETTINGS->adjust(Ljava/lang/Object;)Ljava/lang/Object;
                        move-result-object v$reg
                    """.trimIndent(),
                )
            }
        }

        // 2. Enable video gates & extend video recording duration up to 60s
        LocketFeatureGatesFingerprint.matchSingle().method.apply {
            val retIdx = implementation?.instructions?.indexOfLast {
                it.opcode == Opcode.RETURN_OBJECT
            } ?: -1
            if (retIdx < 0) throw PatchException("Feature-gates builder has no object return.")
            val reg = (implementation!!.instructions[retIdx] as OneRegisterInstruction).registerA
            addInstruction(
                retIdx,
                """
                    invoke-static/range {v$reg .. v$reg}, $LOCKET_RECORD_VIDEO->enableVideoGates(Ljava/lang/Object;)Ljava/lang/Object;
                    move-result-object v$reg
                """.trimIndent(),
            )
        }

        val captureStateInit = LocketCaptureStateInitFingerprint.matchSingle().method
        val captureRegs = captureStateInit.implementation?.registerCount
            ?: throw PatchException("CaptureState constructor has no body.")
        val captureWidths = captureStateInit.parameters.map {
            if (it.type == "J" || it.type == "D") 2 else 1
        }
        val durationReg = captureRegs - captureWidths.sum() - 1 +
            captureWidths.subList(0, captureWidths.lastIndex - 1).sum() + 1
        captureStateInit.applyExtraRecordingDuration(durationReg)

        var patchedBounds = 0
        for (match in LocketRecordingDurationCheckFingerprint.matchAll()) {
            val method = match.method
            val body = method.instructions.toList()
            val setsDuration = body.any { insn ->
                (insn as? ReferenceInstruction)?.reference?.toString()
                    ?.contains("Ldd5;->c1(J)V") == true
            }
            if (!setsDuration) continue
            for (index in body.indices.reversed()) {
                val insn = body[index]
                val literal = when (insn) {
                    is NarrowLiteralInstruction -> insn.narrowLiteral.toLong()
                    is WideLiteralInstruction -> insn.wideLiteral
                    else -> null
                }
                if (literal == 10001L) {
                    val reg = (insn as OneRegisterInstruction).registerA
                    method.replaceInstruction(index, "const-wide v$reg, 0xea61")
                    patchedBounds++
                }
            }
        }
        if (patchedBounds == 0) {
            throw PatchException("Could not locate recording duration validation.")
        }

        val triggerMethod = LocketCaptureTriggerDurationCheckFingerprint.matchSingle().method
        val triggerBody = triggerMethod.instructions.toList()
        var patchedTrigger = false
        for (index in triggerBody.indices.reversed()) {
            val insn = triggerBody[index]
            val literal = when (insn) {
                is NarrowLiteralInstruction -> insn.narrowLiteral.toLong()
                is WideLiteralInstruction -> insn.wideLiteral
                else -> null
            }
            if (literal == 10001L) {
                val reg = (insn as OneRegisterInstruction).registerA
                triggerMethod.replaceInstruction(index, "const-wide v$reg, 0xea61")
                patchedTrigger = true
            }
        }
        if (!patchedTrigger) {
            throw PatchException("Could not locate capture trigger duration validation.")
        }

        val goldAccessInit = LocketGoldAccessInitFingerprint.matchSingle().method
        val paramRegs = goldAccessInit.implementation?.registerCount
            ?: throw PatchException("GoldAccess constructor has no body.")
        val goldWidths = goldAccessInit.parameters.map {
            if (it.type == "J" || it.type == "D") 2 else 1
        }
        val standardReg = paramRegs - goldWidths.sum() - 1 +
            goldWidths.subList(0, 4).sum() + 1
        val goldReg = standardReg + goldWidths[4]
        goldAccessInit.applyExtraRecordingDuration(standardReg)
        goldAccessInit.applyExtraRecordingDuration(goldReg)

        LocketGoldAccessFingerprint.matchSingle().method.apply {
            val retIdx = implementation?.instructions?.indexOfLast {
                it.opcode == Opcode.RETURN_OBJECT
            } ?: -1
            if (retIdx < 0) throw PatchException("GoldAccess builder has no object return.")
            val reg = (implementation!!.instructions[retIdx] as OneRegisterInstruction).registerA
            addInstruction(
                retIdx,
                """
                    invoke-static/range {v$reg .. v$reg}, $LOCKET_RECORD_VIDEO->extendDurations(Ljava/lang/Object;)Ljava/lang/Object;
                    move-result-object v$reg
                """.trimIndent(),
            )
        }

        // 3. Apply Film Style to captured upload & draft bitmaps
        gradeScaledBitmapResult(LocketUploadBitmapWriteFingerprint.matchSingle().method, "upload writer")
        gradeScaledBitmapResult(LocketDraftMediaWriteFingerprint.matchSingle().method, "draft media writer")

        // 4. Wrap CameraX PreviewView surface provider for GLES2 live preview
        run {
            val method = LocketPreviewProviderFetchFingerprint.matchSingle().method
            val body = method.instructions.toList()
            val fetchIdx = body.indices.firstOrNull { index ->
                (body[index] as? ReferenceInstruction)?.reference?.toString()
                    ?.contains("getSurfaceProvider") == true
            } ?: throw PatchException("Could not locate preview provider fetch.")
            val moveIdx = (fetchIdx + 1..minOf(body.lastIndex, fetchIdx + 3))
                .firstOrNull { body[it].opcode == Opcode.MOVE_RESULT_OBJECT }
                ?: throw PatchException("Could not locate preview provider result.")
            val previewReg = (body[fetchIdx] as? FiveRegisterInstruction)?.registerC
                ?: throw PatchException("Could not locate PreviewView register.")
            val providerReg = (body[moveIdx] as OneRegisterInstruction).registerA
            method.addInstructions(
                moveIdx + 1,
                """
                    invoke-static {v$previewReg, v$providerReg}, $LOCKET_PREVIEW_WARP->wrapPreviewSurfaceProvider(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;
                    move-result-object v$providerReg
                """.trimIndent(),
            )
        }

        // 4.5. Register CameraX zoom controller (Lzz1) for quick 0.5x/1x/2x/3x/5x lens picker
        run {
            val registerCall = "$LOCKET_CAMERA_HUD->registerZoomController(Ljava/lang/Object;)V"
            val onZoomSetCall = "$LOCKET_CAMERA_HUD->onZoomRatioSet(Ljava/lang/Object;F)V"
            val initMethod = LocketZoomControllerInitFingerprint.matchSingle().method
            if (initMethod.instructions.none {
                    (it as? ReferenceInstruction)?.reference?.toString() == registerCall
                }
            ) {
                val retIndices = initMethod.instructions.withIndex()
                    .filter { it.value.opcode == Opcode.RETURN_VOID }
                    .map { it.index }
                if (retIndices.isEmpty()) {
                    throw PatchException("Zoom controller init has no RETURN_VOID.")
                }
                retIndices.asReversed().forEach { idx ->
                    initMethod.addInstruction(idx, "invoke-static/range {p0 .. p0}, $registerCall")
                }
            }

            val setZoomMethod = LocketCameraSetZoomRatioFingerprint.matchSingle().method
            if (setZoomMethod.instructions.none {
                    (it as? ReferenceInstruction)?.reference?.toString() == onZoomSetCall
                }
            ) {
                setZoomMethod.addInstruction(0, "invoke-static/range {p0 .. p1}, $onZoomSetCall")
            }
        }

        // 5. No-crop photo blur-fit on SquareCropActivity
        LocketCropResultFingerprint.matchSingle().method.addInstructions(
            0,
            """
                invoke-static {p0, p1}, $LOCKET_NO_CROP_PHOTO->replaceCropResult(Landroid/app/Activity;Landroid/net/Uri;)Landroid/net/Uri;
                move-result-object p1
            """.trimIndent(),
        )

        // 6. Declare RECORD_AUDIO in AndroidManifest.xml and guard audio recording so Video mode never fails
        document("AndroidManifest.xml").use { manifest ->
            val root = manifest.documentElement
            val nodes = root.getElementsByTagName("uses-permission")
            var hasAudio = false
            for (i in 0 until nodes.length) {
                val el = nodes.item(i) as? Element ?: continue
                if (el.getAttribute("android:name") == "android.permission.RECORD_AUDIO") {
                    hasAudio = true
                    break
                }
            }
            if (!hasAudio) {
                val perm = manifest.createElement("uses-permission")
                perm.setAttribute("android:name", "android.permission.RECORD_AUDIO")
                root.appendChild(perm)
            }
        }

        run {
            val startMethod = LocketPendingRecordingStartFingerprint.matchSingle().method
            val body = startMethod.instructions.toList()
            val newIdx = body.indexOfFirst { insn ->
                insn.opcode == Opcode.NEW_INSTANCE &&
                    (insn as? ReferenceInstruction)?.reference?.toString() == "Ld51;"
            }
            if (newIdx >= 0) {
                val setIdx = (newIdx until minOf(body.size, newIdx + 16)).firstOrNull { idx ->
                    body[idx].opcode == Opcode.INVOKE_VIRTUAL &&
                        (body[idx] as? ReferenceInstruction)?.reference?.toString() ==
                        "Ljava/util/concurrent/atomic/AtomicBoolean;->set(Z)V"
                }
                if (setIdx != null) {
                    val audioReg = (body[setIdx] as FiveRegisterInstruction).registerD
                    startMethod.addInstructions(
                        setIdx,
                        """
                            invoke-static {}, $LOCKET_RECORD_VIDEO->isAudioRecordingAllowed()Z
                            move-result v$audioReg
                        """.trimIndent(),
                    )
                }
            }
        }

        // 7. Bundle lightweight WebP live camera frame overlays into APK assets/aqua_frames/
        val classLoader = LocketCropResultFingerprint::class.java.classLoader
        for (fileName in OVERLAY_FRAME_FILES) {
            val stream = classLoader?.getResourceAsStream("locket/frames/$fileName")
                ?: throw PatchException("Missing bundled WebP frame resource: locket/frames/$fileName")
            val dest = resourceFile("assets/aqua_frames/$fileName", copy = false)
            dest.parentFile?.mkdirs()
            stream.use { input ->
                dest.outputStream().use { output ->
                    input.copyTo(output)
                }
            }
        }

        // Video recording audio is safely disabled when RECORD_AUDIO is not granted via
        // LocketPendingRecordingStartFingerprint above; do not prompt in MainActivity.onCreate()
        // because concurrent permission requests race with Locket's CAMERA permission & CameraX init.
    }
}

private fun gradeScaledBitmapResult(mutable: MutableMethod, writerName: String) {
    val body = mutable.instructions.toList()
    val scaleIdx = body.indices.firstOrNull { index ->
        (body[index] as? ReferenceInstruction)?.reference?.toString()
            ?.contains("Landroid/graphics/Bitmap;->createScaledBitmap") == true
    } ?: throw PatchException("Could not locate scaled-bitmap step in $writerName.")
    val moveIdx = (scaleIdx + 1..minOf(body.lastIndex, scaleIdx + 3))
        .firstOrNull { body[it].opcode == Opcode.MOVE_RESULT_OBJECT }
        ?: throw PatchException("Could not locate scaled-bitmap result in $writerName.")
    val reg = (body[moveIdx] as OneRegisterInstruction).registerA
    mutable.addInstructions(
        moveIdx + 1,
        """
            invoke-static {v$reg}, $LOCKET_FILM_STYLE->applyCurrent(Landroid/graphics/Bitmap;)Landroid/graphics/Bitmap;
            move-result-object v$reg
        """.trimIndent(),
    )
}
