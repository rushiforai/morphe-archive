package app.woyken.patches.reolink

import app.morphe.patcher.patch.bytecodePatch

private const val CONSOLE_FRAGMENT = "Lcom/android/bc/player/consolefragment/ConsolePreviewFragment;"

/** Removes the large Tap to Talk control from the live console. */
@Suppress("unused")
val hideTapToTalk = bytecodePatch(
    name = "Hide Tap to Talk",
    description = "Removes the large Tap to Talk microphone and label from the live view. " +
        "Two-way audio is not otherwise changed.",
    default = true,
) {
    compatibleWith(REOLINK)

    execute {
        val fragment = mutableClassDefBy(CONSOLE_FRAGMENT)
        val reloadMenus = fragment.methods.single { method ->
            method.name == "reloadMenus" && method.parameterTypes.isEmpty() && method.returnType == "V"
        }
        hideMenuEntry(reloadMenus, "groupTalk")
    }
}
