package app.morphe.patches.stickerly

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.bytecodePatch

// Dois pontos são trocados para devolver sempre um SubscriptionModel "Plus" ativo:
//  1) o leitor do cache: cobre o booleano e o objeto completo (todo o app lê por aqui);
//  2) o conversor da resposta do servidor: o que for gravado no cache também fica Plus.
//
// Nada é apagado: só entra um "return" no início de cada método. Assim os blocos
// try/catch originais continuam consistentes e o verificador do Android aceita a classe
// (apagar o corpo mas deixar o try/catch foi o que causou o VerifyError no BuzzCast).
//
// Registradores:
//  - leitor do cache (.registers 5 = v0..v3 + p0, método de instância): p0 ("this") é
//    usado como registrador de apoio para a segunda Date. Isso é permitido porque o
//    método retorna antes de ler "this".
//  - conversor (.registers 10, estático): v0..v4 estão livres.
//
// Base: patch "Unlock Plus" do repo do dom (rushiranpise/morphe-patches), conferido na
// 3.40.1 contra o DEX. Mudança: return antecipado em vez de apagar o corpo (clearBody).
// Data de validade: 0x3bb2cc3d800 ms = ano 2100.
private fun premiumModelSmali(scratch: String) = """
    new-instance v0, $SUBSCRIPTION_MODEL
    new-instance v1, Ljava/util/Date;
    const-wide/16 v2, 0x0
    invoke-direct {v1, v2, v3}, Ljava/util/Date;-><init>(J)V
    new-instance $scratch, Ljava/util/Date;
    const-wide v2, 0x3bb2cc3d800L
    invoke-direct {$scratch, v2, v3}, Ljava/util/Date;-><init>(J)V
    const/4 v2, 0x1
    const-string v3, "plus"
    invoke-direct {v0, v2, v3, v1, $scratch}, $SUBSCRIPTION_MODEL-><init>(ZLjava/lang/String;Ljava/util/Date;Ljava/util/Date;)V
    return-object v0
"""

@Suppress("unused")
val stickerlyUnlockPlusPatch = bytecodePatch(
    name = "Unlock Plus",
    description = "Unlocks all Sticker.ly Plus features. Works only on version 3.40.1.",
    default = true,
) {
    compatibleWith(STICKERLY_COMPATIBILITY)

    execute {
        SubscriptionCacheReadFingerprint.method.addInstructions(0, premiumModelSmali("p0"))
        SubscriptionResponseMapperFingerprint.method.addInstructions(0, premiumModelSmali("v4"))
    }
}
