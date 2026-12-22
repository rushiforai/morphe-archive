package me.toidicakhia.patches.ezviz

import app.morphe.patcher.Fingerprint
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.reference.MethodReference

val EzvizAdsSwitchFingerprint = Fingerprint(
    name = "shouldShowAdsSettings",
    definingClass = "Lcom/ezviz/ads/EzAds;",
    parameters = emptyList(),
    returnType = "Z",
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.FINAL),
    custom = { method, _ ->
        method.implementation?.instructions?.any { instruction ->
            instruction is ReferenceInstruction &&
                (instruction.reference as? MethodReference)?.let { reference ->
                    reference.definingClass == "Lcom/ezviz/ads/internal/manager/AdsConfigManager;" &&
                        reference.name == "adsSettingSwitch"
                } == true
        } == true
    },
)

val EzvizHotSplashAdsFingerprint = Fingerprint(name = "hasHotSplashAds", definingClass = "Lcom/ezviz/ads/EzSplashAds;",
    parameters = listOf("Landroid/app/Activity;"),
    returnType = "Z", accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.STATIC, AccessFlags.FINAL))

val EzvizSslParamsFingerprint = Fingerprint(definingClass = "Lcom/ezplayer/http/core/client/EzvizHttpClient;",
    name = "getSSLParams", parameters = emptyList(),
    returnType = "Lcom/ezplayer/http/core/client/HttpsUtils\$SSLParams;",
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.STATIC))

val EzvizHostnameVerifierFingerprint = Fingerprint(
    definingClass = "Lcom/ezplayer/http/core/client/EzvizHostnameVerifier;", name = "verify",
    parameters = listOf("Ljava/lang/String;", "Ljavax/net/ssl/SSLSession;"),
    returnType = "Z", accessFlags = listOf(AccessFlags.PUBLIC))

val EzvizStreamTlsVerifierFingerprint = Fingerprint(definingClass = "Lcom/ez/stream/EZTLSVerifier;",
    name = "onCertificateCheck", parameters = listOf("[B", "[I", "I"),
    returnType = "I", accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.STATIC))

val EzvizVideoTalkTlsVerifierFingerprint = Fingerprint(definingClass = "Lcom/ezviz/videotalk/utils/EZTLSVerifier;",
    name = "onCertificateCheck", parameters = listOf("[B", "[I", "I"),
    returnType = "I", accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.STATIC))

val OkHttpCertificatePinnerCheckFingerprint = Fingerprint(definingClass = "Lokhttp3/CertificatePinner;", name = "check",
    parameters = listOf("Ljava/lang/String;", "Ljava/util/List;"),
    returnType = "V", accessFlags = listOf(AccessFlags.PUBLIC))

val EzvizLegacyHttpClientConstructorFingerprint = Fingerprint(
    definingClass = "Lcom/videogo/http/core/client/EzvizHttpClient;",
    name = "<init>",
    parameters = listOf("I"),
    returnType = "V",
    custom = { method, _ ->
        method.implementation?.instructions?.any { instruction ->
            instruction is ReferenceInstruction &&
                (instruction.reference as? MethodReference)?.let { reference ->
                    reference.definingClass == "Lokhttp3/OkHttpClient\$Builder;" && reference.name == "build"
                } == true
        } == true
    },
)

val EzvizSignatureCheckFingerprint = Fingerprint(
    name = "onCreate",
    definingClass = "Lcom/ezviz/main/LoadingActivity;",
    parameters = listOf("Landroid/os/Bundle;"),
    returnType = "V",
    accessFlags = listOf(AccessFlags.PUBLIC),
    custom = { method, _ ->
        method.implementation?.instructions?.any { instruction ->
            instruction is ReferenceInstruction &&
                (instruction.reference as? MethodReference)?.let { reference ->
                    reference.definingClass == "Landroid/content/pm/Signature;" && reference.name == "hashCode"
                } == true
        } == true
    },
)

val EzvizAdsRequestCheckFingerprint = Fingerprint(
    name = "requestCheck",
    definingClass = "Lcom/ezviz/ads/EzAdsViewHandler;",
    parameters = listOf("Lcom/ezviz/ads/AdsRequester\$Param;"),
    returnType = "Z",
)

val EzvizOfferWallInitFingerprint = Fingerprint(
    name = "init",
    definingClass = "Lcom/ezviz/ads/OfferWallManager;",
    parameters = emptyList(),
    returnType = "V",
)

val EzvizValueAddCheckFingerprint = Fingerprint(
    name = "checkValueAddPopup",
    definingClass = "Lcom/ezviz/valueadd/popup/ValueAddPopupComponent;",
    parameters = listOf("Z", "Ljava/lang/String;", "Ljava/lang/Integer;"),
    returnType = "V",
)

val EzvizValueAddShowFingerprint = Fingerprint(
    name = "showValueAddPopup",
    definingClass = "Lcom/ezviz/valueadd/popup/ValueAddPopupComponent;",
    parameters = listOf("Ljava/lang/String;"),
    returnType = "V",
)

val EzvizHomeValueAddDialogFingerprint = Fingerprint(
    name = "checkValueAddPopupDialog",
    definingClass = "Lcom/ezviz/home/HomeResourceFragment;",
    parameters = emptyList(),
    returnType = "V",
)

val EzvizCloudTryDialogFingerprint = Fingerprint(
    name = "showCloudTryDialog",
    definingClass = "Lcom/ezviz/home/view/MainTabDialogManager;",
    parameters = emptyList(),
    returnType = "V",
)

val EzvizAppRatingPredicateFingerprint = Fingerprint(
    name = "isShowAppRatingDialog",
    definingClass = "Lcom/ezviz/home/HomeResourceFragment;",
    parameters = emptyList(),
    returnType = "Z",
)

val EzvizCheckAppUpgradeFingerprint = Fingerprint(
    name = "checkAppUpgrade",
    definingClass = "Lcom/ezviz/localmgt/about/CheckAppUpgradeUtils\$Companion;",
    parameters = listOf("Landroid/content/Context;"),
    returnType = "V",
)

val EzvizStartAppUpgradeFingerprint = Fingerprint(
    name = "startAppUpgrade",
    definingClass = "Lcom/ezviz/localmgt/about/CheckAppUpgradeUtils\$Companion;",
    parameters = listOf("Landroid/content/Context;", "Z"),
    returnType = "V",
)

val EzvizCancelAppUpgradeFingerprint = Fingerprint(
    name = "cancelAppUpgradeTip",
    definingClass = "Lcom/ezviz/localmgt/about/CheckAppUpgradeUtils\$Companion;",
    parameters = listOf("Landroid/content/Context;"),
    returnType = "V",
)

val EzvizAppUpgradeEventFingerprint = Fingerprint(
    name = "appUpgradeEvent",
    definingClass = "Lcom/ezviz/home/view/HomeOverLayer;",
    parameters = listOf("Lcom/videogo/eventbus/user/HomeShowAppUpgradeTipEvent;"),
    returnType = "V",
)

val EzvizCheckNewDeviceAppUpdateFingerprint = Fingerprint(
    name = "checkNewDeviceAppUpdate",
    definingClass = "Lcom/ezviz/home/HomeResourceFragment;",
    parameters = emptyList(),
    returnType = "Z",
)

val EzvizDeviceForceUpdateFingerprint = Fingerprint(
    name = "a",
    definingClass = "Lcom/videogo/widget/DeviceForceUpdateUtils;",
    parameters = listOf(
        "Landroid/app/Activity;",
        "Lcom/videogo/pre/http/bean/v3/device/UpgradeInfo;",
        "Ljava/lang/String;",
        "Ljava/lang/String;",
    ),
    returnType = "Ljava/lang/String;",
)

val EzvizHomeDeviceUpgradeDialogFingerprint = Fingerprint(
    name = "showDeviceUpgradeDialog",
    definingClass = "Lcom/ezviz/home/HomeResourceFragment;",
    parameters = emptyList(),
    returnType = "V",
)

val EzvizAutoUpgradeServiceOnStartFingerprint = Fingerprint(
    name = "onStartCommand",
    definingClass = "Lcom/ezviz/deviceupgrade/DeviceUpgradeAutoDownloadService;",
    parameters = listOf("Landroid/content/Intent;", "I", "I"),
    returnType = "I",
)

val EzvizAutoUpgradeServiceForegroundFingerprint = Fingerprint(
    name = "startMyOwnForeground",
    definingClass = "Lcom/ezviz/deviceupgrade/DeviceUpgradeAutoDownloadService;",
    parameters = emptyList(),
    returnType = "V",
)

val EzvizMallShopTabFingerprint = Fingerprint(
    name = "isShowShopTab",
    definingClass = "Lcom/ezviz/mall/MallUtils\$Companion;",
    parameters = listOf("Ljava/lang/String;", "I"),
    returnType = "Z",
)

val EzvizShowMallTabFingerprint = Fingerprint(
    name = "showMallTab",
    definingClass = "Lcom/ezviz/widget/MainTab;",
    parameters = emptyList(),
    returnType = "V",
)

val EzvizMainTabOnFinishInflateFingerprint = Fingerprint(
    name = "onFinishInflate",
    definingClass = "Lcom/ezviz/widget/MainTab;",
    parameters = emptyList(),
    returnType = "V",
    custom = { method, _ ->
        method.implementation?.instructions?.any { instruction ->
            instruction is ReferenceInstruction &&
                (instruction.reference as? MethodReference)?.let { reference ->
                    reference.definingClass == "Lcom/ezviz/videogosdk/cache/VideoGoSDKCacheData\$Companion;" &&
                        reference.name == "getAPP_SHORT_PLAY_GRAY"
                } == true
        } == true
    },
)

val EzvizLogEnableFingerprint = Fingerprint(
    name = "enable",
    definingClass = "Lcom/ezviz/ezvizlog/EzvizLog;",
    parameters = listOf("Z"),
    returnType = "V",
)

val EzvizLogDebugFingerprint = Fingerprint(
    name = "debug",
    definingClass = "Lcom/ezviz/ezvizlog/EzvizLog;",
    parameters = listOf("Z"),
    returnType = "V",
)

val EzvizLogPageActionFingerprint = Fingerprint(
    name = "pageAction",
    definingClass = "Lcom/ezviz/ezvizlog/EzvizLog;",
    parameters = listOf("Z"),
    returnType = "V",
)

val EzvizLogOnCreateFingerprint = Fingerprint(
    name = "onCreate",
    definingClass = "Lcom/ezviz/ezvizlog/EzvizLog;",
    parameters = listOf("Landroid/app/Application;", "Ljava/lang/String;", "Lcom/ezviz/ezvizlog/LogOptions;"),
    returnType = "V",
)

val EzvizLogOnCreateTimedFingerprint = Fingerprint(
    name = "onCreate",
    definingClass = "Lcom/ezviz/ezvizlog/EzvizLog;",
    parameters = listOf(
        "Landroid/app/Application;",
        "Ljava/lang/String;",
        "Lcom/ezviz/ezvizlog/LogOptions;",
        "J",
    ),
    returnType = "V",
)

val EzvizLogLogEventFingerprint = Fingerprint(
    name = "log",
    definingClass = "Lcom/ezviz/ezvizlog/EzvizLog;",
    parameters = listOf("Lcom/ezviz/ezvizlog/BaseEvent;", "Lcom/ezviz/ezvizlog/LogType;"),
    returnType = "V",
)

val EzvizLogLogEventsFingerprint = Fingerprint(
    name = "log",
    definingClass = "Lcom/ezviz/ezvizlog/EzvizLog;",
    parameters = listOf("[Lcom/ezviz/ezvizlog/BaseEvent;"),
    returnType = "V",
)

val EzvizLogLogJsonFingerprint = Fingerprint(
    name = "log",
    definingClass = "Lcom/ezviz/ezvizlog/EzvizLog;",
    parameters = listOf("[Ljava/lang/String;", "Lcom/ezviz/ezvizlog/LogType;"),
    returnType = "V",
)

val EzvizLogLogMapFingerprint = Fingerprint(
    name = "log",
    definingClass = "Lcom/ezviz/ezvizlog/EzvizLog;",
    parameters = listOf("Ljava/lang/String;", "Ljava/util/Map;", "Lcom/ezviz/ezvizlog/LogType;"),
    returnType = "V",
)

val EzvizLogGroupEventsFingerprint = Fingerprint(
    name = "group",
    definingClass = "Lcom/ezviz/ezvizlog/EzvizLog;",
    parameters = listOf("[Lcom/ezviz/ezvizlog/BaseEvent;"),
    returnType = "V",
)

val EzvizLogGroupJsonFingerprint = Fingerprint(
    name = "group",
    definingClass = "Lcom/ezviz/ezvizlog/EzvizLog;",
    parameters = listOf("[Ljava/lang/String;"),
    returnType = "V",
)

val EzvizAnalyticsExposureFingerprint = Fingerprint(
    name = "a",
    definingClass = "Lcom/ezvizdata/analytics/android/sdk/EzvizAnalyticsSDK;",
    parameters = listOf(
        "Landroid/view/View;",
        "Ljava/lang/String;",
        "Lcom/ezvizdata/analytics/android/sdk/core/business/exposure/SAExposureData;",
    ),
    returnType = "V",
)

val EzvizAnalyticsEventFingerprint = Fingerprint(
    name = "b",
    definingClass = "Lcom/ezvizdata/analytics/android/sdk/EzvizAnalyticsSDK;",
    parameters = listOf("Lorg/json/JSONObject;"),
    returnType = "V",
)

val EzvizDataInitFingerprint = Fingerprint(
    name = "t0",
    definingClass = "Lcom/ezvizdata/analytics/android/sdk/EzvizDataAPI;",
    parameters = listOf("Landroid/app/Activity;", "Lcom/ezvizdata/analytics/android/sdk/SAConfigOptions;"),
    returnType = "V",
)

val EzvizDataEnableFingerprint = Fingerprint(
    name = "q",
    definingClass = "Lcom/ezvizdata/analytics/android/sdk/EzvizDataAPI;",
    parameters = emptyList(),
    returnType = "V",
)

val EzvizMobileStatDeleteFingerprint = Fingerprint(
    name = "a",
    definingClass = "Lcom/videogo/stat/MobileStatManager;",
    parameters = emptyList(),
    returnType = "V",
)

val EzvizMobileStatSaveFingerprint = Fingerprint(
    name = "b",
    definingClass = "Lcom/videogo/stat/MobileStatManager;",
    parameters = emptyList(),
    returnType = "V",
)

val EzvizMobileStatCoreLogFingerprint = Fingerprint(
    name = "c",
    definingClass = "Lcom/videogo/stat/MobileStatManager;",
    parameters = listOf("Lcom/videogo/util/LocalInfo;"),
    returnType = "V",
)

val EzvizMobileStatUploadFingerprint = Fingerprint(
    name = "d",
    definingClass = "Lcom/videogo/stat/MobileStatManager;",
    parameters = emptyList(),
    returnType = "V",
)

val EzvizBatteryHasIgnoredFingerprint = Fingerprint(
    name = "hasIgnoredBatteryOptimization",
    definingClass = "Lcom/ezviz/util/BatteryOptimizationUtils;",
    parameters = listOf("Landroid/content/Context;"),
    returnType = "Z",
)

val EzvizBatteryIgnoreFingerprint = Fingerprint(
    name = "ignoreBatteryOptimization",
    definingClass = "Lcom/ezviz/util/BatteryOptimizationUtils;",
    parameters = listOf("Landroid/content/Context;"),
    returnType = "V",
)

val EzvizPushBatteryHasIgnoredFingerprint = Fingerprint(
    name = "hasIgnoredBatteryOptimization",
    definingClass = "Lcom/ezviz/push/BatteryOptimizationUtils;",
    parameters = listOf("Landroid/content/Context;"),
    returnType = "Z",
)

val EzvizPushBatteryIgnoreFingerprint = Fingerprint(
    name = "ignoreBatteryOptimization",
    definingClass = "Lcom/ezviz/push/BatteryOptimizationUtils;",
    parameters = listOf("Landroid/content/Context;"),
    returnType = "V",
)

val EzvizSetWaterMarkExFingerprint = Fingerprint(
    name = "setWaterMarkEx",
    definingClass = "Lcom/ez/player/EZMediaPlayer;",
    parameters = listOf("Lcom/ez/player/EZPlayerWaterMarkEx;"),
    returnType = "I",
)

val EzvizSetWaterMarkFontFingerprint = Fingerprint(
    name = "setWaterMarkFont",
    definingClass = "Lcom/ez/player/EZMediaPlayer;",
    parameters = listOf("Lcom/ez/player/EZPlayWaterMarkInfo;"),
    returnType = "I",
)

val EzvizWatermarkGrayFingerprint = Fingerprint(
    name = "getWatermarkGray",
    definingClass = "Lcom/ezviz/playerbus_ezviz/PlayerBusInfoEzviz;",
    parameters = emptyList(),
    returnType = "Z",
)
