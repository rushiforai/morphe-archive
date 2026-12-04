package app.template.patches.notialarm.ads

import app.morphe.patcher.Fingerprint

/**
 * The developer's ad wrapper (com.soosu.nextgen.admobnative) keeps every class and method name; the
 * Google Mobile Ads SDK and UMP under it keep theirs as well.
 *
 * AdmobConsentManager.getCanRequestAds() is the consent answer (UMP canRequestAds) that the app's ad
 * gate (ow2, AppApplication.d()/b()/e()/f()/h()) and the splash / app-open flows all read.
 */
internal object CanRequestAdsFingerprint : Fingerprint(
    definingClass = "Lcom/soosu/nextgen/admobnative/AdmobConsentManager;",
    name = "getCanRequestAds",
    returnType = "Z",
    parameters = listOf(),
)

/**
 * The suspend function that runs the UMP consent flow and resolves to a Boolean (can request ads).
 * Its Kotlin signature is (Activity, boolean, long, Continuation) returning Object.
 */
internal object GatherConsentFingerprint : Fingerprint(
    definingClass = "Lcom/soosu/nextgen/admobnative/AdmobConsentManager;",
    name = "gatherConsent",
    returnType = "Ljava/lang/Object;",
    parameters = listOf("Landroid/app/Activity;", "Z", "J", "Lkotlin/coroutines/Continuation;"),
)
