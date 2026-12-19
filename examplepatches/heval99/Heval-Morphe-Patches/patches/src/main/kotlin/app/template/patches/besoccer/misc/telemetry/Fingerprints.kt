package app.template.patches.besoccer.misc.telemetry

import app.morphe.patcher.Fingerprint
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.iface.ClassDef
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import com.android.tools.smali.dexlib2.iface.reference.StringReference

internal const val CRASHLYTICS_COLLECTION_KEY = "firebase_crashlytics_collection_enabled"
internal const val FACEBOOK_AUTO_LOG_KEY = "com.facebook.sdk.AutoLogAppEventsEnabled"
internal const val FACEBOOK_ADVERTISER_ID_KEY = "com.facebook.sdk.AdvertiserIDCollectionEnabled"

internal fun ClassDef.holdsString(value: String) = methods.any { method ->
    method.implementation?.instructions?.any {
        ((it as? ReferenceInstruction)?.reference as? StringReference)?.string == value
    } == true
}

// Crashlytics' DataCollectionArbiter.isAutomaticDataCollectionEnabled(): the synchronized instance
// ()Z that checks Log.isLoggable("FirebaseCrashlytics") in the class that reads the manifest key.
// R8 stripped the "Crashlytics automatic data collection " log line the shared helper searches for.
internal object CrashlyticsDataCollectionFingerprint : Fingerprint(
    returnType = "Z",
    parameters = listOf(),
    strings = listOf("FirebaseCrashlytics"),
    custom = { method, classDef ->
        AccessFlags.DECLARED_SYNCHRONIZED.isSet(method.accessFlags) && !AccessFlags.STATIC.isSet(method.accessFlags) &&
            method.implementation?.instructions?.any {
                val call = (it as? ReferenceInstruction)?.reference as? MethodReference
                call?.definingClass == "Landroid/util/Log;" && call.name == "isLoggable"
            } == true &&
            classDef.holdsString(CRASHLYTICS_COLLECTION_KEY)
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

// Facebook UserSettings.getAutoLogAppEventsEnabled(): the static ()Z that also reads the server's
// "auto_log_app_events_enabled" setting, in the class that declares the manifest keys.
internal object FacebookAutoLogFingerprint : Fingerprint(
    returnType = "Z",
    parameters = listOf(),
    strings = listOf("auto_log_app_events_enabled"),
    custom = { method, classDef ->
        AccessFlags.STATIC.isSet(method.accessFlags) && classDef.holdsString(FACEBOOK_AUTO_LOG_KEY)
    },
)
