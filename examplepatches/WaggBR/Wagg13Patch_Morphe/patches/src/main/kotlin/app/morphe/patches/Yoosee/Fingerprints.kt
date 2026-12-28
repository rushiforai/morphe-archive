package app.morphe.patches.yoosee

import app.morphe.patcher.Fingerprint

// ============================================================================
// Anúncios do Yoosee passam todos pelo módulo com.jwkj.lib_ad, que embrulha o SDK próprio da
// Gwell (com.gwell.GWAdSDK). Três "kits" de carga, um por tipo de anúncio:
//
//   SplashLoadKit.d(Ljl/f;)V       abertura (LogoActivity -> wm.b.d -> gl.a.h)
//   BannerAdLoadKit.d(Ljl/a;)V     banners (Configurações, lista de dispositivos, WebView)
//   RewardAdLoadKit.c(Ljl/e;)V     vídeo premiado (WebViewActivity)
//   GwAdInitKit.h(Ljl/c;)V         inicializa o SDK da Gwell e as redes de anúncio de terceiros
//
// O parâmetro de cada kit é um objeto de configuração (jl.f / jl.a / jl.e / jl.c) que o R8 renomeou;
// por isso o encaixe é feito por classe + retorno + "um parâmetro de objeto" ("L" é prefixo).
// Sem accessFlags: o Morphe exige igualdade exata e os métodos são "public final".
// ============================================================================

private const val SPLASH_KIT = "Lcom/jwkj/lib_ad/load_kits/SplashLoadKit;"
private const val BANNER_KIT = "Lcom/jwkj/lib_ad/load_kits/BannerAdLoadKit;"
private const val REWARD_KIT = "Lcom/jwkj/lib_ad/load_kits/RewardAdLoadKit;"
private const val AD_INIT_KIT = "Lcom/jwkj/lib_ad/initKits/GwAdInitKit;"

// SplashLoadKit.d(jl.f): cria o loader da Gwell e pede o anúncio de abertura.
// Único método com 1 parâmetro (a()V não tem; c(...) é estático com 2).
internal object SplashAdLoadFingerprint : Fingerprint(
    definingClass = SPLASH_KIT,
    returnType = "V",
    parameters = listOf("L"),
)

// BannerAdLoadKit.d(jl.a): pede o banner. Único método com 1 parâmetro.
internal object BannerAdLoadFingerprint : Fingerprint(
    definingClass = BANNER_KIT,
    returnType = "V",
    parameters = listOf("L"),
)

// RewardAdLoadKit.c(jl.e): pede o vídeo premiado. Único método com 1 parâmetro.
internal object RewardAdLoadFingerprint : Fingerprint(
    definingClass = REWARD_KIT,
    returnType = "V",
    parameters = listOf("L"),
)

// GwAdInitKit.h(jl.c): monta o GwAdConfig e chama GwAdSdk.init. f/i/j também têm 1 parâmetro,
// mas só h usa a string "initConfig" (as outras usam "context").
internal object AdSdkInitFingerprint : Fingerprint(
    definingClass = AD_INIT_KIT,
    returnType = "V",
    parameters = listOf("L"),
    strings = listOf("initConfig"),
)

// ============================================================================
// Janelas e faixas promocionais vêm do servidor ("mensagens do sistema") e são servidas por
// NoticeMgrApiImpl, que implementa a interface INoticeMgrApi. Os nomes dos métodos NÃO são
// ofuscados (vêm da interface), então o encaixe é por classe + nome + retorno.
// Todos os chamadores já tratam "sem banner/aviso" (API ausente, lista vazia ou null).
// ============================================================================

private const val NOTICE_MGR = "Lcom/jwsd/impl_msg_center/notice_mgr/NoticeMgrApiImpl;"
private const val BANNER = "Lcom/jwkj/t_saas/bean/http/SystemMessage\$Data\$Banner;"
private const val NOTICE = "Lnp/a;"

// Fingerprint de um método sem parâmetros de NoticeMgrApiImpl, por nome e tipo de retorno.
internal class NoticeGetterFingerprint(methodName: String, returnType: String) : Fingerprint(
    definingClass = NOTICE_MGR,
    name = methodName,
    returnType = returnType,
    parameters = listOf(),
)

private fun noticeList(methodName: String) = NoticeGetterFingerprint(methodName, "Ljava/util/List;")
private fun noticeBanner(methodName: String) = NoticeGetterFingerprint(methodName, BANNER)
private fun noticeDialog(methodName: String) = NoticeGetterFingerprint(methodName, NOTICE)

// Listas de banners (home, topo da lista de dispositivos, página de eventos, monitor, "meu").
internal val BannerListFingerprints = listOf(
    noticeList("getHomeBanner"),
    noticeList("getDevListTopBanner"),
    noticeList("getEventPageBanner"),
    noticeList("getMonitorEventBanner"),
    noticeList("getMonitorFloatBanner"),
    noticeList("getMyBanner"),
)

// Banners únicos (cabeçalho, flutuante da lista, próximos banners do monitor).
internal val SingleBannerFingerprints = listOf(
    noticeBanner("getFloatBanner"),
    noticeBanner("getMainHeadBanner"),
    noticeBanner("obtainNextMonitorEventBanner"),
    noticeBanner("obtainNextMonitorFloatBanner"),
)

// Aviso em janela (diálogo H5) que a lista de dispositivos abre sozinha:
// DevListFragment.tryToShowNoticeInfo -> loadNoticeDialog(np.a).
internal val NoticeDialogFingerprints = listOf(
    noticeDialog("getMainNotice"),
    noticeDialog("getPushMainNotice"),
)

// ============================================================================
// Ícone/janela flutuante de promoção de serviço (nuvem etc.) nos cartões de dispositivo e no
// monitor. FloatWindowApiImpl implementa IFloatWindowApi (nomes de método estáveis).
// ============================================================================

private const val FLOAT_WINDOW_IMPL =
    "Lcom/jwkj/impl_operation/promotion/float_window/impl/FloatWindowApiImpl;"

// updateFloatWind(Continuation): função suspend que baixa as promoções do servidor.
internal object FloatWindowUpdateFingerprint : Fingerprint(
    definingClass = FLOAT_WINDOW_IMPL,
    name = "updateFloatWind",
    returnType = "Ljava/lang/Object;",
    parameters = listOf("L"),
)

// getFloatWindById(devId, listIcon, listener): consulta direta de uma promoção (VPlaybackActivity).
internal object FloatWindowByIdFingerprint : Fingerprint(
    definingClass = FLOAT_WINDOW_IMPL,
    name = "getFloatWindById",
    returnType = "V",
    parameters = listOf("Ljava/lang/String;", "Ljava/lang/String;", "L"),
)

// ============================================================================
// Ícones da grade de equity/serviços e pedidos da aba Conta são URLs remotas
// (EntranceCenterIcon.iconUrl) carregadas por Glide neste método. Os de
// pedidos são glifos pretos remotos; o patch AMOLED aplica filtro cinza-claro
// neles (URLs terminadas em img1.png..img4.png); os coloridos ficam intactos.
// Nome do método não é ofuscado (chamado pelo listener de retry via bridge).
// ============================================================================

private const val EQUITY_ADAPTER = "Lcom/jwkj/user_center/adapter/EquityServicesAdapter;"

internal object EquityIconLoadFingerprint : Fingerprint(
    definingClass = EQUITY_ADAPTER,
    name = "loadImageWithRetry",
    returnType = "V",
    parameters = listOf("Landroid/widget/ImageView;", "Ljava/lang/String;", "I"),
)
