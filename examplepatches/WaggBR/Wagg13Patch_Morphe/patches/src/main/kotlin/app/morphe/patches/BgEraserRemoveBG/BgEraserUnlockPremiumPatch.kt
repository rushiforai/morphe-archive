package app.morphe.patches.bgeraserremovebg

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.bytecodePatch

// Só insere instruções no índice 0 (nunca apaga), mesma regra dos outros patches do repo, para
// não gerar VerifyError por blocos try/catch órfãos.
//
// Lly;->f(Context)Z: .registers 10, 1 parâmetro (p0 = v9), então v0 é local e
// "const/4 v0, 0x1 + return v0" é seguro. Retornar antes de tudo também pula a checagem de
// assinatura que existe dentro deste método (a dos outros ~50 pontos fica por conta do
// "Spoof Signature").
private const val RETURN_TRUE = """
    const/4 v0, 0x1
    return v0
"""

// Como o app decide quem é Pro (2.381.110):
//  - A compra real é Google Play Billing (produtos inapp: removeads, vip.permanent,
//    breastenlarger.bodyeditor.photoeditor.vip.permanent; assinaturas: vip.month, vip.year,
//    vip.year2). La52;->a e Loe3;->h gravam nas SharedPreferences as chaves "removeads",
//    "vip.permanent" e "SubscribePro"; Lly;->f lê uma flag desse conjunto (e o Pro temporário
//    por prazo, Lly;->h).
//  - Tudo o mais (as 152 chamadas: AiBgSelectActivity, AiHairActivity, IDPhoto, ImageExpand,
//    ImageEnhance, ImageRemove, CutoutResult, selos PRO, o "isPro" passado por Bundle para
//    Lw81 etc.) só pergunta a Lly;->f. Forçar true cobre tudo isso sem tocar nas telas.
//  - Se uma tela abrir o paywall mesmo assim, o resultado do Billing não revoga nada: o
//    método nunca mais lê a flag.
//
// Limites: os recursos de IA (AI Background, AI Hair, AI Avatar, Expand, Enhance, ID Photo) rodam
// em servidor da collageteam; o patch destrava o cliente, mas o servidor continua dono das
// próprias regras (cota, fila, fora do ar). Não dá para saber isso sem testar no aparelho.
@Suppress("unused")
val bgEraserUnlockPremiumPatch = bytecodePatch(
    name = "Remove BG Unlock Premium",
    description = "Unlocks all Pro features without a subscription and removes the paywalls and \"watch an ad to unlock\" prompts.",
    default = true,
) {
    compatibleWith(BGERASER_COMPATIBILITY)

    // Sem o spoof o app crasha ao abrir (APK reassinado + anti-adulteração). Ver
    // BgEraserSpoofSignaturePatch.kt.
    dependsOn(bgEraserSpoofSignaturePatch)

    execute {
        IsProFingerprint.method.addInstructions(0, RETURN_TRUE)
    }
}
