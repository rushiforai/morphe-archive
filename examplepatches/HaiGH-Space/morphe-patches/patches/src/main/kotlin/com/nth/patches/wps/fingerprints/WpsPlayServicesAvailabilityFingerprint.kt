package com.nth.patches.wps.fingerprints

import app.morphe.patcher.Fingerprint

/**
 * Fingerprint for GooglePlayServicesUtilLight.isGooglePlayServicesAvailable(Context, int)
 */
object WpsPlayServicesAvailabilityFingerprint : Fingerprint(
    definingClass = "Lcom/google/android/gms/common/GooglePlayServicesUtilLight;",
    name = "isGooglePlayServicesAvailable",
    returnType = "I",
    parameters = listOf("Landroid/content/Context;", "I")
)
