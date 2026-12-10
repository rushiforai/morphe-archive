// patches/src/main/kotlin/app/w3s/patches/w3schools/misc/debug/Fingerprints.kt
package app.w3s.patches.w3schools.misc.debug

import app.morphe.patcher.Fingerprint

internal object CapConfigWebContentsDebuggingFingerprint : Fingerprint(
    definingClass = "Lcom/getcapacitor/CapConfig;",
    name = "isWebContentsDebuggingEnabled",
    returnType = "Z",
    parameters = emptyList(),
)
