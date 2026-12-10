/*
 * Copyright (C) 2026 Wagg13
 * SPDX-License-Identifier: GPL-3.0-only
 */
package app.morphe.patches.tdm

import app.morphe.patches.tdm.tdmStrictTlsPatch

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.bytecodePatch

// Só insere instruções (nunca apaga), mesma regra dos outros patches do repo.
// Lrf/l;->m()Z tem .registers 9 e nenhum parâmetro, então v0 está livre.
//
// Com m() = true: o app trata o usuário como assinante (menu "Premium" escondido,
// SubscriptionActivity e AdFreeRewardActivity não oferecem compra) e rf.l.a() já devolve
// false. Isso não depende do servidor nem do Google Play Billing: se o token expirar ou
// dd.a.run zerar SettingsPref.h2, o resultado de m() continua true.
@Suppress("unused")
val tdmUnlockPremiumPatch = bytecodePatch(
    name = "Unlock Premium",
    description = "Marks you as Premium — no ads, no purchase prompts, and you never have to pay.",
    default = true,
) {
    compatibleWith(TDM_COMPATIBILITY)
    dependsOn(tdmStrictTlsPatch)

    execute {
        IsPremiumFingerprint.method.addInstructions(
            0,
            """
                const/4 v0, 0x1
                return v0
            """,
        )

        // L(Z)V tem .registers 10 e ins 2 (this = v8, p1 = v9). Força "premium" = true na própria
        // tela, para que o resultado do Play Billing (dd.a.run -> L(false)) não a reverta.
        SubscriptionScreenStateFingerprint.method.addInstructions(
            0,
            "const/4 p1, 0x1",
        )
    }
}
