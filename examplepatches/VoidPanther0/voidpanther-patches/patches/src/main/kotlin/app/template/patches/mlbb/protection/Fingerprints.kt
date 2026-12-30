package app.template.patches.mlbb.protection

import app.morphe.patcher.Fingerprint

/*
 * Anti-tamper, crash-handler and observer surfaces in com.moba.unityplugin.
 */
object DynamicSOLoaderVerifyFingerprint : Fingerprint(
    definingClass = "Lcom/moba/unityplugin/DynamicSOLoader;",
    name = "verifyDynamicLibrary",
    returnType = "Lcom/moba/unityplugin/DynamicSOLoader\$VerifyResult;",
    parameters = listOf("Ljava/lang/String;"),
)

object DynamicSOLoaderVerifyMd5Fingerprint : Fingerprint(
    definingClass = "Lcom/moba/unityplugin/DynamicSOLoader;",
    name = "verifyDynamicLibraryMD5",
    returnType = "Lcom/moba/unityplugin/DynamicSOLoader\$VerifyResult;",
    parameters = listOf("Ljava/lang/String;", "Ljava/lang/String;"),
)

object NativeLoginGetVerifyResultFingerprint : Fingerprint(
    definingClass = "Lcom/moba/unityplugin/NativeLogin;",
    name = "getVerifyResult",
    returnType = "Lcom/moba/unityplugin/DynamicSOLoader\$VerifyResult;",
    parameters = emptyList(),
)

object ExceptionHandlerInstallFingerprint : Fingerprint(
    definingClass = "Lcom/moba/unityplugin/ExceptionHandler;",
    name = "install",
    returnType = "V",
    parameters = listOf("Landroid/content/Context;"),
)

object ExceptionHandlerCheckHistoryFingerprint : Fingerprint(
    definingClass = "Lcom/moba/unityplugin/ExceptionHandler;",
    name = "checkHistoryException",
    returnType = "V",
    parameters = emptyList(),
)

object ExceptionHandlerManagerInstallFingerprint : Fingerprint(
    definingClass = "Lcom/moba/unityplugin/ExceptionHandlerManager;",
    name = "Install",
    returnType = "V",
    parameters = listOf("Landroid/content/Context;"),
)

object ExceptionHandlerManagerCheckHistoryFingerprint : Fingerprint(
    definingClass = "Lcom/moba/unityplugin/ExceptionHandlerManager;",
    name = "CheckHistoryException",
    returnType = "V",
    parameters = emptyList(),
)

object AnrHandlerInstallFingerprint : Fingerprint(
    definingClass = "Lcom/moba/unityplugin/ANRHandler;",
    name = "install",
    returnType = "V",
    parameters = listOf("Landroid/content/Context;"),
)

object MobaFileObserverAddSimpleFingerprint : Fingerprint(
    definingClass = "Lcom/moba/unityplugin/MobaFileObserver;",
    name = "Add",
    returnType = "V",
    parameters = listOf("Ljava/lang/String;", "Ljava/lang/String;"),
)

object MobaFileObserverAddWithMaskFingerprint : Fingerprint(
    definingClass = "Lcom/moba/unityplugin/MobaFileObserver;",
    name = "Add",
    returnType = "V",
    parameters = listOf("Ljava/lang/String;", "Ljava/lang/String;", "I"),
)

object MobaFileObserverOnEventFingerprint : Fingerprint(
    definingClass = "Lcom/moba/unityplugin/MobaFileObserver;",
    name = "onEvent",
    returnType = "V",
    parameters = listOf("I", "Ljava/lang/String;"),
)

object ScreenshotListenerStartListenFingerprint : Fingerprint(
    definingClass = "Lcom/moba/unityplugin/ScreenshotListener;",
    name = "startListen",
    returnType = "V",
    parameters = listOf(
        "Landroid/content/Context;",
        "Lcom/moba/unityplugin/ScreenshotListener\$MediaContentChangedCallback;",
        "Lcom/moba/unityplugin/ScreenshotListener\$ScreenshotCallback;",
    ),
)
