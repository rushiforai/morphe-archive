package app.template.patches.mlbb.analytics

import app.morphe.patcher.Fingerprint

/*
 * Telemetry, attribution and crash-reporting entry points in the game's
 * Unity plugin, plus the reporting helpers it drives.
 */
object FireBaseLogEventFingerprint : Fingerprint(
    definingClass = "Lcom/moba/unityplugin/FireBase;",
    name = "LogEvent",
    returnType = "V",
    parameters = listOf("Ljava/lang/String;", "Ljava/lang/String;"),
)

object FireBaseGetAppInstanceIdFingerprint : Fingerprint(
    definingClass = "Lcom/moba/unityplugin/FireBase;",
    name = "GetAppInstanceId",
    returnType = "V",
    parameters = listOf("Landroid/content/Context;", "Ljava/lang/String;"),
)

object FireBaseInitFingerprint : Fingerprint(
    definingClass = "Lcom/moba/unityplugin/FireBase;",
    name = "FireBaseInit",
    returnType = "V",
    parameters = listOf("Landroid/content/Context;"),
)

object FireBaseSetCollectionEnabledFingerprint : Fingerprint(
    definingClass = "Lcom/moba/unityplugin/FireBase;",
    name = "SetCollectionEnabled",
    returnType = "V",
    parameters = listOf("Z"),
)

object FabricCustomEventFingerprint : Fingerprint(
    definingClass = "Lcom/moba/unityplugin/FabricManager;",
    name = "CustomEvent",
    returnType = "V",
    parameters = listOf("Ljava/lang/String;", "Ljava/util/HashMap;"),
)

object FabricInitFingerprint : Fingerprint(
    definingClass = "Lcom/moba/unityplugin/FabricManager;",
    name = "Init",
    returnType = "V",
    parameters = listOf("Landroid/content/Context;"),
)

object FabricOnLowMemoryFingerprint : Fingerprint(
    definingClass = "Lcom/moba/unityplugin/FabricManager;",
    name = "OnLowMemory",
    returnType = "V",
    parameters = listOf("Landroid/content/Context;", "Ljava/lang/String;"),
)

object FabricSetUserEmailFingerprint : Fingerprint(
    definingClass = "Lcom/moba/unityplugin/FabricManager;",
    name = "SetUserEmail",
    returnType = "V",
    parameters = listOf("Ljava/lang/String;"),
)

object FabricSetUserIdentifierFingerprint : Fingerprint(
    definingClass = "Lcom/moba/unityplugin/FabricManager;",
    name = "SetUserIdentifier",
    returnType = "V",
    parameters = listOf("Ljava/lang/String;"),
)

object FabricSetUserNameFingerprint : Fingerprint(
    definingClass = "Lcom/moba/unityplugin/FabricManager;",
    name = "SetUserName",
    returnType = "V",
    parameters = listOf("Ljava/lang/String;"),
)

object FabricUseCrashlyticsFingerprint : Fingerprint(
    definingClass = "Lcom/moba/unityplugin/FabricManager;",
    name = "useCrashlytics",
    returnType = "Z",
    parameters = emptyList(),
)

object FabricGetUncaughtExceptionFingerprint : Fingerprint(
    definingClass = "Lcom/moba/unityplugin/FabricManager;",
    name = "GetUncaughtException",
    returnType = "Ljava/lang/String;",
    parameters = listOf("Z"),
)

object CrashSdkManagerInitFingerprint : Fingerprint(
    definingClass = "Lcom/moba/unityplugin/CrashSDKManager;",
    name = "init",
    returnType = "V",
    parameters = listOf(
        "Landroid/app/Application;",
        "Ljava/lang/String;",
        "Z",
        "Ljava/lang/String;",
        "Ljava/lang/String;",
    ),
)

object AnalyticsSdkOnCreateFingerprint : Fingerprint(
    definingClass = "Lcom/moba/unityplugin/AnalyticsSDK;",
    name = "onMainActivityCreate",
    returnType = "V",
    parameters = listOf("Landroid/app/Activity;", "Landroid/content/Intent;"),
)

object AnalyticsSdkOnNewIntentFingerprint : Fingerprint(
    definingClass = "Lcom/moba/unityplugin/AnalyticsSDK;",
    name = "onMainActivityNewIntent",
    returnType = "V",
    parameters = listOf("Landroid/app/Activity;", "Landroid/content/Intent;"),
)

object AnalyticsSdkLogNotificationOpenFingerprint : Fingerprint(
    definingClass = "Lcom/moba/unityplugin/AnalyticsSDK;",
    name = "logNotificationOpen",
    returnType = "V",
    parameters = emptyList(),
)

object SdkCommonReportSendReportFingerprint : Fingerprint(
    definingClass = "Lcom/moba/unityplugin/SDKCommonReport;",
    name = "SendReport",
    returnType = "V",
    parameters = listOf("Ljava/lang/String;", "Ljava/lang/String;", "Ljava/lang/String;"),
)

object SdkCommonReportSendColdStartFingerprint : Fingerprint(
    definingClass = "Lcom/moba/unityplugin/SDKCommonReport;",
    name = "SendColdStartReport",
    returnType = "V",
    parameters = listOf(
        "Landroid/app/Activity;",
        "Ljava/lang/String;",
        "Ljava/lang/String;",
        "I",
        "Ljava/lang/String;",
        "Ljava/lang/String;",
        "Ljava/lang/String;",
        "Ljava/lang/String;",
        "Ljava/lang/String;",
        "J",
        "J",
    ),
)

object SdkReportManagerColdStartLongFingerprint : Fingerprint(
    definingClass = "Lcom/moba/unityplugin/SDKReportManager;",
    name = "reportColdStartApp",
    returnType = "V",
    parameters = listOf(
        "Landroid/app/Activity;",
        "Ljava/lang/String;",
        "I",
        "Ljava/lang/String;",
        "Ljava/lang/String;",
        "Ljava/lang/String;",
        "Ljava/lang/String;",
        "Ljava/lang/String;",
        "J",
        "J",
    ),
)

object SdkReportManagerColdStartShortFingerprint : Fingerprint(
    definingClass = "Lcom/moba/unityplugin/SDKReportManager;",
    name = "reportColdStartApp",
    returnType = "V",
    parameters = listOf(
        "Landroid/app/Activity;",
        "Ljava/lang/String;",
        "Ljava/lang/String;",
        "Ljava/lang/String;",
        "Ljava/lang/String;",
        "Ljava/lang/String;",
    ),
)

object SdkReportManagerColdStartVerifyFingerprint : Fingerprint(
    definingClass = "Lcom/moba/unityplugin/SDKReportManager;",
    name = "reportColdStartAppVerify",
    returnType = "V",
    parameters = listOf(
        "Landroid/app/Activity;",
        "Ljava/lang/String;",
        "Ljava/lang/String;",
        "Ljava/lang/String;",
        "Ljava/lang/String;",
        "J",
        "J",
    ),
)

object SdkReportManagerDeeplinkShortFingerprint : Fingerprint(
    definingClass = "Lcom/moba/unityplugin/SDKReportManager;",
    name = "reportDeeplinkStep",
    returnType = "V",
    parameters = listOf("Landroid/app/Activity;", "I", "Ljava/lang/String;"),
)

object SdkReportManagerDeeplinkLongFingerprint : Fingerprint(
    definingClass = "Lcom/moba/unityplugin/SDKReportManager;",
    name = "reportDeeplinkStep",
    returnType = "V",
    parameters = listOf(
        "Landroid/app/Activity;",
        "I",
        "Ljava/lang/String;",
        "Ljava/lang/String;",
        "Ljava/lang/String;",
        "Ljava/lang/String;",
    ),
)

object SdkReportManagerReportExtractFingerprint : Fingerprint(
    definingClass = "Lcom/moba/unityplugin/SDKReportManager;",
    name = "reportExtract",
    returnType = "V",
    parameters = listOf(
        "Landroid/app/Activity;",
        "Ljava/lang/String;",
        "J",
        "Ljava/lang/String;",
        "I",
        "I",
        "I",
        "Ljava/lang/String;",
    ),
)

object SdkReportManagerReportFcmPushFingerprint : Fingerprint(
    definingClass = "Lcom/moba/unityplugin/SDKReportManager;",
    name = "reportFCMPush",
    returnType = "V",
    parameters = listOf("Landroid/content/Context;", "Ljava/util/Map;"),
)

object JavaExceptionReportInitFingerprint : Fingerprint(
    definingClass = "Lcom/moba/unityplugin/JavaExceptionReport;",
    name = "Init",
    returnType = "V",
    parameters = listOf("Ljava/lang/String;", "Ljava/lang/String;"),
)

object JavaExceptionReportReportFingerprint : Fingerprint(
    definingClass = "Lcom/moba/unityplugin/JavaExceptionReport;",
    name = "Report",
    returnType = "V",
    parameters = listOf("Ljava/lang/String;", "Ljava/lang/String;", "Ljava/lang/String;"),
)

object ClientLoginDataReportMainStepFingerprint : Fingerprint(
    definingClass = "Lcom/moba/unityplugin/report/client_loginv2_data;",
    name = "ReportMainStep",
    returnType = "V",
    parameters = listOf(
        "Landroid/app/Activity;",
        "Lcom/moba/unityplugin/report/client_loginv2_data\$mainstep;",
    ),
)

object ClientLoginDataReportMiniStepFingerprint : Fingerprint(
    definingClass = "Lcom/moba/unityplugin/report/client_loginv2_data;",
    name = "ReportMiniStep",
    returnType = "V",
    parameters = listOf(
        "Landroid/app/Activity;",
        "Lcom/moba/unityplugin/report/client_loginv2_data\$mainstep;",
        "Lcom/moba/unityplugin/report/client_loginv2_data\$ministep;",
    ),
)

object AdjustHelperAppWillOpenUrlFingerprint : Fingerprint(
    definingClass = "Lcom/moba/unityplugin/AdjustHelper;",
    name = "AppWillOpenUrl",
    returnType = "V",
    parameters = emptyList(),
)
