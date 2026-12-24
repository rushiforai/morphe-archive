package app.yoga.patches.premium

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.patch
import app.yoga.patches.integrity.bypassCertificateChecksPatch
import app.yoga.patches.shared.Constants.COMPATIBILITY_YOGA
import com.android.tools.smali.dexlib2.AccessFlags

internal object PremiumCheckFingerprint : Fingerprint(
    definingClass = "Lc55;",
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
        PremiumCheckFingerprint.method.addInstructions(
            0,
            """
                const/4 v0, 1
                return v0
            """
        )
    }
}

