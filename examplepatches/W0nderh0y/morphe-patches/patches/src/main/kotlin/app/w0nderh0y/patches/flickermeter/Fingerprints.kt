package app.w0nderh0y.patches.flickermeter

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.string
import com.android.tools.smali.dexlib2.AccessFlags

object CustomerInfoSerializationFingerprint : Fingerprint(
    returnType = "Ljava/lang/Object;",
    parameters = listOf("Ljava/lang/Object;"),
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.FINAL),
    filters = listOf(
        string("activeSubscriptions"),
        string("subscriptionsByProductIdentifier")
    )
)

object LocalInstallerCheckFingerprint : Fingerprint(
    returnType = "Z",
    parameters = emptyList(),
    accessFlags = listOf(AccessFlags.PRIVATE),
    filters = listOf(
        string("Local install check failed due to wrong initiating package."),
        string("Local install check failed due to wrong installer.")
    )
)
