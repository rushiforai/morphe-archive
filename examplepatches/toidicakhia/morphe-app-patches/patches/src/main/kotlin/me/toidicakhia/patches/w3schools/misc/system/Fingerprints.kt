// patches/src/main/kotlin/me/toidicakhia/patches/w3schools/misc/system/Fingerprints.kt
package me.toidicakhia.patches.w3schools.misc.system

import app.morphe.patcher.Fingerprint

internal object BridgeActivityOnResumeFingerprint : Fingerprint(
    definingClass = "Lcom/getcapacitor/BridgeActivity;",
    name = "onResume",
    returnType = "V",
    parameters = emptyList(),
)
