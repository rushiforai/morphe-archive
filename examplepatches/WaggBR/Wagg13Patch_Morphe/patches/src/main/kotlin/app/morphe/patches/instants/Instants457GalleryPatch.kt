package app.morphe.patches.instants

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.bytecodePatch
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.RegisterRangeInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.reference.StringReference
import com.android.tools.smali.dexlib2.iface.reference.FieldReference
import com.android.tools.smali.dexlib2.iface.reference.MethodReference

private const val GALLERY_HELPER_457 =
    "Lapp/morphe/extension/instants/InstantsGalleryHelper;"
private const val QUICK_SNAP_CAMERA_VM_457 =
    "Lcom/instagram/quicksnap/camera/domain/QuickSnapCameraViewModel;"
private const val CAMERA_SCREEN_457 = "LX/0MRM;"
private const val NAVIGATOR_457 = "LX/0mi5;"

/** Root camera composable in 457; verified by its full descriptor and its call to A04. */
private object QuickSnapCameraScreen457Fingerprint : Fingerprint(
    definingClass = CAMERA_SCREEN_457,
    name = "A0H",
    returnType = "V",
    parameters = listOf(
        "LX/14az;",
        "LX/0DMg;",
        "Lcom/instagram/moonshot/ui/creation/viewmodel/MoonshotQuickSnapCameraPreferences;",
        "LX/0I8i;",
        "LX/0KQs;",
        "LX/0KQh;",
        "LX/0ces;",
        "LX/0FZD;",
        "Ljava/lang/Integer;",
        "Lkotlin/jvm/functions/Function0;",
        "Lkotlin/jvm/functions/Function0;",
        "Lkotlin/jvm/functions/Function1;",
        "Lkotlin/jvm/functions/Function1;",
        "Lkotlin/jvm/functions/Function1;",
        "LX/10AB;",
        "LX/0Ukl;",
        "F", "I", "I", "I", "I", "I", "J", "J",
        "Z", "Z", "Z", "Z", "Z", "Z", "Z", "Z",
    ),
    custom = { method, _ ->
        method.implementation?.instructions?.any { instruction ->
            val ref = (instruction as? ReferenceInstruction)?.reference as? MethodReference
            instruction.opcode == Opcode.INVOKE_STATIC_RANGE &&
                ref?.definingClass == CAMERA_SCREEN_457 &&
                ref.name == "A04" &&
                ref.parameterTypes.firstOrNull()?.toString() == "Landroid/graphics/Bitmap;"
        } == true
    },
)

/**
 * Still-image HQ pipeline. The exact call to QuickSnapStillRenderer.A01 is the point where the
 * camera's source Bitmap and the already-resolved native FilterModel meet. Replacing the first
 * renderer argument here makes gallery images follow the same filter/render path as camera shots.
 */
private object QuickSnapHqStillPipeline457Fingerprint : Fingerprint(
    definingClass = "Lcom/instagram/quicksnap/camera/hq/QuickSnapHqStillPipeline;",
    name = "A01",
    returnType = "Ljava/lang/Object;",
    parameters = listOf(
        "LX/0F0h;",
        "Lcom/instagram/quicksnap/camera/hq/QuickSnapHqStillPipeline;",
        "LX/07nn;",
        "J",
    ),
    custom = { method, _ ->
        val instructions = method.implementation?.instructions
        val hasFilterModelFactory = instructions?.any { instruction ->
            val ref = (instruction as? ReferenceInstruction)?.reference as? MethodReference
            ref?.definingClass == "LX/0VOZ;" &&
                ref.name == "A00" &&
                ref.parameterTypes.map { it.toString() } == listOf("LX/0O5s;", "F") &&
                ref.returnType == "Lcom/facebook/cameracore/litecamera/mediapipeline/iglu/filter/model/FilterModel;"
        }
        val hasNativeRenderer = instructions?.any { instruction ->
            val ref = (instruction as? ReferenceInstruction)?.reference as? MethodReference
            instruction.opcode == Opcode.INVOKE_VIRTUAL_RANGE &&
                ref?.definingClass == "Lcom/instagram/quicksnap/camera/hq/QuickSnapStillRenderer;" &&
                ref.name == "A01" &&
                ref.parameterTypes.map { it.toString() } == listOf(
                    "Landroid/graphics/Bitmap;",
                    "Lcom/facebook/cameracore/litecamera/mediapipeline/iglu/filter/model/FilterModel;",
                    "LX/07nn;",
                    "LX/10AB;",
                    "I",
                    "I",
                ) && ref.returnType == "Ljava/lang/Object;"
        }
        hasFilterModelFactory == true && hasNativeRenderer == true
    },
)

private const val HQ_GATE_LOG_457 = "stage=skipped reason=gate_disabled before_hal=true"

/**
 * The "before HAL" decision of the HQ still pipeline. When its experiment flag is off the app logs
 * "QuickSnapHqStill: stage=skipped reason=gate_disabled" and never reaches the native still
 * renderer, so a gallery photo would not get the camera's filter. Located by that log string.
 */
private object QuickSnapHqGate457Fingerprint : Fingerprint(
    name = "invoke",
    returnType = "Ljava/lang/Object;",
    strings = listOf(HQ_GATE_LOG_457),
)

/**
 * Camera view model entry for a captured photo (HQ result or plain camera frame). Used as a late
 * fallback when the HQ pipeline did not run.
 */
private object QuickSnapCapturedPhoto457Fingerprint : Fingerprint(
    definingClass = QUICK_SNAP_CAMERA_VM_457,
    name = "A0k",
    returnType = "Ljava/lang/Object;",
    custom = { method, _ ->
        method.parameterTypes.getOrNull(0)?.toString() == "Landroid/content/Context;" &&
            method.parameterTypes.getOrNull(1)?.toString() == "Landroid/graphics/Bitmap;"
    },
)

/**
 * Unified Home screen (LX/0Kl6.A00): its LX/0N3F parameter is the content on screen, CAMERA or
 * CONSUMPTION (friends' viewer). Reported so the overlay buttons only live on the camera.
 */
private object QuickSnapUnifiedScreen457Fingerprint : Fingerprint(
    definingClass = "LX/0Kl6;",
    name = "A00",
    returnType = "V",
    custom = { method, _ -> method.parameterTypes.getOrNull(3)?.toString() == "LX/0N3F;" },
)

/**
 * Applies the HQ alignment (LX/0Us1) to the render matrix: LX/0VOn.A01(Matrix, LX/0Us1, int, int).
 * Gallery photos get the identity transform instead.
 */
private object QuickSnapHqAlignMatrix457Fingerprint : Fingerprint(
    definingClass = "LX/0VOn;",
    name = "A01",
    returnType = "V",
    parameters = listOf("Landroid/graphics/Matrix;", "LX/0Us1;", "I", "I"),
)

/** Photos app writers of QuickSnapMediaSaver: bitmap/JPEG (A05) and video (A09). */
private object QuickSnapSavePhoto457Fingerprint : Fingerprint(
    definingClass = "Lcom/instagram/quicksnap/util/media/QuickSnapMediaSaver;",
    name = "A05",
    returnType = "Z",
    parameters = listOf("LX/03Sj;", "Lkotlin/jvm/functions/Function1;"),
)

private object QuickSnapSaveVideo457Fingerprint : Fingerprint(
    definingClass = "Lcom/instagram/quicksnap/util/media/QuickSnapMediaSaver;",
    name = "A09",
    returnType = "Z",
    parameters = listOf("Ljava/io/File;"),
)

/**
 * "Archive peek" builder: scales the captured bitmap into the small thumbnail that flies to the header
 * after posting and becomes the header's archive thumbnail.
 */
private object QuickSnapPeekThumbnail457Fingerprint : Fingerprint(
    definingClass = QUICK_SNAP_CAMERA_VM_457,
    name = "A08",
    returnType = "V",
    strings = listOf("Failed to build archive peek bitmap"),
)

/**
 * Encode stage of the HQ still pipeline ("stage=ready" log). With no filter selected the renderer is
 * not called at all and the camera's still goes straight to the JPEG encoder, so the gallery photo
 * must also be substituted here.
 */
private object QuickSnapHqEncode457Fingerprint : Fingerprint(
    definingClass = "Lcom/instagram/quicksnap/camera/hq/QuickSnapHqStillPipeline;",
    returnType = "Ljava/lang/Object;",
    strings = listOf("stage=ready token="),
)

/** Exact coroutine constructor receiving the completed video recording and its dimensions. */
private object VideoRecorded457Fingerprint : Fingerprint(
    definingClass = "Lcom/instagram/quicksnap/camera/domain/QuickSnapCameraViewModel\$onVideoRecorded\$2;",
    name = "<init>",
    returnType = "V",
    parameters = listOf(
        "Landroid/content/Context;",
        "LX/03vh;",
        "LX/0G31;",
        QUICK_SNAP_CAMERA_VM_457,
        "LX/0O5s;",
        "LX/0FZD;",
        "Ljava/io/File;",
        "Ljava/lang/Float;",
        "Ljava/lang/String;",
        "Ljava/lang/String;",
        "LX/07nn;",
        "LX/11zG;",
        "F", "I", "I", "J", "J", "Z",
    ),
)

/** Current-route getter. Both return branches yield the actual Moonshot route object. */
private object MoonshotCurrentRoute457Fingerprint : Fingerprint(
    definingClass = NAVIGATOR_457,
    name = "A00",
    returnType = "LX/0pMd;",
    parameters = listOf(NAVIGATOR_457),
    custom = { method, _ ->
        val instructions = method.implementation?.instructions
        instructions?.count { it.opcode == Opcode.RETURN_OBJECT } == 2 &&
            instructions.any { instruction ->
                val ref = (instruction as? ReferenceInstruction)?.reference as? MethodReference
                ref?.definingClass == "Ljava/util/Map;" && ref.name == "get"
            }
    },
)

/**
 * First gallery-upload port for 457:
 * - attaches the gallery picker to the camera screen;
 * - substitutes a selected image immediately before the native still-filter renderer (forcing the
 *   HQ still pipeline on while a gallery photo is pending) and, as a fallback, at the view model;
 * - substitutes a selected video at the recording-completion coroutine;
 * - observes the current route so the overlay is hidden outside the camera.
 *
 * Save-to-photos suppression and the viewer download menu remain separate ports. Their 451
 * switch fingerprints are not reused on 457 without validation.
 */
@Suppress("unused")
val instantsGallery457Patch = bytecodePatch {
    compatibleWith(INSTANTS_457_COMPATIBILITY)
    extendWith("extensions/extension.mpe")

    execute {
        MoonshotOnCreateFingerprint.method.addInstructions(
            0,
            """
            invoke-static/range {p0 .. p0}, $GALLERY_HELPER_457->setActivity(Landroid/app/Activity;)V
            """.trimIndent(),
        )

        QuickSnapCameraScreen457Fingerprint.method.addInstructions(
            0,
            """
            invoke-static {}, $GALLERY_HELPER_457->onCameraComposed()V
            """.trimIndent(),
        )

        // The HQ still pipeline has already resolved the user's native FilterModel at this point.
        // Its invoke-virtual/range receiver is v42 and its first explicit argument (Bitmap) is v43
        // in the supplied 457 build. Derive the register from the actual range instruction instead
        // of hardcoding it, and fail closed if the call shape changes in a later APK.
        val stillPipeline = QuickSnapHqStillPipeline457Fingerprint.method
        val stillInstructions = stillPipeline.implementation!!.instructions
        val rendererCallIndex = stillInstructions.indexOfFirst { instruction ->
            val ref = (instruction as? ReferenceInstruction)?.reference as? MethodReference
            instruction.opcode == Opcode.INVOKE_VIRTUAL_RANGE &&
                ref?.definingClass == "Lcom/instagram/quicksnap/camera/hq/QuickSnapStillRenderer;" &&
                ref.name == "A01"
        }
        check(rendererCallIndex >= 0) { "Instants 457: native still renderer call not found" }
        val rendererCall = stillInstructions[rendererCallIndex] as RegisterRangeInstruction
        check(rendererCall.registerCount == 7) {
            "Instants 457: unexpected still renderer argument count ${rendererCall.registerCount}"
        }
        val bitmapRegister = rendererCall.startRegister + 1 // v42 is receiver; v43 is Bitmap.
        stillPipeline.addInstructions(
            rendererCallIndex,
            """
            invoke-static/range {v$bitmapRegister .. v$bitmapRegister}, $GALLERY_HELPER_457->substituteStill(Landroid/graphics/Bitmap;)Landroid/graphics/Bitmap;
            move-result-object v$bitmapRegister
            """.trimIndent(),
        )

        // Effect "none": the renderer is skipped and the camera still is encoded as is. The result
        // object (3rd parameter of the encode stage) holds that Bitmap; replace it there.
        val encode = QuickSnapHqEncode457Fingerprint.method
        val resultType = encode.parameterTypes[2].toString()
        val encodeInstructions = encode.implementation!!.instructions.toList()
        val bitmapReadIndex = encodeInstructions.indexOfFirst { instruction ->
            val field = (instruction as? ReferenceInstruction)?.reference as? FieldReference
            instruction.opcode == Opcode.IGET_OBJECT && field != null &&
                field.definingClass == resultType && field.type == "Landroid/graphics/Bitmap;"
        }
        check(bitmapReadIndex >= 0) { "Instants 457: HQ encode bitmap read not found" }
        val encodeBitmapRegister = (encodeInstructions[bitmapReadIndex] as OneRegisterInstruction).registerA
        encode.addInstructions(
            bitmapReadIndex + 1,
            """
            invoke-static/range {v$encodeBitmapRegister .. v$encodeBitmapRegister}, $GALLERY_HELPER_457->substituteEncoded(Landroid/graphics/Bitmap;)Landroid/graphics/Bitmap;
            move-result-object v$encodeBitmapRegister
            """.trimIndent(),
        )

        // The HQ pipeline is behind an experiment flag. Turn it on while a gallery photo is pending,
        // right after the flag's Boolean is unboxed: move-result vX; if-nez vX, <enabled>.
        val gate = QuickSnapHqGate457Fingerprint.method
        val gateInstructions = gate.implementation!!.instructions.toList()
        val logIndex = gateInstructions.indexOfFirst { instruction ->
            (instruction.opcode == Opcode.CONST_STRING || instruction.opcode == Opcode.CONST_STRING_JUMBO) &&
                ((instruction as ReferenceInstruction).reference as? StringReference)?.string == HQ_GATE_LOG_457
        }
        check(logIndex >= 2) { "Instants 457: HQ still gate log string not found" }
        val ifIndex = logIndex - 1
        check(gateInstructions[ifIndex].opcode == Opcode.IF_NEZ) { "Instants 457: unexpected HQ gate shape" }
        val gateRegister = (gateInstructions[ifIndex] as OneRegisterInstruction).registerA
        check(
            gateInstructions[ifIndex - 1].opcode == Opcode.MOVE_RESULT &&
                (gateInstructions[ifIndex - 1] as OneRegisterInstruction).registerA == gateRegister &&
                gateRegister < 16,
        ) { "Instants 457: HQ gate result register not found" }
        gate.addInstructions(
            ifIndex,
            """
            invoke-static {v$gateRegister}, $GALLERY_HELPER_457->forceHqGate(Z)Z
            move-result v$gateRegister
            """.trimIndent(),
        )

        // Fallback: when the HQ pipeline is still skipped (flash, dual camera...), the gallery image
        // is swapped in where the view model receives the captured bitmap (p2; p1 is the Context).
        QuickSnapCapturedPhoto457Fingerprint.method.addInstructions(
            0,
            """
            invoke-static/range {p2 .. p2}, $GALLERY_HELPER_457->substituteLateCaptured(Landroid/graphics/Bitmap;)Landroid/graphics/Bitmap;
            move-result-object p2
            """.trimIndent(),
        )

        QuickSnapUnifiedScreen457Fingerprint.method.addInstructions(
            0,
            """
            invoke-static/range {p3 .. p3}, $GALLERY_HELPER_457->onContent(Ljava/lang/Object;)V
            """.trimIndent(),
        )

        QuickSnapHqAlignMatrix457Fingerprint.method.addInstructions(
            0,
            """
            invoke-static {}, $GALLERY_HELPER_457->takeIdentityAlignment()Z
            move-result v0
            if-eqz v0, :keep_alignment
            sget-object p1, LX/0Us1;->A04:LX/0Us1;
            :keep_alignment
            nop
            """.trimIndent(),
        )

        // A capture posted from the gallery is not written to Photos again (reports success).
        listOf(QuickSnapSavePhoto457Fingerprint, QuickSnapSaveVideo457Fingerprint).forEach { fp ->
            fp.method.addInstructions(
                0,
                """
                invoke-static {}, $GALLERY_HELPER_457->shouldSkipSave()Z
                move-result v0
                if-eqz v0, :morphe_do_save
                const/4 v0, 0x1
                return v0
                :morphe_do_save
                nop
                """.trimIndent(),
            )
        }

        // The header "peek" thumbnail (and the animation that flies to it) is built from the captured
        // camera bitmap; use the gallery picture when that is what is being posted.
        val peek = QuickSnapPeekThumbnail457Fingerprint.method
        check(peek.parameterTypes.getOrNull(1)?.toString() == "Landroid/graphics/Bitmap;") {
            "Instants 457: unexpected archive peek signature"
        }
        peek.addInstructions(
            0,
            """
            invoke-static/range {p1 .. p1}, $GALLERY_HELPER_457->substituteThumbnail(Landroid/graphics/Bitmap;)Landroid/graphics/Bitmap;
            move-result-object p1
            """.trimIndent(),
        )

        val video = VideoRecorded457Fingerprint.method
        val videoTypes = video.parameterTypes.map { it.toString() }
        val fileIndex = videoTypes.indexOf("Ljava/io/File;")
        val sizeIndexes = videoTypes.withIndex()
            .filter { (index, type) -> index > fileIndex && type == "I" }
            .map { it.index }
        check(fileIndex >= 0 && sizeIndexes.size == 2) {
            "Instants 457: unexpected onVideoRecorded constructor signature"
        }
        val locals = video.implementation!!.registerCount - (video.parameterTypes.sumOf {
            if (it.toString() == "J" || it.toString() == "D") 2 else 1
        } + 1)
        check(locals >= 2) { "Instants 457: onVideoRecorded constructor has fewer than 2 local registers" }
        val fileRegister = "p${fileIndex + 1}"
        val sizeA = "p${sizeIndexes[0] + 1}"
        val sizeB = "p${sizeIndexes[1] + 1}"
        // In this constructor p14/p15 map to v16/v17, beyond the 4-bit invoke-static
        // register encoding. Stage the dimensions in the two local registers and use v0/v1.
        video.addInstructions(
            0,
            """
            move/from16 v0, $sizeA
            move/from16 v1, $sizeB
            invoke-static {$fileRegister, v0, v1}, $GALLERY_HELPER_457->substituteVideo(Ljava/io/File;II)Ljava/io/File;
            move-result-object $fileRegister
            invoke-static {v0}, $GALLERY_HELPER_457->videoSizeA(I)I
            move-result v0
            move/16 $sizeA, v0
            invoke-static {v1}, $GALLERY_HELPER_457->videoSizeB(I)I
            move-result v1
            move/16 $sizeB, v1
            """.trimIndent(),
        )

        val routeMethod = MoonshotCurrentRoute457Fingerprint.method
        val routeInstructions = routeMethod.implementation!!.instructions
        val returns = routeInstructions.withIndex()
            .filter { it.value.opcode == Opcode.RETURN_OBJECT }
            .map { it.index to (it.value as OneRegisterInstruction).registerA }
            .sortedByDescending { it.first }
        check(returns.size == 2) {
            "Instants 457: expected two current-route return branches, found ${returns.size}"
        }
        for ((index, register) in returns) {
            routeMethod.addInstructions(
                index,
                """
                invoke-static/range {v$register .. v$register}, $GALLERY_HELPER_457->onRoute(Ljava/lang/Object;)V
                """.trimIndent(),
            )
        }
    }
}
