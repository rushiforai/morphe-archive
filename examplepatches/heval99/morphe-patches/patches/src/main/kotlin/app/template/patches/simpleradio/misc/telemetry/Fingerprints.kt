package app.template.patches.simpleradio.misc.telemetry

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.StringComparisonType
import app.morphe.patcher.string

private const val FACEBOOK = "Lcom/facebook/FacebookSdk;"

// FacebookSdk's automatic app-event logging and advertiser id collection flags (library API, kept
// by name). Automatic logging also gates the SDK's crash, ANR and error reports.
internal object FacebookAutoLogEventsFingerprint : Fingerprint(
    definingClass = FACEBOOK,
    name = "getAutoLogAppEventsEnabled",
    returnType = "Z",
    parameters = listOf(),
)

internal object FacebookAdvertiserIdFingerprint : Fingerprint(
    definingClass = FACEBOOK,
    name = "getAdvertiserIDCollectionEnabled",
    returnType = "Z",
    parameters = listOf(),
)

// The install ping (AppEventsLogger.activateApp and the SDK's init call it). Static void,
// fire-and-forget on the SDK executor; nothing reads a result.
internal object FacebookPublishInstallFingerprint : Fingerprint(
    definingClass = FACEBOOK,
    name = "publishInstallAsync",
    returnType = "V",
    parameters = listOf("Landroid/content/Context;", "Ljava/lang/String;"),
)

// AppEventsLoggerImpl.logEvent(name, valueToSum, params, isImplicit, uuid, operationalData): the
// funnel every logEvent / logPurchase / activate event goes through, found by its shape and the
// kill-switch log line, not by name. The app's own event wrapper (play, heartbeat, search) sends
// its Facebook copy through AppEventsLogger, which ends here.
internal object FacebookLogEventFingerprint : Fingerprint(
    returnType = "V",
    parameters = listOf(
        "Ljava/lang/String;",
        "Ljava/lang/Double;",
        "Landroid/os/Bundle;",
        "Z",
        "Ljava/util/UUID;",
        "L",
    ),
    filters = listOf(string("KillSwitch is enabled and fail to log app event", StringComparisonType.STARTS_WITH)),
)

// The App Events enqueue (logEvent(AppEvent, AccessTokenAppIdPair), only reached from the funnel):
// the void method with two reference parameters that holds "fb_mobile_activate_app". Second layer.
internal object FacebookAppEventsEnqueueFingerprint : Fingerprint(
    returnType = "V",
    strings = listOf(string("fb_mobile_activate_app")),
    custom = { method, _ ->
        method.implementation != null && method.parameterTypes.size == 2 &&
            method.parameterTypes.all { it.startsWith("L") }
    },
)
