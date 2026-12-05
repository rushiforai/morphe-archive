package app.template.patches.peptiq

import app.morphe.patcher.Fingerprint

/**
 * PairIP / Google Play licensing hook.
 *
 * The app's Application is `com.pairip.application.Application`, which extends
 * the real `MainApplication`. Its `attachBaseContext(Context)` calls
 * `LicenseClient.checkLicense(context)` before delegating to super. When the app
 * is installed outside the Play Store (e.g. re-signed by Morphe), the local
 * installer check fails and the license service responds "not licensed", which
 * launches `LicenseActivity` (the "download from Play Store" dialog) and exits.
 *
 * Original body:
 *   invoke-static {v1}, Lcom/pairip/licensecheck/LicenseClient;.checkLicense:(Landroid/content/Context;)V
 *   invoke-super {v0, v1}, ... .attachBaseContext:(Landroid/content/Context;)V
 *   return-void
 */
object PairipApplicationAttachBaseContextFingerprint : Fingerprint(
    definingClass = "Lcom/pairip/application/Application;",
    name = "attachBaseContext",
    returnType = "V",
    parameters = listOf("Landroid/content/Context;")
)
