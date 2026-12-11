package com.nth.patches.mapswithme.fingerprints

import app.morphe.patcher.Fingerprint

/**
 * Target fingerprints matching obfuscated Google Play Services availability checks in MAPS.ME.
 */

// Matches c58.f(Context, int) -> int (obfuscated GooglePlayServicesUtilLight.isGooglePlayServicesAvailable(Context, int))
object MapsWithMePlayServicesUtilCheckFingerprint : Fingerprint(
    returnType = "I",
    parameters = listOf("Landroid/content/Context;", "I"),
    strings = listOf("GooglePlayServicesUtil")
)

// Matches c58.b(Context) -> int (obfuscated GooglePlayServicesUtilLight.isGooglePlayServicesAvailable(Context))
object MapsWithMePlayServicesUtilContextCheckFingerprint : Fingerprint(
    returnType = "I",
    parameters = listOf("Landroid/content/Context;"),
    strings = listOf("GooglePlayServicesUtil")
)
