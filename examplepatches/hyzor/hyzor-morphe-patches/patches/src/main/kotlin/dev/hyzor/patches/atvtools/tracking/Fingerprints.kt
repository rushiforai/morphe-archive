/*
 * Original patch for this bundle, 2026.
 *
 * The Firebase/Google Analytics manifest flags, the permission-removal list and the
 * "disable the initialising components" approach are adapted from the other "Disable tracking"
 * patches in this repository, whose manifest helpers come from BholeyKaBhakt/android-patches-xtra
 * and springfurst/morphe-patches (both GPLv3).
 */

package dev.hyzor.patches.atvtools.tracking

import app.morphe.patcher.Fingerprint
import com.android.tools.smali.dexlib2.AccessFlags

/**
 * Google UMP `Y0.c(Activity, …)V`, the `requestConsentInfoUpdate` / consent-form entry point.
 *
 * The class and method are from the consent SDK's `com.google.android.gms.internal.consent_sdk`
 * package, and `Y0.c` is the only `V` method on `Y0`. The parameter list is deliberately left
 * free: the app R8 pass rewrote the listener parameters to app-owned classes (`Lw6/e;`,
 * `LI8/d;` in build 66), which move with an alternate build mapping. Returning before it runs
 * means no consent info request and no consent dialog, and the app's consent state stays
 * `Loading` (the ad surfaces are hidden by [NativeAdSlotFingerprint] and
 * [AppOpenAdFingerprint]).
 */
internal object UmpConsentRequestFingerprint : Fingerprint(
    definingClass = "Lcom/google/android/gms/internal/consent_sdk/Y0;",
    name = "c",
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.FINAL),
    returnType = "V",
)

/**
 * The app's `MobileAds` initialisation coroutine (`I8.j.invokeSuspend` in build 66),
 * anchored by the adapter-class hash string it passes to `C9.p.F`.
 *
 * It is only started after UMP consent succeeds, which [UmpConsentRequestFingerprint] already
 * prevents; returning `Unit` here keeps the AdMob SDK uninitialised even if a consent callback
 * is re-enabled or cached by a later build.
 */
internal object MobileAdsInitFingerprint : Fingerprint(
    returnType = "Ljava/lang/Object;",
    parameters = listOf("Ljava/lang/Object;"),
    strings = listOf("6D3A016B65DB4EDF76645932523C39CB"),
)

/**
 * The app's Crashlytics non-fatal reporter (`I8.l.b(Exception)V` in build 66), anchored by the
 * literal it throws when the Crashlytics component is missing.
 *
 * The manifest flags already disable Crashlytics collection; this keeps the app's own UMP/ad
 * error paths from touching the Firebase Crashlytics component at all. The other method with
 * the same literal is the native-ad loader's `(Object)Object` catch block, which cannot be
 * reached with the ad hooks in place.
 */
internal object CrashlyticsReportFingerprint : Fingerprint(
    returnType = "V",
    parameters = listOf("Ljava/lang/Exception;"),
    strings = listOf("FirebaseCrashlytics component is not present."),
)

/**
 * `MainActivity.n()V`, the app-open ad loader, anchored by the AdMob unit id it passes to
 * `C2079df.a(...)`.
 *
 * With consent blocked the state check already skips it, but no-oping the method keeps the
 * ad request out if the consent state is ever set to `Initialized` again.
 */
internal object AppOpenAdFingerprint : Fingerprint(
    returnType = "V",
    parameters = emptyList(),
    strings = listOf("ca-app-pub-1323206818029944/1991905103"),
)

/**
 * `S8.k.e(...)V`, the Compose native-ad slot (unit `ca-app-pub-1323206818029944/7002676903`),
 * anchored by that ad unit id. The Compose parameter types are R8-merged app classes, so they
 * are deliberately not pinned; the only other method with this literal is the native-ad loader,
 * which returns `Object`, not `V`.
 *
 * Returning immediately hides the slot and prevents its `LaunchedEffect` from constructing the
 * native-ad loader; the Compose function opens no group of its own before the first
 * instruction, so an early `return-void` leaves the caller's composition balanced.
 */
internal object NativeAdSlotFingerprint : Fingerprint(
    returnType = "V",
    strings = listOf("ca-app-pub-1323206818029944/7002676903"),
)
