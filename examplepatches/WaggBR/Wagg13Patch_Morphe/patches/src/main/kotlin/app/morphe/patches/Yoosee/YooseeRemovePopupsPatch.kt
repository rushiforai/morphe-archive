package app.morphe.patches.yoosee

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.bytecodePatch

// ============================================================================
// Todas as promoções do Yoosee chegam do servidor como "mensagens do sistema" e são lidas pelas
// telas através de NoticeMgrApiImpl. Aqui os getters passam a responder "não há nada":
//   - listas: ArrayList vazia (nova a cada chamada; algumas telas fazem addAll/iteram);
//   - itens únicos e avisos em janela: null (todas as telas já tratam null, porque a própria
//     API pode estar ausente: "INoticeMgrApi? ... ?.getFloatBanner()").
// Só insere instruções no índice 0 (nunca apaga), mesma regra dos demais patches do repo.
// Registradores: todos os getters têm v0 livre (.registers >= 2 com 1 de entrada).
// ============================================================================

private const val EMPTY_LIST = """
    new-instance v0, Ljava/util/ArrayList;
    invoke-direct {v0}, Ljava/util/ArrayList;-><init>()V
    return-object v0
"""

private const val RETURN_NULL = """
    const/4 v0, 0x0
    return-object v0
"""

@Suppress("unused")
val yooseeRemovePopupsPatch = bytecodePatch(
    name = "Yoosee Remove Pop-ups",
    description = "Hides the promotional notice window, promo banners and the floating promotion icons.",
    default = true,
) {
    compatibleWith(YOOSEE_COMPATIBILITY)

    execute {
        // Faixas promocionais (home, topo da lista, eventos, monitor, "meu").
        BannerListFingerprints.forEach { it.method.addInstructions(0, EMPTY_LIST) }
        SingleBannerFingerprints.forEach { it.method.addInstructions(0, RETURN_NULL) }

        // Janela de aviso H5 que a lista de dispositivos abre sozinha.
        NoticeDialogFingerprints.forEach { it.method.addInstructions(0, RETURN_NULL) }

        // Ícone/janela flutuante de promoção de serviço: não baixa as promoções e não consulta
        // por dispositivo (o listener nunca é chamado, como se não houvesse promoção).
        // updateFloatWind é uma função suspend: devolver Unit (Lkotlin/y;->a) = "terminou".
        FloatWindowUpdateFingerprint.method.addInstructions(
            0,
            """
                sget-object v0, Lkotlin/y;->a:Lkotlin/y;
                return-object v0
            """,
        )
        FloatWindowByIdFingerprint.method.addInstructions(0, "return-void")
    }
}
