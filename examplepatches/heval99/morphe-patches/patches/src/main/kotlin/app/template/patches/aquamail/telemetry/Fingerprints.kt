package app.template.patches.aquamail.telemetry

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.StringComparisonType
import app.morphe.patcher.methodCall
import app.morphe.patcher.string

// Aqua Mail's tracker classes are R8-renamed (TrackersHelper is g00.c in 2.8.2), so the anchors
// are the app's own log strings, its privacy pref keys and the unobfuscated SDK APIs.

internal const val PREF_ANALYTICS = "prefsAnalyticsEnable"
internal const val PREF_CRASH_REPORTS = "prefsCrashReportsEnable"

// TrackersHelper: every method that holds its log tag and reads both privacy prefs (default
// true). In 2.8.2 these are the startup init (h, "Initializing trackers"), the pref-change
// handler (b) and the automatic Firebase init check (d). The Settings screen reads the same keys
// in other classes without the tag, so the switches there keep showing the stored values.
internal object TrackersHelperPrefsFingerprint : Fingerprint(
    strings = listOf("TrackersHelper", PREF_ANALYTICS, PREF_CRASH_REPORTS),
)

// The startup tracker init: must be among the matches above.
internal const val TRACKERS_INIT_LOG = "Initializing trackers"

// AppsFlyer: the startup initializer that calls AppsFlyerLib.init(...).start(context); the
// only AppsFlyerLib.start call in app code. Its else branch logs this line on Android < 8.
internal object AppsFlyerStartFingerprint : Fingerprint(
    returnType = "V",
    parameters = listOf("Landroid/app/Application;"),
    filters = listOf(
        methodCall(definingClass = "Lcom/appsflyer/AppsFlyerLib;", name = "start"),
        string("AppsFlyer will NOT be initialized", StringComparisonType.STARTS_WITH),
    ),
)

// Adjust: the wrapper that builds the AdjustConfig ("sandbox" / "production") and calls
// Adjust.onCreate. App startup calls it unconditionally, before the privacy prefs are applied.
internal object AdjustCreateFingerprint : Fingerprint(
    returnType = "V",
    parameters = listOf("Landroid/app/Application;"),
    strings = listOf("sandbox", "production"),
    filters = listOf(
        methodCall(definingClass = "Lcom/adjust/sdk/Adjust;", name = "onCreate"),
    ),
)
