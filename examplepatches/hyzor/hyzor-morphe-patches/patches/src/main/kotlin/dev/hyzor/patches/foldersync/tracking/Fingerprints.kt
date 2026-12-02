/*
 * Original patch for this bundle, 2026.
 *
 * The manifest flag list in DisableTrackingPatch.kt is adapted from the Solid Explorer
 * "Disable telemetry" patch in BholeyKaBhakt/android-patches-xtra (GPLv3).
 */

package dev.hyzor.patches.foldersync.tracking

import app.morphe.patcher.Fingerprint

private const val APP_PREFERENCE_MANAGER =
    "Ldk/tacit/foldersync/services/AppPreferenceManager;"

private const val APP_ERROR_REPORTING_MANAGER =
    "Ldk/tacit/foldersync/services/AppErrorReportingManager;"

private const val AD_MANAGER =
    "Ldk/tacit/android/foldersync/ads/AdManagerAdMob;"

/**
 * `AppPreferenceManager.q()Z` — the `"send_error_reports"` preference (default `true`).
 *
 * The getter is obfuscated in 4.17.0, so the fingerprint uses the preference key and the
 * no-arg `Z` signature. The setting's writer is a `void` method, so only this getter matches.
 * Forcing it to `false` makes the Settings toggle read off and makes
 * `AppLoggingManager.FileLoggingTree` stop forwarding logged exceptions.
 */
object SendErrorReportsFingerprint : Fingerprint(
    definingClass = APP_PREFERENCE_MANAGER,
    returnType = "Z",
    parameters = emptyList(),
    strings = listOf("send_error_reports"),
)

/**
 * `AppErrorReportingManager.a(Z)V` — the app's Crashlytics collection switch.
 *
 * The method forwards its argument to Firebase Crashlytics' collection setter and is called at
 * startup from `FolderSync.onCreate` and from the Settings toggle. Forcing the argument to
 * `false` disables collection even if the preference is later turned back on.
 */
object CrashlyticsCollectionFingerprint : Fingerprint(
    definingClass = APP_ERROR_REPORTING_MANAGER,
    returnType = "V",
    parameters = listOf("Z"),
    strings = listOf("FirebaseCrashlytics component is not present."),
)

/**
 * `AdManagerAdMob.d(MainActivity, Z, a)V` — the Google UMP consent form.
 *
 * `MainActivity.B` calls this from the `CheckConsent` flow and catches its failures with
 * "Error showing consent form". The form is advertising consent, not telemetry, but it is the
 * dialog users see at first start; this patch skips it (and the ad requests below) so the app
 * neither asks for ad consent nor sends ad-tracking requests.
 */
object ConsentFormFingerprint : Fingerprint(
    definingClass = AD_MANAGER,
    name = "d",
    returnType = "V",
    parameters = listOf(
        "Ldk/tacit/android/foldersync/activity/MainActivity;",
        "Z",
        "Ldk/tacit/android/foldersync/activity/a;",
    ),
)

/**
 * `AdManagerAdMob.c(Activity)V` — loads the interstitial ad when the app asks for one.
 *
 * The obfuscated name is kept because `c` and [AdLoadFingerprint] share the `(Activity)V`
 * signature; the class is stable, so a rename in a future release fails the patch instead of
 * hooking the wrong method.
 */
object InterstitialFingerprint : Fingerprint(
    definingClass = AD_MANAGER,
    name = "c",
    returnType = "V",
    parameters = listOf("Landroid/app/Activity;"),
)

/** `AdManagerAdMob.e(Activity)V` — the other `(Activity)V` ad-request path. */
object AdLoadFingerprint : Fingerprint(
    definingClass = AD_MANAGER,
    name = "e",
    returnType = "V",
    parameters = listOf("Landroid/app/Activity;"),
)

/**
 * The `SettingsViewModel.e()` builders that create the Privacy category's "Usage Analytics"
 * row.
 *
 * 4.17.0 ships two settings screens (`ui/settings` and `ui/screens/settings`), each with an
 * `e()Ljava/util/ArrayList;` that reads `send_analytics` inline. There is no dedicated
 * preference getter to hook, so the patch finds the `getBoolean("send_analytics", true)` call in
 * each builder and replaces its `move-result` with `false`. That keeps the visible toggle off
 * whether the stored preference is the default or left over from an earlier install.
 */
object AnalyticsSettingsEntriesFingerprint : Fingerprint(
    returnType = "Ljava/util/ArrayList;",
    parameters = emptyList(),
    strings = listOf("send_analytics"),
)
