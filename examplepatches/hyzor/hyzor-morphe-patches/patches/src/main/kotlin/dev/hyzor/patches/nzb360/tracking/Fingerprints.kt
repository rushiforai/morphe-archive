/*
 * Original patch for this bundle, 2026.
 *
 * The Firebase/Google Analytics manifest flags, the permission-removal list and the
 * "disable the upload services" approach are adapted from the Trakt "Disable tracking",
 * FolderSync "Disable tracking", Solid Explorer "Disable telemetry" and Nova Launcher
 * "Disable telemetry" patches in this repository, whose manifest helpers come from
 * BholeyKaBhakt/android-patches-xtra and springfurst/morphe-patches (both GPLv3).
 */

package dev.hyzor.patches.nzb360.tracking

import app.morphe.patcher.Fingerprint
import com.android.tools.smali.dexlib2.AccessFlags
import dev.hyzor.patches.nzb360.shared.Constants.ANALYTICS_MANAGER_COMPANION
import dev.hyzor.patches.nzb360.shared.Constants.FIREBASE_ANALYTICS
import dev.hyzor.patches.nzb360.shared.Constants.SETTINGS_VIEW_MODEL

/**
 * `AnalyticsManager$Companion.applyDataCollectionEnabled(Context, boolean)V` — the app's own
 * collection switch.
 *
 * `MyApp.onCreate` calls it with `GlobalSettings.GENERAL_ENABLE_APP_ANALYTICS` (the
 * `general_app_analytics_preference` preference, default `true`) on every start, and the
 * Settings → General → "Crash logs and analytics" toggle calls it through
 * `SettingsConfigs.General$lambda$1`. The method is the only place that calls
 * `FirebaseAnalytics.setAnalyticsCollectionEnabled` and
 * `FirebaseCrashlytics.setCrashlyticsCollectionEnabled`, so forcing its argument to `false`
 * turns both SDKs off at startup and makes the toggle unable to re-enable them.
 *
 * The class is app code and not obfuscated in 25.5.1, so the name and parameter list are pinned.
 */
object ApplyDataCollectionEnabledFingerprint : Fingerprint(
    definingClass = ANALYTICS_MANAGER_COMPANION,
    name = "applyDataCollectionEnabled",
    returnType = "V",
    parameters = listOf(
        "Landroid/content/Context;",
        "Z",
    ),
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.FINAL),
)

/**
 * `FirebaseAnalytics.logEvent(String, Bundle)V` — the one SDK method every event goes through.
 *
 * The app logs events two ways: through its `AnalyticsManager.logEvent(String, Map)` wrapper
 * (38 invoke sites including `logEvent$default`) and directly on the SDK in 92 classes
 * (`FirebaseAnalytics.getInstance(ctx).a("Event_Name", null)`, 242 call sites). All of them
 * end here, so one `return-void` covers the events a future build adds too.
 *
 * R8 renames the SDK's own methods (`a(String, Bundle)V` in 25.5.1), so the fingerprint pins the
 * class plus the argument shape and deliberately omits the method name. It is the only
 * `(String, Bundle)V` method on the class, so a new overload fails the apply under
 * `--validate` rather than silently patching the wrong one.
 */
object FirebaseLogEventFingerprint : Fingerprint(
    definingClass = FIREBASE_ANALYTICS,
    returnType = "V",
    parameters = listOf(
        "Ljava/lang/String;",
        "Landroid/os/Bundle;",
    ),
)

/**
 * `SettingsSectionsViewModel.reload()V` — rebuilds the value map the settings screen renders.
 *
 * The method is the only place that turns the stored `general_app_analytics_preference` into
 * the state of the "Crash logs and analytics" toggle: it loops over every `TogglePref`, calls
 * `SharedPreferences.getBoolean(key, default)` and stores the result. The patch clears the
 * analytics entry in that loop so the toggle shows off even when an earlier install stored
 * `true`, which keeps the UI consistent with the forced-off collection.
 */
object SettingsReloadFingerprint : Fingerprint(
    definingClass = SETTINGS_VIEW_MODEL,
    name = "reload",
    returnType = "V",
    parameters = emptyList(),
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.FINAL),
)
