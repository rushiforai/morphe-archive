package app.template.patches.myfitnesspal.misc.telemetry

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.StringComparisonType
import app.morphe.patcher.string
import com.android.tools.smali.dexlib2.AccessFlags

internal const val APPSFLYER_LIB = "Lcom/appsflyer/AppsFlyerLib;"

// Firebase Crashlytics' registrar lambda: it reads the "firebase_crashlytics_collection_enabled"
// flag inline (the library log line the shared helper normally looks for is stripped, and R8 merged
// the data collection arbiter into a shared class). The arbiter getter is found from here.
internal object CrashlyticsRegistrarFingerprint : Fingerprint(
    filters = listOf(string("firebase_crashlytics_collection_enabled")),
    custom = { method, _ -> method.implementation != null },
)

// Amplitude's Amplitude.process(event): logs "Logged event with type: " and hands the event to
// the timeline. Every tracked event, identify and session event enters the pipeline here.
internal object AmplitudeProcessFingerprint : Fingerprint(
    returnType = "V",
    filters = listOf(string("Logged event with type: ", StringComparisonType.STARTS_WITH)),
    custom = { method, _ ->
        method.parameterTypes.size == 1 && !AccessFlags.STATIC.isSet(method.accessFlags) &&
            method.implementation != null
    },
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
