package app.zdrgon.patches.wordswithfriends.misc

import app.morphe.patcher.Fingerprint
import com.android.tools.smali.dexlib2.AccessFlags

object InterstitialLoadFingerprint : Fingerprint(
    definingClass = "Lcom/zynga/sdk/mobileads/InterstitialController;",
    name = "loadAd",
    returnType = "V",
    parameters = listOf(),
    accessFlags = listOf(AccessFlags.PROTECTED),
)

object InterstitialShowFingerprint : Fingerprint(
    definingClass = "Lcom/zynga/sdk/mobileads/InterstitialController;",
    name = "show",
    returnType = "V",
    parameters = listOf("Ljava/lang/String;"),
    accessFlags = listOf(AccessFlags.PUBLIC),
)

object InterstitialShowWithFlagFingerprint : Fingerprint(
    definingClass = "Lcom/zynga/sdk/mobileads/InterstitialController;",
    name = "show",
    returnType = "V",
    parameters = listOf("Ljava/lang/String;", "Z"),
    accessFlags = listOf(AccessFlags.PUBLIC),
)

object InterstitialShowFlagFirstFingerprint : Fingerprint(
    definingClass = "Lcom/zynga/sdk/mobileads/InterstitialController;",
    name = "show",
    returnType = "V",
    parameters = listOf("Z", "Ljava/lang/String;"),
    accessFlags = listOf(AccessFlags.PUBLIC),
)

object InterstitialShowActivityFingerprint : Fingerprint(
    definingClass = "Lcom/zynga/sdk/mobileads/InterstitialController;",
    name = "show",
    returnType = "V",
    parameters = listOf("Landroid/app/Activity;", "Ljava/lang/String;"),
    accessFlags = listOf(AccessFlags.PUBLIC),
)

object ParallelInterstitialShowFingerprint : Fingerprint(
    definingClass = "Lcom/zynga/sdk/mobileads/ParallelInterstitialController;",
    name = "show",
    returnType = "V",
    parameters = listOf("Ljava/lang/String;"),
    accessFlags = listOf(AccessFlags.PUBLIC),
)

object ParallelInterstitialShowWithFlagFingerprint : Fingerprint(
    definingClass = "Lcom/zynga/sdk/mobileads/ParallelInterstitialController;",
    name = "show",
    returnType = "V",
    parameters = listOf("Ljava/lang/String;", "Z"),
    accessFlags = listOf(AccessFlags.PUBLIC),
)

object ParallelInterstitialShowFlagFirstFingerprint : Fingerprint(
    definingClass = "Lcom/zynga/sdk/mobileads/ParallelInterstitialController;",
    name = "show",
    returnType = "V",
    parameters = listOf("Z", "Ljava/lang/String;"),
    accessFlags = listOf(AccessFlags.PUBLIC),
)

object ParallelInterstitialPrecacheFingerprint : Fingerprint(
    definingClass = "Lcom/zynga/sdk/mobileads/ParallelInterstitialController;",
    name = "precache",
    returnType = "V",
    parameters = listOf(),
    accessFlags = listOf(AccessFlags.PUBLIC),
)

object PrestitialPrecacheFingerprint : Fingerprint(
    definingClass = "Lcom/zynga/sdk/mobileads/PrestitialController;",
    name = "precache",
    returnType = "V",
    parameters = listOf(),
    accessFlags = listOf(AccessFlags.PUBLIC),
)

object PrestitialShowIfAvailableFingerprint : Fingerprint(
    definingClass = "Lcom/zynga/sdk/mobileads/PrestitialController;",
    name = "showIfAvailable",
    returnType = "V",
    parameters = listOf(),
    accessFlags = listOf(AccessFlags.PUBLIC),
)

object PrestitialShouldShowAdFingerprint : Fingerprint(
    definingClass = "Lcom/zynga/sdk/mobileads/PrestitialController;",
    name = "shouldShowAd",
    returnType = "Z",
    parameters = listOf(),
    accessFlags = listOf(AccessFlags.PROTECTED),
)

object BannerLoadFingerprint : Fingerprint(
    definingClass = "Lcom/zynga/sdk/mobileads/BaseBannerController;",
    name = "loadAd",
    returnType = "V",
    parameters = listOf(),
    accessFlags = listOf(AccessFlags.PROTECTED),
)

object InGameLoadFingerprint : Fingerprint(
    definingClass = "Lcom/zynga/sdk/mobileads/ZyngaInGameController;",
    name = "loadAd",
    returnType = "V",
    parameters = listOf("Z"),
    accessFlags = listOf(AccessFlags.PUBLIC),
)

object InGameLoadNextFingerprint : Fingerprint(
    definingClass = "Lcom/zynga/sdk/mobileads/ZyngaInGameController;",
    name = "loadNextAvailableAd",
    returnType = "V",
    parameters = listOf(),
    accessFlags = listOf(AccessFlags.PUBLIC),
)

object CustomContentLoadFingerprint : Fingerprint(
    definingClass = "Lcom/zynga/sdk/mobileads/customcontent/CustomContentController;",
    name = "loadCustomContent",
    returnType = "V",
    parameters = listOf(),
    accessFlags = listOf(AccessFlags.PUBLIC),
)

object MaxInterstitialLoadFingerprint : Fingerprint(
    definingClass = "Lcom/applovin/mediation/ads/MaxInterstitialAd;",
    name = "loadAd",
    returnType = "V",
    parameters = listOf(),
    accessFlags = listOf(AccessFlags.PUBLIC),
)

object MaxRewardedLoadFingerprint : Fingerprint(
    definingClass = "Lcom/applovin/mediation/ads/MaxRewardedAd;",
    name = "loadAd",
    returnType = "V",
    parameters = listOf(),
    accessFlags = listOf(AccessFlags.PUBLIC),
)

object MaxBannerLoadFingerprint : Fingerprint(
    definingClass = "Lcom/applovin/mediation/ads/MaxAdView;",
    name = "loadAd",
    returnType = "V",
    parameters = listOf(),
    accessFlags = listOf(AccessFlags.PUBLIC),
)

object MaxAppOpenLoadFingerprint : Fingerprint(
    definingClass = "Lcom/applovin/mediation/ads/MaxAppOpenAd;",
    name = "loadAd",
    returnType = "V",
    parameters = listOf(),
    accessFlags = listOf(AccessFlags.PUBLIC),
)

object AdMobInterstitialLoadFingerprint : Fingerprint(
    definingClass = "Lcom/google/android/gms/ads/interstitial/InterstitialAd;",
    name = "load",
    returnType = "V",
    parameters = listOf(
        "Landroid/content/Context;",
        "Ljava/lang/String;",
        "Lcom/google/android/gms/ads/AdRequest;",
        "Lcom/google/android/gms/ads/interstitial/InterstitialAdLoadCallback;",
    ),
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.STATIC),
)

object AdMobRewardedLoadFingerprint : Fingerprint(
    definingClass = "Lcom/google/android/gms/ads/rewarded/RewardedAd;",
    name = "load",
    returnType = "V",
    parameters = listOf(
        "Landroid/content/Context;",
        "Ljava/lang/String;",
        "Lcom/google/android/gms/ads/AdRequest;",
        "Lcom/google/android/gms/ads/rewarded/RewardedAdLoadCallback;",
    ),
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.STATIC),
)

object AdMobRewardedManagerLoadFingerprint : Fingerprint(
    definingClass = "Lcom/google/android/gms/ads/rewarded/RewardedAd;",
    name = "load",
    returnType = "V",
    parameters = listOf(
        "Landroid/content/Context;",
        "Ljava/lang/String;",
        "Lcom/google/android/gms/ads/admanager/AdManagerAdRequest;",
        "Lcom/google/android/gms/ads/rewarded/RewardedAdLoadCallback;",
    ),
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.STATIC),
)

object AdMobBannerLoadFingerprint : Fingerprint(
    definingClass = "Lcom/google/android/gms/ads/BaseAdView;",
    name = "loadAd",
    returnType = "V",
    parameters = listOf("Lcom/google/android/gms/ads/AdRequest;"),
    accessFlags = listOf(AccessFlags.PUBLIC),
)
