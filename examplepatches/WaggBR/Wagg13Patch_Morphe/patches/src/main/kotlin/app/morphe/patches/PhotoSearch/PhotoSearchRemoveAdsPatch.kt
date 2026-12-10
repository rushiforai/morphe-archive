package app.morphe.patches.photosearch

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.bytecodePatch

private const val RETURN_FALSE = """
    const/4 v0, 0x0
    return v0
"""

// O "Unlock Premium" já faz o SDK tratar o usuário como VIP, e VIP nunca vê anúncio. Este
// patch é a segunda camada: o AdsManager passa a dizer que NUNCA pode carregar nem exibir
// anúncio, então o app nem faz o pedido ao AdMob (menos rede, menos rastreio) e nenhum
// banner, nativo, intersticial, abertura ou recompensado aparece, mesmo se o estado VIP
// for perdido (por exemplo, ao limpar os dados do app).
//
// dependsOn(Unlock Premium) de propósito: sem o estado VIP o app mostra paywalls e pede
// "assista a um anúncio" para liberar recursos; com o anúncio bloqueado esse fluxo
// travaria. Com o VIP ativo esse caminho nunca é percorrido.
@Suppress("unused")
val photoSearchRemoveAdsPatch = bytecodePatch(
    name = "Photo Search Remove Ads",
    description = "Removes all ads (banners, full-screen and app-open ads) and stops the app from requesting them.",
    default = true,
) {
    compatibleWith(PHOTOSEARCH_COMPATIBILITY)

    dependsOn(photoSearchUnlockPremiumPatch)

    execute {
        AdsCanLoadFingerprint.method.addInstructions(0, RETURN_FALSE)
        AdsCanShowLoadedFingerprint.method.addInstructions(0, RETURN_FALSE)
    }
}
