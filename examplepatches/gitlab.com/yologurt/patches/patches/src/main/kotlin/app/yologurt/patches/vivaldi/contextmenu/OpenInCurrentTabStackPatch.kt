package app.yologurt.patches.vivaldi.contextmenu

import app.morphe.patcher.extensions.InstructionExtensions.addInstruction
import app.morphe.patcher.extensions.InstructionExtensions.getInstruction
import app.morphe.patcher.patch.patch
import app.yologurt.patches.vivaldi.shared.Constants.COMPATIBILITY_VIVALDI
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.TwoRegisterInstruction

@Suppress("unused")
val openInCurrentTabStackPatch = patch(
    name = "Open in current tab stack",
    description = "Brings back the old \"Open in new tab stack\" link long press option, which opens the link in a new tab in the current stack (or makes a new stack with the current tab) instead of inexplicably asking which stack to use and then not fucking working correctly anyway.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_VIVALDI)

    execute {
        // Make each method act as if it is not running in the browser window,
        // by overwriting the result of its "is ChromeTabbedActivity" check with false.
        listOf(OpenInTabGroupFingerprint, ContextMenuItemTitleFingerprint).forEach { fingerprint ->
            val index = fingerprint.instructionMatches.first { it.instruction.opcode == Opcode.INSTANCE_OF }.index
            val register = fingerprint.method.getInstruction<TwoRegisterInstruction>(index).registerA
            val const = if (register < 16) "const/4" else "const/16"
            fingerprint.method.addInstruction(index + 1, "$const v$register, 0x0")
        }
    }
}
