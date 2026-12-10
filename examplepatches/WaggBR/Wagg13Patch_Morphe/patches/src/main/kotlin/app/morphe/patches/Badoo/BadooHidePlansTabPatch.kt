/*
 * Copyright (C) 2026 Wagg13
 * SPDX-License-Identifier: GPL-3.0-only
 */
package app.morphe.patches.badoo

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.bytecodePatch

// Aba "Planos" do Perfil (cartão "Badoo Extra" com a tabela Grátis × Extra). Não é promo block:
// é um carrossel de assinaturas montado por PlansTabRouter.b(Routing), que devolve um k6x por
// configuração (Default, NewSubscriptionsPlanCarrousel, RearchitectureSubscriptionsPlanCarrousel).
// Só a configuração Default devolve b.j6x, o k6x vazio (sem view, sem filho). O patch faz o método
// devolver j6x logo no índice 0, então o carrossel nunca é criado. O método devolve Lb/k6x; e j6x
// implementa k6x, então o return-object é válido; v0 é local livre (jadx: o corpo tem locals).
@Suppress("unused")
val badooHidePlansTabPatch = bytecodePatch(
    name = "Hide profile plans",
    description = "Removes the Badoo Extra / Premium plans card from the Plans tab of the profile.",
    default = true,
) {
    compatibleWith(BADOO_COMPATIBILITY)

    execute {
        PlansTabRouterFingerprint.method.addInstructions(
            0,
            """
                new-instance v0, Lb/j6x;
                invoke-direct { v0 }, Lb/j6x;-><init>()V
                return-object v0
            """,
        )
    }
}
