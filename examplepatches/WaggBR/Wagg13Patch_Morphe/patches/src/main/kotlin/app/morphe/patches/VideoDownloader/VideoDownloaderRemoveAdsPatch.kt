package app.morphe.patches.videodownloader

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.bytecodePatch

private const val RETURN_FALSE = """
    const/4 v0, 0x0
    return v0
"""

// Segunda camada. O "Unlock Premium" já faz o app se tratar como comprador (A = 2), e nesse
// estado os dois métodos abaixo já devolvem false por conta própria. Aqui eles passam a
// devolver false sem nem consultar o estado, então o banner nunca é pedido ao SDK mesmo se
// o estado for perdido (limpar dados do app, por exemplo).
//
// dependsOn(Unlock Premium) de propósito: sem o estado "comprado" o app mostra o diálogo
// de "assista um vídeo para desbloquear" e esse fluxo dependeria de anúncio que não carrega.
//
// v0 é local nos dois (F: .registers 8, ins 2; G: .registers 6, ins 3 — conferido no 2.8.0).
@Suppress("unused")
val videoDownloaderRemoveAdsPatch = bytecodePatch(
    name = "Video Downloader Remove Ads",
    description = "Stops the app from requesting and showing banner ads.",
    default = true,
) {
    compatibleWith(VIDEODOWNLOADER_COMPATIBILITY)

    dependsOn(videoDownloaderUnlockPremiumPatch)
    dependsOn(videoDownloaderSpoofSignaturePatch)

    execute {
        BannerLoadFingerprint.method.addInstructions(0, RETURN_FALSE)
        BannerShowFingerprint.method.addInstructions(0, RETURN_FALSE)
    }
}
