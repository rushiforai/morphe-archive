package app.morphe.patches.cpux

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.bytecodePatch

// ============================================================================
// VERSÃO SUPORTADA: 4.1.8 (versionCode 418). NÃO TESTADO em aparelho.
//
// O app embute só a checagem de licença do PairIP (sem libpairipcore.so e sem assets
// virtualizados). Ela é chamada em Application.attachBaseContext e em
// LicenseContentProvider.onCreate; se falha (APK re-assinado), a LicenseActivity fecha o app.
// Mesmo corte do Blackmagic Camera: LicenseClient.checkLicense(Context) é público, estático
// e pertence ao SDK (nome não ofuscado). Devolver na hora = nunca iniciar a checagem.
// ============================================================================

private object CpuxPairIpCheckLicenseFingerprint : Fingerprint(
    definingClass = "Lcom/pairip/licensecheck/LicenseClient;",
    name = "checkLicense",
    returnType = "V",
    parameters = listOf("Landroid/content/Context;"),
)

@Suppress("unused")
val cpuxDisableLicenseCheckPatch = bytecodePatch(
    description = "Stops the Play license check that closes the app when it detects a modified build. Required for the other patches to work.",
    default = true,
) {
    compatibleWith(CPUXCompatibility.CPUX)

    execute {
        CpuxPairIpCheckLicenseFingerprint.method.addInstructions(0, "return-void")
    }
}
