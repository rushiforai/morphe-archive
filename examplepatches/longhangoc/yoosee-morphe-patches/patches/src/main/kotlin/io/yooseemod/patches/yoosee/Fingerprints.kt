package io.yooseemod.patches.yoosee

import app.morphe.patcher.Fingerprint
import com.android.tools.smali.dexlib2.AccessFlags

object YooseeApplicationOnCreateFingerprint : Fingerprint(
    definingClass = "Lcom/jwkj/app/YooseeApplication;",
    name = "onCreate",
    accessFlags = listOf(AccessFlags.PUBLIC),
    returnType = "V",
    parameters = emptyList()
)

object SettingFragInitViewCreateFingerprint : Fingerprint(
    definingClass = "Lcom/jwkj/user_center/SettingFrag;",
    name = "initViewCreate",
    accessFlags = listOf(AccessFlags.PUBLIC),
    returnType = "V",
    parameters = emptyList()
)

object GwAdManagerGetPositionIdFingerprint : Fingerprint(
    definingClass = "Lcom/gwell/GWAdSDK/GwAdManager;",
    name = "getPositionId",
    accessFlags = listOf(AccessFlags.PUBLIC),
    returnType = "Lcom/gwell/GWAdSDK/entity/GwAdPositionInfo;",
    parameters = listOf("Lcom/gwell/GWAdSDK/GwellAdType;")
)

object GwAdLoaderManagerLoadDevBannerAdFingerprint : Fingerprint(
    definingClass = "Lcom/gwell/GWAdSDK/GwAdLoaderManager;",
    name = "loadDevBannerAd",
    accessFlags = listOf(AccessFlags.PRIVATE),
    returnType = "V",
    parameters = listOf("Lcom/gwell/GWAdSDK/GwellAdType;")
)

object GwAdManagerIsShowH5AdFingerprint : Fingerprint(
    definingClass = "Lcom/gwell/GWAdSDK/GwAdManager;",
    name = "isShowH5Ad",
    accessFlags = listOf(AccessFlags.PUBLIC),
    returnType = "Z",
    parameters = emptyList()
)

object GwAdManagerUploadAdDataFingerprint : Fingerprint(
    definingClass = "Lcom/gwell/GWAdSDK/GwAdManager;",
    name = "uploadAdData",
    accessFlags = listOf(AccessFlags.PUBLIC),
    returnType = "V",
    parameters = emptyList()
)

object FreeAdButtonInitFingerprint : Fingerprint(
    definingClass = "Lcom/jwkj/widget_ad_free_button/FreeAdButton;",
    name = "b",
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.FINAL),
    returnType = "V",
    parameters = listOf("Landroid/content/Context;")
)

object SensorsDataTrackFingerprint : Fingerprint(
    definingClass = "Lcom/sensorsdata/analytics/android/sdk/SensorsDataAPI;",
    name = "track",
    accessFlags = listOf(AccessFlags.PUBLIC),
    returnType = "V",
    parameters = listOf("Ljava/lang/String;", "Lorg/json/JSONObject;")
)

// First-party promotion banners, floating promo icons & fullscreen popups (NoticeMgrApiImpl)

object NoticeMgrGetDevListTopBannerFingerprint : Fingerprint(
    definingClass = "Lcom/jwsd/impl_msg_center/notice_mgr/NoticeMgrApiImpl;",
    name = "getDevListTopBanner",
    accessFlags = listOf(AccessFlags.PUBLIC),
    returnType = "Ljava/util/List;",
    parameters = emptyList()
)

object NoticeMgrGetEventPageBannerFingerprint : Fingerprint(
    definingClass = "Lcom/jwsd/impl_msg_center/notice_mgr/NoticeMgrApiImpl;",
    name = "getEventPageBanner",
    accessFlags = listOf(AccessFlags.PUBLIC),
    returnType = "Ljava/util/List;",
    parameters = emptyList()
)

object NoticeMgrGetFloatBannerFingerprint : Fingerprint(
    definingClass = "Lcom/jwsd/impl_msg_center/notice_mgr/NoticeMgrApiImpl;",
    name = "getFloatBanner",
    accessFlags = listOf(AccessFlags.PUBLIC),
    returnType = "Lcom/jwkj/t_saas/bean/http/SystemMessage\$Data\$Banner;",
    parameters = emptyList()
)

object NoticeMgrGetHomeBannerFingerprint : Fingerprint(
    definingClass = "Lcom/jwsd/impl_msg_center/notice_mgr/NoticeMgrApiImpl;",
    name = "getHomeBanner",
    accessFlags = listOf(AccessFlags.PUBLIC),
    returnType = "Ljava/util/List;",
    parameters = emptyList()
)

object NoticeMgrGetMainHeadBannerFingerprint : Fingerprint(
    definingClass = "Lcom/jwsd/impl_msg_center/notice_mgr/NoticeMgrApiImpl;",
    name = "getMainHeadBanner",
    accessFlags = listOf(AccessFlags.PUBLIC),
    returnType = "Lcom/jwkj/t_saas/bean/http/SystemMessage\$Data\$Banner;",
    parameters = emptyList()
)

object NoticeMgrGetMainNoticeFingerprint : Fingerprint(
    definingClass = "Lcom/jwsd/impl_msg_center/notice_mgr/NoticeMgrApiImpl;",
    name = "getMainNotice",
    accessFlags = listOf(AccessFlags.PUBLIC),
    returnType = "Lnp/a;",
    parameters = emptyList()
)

object NoticeMgrGetMonitorEventBannerFingerprint : Fingerprint(
    definingClass = "Lcom/jwsd/impl_msg_center/notice_mgr/NoticeMgrApiImpl;",
    name = "getMonitorEventBanner",
    accessFlags = listOf(AccessFlags.PUBLIC),
    returnType = "Ljava/util/List;",
    parameters = emptyList()
)

object NoticeMgrGetMonitorFloatBannerFingerprint : Fingerprint(
    definingClass = "Lcom/jwsd/impl_msg_center/notice_mgr/NoticeMgrApiImpl;",
    name = "getMonitorFloatBanner",
    accessFlags = listOf(AccessFlags.PUBLIC),
    returnType = "Ljava/util/List;",
    parameters = emptyList()
)

object NoticeMgrGetMyBannerFingerprint : Fingerprint(
    definingClass = "Lcom/jwsd/impl_msg_center/notice_mgr/NoticeMgrApiImpl;",
    name = "getMyBanner",
    accessFlags = listOf(AccessFlags.PUBLIC),
    returnType = "Ljava/util/List;",
    parameters = emptyList()
)

object NoticeMgrGetPushMainNoticeFingerprint : Fingerprint(
    definingClass = "Lcom/jwsd/impl_msg_center/notice_mgr/NoticeMgrApiImpl;",
    name = "getPushMainNotice",
    accessFlags = listOf(AccessFlags.PUBLIC),
    returnType = "Lnp/a;",
    parameters = emptyList()
)

object NoticeMgrObtainNextMonitorEventBannerFingerprint : Fingerprint(
    definingClass = "Lcom/jwsd/impl_msg_center/notice_mgr/NoticeMgrApiImpl;",
    name = "obtainNextMonitorEventBanner",
    accessFlags = listOf(AccessFlags.PUBLIC),
    returnType = "Lcom/jwkj/t_saas/bean/http/SystemMessage\$Data\$Banner;",
    parameters = emptyList()
)

object NoticeMgrObtainNextMonitorFloatBannerFingerprint : Fingerprint(
    definingClass = "Lcom/jwsd/impl_msg_center/notice_mgr/NoticeMgrApiImpl;",
    name = "obtainNextMonitorFloatBanner",
    accessFlags = listOf(AccessFlags.PUBLIC),
    returnType = "Lcom/jwkj/t_saas/bean/http/SystemMessage\$Data\$Banner;",
    parameters = emptyList()
)

// Group 3: Fast start & background telemetry (GwAdSdk, Bugly, Firebase Analytics)

object GwAdSdkInitFingerprint : Fingerprint(
    definingClass = "Lcom/gwell/GWAdSDK/GwAdSdk;",
    name = "init",
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.STATIC),
    returnType = "V",
    parameters = listOf("Landroid/content/Context;", "Lcom/gwell/GWAdSDK/GwAdConfig;")
)

object BuglyInitCrashReportFingerprint : Fingerprint(
    definingClass = "Lcom/tencent/bugly/crashreport/CrashReport;",
    name = "initCrashReport",
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.STATIC),
    returnType = "V",
    parameters = listOf(
        "Landroid/content/Context;",
        "Ljava/lang/String;",
        "Z",
        "Lcom/tencent/bugly/crashreport/CrashReport\$UserStrategy;"
    )
)

object FirebaseLogEventFingerprint : Fingerprint(
    definingClass = "Lcom/google/firebase/analytics/FirebaseAnalytics;",
    name = "logEvent",
    accessFlags = listOf(AccessFlags.PUBLIC),
    returnType = "V",
    parameters = listOf("Ljava/lang/String;", "Landroid/os/Bundle;")
)

// GmsCore / MicroG-RE Google Sign-In compatibility

object CredentialProviderFactoryTryCreatePostUProviderFingerprint : Fingerprint(
    definingClass = "Landroidx/credentials/CredentialProviderFactory;",
    name = "tryCreatePostUProvider",
    accessFlags = listOf(AccessFlags.PRIVATE, AccessFlags.FINAL),
    returnType = "Landroidx/credentials/CredentialProvider;",
    parameters = emptyList()
)

object GooglePlayServicesUtilIsAvailableFingerprint : Fingerprint(
    definingClass = "Lcom/google/android/gms/common/GooglePlayServicesUtilLight;",
    name = "isGooglePlayServicesAvailable",
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.STATIC),
    returnType = "I",
    parameters = listOf("Landroid/content/Context;", "I")
)

object GoogleSignatureVerifierZzaFingerprint : Fingerprint(
    definingClass = "Lcom/google/android/gms/common/GoogleSignatureVerifier;",
    name = "zza",
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.STATIC, AccessFlags.FINAL),
    returnType = "Z",
    parameters = listOf("Landroid/content/pm/PackageInfo;", "Z")
)

object GoogleSignatureVerifierIsPublicSignedFingerprint : Fingerprint(
    definingClass = "Lcom/google/android/gms/common/GoogleSignatureVerifier;",
    name = "isGooglePublicSignedPackage",
    accessFlags = listOf(AccessFlags.PUBLIC),
    returnType = "Z",
    parameters = listOf("Landroid/content/pm/PackageInfo;")
)

object GoogleSignatureVerifierIsPackageSignedFingerprint : Fingerprint(
    definingClass = "Lcom/google/android/gms/common/GoogleSignatureVerifier;",
    name = "isPackageGoogleSigned",
    accessFlags = listOf(AccessFlags.PUBLIC),
    returnType = "Z",
    parameters = listOf("Ljava/lang/String;")
)

object GoogleSignatureVerifierIsUidSignedFingerprint : Fingerprint(
    definingClass = "Lcom/google/android/gms/common/GoogleSignatureVerifier;",
    name = "isUidGoogleSigned",
    accessFlags = listOf(AccessFlags.PUBLIC),
    returnType = "Z",
    parameters = listOf("I")
)

// UI Cleanup, Camera Experience & System

object WaterMarkConfigBuildFingerprint : Fingerprint(
    definingClass = "Lcom/jwkj/impl_monitor/utils/g0;",
    name = "a",
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.FINAL),
    returnType = "Ljava/lang/String;",
    parameters = listOf("Z", "Ljava/lang/String;", "I", "I", "F")
)

object DeviceFunctionViewShowBadgeFingerprint : Fingerprint(
    definingClass = "Lcom/jwkj/impl_dev_list/ui/widget/DeviceFunctionView;",
    name = "l",
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.FINAL),
    returnType = "V",
    parameters = listOf(
        "Lcom/jwkj/contact/Contact;",
        "I",
        "Landroid/widget/TextView;",
        "Ljava/lang/String;",
        "Landroid/widget/ImageView;",
        "I"
    )
)

object AppUpdateCheckFingerprint : Fingerprint(
    definingClass = "Lcom/jwkj/impl_backstage_task/app_update/AppUpdateApiImpl;",
    name = "checkAppUpdate",
    accessFlags = listOf(AccessFlags.PUBLIC),
    returnType = "V",
    parameters = listOf("Lcom/jwkj/api_backstage_task/api/AppUpdateApi\$b;")
)

object AppUpdateDialogFingerprint : Fingerprint(
    definingClass = "Lcom/jwkj/impl_backstage_task/app_update/AppUpdateApiImpl;",
    name = "appUpdateWithAppUpdateDialog",
    accessFlags = listOf(AccessFlags.PUBLIC),
    returnType = "V",
    parameters = listOf("Landroid/app/Activity;", "Lcom/jwkj/api_backstage_task/api/AppUpdateApi\$a;")
)

object AppUpdateShouldCheckFingerprint : Fingerprint(
    definingClass = "Lcom/jwkj/impl_backstage_task/app_update/AppUpdateApiImpl;",
    name = "shouldCheckNeedUpdate",
    accessFlags = listOf(AccessFlags.PUBLIC),
    returnType = "Z",
    parameters = listOf("Ljava/lang/String;")
)

// Google Sign-In entry points for MicroG-RE presence prompt

object ComposeGoogleLoginStrategyFingerprint : Fingerprint(
    definingClass = "Lcom/jwkj/account/compose/thirdlogin/GoogleLoginStrategy;",
    name = "c",
    accessFlags = listOf(AccessFlags.PUBLIC),
    returnType = "V",
    parameters = emptyList()
)

object LegacyGoogleLoginStrategyFingerprint : Fingerprint(
    definingClass = "Lcom/jwkj/impl_third/strategy/GoogleLoginStrategy;",
    name = "a",
    accessFlags = listOf(AccessFlags.PUBLIC),
    returnType = "V",
    parameters = listOf("Landroid/app/Activity;", "Lfk/a;")
)

// Clipboard auto-scan & error 10901050 toast suppression

object ClipboardContentProcessorFingerprint : Fingerprint(
    definingClass = "Lkh/b;",
    name = "a",
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.STATIC),
    returnType = "V",
    parameters = listOf("Landroid/app/Activity;")
)

object ErrorCodeToastShowFingerprint : Fingerprint(
    definingClass = "Lim/b;",
    name = "c",
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.STATIC),
    returnType = "V",
    parameters = listOf("Ljava/lang/String;")
)

object GwToastShowDurationFingerprint : Fingerprint(
    definingClass = "Lrm/a;",
    name = "b",
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.STATIC, AccessFlags.FINAL),
    returnType = "V",
    parameters = listOf("Ljava/lang/CharSequence;", "I")
)

object GwToastShowShortDFingerprint : Fingerprint(
    definingClass = "Lrm/a;",
    name = "d",
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.STATIC, AccessFlags.FINAL),
    returnType = "V",
    parameters = listOf("Ljava/lang/CharSequence;")
)

object GwToastShowShortFFingerprint : Fingerprint(
    definingClass = "Lrm/a;",
    name = "f",
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.STATIC, AccessFlags.FINAL),
    returnType = "V",
    parameters = listOf("Ljava/lang/CharSequence;")
)

// Startup smoothness optimization (remove 500ms splash hold)

object LogoSplashKeepConditionFingerprint : Fingerprint(
    definingClass = "Lcom/jwkj/vm/LogoActivityVM;",
    name = "mKeepOnScreenCondition\$lambda\$0",
    accessFlags = listOf(AccessFlags.PRIVATE, AccessFlags.STATIC, AccessFlags.FINAL),
    returnType = "Z",
    parameters = listOf("Lcom/jwkj/vm/LogoActivityVM;")
)

// Hardware video decode priority (read by LivePlayer & SDPlaybackPlayer)

object DebugApiImplGetEncodeDecodeOptionFingerprint : Fingerprint(
    definingClass = "Lcom/jwkj/impl_debug/api_impl/DebugApiImpl;",
    name = "getEncodeDecodeOption",
    accessFlags = listOf(AccessFlags.PUBLIC),
    returnType = "I",
    parameters = emptyList()
)

// CommonDialogX builder text setters (used by ComposeDebugActivity back-press dialogs & DebugDialogApiImpl)

object DialogXSetTitleFingerprint : Fingerprint(
    definingClass = "Lcom/jwkj/dialogx/b;",
    name = "r",
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.FINAL),
    returnType = "V",
    parameters = listOf("Ljava/lang/String;")
)

object DialogXSetMessageFingerprint : Fingerprint(
    definingClass = "Lcom/jwkj/dialogx/b;",
    name = "n",
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.FINAL),
    returnType = "V",
    parameters = listOf("Ljava/lang/String;")
)

object DialogXSetConfirmTextFingerprint : Fingerprint(
    definingClass = "Lcom/jwkj/dialogx/b;",
    name = "p",
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.FINAL),
    returnType = "V",
    parameters = listOf("Ljava/lang/String;")
)

object DialogXSetCancelTextFingerprint : Fingerprint(
    definingClass = "Lcom/jwkj/dialogx/b;",
    name = "l",
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.FINAL),
    returnType = "V",
    parameters = listOf("Ljava/lang/String;")
)

// Compose Material Text (used by ComposeDebugActivity / DebugToolsFeatureImpl) for VI/EN localization

object ComposeMaterialTextFingerprint : Fingerprint(
    definingClass = "Landroidx/compose/material/TextKt;",
    name = "Text--4IGK_g",
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.STATIC, AccessFlags.FINAL),
    returnType = "V",
    parameters = listOf(
        "Ljava/lang/String;",
        "Landroidx/compose/ui/Modifier;",
        "J",
        "J",
        "Landroidx/compose/ui/text/font/FontStyle;",
        "Landroidx/compose/ui/text/font/FontWeight;",
        "Landroidx/compose/ui/text/font/FontFamily;",
        "J",
        "Landroidx/compose/ui/text/style/TextDecoration;",
        "Landroidx/compose/ui/text/style/TextAlign;",
        "J",
        "I",
        "Z",
        "I",
        "I",
        "Lyx/l;",
        "Landroidx/compose/ui/text/TextStyle;",
        "Landroidx/compose/runtime/Composer;",
        "I",
        "I",
        "I"
    )
)


