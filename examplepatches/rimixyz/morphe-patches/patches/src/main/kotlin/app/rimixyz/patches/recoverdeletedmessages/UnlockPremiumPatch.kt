package app.rimixyz.patches.recoverdeletedmessages

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.patch
import app.rimixyz.patches.shared.Constants.COMPATIBILITY_RECOVER_DELETED_MESSAGES
import app.rimixyz.patches.shared.verifyTarget
import app.morphe.patcher.util.findFreeRegister

private const val BILLING_MANAGER = "Lqb/e;"

/**
 * Concede o estado premium local que o próprio app consulta.
 *
 * O gate é um único campo estático (`qb.e.s`, o isVip) persistido como
 * boolean "vip" no SharedPreferences "VDApp". As duas compras gravam no
 * mesmo flag: a assinatura "vip" (subs month/year) e o item único
 * "remove_ads" — por isso não existe patch separado de remove ads.
 *
 * - No setter estático `c(Z)V`, a entrada é forçada para verdadeira: o
 *   campo `s` é marcado e o corpo original persiste `vip=true`. Isso cobre
 *   os três caminhos que chamam o setter (fim das queries de compras, ack
 *   de compra nova e `onPurchasesUpdated`), inclusive a regressão para
 *   `false` que ocorreria quando nenhuma compra é encontrada.
 * - Ao final do construtor do manager, `s` é marcado de novo, cobrindo a
 *   leitura inicial do cache (que devolveria `false` num primeiro uso,
 *   antes de qualquer callback de billing).
 *
 * Com `s` verdadeiro, os leitores do app passam a se comportar como para
 * um comprador: Splash/Languages não roteiam para a VipActivity, o ícone
 * VIP some da Main, as listas não inserem o item nulo de anúncio e o
 * anúncio nativo de Languages não é solicitado. Nenhum token, recibo ou
 * compra é fabricado; o fluxo do BillingClient permanece intacto.
 */
@Suppress("unused")
val unlockPremiumInRecoverDeletedMessagesPatch = patch(
    name = "Unlock premium",
    description = "Grants the local premium state the app reads for the VIP paywall and the paid remove-ads entitlement.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_RECOVER_DELETED_MESSAGES)

    execute {
        verifyTarget(COMPATIBILITY_RECOVER_DELETED_MESSAGES)

        // Setter: força o parâmetro para true e marca o campo estático;
        // o corpo original persiste "vip"=true no SharedPreferences.
        PremiumSetterFingerprint.method.addInstructions(
            0,
            """
                const/4 p0, 0x1
                sput-boolean p0, $BILLING_MANAGER->s:Z
            """.trimIndent(),
        )

        // Construtor: marca `s` depois da leitura do cache, antes do return.
        PremiumInitFingerprint.method.let { method ->
            val index = method.implementation!!.instructions.size - 1
            val register = method.findFreeRegister(index)
            method.addInstructions(
                index,
                """
                    const/4 v$register, 0x1
                    sput-boolean v$register, $BILLING_MANAGER->s:Z
                """.trimIndent(),
            )
        }
    }
}
