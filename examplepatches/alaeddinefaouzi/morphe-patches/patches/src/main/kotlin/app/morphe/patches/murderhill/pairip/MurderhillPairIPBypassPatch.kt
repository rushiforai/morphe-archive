package app.morphe.patches.murderhill.pairip

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patches.shared.Constants

private val licenseClientFingerprint = Fingerprint(
    definingClass = "Lcom/pairip/licensecheck/LicenseClient;",
)

private val licenseActivityFingerprint = Fingerprint(
    definingClass = "Lcom/pairip/licensecheck/LicenseActivity;",
)

private val licenseContentProviderFingerprint = Fingerprint(
    definingClass = "Lcom/pairip/licensecheck/LicenseContentProvider;",
    name = "onCreate",
    returnType = "Z",
)

// Play Integrity API bypass
private val integrityManagerFingerprint = Fingerprint(
    definingClass = "Lcom/google/android/play/integrity/IntegrityManager;",
)

private val integrityTokenRequestFingerprint = Fingerprint(
    definingClass = "Lcom/google/android/play/integrity/IntegrityTokenRequest;",
    name = "builder",
    returnType = "Lcom/google/android/play/integrity/IntegrityTokenRequest\$Builder;",
    parameters = listOf(),
)

private val integrityTokenResponseFingerprint = Fingerprint(
    definingClass = "Lcom/google/android/play/integrity/IntegrityTokenResponse;",
    name = "token",
    returnType = "Ljava/lang/String;",
)

// PackageManager installer check bypass
private val packageManagerFingerprint = Fingerprint(
    definingClass = "Landroid/content/pm/PackageManager;",
    name = "getInstallerPackageName",
    returnType = "Ljava/lang/String;",
    parameters = listOf("Ljava/lang/String;"),
)

@Suppress("unused")
val murderhillPairIPBypassPatch = bytecodePatch(
    name = "Murderhill PairIP Anti-Tamper Bypass",
    description = "Disables Google Play Automatic Integrity Protection (PairIP) installer and licensing verification that blocks modified or sideloaded APKs. Neutralizes the 'Get this app from Play' dialog, Play Integrity API checks, and background termination.",
    default = true,
) {
    compatibleWith(Constants.COMPATIBILITY_MURDERHILL)

    execute {
        // 1. PairIP LicenseClient bypass
        val clientClass = licenseClientFingerprint.classDef
        for (m in clientClass.methods) {
            when (m.name) {
                "performLocalInstallerCheck", "isLocalCheckPassed" -> {
                    m.addInstructions(0, "const/4 v0, 0x1\nreturn v0")
                }
                "initializeLicenseCheck", "processResponse", "initiateFreshLicensingServiceConnection",
                "checkLicense", "checkLicenseInternal", "startPaywallActivity",
                "scheduleAppShutdown", "startErrorDialogActivity", "retryOrThrow", "handleError" -> {
                    if (m.returnType == "V") {
                        m.addInstructions(0, "return-void")
                    }
                }
            }
        }

        // 2. PairIP LicenseActivity bypass
        val activityClass = licenseActivityFingerprint.classDef
        for (m in activityClass.methods) {
            when (m.name) {
                "onStart" -> {
                    m.addInstructions(0, "invoke-virtual {p0}, Landroid/app/Activity;->finish()V\nreturn-void")
                }
                "showPaywallAndCloseApp", "closeApp", "exitApp", "closeAllTasks", "showErrorDialog", "logAndShowErrorDialog" -> {
                    if (m.returnType == "V") {
                        m.addInstructions(0, "return-void")
                    }
                }
            }
        }

        // 3. PairIP LicenseContentProvider bypass
        licenseContentProviderFingerprint.method.addInstructions(0, "const/4 v0, 0x1\nreturn v0")

        // 4. Play Integrity API bypass — return fake valid token
        try {
            val integrityManagerClass = integrityManagerFingerprint.classDef
            for (m in integrityManagerClass.methods) {
                when (m.name) {
                    "requestIntegrityToken" -> {
                        // Return a completed task with a fake token response
                        m.addInstructions(0, """
                            const/4 v0, 0x0
                            new-instance v1, Lcom/google/android/play/integrity/IntegrityTokenResponse;
                            invoke-direct {v1}, Lcom/google/android/play/integrity/IntegrityTokenResponse;-><init>()V
                            const-string v2, "fake_integrity_token"
                            iput-object v2, v1, Lcom/google/android/play/integrity/IntegrityTokenResponse;->token:Ljava/lang/String;
                            new-instance v2, Lcom/google/android/play/core/tasks/Task;
                            invoke-direct {v2, v1}, Lcom/google/android/play/core/tasks/Task;-><init>(Ljava/lang/Object;)V
                            return-object v2
                        """.trimIndent())
                    }
                }
            }
        } catch (e: Exception) {
            // IntegrityManager not present, skip
        }

        // 5. IntegrityTokenResponse.token() getter bypass
        try {
            integrityTokenResponseFingerprint.method.addInstructions(0, "const-string v0, \"fake_integrity_token\"\nreturn-object v0")
        } catch (e: Exception) {
            // Not present, skip
        }

        // 6. PackageManager.getInstallerPackageName() bypass — return "com.android.vending"
        try {
            packageManagerFingerprint.method.addInstructions(0, "const-string v0, \"com.android.vending\"\nreturn-object v0")
        } catch (e: Exception) {
            // Not present, skip
        }
    }
}
