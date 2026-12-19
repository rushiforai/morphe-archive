package app.template.patches.prolauncher.misc.telemetry

import app.morphe.patcher.Fingerprint
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.reference.MethodReference

// Crashlytics' DataCollectionArbiter.isAutomaticDataCollectionEnabled(): the synchronized instance
// ()Z that reads the "FirebaseCrashlytics" log tag and checks Log.isLoggable. R8 stripped the
// "Crashlytics automatic data collection " log line and inlined the arbiter's key read into the
// registrar, so the shared helper's search by key/log holder class finds no getter. The arbiter class
// is R8-merged with unrelated code, so only this method is matched, never its class.
internal object CrashlyticsDataCollectionFingerprint : Fingerprint(
    returnType = "Z",
    parameters = listOf(),
    isStatic = false,
    strings = listOf("FirebaseCrashlytics"),
    custom = { method, _ ->
        AccessFlags.DECLARED_SYNCHRONIZED.isSet(method.accessFlags) &&
            method.implementation?.instructions?.any {
                val call = (it as? ReferenceInstruction)?.reference as? MethodReference
                call?.definingClass == "Landroid/util/Log;" && call.name == "isLoggable"
            } == true
    },
)
