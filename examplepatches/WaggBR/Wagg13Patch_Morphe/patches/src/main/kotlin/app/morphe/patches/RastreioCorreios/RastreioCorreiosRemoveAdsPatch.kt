package app.morphe.patches.rastreiocorreios

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.addInstructionsWithLabels
import app.morphe.patcher.patch.bytecodePatch

// ============================================================================
// VERSÃO SUPORTADA: 1.8.21 (versionCode 127).
// VERIFICADO em 2026-11-29 no Poco X6: o item de compra "Remover propagandas" não aparece.
//
// Anúncios do app: AdMob (banner adaptativo, nativo, abertura/app-open e intersticial), com
// mediação (AppLovin, Vungle, Meta, Pangle). Tudo passa por ue5.N() ("deve exibir anúncios?"),
// que o "Unlock premium" já força para false; este patch cobre o que sobra:
//
//  1) SplashScreen.A() carrega o intersticial da abertura SEM consultar N() (só é chamado quando
//     a Splash conclui que não há compra: erro de billing em h(I), exceção em l(), ou D() == false).
//     Aqui A() passa a fazer o mesmo que l() faz quando há compra: abre o link recebido (C) se
//     houver, senão a MainActivity (D). B() = "a intent trouxe um link http?".
//  2) Providers que inicializam SDK de anúncio sozinhos no boot: AdMob
//     (MobileAdsInitProvider.attachInfo, helper de init sem super) e os onCreate()Z de
//     AppLovinInitProvider, AudienceNetworkContentProvider e VungleProvider. Todos devolvem
//     cedo, então nenhum kit de anúncio fala com a rede nem cria views.
//
// O item "Nossos Aplicativos" do drawer tem um selo "Ad", mas é um link fixo do desenvolvedor
// (não é inventário de anúncio) e continua visível.
//
// Depende do "Unlock premium" (como no CPU-Z): ele é quem zera N() e esconde o item de menu
// "Remover propagandas".
//
// REGRA: só ADICIONA instruções no índice 0 (nunca apaga). A() tem .locals 4, v0 livre.
// ============================================================================

private const val SPLASH_SCREEN = "Lcom/devplank/rastreiocorreios/SplashScreen;"

private object SplashLoadAdFingerprint : Fingerprint(
    definingClass = SPLASH_SCREEN,
    name = "A",
    returnType = "V",
    parameters = listOf(),
)

private object AdsInitProviderFingerprint : Fingerprint(
    definingClass = "Lcom/google/android/gms/ads/MobileAdsInitProvider;",
    name = "attachInfo",
    returnType = "V",
    parameters = listOf("Landroid/content/Context;", "Landroid/content/pm/ProviderInfo;"),
)

/** Providers de mediacao que inicializam o SDK sozinhos no boot do processo. */
private object AppLovinInitProviderFingerprint : Fingerprint(
    definingClass = "Lcom/applovin/sdk/AppLovinInitProvider;",
    name = "onCreate",
    returnType = "Z",
    parameters = listOf(),
)

private object AudienceNetworkProviderFingerprint : Fingerprint(
    definingClass = "Lcom/facebook/ads/AudienceNetworkContentProvider;",
    name = "onCreate",
    returnType = "Z",
    parameters = listOf(),
)

private object VungleProviderFingerprint : Fingerprint(
    definingClass = "Lcom/vungle/ads/VungleProvider;",
    name = "onCreate",
    returnType = "Z",
    parameters = listOf(),
)

@Suppress("unused")
val rastreioCorreiosRemoveAdsPatch = bytecodePatch(
    name = "Remove ads",
    description = "Removes all ad types and stops the ad service from starting. Requires \"Unlock premium\".",
    default = true,
) {
    dependsOn(rastreioCorreiosUnlockPremiumPatch)
    compatibleWith(RastreioCorreiosCompatibility.RASTREIO_CORREIOS)
    dependsOn(rastreioCorreiosDisablePairipPatch)

    execute {
        // Splash sem intersticial: segue o mesmo caminho de quem já comprou.
        SplashLoadAdFingerprint.method.addInstructionsWithLabels(
            0,
            """
                invoke-virtual {p0}, $SPLASH_SCREEN->B()Z
                move-result v0
                if-eqz v0, :open_main
                invoke-virtual {p0}, $SPLASH_SCREEN->C()V
                return-void
                :open_main
                invoke-virtual {p0}, $SPLASH_SCREEN->D()V
                return-void
            """,
        )

        AdsInitProviderFingerprint.method.addInstructions(0, "return-void")

        // onCreate()Z devolve true = "provider inicializado", sem carregar o SDK.
        for (provider in listOf(
            AppLovinInitProviderFingerprint,
            AudienceNetworkProviderFingerprint,
            VungleProviderFingerprint,
        )) {
            provider.method.addInstructions(
                0,
                """
                    const/4 v0, 0x1
                    return v0
                """,
            )
        }
    }
}
