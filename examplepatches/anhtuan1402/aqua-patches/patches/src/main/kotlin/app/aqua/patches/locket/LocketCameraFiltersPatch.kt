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
import com.android.tools.smali.dexlib2.iface.instruction.FiveRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction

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
                        ?.contains("Lpb4;-><init>") == true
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

        // 2. Apply Film Style to captured upload & draft bitmaps
        gradeScaledBitmapResult(LocketUploadBitmapWriteFingerprint.matchSingle().method, "upload writer")
        gradeScaledBitmapResult(LocketDraftMediaWriteFingerprint.matchSingle().method, "draft media writer")

        // 3. Wrap CameraX PreviewView surface provider for GLES2 live preview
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
