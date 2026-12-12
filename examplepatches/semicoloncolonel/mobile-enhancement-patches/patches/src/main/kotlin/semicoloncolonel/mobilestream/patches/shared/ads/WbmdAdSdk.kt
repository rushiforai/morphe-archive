package semicoloncolonel.mobilestream.patches.shared.ads

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.BytecodePatchContext

// ─────────────────────────────────────────────────────────────────────────────
// WebMD's ad SDK (com.wbmd.ads), shared by Medscape 13.5.0 and WebMD 11.37.1.
//
// Every banner, native, and full-screen ad in both apps is requested through
// AdManager: loadAd(...) ends in performLoadAd (banner and native slots) or
// performInterstitialAdLoad (full-screen ads), and these are the only callers
// of Google Ad Manager's load methods. Both now report a failed ad at once,
// the same way AdManager reports a no-fill: a new AdContainer with status
// "failed" and code -99, sent to the slot's IAdListener.onAdFailed. Each slot
// then takes the path it already takes when no ad is served.
// ─────────────────────────────────────────────────────────────────────────────

private const val AD_MANAGER = "Lcom/wbmd/ads/manager/AdManager;"
private const val AD_LISTENER = "Lcom/wbmd/ads/manager/IAdListener;"
private const val AD_REQUEST = "Lcom/wbmd/ads/model/WBMDAdRequest;"

internal object WbmdPerformLoadAdFingerprint : Fingerprint(
    definingClass = AD_MANAGER,
    name = "performLoadAd",
    returnType = "V",
    parameters = listOf("Landroid/content/Context;", AD_REQUEST, "Landroid/os/Bundle;", AD_LISTENER),
)

internal object WbmdPerformInterstitialAdLoadFingerprint : Fingerprint(
    definingClass = AD_MANAGER,
    name = "performInterstitialAdLoad",
    returnType = "V",
    parameters = listOf("Landroid/content/Context;", AD_REQUEST, AD_LISTENER),
)

/**
 * Smali that reports a failed ad to the listener in [listener] and returns.
 * Uses v0 to v2 and overwrites p1 (the Context), which is not used after it.
 */
private fun failAd(listener: String) = """
    if-eqz $listener, :no_listener
    new-instance v0, Lcom/wbmd/ads/model/AdContainer;
    sget-object v1, Lcom/wbmd/ads/model/AdStatus;->failed:Lcom/wbmd/ads/model/AdStatus;
    const/4 v2, 0x2
    const/4 p1, 0x0
    invoke-direct {v0, v1, p1, v2, p1}, Lcom/wbmd/ads/model/AdContainer;-><init>(Lcom/wbmd/ads/model/AdStatus;Lcom/wbmd/ads/model/WBMDAd;ILkotlin/jvm/internal/DefaultConstructorMarker;)V
    const/16 v1, -0x63
    invoke-interface {$listener, v0, v1}, $AD_LISTENER->onAdFailed(Lcom/wbmd/ads/model/AdContainer;I)V
    :no_listener
    return-void
"""

internal fun BytecodePatchContext.skipWbmdAds() {
    WbmdPerformLoadAdFingerprint.method.addInstructions(0, failAd("p4"))
    WbmdPerformInterstitialAdLoadFingerprint.method.addInstructions(0, failAd("p3"))
}
