package hooman.morphe.patches.swiftkey.mods

import app.morphe.patcher.extensions.InstructionExtensions.replaceInstructions
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.bytecodePatch
import hooman.morphe.patches.swiftkey.swiftKeyCompatibility
import hooman.morphe.patches.swiftkey.voice.gigaAmVoiceInputPatch

private const val TEXT_EDIT_OVERLAY_CLASS =
    "Lapp/morphe/extension/swiftkey/mods/editor/TextEditOverlay;"

@Suppress("unused")
val textEditingPanelPatch = bytecodePatch(
    name = "Text editing panel",
    description = "Adds a 5x6 text editing overlay (cursor joystick, selection mode, copy/paste, case toggle) opened by swiping down on the spacebar, with a toggle in Mod settings.",
    default = true,
) {
    compatibleWith(swiftKeyCompatibility)

    dependsOn(gigaAmVoiceInputPatch, modsToolbarPatch)

    extendWith("extensions/swiftkey.mpe")

    execute {
        registerToolbarItem("addTextActions")
        val overlayClass = mutableClassDefBy(TEXT_EDIT_OVERLAY_CLASS)
        val isPatchEnabled = overlayClass.methods.singleOrNull { it.name == "isPatchEnabled" }
            ?: throw PatchException("Could not find TextEditOverlay.isPatchEnabled()")

        isPatchEnabled.replaceInstructions(
            0,
            """
                const/4 v0, 0x1
                return v0
            """,
        )
    }
}
