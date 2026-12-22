package app.crack.patches.inject

import app.crack.patches.palace.EXTENSION_CLASS
import app.morphe.patcher.Fingerprint

internal object BundleUrlFingerprint : Fingerprint(
    definingClass = EXTENSION_CLASS,
    name = "bundleUrl",
    returnType = "Ljava/lang/String;",
    parameters = listOf(),
)
