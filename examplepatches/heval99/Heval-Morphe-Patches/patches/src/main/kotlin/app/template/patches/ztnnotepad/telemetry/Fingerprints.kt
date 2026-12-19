package app.template.patches.ztnnotepad.telemetry

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.StringComparisonType
import app.morphe.patcher.string

// The app's Meta logging helper (com.ztnstudio.notepad.logging, R8-renamed methods). Its setup
// enables Facebook SDK auto-init (the manifest ships it off), fully initialises the SDK, activates
// App Events and keeps the logger; it ends with this log line.
internal object MetaLoggingSetupFingerprint : Fingerprint(
    returnType = "V",
    parameters = listOf("Landroid/app/Application;"),
    filters = listOf(string("Initialised (isLoggingEnabled=", StringComparisonType.STARTS_WITH)),
)

// The helper's ad-impression / purchase event sender: AppEventsLogger.logEvent(name, value, params),
// then this log line.
internal object MetaEventSendFingerprint : Fingerprint(
    returnType = "V",
    parameters = listOf(
        "Lcom/facebook/appevents/AppEventsLogger;",
        "Ljava/lang/String;",
        "Ljava/lang/String;",
        "D",
    ),
    filters = listOf(string("Logging Meta event: ", StringComparisonType.STARTS_WITH)),
)
