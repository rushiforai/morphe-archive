package app.template.patches.eyecon.telemetry

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.StringComparisonType
import app.morphe.patcher.string
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.reference.MethodReference

internal const val SINGULAR = "Lcom/singular/sdk/Singular;"
internal const val ANALYTICS_WORKER = "Lcom/eyecon/global/Analytics/EyeconAnalyticsWorker;"

// Crashlytics' DataCollectionArbiter.isAutomaticDataCollectionEnabled(): the synchronized instance
// ()Z that reads the "FirebaseCrashlytics" log tag and checks Log.isLoggable. R8 stripped the
// "Crashlytics automatic data collection " log line the shared helper searches for.
internal object CrashlyticsDataCollectionFingerprint : Fingerprint(
    returnType = "Z",
    parameters = listOf(),
    strings = listOf("FirebaseCrashlytics"),
    custom = { method, _ ->
        AccessFlags.DECLARED_SYNCHRONIZED.isSet(method.accessFlags) && !AccessFlags.STATIC.isSet(method.accessFlags) &&
            method.implementation?.instructions?.any {
                val call = (it as? ReferenceInstruction)?.reference as? MethodReference
                call?.definingClass == "Landroid/util/Log;" && call.name == "isLoggable"
            } == true
    },
)

// Amplitude's static enable check, logging "calculateEnable result = true, countryCode = %s".
internal object AmplitudeEnabledFingerprint : Fingerprint(
    returnType = "Z",
    filters = listOf(string("calculateEnable result = true, countryCode", StringComparisonType.STARTS_WITH)),
    custom = { method, _ -> AccessFlags.STATIC.isSet(method.accessFlags) },
)

// Amplitude's session replay start (String): logs "startSessionReplay: ...". A runnable that
// carries the same string returns V with no parameters, so the parameter list tells them apart.
internal object AmplitudeSessionReplayFingerprint : Fingerprint(
    returnType = "V",
    parameters = listOf("Ljava/lang/String;"),
    filters = listOf(string("startSessionReplay:", StringComparisonType.STARTS_WITH)),
)

// The call-log upload scheduler: logs "scheduleTask canceled, disabled by remote".
internal object AnalyticsWorkerSchedulerFingerprint : Fingerprint(
    definingClass = ANALYTICS_WORKER,
    returnType = "V",
    parameters = listOf("Z"),
    strings = listOf("scheduleTask canceled, disabled by remote"),
)
