package app.morphe.patches.stickermaker

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.bytecodePatch

private const val RETURN_FALSE = """
    const/4 v0, 0x0
    return v0
"""

// Segunda camada. Com "Unlock Pro" todo ponto que pede anúncio já checa Le61.d() e desiste.
// Aqui os pontos de entrada do gerenciador de anúncios deixam de fazer qualquer coisa, então
// nenhum SDK (AdMob, Pangle, Meta, InMobi, Moloco, Bigo, myTarget) é acionado mesmo que o
// estado Pro se perca (limpar dados do app, por exemplo) e cobre os caminhos que não
// checam Pro: o Handler (Lop;->handleMessage -> Lxv4;->a) e o anúncio nativo (Lzx3;->s, Lsd;->run).
//
// Registradores: Lp03;->b tem .registers 7 / ins 2 → v0 é local. Os demais são V e usam só
// return-void.
@Suppress("unused")
val stickerMakerRemoveAdsPatch = bytecodePatch(
    name = "StickerMaker Remove Ads",
    description = "Stops the app from requesting and showing any ad (interstitial, app open, native and banner).",
    default = true,
) {
    compatibleWith(STICKERMAKER_COMPATIBILITY)

    dependsOn(stickerMakerUnlockProPatch)

    execute {
        ShowAdFingerprint.method.addInstructions(0, RETURN_FALSE)
        PreloadAdFingerprint.method.addInstructions(0, "return-void")
        RequestAdFingerprint.method.addInstructions(0, "return-void")
        NativeAdBindFingerprint.method.addInstructions(0, "return-void")
    }
}
