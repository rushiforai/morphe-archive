package app.template.patches.truecaller.misc.verification

import app.morphe.patcher.patch.PatchException
import app.template.patches.shared.hevalcontrols.HevalFeature
import app.template.patches.shared.hevalcontrols.HevalGroup
import app.template.patches.shared.hevalcontrols.addHevalGate
import app.template.patches.shared.hevalcontrols.featurePatch
import app.template.patches.shared.requireNoBranchTargetAt
import app.template.patches.truecaller.controls.TruecallerControlsCategory
import app.template.patches.truecaller.controls.truecallerControls
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.reference.FieldReference

internal const val USE_SMS_VERIFICATION = "truecaller.use_sms_verification"

// A Heval Controls feature since 2026-12-17 (#256): the patch is selected by default and its switch
// starts ON. Sign-up verification runs before Patch settings can be opened, and a re-signed build
// needs the SMS path there (#273), so this is one of the switches that start on. The selection is
// made each time verification starts, so no restart is needed.
@Suppress("unused")
val useSmsVerificationPatch = truecallerControls.featurePatch(
    HevalFeature(
        id = USE_SMS_VERIFICATION,
        name = "Use SMS for verification codes",
        description = "Reads the verification code from SMS instead of Google Play services.",
        category = TruecallerControlsCategory.SIGN_IN,
        default = true,
        // Not a privacy or call setting: listed with the app's behaviour instead of a one-row "Other" page.
        group = HevalGroup.NAVIGATION,
    ),
    default = true,
) {
    OtpSmsApiSelectionFingerprint.method.apply {
        val instructions = implementation!!.instructions.toList()
        val googleReads = instructions.withIndex().filter { (_, instruction) ->
            val field = (instruction as? ReferenceInstruction)?.reference as? FieldReference
            instruction.opcode == Opcode.SGET_OBJECT && field?.definingClass == OTP_SMS_API && field.name == "GOOGLE"
        }
        if (googleReads.size != 1) {
            throw PatchException("$definingClass.$name reads OtpSmsApi.GOOGLE ${googleReads.size} times, expected 1")
        }
        // The selection branch loads GOOGLE to compare the configured value with it. While the
        // switch is on, the gate in front of that load returns SMS from this branch instead; while
        // it is off, the stock load runs. The method is an R8-merged lambda, so only this branch is
        // edited. The load's own register is dead before it (it is about to be written) and is not
        // the compared value, so it serves as the gate's scratch register. The load sits inside its
        // block (after a check-cast), so no jump lands on it and skips the gate.
        val (index, instruction) = googleReads.single()
        val register = (instruction as OneRegisterInstruction).registerA
        requireNoBranchTargetAt(index, "Use SMS for verification codes")
        addHevalGate(USE_SMS_VERIFICATION, index, register) { v ->
            """
                sget-object $v, $OTP_SMS_API->SMS:$OTP_SMS_API
                return-object $v
            """
        }
    }
}
