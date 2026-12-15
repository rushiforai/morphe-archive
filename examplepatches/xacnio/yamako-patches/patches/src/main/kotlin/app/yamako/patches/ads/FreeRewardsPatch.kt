package app.yamako.patches.ads

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.patch.intOption
import app.morphe.patcher.patch.patch
import app.morphe.patcher.util.returnEarly

private const val GMS = "Lcom/google/android/gms/ads"
private const val MAX = "Lcom/applovin/mediation/ads"

@Suppress("unused")
val freeRewardsPatch = patch(
    name = "Free rewards",
    description = "Rewarded ads of AdMob, Unity Ads and AppLovin MAX give their reward without showing an ad. " +
        "Does not work when the app's server checks the ad was watched. " +
        "Online games may ban accounts for this.",
    default = false,
) {
    extendWith("extensions/ads.mpe")

    val rewardAmount by intOption(
        key = "rewardAmount",
        default = 10,
        values = mapOf("1" to 1, "10" to 10, "100" to 100),
        title = "Reward amount",
        description = "The amount the app is told it earned. Many apps use their own amount instead.",
        required = true,
    )

    execute {
        var hooks = 0
        hooks += hook(
            "$GMS/rewarded/RewardedAd;", "load",
            fakeLoad("$GMS/rewarded/RewardedAdLoadCallback;", "admobRewarded"),
        )
        hooks += hook(
            "$GMS/rewardedinterstitial/RewardedInterstitialAd;", "load",
            fakeLoad("$GMS/rewardedinterstitial/RewardedInterstitialAdLoadCallback;", "admobRewardedInterstitial"),
        )
        for (ad in listOf("$MAX/MaxRewardedAd;", "$MAX/MaxRewardedInterstitialAd;")) {
            hooks += maxHooks(ad)
        }
        if (hooks == 0) log.warning("No supported rewarded ads found in this app")
    }

    finalize {
        // Unity Ads shows report "completed" instead of "skipped".
        Fingerprint(definingClass = ADS, name = "rewards").method.returnEarly(true)
        Fingerprint(definingClass = ADS, name = "rewardAmount").method.returnEarly(rewardAmount!!)
    }
}
