package app.morphe.patches.blackmagiccamera

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.bytecodePatch

// ============================================================================
// VERSÃO SUPORTADA: 3.6.1.0001 (versionCode 26121004). NÃO TESTADO em aparelho.
//
// A 3.5.2 embute o PairIP (presente também na 3.6.1: com.pairip.* em classes.dex) (com.pairip.application.Application / com.pairip.licensecheck.*),
// um checador de integridade de distribuição de terceiro (não é SDK da Blackmagic nem trava de
// recurso pago -- o app continua gratuito e sem Play Billing nessa versão). Ele roda em segundo
// plano a partir do Application.attachBaseContext e, se a checagem falhar, a LicenseActivity
// fecha o app (showErrorDialog / showPaywallAndCloseApp / exitApp). Qualquer APK recompilado
// (assinatura diferente da Play Store) tende a falhar nessa checagem, o que inclui o resultado
// de QUALQUER um dos outros patches deste pacote -- sem desligar isso, nenhum dos outros patches
// chega a rodar na 3.5.2.
//
// Mesma anatomia e mesmo corte já usados no patch de Unlock Premium do Native Camera deste repo:
// `Lcom/pairip/licensecheck/LicenseClient;->checkLicense(Landroid/content/Context;)V` é o ponto
// de entrada público e estático de todo o fluxo (abre o serviço de licenciamento, valida a
// resposta, decide show/trial/erro). Classe e assinatura são do SDK do PairIP, não da Blackmagic,
// e não mudam de nome entre builds (R8 não ofusca uma lib de terceiro empacotada assim). Cortar
// aqui no início equivale a "nunca iniciar a checagem": devolve na hora, sem alterar nenhum outro
// método do PairIP nem mexer em assinatura/verificação de pacote.
// ============================================================================

private object PairIpCheckLicenseFingerprint : Fingerprint(
    definingClass = "Lcom/pairip/licensecheck/LicenseClient;",
    name = "checkLicense",
    returnType = "V",
    parameters = listOf("Landroid/content/Context;"),
)

@Suppress("unused")
val blackmagicCameraDisableLicenseCheckPatch = bytecodePatch(
    description = "Stops the license check that closes the app when it detects a modified build. Required for the other patches to work.",
    default = true,
) {
    compatibleWith(BlackmagicCameraCompatibility.BLACKMAGIC_CAMERA)

    execute {
        PairIpCheckLicenseFingerprint.methodOrNull?.addInstructions(0, "return-void")
    }
}
