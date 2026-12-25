package app.morphe.patches.videodownloader

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.instructions
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.bytecodePatch
import com.android.tools.smali.dexlib2.Opcode

// Só insere instruções (nunca apaga), mesma regra dos outros patches do repo, para não
// gerar VerifyError por blocos try/catch órfãos.
//
// Como o app decide quem é "Premium" (2.8.0):
//  - A única compra de verdade é o produto "video.downloader.videodownloader.removeads"
//    (Google Play Billing). j44.onQueryPurchasesResponse grava Lew0;->A = 2 para ela
//    (e 4/1 para monthly/yearly, na mesma função).
//  - Todo o resto (anúncios, menu "Remove Ads", diálogos de "assista um vídeo para
//    desbloquear" em Toques/Categorias) só lê "A != 0".
// Forçar A = 2 logo depois de o singleton ser criado cobre tudo isso sem tocar nas telas.
//
// O ponto de inserção é depois do único "sput-object ... Lew0;->T" de Lew0;->a(): é onde
// os dois caminhos de carga (MMKV e SharedPreferences) já convergiram. Nesse ponto v0 é a
// instância nova e v1 está livre (v1..v8 são locais, v9 é o Context e não é mais lido
// por este trecho). O ramo "já existe" (if-nez v0 -> sget T) também chega com v0 = T,
// então o código inserido é seguro mesmo se o rótulo for movido para ele.
@Suppress("unused")
val videoDownloaderUnlockPremiumPatch = bytecodePatch(
    name = "Video Downloader Unlock Premium",
    description = "Marks the app as having the Remove Ads purchase: no ads, no \"Remove Ads\" menu items and no watch-a-video-to-unlock prompts.",
    default = true,
) {
    compatibleWith(VIDEODOWNLOADER_COMPATIBILITY)

    // Sem o spoof o app abre com "integridade comprometida" (APK reassinado). Ver
    // VideoDownloaderSpoofSignaturePatch.kt.
    dependsOn(videoDownloaderSpoofSignaturePatch)

    execute {
        val method = AppStateSingletonFingerprint.method
        val sputIndex = method.instructions.indexOfFirst { it.opcode == Opcode.SPUT_OBJECT }
        if (sputIndex < 0) {
            throw PatchException(
                "Video Downloader: sput-object do singleton não encontrado em Lew0;->a(). " +
                    "Versão do app diferente de 2.8.0?",
            )
        }

        method.addInstructions(
            sputIndex + 1,
            """
                const/4 v1, 0x2
                iput v1, v0, Lew0;->A:I
            """,
        )
    }
}
