package app.morphe.patches.snaptube

import app.morphe.patcher.Fingerprint

// Sem accessFlags: o Morphe exige igualdade exata e os modificadores variam entre métodos
// (public, public final, public static, declared-synchronized).

// ---------------------------------------------------------------------------------------
// Anúncios
// ---------------------------------------------------------------------------------------

// o.ni.h(): chave geral de anúncios (implementa o serviço "IAdsManager"). Hoje devolve true
// quando o usuário já passou do período de carência e a flag remota "key.enable_ad" está
// ligada. A abertura (SplashAdManager) e os anúncios de lista, de detalhe e de download
// (PhoenixApplication.n()) consultam este método.
internal object AdsGlobalSwitchFingerprint : Fingerprint(
    definingClass = "Lo/ni;",
    name = "h",
    returnType = "Z",
    parameters = listOf(),
)

// o.t74.g(posição, extras, regra): passagem obrigatória das três decisões por posição de
// anúncio (carregar, exibir e pré-carregar: b, c e h). Devolve um o.mg: mg$c = liberado,
// mg$b = bloqueado com motivo. Quando bloqueado, o app segue o fluxo SEM o anúncio, inclusive
// no "assista a um anúncio para baixar" (ChooseFormatAdRewardViewModel.m cai em onPass).
internal object AdPositionDecisionFingerprint : Fingerprint(
    definingClass = "Lo/t74;",
    name = "g",
    returnType = "Lo/mg;",
    parameters = listOf("Ljava/lang/String;", "Landroid/os/Bundle;", "Lo/c94;"),
)

// ---------------------------------------------------------------------------------------
// Rastreamento
// ---------------------------------------------------------------------------------------

// o.p59 é o rastreador central do app (implementa o.cx4). f(evento) e g(nome, evento) são
// as duas portas de entrada de todo evento de uso; ambas só agendam o envio (Sensors Analytics
// e o resto) em uma thread própria.
internal object TrackEventFingerprint : Fingerprint(
    definingClass = "Lo/p59;",
    name = "f",
    returnType = "V",
    parameters = listOf("Lo/sw4;"),
)

internal object TrackNamedEventFingerprint : Fingerprint(
    definingClass = "Lo/p59;",
    name = "g",
    returnType = "V",
    parameters = listOf("Ljava/lang/String;", "Lo/sw4;"),
)

// PubnativeInsightsManager.trackData: fila de "insights" de anúncios enviada ao servidor de
// mediação (impressão, clique, erro de cada anúncio).
internal object AdInsightsTrackDataFingerprint : Fingerprint(
    definingClass = "Lnet/pubnative/mediation/insights/PubnativeInsightsManager;",
    name = "trackData",
    returnType = "V",
    parameters = listOf(
        "Landroid/content/Context;",
        "Ljava/lang/String;",
        "Ljava/util/Map;",
        "Lnet/pubnative/mediation/insights/model/PubnativeInsightDataModel;",
    ),
)

// Config.K1/J1: resolvem as URLs do SensorsData ("sensor_analytic_server" = POST /sa em
// a.gdfsnt.com, "sensor_analytic_configure_server" = config) com fallback para os valores de
// p59.M()/N() apenas quando a preferência ainda não existe. São os únicos callers dessas URLs
// (só p59.H os chama), então esvaziar aqui vale mesmo com a preferência já gravada pelo
// servidor. O init em si (p59.H -> fz2.j) continua rodando: só não há endpoint para enviar.
internal object SensorAnalyticsServerUrlFingerprint : Fingerprint(
    definingClass = "Lcom/snaptube/premium/configs/Config;",
    name = "K1",
    returnType = "Ljava/lang/String;",
    parameters = listOf("Ljava/lang/String;"),
)

internal object SensorAnalyticsConfigUrlFingerprint : Fingerprint(
    definingClass = "Lcom/snaptube/premium/configs/Config;",
    name = "J1",
    returnType = "Ljava/lang/String;",
    parameters = listOf("Ljava/lang/String;"),
)

// PackageQueryUtils (com.snaptube.ads.selfbuild.d): s() lê os apps instalados, criptografa
// e posta em api-event.falconnet.app/v1/applist; t() posta cada app instalado/alterado em
// /installapps/realtime. Os dois só existem para esse upload.
internal object SelfbuildAppListUploadFingerprint : Fingerprint(
    definingClass = "Lcom/snaptube/ads/selfbuild/d;",
    name = "s",
    returnType = "V",
    parameters = listOf(
        "Landroid/content/Context;",
        "Ljava/lang/String;",
        "Lo/bl7;",
    ),
)

internal object SelfbuildInstalledAppsUploadFingerprint : Fingerprint(
    definingClass = "Lcom/snaptube/ads/selfbuild/d;",
    name = "t",
    returnType = "V",
    parameters = listOf(
        "Landroid/content/Context;",
        "Ljava/lang/String;",
        "Lcom/snaptube/ads/selfbuild/request/model/AppEvent;",
        "Lo/bl7;",
    ),
)

// SnaptubeNetworkAdapter.createRequestV1: agenda o POST /v2/deliver/staticAd em
// api.falconnet.app (a rede selfbuild do Pubnative). Com ads bloqueados em t74.g o adapter
// nem é chamado; sem isso, deixar de agendar é o mesmo "sem fill" que o timeout da mediação
// já trata.
internal object SnaptubeStaticAdRequestFingerprint : Fingerprint(
    definingClass = "Lnet/pubnative/mediation/adapter/network/SnaptubeNetworkAdapter;",
    name = "createRequestV1",
    returnType = "V",
    parameters = listOf("Landroid/content/Context;"),
)

// Pangle mediation (dZO.lc.NP.EW): único método que envia os eventos de mediação para a URL
// app_log (Zd.lc.NP(): tt_app_log_url do servidor ou log-mva.isnssdk.com/service/2/app_log/).
// Devolver null é o mesmo retorno que ele já devolve para lista vazia.
internal object PangleMediationLogUploadFingerprint : Fingerprint(
    definingClass = "Lcom/bytedance/sdk/openadsdk/mediation/dZO/lc/NP;",
    name = "EW",
    returnType = "Lcom/bytedance/sdk/openadsdk/mediation/dZO/oA;",
    parameters = listOf("Ljava/util/List;"),
)

// Vungle AnalyticsClient: flushMetrics/flushErrors são os únicos que tiram as filas e chamam
// VungleApiClient.reportMetrics/reportErrors (POST logs.ads.vungle.com/sdk/metrics e
// /sdk/error_logs). Sem flush, nada sai do aparelho.
internal object VungleFlushMetricsFingerprint : Fingerprint(
    definingClass = "Lcom/vungle/ads/AnalyticsClient;",
    name = "flushMetrics",
    returnType = "V",
    parameters = listOf(),
)

internal object VungleFlushErrorsFingerprint : Fingerprint(
    definingClass = "Lcom/vungle/ads/AnalyticsClient;",
    name = "flushErrors",
    returnType = "V",
    parameters = listOf(),
)

// InMobiUnifiedIdService: fetchUnifiedIds busca o ID unificado em unif-id.ssp.inmobi.com/fetch
// e push envia os dados do usuário ao mesmo serviço. Sem os dois, o SDK segue com "no local
// data" (caminho que o próprio serviço já trata quando a rede falha).
internal object InMobiFetchUnifiedIdsFingerprint : Fingerprint(
    definingClass = "Lcom/inmobi/unifiedId/InMobiUnifiedIdService;",
    name = "fetchUnifiedIds",
    returnType = "V",
    parameters = listOf("Lcom/inmobi/unifiedId/InMobiUnifiedIdInterface;"),
)

internal object InMobiPushUserDataFingerprint : Fingerprint(
    definingClass = "Lcom/inmobi/unifiedId/InMobiUnifiedIdService;",
    name = "push",
    returnType = "V",
    parameters = listOf("Lcom/inmobi/unifiedId/InMobiUserDataModel;"),
)

// VungleBaseAdapter.request: entrada única dos 8 adapters Pubnative do Vungle (banner,
// interstitial, rewarded...). Só agenda o pedido ao VungleAdRequestManager, que posta em
// adx.ads.vungle.com/api/v7/ads. Não agendar é o mesmo "sem fill" que a mediação já trata.
internal object VungleBaseRequestFingerprint : Fingerprint(
    definingClass = "Lnet/pubnative/mediation/adapter/network/VungleBaseAdapter;",
    name = "request",
    returnType = "V",
    parameters = listOf("Landroid/content/Context;"),
)

// Pangle core (AJB.lc.EW): busca os tokens de segurança (sec_did) em
// api16-access-*.pangle.io/api/ad/union/sdk/get_ads/ e grava no JSON do pedido. Sem os
// tokens o pedido core nem é montado, então cortar aqui mata o get_ads sem tocar nos
// builders de anúncio.
internal object PangleCoreTokenFetchFingerprint : Fingerprint(
    definingClass = "Lcom/bytedance/sdk/openadsdk/core/AJB/lc;",
    name = "EW",
    returnType = "V",
    parameters = listOf("Lorg/json/JSONObject;"),
)

// Pangle mediation (Zd.lc): EW() e lc() são os providers das URLs de config e de exchange
// (mediation-sg.pangle.io/api/ad/union/mediation/{config,exchange}/). Vazias, os pedidos de
// mediação falham na montagem e nada é enviado; o app_log já está cortado no sender.
internal object PangleMediationConfigUrlFingerprint : Fingerprint(
    definingClass = "Lcom/bytedance/sdk/openadsdk/mediation/Zd/lc;",
    name = "EW",
    returnType = "Ljava/lang/String;",
    parameters = listOf(),
)

internal object PangleMediationExchangeUrlFingerprint : Fingerprint(
    definingClass = "Lcom/bytedance/sdk/openadsdk/mediation/Zd/lc;",
    name = "lc",
    returnType = "Ljava/lang/String;",
    parameters = listOf(),
)

// Pangle core (AJB.lc.EW(String, String)): o POST em si para
// api16-access-*.pangle.io/api/ad/union/{sdk,mediation}/get_ads/. O caller em core.fg já
// trata retorno nulo (mapEW2 != null), então devolver null não muda o fluxo além de não enviar.
internal object PangleCoreGetAdsFingerprint : Fingerprint(
    definingClass = "Lcom/bytedance/sdk/openadsdk/core/AJB/lc;",
    name = "EW",
    returnType = "Ljava/util/Map;",
    parameters = listOf("Ljava/lang/String;", "Ljava/lang/String;"),
)

// Pangle core (fg.NP): é o método de trabalho que monta o corpo e faz o POST em
// api16-access-*.pangle.io/api/ad/union/{sdk,mediation}/get_ads/ (o EW(AdSlot, ...) público
// só agenda ele numa thread). Não executar é o mesmo "sem fill" dos outros adapters.
internal object PangleCoreAdRequestFingerprint : Fingerprint(
    definingClass = "Lcom/bytedance/sdk/openadsdk/core/fg;",
    name = "NP",
    returnType = "V",
    parameters = listOf(
        "Lcom/bytedance/sdk/openadsdk/AdSlot;",
        "Lcom/bytedance/sdk/openadsdk/core/model/fg;",
        "I",
        "Lcom/bytedance/sdk/openadsdk/core/du${'$'}EW;",
    ),
)

// ---------------------------------------------------------------------------------------
// Atividade em segundo plano
// ---------------------------------------------------------------------------------------

// o.rx1 é o "DaemonHelper": b() liga o processo guardião (:keeper) e c() agenda o
// RebirthJobService, que reabre o app periodicamente em segundo plano.
internal object DaemonStartFingerprint : Fingerprint(
    definingClass = "Lo/rx1;",
    name = "b",
    returnType = "V",
    parameters = listOf("Landroid/content/Context;"),
)

internal object RebirthJobFingerprint : Fingerprint(
    definingClass = "Lo/rx1;",
    name = "c",
    returnType = "V",
    parameters = listOf("Landroid/content/Context;"),
)

// ---------------------------------------------------------------------------------------
// Atualização
// ---------------------------------------------------------------------------------------

// Config.o4(): lê "key.is_upgrade_enabled" (padrão true). Só o CheckSelfUpgradeManager usa.
internal object SelfUpgradeEnabledFingerprint : Fingerprint(
    definingClass = "Lcom/snaptube/premium/configs/Config;",
    name = "o4",
    returnType = "Z",
    parameters = listOf(),
)
