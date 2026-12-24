package app.badminton.patches.unlock

import app.morphe.patcher.Fingerprint
import com.android.tools.smali.dexlib2.AccessFlags

object StoreRequestFingerprint : Fingerprint(
    definingClass = "Lstudio/aeris/billing/BadmintonStore;",
    name = "request",
    accessFlags = listOf(AccessFlags.PUBLIC),
    returnType = "V",
    parameters = listOf("Ljava/lang/String;"),
)
