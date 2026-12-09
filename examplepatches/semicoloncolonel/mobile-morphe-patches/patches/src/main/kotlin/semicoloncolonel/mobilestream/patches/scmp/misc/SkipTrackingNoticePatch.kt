package semicoloncolonel.mobilestream.patches.scmp.misc

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.replaceInstruction
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.bytecodePatch
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import semicoloncolonel.mobilestream.patches.scmp.shared.Constants

// SCMP 7.2.10.
//
// On launch the app shows a bottom sheet, "We use app tracking to tailor your
// experience...", with a single NEXT button. Its text and an on/off flag come
// from the gdpr_settings remote config. The sheet offers no choice: NEXT only
// saves the notice's timestamp, so it is not shown again, and logs a
// GDPR_CLICK analytics event.
//
// The method that shows it first asks the settings whether the notice is
// enabled. This patch makes that answer false, so the app takes its own path
// for a notice that is off: it skips the sheet and carries on. No GDPR_CLICK
// event is sent. Tracking itself is unchanged; Block analytics & tracking
// covers that.

// The settings parameter is renamed by R8 in every release; the Kotlin
// null-check names of the method's parameters are not.
internal object ShowGdprNoticeFingerprint : Fingerprint(
    returnType = "V",
    strings = listOf("gdprSettings", "disposeBag", "tracker"),
)

@Suppress("unused")
val skipTrackingNoticePatch = bytecodePatch(
    name = "Skip tracking notice",
    description = "Skips the app tracking notice shown on launch.",
) {
    category("Interface")
    compatibleWith(Constants.COMPATIBILITY)

    execute {
        ShowGdprNoticeFingerprint.method.apply {
            val settingsType = parameterTypes.first().toString()
            val instructions = implementation!!.instructions.toList()

            // invoke-virtual {p1}, <settings>->b()Z, then move-result vX.
            val check = instructions.indexOfFirst { instruction ->
                instruction.opcode == Opcode.INVOKE_VIRTUAL &&
                    ((instruction as ReferenceInstruction).reference as MethodReference).let {
                        it.definingClass == settingsType && it.returnType == "Z" && it.parameterTypes.isEmpty()
                    }
            }
            val result = check + 1
            if (check < 0 || instructions.getOrNull(result)?.opcode != Opcode.MOVE_RESULT) {
                throw PatchException("SCMP tracking notice: enabled check not found")
            }
            val register = (instructions[result] as OneRegisterInstruction).registerA
            replaceInstruction(result, "const/4 v$register, 0x0")
        }
    }
}
