package app.aqua.patches.locket

import app.aqua.patches.shared.Constants.COMPATIBILITY_LOCKET
import app.morphe.patcher.extensions.InstructionExtensions.addInstruction
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.instructions
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.patch
import app.morphe.patcher.util.matchSingle
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.builder.instruction.BuilderInstruction11x
import com.android.tools.smali.dexlib2.builder.instruction.BuilderInstruction3rc
import com.android.tools.smali.dexlib2.iface.instruction.FiveRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.instruction.RegisterRangeInstruction
import com.android.tools.smali.dexlib2.immutable.reference.ImmutableMethodReference

private val CAPTURE_STATE_STYLE_REFERENCE = ImmutableMethodReference(
    LOCKET_FILM_STYLE,
    "applyForCaptureState",
    listOf("Landroid/graphics/Bitmap;"),
    "Landroid/graphics/Bitmap;",
)

@Suppress("unused")
val locketCameraFiltersPatch = patch(
    name = "Film filters & live preview",
    description = "Adds iOS-style Film & Lens filters with GLES2 live viewfinder preview, silent shutter, and high-quality capture grading.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_LOCKET)
    dependsOn(locketSettingsCorePatch)
    extendWith("extensions/extension.mpe")

    execute {
        registerLocketSetting("cameraPatchRegistered")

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
                        ?.contains("Ldc4;-><init>") == true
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

        // 2a. Apply Film Style / Beauty / Frame immediately when a captured photo enters CaptureState
        // so the post-capture "Gửi đến..." screen and local save show the graded photo right away.
        run {
            val captureStateInit = LocketCaptureStateInitFingerprint.matchSingle().method
            val mutableImpl = captureStateInit.implementation
                ?: throw PatchException("CaptureState constructor has no mutable implementation.")
            val bitmapParamIdx = captureStateInit.parameters.indexOfFirst {
                it.type == "Landroid/graphics/Bitmap;"
            }
            if (bitmapParamIdx < 0) {
                throw PatchException("CaptureState constructor has no Bitmap parameter.")
            }
            val widths = captureStateInit.parameters.map {
                if (it.type == "J" || it.type == "D") 2 else 1
            }
            val thisReg = mutableImpl.registerCount - widths.sum() - 1
            val bitmapReg = thisReg + 1 + widths.subList(0, bitmapParamIdx).sum()
            val body = captureStateInit.instructions.toList()
            val superCallIndex = body.indices.firstOrNull { index ->
                (body[index] as? ReferenceInstruction)?.reference?.toString()
                    ?.contains("-><init>(") == true
            } ?: throw PatchException("Could not locate super constructor call in CaptureState.")

            mutableImpl.addInstruction(
                superCallIndex + 1,
                BuilderInstruction11x(Opcode.MOVE_RESULT_OBJECT, bitmapReg),
            )
            mutableImpl.addInstruction(
                superCallIndex + 1,
                BuilderInstruction3rc(
                    Opcode.INVOKE_STATIC_RANGE,
                    bitmapReg,
                    1,
                    CAPTURE_STATE_STYLE_REFERENCE,
                ),
            )
        }

        // 2b. Apply Film Style to captured upload & draft bitmaps (skipping bitmaps already graded in CaptureState)
        gradeScaledBitmapResult(LocketUploadBitmapWriteFingerprint.matchSingle().method, "upload writer")
        gradeScaledBitmapResult(LocketDraftMediaWriteFingerprint.matchSingle().method, "draft media writer")

        // 3. Wrap CameraX PreviewView surface provider for live AGSL preview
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

        // 4. Hide Locket's bottom-center zoom/camera control when filter carousel is expanded (best-effort)
        runCatching {
            LocketZoomButtonFingerprint.matchAll(0..1).singleOrNull()?.method?.addInstructions(
                0,
                """
                    invoke-static {}, $LOCKET_EXT/camera/LocketCameraHud;->isCarouselExpanded()Z
                    move-result v0
                    if-eqz v0, :aqua_show_zoom
                    return-void
                    :aqua_show_zoom
                    nop
                """.trimIndent(),
            )
        }
    }
}

private fun gradeScaledBitmapResult(mutable: MutableMethod, writerName: String) {
    val body = mutable.instructions.toList()
    val scaleIdx = body.indices.firstOrNull { index ->
        (body[index] as? ReferenceInstruction)?.reference?.toString()
            ?.contains("Landroid/graphics/Bitmap;->createScaledBitmap") == true
    } ?: throw PatchException("Could not locate scaled-bitmap step in $writerName.")
    val srcReg = when (val insn = body[scaleIdx]) {
        is FiveRegisterInstruction -> insn.registerC
        is RegisterRangeInstruction -> insn.startRegister
        else -> throw PatchException("Could not locate source bitmap register in $writerName.")
    }
    val moveIdx = (scaleIdx + 1..minOf(body.lastIndex, scaleIdx + 3))
        .firstOrNull { body[it].opcode == Opcode.MOVE_RESULT_OBJECT }
        ?: throw PatchException("Could not locate scaled-bitmap result in $writerName.")
    val reg = (body[moveIdx] as OneRegisterInstruction).registerA
    // Insert after move-result-object first so scaleIdx remains valid.
    mutable.addInstructions(
        moveIdx + 1,
        """
            invoke-static/range {v$reg .. v$reg}, $LOCKET_FILM_STYLE->applyCurrentAfterScale(Landroid/graphics/Bitmap;)Landroid/graphics/Bitmap;
            move-result-object v$reg
        """.trimIndent(),
    )
    mutable.addInstructions(
        scaleIdx,
        """
            invoke-static/range {v$srcReg .. v$srcReg}, $LOCKET_FILM_STYLE->beginScaleSource(Landroid/graphics/Bitmap;)V
        """.trimIndent(),
    )
}
