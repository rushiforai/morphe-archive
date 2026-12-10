// patches/src/main/kotlin/app/w3s/patches/w3schools/misc/system/Fingerprints.kt
package app.w3s.patches.w3schools.misc.system

import app.morphe.patcher.Fingerprint

internal object BridgeActivityOnResumeFingerprint : Fingerprint(
    definingClass = "Lcom/getcapacitor/BridgeActivity;",
    name = "onResume",
    returnType = "V",
    parameters = emptyList(),
)
