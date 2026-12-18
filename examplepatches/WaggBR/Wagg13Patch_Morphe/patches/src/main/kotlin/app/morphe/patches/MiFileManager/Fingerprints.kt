package app.morphe.patches.mifilemanager

import app.morphe.patcher.Fingerprint

// Todos os fingerprints são por classe + nome + retorno + parâmetros (sem accessFlags),
// conferidos contra o dex da V1-250221.

// AdUtil.isShowAd() (private static): portão ÚNICO dos anúncios nativos.
//   return Config.IS_GLOBAL_PHONE && !Utils.isMiuiLiteVersion()
// AdUtil.<clinit> copia o resultado para AdUtil.IS_SHOW_AD, e isInterAdShow(),
// isCMPLibAvailable() (diálogo de consentimento UMP/CMP) e os adapters Recent/Category
// (getChildViewType, setupViewDelegate, onBindGroupViewHolder) dependem dele.
internal object AdUtilIsShowAdFingerprint : Fingerprint(
    definingClass = "Lcom/android/fileexplorer/util/AdUtil;",
    name = "isShowAd",
    returnType = "Z",
    parameters = listOf(),
)

// AdManager é a implementação de IAdManager (AdManagerController -> AdManager ->
// GlobalAdLoader -> SDK Xiaomi MiGlobalAdSdk, que media AdMob, Meta Audience Network e Yandex).
private const val AD_MANAGER = "Lcom/fileexplorer/advert/AdManager;"

internal object AdManagerInitAdFingerprint : Fingerprint(
    definingClass = AD_MANAGER, name = "initAd", returnType = "V", parameters = listOf(),
)
internal object AdManagerLoadAdFingerprint : Fingerprint(
    definingClass = AD_MANAGER, name = "loadAd", returnType = "V",
    parameters = listOf("Ljava/lang/String;"),
)
internal object AdManagerGetAdViewFingerprint : Fingerprint(
    definingClass = AD_MANAGER, name = "getAdView", returnType = "V",
    parameters = listOf("Ljava/lang/String;", "Lcom/fileexplorer/advert/listenter/AdViewListener;"),
)
internal object AdManagerShowAdFingerprint : Fingerprint(
    definingClass = AD_MANAGER, name = "showAd", returnType = "V",
    parameters = listOf(
        "Ljava/lang/String;",
        "Ljava/lang/ref/WeakReference;",
        "Lcom/fileexplorer/advert/listenter/AdInterstitialShowListener;",
    ),
)
internal object AdManagerReportPvFingerprint : Fingerprint(
    definingClass = AD_MANAGER, name = "reportPV", returnType = "V",
    parameters = listOf("Ljava/lang/String;"),
)

// AdCMPlibManager: diálogo de consentimento de anúncios (CMP). Chamado da
// FileExplorerTabActivity (create/resume/destroy) e do item "privacidade de anúncios".
private const val AD_CMP = "Lcom/fileexplorer/advert/AdCMPlibManager;"
private const val ACTIVITY = "Landroid/app/Activity;"

internal object AdCmpCreateFingerprint : Fingerprint(
    definingClass = AD_CMP, name = "create", returnType = "V", parameters = listOf(ACTIVITY),
)
internal object AdCmpResumeFingerprint : Fingerprint(
    definingClass = AD_CMP, name = "resume", returnType = "V", parameters = listOf(ACTIVITY),
)
internal object AdCmpDestroyFingerprint : Fingerprint(
    definingClass = AD_CMP, name = "destroy", returnType = "V", parameters = listOf(ACTIVITY),
)
internal object AdCmpReviewPrivacyFingerprint : Fingerprint(
    definingClass = AD_CMP, name = "reviewPrivacy", returnType = "V", parameters = listOf(),
)

// ---------------------------------------------------------------------------
// HomeBaseActivity: permissão "Acesso a todos os arquivos" (MANAGE_EXTERNAL_STORAGE).
// ---------------------------------------------------------------------------
private const val HOME_BASE = "Lcom/android/fileexplorer/activity/navigator/HomeBaseActivity;"

// public void: mostra o TipsDialog (miuix) pedindo a permissão.
internal object ShowRequestManageStorageDialogFingerprint : Fingerprint(
    definingClass = HOME_BASE, name = "showRequestManageExternalStorageDialog",
    returnType = "V", parameters = listOf(),
)

// private void: abre a tela de configurações (.registers 3, p0 = v2).
internal object RequestManageStoragePermissionFingerprint : Fingerprint(
    definingClass = HOME_BASE, name = "requestManageExternalStoragePermission",
    returnType = "V", parameters = listOf(),
)

// public void onResume(): .registers 2, p0 = v1 (v0 livre).
internal object HomeBaseOnResumeFingerprint : Fingerprint(
    definingClass = HOME_BASE, name = "onResume", returnType = "V", parameters = listOf(),
)

// ---------------------------------------------------------------------------
// IntentBuilder.grantWpsWritePermissionIfNeed(Context, Intent, String): em Android 11+ chama
// Context.grantUriPermission(WPS_PACKAGE_NAME, uri, flags) antes de abrir arquivos de texto/código.
// ---------------------------------------------------------------------------
internal object GrantWpsWritePermissionFingerprint : Fingerprint(
    definingClass = "Lcom/android/fileexplorer/controller/IntentBuilder;",
    name = "grantWpsWritePermissionIfNeed",
    returnType = "V",
    parameters = listOf("Landroid/content/Context;", "Landroid/content/Intent;", "Ljava/lang/String;"),
)

// IntentBuilder.startWithWPS(Activity, Intent) (private static, .registers 8, p0 = v6, p1 = v7):
// abre texto/código/documentos no WPS Office e chama Activity.startActivity SEM try/catch.
internal object StartWithWpsFingerprint : Fingerprint(
    definingClass = "Lcom/android/fileexplorer/controller/IntentBuilder;",
    name = "startWithWPS",
    returnType = "V",
    parameters = listOf("Landroid/app/Activity;", "Landroid/content/Intent;"),
)
