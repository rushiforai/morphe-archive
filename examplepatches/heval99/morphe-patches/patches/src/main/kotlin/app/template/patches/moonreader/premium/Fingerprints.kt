package app.template.patches.moonreader.premium

import app.morphe.patcher.Fingerprint
import com.android.tools.smali.dexlib2.AccessFlags

// The free app's single Pro gate: static A.isPro() returns isProVersion || subscribeAdFree.
// Every Pro feature consults it (40 callers in 10.8) and every buy-dialog caller checks it
// first. The class and method names are kept (the app is not obfuscated).
object IsProFingerprint : Fingerprint(
    definingClass = "Lcom/flyersoft/tools/A;",
    name = "isPro",
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.STATIC),
    returnType = "Z",
    parameters = listOf(),
)
