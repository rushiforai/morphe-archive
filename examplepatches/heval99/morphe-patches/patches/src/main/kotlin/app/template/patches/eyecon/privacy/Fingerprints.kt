package app.template.patches.eyecon.privacy

import app.morphe.patcher.Fingerprint
import com.android.tools.smali.dexlib2.AccessFlags

// The contact-upload gate: a static (String)Z that logs why the address book is or is not uploaded.
// The "allow upload" line is the one for a build that is not from Google Play.
internal object UploadGateFingerprint : Fingerprint(
    returnType = "Z",
    parameters = listOf("Ljava/lang/String;"),
    strings = listOf("shouldUploadContactsListToServer[%s]: not Google Play - RC ignored, allow upload"),
    custom = { method, _ -> AccessFlags.STATIC.isSet(method.accessFlags) },
)
