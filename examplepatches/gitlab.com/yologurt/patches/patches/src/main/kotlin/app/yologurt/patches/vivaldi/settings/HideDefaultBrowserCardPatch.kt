package app.yologurt.patches.vivaldi.settings

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.InstructionLocation.MatchAfterImmediately
import app.morphe.patcher.InstructionLocation.MatchAfterWithin
import app.morphe.patcher.extensions.InstructionExtensions.addInstruction
import app.morphe.patcher.extensions.InstructionExtensions.getInstruction
import app.morphe.patcher.methodCall
import app.morphe.patcher.opcode
import app.morphe.patcher.patch.patch
import app.morphe.patcher.string
import app.yologurt.patches.vivaldi.shared.Constants.COMPATIBILITY_VIVALDI
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction

/**
 * Removes the "Set as default browser?" card from Settings,
 * unless Vivaldi is already the default or the card was closed before.
 */
internal object DefaultBrowserCardFingerprint : Fingerprint(
    definingClass = "Lorg/chromium/chrome/browser/settings/MainSettings;",
    filters = listOf(
        string("default_browser_promo_cancelled"),
        methodCall(definingClass = "Landroid/content/SharedPreferences;", name = "getBoolean", location = MatchAfterWithin(3)),
        opcode(Opcode.MOVE_RESULT, MatchAfterImmediately()),
    )
)

@Suppress("unused")
val hideDefaultBrowserCardPatch = patch(
    name = "Hide default browser card",
    description = "Never shows the card in Settings asking to set Vivaldi as the default browser.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_VIVALDI)
    category("Other")

    execute {
        // Treat the card as already closed.
        DefaultBrowserCardFingerprint.let {
            val index = it.instructionMatches.last().index
            val register = it.method.getInstruction<OneRegisterInstruction>(index).registerA
            val const = if (register < 16) "const/4" else "const/16"
            it.method.addInstruction(index + 1, "$const v$register, 0x1")
        }
    }
}
