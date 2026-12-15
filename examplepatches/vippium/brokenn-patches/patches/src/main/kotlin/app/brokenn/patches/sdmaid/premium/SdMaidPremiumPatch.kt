package app.brokenn.patches.sdmaid.premium

import app.brokenn.patches.sdmaid.shared.Constants.COMPATIBILITY_SDMAID
import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.bytecodePatch

@Suppress("unused")
val sdMaidPremiumPatch = bytecodePatch(
    name = "Unlock Premium",
    description = "Unlocks all Pro features without requiring the separate Unlocker app."
) {
    compatibleWith(COMPATIBILITY_SDMAID)

    execute {

        UpgradeControlFingerprint.forceTrue()

        AccountLicenceSetFingerprint.forceProLicences()
        AccountLicenceFingerprint.forceTrue()

        StoreLicenceFingerprint.forceTrue()
        GraceLicenceFingerprint.forceTrue()
        NoLicenceFingerprint.forceTrue()
    }
}

private fun Fingerprint.forceTrue() = method.addInstructions(0, """
    const/4 v0, 0x1

    return v0
""")

private fun Fingerprint.forceProLicences() = method.addInstructions(0, """
    new-instance v0, Ljava/util/HashSet;

    sget-object v1, Le8/c;->u:Ljava/util/List;

    invoke-direct {v0, v1}, Ljava/util/HashSet;-><init>(Ljava/util/Collection;)V

    return-object v0
""")
