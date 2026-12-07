package app.rimixyz.patches.thedaycouple

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.instructions
import app.morphe.patcher.extensions.InstructionExtensions.removeInstruction
import app.morphe.patcher.patch.mutableClassDefBy
import app.morphe.patcher.patch.patch
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod.Companion.toMutable
import app.morphe.patcher.util.returnEarly
import app.rimixyz.patches.shared.Constants.COMPATIBILITY_THEDAYCOUPLE
import app.rimixyz.patches.shared.verifyTarget
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.immutable.ImmutableMethod
import com.android.tools.smali.dexlib2.immutable.ImmutableMethodImplementation
import com.android.tools.smali.dexlib2.immutable.instruction.ImmutableInstruction10x

// zp5.PREMIUM_PLUS é o campo `c` (confirmado no <clinit> do enum:
// a=NONE, b=PREMIUM, c=PREMIUM_PLUS). O prepend devolve na hora;
// o restante do método fica inalcançável, como nos RETURN_* de notisave.
private const val RETURN_PREMIUM_PLUS = """
    sget-object v0, Lzp5;->c:Lzp5;
    return-object v0
"""

// Conjunto sintético devolvido pelos getters de SKUs do
// PurchaseResultData: os dois unlimited que o próprio app reconhece.
private const val RETURN_UNLIMITED_SET = """
    new-instance v0, Ljava/util/HashSet;
    invoke-direct {v0}, Ljava/util/HashSet;-><init>()V
    const-string v1, "premium_unlimited_general"
    invoke-interface {v0, v1}, Ljava/util/Set;->add(Ljava/lang/Object;)Z
    move-result v1
    const-string v1, "premium_unlimited_remove_ads"
    invoke-interface {v0, v1}, Ljava/util/Set;->add(Ljava/lang/Object;)Z
    move-result v1
    return-object v0
"""

/**
 * Concede o estado premium local do The Couple (Days in Love) v4.0.11.
 *
 * O app tem três camadas locais de estado pago, todas forçadas aqui:
 * 1. Resolvedor novo (RevenueCat + servidor/Firestore): `aq5.b` decide
 *    PREMIUM_PLUS/PREMIUM/NONE; o returnEarly vira PREMIUM_PLUS direto.
 *    A cópia em String do mesmo predicado (`ah8.a` -> `ah8.d` ->
 *    `zg8.c`) é forçada no predicado de validade.
 * 2. Legado de SharedPreferences: `jd6.L()` (isLegacyRemoveAds ||
 *    companion.q) é o getter lido pelas telas de recurso (tema, fonte,
 *    story, fundos, settings) e pelas bases de activity.
 * 3. Derivados RC: `PurchaseResultData.isPremiumUnlimited` /
 *    `getPremiumUnlimitedGeneral` (SKUs `premium_unlimited_*`), lidos
 *    por login/onboarding/SubscriptionFragment.
 * E a cota do álbum digital: `r32.a` (predicado "cota disponível")
 * passa a retornar sempre true, então a tela de cota/paywall do álbum
 * não é disparada por esse caminho.
 *
 * Deliberadamente NÃO tocados:
 * - `getPremiumUnlimitedAds`/`getRemoveItem` (0 consumidores no DEX)
 *   e `RevenueCatLoginData.getPremiumUnlimitedGeneral` (0 consumidores);
 * - `isLegacyRemoveAds` isolado: o único leitor fora de `jd6.L` é a
 *   SplashActivity usando o valor só para log ("using_removeAd");
 * - nenhum `CustomerInfo`, recibo ou resposta de servidor é fabricado:
 *   os fluxos reais de compra/restauração e a validação
 *   `receipt/verifySubscription` continuam intactos.
 *
 * Sem PairIP nesta build. Evidência: corpos de `aq5.b/a/c`, `dp5.m`,
 * `ah8.a/d`, `jd6.L`, `PurchaseResultData.*`, `r32.a` e traces de
 * consumidores sobre o base.apk exato v4.0.11 (REA/JADX +
 * inventários DEX em TheDayCouple-20261206-153737/analysis/).
 */
@Suppress("unused")
val unlockPremiumInTheDayCouplePatch = patch(
    name = "Unlock premium",
    description = "Unlocks the Premium and Premium Plus states the app checks locally, including legacy feature gates and the digital album quota.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_THEDAYCOUPLE)

    execute {
        verifyTarget(COMPATIBILITY_THEDAYCOUPLE)

        // 1a. Resolvedor central: sempre PREMIUM_PLUS.
        PremiumPlusResolverFingerprint.method.addInstructions(0, RETURN_PREMIUM_PLUS.trimIndent())

        // 1b. Predicado de validade (cópia em ah8): detail sempre válido.
        EntitlementExpiryCopyFingerprint.method.returnEarly(true)

        // 2. Gate legado lido pelas telas de recurso.
        LegacyPremiumGateFingerprint.method.returnEarly(true)

        // 3. Derivados unlimited do RevenueCat local.
        PremiumUnlimitedFingerprint.method.returnEarly(true)
        PremiumUnlimitedGeneralFingerprint.method.returnEarly(true)

        // 4. Cota do álbum digital sempre disponível.
        AlbumQuotaAvailableFingerprint.method.returnEarly(true)

        // 5. Estado RC local consistente: sem isto, leitores diretos do
        // PurchaseResultData (z25.g da MainActivity, o
        // updateUiAfterPremiumCheck da PaywallTabFragment e os
        // composables de login/assinatura) continuam vendo "sem
        // assinatura" e abrem o paywall mesmo com o PLUS acima.
        PurchaseActiveFingerprint.method.returnEarly(true)
        ActiveEntitlementIdentifierFingerprint.method.returnEarly("premiumPlus")
        // Getters com registerCount=1 (só `this`): o prepend com v1
        // estoura o verificador (VerifyError "register index out of
        // range" ao tocar a classe). Substituir o corpo com
        // registerCount=2: v0 = HashSet/local temporário, v1 = this
        // (sobrescrito pelo const-string, não usado depois).
        ActiveSubscriptionsFingerprint.method.replaceBody(registerCount = 2, smali = RETURN_UNLIMITED_SET.trimIndent())
        AllPurchasedProductIdsFingerprint.method.replaceBody(registerCount = 2, smali = RETURN_UNLIMITED_SET.trimIndent())
        ActiveSubscriptionsEmptyFingerprint.method.returnEarly(false)
        ActiveSubscriptionIdFingerprint.method.returnEarly("premium_unlimited_general")

        // 6. Nunca abrir a PAYWALL_TAB pelos caminhos automáticos:
        // o helper de navegação dos gates e o handler do evento de
        // promoção de assinatura do CoupleTabFragment.
        OpenPaywallTabFingerprint.method.returnEarly()
        SubscriptionPromotionEventFingerprint.method.returnEarly()
    }
}

// A factory devolve null na hora: o diálogo de trial/benefícios ao
// entrar (MainActivity) e o do onActivityResumed (qs) nunca aparecem.
// O campo que guarda o diálogo na MainActivity (J) é lido com
// null-check pelos chamadores, e o qs ignora o retorno.
private const val RETURN_NULL_DIALOG = """
    const/4 v0, 0x0
    return-object v0
"""

// v0 = this (fragment), v1 = view do onBindLayout.
private const val SKIP_SUBSCRIPTION_STEP = """
    invoke-static {v0, v1}, Lcom/ibillstudio/thedaycouple/fragment/FirstChooseSubscriptionFragment;->g2(Lcom/ibillstudio/thedaycouple/fragment/FirstChooseSubscriptionFragment;Landroid/view/View;)V
    return-void
"""

/**
 * Esconde o diálogo de trial/benefícios da assinatura exibido ao
 * entrar no app (pedido ao testar em aparelho: a tela de teste grátis
 * aparecia mesmo com o premium destravado).
 */
@Suppress("unused")
val hideTrialDialogInTheDayCouplePatch = patch(
    name = "Hide trial dialog",
    description = "Hides the subscription free-trial dialog shown when entering the app.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_THEDAYCOUPLE)

    execute {
        verifyTarget(COMPATIBILITY_THEDAYCOUPLE)

        SubscriptionBenefitsDialogFingerprint.method.addInstructions(0, RETURN_NULL_DIALOG.trimIndent())

        // Passo de assinatura do onboarding: invoca o handler de
        // fechar (g2 -> onStartFragment("MAIN_ACTIVITY")) na entrada
        // do bind e retorna — a tela de trial nem aparece.
        SkipOnboardingSubscriptionStepFingerprint.method.addInstructions(0, SKIP_SUBSCRIPTION_STEP.trimIndent())
    }
}

/**
 * Substitui o corpo inteiro do método por [smali] com [registerCount]
 * explícito (mesmo padrão de `replaceBody` em daylio/pocolauncher).
 * O NOP temporário só existe para o ImmutableMethod nascer com
 * implementação; é removido depois que o smali é inserido.
 */
private fun MutableMethod.replaceBody(registerCount: Int, smali: String) {
    val clazz = mutableClassDefBy(definingClass)
    val replacement = ImmutableMethod(
        definingClass,
        name,
        parameters,
        returnType,
        accessFlags,
        annotations,
        hiddenApiRestrictions,
        ImmutableMethodImplementation(
            registerCount,
            listOf(ImmutableInstruction10x(Opcode.NOP)),
            emptyList(),
            emptyList(),
        ),
    ).toMutable()
    replacement.addInstructions(0, smali)
    replacement.removeInstruction(replacement.instructions.lastIndex)
    check(clazz.methods.remove(this)) {
        "TheDayCouple: falha ao substituir corpo de $definingClass->$name"
    }
    clazz.methods.add(replacement)
}
