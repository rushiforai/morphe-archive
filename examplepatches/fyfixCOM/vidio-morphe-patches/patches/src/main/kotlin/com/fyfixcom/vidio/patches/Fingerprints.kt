package com.fyfixcom.vidio.patches

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.methodCall
import app.morphe.patcher.string

/**
 * MediaItemCreator.setupAds(MediaItem.Builder, Ad) — the single choke point where
 * an ad tag URL gets attached to a player media item (pre-roll / mid-roll / live).
 * Identified by the log line it writes right before attaching the ads configuration.
 */
object SetupAdsFingerprint : Fingerprint(
    definingClass = "Lcom/kmklabs/vidioplayer/internal/MediaItemCreator;",
    name = "setupAds",
    returnType = "Lceb${'$'}b;",
    parameters = listOf("Lceb${'$'}b;", "Lcom/kmklabs/vidioplayer/api/Ad;"),
    filters = listOf(
        string("Setting up Ads for media item"),
    ),
)

/**
 * com.google.android.gms.ads.AdView.loadAd(AdRequest) (obfuscated as `g`) —
 * the banner load entry every AdMob banner in the app funnels through
 * (BannerAdView, SideAdManager, overlay ads). Delegates to the internal
 * AdViewDelegate (`l0.j`).
 */
object AdViewLoadFingerprint : Fingerprint(
    definingClass = "Lcom/google/android/gms/ads/c;",
    name = "g",
    returnType = "V",
    parameters = listOf("Lha;"),
    filters = listOf(
        methodCall(
            definingClass = "Lcom/google/android/gms/ads/internal/client/l0;",
            name = "j",
        ),
    ),
)

/**
 * AdManagerAdView.loadAd(AdManagerAdRequest) (obfuscated as `m`) —
 * the Google Ad Manager banner load entry. Delegates to `l0.o`.
 */
object AdManagerAdViewLoadFingerprint : Fingerprint(
    definingClass = "Lcom/google/android/gms/ads/admanager/AdManagerAdView;",
    name = "m",
    returnType = "V",
    parameters = listOf("Lw50;"),
    filters = listOf(
        methodCall(
            definingClass = "Lcom/google/android/gms/ads/internal/client/l0;",
            name = "o",
        ),
    ),
)

/**
 * The suspend function that loads the below-player native ad
 * (AdLoader.Builder → build → loadAd for a NativeAd). It is only called from
 * the below-player ad flow, so parking it means no native ad is ever requested.
 * Identified by the NativeAd type-descriptor string it passes around.
 */
object NativeAdLoadFingerprint : Fingerprint(
    definingClass = "Lv88;",
    name = "a",
    returnType = "Ljava/lang/Object;",
    parameters = listOf(
        "Ljava/lang/String;",
        "Ljava/util/List;",
        "Ljava/lang/String;",
        "Ljava/lang/String;",
        "Li04;",
    ),
    filters = listOf(
        // AdLoader.Builder.build() — the point where the native AdLoader is constructed.
        methodCall(
            definingClass = "Lcom/google/android/gms/ads/b${'$'}a;",
            name = "a",
        ),
    ),
)

/**
 * cce.a() — shows the "Rate us" bottom sheet after a successful payment
 * (bundle argument "condition.key" = "success_payment").
 */
object RatePopupAfterPaymentFingerprint : Fingerprint(
    definingClass = "Lcce;",
    name = "a",
    returnType = "V",
    parameters = listOf(),
    filters = listOf(
        string("success_payment"),
    ),
)

/**
 * MainActivity's rating prompt controller method A() — shows the same
 * "Rate us" bottom sheet on the home screen when its condition flag allows it.
 */
object MainActivityRatePromptFingerprint : Fingerprint(
    definingClass = "Lcom/vidio/android/v4/main/j;",
    name = "A",
    returnType = "V",
    parameters = listOf(),
    filters = listOf(
        string("condition.key"),
    ),
)

/**
 * Whisper's telemetry sink (`jbl` implements `Tracker`): every ad-scene event
 * (`sendEvent`) and screen view (`sendScreenView`) funnels through the private
 * helper `a(String, Map)`, which wraps the payload in a `txd` and hands it to
 * the publisher (`tfg.e`). No-oping the two public Tracker methods keeps
 * scene/content gating (`Api.getContentScene`, `isShowAllowed`) untouched —
 * only tracking is cut.
 */
object WhisperSendEventFingerprint : Fingerprint(
    definingClass = "Ljbl;",
    name = "sendEvent",
    returnType = "V",
    parameters = listOf("Ljava/lang/String;", "Ljava/util/Map;"),
)

object WhisperSendScreenViewFingerprint : Fingerprint(
    definingClass = "Ljbl;",
    name = "sendScreenView",
    returnType = "V",
    parameters = listOf("Ljava/util/Map;"),
)

/**
 * FirebaseAnalytics.logEvent(String, Bundle) — public API kept by R8
 * (`public final a(String, Bundle)`), delegates to Scion `n3o.l`.
 */
object FirebaseLogEventFingerprint : Fingerprint(
    definingClass = "Lcom/google/firebase/analytics/FirebaseAnalytics;",
    name = "a",
    returnType = "V",
    parameters = listOf("Ljava/lang/String;", "Landroid/os/Bundle;"),
)

/**
 * FirebaseAnalytics.setCurrentScreen — kept name, fires screen_view events.
 */
object FirebaseCurrentScreenFingerprint : Fingerprint(
    definingClass = "Lcom/google/firebase/analytics/FirebaseAnalytics;",
    name = "setCurrentScreen",
    returnType = "V",
    parameters = listOf(
        "Landroid/app/Activity;",
        "Ljava/lang/String;",
        "Ljava/lang/String;",
    ),
)

/**
 * GMS measurement upload job — manifest-declared class, name kept by R8.
 * Returning false means "no work to do", so the scheduler never starts an
 * upload pass and no analytics batch leaves the device.
 */
object AnalyticsJobServiceFingerprint : Fingerprint(
    definingClass = "Lcom/google/android/gms/measurement/AppMeasurementJobService;",
    name = "onStartJob",
    returnType = "Z",
    parameters = listOf("Landroid/app/job/JobParameters;"),
)

/**
 * GMS measurement sticky service — same story: report START_NOT_STICKY and
 * skip the scheduling hook, so queued events are never flushed.
 */
object AnalyticsServiceFingerprint : Fingerprint(
    definingClass = "Lcom/google/android/gms/measurement/AppMeasurementService;",
    name = "onStartCommand",
    returnType = "I",
    parameters = listOf(
        "Landroid/content/Intent;",
        "I",
        "I",
    ),
)

/**
 * kx1.invokeSuspend — the only code that makes the player's shopping button
 * visible (XML default is `gone`) and attaches its click listener.
 */
object PlayerShoppingButtonFingerprint : Fingerprint(
    definingClass = "Lkx1;",
    name = "invokeSuspend",
    returnType = "Ljava/lang/Object;",
    parameters = listOf("Ljava/lang/Object;"),
)

/**
 * hx1.invokeSuspend — watch-page dispatcher that scans the fluid component
 * list for the ShoppingBanner (`FluidComponent$m`) and hands it to `oug.z`.
 */
object ShoppingBannerDispatchFingerprint : Fingerprint(
    definingClass = "Lhx1;",
    name = "invokeSuspend",
    returnType = "Ljava/lang/Object;",
    parameters = listOf("Ljava/lang/Object;"),
)

/**
 * oug.z(FluidComponent$m) — populates the banner state and launches the
 * loader/tracker coroutine for the shopping banner.
 */
object ShoppingBannerStateFingerprint : Fingerprint(
    definingClass = "Loug;",
    name = "z",
    returnType = "V",
    parameters = listOf("Lcom/vidio/android/fluid/watchpage/domain/FluidComponent${'$'}m;"),
)

/**
 * lug.a — the shopping banner Composable itself (called from the fluid
 * renderer `i5l` and its remembered lambda `kug`). Emitting nothing hides
 * the banner — promos and ads included — on every surface.
 */
object ShoppingBannerComposableFingerprint : Fingerprint(
    definingClass = "Llug;",
    name = "a",
    returnType = "V",
    parameters = listOf(
        "J",
        "Lkotlin/jvm/functions/Function1;",
        "Ljava/lang/String;",
        "Lwrb;",
        "Loug;",
        "Landroidx/compose/runtime/c;",
        "I",
    ),
)

/**
 * ppe.d() — supplies the literal "shopping-route" used by navigation guards.
 */
object ShoppingRouteFingerprint : Fingerprint(
    definingClass = "Lppe;",
    name = "d",
    returnType = "Ljava/lang/String;",
    parameters = listOf(),
)

/**
 * cd7.n(Hu0, EngagementEntryPoint) — games-capsule handler that navigates
 * to the shopping route when the entry point asks for it.
 */
object CapsuleShoppingRouteFingerprint : Fingerprint(
    definingClass = "Lcd7;",
    name = "n",
    returnType = "V",
    parameters = listOf(
        "Lhu0;",
        "Lcom/vidio/android/games/capsule/EngagementEntryPoint;",
    ),
)
