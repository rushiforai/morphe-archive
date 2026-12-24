package app.men.patches.premium

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.patch
import app.men.patches.integrity.bypassCertificateChecksPatch
import app.men.patches.shared.Constants.COMPATIBILITY_MEN
import com.android.tools.smali.dexlib2.AccessFlags

internal object RemoveAdsFingerprint : Fingerprint(
    definingClass = "Lmp3;",
    name = "h",
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.STATIC, AccessFlags.FINAL),
    returnType = "Z",
    parameters = listOf("Landroid/content/Context;"),
)

internal object PremiumCheckFingerprint : Fingerprint(
    definingClass = "Lmp3;",
    name = "j",
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.STATIC),
    returnType = "Z",
    parameters = listOf("Landroid/content/Context;"),
)

@Suppress("unused")
val unlockPremiumPatch = patch(
    name = "Unlock Premium",
    description = "Unlocks premium features and removes ads by forcing the premium check to true.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_MEN)

    dependsOn(bypassCertificateChecksPatch)

    execute {
        RemoveAdsFingerprint.method.addInstructions(
            0,
            """
                const/4 v0, 1
                return v0
            """
        )
        PremiumCheckFingerprint.method.addInstructions(
            0,
            """
                const/4 v0, 1
                return v0
            """
        )
    }
}
