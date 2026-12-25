package app.morphe.patches.payback

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.bytecodePatch

// ============================================================================
// PATCH INTERNO (sem name): dependência oculta puxada por dependsOn(...) dos
// patches visíveis do app (AGENTS.md / patcher-notes §19).
//
// O Payback 3 usa o PairIP de license-check em Java puro: o manifest aponta
// android:name="com.pairip.application.Application", e attachBaseContext chama
// LicenseClient.checkLicense(Context). NÃO há libpairipcore.so nem VMRunner/
// StartupLauncher no APK — então não há o crash nativo do patcher-notes §13; o
// risco é só o check de licença falhar num APK re-assinado (paywall/System.exit).
//
// Neutralizar checkLicense com return-void no índice 0 impede a checagem sem
// tocar em nada que o jogo precisa. Se o device ainda assim travar por checagem
// repetida, o próximo passo é neutralizar o LicenseContentProvider aqui mesmo.
// ============================================================================

private object LicenseClientCheckLicenseFingerprint : Fingerprint(
    definingClass = "Lcom/pairip/licensecheck/LicenseClient;",
    name = "checkLicense",
    returnType = "V",
    parameters = listOf("Landroid/content/Context;"),
)

@Suppress("unused")
val paybackDisablePairipPatch = bytecodePatch {
    compatibleWith(PaybackCompatibility.PAYBACK_3)

    execute {
        LicenseClientCheckLicenseFingerprint.method.addInstructions(0, "return-void")
    }
}
