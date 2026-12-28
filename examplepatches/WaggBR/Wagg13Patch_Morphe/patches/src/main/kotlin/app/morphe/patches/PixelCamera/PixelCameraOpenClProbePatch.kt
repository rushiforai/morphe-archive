// Ported from euthopiar-patches (GPL-3.0): app.euthopiar.patches.pixelcamera.PixelCameraOpenClProbePatch.kt
package app.morphe.patches.pixelcamera

import app.morphe.patcher.extensions.InstructionExtensions.addInstruction
import app.morphe.patcher.patch.mutableClassDefBy
import app.morphe.patcher.patch.patch

private const val CAMERA_ACTIVITY = "Lcom/google/android/apps/camera/activity/main/CameraActivity;"
private const val PROBE = "Lapp/morphe/extension/pixelcamera/OpenClProbe;"

@Suppress("unused")
val pixelCameraOpenClProbePatch = patch(
    description = "Diagnostica: all'avvio prova a caricare OpenCL e scrive nel log (tag EuthopiarOpenCL) il motivo esatto " +
        "se il telefono lo rifiuta. Se il caricamento riesce, la libreria resta disponibile per HDR+.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_PIXEL_CAMERA, COMPATIBILITY_PIXEL_CAMERA_CLONE)

    extendWith("extensions/extension.mpe")

    execute {
        mutableClassDefBy(CAMERA_ACTIVITY).methods.singleOrNull {
            it.name == "onCreate" && it.parameterTypes.map(CharSequence::toString) == listOf("Landroid/os/Bundle;")
        }?.addInstruction(0, "invoke-static { }, $PROBE->probe()V")
            ?: throw IllegalStateException("CameraActivity.onCreate non trovato in questa versione.")
    }
}
