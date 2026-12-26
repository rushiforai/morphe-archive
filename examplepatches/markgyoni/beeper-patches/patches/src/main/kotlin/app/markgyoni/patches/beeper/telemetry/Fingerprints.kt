package app.markgyoni.patches.beeper.telemetry

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.string

/** Android starts this provider by its class name, so it is not obfuscated. */
internal object SentryInitProviderFingerprint : Fingerprint(
    definingClass = "Lio/sentry/android/core/SentryInitProvider;",
    name = "onCreate",
    returnType = "Z",
    parameters = listOf(),
)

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
