package app.laftel.patches.misc.codepush

import app.laftel.patches.shared.misc.extension.sharedExtensionPatch
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.patch

private const val EXTENSION_CLASS = "Lapp/laftel/extension/codepush/CodePushPin;"

/**
 * Internal patch: makes the app always run the embedded `assets/index.android.bundle`.
 *
 * Every Hermes bundle patch depends on this. Without it, a CodePush OTA bundle that the app
 * downloaded earlier (or downloads later) replaces the patched embedded bundle, and the bundle
 * patches silently stop working.
 *
 * 1. Host: the OTA bundle path passed to `getDefaultReactHost` is replaced with null, so
 *    `ExpoReactHostDelegate.getJsBundleLoader()` falls back to the asset loader. In 3.124.0 no
 *    `ReactNativeHostHandler` overrides `getJSBundleFile` (only the interface default, which
 *    returns null), so nothing else can supply a file path.
 * 2. Module: `downloadBundle` / `applyBundle` reject with the module's own error codes, so no new
 *    OTA is fetched or applied and the JS update flow cannot loop through `restartApp`.
 */
internal val codePushPinPatch = patch {
    dependsOn(sharedExtensionPatch)

    execute {
        // Static method: p0 = Context, p1 = List, p2 = main module path, p3 = asset path, p4 = file path.
        GetDefaultReactHostFingerprint.method.addInstructions(
            0,
            """
                invoke-static/range { p4 .. p4 }, $EXTENSION_CLASS->overrideBundleFilePath(Ljava/lang/String;)Ljava/lang/String;
                move-result-object p4
            """,
        )

        // Instance methods: p0 = this, p1, p2, p3 = Promise.
        CodePushDownloadBundleFingerprint.method.addInstructions(
            0,
            """
                const-string t0, "DOWNLOAD_ERROR"
                const-string t1, "CodePush updates are disabled by patch"
                invoke-interface { p3, t0, t1 }, Lcom/facebook/react/bridge/Promise;->reject(Ljava/lang/String;Ljava/lang/String;)V
                return-void
            """,
        )
        CodePushApplyBundleFingerprint.method.addInstructions(
            0,
            """
                const-string t0, "APPLY_ERROR"
                const-string t1, "CodePush updates are disabled by patch"
                invoke-interface { p3, t0, t1 }, Lcom/facebook/react/bridge/Promise;->reject(Ljava/lang/String;Ljava/lang/String;)V
                return-void
            """,
        )
    }
}
