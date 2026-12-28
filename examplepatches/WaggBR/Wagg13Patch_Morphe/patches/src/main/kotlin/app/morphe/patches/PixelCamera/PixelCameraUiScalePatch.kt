// Ported from euthopiar-patches (GPL-3.0): app.euthopiar.patches.pixelcamera.PixelCameraUiScalePatch.kt
package app.morphe.patches.pixelcamera

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.intOption
import app.morphe.patcher.patch.mutableClassDefBy
import app.morphe.patcher.patch.patch

private const val CAMERA_ACTIVITY = "Lcom/google/android/apps/camera/activity/main/CameraActivity;"
private const val EXTENSION = "Lapp/morphe/extension/pixelcamera/UiScale;"

@Suppress("unused")
val pixelCameraUiScalePatch = patch(
    description = "Rimpicciolisce l'interfaccia della fotocamera (pulsanti, testi, cursori) se sembra troppo grande " +
        "sul tuo schermo. Cambia solo la fotocamera, non il resto del telefono.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_PIXEL_CAMERA, COMPATIBILITY_PIXEL_CAMERA_CLONE)

    val scale by intOption(
        key = "scale",
        default = 85,
        values = mapOf("100% (originale)" to 100, "90%" to 90, "85%" to 85, "80%" to 80, "75%" to 75),
        title = "Dimensione interfaccia",
        description = "Percentuale rispetto alla dimensione normale. Più basso = interfaccia più piccola.",
    )

    extendWith("extensions/extension.mpe")

    execute {
        val percent = (scale ?: 85).coerceIn(50, 100)
        val onCreate = mutableClassDefBy(CAMERA_ACTIVITY).methods.singleOrNull {
            it.name == "onCreate" && it.parameterTypes.map(CharSequence::toString) == listOf("Landroid/os/Bundle;")
        } ?: throw IllegalStateException("CameraActivity.onCreate non trovato in questa versione.")

        // All'inizio di onCreate (prima che venga creato il layout) i registri locali sono ancora liberi.
        val impl = onCreate.implementation!!
        val locals = impl.registerCount - 2 // parametri: this + Bundle
        check(locals >= 1) { "CameraActivity.onCreate senza registri liberi." }
        val thisReg = impl.registerCount - 2
        check(thisReg <= 15) { "Registri di CameraActivity.onCreate inattesi." }
        onCreate.addInstructions(
            0,
            """
            const/16 v0, $percent
            invoke-static { v$thisReg, v0 }, $EXTENSION->apply(Landroid/app/Activity;I)V
            """,
        )
    }
}
