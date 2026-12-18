/*
 * Copyright (C) 2026 Wagg13
 * SPDX-License-Identifier: GPL-3.0-only
 */
package app.morphe.patches.gbclube

import app.morphe.patcher.extensions.InstructionExtensions.addInstructionsWithLabels
import app.morphe.patcher.patch.bytecodePatch

// Os anúncios do GB Clube são AdMob através do plugin google_mobile_ads. O Dart chama
// MethodChannel "plugins.flutter.io/google_mobile_ads" e o nativo responde em
// h8/I;->onMethodCall(S7/i call, S7/j$d result), o handler do plugin (classe ofuscada).
//
// Todos os métodos de carregamento começam com "load": loadBannerAd, loadAdManagerBannerAd,
// loadInterstitialAd, loadAdManagerInterstitialAd, loadRewardedAd, loadRewardedInterstitialAd,
// loadNativeAd, loadFluidAd, loadAppOpenAd (conferidos no switch de hash do método).
// Nenhum outro método do canal começa com "load". Então, no início de onMethodCall:
//   - se call.method começa com "load": responde result.success(null) e sai;
//   - senão: segue o fluxo original.
// Sem anúncio carregado, o Dart não cria banner/intersticial/rewarded (o AdWidget fica vazio).
//
// Limitação: o SDK do AdMob continua inicializado (MobileAdsInitProvider), e a inicialização
// de consentimento (UMP) não é alterada. Só bloqueamos a criação de anúncios.
// Par com "Unlock Premium": sem VIP, alguns fluxos esperam anúncio recompensado para liberar
// recurso, e com o premium desbloqueado esses fluxos não são acionados.
//
// Regras do repo: só insere instruções, nunca apaga. Usa v0/v1 temporários, que o preâmbulo
// original sobrescreve depois. p1/p2 (call e result) ficam em v21/v22 (registerCount 23) e NÃO
// cabem em nenhuma instrução de registrador de 4 bits — nem iget/invoke (35c/22c) nem
// move-object (12x tem dois campos de 4 bits!) — armadilha patcher-notes §3.1. Então primeiro
// copiamos p1/p2 para v0/v1 com move-object/from16 (22x: destino 8 bits, origem 16 bits).
//
// Label no FIM do bloco de smali é interpretado pelo patcher como external label (addInstructions-
// WithLabels anexa "nop" só para os externalLabels passados; um label final sem instrução depois
// cai no externalLabels[0] de array vazio -> IndexOutOfBounds). Por isso o bloco termina com
// ":label\nnop": o alvo do branch é o nop inserido, e o fluxo segue para o código original.
private const val ON_METHOD_CALL_CLASS = "Lh8/I;"

private val BLOCK_LOAD_ADS_SMALI = """
    move-object/from16 v0, p1
    iget-object v1, v0, LS7/i;->a:Ljava/lang/String;
    const-string v0, "load"
    invoke-virtual {v1, v0}, Ljava/lang/String;->startsWith(Ljava/lang/String;)Z
    move-result v0
    if-eqz v0, :gbclube_keep_method_call
    move-object/from16 v0, p2
    const/4 v1, 0x0
    invoke-interface {v0, v1}, LS7/j${'$'}d;->a(Ljava/lang/Object;)V
    return-void
    :gbclube_keep_method_call
    nop
"""

@Suppress("unused")
val gbClubeRemoveAdsPatch = bytecodePatch(
    name = "Remove ads",
    description = "Stops the app from loading AdMob banner, interstitial, rewarded and native ads.",
    default = true,
) {
    compatibleWith(GBCLUBE_COMPATIBILITY)

    dependsOn(gbClubeIntegrityFixPatch)

    execute {
        val handler = mutableClassDefBy(classDefBy(ON_METHOD_CALL_CLASS))
            .methods
            .first { it.name == "onMethodCall" }

        handler.addInstructionsWithLabels(0, BLOCK_LOAD_ADS_SMALI)
    }
}
