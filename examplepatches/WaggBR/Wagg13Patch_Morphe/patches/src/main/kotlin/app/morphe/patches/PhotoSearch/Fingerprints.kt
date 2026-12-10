package app.morphe.patches.photosearch

import app.morphe.patcher.Fingerprint

// Todas as classes abaixo são do SDK com.bigq.bqsdk (sem ofuscação), então o encaixe é por
// classe + nome do método + tipo de retorno + parâmetros.
// Sem accessFlags: o Morphe exige igualdade exata e os modificadores variam
// (isVipMember é public, canLoad é private final, isInstalledFromGooglePlay é public final).

private const val PREFS = "Lcom/bigq/bqsdk/share/SharePreferenceManager;"
private const val ADS_MANAGER = "Lcom/bigq/bqsdk/admob/v2/AdsManager;"
private const val PLAY_INTEGRITY = "Lcom/bigq/bqsdk/security/PlayIntegrityManager;"

// SharePreferenceManager.isVipMember(): lê a flag "IS_VIP_ACCOUNT" das SharedPreferences.
// É o ÚNICO portão de assinatura do app: anúncios (banner, nativo, intersticial, abertura),
// splash, paywalls (handButtonPremium), limite de usos grátis e App.b() consultam este método.
internal object IsVipMemberFingerprint : Fingerprint(
    definingClass = PREFS,
    name = "isVipMember",
    returnType = "Z",
    parameters = listOf(),
)

// SharePreferenceManager.isVipActive(): variante com prazo ("vip_expires_at"), usada pelo
// VIP temporário concedido por recompensa. Nenhum código do app a chama hoje; entra como
// reforço fail-soft.
internal object IsVipActiveFingerprint : Fingerprint(
    definingClass = PREFS,
    name = "isVipActive",
    returnType = "Z",
    parameters = listOf(),
)

// PlayIntegrityManager.isInstalledFromGooglePlay(): BSDKInstance.initializePlayIntegrityGate
// recusa iniciar o SDK ("This app must be installed from Google Play...") quando o instalador
// não é a Play Store. Um APK corrigido instalado pelo Morphe cai exatamente nesse caso.
internal object IsInstalledFromGooglePlayFingerprint : Fingerprint(
    definingClass = PLAY_INTEGRITY,
    name = "isInstalledFromGooglePlay",
    returnType = "Z",
    parameters = listOf(),
)

// AdsManager.canLoad(): porta de entrada de TODO carregamento de anúncio do SDK v2
// (preloadAds, loadInternAds, loadAppOpenAd, loadRewardAd, loadFullNative, loadBannerAds,
// loadAndShowBannerAd) e de canRequestConfiguredAds(), usado pelos gerenciadores de banner e
// nativo. Hoje devolve true quando há consentimento + rede + fluxo de splash com anúncio +
// usuário não VIP.
internal object AdsCanLoadFingerprint : Fingerprint(
    definingClass = ADS_MANAGER,
    name = "canLoad",
    returnType = "Z",
    parameters = listOf(),
)

// AdsManager.canShowLoadedAds(): porta de entrada de toda EXIBIÇÃO (abertura, intersticial,
// recompensado e banner). Mesmo critério de canLoad().
internal object AdsCanShowLoadedFingerprint : Fingerprint(
    definingClass = ADS_MANAGER,
    name = "canShowLoadedAds",
    returnType = "Z",
    parameters = listOf(),
)
