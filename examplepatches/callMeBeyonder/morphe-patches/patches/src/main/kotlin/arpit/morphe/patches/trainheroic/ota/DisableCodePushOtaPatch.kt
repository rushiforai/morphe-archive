package arpit.morphe.patches.trainheroic.ota

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.bytecodePatch
import arpit.morphe.patches.trainheroic.shared.Constants.COMPATIBILITY_TRAINHEROIC

/** Error passed back to the JS CodePush sync when it asks for a bundle download. */
private const val REJECT_CODE = "code-push-disabled"

/**
 * Path the app uses for the embedded JS bundle when no CodePush package is installed
 * (`a.n("index.android.bundle")` returns `"assets://" + name`).
 */
private const val EMBEDDED_BUNDLE_URI = "assets://index.android.bundle"

/**
 * Stops the Revopush/CodePush OTA client from replacing the embedded JavaScript bundle.
 *
 * TrainHeroic 9.9.0 wraps `App` in the CodePush HOC with `checkFrequency: ON_APP_START`
 * and `installMode: IMMEDIATE`, against `https://api.revopush.org` with deployment key
 * `htk59RqDsKB_u7IlNeSCXQ6Rm9wF4yWBT1cCMl` (strings `CodePushDeploymentKey` /
 * `CodePushServerUrl`). `MainApplication` initialises CodePush
 * (`com.microsoft.codepush.react.a.k(String, Context, boolean)` at
 * `classes/com/TrainHeroic/TrainHeroic/MainApplication.smali:573`) and passes
 * `a.l()` (R8-renamed `CodePush.getJSBundleFile()`) as the React host's
 * `jsBundleFilePath` (`MainApplication.smali:244`). A downloaded production bundle
 * would therefore replace the patched `assets/index.android.bundle` on the next
 * launch/restart and silently undo any bundle patch.
 *
 * Two layers are patched in `classes2.dex`:
 *
 * 1. **Reject downloads.** `CodePushNativeModule.downloadUpdate(ReadableMap, Z, Promise)V`
 *    is the `@ReactMethod` the JS `sync` flow calls when the server advertises an
 *    update; it runs the `CodePushNativeModule$b` task through
 *    `AsyncTaskInstrumentation.executeOnExecutor`, and is the only path that writes a
 *    new bundle to disk (`mUpdateManager`). The patch prepends a `Promise.reject` and
 *    returns before the task is created, so no package can ever be written. The JS
 *    sync catches the rejection; an advertised update may still open the optional
 *    update dialog, but choosing Install rejects silently and nothing is installed.
 *
 * 2. **Pin the bundle path.** `a.l()Ljava/lang/String;` (called from `MainApplication`)
 *    is rewritten to return `"assets://index.android.bundle"` directly, and
 *    `a.n(String)Ljava/lang/String;` — the resolver it delegates to via `a.m(String)`
 *    and that `CodePushNativeModule.loadBundle()` also calls — is rewritten to return
 *    the same embedded-asset URI. Even if a package exists on disk from an earlier
 *    run, the React host still loads the embedded (patched) bundle.
 *
 * Neither fingerprint uses an R8-obfuscated class/method name: `downloadUpdate` is
 * pinned by its exact React Native bridge descriptor plus the New Relic
 * instrumentation call, and the two path getters by their exact signatures and the
 * string literals they contain. The URL/bundle never leaves the device; only the
 * optional-update dialog (if the server advertises a release) can still appear.
 */
@Suppress("unused")
internal val disableCodePushOtaPatch = bytecodePatch(
    name = "Disable CodePush OTA updates",
    description = "Stops the Revopush CodePush client from downloading or activating an " +
        "OTA JavaScript bundle, and pins the React host to the embedded " +
        "assets/index.android.bundle. Required by bundle patches so an OTA update " +
        "cannot replace the patched JavaScript.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_TRAINHEROIC)

    execute {
        // 1. CodePushNativeModule.downloadUpdate(ReadableMap, boolean, Promise)V:
        //    `.registers 5` -> v0 is the single local register, and the four parameter
        //    registers are p0=v1 (this), p1=v2 (ReadableMap), p2=v3 (boolean),
        //    p3=v4 (Promise). The reject(String) call needs the receiver plus the message
        //    argument, so pass {p3, v0}.
        CodePushDownloadUpdateFingerprint.method.apply {
            val registerCount = implementation?.registerCount ?: 0
            check(registerCount >= 5) {
                "CodePushNativeModule.downloadUpdate has $registerCount register(s); the " +
                    "patch expects at least 5 (v0 local + p0..p3 parameters, " +
                    "version-pinned 9.9.0 patch)."
            }

            addInstructions(
                0,
                """
                    const-string v0, "$REJECT_CODE"
                    invoke-interface {p3, v0}, Lcom/facebook/react/bridge/Promise;->reject(Ljava/lang/String;)V
                    return-void
                """.trimIndent(),
            )
        }

        // 2. CodePush.getJSBundleFile(): `public static ()Ljava/lang/String;`, `.registers 1`.
        CodePushGetJSBundleFileFingerprint.method.apply {
            val registerCount = implementation?.registerCount ?: 0
            check(registerCount >= 1) {
                "CodePush.getJSBundleFile has $registerCount register(s); the patch needs " +
                    "a register to hold the embedded bundle URI (version-pinned 9.9.0 patch)."
            }

            addInstructions(
                0,
                """
                    const-string v0, "$EMBEDDED_BUNDLE_URI"
                    return-object v0
                """.trimIndent(),
            )
        }

        // 3. Bundle-path resolver `a.n(String)`: `public (String)String`, `.registers 7`
        //    (p0 = this, p1 = bundle name, v0..v4 locals).
        CodePushResolveBundlePathFingerprint.method.apply {
            val registerCount = implementation?.registerCount ?: 0
            check(registerCount >= 3) {
                "CodePush bundle-path resolver has $registerCount register(s); the patch " +
                    "needs a local register besides p0/p1 (version-pinned 9.9.0 patch)."
            }

            addInstructions(
                0,
                """
                    const-string v0, "$EMBEDDED_BUNDLE_URI"
                    return-object v0
                """.trimIndent(),
            )
        }
    }
}
