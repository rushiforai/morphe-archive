package app.morphe.patches.snaptube

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.bytecodePatch

private const val RETURN_FALSE = """
    const/4 v0, 0x0
    return v0
"""

// t74.g() tem .locals 1 (v0 livre). p1 e p2 (posição e extras) também podem ser reaproveitados
// porque o método devolve logo em seguida. O o.mg$b é o mesmo "bloqueado" que o próprio app
// devolve em "over max negative score", com o motivo nulo.
private const val BLOCK_AD_DECISION = """
    new-instance v0, Lo/mg${'$'}b;
    const-string p1, "Blocked by patch"
    const/4 p2, 0x0
    invoke-direct {v0, p1, p2}, Lo/mg${'$'}b;-><init>(Ljava/lang/String;Ljava/lang/String;)V
    return-object v0
"""

// Duas camadas, as duas pelos caminhos que o próprio app já usa para "sem anúncio":
//
// 1) Chave geral (o.ni.h): quando devolve false, a abertura (SplashAdManager, motivo
//    "isGlobalDisable") e os anúncios de lista, detalhe e download (PhoenixApplication.n())
//    simplesmente não são montados.
// 2) Decisão por posição (o.t74.g): toda posição passa por aqui para carregar, exibir ou
//    pré-carregar. Bloqueada, o app segue o fluxo sem o anúncio. Isso cobre também o
//    "assista a um anúncio para baixar" (anúncio recompensado), que cai direto no download.
//
// Não removemos as classes dos SDKs de anúncio de propósito: o app continua montando os
// mesmos objetos e só nunca recebe permissão para carregar nada.
@Suppress("unused")
val snaptubeRemoveAdsPatch = bytecodePatch(
    name = "Remove ads",
    description = "Removes all ads, including the \"watch an ad to download\" prompts.",
    default = true,
) {
    compatibleWith(SNAPTUBE_COMPATIBILITY)
    dependsOn(snaptubeSpoofSignaturePatch)
    dependsOn(snaptubeDisableUpdatesPatch)

    dependsOn(snaptubeSpoofOfficialPatch)
    dependsOn(snaptubeDisableCrackScreenPatch)

    execute {
        AdsGlobalSwitchFingerprint.method.addInstructions(0, RETURN_FALSE)
        AdPositionDecisionFingerprint.method.addInstructions(0, BLOCK_AD_DECISION)
    }
}
