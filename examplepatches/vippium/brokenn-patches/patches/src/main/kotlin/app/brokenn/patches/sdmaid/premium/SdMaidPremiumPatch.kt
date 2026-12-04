package app.brokenn.patches.sdmaid.premium

import app.brokenn.patches.sdmaid.shared.Constants.COMPATIBILITY_SDMAID
import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.bytecodePatch

/**
 * SD Maid keeps its licence in a small `e8.i` model with five implementations, and every
 * feature and screen consults it through `e8.h.b(licence)`. Instead of chasing the individual
 * "Requires SD Maid Pro" screens, every licence source is forced to report Pro, so the app
 * believes it owns a lifetime licence whichever implementation was constructed.
 *
 * The account-backed model (`AccountData`) is handled separately: its `b()` set is what both
 * `c()` and the version tag in the header read, so the Pro licences are injected at the
 * source. Nothing else is touched, so the Unlocker app is never required or referenced.
 */
@Suppress("unused")
val sdMaidPremiumPatch = bytecodePatch(
    name = "Unlock Premium",
    description = "Unlocks all Pro features without requiring the separate Unlocker app."
) {
    compatibleWith(COMPATIBILITY_SDMAID)

    execute {
        // Feature gate every screen and the Scheduler ask first.
        UpgradeControlFingerprint.forceTrue()

        // Account licence: the Pro set feeds both c() and the header's version tag.
        AccountLicenceSetFingerprint.forceProLicences()
        AccountLicenceFingerprint.forceTrue()

        // The remaining licence sources: billing, grace period and the empty stub.
        StoreLicenceFingerprint.forceTrue()
        GraceLicenceFingerprint.forceTrue()
        NoLicenceFingerprint.forceTrue()
    }
}

/**
 * Prepends `return true` to a `()Z` method. All fingerprinted methods declare at least one
 * local, so `v0` is valid and the original body below never runs.
 */
private fun Fingerprint.forceTrue() = method.addInstructions(0, """
    const/4 v0, 0x1

    return v0
""")

/**
 * Replaces the licence set with every Pro licence. The original body only builds this set
 * from a successful account response, which never arrives without the Unlocker app.
 */
private fun Fingerprint.forceProLicences() = method.addInstructions(0, """
    new-instance v0, Ljava/util/HashSet;

    sget-object v1, Le8/c;->u:Ljava/util/List;

    invoke-direct {v0, v1}, Ljava/util/HashSet;-><init>(Ljava/util/Collection;)V

    return-object v0
""")
