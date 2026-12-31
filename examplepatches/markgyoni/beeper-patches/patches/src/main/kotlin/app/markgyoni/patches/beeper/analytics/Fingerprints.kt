package app.markgyoni.patches.beeper.analytics

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.string

/** Creates the RudderStack client. RudderClient.getInstance() is inlined into it. */
internal object AnalyticsClientBuilderFingerprint : Fingerprint(
    isStatic = true,
    parameters = listOf(),
    filters = listOf(
        string("rudderstack.beeper-tools.com"),
        string("getInstance: instance null. creating instance"),
    ),
)

/** All RudderStack events (track, identify, ...) go through this method. */
internal object AnalyticsSendEventFingerprint : Fingerprint(
    isStatic = true,
    returnType = "V",
    filters = listOf(
        string("User Opted out for tracking the activity, hence dropping the event"),
    ),
)
