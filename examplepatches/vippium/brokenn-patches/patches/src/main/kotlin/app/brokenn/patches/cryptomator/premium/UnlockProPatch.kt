package app.brokenn.patches.cryptomator.premium

import app.brokenn.patches.cryptomator.shared.Constants.COMPATIBILITY_CRYPTOMATOR
import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.bytecodePatch

@Suppress("unused")
val unlockProPatch = bytecodePatch(
    name = "Unlock Pro",
    description = "Unlocks full version behind the paywall without in-app purchase."
) {
    compatibleWith(COMPATIBILITY_CRYPTOMATOR)

    execute {
        LicencePaidFingerprint.returnTrue()
        LicenceWriteAccessFingerprint.returnTrue()
        LicenceVaultWriteAccessFingerprint.returnTrue()
        LicencePeekVaultWriteAccessFingerprint.returnTrue()
        WelcomeFlowFingerprint.returnTrue()
    }
}

private fun Fingerprint.returnTrue() = method.addInstructions(
    0,
    """
        const/4 v0, 0x1

        return v0
    """,
)
