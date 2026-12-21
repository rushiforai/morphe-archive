/*
 * Google Phone call recording patch.
 *
 * Target verified from the supplied APK:
 *   package: com.google.android.dialer
 *   version: 251.0.1043207106-publicbeta-downloadable
 *
 * This enables only Google's call-recording feature flag check. The earlier
 * country geofence, call eligibility, device checks, and disclosure playback
 * remain intact.
 */

package app.morphe.patches.googlephone.callrecording

import app.morphe.patcher.extensions.InstructionExtensions.addInstruction
import app.morphe.patcher.patch.patch
import app.morphe.patcher.patch.ApkFileType
import app.morphe.patcher.patch.AppTarget
import app.morphe.patcher.patch.Compatibility
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.reference.StringReference

private val COMPATIBILITY_GOOGLE_PHONE = Compatibility(
    name = "Google Phone",
    packageName = "com.google.android.dialer",
    apkFileType = ApkFileType.APK_REQUIRED,
    appIconColor = 0x4285F4,
    signatures = setOf(
        "e2d049f3a01192f620b1240615fa8c13badc553c22bc6fddfca45c84d8fc545d"
    ),
    targets = listOf(
        AppTarget(
            version = "251.0.1043207106-publicbeta-downloadable",
            minSdk = 30,
            isExperimental = true
        )
    )
)

private const val RECORDING_FLAG_DISABLED_MESSAGE =
    "Call recording is disabled by the call recording flag"

@Suppress("unused")
val googlePhoneCallRecordingPatch = patch(
    name = "Call recording",
    description = "Enables Google Phone call recording where Google's country and device eligibility checks allow it."
) {
    compatibleWith(COMPATIBILITY_GOOGLE_PHONE)

    execute {
        val method = CanRecordFingerprint.match().method
        val instructions = method.implementation?.instructions
            ?: error("Google Phone CanRecord method has no implementation")

        // The disabled-flag message is emitted immediately after the boolean
        // G__enable_call_recording check. Set only that check's result to true.
        // The country geofence is evaluated earlier and is deliberately untouched.
        val disabledMessageIndex = instructions.indexOfFirst { instruction ->
            if (instruction.opcode != Opcode.CONST_STRING) {
                false
            } else {
                val reference = (instruction as? ReferenceInstruction)?.reference
                reference is StringReference &&
                    reference.string == RECORDING_FLAG_DISABLED_MESSAGE
            }
        }
        check(disabledMessageIndex >= 0) {
            "Could not locate the call-recording feature-flag decision"
        }

        val flagBranchIndex = instructions
            .subList(0, disabledMessageIndex)
            .indexOfLast { it.opcode == Opcode.IF_EQZ }
        check(flagBranchIndex >= 0) {
            "Could not locate the call-recording feature-flag branch"
        }

        val branch = instructions[flagBranchIndex] as? OneRegisterInstruction
            ?: error("Unexpected instruction at the call-recording feature-flag branch")

        method.addInstruction(
            flagBranchIndex,
            "const/4 v${branch.registerA}, 0x1"
        )
    }
}
