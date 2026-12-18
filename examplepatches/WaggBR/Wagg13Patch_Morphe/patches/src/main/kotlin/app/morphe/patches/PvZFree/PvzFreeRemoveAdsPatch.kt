package app.morphe.patches.pvzfree

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.bytecodePatch

// Dois caminhos de anuncio convivem no 3.19.0:
//
// 1) ironSource (mediacao do GluAds) - e o caminho que serve o interstitial "Pre_Level",
//    o anuncio que aparece antes da partida (assets/GluAdsAndroidConfigProd.json:
//    interstitial/rewardedInterstitial = ironSource). O nativo (libpvz.so) chama os
//    managers via csdk.gluads.GluAdsNativeBridge e espera os eventos de placement.
//    Neutralizamos load/show/isLoaded dos dois managers:
//      - load: reporta "carregado" sem tocar na rede;
//      - isLoaded (RV): true; (interstitial): false, para o nativo seguir pelo caminho de
//        "sem anuncio" e nunca chamar show (era ele que congelava a intro da fase);
//      - show: nao abre player nenhum, so devolve o ciclo de eventos.
//    Os eventos sao entregues DEPOIS do retorno do metodo, pelo AdsHelper (extensao),
//    postados no main looper. Emiti-los de forma sincrona reentra na maquina de estados
//    nativa antes de o chamador marcar "anuncio em andamento" e a fase trava no primeiro
//    frame. A recompensa do video usa o caminho real (sendReward), com o reward do
//    placement vindo da configuracao viva.
//
// 2) Google IMA (com.popcap.pcsp.marketing) - player de video legado, tambem chamado pelo
//    codigo nativo. O jogo nativo chama LoadAd para pedir e ShowAd para exibir; ao terminar
//    espera os avisos notifyAdClicked e notifyAdClosed com o id do driver (mDriver, Long).
//      - loadAd: avisa "carregado" sem pedir nada, para o startup nativo continuar.
//      - ShowAd: nao abre o player; avisa "clicado" e "fechado" na hora e devolve true, para
//        o jogo seguir como se o video tivesse terminado (e entregar a recompensa, se havia).
//
// Registers: nenhum metodo tem .registers aumentado e todo bloco entra no indice 0, entao
// nenhum alvo de branch se move. ironSource: RV show (.locals 12), RV load (.locals 3),
// interstitial load/show (.locals 2) tem v0 livre; os dois isLoaded tem .locals 0, entao
// v0 = p0 e so e escrito antes do return imediato. IMA: v0 esta livre nos dois metodos.
@Suppress("unused")
val pvzFreeRemoveAdsPatch = bytecodePatch(
    name = "Remove ads",
    description = "Skips the video ads. Rewards from ad prompts are given right away.",
    default = true,
) {
    compatibleWith(PVZ_FREE_COMPATIBILITY)
    dependsOn(pvzFreeFixNotificationPatch)

    extendWith("extensions/extension.mpe")

    execute {
        // --- ironSource: interstitial (anuncio antes da partida) ---

        // show: devolve o ciclo started/finished sem abrir o player.
        IronSourceInterstitialShowFingerprint.method.addInstructions(
            0,
            """
                invoke-static {p0, p2}, Lapp/morphe/extension/pvzfree/AdsHelper;->fakeInterstitial(Ljava/lang/Object;Ljava/lang/String;)V
                return-void
            """.trimIndent(),
        )

        // load: reporta "carregado" sem tocar na rede.
        IronSourceInterstitialLoadFingerprint.method.addInstructions(
            0,
            """
                invoke-static {p0, p2}, Lapp/morphe/extension/pvzfree/AdsHelper;->fakeLoad(Ljava/lang/Object;Ljava/lang/String;)V
                return-void
            """.trimIndent(),
        )

        // isLoaded: "sem anuncio", para o nativo pegar o caminho de no-fill e nunca chamar show.
        IronSourceInterstitialIsLoadedFingerprint.method.addInstructions(
            0,
            """
                const/4 v0, 0x0
                return v0
            """.trimIndent(),
        )

        // --- ironSource: rewarded video (recompensa sem video) ---

        // show: p1 = adType, p2 = placement, ambos intactos no indice 0.
        IronSourceRvShowFingerprint.method.addInstructions(
            0,
            """
                invoke-static {p0, p1, p2}, Lapp/morphe/extension/pvzfree/AdsHelper;->fakeRewarded(Ljava/lang/Object;Ljava/lang/String;Ljava/lang/String;)V
                return-void
            """.trimIndent(),
        )

        // load: reporta "carregado" sem tocar na rede.
        IronSourceRvLoadFingerprint.method.addInstructions(
            0,
            """
                invoke-static {p0, p2}, Lapp/morphe/extension/pvzfree/AdsHelper;->fakeLoad(Ljava/lang/Object;Ljava/lang/String;)V
                return-void
            """.trimIndent(),
        )

        // isLoaded: precisa continuar true, senao a UI falha com "Something seems to have
        // gone wrong" porque o show() (que entrega a recompensa) nunca e chamado.
        IronSourceRvIsLoadedFingerprint.method.addInstructions(
            0,
            """
                const/4 v0, 0x1
                return v0
            """.trimIndent(),
        )

        // --- Google IMA (player de video legado) ---

        ImaLoadAdFingerprint.method.addInstructions(
            0,
            """
                iget-object v0, p0, Lcom/popcap/pcsp/marketing/ima/GoogleImaAgent;->mLoadAdCallback:Lcom/popcap/pcsp/marketing/ima/GoogleImaAgent${'$'}LoadAdCallback;
                invoke-virtual {v0}, Lcom/popcap/pcsp/marketing/ima/GoogleImaAgent${'$'}LoadAdCallback;->onLoaded()V
                return-void
            """.trimIndent(),
        )

        ImaShowAdFingerprint.method.addInstructions(
            0,
            """
                iget-object v0, p0, Lcom/popcap/pcsp/marketing/GoogleImaDriver;->mDriver:Ljava/lang/Long;
                invoke-virtual {v0}, Ljava/lang/Long;->longValue()J
                move-result-wide v0
                invoke-direct {p0, v0, v1}, Lcom/popcap/pcsp/marketing/GoogleImaDriver;->notifyAdClicked(J)V
                invoke-direct {p0, v0, v1}, Lcom/popcap/pcsp/marketing/GoogleImaDriver;->notifyAdClosed(J)V
                const/4 v0, 0x1
                return v0
            """.trimIndent(),
        )
    }
}
