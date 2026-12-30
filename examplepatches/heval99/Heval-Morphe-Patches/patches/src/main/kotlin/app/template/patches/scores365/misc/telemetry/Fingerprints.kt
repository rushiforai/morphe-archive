package app.template.patches.scores365.misc.telemetry

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.StringComparisonType
import app.morphe.patcher.string
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.ClassDef
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import com.android.tools.smali.dexlib2.iface.reference.StringReference

internal const val FACEBOOK_AUTO_LOG_KEY = "com.facebook.sdk.AutoLogAppEventsEnabled"
internal const val FACEBOOK_ADVERTISER_ID_KEY = "com.facebook.sdk.AdvertiserIDCollectionEnabled"

internal fun ClassDef.holdsString(value: String) = methods.any { method ->
    method.implementation?.instructions?.any {
        ((it as? ReferenceInstruction)?.reference as? StringReference)?.string == value
    } == true
}

private fun com.android.tools.smali.dexlib2.iface.Method.calls(owner: String, name: String) =
    implementation?.instructions?.any {
        val call = (it as? ReferenceInstruction)?.reference as? MethodReference
        call?.definingClass == owner && call.name == name
    } == true

// Crashlytics' DataCollectionArbiter.isAutomaticDataCollectionEnabled() (15.0.4: k35.m, an R8-merged
// class): the synchronized instance ()Z that falls back to FirebaseApp.isDataCollectionDefaultEnabled
// and checks Log.isLoggable("FirebaseCrashlytics"). R8 stripped the "Crashlytics automatic data
// collection " log line the shared helper searches for, and the manifest key sits in other classes.
internal object CrashlyticsDataCollectionFingerprint : Fingerprint(
    returnType = "Z",
    parameters = listOf(),
    strings = listOf("FirebaseCrashlytics"),
    custom = { method, _ ->
        AccessFlags.DECLARED_SYNCHRONIZED.isSet(method.accessFlags) && !AccessFlags.STATIC.isSet(method.accessFlags) &&
            method.calls("Landroid/util/Log;", "isLoggable") &&
            method.calls("Lcom/google/firebase/FirebaseApp;", "isDataCollectionDefaultEnabled")
    },
)

// Facebook App Events' core logEvent(name, value, parameters, isImplicit, uuid, operational
// parameters): every explicit and automatic event passes through it. R8 renamed the class and the
// last parameter type, so it is found by the other parameter types and the kill-switch string.
internal object FacebookLogEventFingerprint : Fingerprint(
    returnType = "V",
    strings = listOf("app_events_killswitch"),
    custom = { method, _ ->
        method.implementation != null &&
            method.parameterTypes.map(CharSequence::toString).let {
                it.size == 6 && it.take(5) == listOf(
                    "Ljava/lang/String;", "Ljava/lang/Double;", "Landroid/os/Bundle;", "Z", "Ljava/util/UUID;",
                ) && it[5].startsWith("L")
            }
    },
)

// Facebook UserSettings.getAutoLogAppEventsEnabled(): the ()Z that also reads the server's
// "auto_log_app_events_enabled" setting, in the class that declares the manifest keys. In 15.0.4 R8
// made it an instance method of the settings object (com.facebook.s0.a), so static-ness is not pinned.
internal object FacebookAutoLogFingerprint : Fingerprint(
    returnType = "Z",
    parameters = listOf(),
    strings = listOf("auto_log_app_events_enabled"),
    custom = { method, classDef -> method.implementation != null && classDef.holdsString(FACEBOOK_AUTO_LOG_KEY) },
)

// 365Scores' own analytics facade (15.0.4: p00): its background flush logs this line before it hands
// the queued events of every Firehose recorder to the uploader. Only used to find the facade class.
internal object AnalyticsFlushFingerprint : Fingerprint(
    returnType = "V",
    strings = listOf("app moved to background, submitting analytics data"),
)

// The facade's single sink (15.0.4: p00.l(c00)): every track overload builds the event object and
// passes it here, and this static void posts it to the analytics executor (Executor.execute), which
// queues it on the Firehose recorders. The facade's other one-parameter statics take a Context.
internal object AnalyticsTrackFingerprint : Fingerprint(
    classFingerprint = AnalyticsFlushFingerprint,
    returnType = "V",
    custom = { method, _ ->
        AccessFlags.STATIC.isSet(method.accessFlags) && method.parameterTypes.size == 1 &&
            method.parameterTypes.single().toString().let { !it.startsWith("Landroid/") && !it.startsWith("Ljava/") && it.startsWith("L") } &&
            method.implementation?.instructions?.any { it.opcode == Opcode.NEW_INSTANCE } == true &&
            method.calls("Ljava/util/concurrent/Executor;", "execute")
    },
)

// The event's data class toString ("AnalyticsEvent(eventName=..."): R8 renamed the class (15.0.4:
// c00), the Kotlin data-class toString keeps its text. Cross-checks the sink's parameter type.
internal object AnalyticsEventToStringFingerprint : Fingerprint(
    name = "toString",
    returnType = "Ljava/lang/String;",
    parameters = listOf(),
    filters = listOf(string("AnalyticsEvent(eventName=", StringComparisonType.STARTS_WITH)),
)
