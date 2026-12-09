package app.funprint.patches.integrity

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.methodCall

internal object AttachBaseContextFingerprint : Fingerprint(
    definingClass = "Lio/dcloud/application/DCloudApplication;",
    name = "attachBaseContext",
    parameters = listOf("Landroid/content/Context;"),
)

internal object SignatureSha1Fingerprint : Fingerprint(
    definingClass = "Lio/dcloud/common/util/LoadAppUtils;",
    name = "getAppSignatureSHA1",
    returnType = "Ljava/lang/String;",
    parameters = listOf("Landroid/content/Context;"),
)

/** Decrypts the embedded appkey list and compares it to this install. Obfuscated class, stable string. */
internal object AppKeysFingerprint : Fingerprint(
    returnType = "Z",
    parameters = listOf("Landroid/content/Context;", "Ljava/lang/String;"),
    strings = listOf("appkeys"),
)

/** Manifest check that sets app status 4 and aborts startup when the appkey does not match. */
internal object AppKeyGateFingerprint : Fingerprint(
    returnType = "Z",
    parameters = listOf("Ljava/io/InputStream;", "Ljava/lang/String;", "Lorg/json/JSONObject;"),
    strings = listOf("wap2app", "adid"),
)

internal object AppKeyDialogFingerprint : Fingerprint(
    definingClass = "Lio/dcloud/common/util/ErrorDialogUtil;",
    name = "checkAppKeyErrorTips",
    returnType = "V",
    parameters = listOf("Landroid/app/Activity;"),
)

internal object ReportJsExceptionFingerprint : Fingerprint(
    definingClass = "Lcom/taobao/weex/bridge/WXBridgeManager;",
    name = "reportJSException",
    returnType = "V",
    parameters = listOf("Ljava/lang/String;", "Ljava/lang/String;", "Ljava/lang/String;"),
)

internal object ReloadPageFingerprint : Fingerprint(
    definingClass = "Lcom/taobao/weex/WXSDKInstance;",
    name = "reloadPage",
    returnType = "V",
    parameters = listOf("Z"),
)

internal object ReloadPageActionFingerprint : Fingerprint(
    definingClass = "Lcom/taobao/weex/ui/action/ActionReloadPage;",
    name = "executeAction",
    returnType = "V",
)

/** Startup method that shows the appkey dialog and then returns, which leaves the splash up. */
internal object AppKeyAbortFingerprint : Fingerprint(
    returnType = "V",
    filters = listOf(
        methodCall(
            definingClass = "Lio/dcloud/common/util/ErrorDialogUtil;",
            name = "checkAppKeyErrorTips",
        ),
    ),
)
