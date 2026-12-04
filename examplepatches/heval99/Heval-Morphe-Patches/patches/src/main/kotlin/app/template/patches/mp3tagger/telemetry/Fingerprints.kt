package app.template.patches.mp3tagger.telemetry

import app.morphe.patcher.Fingerprint
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.reference.MethodReference

private fun com.android.tools.smali.dexlib2.iface.Method.callsFirebaseAnalytics() =
    AccessFlags.STATIC.isSet(accessFlags) && implementation?.instructions?.any {
        val call = (it as? ReferenceInstruction)?.reference as? MethodReference
        call?.definingClass == "Lcom/google/firebase/analytics/FirebaseAnalytics;" && call.name == "getInstance"
    } == true

// The app's only Firebase Analytics event sender: static (Context, name, Bundle)V that gets the
// FirebaseAnalytics instance and queues the event (logEvent is inlined by R8).
internal object LogEventFingerprint : Fingerprint(
    returnType = "V",
    parameters = listOf("Landroid/content/Context;", "Ljava/lang/String;", "Landroid/os/Bundle;"),
    custom = { method, _ -> method.callsFirebaseAnalytics() },
)

// The app's only user-property sender: static (Context, name, value)V, same shape.
internal object SetUserPropertyFingerprint : Fingerprint(
    returnType = "V",
    parameters = listOf("Landroid/content/Context;", "Ljava/lang/String;", "Ljava/lang/String;"),
    custom = { method, _ -> method.callsFirebaseAnalytics() },
)
