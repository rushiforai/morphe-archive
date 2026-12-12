package app.ghostknow.patches.openrice

import app.morphe.patcher.Fingerprint
import com.android.tools.smali.dexlib2.AccessFlags

/**
 * GoogleAdsManager.showInterstitial() — the single entry point for full-screen ads.
 *
 * OpenRice mediates full-screen ads through TradPlus, falling back to Google DFP.
 * Every full-screen ad request in the app (the splash ad on OpenRiceSuperActivity /
 * OpenRiceSuperFragment and the in-app interstitials) funnels through this one method,
 * which either loads a TradPlus TPInterstitial or, when the unit is unknown, a DFP
 * AdManagerInterstitialAd. The method is obfuscated to CoroutineDebuggingKt by the
 * compiler, but the class name and the 6-argument signature (Activity, ad unit id,
 * int, boolean, HashMap, Callback) are stable.
 *
 * Early-returning here stops both the TradPlus and the DFP full-screen path, so no
 * interstitial is ever loaded or shown.
 *
 * Original signature:
 *     public final void CoroutineDebuggingKt(Activity, String, int, boolean, HashMap, Callback)
 */
internal object ShowInterstitialFingerprint : Fingerprint(
    definingClass = "Lcom/openrice/android/ads/GoogleAdsManager;",
    name = "CoroutineDebuggingKt",
    accessFlags = listOf(AccessFlags.PUBLIC),
    returnType = "V",
    parameters = listOf(
        "Landroid/app/Activity;",
        "Ljava/lang/String;",
        "I",
        "Z",
        "Ljava/util/HashMap;",
        "Lcom/openrice/android/callback/Callback;",
    ),
)

/**
 * GoogleAdsManager.loadBanner() — the banner/inline-ad loader.
 *
 * Loads a TradPlus TPBanner into the given LinearLayout, or a DFP AdManagerAdView when
 * the TradPlus unit is unknown. This is the only concrete implementation of the abstract
 * AdsManager.chz_ banner hook, reached from AdsManager.chr_ (which ADListItem and the
 * search adapters call). Obfuscated name is chz_.
 *
 * Early-returning here stops inline banners from rendering and skips the ad network
 * request entirely.
 *
 * Original signature:
 *     public final void chz_(Context, LinearLayout, String, SearchConditionObject, int, boolean, Callback, HashMap)
 */
internal object LoadBannerFingerprint : Fingerprint(
    definingClass = "Lcom/openrice/android/ads/GoogleAdsManager;",
    name = "chz_",
    accessFlags = listOf(AccessFlags.PUBLIC),
    returnType = "V",
    parameters = listOf(
        "Landroid/content/Context;",
        "Landroid/widget/LinearLayout;",
        "Ljava/lang/String;",
        "Lcom/openrice/android/network/models/SearchConditionObject;",
        "I",
        "Z",
        "Lcom/openrice/android/callback/Callback;",
        "Ljava/util/HashMap;",
    ),
)

/**
 * AdsManager.loadBanner() — the base banner dispatcher.
 *
 * The abstract AdsManager.chr_ hook that ADListItem (the in-feed ad row) and the
 * search/reel adapters call. It appends a "_test" suffix on staging builds, consults
 * the AdsFallbackProvider, then delegates to the concrete chz_ loader above. Early
 * returning here suppresses the in-feed ad row content as well, so the RecyclerView
 * ad item renders an empty (zero-height) container instead of an ad.
 *
 * Obfuscated name is chr_.
 *
 * Original signature:
 *     public final void chr_(Context, LinearLayout, String, SearchConditionObject, int, boolean, Callback, HashMap)
 */
internal object AdsManagerLoadBannerFingerprint : Fingerprint(
    definingClass = "Lcom/openrice/android/ads/AdsManager;",
    name = "chr_",
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.FINAL),
    returnType = "V",
    parameters = listOf(
        "Landroid/content/Context;",
        "Landroid/widget/LinearLayout;",
        "Ljava/lang/String;",
        "Lcom/openrice/android/network/models/SearchConditionObject;",
        "I",
        "Z",
        "Lcom/openrice/android/callback/Callback;",
        "Ljava/util/HashMap;",
    ),
)
