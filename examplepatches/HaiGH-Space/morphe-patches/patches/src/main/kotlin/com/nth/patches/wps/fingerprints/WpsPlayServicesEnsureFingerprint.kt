package com.nth.patches.wps.fingerprints

import app.morphe.patcher.Fingerprint

/**
 * Fingerprint for GooglePlayServicesUtilLight.ensurePlayServicesAvailable(Context, int)
 */
object WpsPlayServicesEnsureFingerprint : Fingerprint(
    definingClass = "Lcom/google/android/gms/common/GooglePlayServicesUtilLight;",
    name = "ensurePlayServicesAvailable",
    returnType = "V",
    parameters = listOf("Landroid/content/Context;", "I")
)
