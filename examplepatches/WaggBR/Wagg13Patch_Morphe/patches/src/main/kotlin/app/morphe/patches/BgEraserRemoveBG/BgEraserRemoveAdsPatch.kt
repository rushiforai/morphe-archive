package app.morphe.patches.bgeraserremovebg

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.bytecodePatch

private const val RETURN_FALSE = """
    const/4 v0, 0x0
    return v0
"""

private const val RETURN_TRUE = """
    const/4 v0, 0x1
    return v0
"""

// O "Unlock Premium" já faz o app se tratar como Pro e, nesse estado, Lly;->a(Context) já devolve
// false sozinho. Este patch é a segunda camada, em dois pontos:
//
//  1. Lly;->a(Context)Z ("deve mostrar anúncio?") passa a devolver false sem consultar nada:
//     banner, splash com anúncio e telas de resultado seguem sem anúncio mesmo se o estado Pro
//     for perdido (limpar dados do app, por exemplo). .registers 4, 1 parâmetro (p0 = v3): v0 é local.
//
//  2. Ldu;->i(Context)Z (limite diário de cliques, true = "não carregue anúncio") passa a devolver
//     true. Ele é a primeira checagem de TODOS os gerenciadores de carregamento (rewarded Lc05,
//     intersticial/abertura Lzh2, banner Llt, nativo Lt53), então o app nem chama o AdMob e, por
//     tabela, nem os adaptadores de mediação (InMobi, Meta, Pangle) — menos rede e menos rastreio.
//     O gerenciador cai no ramo normal de "falha de carregamento" (avisa o listener Lst2 e segue o
//     fluxo sem anúncio). .registers 12, 2 parâmetros (p0 = v10, p1 = v11): v0 é local.
//
// dependsOn(Unlock Premium) de propósito: sem o estado Pro o app mostra "assista a um anúncio para
// liberar" (AIBG_Unlock, AIPic_Unlock...) e esse fluxo dependeria de anúncio que nunca carrega.
// Com o Pro ativo esse caminho nunca é percorrido.
//
// Não removido de propósito (continua no APK): os SDKs de anúncio e os providers do manifest
// (MobileAdsInitProvider, InMobiInitProvider...) ainda inicializam; só não pedem nem mostram anúncio.
@Suppress("unused")
val bgEraserRemoveAdsPatch = bytecodePatch(
    name = "Remove BG Remove Ads",
    description = "Removes all ads (banners, full-screen, app-open, native and rewarded) and stops the app from requesting them.",
    default = true,
) {
    compatibleWith(BGERASER_COMPATIBILITY)

    dependsOn(bgEraserUnlockPremiumPatch)
    dependsOn(bgEraserSpoofSignaturePatch)

    execute {
        ShouldShowAdsFingerprint.method.addInstructions(0, RETURN_FALSE)
        AdLoadBlockedFingerprint.method.addInstructions(0, RETURN_TRUE)
    }
}
