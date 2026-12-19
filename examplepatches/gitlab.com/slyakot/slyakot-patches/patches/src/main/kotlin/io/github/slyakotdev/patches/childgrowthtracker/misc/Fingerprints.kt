package io.github.slyakotdev.patches.childgrowthtracker.misc

import app.morphe.patcher.Fingerprint

/**
 * `com.pairip.licensecheck.LicenseClient.checkLicense(Context)`.
 *
 * PairIP calls this from `com.pairip.application.Application.attachBaseContext`.
 * The check fails once the APK is re-signed, so the patch makes it a no-op.
 */
object PairIpCheckLicenseFingerprint : Fingerprint(
    definingClass = "Lcom/pairip/licensecheck/LicenseClient;",
    name = "checkLicense",
    isStatic = true,
    parameters = listOf("Landroid/content/Context;"),
    returnType = "V",
)
