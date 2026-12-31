package app.markgyoni.patches.beeper.popups

import app.markgyoni.patches.beeper.settings.SettingsSection
import app.markgyoni.patches.beeper.settings.registerSwitch
import app.markgyoni.patches.beeper.settings.settingsRegistryPatch
import app.markgyoni.patches.shared.Constants.COMPATIBILITY_BEEPER
import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.instructions
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.string
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.TwoRegisterInstruction

private const val POPOVER_KIND = "com.beeper.chat.booper.inbox.view.popover.PopoverKind"

/** Must be the same as SETTING_KEY in PopupsPatch.java. */
private const val SETTING_KEY = "hide_popups"

/** The other popovers are about sync, verification or recovery codes, so the patch keeps them. */
private val HIDDEN_POPOVERS = listOf("RateBeeperPopover", "GooglePlayUpdatePopover")

@Suppress("unused")
val hidePopupsPatch = bytecodePatch(
    name = "Hide rating and update popups",
    description = "Hide the \"Rate Beeper\" and update popups in the inbox.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_BEEPER)

    dependsOn(settingsRegistryPatch)

    execute {
        registerSwitch(
            section = SettingsSection.ADVERTS,
            key = SETTING_KEY,
            title = "Hide rating and update popups",
            summary = "Hide the \"Rate Beeper\" and Google Play update popups",
        )

        HIDDEN_POPOVERS.forEach { popover ->
            // A lambda with a boolean input (show or hide) updates the state of each popover.
            val method = Fingerprint(
                name = "invokeSuspend",
                filters = listOf(string("null cannot be cast to non-null type $POPOVER_KIND.$popover")),
            ).method

            val showIndex = method.instructions.take(5).indexOfFirst { it.opcode == Opcode.IGET_BOOLEAN }
            if (showIndex < 0) throw PatchException("Could not find the show condition of $popover")
            val showRegister = (method.instructions[showIndex] as TwoRegisterInstruction).registerA

            method.addInstructions(
                showIndex + 1,
                """
                    invoke-static/range { v$showRegister .. v$showRegister }, Lapp/markgyoni/extension/beeper/PopupsPatch;->shouldShow(Z)Z
                    move-result v$showRegister
                """,
            )
        }
    }
}
