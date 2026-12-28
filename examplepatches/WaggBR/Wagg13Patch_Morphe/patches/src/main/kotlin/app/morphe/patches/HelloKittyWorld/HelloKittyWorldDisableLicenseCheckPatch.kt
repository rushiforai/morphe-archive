package app.morphe.patches.hellokittyworld

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.bytecodePatch

// Hello Kitty World 8.7 — PairIP license check.
//
// O APK original usa com.pairip.application.Application (android:name no manifest) como
// Application: attachBaseContext chama LicenseClient.checkLicense(context). A checagem roda
// no device contra o Play Store/Vending; num APK re-assinado (Morphe) ou sem licença do Play
// ela falha e a LicenseActivity abre a página do Play Store (LAUNCH_PLAY_PASS_PAYWALL_PAGE)
// e encerra o jogo. Sintoma no S25 Ultra: ao abrir o jogo, o Play Store aparece por cima.
//
// O APK não tem libpairipcore.so nem VMRunner/SignatureCheck — só a árvore licensecheck
// leve (47 classes em classes.dex). LicenseClient.checkLicense(Context) é o ponto de entrada
// público, estático e não ofuscado de todo o fluxo (chamado em Application.attachBaseContext);
// devolver na hora equivale a nunca iniciar a checagem. Mesmo corte dos patches de licença
// da Blackmagic Camera e CPUX deste repo.
//
// Patch essencial: sem nome (não aparece na seleção) e dependência de todos os patches
// visíveis do app (patcher-notes §19).
private object HelloKittyWorldPairIpCheckLicenseFingerprint : Fingerprint(
    definingClass = "Lcom/pairip/licensecheck/LicenseClient;",
    name = "checkLicense",
    returnType = "V",
    parameters = listOf("Landroid/content/Context;"),
)

@Suppress("unused")
val helloKittyWorldDisableLicenseCheckPatch = bytecodePatch(
    description = "Stops the PairIP license check that opens the Play Store and closes the app when it detects a modified build. Required for the other patches to work.",
    default = true,
) {
    compatibleWith(HELLO_KITTY_WORLD_COMPATIBILITY)

    execute {
        HelloKittyWorldPairIpCheckLicenseFingerprint.method.addInstructions(0, "return-void")
    }
}
