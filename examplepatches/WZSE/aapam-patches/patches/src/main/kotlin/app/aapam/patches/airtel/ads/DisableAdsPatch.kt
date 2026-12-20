package app.aapam.patches.airtel.ads

import app.aapam.patches.airtel.shared.Constants
import app.aapam.patches.airtel.shared.InitAirtelAdsSdkFingerprint
import app.aapam.patches.airtel.shared.PlaybackItemAdConfigFingerprint
import app.aapam.patches.airtel.shared.PlaybackItemAdsAllowedFingerprint
import app.aapam.patches.airtel.shared.PlaybackItemAdsMetaFingerprint
import app.aapam.patches.airtel.shared.PlaybackItemImaConfigFingerprint
import app.aapam.patches.airtel.shared.SaveAdsConfigDataFingerprint
import app.morphe.patcher.patch.patch
import app.morphe.patcher.util.returnEarly

@Suppress("unused")
val disableAdsPatch = patch(
    name = "Disable video and banner ads",
    description = "Disables Airtel Ads SDK initialization, Live TV/DTH ad eligibility, and " +
        "in-stream VAST/VMAP/IMA/DAI ad playback in Airtel Xstream Play.",
) {
    compatibleWith(Constants.COMPATIBILITY_AIRTEL_TV)

    execute {
        SaveAdsConfigDataFingerprint.method.returnEarly()
        InitAirtelAdsSdkFingerprint.method.returnEarly()

        // Short-circuit all (String)Z ad eligibility checks on the ATVPlayer class.
        InitAirtelAdsSdkFingerprint.classDef.methods
            .filter { it.parameterTypes == listOf("Ljava/lang/String;") && it.returnType == "Z" }
            .forEach { it.returnEarly(false) }

        // Clear per-item ad metadata so ContentPlayer bypasses pre/mid/post-roll and DAI setup.
        listOf(
            PlaybackItemAdsAllowedFingerprint,
            PlaybackItemAdConfigFingerprint,
            PlaybackItemAdsMetaFingerprint,
            PlaybackItemImaConfigFingerprint,
        ).forEach { it.method.returnEarly(null) }
    }
}
