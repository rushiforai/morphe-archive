package app.morphe.patches.cpuz

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.bytecodePatch

// ============================================================================
// VERSÃO SUPORTADA: 1.60 (versionCode 60), NÃO TESTADO em aparelho.
//
// Só há anúncio intersticial (AdMob), sem banner. Dois pontos:
//   1) MainActivity.w()  -> carrega o SDK (MobileAds.initialize) e pré-carrega o intersticial.
//      Não depende do flag da compra, então é anulado aqui.
//   2) MobileAdsInitProvider.attachInfo -> o provider do AdMob inicializa o SDK sozinho no boot
//      do processo (antes de qualquer Activity). Já só delega para um helper, sem chamar o super,
//      então devolver void equivale a "não inicializar".
// Quem exibe (d00.b) tolera "anúncio não carregado" (checa L != null).
//
// ATENÇÃO: w() também decide MainActivity.K (1 = Google Mobile Services presente) e é com K == 1
// que v() cria o cliente do Google Play Billing (campo R). Anulando w(), K fica 0, R fica null e
// o billing nunca sobe. Isso é seguro porque os leitores de R ou checam null (u()) ou só rodam
// dentro do fluxo de compra, que depende do botão "Remove Ads"; esse botão some quando
// MainActivity.O == true. Por isso este patch DEPENDE do "Unlock premium" (sozinho, o botão
// ficaria visível e o clique cairia em R == null).
// Os dois métodos são void; return-void no índice 0 não precisa de registrador.
// ============================================================================

private object LoadAdsFingerprint : Fingerprint(
    definingClass = CPUZ_MAIN_ACTIVITY,
    name = "w",
    returnType = "V",
    parameters = listOf(),
)

private object AdsInitProviderFingerprint : Fingerprint(
    definingClass = "Lcom/google/android/gms/ads/MobileAdsInitProvider;",
    name = "attachInfo",
    returnType = "V",
    parameters = listOf("Landroid/content/Context;", "Landroid/content/pm/ProviderInfo;"),
)

@Suppress("unused")
val cpuzRemoveAdsPatch = bytecodePatch(
    name = "Remove ads",
    description = "Stops the ad service from loading the full-screen ads. Requires \"Unlock premium\".",
    default = true,
) {
    dependsOn(cpuzUnlockPremiumPatch)
    compatibleWith(CPUZCompatibility.CPUZ)

    execute {
        listOf(LoadAdsFingerprint, AdsInitProviderFingerprint)
            .forEach { it.method.addInstructions(0, "return-void") }
    }
}
