package app.template.patches.fishingpoints.misc.telemetry

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.StringComparisonType
import app.morphe.patcher.string

// Amplitude (legacy Android SDK, R8-renamed; 4.8.3: xj.N): the internal logEvent every tracked event,
// identify and session event goes through. It logs "Logged event to Amplitude: <type>" and then
// returns -1 when the client's opt-out flag is set; that flag is what the patch reads.
internal object AmplitudeLogEventFingerprint : Fingerprint(
    returnType = "J",
    filters = listOf(string("Logged event to Amplitude", StringComparisonType.STARTS_WITH)),
)

// Facebook UserSettingsManager (R8-renamed; 4.8.3: com.facebook.u0). Its <clinit> creates one
// UserSetting per manifest key; the advertiser-ID setting's static field is read by the getter.
internal object FacebookUserSettingsInitFingerprint : Fingerprint(
    name = "<clinit>",
    strings = listOf(
        "com.facebook.sdk.AutoLogAppEventsEnabled",
        "com.facebook.sdk.AdvertiserIDCollectionEnabled",
    ),
)

// The automatic App Events decision (4.8.3: u0.b()Z): the server's auto_log_app_events_enabled /
// _default flags, else the stored or manifest AutoLogAppEventsEnabled value.
internal object FacebookAutoLogDecisionFingerprint : Fingerprint(
    returnType = "Z",
    parameters = listOf(),
    strings = listOf("auto_log_app_events_enabled", "auto_log_app_events_default"),
)

// The core App Events logEvent(name, valueToSum, parameters, isImplicit, uuid, operationalData)
// (4.8.3: com.facebook.appevents.s.p): every manual and automatic App Event passes through it.
// Found by the kill-switch string and its stable first five parameters.
internal object FacebookLogEventFingerprint : Fingerprint(
    isStatic = false,
    returnType = "V",
    strings = listOf("app_events_killswitch"),
    custom = { method, _ ->
        method.parameterTypes.map(CharSequence::toString).take(5) == listOf(
            "Ljava/lang/String;",
            "Ljava/lang/Double;",
            "Landroid/os/Bundle;",
            "Z",
            "Ljava/util/UUID;",
        )
    },
)

// FacebookSdk.publishInstallAsync(Context, applicationId) (4.8.3: com.facebook.c0.N): the install
// ping that activateApp sends to the Graph API, behind the same kill-switch string.
internal object FacebookPublishInstallFingerprint : Fingerprint(
    isStatic = true,
    returnType = "V",
    parameters = listOf("Landroid/content/Context;", "Ljava/lang/String;"),
    strings = listOf("app_events_killswitch"),
)
