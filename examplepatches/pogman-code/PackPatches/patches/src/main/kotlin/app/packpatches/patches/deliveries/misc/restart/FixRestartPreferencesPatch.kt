package app.packpatches.patches.deliveries.misc.restart

import app.morphe.patcher.extensions.InstructionExtensions.addInstruction
import app.morphe.patcher.patch.patch
import app.packpatches.patches.deliveries.shared.Constants.COMPATIBILITY_DELIVERIES

private const val EXTENSION_CLASS =
    "Lapp/packpatches/extension/deliveries/RestartPreferencesPatch;"

@Suppress("unused")
val fixRestartPreferencesPatch = patch(
    name = "Fix settings lost on restart",
    description = "Saves settings to disk before the app restarts itself. " +
        "Without this, a setting that restarts the app (such as developer logging) " +
        "is lost when the restart confirmation dialog was dismissed with \"Do not show again\".",
    default = true
) {
    compatibleWith(COMPATIBILITY_DELIVERIES)

    extendWith("extensions/extension.mpe")

    execute {
        RestartAppFingerprint.method.addInstruction(
            0,
            "invoke-static { p0 }, $EXTENSION_CLASS->flushPreferences(Landroid/content/Context;)V"
        )
    }
}
