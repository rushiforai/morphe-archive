package arpit.morphe.patches.mifitness.account

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.methodCall
import com.android.tools.smali.dexlib2.AccessFlags

/**
 * Matches `AccountManagerImpl.isLocal()Z`
 * (`Lcom/xiaomi/fitness/account/manager/AccountManagerImpl;`, `classes9`,
 * smali lines 421-458).
 *
 * `isLocal()` is the single gate deciding whether the app binds the system Xiaomi
 * account service (`VisibleSystemXiaomiAccountManager`) or its bundled app-local
 * account stack (`OwnAppXiaomiAccountManager` + `OwnAppXiaomiAccountAuthenticatorService`
 * + bundled `AccountLoginActivity`). The app package is not obfuscated, so the class and
 * method names are real. The method has three verified call sites, all in the same
 * smali file: line 351 (`doSystemAccount`), line 1152 (`init`, adapter selection via
 * `PassportSDK.init` `SDKInitParams.<init>(ZZ)` / `XiaomiAccountManager.setup`) and
 * line 1352 (`login`, choosing `localLogin()` vs the system account flow).
 *
 * Verified smali body (`.method private final isLocal()Z`, `.registers 2`):
 * `invoke-virtual {p0}, ...->isStaging()Z` (line 424),
 * `if-nez`, then `invoke-static {}, Lu7n;->b()Z` (line 430, obfuscated class name —
 * intentionally NOT used as a filter anchor), `if-eqz`, then
 * `invoke-static {}, Lcom/xiaomi/fitness/common/extensions/ApplicationExtKt;->getApplication()Landroid/app/Application;`
 * (line 436), then
 * `invoke-static {v0}, Lcom/xiaomi/passport/accountmanager/XiaomiAccountManager;->isSystemAccountInstalled(Landroid/content/Context;)Z`
 * (line 440). The method returns `0` when staging is false, the Xiaomi/HyperOS device
 * check is true and a system Mi account app is installed (lines 449-451), otherwise
 * `1` (lines 455-457).
 *
 * Filter order matches the bytecode order exactly: `isStaging()` -> `getApplication()`
 * -> `XiaomiAccountManager.isSystemAccountInstalled(Context)`. All anchors are
 * non-obfuscated app/SDK classes with stable descriptors; no obfuscated identifiers
 * are used.
 */
object AccountManagerImplIsLocalFingerprint : Fingerprint(
    definingClass = "Lcom/xiaomi/fitness/account/manager/AccountManagerImpl;",
    name = "isLocal",
    returnType = "Z",
    // Exact smali declaration: `.method private final isLocal()Z`.
    accessFlags = listOf(AccessFlags.PRIVATE, AccessFlags.FINAL),
    parameters = emptyList(),
    filters = listOf(
        methodCall(
            definingClass = "Lcom/xiaomi/fitness/account/manager/AccountManagerImpl;",
            name = "isStaging",
            returnType = "Z",
        ),
        // The original next call is `invoke-static {}, Lu7n;->b()Z` (obfuscated class
        // name, changes every release) — deliberately omitted from the anchors.
        methodCall(
            definingClass = "Lcom/xiaomi/fitness/common/extensions/ApplicationExtKt;",
            name = "getApplication",
            returnType = "Landroid/app/Application;",
        ),
        methodCall(
            definingClass = "Lcom/xiaomi/passport/accountmanager/XiaomiAccountManager;",
            name = "isSystemAccountInstalled",
            returnType = "Z",
        ),
    ),
)
