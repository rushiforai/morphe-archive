package app.morphe.patches.nicovideo.ads

import app.morphe.patcher.Fingerprint

/**
 * The app's own "which ForceSkip type does this IMA ad get?" decision.
 * Verified in jp.nicovideo.android 9.20.0 (485), classes5.dex:
 *   public static Lu1a; qp8.j(com.google.ads.interactivemedia.v3.api.Ad)
 * Lu1a: NORMAL_FORCE_SKIP("2", true), NICO_ADS_FORCE_SKIP("3", true) = field d,
 *       NOT_FORCE_SKIPPABLE("0", false) = field e.
 */
object ForceSkipTypeFingerprint : Fingerprint(
    definingClass = "Lqp8;",
    name = "j",
    returnType = "Lu1a;",
    parameters = listOf("Lcom/google/ads/interactivemedia/v3/api/Ad;"),
)

/**
 * Premium entitlement check used by the settings state (SettingViewModel):
 *   w6.e(Continuation): reads the account profile (lh4) and returns
 *   Boolean(profile.isPremium-like flag g).
 * Returning true makes the settings treat the user as premium, which is
 * what gates the background-play invitation (and the PiP availability flag
 * computed in the same state update).
 * Verified in 9.20.0 (485), classes5.dex.
 */
object PremiumCheckFingerprint : Fingerprint(
    definingClass = "Lw6;",
    name = "e",
    returnType = "Ljava/lang/Object;",
    parameters = listOf("Led1;"),
)

/**
 * App entry point for the startup-toast patch.
 * NicovideoApplication.onCreate has 8 registers (1 used by `this`),
 * so v0/v1 are safe scratch registers at the method head.
 * Verified in 9.20.0 (485), classes5.dex.
 */
object ApplicationOnCreateFingerprint : Fingerprint(
    definingClass = "Ljp/nicovideo/android/NicovideoApplication;",
    name = "onCreate",
    returnType = "V",
    parameters = listOf(),
)

/**
 * The ONLY place in the app that calls IMA's AdsLoader.requestAds():
 *   uy7.t()  (synthetic holder whose field `a` is the ad controller p1a)
 * It builds the AdsRequest from the VAST tag URL stored in the watch data
 * (s1a -> cz1.b) and calls requestAds at the very end. Returning early
 * here means no ad is ever requested, so no ad can play.
 * Verified in 9.20.0 (485), classes5.dex.
 */
object RequestAdsFingerprint : Fingerprint(
    definingClass = "Luy7;",
    name = "t",
    returnType = "V",
    parameters = listOf(),
)

/**
 * Gate for automatic PiP when the user leaves the app (home gesture):
 * MainProcessActivity.onUserLeaveHint already routes to
 * PictureInPictureDelegate.b() (enter PiP), but only when the callback
 * d96.g (baa<Boolean>) returns true. That callback reads
 *   b96.c() = "SDK_INT >= 33"  (via the settings datastore, key index 26)
 * so on Android 12 and below auto-PiP never triggers. Forcing b96.c() to
 * true enables the existing auto-PiP path on older Android versions too.
 * On Android 13+ this is already true and the patch is a no-op.
 * Verified in 9.20.0 (485), classes5.dex.
 */
object AutoPipGateFingerprint : Fingerprint(
    definingClass = "Lb96;",
    name = "c",
    returnType = "Z",
    parameters = listOf(),
)
