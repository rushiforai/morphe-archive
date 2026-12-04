package app.template.patches.smartwod.ads

import app.morphe.patcher.Fingerprint

// react-native-google-mobile-ads' native modules. JS calls them through @ReactMethod, so React
// Native registers the classes and methods reflectively and R8 keeps their names (the Google
// Mobile Ads SDK classes underneath are renamed from 1.48.x on, so none of these anchors names one).
private const val RN = "Lio/invertase/googlemobileads/"
private const val PROMISE = "Lcom/facebook/react/bridge/Promise;"
private const val READABLE_MAP = "Lcom/facebook/react/bridge/ReadableMap;"
private const val MODULE = "${RN}ReactNativeGoogleMobileAdsModule;"

// JS mobileAds().initialize() lands here: it starts the SDK, resolves the JS promise from the
// listener, then calls setAppMuted(true).
object RnMobileAdsInitializeFingerprint : Fingerprint(
    definingClass = MODULE,
    name = "initialize",
    returnType = "V",
    parameters = listOf(PROMISE),
    custom = { method, _ -> method.implementation != null },
)

// setRequestConfiguration(map, promise): calls a MobileAds static that needs the SDK, then resolves.
object RnSetRequestConfigurationFingerprint : Fingerprint(
    definingClass = MODULE,
    name = "setRequestConfiguration",
    returnType = "V",
    parameters = listOf(READABLE_MAP, PROMISE),
    custom = { method, _ -> method.implementation != null },
)

// openAdInspector(promise): opens the SDK's ad inspector and settles the promise.
object RnOpenAdInspectorFingerprint : Fingerprint(
    definingClass = MODULE,
    name = "openAdInspector",
    returnType = "V",
    parameters = listOf(PROMISE),
    custom = { method, _ -> method.implementation != null },
)

// Fire-and-forget setters that forward to MobileAds statics, which throw when the SDK never ran.
object RnSetAppMutedFingerprint : Fingerprint(
    definingClass = MODULE,
    name = "setAppMuted",
    returnType = "V",
    parameters = listOf("Z"),
    custom = { method, _ -> method.implementation != null },
)

object RnSetAppVolumeFingerprint : Fingerprint(
    definingClass = MODULE,
    name = "setAppVolume",
    returnType = "V",
    parameters = listOf("F"),
    custom = { method, _ -> method.implementation != null },
)

object RnOpenDebugMenuFingerprint : Fingerprint(
    definingClass = MODULE,
    name = "openDebugMenu",
    returnType = "V",
    parameters = listOf("Ljava/lang/String;"),
    custom = { method, _ -> method.implementation != null },
)

// Shared base of the interstitial / app open / rewarded / rewarded interstitial modules: their
// xxxLoad and xxxShow @ReactMethods all forward to these two final methods.
object RnFullScreenLoadFingerprint : Fingerprint(
    definingClass = "${RN}ReactNativeGoogleMobileAdsFullScreenAdModule;",
    name = "load",
    returnType = "V",
    parameters = listOf("I", "Ljava/lang/String;", READABLE_MAP),
    custom = { method, _ -> method.implementation != null },
)

object RnFullScreenShowFingerprint : Fingerprint(
    definingClass = "${RN}ReactNativeGoogleMobileAdsFullScreenAdModule;",
    name = "show",
    returnType = "V",
    parameters = listOf("I", "Ljava/lang/String;", READABLE_MAP, PROMISE),
    custom = { method, _ -> method.implementation != null },
)

// Native ad load(adUnitId, requestOptions, promise).
object RnNativeAdLoadFingerprint : Fingerprint(
    definingClass = "${RN}ReactNativeGoogleMobileAdsNativeModule;",
    name = "load",
    returnType = "V",
    parameters = listOf("Ljava/lang/String;", READABLE_MAP, PROMISE),
    custom = { method, _ -> method.implementation != null },
)

// Banner view manager: every ad request goes through its single-parameter requestAd(view).
object RnBannerRequestAdFingerprint : Fingerprint(
    definingClass = "${RN}ReactNativeGoogleMobileAdsBannerAdViewManager;",
    name = "requestAd",
    returnType = "V",
    custom = { method, _ -> method.implementation != null && method.parameterTypes.size == 1 },
)
