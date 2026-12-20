package app.woyken.patches.reolink

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.bytecodePatch

private const val CONSOLE_FRAGMENT = "Lcom/android/bc/player/consolefragment/ConsolePreviewFragment;"

/** Removes the Cloud Events entry (and its red dot) from the live console. */
@Suppress("unused")
val hideCloudEvents = bytecodePatch(
    name = "Hide Cloud Events",
    description = "Removes the Cloud Events button and its notification dot from the live view bottom bar. " +
        "Cloud recording itself is untouched; this only removes the shortcut.",
    default = true,
) {
    compatibleWith(REOLINK)

    execute {
        val fragment = mutableClassDefBy(CONSOLE_FRAGMENT)
        val reloadMenus = fragment.methods.single { method ->
            method.name == "reloadMenus" && method.parameterTypes.isEmpty() && method.returnType == "V"
        }
        hideMenuEntry(reloadMenus, "cloudButton")

        // The red dot has its own update path and can otherwise survive.
        val updateRedDot = fragment.methods.single { method ->
            method.name == "updateCloudRedDot" && method.parameterTypes == listOf("Z")
        }
        updateRedDot.addInstructions(0, "return-void")
    }
}
