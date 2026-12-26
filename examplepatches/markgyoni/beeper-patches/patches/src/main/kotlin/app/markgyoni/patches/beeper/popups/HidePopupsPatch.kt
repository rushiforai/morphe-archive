package app.markgyoni.patches.beeper.popups

import app.markgyoni.patches.shared.Constants.COMPATIBILITY_BEEPER
import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.addInstruction
import app.morphe.patcher.extensions.InstructionExtensions.instructions
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.string
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.TwoRegisterInstruction

private const val POPOVER_KIND = "com.beeper.chat.booper.inbox.view.popover.PopoverKind"

/** The other popovers are about sync, verification or recovery codes, so the patch keeps them. */
private val HIDDEN_POPOVERS = listOf("RateBeeperPopover", "GooglePlayUpdatePopover")

@Suppress("unused")
val hidePopupsPatch = bytecodePatch(
    name = "Hide rating and update popups",
    description = "Hides the \"Rate Beeper\" and Google Play update popups in the inbox. " +
            "Popups about sync, verification and the recovery code are kept.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_BEEPER)

    execute {
        HIDDEN_POPOVERS.forEach { popover ->
            // A lambda with a boolean input (show or hide) updates the state of each popover.
            val method = Fingerprint(
                name = "invokeSuspend",
                filters = listOf(string("null cannot be cast to non-null type $POPOVER_KIND.$popover")),
            ).method

            val showIndex = method.instructions.take(5).indexOfFirst { it.opcode == Opcode.IGET_BOOLEAN }
            if (showIndex < 0) throw PatchException("Could not find the show condition of $popover")
            val showRegister = (method.instructions[showIndex] as TwoRegisterInstruction).registerA

            method.addInstruction(showIndex + 1, "const/16 v$showRegister, 0x0")
        }
    }
}
