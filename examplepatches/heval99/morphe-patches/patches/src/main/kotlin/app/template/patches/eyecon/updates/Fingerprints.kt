package app.template.patches.eyecon.updates

import app.morphe.patcher.Fingerprint
import com.android.tools.smali.dexlib2.AccessFlags

// The in-app update query: an instance method with one parameter that logs
// "queryForUpdate canceled, disabled by remote" before it asks Play for an update.
internal object UpdateQueryFingerprint : Fingerprint(
    returnType = "V",
    strings = listOf("queryForUpdate canceled, disabled by remote"),
    custom = { method, _ -> !AccessFlags.STATIC.isSet(method.accessFlags) && method.parameterTypes.size == 1 },
)
