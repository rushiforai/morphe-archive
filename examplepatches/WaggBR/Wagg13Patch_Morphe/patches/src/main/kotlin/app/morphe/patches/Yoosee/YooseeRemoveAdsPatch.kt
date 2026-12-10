package app.morphe.patches.yoosee

import app.morphe.patcher.extensions.InstructionExtensions.addInstructionsWithLabels
import app.morphe.patcher.patch.bytecodePatch

// ============================================================================
// Em vez de apagar código, cada kit de anúncio responde "tempo esgotado" logo na primeira
// instrução, chamando o próprio ouvinte do app (hl.e.onTimeout). É o mesmo caminho que o app já
// segue quando a rede de anúncios demora demais, então cada tela faz o que sempre fez sem anúncio:
//
//   Splash  wm.b$e.onTimeout  -> LogoActivity$b.a -> LogoActivityVM.adLoadFinish (abre o app)
//   Banner  SettingFrag$g / oi.f$b / ...  esconde o contêiner do banner (setVisibility GONE)
//   Reward  WebViewActivity.onTimeout  -> devolve ao JS da página o estado "sem vídeo"
//
// Nomes ofuscados (6.47.1): configuração Lil/f; (splash), Lil/a; (banner), Lil/e; (premiado);
// ouvinte Lhl/e;. Os getters são il.f.d(), il.a.d() e il.e.c(); todos devolvem o Lhl/e;.
// Cada bloco só ADICIONA instruções no índice 0 (nunca apaga), então não há VerifyError por
// blocos try/catch órfãos. Os registradores v0 estão livres (.registers 7, 7 e 6; 2 de entrada).
// ============================================================================

private const val TIMEOUT_LISTENER = "Lhl/e;"

private fun timeoutSmali(configType: String, getter: String) = """
    invoke-virtual {p1}, $configType->$getter()$TIMEOUT_LISTENER
    move-result-object v0
    if-eqz v0, :no_listener
    invoke-interface {v0}, $TIMEOUT_LISTENER->onTimeout()V
    :no_listener
    return-void
"""

@Suppress("unused")
val yooseeRemoveAdsPatch = bytecodePatch(
    name = "Yoosee Remove Ads",
    description = "Removes the opening ad, banners and rewarded videos, and stops the ad service from starting.",
    default = true,
) {
    compatibleWith(YOOSEE_COMPATIBILITY)

    execute {
        // Anúncio de abertura (tela de logo).
        SplashAdLoadFingerprint.method.addInstructionsWithLabels(
            0,
            timeoutSmali("Lil/f;", "d"),
        )

        // Banners (Configurações, lista de dispositivos, páginas web).
        BannerAdLoadFingerprint.method.addInstructionsWithLabels(
            0,
            timeoutSmali("Lil/a;", "d"),
        )

        // Vídeo premiado (páginas web de "ver anúncio para ganhar").
        RewardAdLoadFingerprint.method.addInstructionsWithLabels(
            0,
            timeoutSmali("Lil/e;", "c"),
        )

        // Inicialização do SDK da Gwell (e das redes de terceiros que ele sobe: AppLovin, Pangle,
        // Mintegral, Unity etc.). Sem init, GwAdManager.hasInitSDK() fica falso e os demais pontos
        // que consultam o SDK (getPrivilegeUrl, clearAdConfig, updateAdInfo) já saem cedo.
        AdSdkInitFingerprint.method.addInstructionsWithLabels(0, "return-void")
    }
}
