package app.template.patches.eyecon.ads

import app.morphe.patcher.Fingerprint
import com.android.tools.smali.dexlib2.AccessFlags

internal const val HOUSE_AD_ACTIVITY = "Lcom/instabridge/houseads/HouseAdInterstitialActivity;"

// The ad-free phase check: true while the server-set "duration_without_ads_v2" window is running.
// The app-open, interstitial and rewarded preloader starts and the banner/native builders ask it.
internal object AdFreePhaseFingerprint : Fingerprint(
    returnType = "Z",
    parameters = listOf(),
    strings = listOf("duration_without_ads_v2"),
    custom = { method, _ -> AccessFlags.STATIC.isSet(method.accessFlags) },
)

// Same shape for the popup and after-call ads ("duration_without_popup_and_aftercall"). The remote
// config defaults map also holds the string but returns a HashMap, so the Z return type excludes it.
internal object PopupAfterCallAdFreeFingerprint : Fingerprint(
    returnType = "Z",
    parameters = listOf(),
    strings = listOf("duration_without_popup_and_aftercall"),
    custom = { method, _ -> AccessFlags.STATIC.isSet(method.accessFlags) },
)

// Instabridge ad loader (the in-call popup and native mediation ads): init, with its
// "ensureIsInitialized" fallback and the "use_IB_ad_loading" switch.
internal object InstabridgeLoaderInitFingerprint : Fingerprint(
    returnType = "V",
    parameters = listOf("Landroid/content/Context;"),
    strings = listOf("ensureIsInitialized", "use_IB_ad_loading"),
)

// Instabridge ad loader: queues a native ad load for a placement ("ad_load_nativemed").
internal object InstabridgeLoaderLoadFingerprint : Fingerprint(
    returnType = "V",
    parameters = listOf("Ljava/lang/String;"),
    strings = listOf("ad_load_nativemed"),
)

// The in-call popup ad entry (scene id): logs "showAdIfNeeded canceled, not IN_CALL_SCENE" and
// otherwise inflates and fills the ad slot of the call screen.
internal object InCallPopupAdFingerprint : Fingerprint(
    returnType = "V",
    parameters = listOf("I"),
    strings = listOf("showAdIfNeeded canceled, not IN_CALL_SCENE"),
)
