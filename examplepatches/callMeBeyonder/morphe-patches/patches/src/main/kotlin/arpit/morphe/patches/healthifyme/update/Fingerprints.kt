package arpit.morphe.patches.healthifyme.update

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.methodCall
import app.morphe.patcher.string
import com.android.tools.smali.dexlib2.AccessFlags

/**
 * Matches `LocalUtils.shouldForceUpdateApp()Z`
 * (`Lcom/healthifyme/basic/utils/LocalUtils;`, line 2060 in both v31.5 and v31.6).
 *
 * A pure local SharedPreferences read of the server-written `"updt_app"` key. Its only
 * call site is `AppRedirectionHelper`, which uses `true` to launch
 * `ForceUpdateApkActivity` instead of the normal landing flow. Patching the getter
 * covers every writer (`ForceAppUpdateHandler` FCM handler, `HealthifymeUtils` version
 * check, `AppMigrationHelper` reset) because they only change the stored preference.
 *
 * Anchors (verified in `smali-31.6/classes5/.../LocalUtils.smali` and
 * `smali/classes5/.../LocalUtils.smali`):
 * - class name `LocalUtils` and method name `shouldForceUpdateApp` — both kept by R8 in
 *   this build;
 * - `.registers 4`, `public final`, `Z` return, no parameters;
 * - `const-string "updt_app"` followed by
 *   `Landroid/content/SharedPreferences;->getBoolean(Ljava/lang/String;Z)Z`.
 */
object LocalUtilsShouldForceUpdateAppFingerprint : Fingerprint(
    name = "shouldForceUpdateApp",
    definingClass = "Lcom/healthifyme/basic/utils/LocalUtils;",
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.FINAL),
    returnType = "Z",
    parameters = emptyList(),
    filters = listOf(
        // SharedPreferences key written by the update handlers.
        string("updt_app"),
        methodCall(
            definingClass = "Landroid/content/SharedPreferences;",
            name = "getBoolean",
            returnType = "Z",
        ),
    ),
    custom = { method, _ -> method.implementation?.registerCount == 4 },
)

/**
 * Matches `LocalUtils.canRequestUpdate()Z`
 * (`Lcom/healthifyme/basic/utils/LocalUtils;`, line 576 in both v31.5 and v31.6).
 *
 * The soft update prompt gate: reads the `"update_last_requested"` timestamp, combines
 * it with `getUpdateRequestFrequency()`, and returns whether the Play Core in-app update
 * prompt may be shown. The only invoke is in the in-app update helper
 * (`ku0/s` in 31.6, `su0/s` in 31.5) through the `ku0/i` / `su0/i` interface; the
 * interface declaration and this implementation make up the three references tracked
 * by the hunt.
 *
 * Anchors (verified in both versions):
 * - class name `LocalUtils` and method name `canRequestUpdate` — both kept by R8;
 * - `.registers 6`, `public`, `Z` return, no parameters;
 * - `const-string "update_last_requested"`,
 *   `SharedPreferences.getLong(Ljava/lang/String;J)J`, then `this.getUpdateRequestFrequency()I`.
 */
object LocalUtilsCanRequestUpdateFingerprint : Fingerprint(
    name = "canRequestUpdate",
    definingClass = "Lcom/healthifyme/basic/utils/LocalUtils;",
    accessFlags = listOf(AccessFlags.PUBLIC),
    returnType = "Z",
    parameters = emptyList(),
    filters = listOf(
        // SharedPreferences key holding the last prompt timestamp.
        string("update_last_requested"),
        methodCall(
            definingClass = "Landroid/content/SharedPreferences;",
            name = "getLong",
            returnType = "J",
        ),
        methodCall(
            definingClass = "this",
            name = "getUpdateRequestFrequency",
            parameters = emptyList(),
            returnType = "I",
        ),
    ),
    custom = { method, _ -> method.implementation?.registerCount == 6 },
)
