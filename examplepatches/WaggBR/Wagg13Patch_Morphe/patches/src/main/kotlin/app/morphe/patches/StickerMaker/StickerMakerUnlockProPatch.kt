package app.morphe.patches.stickermaker

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.bytecodePatch

// Só insere instruções (nunca apaga), mesma regra dos outros patches do repo.
//
// Le61;->d()Z é o único leitor do estado "isPro" (SharedPreferences, padrão false). Devolver
// true logo no início faz o app se comportar como assinante em tudo que é decidido no
// próprio aparelho: banners/intersticiais/nativos escondidos, telas "Pro" fechadas
// (ProActivity/ProOffActivity.finish), limites e marcas do editor (recorte, contorno,
// fundos, adesivos Pro), popups de oferta (Lbn;->n devolve false).
// d() é estático sem parâmetros, .registers 2 → v0 é local.
//
// NÃO desbloqueia o que o servidor decide: a geração de figurinhas por IA ("AiFreeCount",
// token de compra validado no backend) continua limitada.
@Suppress("unused")
val stickerMakerUnlockProPatch = bytecodePatch(
    name = "StickerMaker Unlock Pro",
    description = "Marks the app as Pro: no ads, no Pro paywalls or offer pop-ups, and the Pro-only editor tools unlocked.",
    default = true,
) {
    compatibleWith(STICKERMAKER_COMPATIBILITY)

    // Sem o spoof o app falha ao reassinar: a ProOffActivity compara a assinatura em Java
    // (crash) e o libmyapp.so só descriptografa os assets se o hash bater.
    dependsOn(stickerMakerSpoofSignaturePatch)

    execute {
        IsProFingerprint.method.addInstructions(
            0,
            """
                const/4 v0, 0x1
                return v0
            """,
        )
    }
}
