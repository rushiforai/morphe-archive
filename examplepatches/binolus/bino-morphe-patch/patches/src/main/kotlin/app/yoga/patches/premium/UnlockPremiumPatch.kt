package app.yoga.patches.premium

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.patch
import app.yoga.patches.integrity.bypassCertificateChecksPatch
import app.yoga.patches.shared.Constants.COMPATIBILITY_YOGA
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.reference.StringReference

// The premium gate method was "o" on class Lc55; in 1.10.8 and on Lx55; in 1.10.9
// (R8 renamed the class). Match by name/signature only and verify the body checks
// the manual-VIP fallback preference, which no other method does.
internal object PremiumCheckFingerprint : Fingerprint(
    name = "o",
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.STATIC, AccessFlags.FINAL),
    returnType = "Z",
    parameters = listOf("Landroid/content/Context;"),
)

@Suppress("unused")
val unlockPremiumPatch = patch(
    name = "Unlock Premium",
    description = "Unlocks premium features and removes ads by forcing the premium check to true.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_YOGA)

    dependsOn(bypassCertificateChecksPatch)

    execute {
        val method = PremiumCheckFingerprint.method
        val referencesManualVipUntil = method.implementation?.instructions?.any { instruction ->
            (instruction as? ReferenceInstruction)?.reference is StringReference &&
                ((instruction.reference as StringReference).string == "manual_vip_until")
        } == true
        check(referencesManualVipUntil) {
            "${method.definingClass}->o(Context) does not look like the premium gate"
        }
        method.addInstructions(
            0,
            """
                const/4 v0, 1
                return v0
            """
        )
    }
}
