package arpit.morphe.patches.mifitness.account

import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.util.returnEarly
import arpit.morphe.patches.mifitness.shared.Constants.COMPATIBILITY_MIFITNESS
import arpit.morphe.util.requireSideload

/**
 * Switches Mi Fitness from the system Xiaomi account service to its bundled app-local
 * Xiaomi account stack and login UI, restoring real account login on standard non-root
 * re-signed builds.
 *
 * Standard non-root re-signed sideload installs only (`requireSideload`): the patch is
 * unavailable for root mount installs. Evidence and flow analysis:
 * `analysis/mifitness/notes/nonroot-account-research.md` (Target 1); on-device
 * verification: `analysis/mifitness/notes/deploy.md` (§ "Local-account login
 * verification 2026-12-24").
 *
 * Why: on a standard non-root re-signed build the system account service refuses
 * service tokens (`ServiceTokenResult.ErrorCode.ERROR_APP_PERMISSION_FORBIDDEN`),
 * which leaves the profile nickname/avatar and all cloud data empty. The APK ships an
 * alternate, supported path: when `AccountManagerImpl.isLocal()Z` returns `true`,
 * `AccountManagerImpl.init` calls
 * `PassportSDK.init(context, SDKInitParams(false /* useSystem */, isPlayChannel))`,
 * `XiaomiAccountManager` selects `OwnAppXiaomiAccountManager`, and login runs through
 * the bundled `AccountLoginActivity` (Xiaomi ID/password, phone/OTP, SNS over HTTPS),
 * storing a real service token in the app-local `com.xiaomi.accounts` DB
 * (`files/xiaomi_account/0/accounts.db`). This is the app's normal mode on
 * non-Xiaomi/AOSP devices.
 *
 * Target (smali-verified, `classes9/com/xiaomi/fitness/account/manager/AccountManagerImpl.smali:421-458`):
 * `Lcom/xiaomi/fitness/account/manager/AccountManagerImpl;->isLocal()Z`
 * (`.method private final isLocal()Z`, `.registers 2`). Early-returning `true`
 * (`const/4 v0, 0x1; return v0`, register `v0` is free) fits the existing frame.
 * Call sites verified in the same smali file: line 351 (`doSystemAccount`), line 1152
 * (`init`), line 1352 (`login`).
 *
 * Verified on device (3.60.0i, standard non-root re-signed install): after signing in
 * once through the bundled login UI, the app obtains a new service token, restores the
 * profile nickname and avatar, and runs device/cloud sync normally with no crashes and
 * no system-account errors. Local band sync and health data keep working (they stay
 * local and do not depend on the account token). Signing in again once after patching
 * is required, because `isLogin()` becomes `false` until local login completes.
 *
 * The graceful fallback targets 2 and 3 (`TokenManagerImpl.getToken` ->
 * `returnEarly(null)` and `XMPassportInfo.build` -> `returnEarly(null)` from the same
 * research note) are NOT included here and must not be combined with this patch
 * unless guarded on `isUseLocal() == false`.
 */
@Suppress("unused")
val useLocalAccountPatch = bytecodePatch(
    name = "Use app-local Xiaomi account (non-root login)",
    description = "Switches the app from the system Xiaomi account service to its " +
        "bundled app-local Xiaomi account stack and login UI (Xiaomi ID/password, " +
        "phone/OTP, SNS over HTTPS), because standard non-root re-signed builds are " +
        "refused a system service token (ERROR_APP_PERMISSION_FORBIDDEN). Verified on " +
        "device (3.60.0i) to restore the login token, profile nickname/avatar and cloud " +
        "sync; requires signing in again once after patching. Local band sync and health " +
        "data keep working. For standard non-root re-signed installs only (unavailable " +
        "on root mount installs).",
    default = true,
) {
    compatibleWith(COMPATIBILITY_MIFITNESS)

    // Standard non-root re-signed sideload only; never offered for root mount installs.
    availability(requireSideload)

    execute {
        // `AccountManagerImpl.isLocal()Z` (`.registers 2`) normally returns false on a
        // Xiaomi/HyperOS device with a system Mi account app installed. Returning true
        // at entry selects `OwnAppXiaomiAccountManager` and the bundled login UI at the
        // init/login/doSystemAccount call sites.
        AccountManagerImplIsLocalFingerprint.method.returnEarly(true)
    }
}
