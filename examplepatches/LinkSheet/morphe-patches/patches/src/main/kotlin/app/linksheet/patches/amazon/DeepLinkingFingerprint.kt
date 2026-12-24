package app.linksheet.patches.amazon

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.string
import com.android.tools.smali.dexlib2.AccessFlags

object DeepLinkingFingerprint : Fingerprint(
    accessFlags = listOf(AccessFlags.PRIVATE),
    returnType = "Z",
    parameters = listOf("L"),
    filters = listOf(
        string("https://www."),
        string("android.intent.action.VIEW")
    )
)
