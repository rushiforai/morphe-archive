package app.template.patches.castbox.misc.telemetry

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.StringComparisonType
import app.morphe.patcher.string

// The app's event logger (R8-renamed singleton) has two event sinks that build one bundle for
// Firebase Analytics and one for the Facebook app-events logger: event(name, category, item, params)
// and event(name, category, item, value, params). Both add "extend_session" and "item_category" to
// the Firebase bundle and "fb_content_type" to the Facebook one; only their shapes tell them apart.
// The retention and install-attribution helpers of the same class only call the first sink.
internal object CastboxEventFingerprint : Fingerprint(
    returnType = "V",
    parameters = listOf("Ljava/lang/String;", "Ljava/lang/String;", "Ljava/lang/String;", "Ljava/util/Map;"),
    strings = listOf("extend_session", "item_category", "fb_content_type"),
)

internal object CastboxValueEventFingerprint : Fingerprint(
    returnType = "V",
    parameters = listOf("Ljava/lang/String;", "Ljava/lang/String;", "Ljava/lang/String;", "J", "Ljava/util/Map;"),
    strings = listOf("extend_session", "item_category", "fb_content_type"),
)

// CastBoxEventLogger keeps its name; setUserProperty hands the value straight to the measurement SDK.
internal object CastboxSetUserPropertyFingerprint : Fingerprint(
    definingClass = "Lfm/castbox/audio/radio/podcast/data/CastBoxEventLogger;",
    name = "setUserProperty",
    returnType = "V",
    parameters = listOf("Ljava/lang/String;", "Ljava/lang/String;"),
)

// Facebook SDK's AppEventsLoggerImpl.logEvent(name, valueToSum, params, isImplicit, uuid): the one
// funnel every logEvent / logPurchase / activate event goes through (it logs the kill-switch line).
// Shared with Podcast Republic, which bundles the same SDK.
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
