package app.morphe.patches.glassify

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.bytecodePatch

// Os anúncios do Glassify (AdMob, intersticial) só são pedidos para quem não é Pro; o patch
// "Glassify Unlock Pro" já faz o app se comportar como Pro. Este patch é a segunda camada:
// o app nem chega a pedir o anúncio ao servidor (menos rede, menos rastreio).
//
// dependsOn(Unlock Pro) de propósito: sem o estado Pro, o fluxo do app espera o anúncio
// carregar e mostra um aviso "tente de novo" / "bloqueador de anúncios". Com o Pro ativo
// esse caminho nunca é percorrido.
@Suppress("unused")
val glassifyRemoveAdsPatch = bytecodePatch(
    name = "Glassify Remove Ads",
    description = "Removes the full-screen ads and stops the app from requesting them.",
    default = true,
) {
    compatibleWith(GLASSIFY_COMPATIBILITY)

    dependsOn(glassifyUnlockProPatch)

    execute {
        InterstitialLoadFingerprint.method.addInstructions(0, "return-void")
    }
}
