/*
 * Copyright 2026 hxreborn
 * https://github.com/hxreborn/morphe-patches
 *
 * Ported from the 1Weather patches in hxreborn/morphe-patches (GPL-3.0-only),
 * re-resolved for 13.2.0.
 */

package dev.hyzor.patches.oneweather.premium

import app.morphe.patcher.Fingerprint
import com.android.tools.smali.dexlib2.AccessFlags
import dev.hyzor.patches.oneweather.shared.Constants.COMMON_PREF_MANAGER
import dev.hyzor.patches.oneweather.shared.Constants.LIFETIME_PLAN

/**
 * `CommonPrefManager.isPremiumUser` flag getter (13.2.0: the obfuscated `H2`).
 *
 * The method reads the persisted `"isPremiumUser"` preference and falls back to a second
 * remote check when it is unset; it is the root entitlement check. 13.2.0's R8 pass renamed
 * every `CommonPrefManager` getter to a one-letter id, so the fingerprint matches by the
 * `"isPremiumUser"` literal the method loads — 13.2.0 has exactly one `()Z` method on the
 * class that references it. Re-pin the name when the obfuscation moves.
 */
internal object PremiumUserFingerprint : Fingerprint(
    definingClass = COMMON_PREF_MANAGER,
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.FINAL),
    returnType = "Z",
    parameters = emptyList(),
    strings = listOf("isPremiumUser"),
)

/**
 * `CommonPrefManager.isPremiumUser` Flow getter (13.2.0: the obfuscated `I2`).
 *
 * The reactive view of the same preference, collected by the Compose UI. Same anchor as
 * [PremiumUserFingerprint]: the only `()Lkotlinx/coroutines/flow/Flow;` method on the class
 * that loads `"isPremiumUser"`.
 */
internal object PremiumUserFlowFingerprint : Fingerprint(
    definingClass = COMMON_PREF_MANAGER,
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.FINAL),
    returnType = "Lkotlinx/coroutines/flow/Flow;",
    parameters = emptyList(),
    strings = listOf("isPremiumUser"),
)

/**
 * `SyncPremiumDataUseCase.b(Z, String, PurchaseTokenDetails, Continuation)Object`
 * (13.2.0: the obfuscated `b`; the class is not obfuscated).
 *
 * The suspend function that reconciles a Play purchase against the server and then stores
 * the entitlement. Returning `Result.success(true)` makes every sync path a no-op success
 * without touching the purchase flow itself.
 */
internal object SyncPremiumDataFingerprint : Fingerprint(
    definingClass = "Lcom/oneweather/premium/domain/usecase/SyncPremiumDataUseCase;",
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.FINAL),
    returnType = "Ljava/lang/Object;",
    parameters = listOf(
        "Z",
        "Ljava/lang/String;",
        "Lcom/oneweather/premium/data/model/PurchaseTokenDetails;",
        "Lkotlin/coroutines/Continuation;",
    ),
)

/**
 * `EntitlementsPrefManager.userPlan` getter (13.2.0: the obfuscated `B`).
 *
 * Reads the persisted `"user_plan"` JSON back into a `UserPlan`; every UI plan check goes
 * through it. The patch returns the [LIFETIME_PLAN] singleton, so the deserialization (and
 * any stored plan value) is never reached. 13.2.0 has exactly one no-arg method on the
 * class returning `UserPlan`.
 */
internal object UserPlanFingerprint : Fingerprint(
    definingClass = "Lcom/oneweather/premium/data/pref/EntitlementsPrefManager;",
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.FINAL),
    returnType = "Lcom/oneweather/premium/domain/model/UserPlan;",
    parameters = emptyList(),
    strings = listOf("user_plan"),
)
