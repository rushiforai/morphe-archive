/*
 * Copyright (C) 2026 Wagg13
 * SPDX-License-Identifier: GPL-3.0-only
 */
package app.morphe.patches.badoo

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.bytecodePatch

private const val PROMO_FILTER = "Lapp/morphe/extension/badoo/patches/BadooPromoFilter;"

// Banners promocionais = PromoBlocks (com.badoo.mobile.model.st). Tipos em b.ytu (PROMO_BLOCK_TYPE_*,
// ~100 valores). Chegam em duas respostas, ja e o9, cada uma com "ArrayList a" lida só por g().
// O hook entra no índice 0 de g() (nunca é alvo de desvio) e poda a lista antes de ela ser lida.
// Fica de fora o que é função e não venda: verificar foto/e-mail/telefone, adicionar fotos,
// permissões, onboarding, pesquisa, "curtiu você"/visitantes. A lista de tipos bloqueados está
// em BadooPromoFilter.java (Premium/SPP, Boost, Spotlight, créditos, promoções e vendas relâmpago, etc.).
// Outras superfícies de venda (a tela Premium aberta ao tocar num recurso bloqueado) não são
// banner e não são tocadas.
@Suppress("unused")
val badooHidePromoBannersPatch = bytecodePatch(
    name = "Hide promo banners",
    description = "Hides the 'buy Premium/Boost/credits' promotional cards. Sign-in and profile prompts are kept.",
    default = true,
) {
    compatibleWith(BADOO_COMPATIBILITY)
    extendWith("extensions/extension.mpe")

    execute {
        val hook = "invoke-static { p0 }, $PROMO_FILTER->prune(Ljava/lang/Object;)V"
        PromoBlocksResponseFingerprint.method.addInstructions(0, hook)
        NextPromoBlocksResponseFingerprint.method.addInstructions(0, hook)
    }
}
