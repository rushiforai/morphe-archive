package com.nth.patches.wps.fingerprints

import app.morphe.patcher.Fingerprint

/**
 * Target fingerprints for Google Play Services / MicroG availability checks.
 */

object WpsPlayServicesAvailabilityFingerprint : Fingerprint(
    definingClass = "Lcom/google/android/gms/common/GooglePlayServicesUtilLight;",
    name = "isGooglePlayServicesAvailable",
    returnType = "I",
    parameters = listOf("Landroid/content/Context;", "I")
)

object WpsPlayServicesEnsureFingerprint : Fingerprint(
    definingClass = "Lcom/google/android/gms/common/GooglePlayServicesUtilLight;",
    name = "ensurePlayServicesAvailable",
    returnType = "V",
    parameters = listOf("Landroid/content/Context;", "I")
)
