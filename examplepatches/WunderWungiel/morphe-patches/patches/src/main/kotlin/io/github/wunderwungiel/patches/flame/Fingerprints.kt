package io.github.wunderwungiel.patches.flame

import app.morphe.patcher.Fingerprint

/** The licensing entry point that both startup callers share. Neither caller is VM-wrapped. */
internal object CheckLicenseFingerprint : Fingerprint(
    definingClass = "Lcom/pairip/licensecheck/LicenseClient;",
    name = "checkLicense",
    returnType = "V",
    parameters = listOf("Landroid/content/Context;"),
)
