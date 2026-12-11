package app.nopro200.patches.carly

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.patch
import app.nopro200.patches.shared.COMPATIBILITY_CARLY

private const val EXTENSION_CLASS = "Lapp/nopro200/extension/CarlyPatch;"

private val LICENSE_FINGERPRINTS = listOf(
    IsLicensedFingerprint,
    AllCarMakesUnlockedFingerprint,
    IsAnyBrandUnlockedFingerprint,
    IsFullVersionOrEquivalentFingerprint,
)

@Suppress("unused")
val unlockPremiumPatch = patch(
    name = "Unlock premium",
    description = "Unlocks the Pro feature set, the battery check and every car make.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_CARLY)

    extendWith("extensions/extension.mpe")

    execute {
        LICENSE_FINGERPRINTS.forEach { fingerprint ->
            fingerprint.method.addInstructions(
                0,
                """
                    invoke-static {}, $EXTENSION_CLASS->isPremium()Z
                    move-result p0
                    return p0
                """,
            )
        }
    }
}
