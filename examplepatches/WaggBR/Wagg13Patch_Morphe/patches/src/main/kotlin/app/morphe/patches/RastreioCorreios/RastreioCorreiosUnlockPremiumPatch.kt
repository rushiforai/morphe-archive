package app.morphe.patches.rastreiocorreios

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.bytecodePatch

// ============================================================================
// VERSÃO SUPORTADA: 1.8.21 (versionCode 127), NÃO TESTADO em aparelho.
//
// O app só vende UMA coisa: o produto "remover_propaganda_definitivo" (Google Play Billing,
// "remover banners e tela cheia de modo definitivo"). Não existe outro recurso pago.
//
// O estado fica em duas peças:
//   - uz1.D()  : percorre as compras do Play e devolve true se achar "remover_propaganda_definitivo".
//                Lança Exception("Compras ainda não carregadas.") se a lista não chegou.
//                Quem consulta: SplashScreen.l() -> true grava c0(false) e abre o app sem anúncio.
//   - ue5.N()  : "deve exibir anúncios?" = SharedPreferences "<pkg>.DEVPLANK_BILLING" /
//                "DEVE_EXIBIR_ADS" (padrão true). É o interruptor mestre: banners, nativos, app-open,
//                intersticial da MainActivity e o item de menu "Remover propagandas" (MainActivity.u():
//                se N() == false esconde o item, senão carrega o intersticial) leem só ele.
//                ue5.c0(Z) grava o valor; a Splash e o callback de compra (MainActivity.a) o reescrevem.
//
// Por isso os dois pontos: D() == true (compra "confirmada", sem esperar o Play nem lançar) e
// N() == false (vale mesmo que alguma rotina regrave DEVE_EXIBIR_ADS = true, p.ex. erro de billing).
//
// REGRA: addInstructions só em índice 0 e sem labels. N() é estático sem parâmetros
// (.locals 3, v0 livre); D() é de instância (.locals 5, p0 == v5 cabe em const/4).
// ============================================================================

/** ue5.N(): "devo exibir anúncios?". Âncora: a chave da preferência (o R8 não troca literais). */
private object ShouldShowAdsFingerprint : Fingerprint(
    returnType = "Z",
    parameters = listOf(),
    strings = listOf("DEVE_EXIBIR_ADS"),
)

/** uz1.D(): "a compra remover_propaganda_definitivo existe?". Âncora: a mensagem da Exception. */
private object HasRemoveAdsPurchaseFingerprint : Fingerprint(
    returnType = "Z",
    parameters = listOf(),
    strings = listOf("Compras ainda não carregadas."),
)

@Suppress("unused")
val rastreioCorreiosUnlockPremiumPatch = bytecodePatch(
    name = "Unlock premium",
    description = "Marks the Remove Ads purchase as owned and hides the purchase offer.",
    default = true,
) {
    compatibleWith(RastreioCorreiosCompatibility.RASTREIO_CORREIOS)
    dependsOn(rastreioCorreiosDisablePairipPatch)

    execute {
        // Compra confirmada: p0 é `this` e não é mais usado.
        HasRemoveAdsPurchaseFingerprint.method.addInstructions(
            0,
            """
                const/4 p0, 0x1
                return p0
            """,
        )

        // "Deve exibir anúncios?" -> nunca.
        ShouldShowAdsFingerprint.method.addInstructions(
            0,
            """
                const/4 v0, 0x0
                return v0
            """,
        )
    }
}
