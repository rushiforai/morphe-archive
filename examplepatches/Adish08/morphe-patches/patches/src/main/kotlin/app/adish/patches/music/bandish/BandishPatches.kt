package app.adish.patches.music.bandish

import app.adish.patches.shared.Constants.COMPATIBILITY_BANDISH
import app.adish.patches.shared.createGmsCoreSupportPatch
import app.morphe.patcher.Fingerprint
import app.morphe.patcher.patch.patch
import app.morphe.patcher.util.returnEarly

private const val SPOOFED_SIGNATURE_SHA1 = "afc2462eddcc1a03ab7a99d1cb8c7d6f2631db0a"

private object BandishBaseAdViewLoadAdFingerprint : Fingerprint(
    returnType = "V",
    strings = listOf("loadAd must be called on the main UI thread."),
)

private object BandishEntitlementInfoIsActiveFingerprint : Fingerprint(
    definingClass = "Lcom/revenuecat/purchases/EntitlementInfo;",
    name = "isActive",
    returnType = "Z",
    parameters = listOf(),
)

@Suppress("unused")
val unlockBandishPremiumPatch = patch(
    name = "Unlock Premium",
    description = "Disables AdMob banner ads and enables RevenueCat entitlements when present in Bandish.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_BANDISH)

    execute {
        BandishBaseAdViewLoadAdFingerprint.method.returnEarly()
        runCatching { BandishEntitlementInfoIsActiveFingerprint.method }.getOrNull()?.returnEarly(true)
    }
}

@Suppress("unused")
val bandishGmsCorePatch = createGmsCoreSupportPatch(
    compatibility = COMPATIBILITY_BANDISH,
    spoofedSignatureSha1 = SPOOFED_SIGNATURE_SHA1,
)
