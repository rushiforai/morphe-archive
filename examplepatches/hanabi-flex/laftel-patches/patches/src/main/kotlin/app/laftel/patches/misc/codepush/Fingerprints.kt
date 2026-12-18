package app.laftel.patches.misc.codepush

import app.morphe.patcher.Fingerprint

/**
 * `expo.modules.ExpoReactHostFactory.getDefaultReactHost(...)`: creates the React host.
 * The fifth argument (p4) is the JS bundle file path; the app passes its downloaded
 * CodePush bundle (`files/bundle/assets/index.android.bundle`) here when one exists.
 * Expo framework class, public API: name is kept by R8.
 */
internal object GetDefaultReactHostFingerprint : Fingerprint(
    definingClass = "Lexpo/modules/ExpoReactHostFactory;",
    name = "getDefaultReactHost",
    returnType = "Lcom/facebook/react/ReactHost;",
    parameters = listOf(
        "Landroid/content/Context;",
        "Ljava/util/List;",
        "Ljava/lang/String;",
        "Ljava/lang/String;",
        "Ljava/lang/String;",
        "Lcom/facebook/react/runtime/JSRuntimeFactory;",
        "Z",
        "Lcom/facebook/react/runtime/BindingsInstaller;",
    ),
)

/** First-party CodePush native module (JS name `LaftelCodePush`): downloads an OTA bundle. */
internal object CodePushDownloadBundleFingerprint : Fingerprint(
    definingClass = "Lcom/laftelteam/codepush/CodePushModule;",
    name = "downloadBundle",
    returnType = "V",
    parameters = listOf("Ljava/lang/String;", "Ljava/lang/String;", "Lcom/facebook/react/bridge/Promise;"),
)

/** First-party CodePush native module: unpacks a downloaded OTA bundle for the next start. */
internal object CodePushApplyBundleFingerprint : Fingerprint(
    definingClass = "Lcom/laftelteam/codepush/CodePushModule;",
    name = "applyBundle",
    returnType = "V",
    parameters = listOf("Ljava/lang/String;", "Ljava/lang/Boolean;", "Lcom/facebook/react/bridge/Promise;"),
)
