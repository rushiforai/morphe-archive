package com.nth.patches.shared.misc.microg

import app.morphe.patcher.Fingerprint

/**
 * Target fingerprints for Google Play Services / MicroG availability checks.
 */

// 1. GoogleApiAvailabilityLight.isGooglePlayServicesAvailable(Context, int) -> int
object ApiAvailabilityLightCheckFingerprint : Fingerprint(
    definingClass = "Lcom/google/android/gms/common/GoogleApiAvailabilityLight;",
    returnType = "I",
    parameters = listOf("Landroid/content/Context;", "I")
)

// 2. GoogleApiAvailabilityLight.isGooglePlayServicesAvailable(Context) -> int
object ApiAvailabilityLightContextCheckFingerprint : Fingerprint(
    definingClass = "Lcom/google/android/gms/common/GoogleApiAvailabilityLight;",
    returnType = "I",
    parameters = listOf("Landroid/content/Context;")
)

// 3. GooglePlayServicesUtilLight.isGooglePlayServicesAvailable(Context, int) -> int
object PlayServicesUtilLightCheckFingerprint : Fingerprint(
    definingClass = "Lcom/google/android/gms/common/GooglePlayServicesUtilLight;",
    returnType = "I",
    parameters = listOf("Landroid/content/Context;", "I")
)

// 4. GooglePlayServicesUtilLight.ensurePlayServicesAvailable(Context, int) -> void
object PlayServicesUtilLightEnsureFingerprint : Fingerprint(
    definingClass = "Lcom/google/android/gms/common/GooglePlayServicesUtilLight;",
    returnType = "V",
    parameters = listOf("Landroid/content/Context;", "I")
)

// 5. Obfuscated GooglePlayServicesUtilLight.isGooglePlayServicesAvailable(Context, int) -> int
object ObfuscatedPlayServicesUtilCheckFingerprint : Fingerprint(
    returnType = "I",
    parameters = listOf("Landroid/content/Context;", "I"),
    strings = listOf("GooglePlayServicesUtil")
)

// 6. Obfuscated GooglePlayServicesUtilLight.isGooglePlayServicesAvailable(Context) -> int
object ObfuscatedPlayServicesUtilContextCheckFingerprint : Fingerprint(
    returnType = "I",
    parameters = listOf("Landroid/content/Context;"),
    strings = listOf("GooglePlayServicesUtil")
)
