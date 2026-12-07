package app.rimixyz.patches.thedaycouple

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.fieldAccess
import app.morphe.patcher.methodCall
import app.morphe.patcher.string

/**
 * Fingerprints ancoradas no base.apk de com.ibillstudio.thedaycouple v4.0.11
 * (versionCode 640), SHA-256
 * CDC5F5A7347644174D6CA6E5B01425D627129A19C57BA8B83A3B33D44ECDAA83
 * (bundle APKMirror, arm64-v8a).
 *
 * Sem PairIP nesta build (sem marcadores no ZIP/DEX/manifest, sem
 * libpairipcore.so no split arm64) — DEX legível, corpos confirmados
 * via REA/JADX. Os nomes curtos (aq5, ah8, jd6, r32, m, L, a, d) são a
 * saída R8 desta versão exata; as âncoras são os literais/chamadas
 * estáveis, não só os nomes.
 */

/**
 * Resolvedor central de tier `aq5.b(plus, premium, parceiro, rc, z2, instant):zp5`
 * (classes7.dex). Compara `activeEntitlementIdentifier` com os literais
 * "premiumPlus"/"premium" e devolve o enum `zp5` (NONE=a, PREMIUM=b,
 * PREMIUM_PLUS=c — ordem confirmada no <clinit>). Consumidor confirmado
 * via `dp5.m`/`dp5.c`: MyPageFragment.
 */
internal object PremiumPlusResolverFingerprint : Fingerprint(
    definingClass = "Laq5;",
    name = "b",
    returnType = "Lzp5;",
    parameters = listOf(
        "Lme/thedaybefore/thedaycouple/core/data/UserEntitlementDetail;",
        "Lme/thedaybefore/thedaycouple/core/data/UserEntitlementDetail;",
        "Z",
        "Lme/thedaybefore/thedaycouple/core/data/PurchaseResultData;",
        "Z",
        "Ljava/time/Instant;",
    ),
    filters = listOf(
        string("premiumPlus"),
        string("premium"),
    ),
)

/**
 * Cópia do predicado de validade de entitlement em `ah8.a(Detail,Instant)Z`
 * (classes6.dex; corpo idêntico ao de `aq5.a`): detail != null,
 * expires_date != null e `Instant.parse(expires_date).isAfter(instant)`.
 * É o primeiro ramo de `ah8.d(...)`, que devolve a String de tier
 * ("premium_plus"/"premium"/"lifetime"/"none") consumida por `zg8.c`.
 */
internal object EntitlementExpiryCopyFingerprint : Fingerprint(
    definingClass = "Lah8;",
    name = "a",
    returnType = "Z",
    parameters = listOf(
        "Lme/thedaybefore/thedaycouple/core/data/UserEntitlementDetail;",
        "Ljava/time/Instant;",
    ),
    filters = listOf(
        methodCall(
            definingClass = "Lme/thedaybefore/thedaycouple/core/data/UserEntitlementDetail;",
            name = "getExpires_date",
            returnType = "Ljava/lang/String;",
        ),
        methodCall(
            definingClass = "Ljava/time/Instant;",
            name = "parse",
            returnType = "Ljava/time/Instant;",
        ),
    ),
)

/**
 * Getter público legado `jd6.L()Z` (classes5.dex, wrapper de
 * SharedPreferences do app): `return E().isLegacyRemoveAds() || f.q(this.a);`
 * onde `E()` devolve o `UserPreferences` persistido e `f` é o companion
 * `Ljd6$a;` (leitor booleano de prefs por Context). Lido em 35 pontos
 * (27 classes: ThemeDetail/FontList/StoryWrite/StoryDetail/Settings/
 * backgrounds/MainActivity/bases de activity etc.) como gate local de
 * recurso premium/remove-ads.
 */
internal object LegacyPremiumGateFingerprint : Fingerprint(
    definingClass = "Ljd6;",
    name = "L",
    returnType = "Z",
    parameters = emptyList(),
    filters = listOf(
        methodCall(
            definingClass = "Lme/thedaybefore/thedaycouple/core/model/UserPreferences;",
            name = "isLegacyRemoveAds",
            returnType = "Z",
        ),
        methodCall(
            definingClass = "Ljd6${'$'}a;",
            name = "q",
            returnType = "Z",
        ),
    ),
)

/**
 * `PurchaseResultData.isPremiumUnlimited()Z` (classes8.dex):
 * `allPurchasedProductIds.contains("premium_unlimited_general") ||
 *  allPurchasedProductIds.contains("premium_unlimited_remove_ads")`.
 * Lido em 15 nós (SubscriptionFragment, FirstChoose*,
 * PopupSocialLoginFragment, MainActivity, helpers n46/z25).
 */
internal object PremiumUnlimitedFingerprint : Fingerprint(
    definingClass = "Lme/thedaybefore/thedaycouple/core/data/PurchaseResultData;",
    name = "isPremiumUnlimited",
    returnType = "Z",
    parameters = emptyList(),
    filters = listOf(
        string("premium_unlimited_general"),
        string("premium_unlimited_remove_ads"),
    ),
)

/**
 * `PurchaseResultData.getPremiumUnlimitedGeneral()Z`: só o contains de
 * `premium_unlimited_general` (mesmo campo do fingerprint acima).
 */
internal object PremiumUnlimitedGeneralFingerprint : Fingerprint(
    definingClass = "Lme/thedaybefore/thedaycouple/core/data/PurchaseResultData;",
    name = "getPremiumUnlimitedGeneral",
    returnType = "Z",
    parameters = emptyList(),
    filters = listOf(
        string("premium_unlimited_general"),
    ),
)

/**
 * Disponibilidade de cota do álbum digital `r32.a(AlbumQuotaItem)Z`
 * (classes9.dex): `return !(quota != null && quota.getRemaining() == 0);`
 * Único leitor de `AlbumQuotaItem.getRemaining` no DEX; consumidores
 * do predicado: `album/d` e `defpackage.v32`.
 */
internal object AlbumQuotaAvailableFingerprint : Fingerprint(
    definingClass = "Lr32;",
    name = "a",
    returnType = "Z",
    parameters = listOf(
        "Lme/thedaybefore/clean/data/model/AlbumQuotaItem;",
    ),
    filters = listOf(
        methodCall(
            definingClass = "Lme/thedaybefore/clean/data/model/AlbumQuotaItem;",
            name = "getRemaining",
            returnType = "I",
        ),
    ),
)

/**
 * Diálogo de benefícios/trial da assinatura exibido ao entrar no app:
 * `DialogV2Factory.showSubscriptionBenefitsDialog(Activity,Z,Function0,Function0)`
 * delega para `showSubscriptionAnimatedDialog` (único caminho; nenhum
 * chamador externo chama o Animated direto). Chamadores confirmados do
 * `...$default`: a coroutine `MainActivity$t.invokeSuspend` (diálogo de
 * onboarding da MainActivity, resultado guardado no campo `J` e lido com
 * null-check) e `Lqs;.onActivityResumed` (retorno ignorado). Devolver
 * null na factory suprime os dois sem tocar nos chamadores.
 */
internal object SubscriptionBenefitsDialogFingerprint : Fingerprint(
    definingClass = "Lme/thedaybefore/common/util/DialogV2Factory;",
    name = "showSubscriptionBenefitsDialog",
    returnType = "Landroid/app/Dialog;",
    parameters = listOf(
        "Landroid/app/Activity;",
        "Z",
        "Lbj3;",
        "Lbj3;",
    ),
)

/**
 * Estado RC local em `PurchaseResultData` (classes8.dex): os getters
 * são leitura direta de campo (`return this.<campo>;`). Leitores
 * confirmados fora do resolvedor aq5: `z25.g` (decide abrir o paywall
 * quando `!isActive()`), `PaywallTabFragment$h.invokeSuspend`
 * (`prd.isActive()` -> ramo premium), composables de login/assinatura
 * (PopupSocialLogin/FirstChooseLogin/SubscriptionFragment/MainActivity.U2)
 * e o helper `n46.*`. Forçar os getters mantém todos consistentes.
 */
internal object PurchaseActiveFingerprint : Fingerprint(
    definingClass = "Lme/thedaybefore/thedaycouple/core/data/PurchaseResultData;",
    name = "isActive",
    returnType = "Z",
    parameters = emptyList(),
    filters = listOf(
        fieldAccess(
            definingClass = "Lme/thedaybefore/thedaycouple/core/data/PurchaseResultData;",
            name = "isActive",
            type = "Z",
        ),
    ),
)

internal object ActiveEntitlementIdentifierFingerprint : Fingerprint(
    definingClass = "Lme/thedaybefore/thedaycouple/core/data/PurchaseResultData;",
    name = "getActiveEntitlementIdentifier",
    returnType = "Ljava/lang/String;",
    parameters = emptyList(),
    filters = listOf(
        fieldAccess(
            definingClass = "Lme/thedaybefore/thedaycouple/core/data/PurchaseResultData;",
            name = "activeEntitlementIdentifier",
            type = "Ljava/lang/String;",
        ),
    ),
)

internal object ActiveSubscriptionsFingerprint : Fingerprint(
    definingClass = "Lme/thedaybefore/thedaycouple/core/data/PurchaseResultData;",
    name = "getActiveSubscriptions",
    returnType = "Ljava/util/Set;",
    parameters = emptyList(),
    filters = listOf(
        fieldAccess(
            definingClass = "Lme/thedaybefore/thedaycouple/core/data/PurchaseResultData;",
            name = "activeSubscriptions",
            type = "Ljava/util/Set;",
        ),
    ),
)

internal object AllPurchasedProductIdsFingerprint : Fingerprint(
    definingClass = "Lme/thedaybefore/thedaycouple/core/data/PurchaseResultData;",
    name = "getAllPurchasedProductIds",
    returnType = "Ljava/util/Set;",
    parameters = emptyList(),
    filters = listOf(
        fieldAccess(
            definingClass = "Lme/thedaybefore/thedaycouple/core/data/PurchaseResultData;",
            name = "allPurchasedProductIds",
            type = "Ljava/util/Set;",
        ),
    ),
)

/** `return this.activeSubscriptions.isEmpty();` — forçar false = "tem assinatura ativa". */
internal object ActiveSubscriptionsEmptyFingerprint : Fingerprint(
    definingClass = "Lme/thedaybefore/thedaycouple/core/data/PurchaseResultData;",
    name = "isActiveSubscriptionsEmpty",
    returnType = "Z",
    parameters = emptyList(),
    filters = listOf(
        fieldAccess(
            definingClass = "Lme/thedaybefore/thedaycouple/core/data/PurchaseResultData;",
            name = "activeSubscriptions",
            type = "Ljava/util/Set;",
        ),
        methodCall(
            definingClass = "Ljava/util/Set;",
            name = "isEmpty",
            returnType = "Z",
        ),
    ),
)

internal object ActiveSubscriptionIdFingerprint : Fingerprint(
    definingClass = "Lme/thedaybefore/thedaycouple/core/data/PurchaseResultData;",
    name = "getActiveSubscriptionId",
    returnType = "Ljava/lang/String;",
    parameters = emptyList(),
    filters = listOf(
        fieldAccess(
            definingClass = "Lme/thedaybefore/thedaycouple/core/data/PurchaseResultData;",
            name = "activeSubscriptions",
            type = "Ljava/util/Set;",
        ),
    ),
)

/**
 * Abertura da PAYWALL_TAB pelo helper de navegação `navigation.a.e(Activity)`
 * (classes5.dex): monta Bundle `paywall_list=["premiumPlus","premium"]`
 * e abre `DynamicScreen.PAYWALL_TAB` em nova task. É o caminho usado
 * pelos gates de recurso (tema, story, álbum, settings etc.).
 */
internal object OpenPaywallTabFingerprint : Fingerprint(
    definingClass = "Lcom/ibillstudio/thedaycouple/navigation/a;",
    name = "e",
    returnType = "V",
    parameters = listOf("Landroid/app/Activity;"),
    filters = listOf(
        string("paywall_list"),
        fieldAccess(
            definingClass = "Lcom/ibillstudio/thedaycouple/navigation/DynamicScreen;",
            name = "PAYWALL_TAB",
            type = "Lcom/ibillstudio/thedaycouple/navigation/DynamicScreen;",
        ),
    ),
)

/**
 * `CoupleTabFragment.onMessageEvent(EventBusMessage)`: nos tipos
 * TYPE_CALL_SUBSCRIPTION_PROMOTION_DOWNLOAD/STICKER abre a PAYWALL_TAB
 * direto (sem checar premium) e no BACKGROUND mostra o bottomsheet de
 * assinatura. Neutralizar o handler inteiro fecha essa entrada.
 */
/**
 * Passo de assinatura do onboarding (`FirstLaunchActivity` ->
 * `onStartFragment("FIRST_CHOOSE_SUBSCRIPTION")`): o
 * `onBindLayout(View)` do `FirstChooseSubscriptionFragment` liga o
 * databinding (`DataBindingUtil.bind` + `k2`) e monta a tela
 * "Subscribe to premium...". O handler do botão fechar (`g2`)
 * chama `onStartFragment("MAIN_ACTIVITY", null)` no listener — o
 * patch invoca esse mesmo handler logo na entrada do bind e retorna,
 * então o passo nem chega a aparecer.
 */
internal object SkipOnboardingSubscriptionStepFingerprint : Fingerprint(
    definingClass = "Lcom/ibillstudio/thedaycouple/fragment/FirstChooseSubscriptionFragment;",
    name = "onBindLayout",
    returnType = "V",
    parameters = listOf("Landroid/view/View;"),
    filters = listOf(
        methodCall(
            definingClass = "Landroidx/databinding/DataBindingUtil;",
            name = "bind",
            returnType = "Landroidx/databinding/ViewDataBinding;",
        ),
        methodCall(
            definingClass = "Lcom/ibillstudio/thedaycouple/fragment/FirstChooseSubscriptionFragment;",
            name = "k2",
            returnType = "V",
        ),
    ),
)

internal object SubscriptionPromotionEventFingerprint : Fingerprint(
    definingClass = "Lcom/ibillstudio/thedaycouple/ui/CoupleTabFragment;",
    name = "onMessageEvent",
    returnType = "V",
    parameters = listOf("Lme/thedaybefore/thedaycouple/core/data/EventBusMessage;"),
    // Sem filtros: assinatura já é única no DEX (conferido); o
    // fieldAccess das constantes TYPE_ não casou no patcher.
)
