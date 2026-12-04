package app.template.patches.addmusic.misc.telemetry

import app.morphe.patcher.Fingerprint
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.reference.MethodReference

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
