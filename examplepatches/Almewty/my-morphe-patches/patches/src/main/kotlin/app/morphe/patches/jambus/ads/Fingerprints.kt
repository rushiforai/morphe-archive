package app.morphe.patches.jambus.ads

import app.morphe.patcher.Fingerprint

/*
 * The native game asks for every ad through the static Java bridge AdUtils
 * (hidden in the com.facebook.appevents.a package), which hands it to one
 * AdAdapter per ad network (AppLovin MAX, AdMob, Unity, ironSource, ...).
 * The native game only offers an ad once AdUtils reported it loaded.
 */
private const val AD_UTILS = "Lcom/facebook/appevents/a/AdUtils;"

/** AdUtils.preload(String adapterKey): loads an ad of any type. */
object PreloadFingerprint : Fingerprint(
    definingClass = AD_UTILS,
    name = "preload",
    returnType = "V",
    parameters = listOf("Ljava/lang/String;"),
)

/** AdUtils.preload(String adapterKey, String extra): the same, with options. */
object PreloadWithExtraFingerprint : Fingerprint(
    definingClass = AD_UTILS,
    name = "preload",
    returnType = "V",
    parameters = listOf("Ljava/lang/String;", "Ljava/lang/String;"),
)

/** AdUtils.show(String adapterKey): shows an interstitial. */
object ShowInterstitialFingerprint : Fingerprint(
    definingClass = AD_UTILS,
    name = "show",
    returnType = "V",
    parameters = listOf("Ljava/lang/String;"),
)

/** AdUtils.showBanner(String adapterKey). */
object ShowBannerFingerprint : Fingerprint(
    definingClass = AD_UTILS,
    name = "showBanner",
    returnType = "V",
    parameters = listOf("Ljava/lang/String;"),
)

/** AdUtils.showWithAlpha(String adapterKey, float alpha): shows a native ad. */
object ShowWithAlphaFingerprint : Fingerprint(
    definingClass = AD_UTILS,
    name = "showWithAlpha",
    returnType = "V",
    parameters = listOf("Ljava/lang/String;", "F"),
)

/** AdUtils.showRewarded(String adapterKey, long lifecycleId). */
object ShowRewardedFingerprint : Fingerprint(
    definingClass = AD_UTILS,
    name = "showRewarded",
    returnType = "V",
    parameters = listOf("Ljava/lang/String;", "J"),
)
