package app.template.patches.lequipe.telemetry

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.StringComparisonType
import app.morphe.patcher.string

private const val OBJECT = "Ljava/lang/Object;"
private const val STAT_ENTITY = "Lfr/amaury/entitycore/stats/StatEntity;"

// kotlin.Unit (R8-renamed in this build): its toString() returns "kotlin.Unit". The suspend hooks
// return its INSTANCE field, so no injected instruction names a class that is not in the dex.
internal object KotlinUnitToStringFingerprint : Fingerprint(
    name = "toString",
    returnType = "Ljava/lang/String;",
    parameters = listOf(),
    strings = listOf("kotlin.Unit"),
)

// The app's Chartbeat wrapper (lequipe.fr.tracking, R8-renamed): three suspend functions whose last
// parameter is the continuation, found by their log lines.
// applyUserStatus(): pushes anonymous / logged-in / paid to Chartbeat.
internal object ChartbeatUserStatusFingerprint : Fingerprint(
    returnType = OBJECT,
    parameters = listOf("L"),
    strings = listOf("applyUserStatus : ", "chartbeat"),
)

// trackView(context, stat, url, title): the page view hit.
internal object ChartbeatTrackViewFingerprint : Fingerprint(
    returnType = OBJECT,
    parameters = listOf("Landroid/content/Context;", STAT_ENTITY, "Ljava/lang/String;", "Ljava/lang/String;", "L"),
    strings = listOf("hit url : "),
)

// userLeftView(url).
internal object ChartbeatLeftViewFingerprint : Fingerprint(
    returnType = OBJECT,
    parameters = listOf("Ljava/lang/String;", "L"),
    strings = listOf("user left view url : "),
)

// Chartbeat SDK's terminal setupTracker(accountId, domain, context, usePong) (library API, kept by
// name; the three-argument overload the app calls delegates here). Without it the SDK never starts
// its ping service, and every other Tracker call fails its init check inside its own try/catch or
// returns on the null app context.
internal object ChartbeatSetupFingerprint : Fingerprint(
    definingClass = "Lcom/chartbeat/androidsdk/Tracker;",
    name = "setupTracker",
    returnType = "V",
    parameters = listOf("Ljava/lang/String;", "Ljava/lang/String;", "Landroid/content/Context;", "Z"),
)

// The app's Piano Analytics sender (R8-renamed): every suspend send method logs failures under the
// "PianoAnalyticsSender" tag. Its media-event method (the only one that also adds "event_reason")
// anchors the class; the patch then hooks every sibling that holds the tag.
internal object PianoMediaEventFingerprint : Fingerprint(
    returnType = OBJECT,
    strings = listOf("PianoAnalyticsSender", "event_reason"),
)

// Facebook SDK's AppEventsLoggerImpl.logEvent(name, valueToSum, params, isImplicit, uuid): the one
// funnel every logEvent / logPurchase / activate event goes through (it logs the kill-switch line).
internal object FacebookLogEventFingerprint : Fingerprint(
    returnType = "V",
    parameters = listOf(
        "Ljava/lang/String;",
        "Ljava/lang/Double;",
        "Landroid/os/Bundle;",
        "Z",
        "Ljava/util/UUID;",
    ),
    filters = listOf(string("KillSwitch is enabled and fail to log app event", StringComparisonType.STARTS_WITH)),
)

// FacebookSdk's automatic app-event logging flag (library API, kept by name).
internal object FacebookAutoLogFingerprint : Fingerprint(
    definingClass = "Lcom/facebook/FacebookSdk;",
    name = "getAutoLogAppEventsEnabled",
    returnType = "Z",
    parameters = listOf(),
)
