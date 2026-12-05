package app.mydsu.patches.qrshortcut

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.methodCall

internal object MainActivityConstructorFingerprint : Fingerprint(
    definingClass = "Lcom/ristocloudgroup/mydsu/MainActivity;",
    name = "<init>",
    returnType = "V",
    parameters = emptyList()
)

internal object PairipAttachBaseContextFingerprint : Fingerprint(
    definingClass = "Lcom/pairip/application/Application;",
    name = "attachBaseContext",
    returnType = "V",
    parameters = listOf("Landroid/content/Context;"),
    filters = listOf(
        methodCall(
            definingClass = "Lcom/pairip/licensecheck/LicenseClient;",
            name = "checkLicense"
        )
    )
)
