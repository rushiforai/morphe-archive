package arpit.morphe.patches.mifitness.connection

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.methodCall
import app.morphe.patcher.string
import com.android.tools.smali.dexlib2.AccessFlags

/**
 * Matches `Lcom/xiaomi/wearable/core/CoreExtKt;->useRemoteService()Z`
 * (`classes11/com/xiaomi/wearable/core/CoreExtKt.smali`, smali line 1571).
 *
 * This helper decides whether the wearable-core client binds the external Xiaomi
 * "Lyra" system service (`com.xiaomi.mi_connect_service`) or falls back to the local
 * `IMiWearCoreImpl` bundled in the APK. Its only two call sites are the role-3
 * (`ROLE_TYPE_CLIENT`, `MiWearCoreClient.smali:3771`) and role-1 (`ROLE_TYPE_MIX`,
 * `MiWearCoreClient.smali:3837`) branches of `MiWearCoreClient.init(...)`.
 *
 * On the re-signed patched build, binding the remote system app fails its signature
 * whitelist (`PermissionChecker.checkCert("com.xiaomi.wearable")` throws
 * `SecurityException: ---------`), so `MiWearCoreClient.addDeviceInfo` never populates
 * `coreServiceMap` and the Device tab Connect button becomes a silent no-op
 * (`connect() called with: did = ..., coreService = null`). Forcing this method to
 * return `false` makes `MiWearCoreClient.init` take `runningAsIndependent(...)` and use
 * the bundled local core, which performs no caller-certificate check.
 *
 * Verified against smali: `.method public static final useRemoteService()Z`,
 * `.registers 6`, parameters empty. Ordered filter anchors:
 * `invoke-static {}, Lcom/xiaomi/wearable/core/CoreExtKt;->getRemoteServiceSupport()Z`
 * at line 1574, `...->isLyraEnabled()Z` at line 1578,
 * `...->getHasLyraPermission()Z` at line 1582, then
 * `const-string v5, "useLyra() called supportLyra:"` at line 1594. The original body
 * returns `true` at lines 1626-1628 (`const/4 v0, 0x1` / `return v0`) when all three
 * flags are set, otherwise `false` at lines 1631-1633.
 */
object MiWearCoreUseRemoteServiceFingerprint : Fingerprint(
    definingClass = "Lcom/xiaomi/wearable/core/CoreExtKt;",
    name = "useRemoteService",
    returnType = "Z",
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.STATIC, AccessFlags.FINAL),
    parameters = emptyList(),
    filters = listOf(
        methodCall(
            definingClass = "Lcom/xiaomi/wearable/core/CoreExtKt;",
            name = "getRemoteServiceSupport",
            returnType = "Z",
        ),
        methodCall(
            definingClass = "Lcom/xiaomi/wearable/core/CoreExtKt;",
            name = "isLyraEnabled",
            returnType = "Z",
        ),
        methodCall(
            definingClass = "Lcom/xiaomi/wearable/core/CoreExtKt;",
            name = "getHasLyraPermission",
            returnType = "Z",
        ),
        string("useLyra() called supportLyra:"),
    ),
)
