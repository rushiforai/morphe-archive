package app.morphe.patches.colornote

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.bytecodePatch

// Só insere instruções no índice 0 (nunca apaga), mesma regra dos outros patches do repo,
// para não gerar VerifyError por blocos try/catch órfãos.
//
// Registradores: em y.i() (.registers 3, 1 parâmetro = this) v0 é local, então
// const/4 v0 + return v0 é seguro. Em z.b(Context) (.registers 1, 1 parâmetro) não há
// locais, então usa-se p0, que o método descarta logo em seguida.
private const val RETURN_TRUE_LOCAL = """
    const/4 v0, 0x1
    return v0
"""

private const val RETURN_TRUE_PARAM = """
    const/4 p0, 0x1
    return p0
"""

// Como o app decide quem é Premium (4.9.4):
//  - A assinatura "com.colornote.premium_basic" (Google Play Billing) é trocada por uma
//    licença no servidor do ColorNote (ExchangeLicense) e guardada na conta.
//  - sm.cc.y.g() devolve FREE / NEED_AUTH / PREMIUM / EXPIRED; y.i() = (g() == PREMIUM).
//  - ba.z.b(Context) = d.h(ctx).i() e é consultado em todo lugar que liberaria recurso.
//  Forçar i() e b() = true cobre telas, menus e a ocultação dos botões/banner de compra
//  (ta.a0/ta.g mostram o item "Premium" só quando !z.b; ta.z$f e ta.k1 só mostram o botão
//  de assinar quando !y.i). Todos os leitores de licença (y.f, j0.z4) já tratam "sem
//  licença" com null-check, então não há NPE com a conta sem assinatura.
//
// Não toco em y.g() de propósito: a tela de assinatura (ta.j0) lê o estado por ali e, no
// estado PREMIUM, tenta ler a licença (ha.a), que não existe neste caso.
//
// Limite: o que depende de validação no servidor do ColorNote (sincronização online
// Premium) continua sujeito às regras do servidor.
//
// O app NÃO tem SDK de anúncios nesta build (sm.da.a.b, o carregador do banner da Main, é um
// "return-void"; não há AdMob/Meta Ads no dex nem no manifest). Por isso não existe patch
// "Remove Ads": o que o usuário vê de "propaganda" é a promoção do Premium, e ela some aqui.
@Suppress("unused")
val colorNoteUnlockPremiumPatch = bytecodePatch(
    name = "ColorNote Unlock Premium",
    description = "Unlocks all Premium features without a subscription and hides the Premium purchase banner and buttons.",
    default = true,
) {
    compatibleWith(COLORNOTE_COMPATIBILITY)

    execute {
        AccountIsPremiumFingerprint.method.addInstructions(0, RETURN_TRUE_LOCAL)
        IsPremiumHelperFingerprint.method.addInstructions(0, RETURN_TRUE_PARAM)
    }
}
