package app.template.patches.wink.telemetry

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.string

internal const val FACEBOOK_SDK = "Lcom/facebook/FacebookSdk;"

// FacebookSdk keeps its public names here; the SDK stays for Facebook login.
internal object FacebookAutoLogFingerprint : Fingerprint(
    definingClass = FACEBOOK_SDK,
    name = "getAutoLogAppEventsEnabled",
    returnType = "Z",
    parameters = listOf(),
)

internal object FacebookAdvertiserIdFingerprint : Fingerprint(
    definingClass = FACEBOOK_SDK,
    name = "getAdvertiserIDCollectionEnabled",
    returnType = "Z",
    parameters = listOf(),
)

internal object FacebookPublishInstallFingerprint : Fingerprint(
    definingClass = FACEBOOK_SDK,
    name = "publishInstallAsync",
    returnType = "V",
    parameters = listOf("Landroid/content/Context;", "Ljava/lang/String;"),
)

// Facebook App Events. The core logEvent (name, value, parameters, isImplicit, uuid) holds the
// kill-switch string; every public AppEventsLogger log call and the SDK's own internal events end
// there. The enqueue behind it (logEvent(AppEvent, AccessTokenAppIdPair)) is the void method with
// two reference parameters that holds "fb_mobile_activate_app". Shape and strings only, as in
// OneFootball, so R8 renames do not matter.
internal object FacebookLogEventFingerprint : Fingerprint(
    returnType = "V",
    parameters = listOf(
        "Ljava/lang/String;",
        "Ljava/lang/Double;",
        "Landroid/os/Bundle;",
        "Z",
        "Ljava/util/UUID;",
    ),
    filters = listOf(string("app_events_killswitch")),
)

internal object FacebookAppEventsEnqueueFingerprint : Fingerprint(
    returnType = "V",
    filters = listOf(string("fb_mobile_activate_app")),
    custom = { method, _ ->
        method.implementation != null && method.parameterTypes.size == 2 &&
            method.parameterTypes.all { it.startsWith("L") }
    },
)
