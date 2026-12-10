package app.morphe.patches.previewforinstagram

import app.morphe.patcher.Fingerprint

// ---------------------------------------------------------------------------------------------
// Premium
//
// O estado de assinatura vive no gerenciador de compras (2.12.1: Lk66;), que é alimentado pelo
// Adapty. Ele guarda "subscribed" em SharedPreferences e lê o nível de acesso "standard".
// Tudo que é bloqueado por Pro (filtros, anúncios, paywalls) consulta esse gerenciador.
// ---------------------------------------------------------------------------------------------

// Gerenciador de compras: getter booleano sem parâmetros que lê a chave "subscribed" das
// SharedPreferences (2.12.1: Lk66;->b()Z). Só existe um método () -> Z com essa string.
internal object SubscribedFlagGetterFingerprint : Fingerprint(
    returnType = "Z",
    parameters = emptyList(),
    strings = listOf("subscribed"),
)

// Repositório de compras: devolve o status da assinatura como enum (NONE / EXPIRED / TRIAL /
// ACTIVE). Fica em 2.12.1 em Lj66;->r(Lr31;)Ljava/lang/Enum;. O log "get subscription status"
// é a âncora estável; o enum é obfuscado, mas as constantes ACTIVE/TRIAL/... mantêm o nome.
internal object SubscriptionStatusFingerprint : Fingerprint(
    returnType = "Ljava/lang/Enum;",
    parameters = listOf("L"),
    strings = listOf("get subscription status"),
)

// ---------------------------------------------------------------------------------------------
// Anúncios
//
// Os anúncios do app são banners do AppLovin MAX (MaxAdView), inflados no layout do feed.
// A classe da biblioteca não é ofuscada, então a âncora é estável entre versões.
// ---------------------------------------------------------------------------------------------

private const val MAX_AD_VIEW = "Lcom/applovin/mediation/ads/MaxAdView;"

internal object MaxAdViewLoadAdFingerprint : Fingerprint(
    definingClass = MAX_AD_VIEW,
    name = "loadAd",
    returnType = "V",
    parameters = emptyList(),
)

internal object MaxAdViewStartAutoRefreshFingerprint : Fingerprint(
    definingClass = MAX_AD_VIEW,
    name = "startAutoRefresh",
    returnType = "V",
    parameters = emptyList(),
)

// Interruptor "disable_ads" das SharedPreferences (2.12.1: Lkm1;->a()Z). É o mesmo que o menu
// de desenvolvedor do app usa. O feed calcula os slots de anúncio / divulgação como
// "!assinante && !disable_ads" (Lag2;->emit), então forçar true esconde todos eles.
internal object DisableAdsFlagFingerprint : Fingerprint(
    returnType = "Z",
    parameters = emptyList(),
    strings = listOf("disable_ads"),
)

// ---------------------------------------------------------------------------------------------
// Limite de fotos
//
// O seletor de fotos limita a seleção (2.12.1: Lyk4;->a()I devolve 12 em instalações novas e
// Integer.MAX_VALUE nas antigas). Ao chegar no limite o app abre o paywall (origem
// PHOTO_PICKER). A âncora é a chave da build de instalação, lida só por este método ()I.
// ---------------------------------------------------------------------------------------------
internal object PhotoLimitFingerprint : Fingerprint(
    returnType = "I",
    parameters = emptyList(),
    strings = listOf("android_sdk_purchases_install_build"),
)
