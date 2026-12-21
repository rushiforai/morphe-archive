/*
 * Copyright 2026 rushiranpise and hoo-dles
 * https://github.com/rushiranpise/morphe-patches
 * https://github.com/hoo-dles/morphe-patches
 *
 * Ported from the 8.8.8 Nova Launcher patch in rushiranpise/morphe-patches and the 8.8.6
 * patch in hoo-dles/morphe-patches (both GPLv3), re-resolved for 9.0.8.
 */

package dev.hyzor.patches.nova.premium

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.literal
import app.morphe.patcher.methodCall
import app.morphe.patcher.opcode
import app.morphe.patcher.string
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode

/**
 * `ve0.l1.b()Z` — the static "am I Prime?" gate in 9.0.8.
 *
 * Its whole body is an OR of three sources:
 *
 *   `jj0.x2.a.h` (the `jj0.g2.h` field)  the runtime Prime boolean (read directly by many
 *                                        classes through the `jj0.x2` holder)
 *   `ve0.l1.b`                           set when the separate Nova Prime unlocker APK is
 *                                        installed
 *   `ag0.j1.a(Context)`                  the time-limited "prime grant" from
 *                                        `nova_prime_grant`
 *
 * The fingerprint is deliberately structural — no obfuscated class, field or method name is
 * pinned, so an obfuscation pass that only renames identifiers cannot break it. The three
 * ordered anchors mirror the body's own shape: the instance boolean read of the Prime field,
 * the static boolean read of the unlocker flag, then the static grant call typed only by its
 * `(Context)Z` signature (with the `ve0.l0.e()` Context getter in between, which the ordered
 * filter skips). Together with the pinned `()Z` public-final-static shape they matched exactly
 * one method across all six DEX shards on 9.0.7 (`tz.l1.b()`) and again on 9.0.8
 * (`ve0.l1.b()`); earlier ports pinned the field and grant descriptors instead and re-resolved
 * them on every bump.
 */
object IsPrimeFingerprint : Fingerprint(
    returnType = "Z",
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.FINAL, AccessFlags.STATIC),
    parameters = emptyList(),
    filters = listOf(
        opcode(Opcode.IGET_BOOLEAN),
        opcode(Opcode.SGET_BOOLEAN),
        methodCall(
            parameters = listOf("Landroid/content/Context;"),
            returnType = "Z",
            opcode = Opcode.INVOKE_STATIC,
        ),
    ),
)

/**
 * `jj0.g2.a(SharedPreferences)V` — the Prime state initialiser, called once from the
 * preference setup ("initPrefs") that runs during application startup.
 *
 * The method reads the persisted `"1"` integer (0 = not Prime, 0x200 = Prime) and derives
 * both `jj0.g2.h` (Prime) and `jj0.g2.c` (Prime came from a direct licence / the unlocker
 * APK) from it. The app writes 0x200 into `"1"` itself when it accepts the Prime unlocker.
 *
 * The `android.os.SystemProperties` lookup (the Razer device branch) is a globally unique
 * string anchor. The filters pin the exact read the patch rewrites:
 *
 *   const-string "1"            the preference key
 *   const/4      v1, 0x0        the default value
 *   invoke-interface getInt     sharedPreferences.getInt("1", 0)
 *   move-result  p1             the value every later branch derives from
 *
 * 9.0.7 and 9.0.8 end the method with a second `getInt("1", 0)` whose result is discarded
 * (it exists only so the method keeps its return value on the stack reading). The filter
 * order still anchors on the first, meaningful read, which is the only one followed by
 * `move-result`.
 */
object PrimeStateInitFingerprint : Fingerprint(
    strings = listOf("android.os.SystemProperties"),
    returnType = "V",
    parameters = listOf("Landroid/content/SharedPreferences;"),
    filters = listOf(
        string("1"),
        literal(0),
        methodCall(name = "getInt"),
        opcode(Opcode.MOVE_RESULT),
    ),
)

/**
 * `ag0.g1.w(Context)Z` — "is an active subscription on record?" in 9.0.8.
 *
 * It reads `subscription_active` from the `nova_billing` preferences and returns false when
 * `last_verified` is older than 48 hours (`ag0.g1.z(prefs)`). That is the same check upstream
 * patches as `lv/c0.w(Context)Z` in 8.8.8 and this bundle patched as `xx/b0.w(Context)Z` in
 * 8.9.7.
 *
 * 9.0.1 split the two tiers apart, and the method names moved with the split:
 *
 *   `w(Context)`  `subscription_active` and a fresh `last_verified` — Prime-level check
 *   `x(Context)`  the same, but additionally requires `plus_active`, i.e. Nova Plus
 *
 * In 9.0.8 the pair is `ag0.g1.w(Context)` (Prime-level) and `ag0.g1.x(Context)` (Plus), and
 * `ve0.l1.c(Context)` — the revocation/refresh setup — returns immediately when the
 * Prime-level check is true. The delayed re-check runnables the billing code posts re-enter
 * through it, so the Prime-level method is the one this patch has to force; forcing `x()` too
 * would report Plus, which this patch does not claim.
 *
 * The three anchors together are unique to this method:
 *   - the `"nova_billing"` and `"subscription_active"` literals (the method itself contains
 *     both; `"last_verified"` lives in the `z()` it calls),
 *   - `xor-int/lit8` — `w()` inverts `z()`'s result; `x()` next to it branches on it without
 *     an `xor-int/lit8`, and reads `"plus_active"` when the subscription is fresh.
 */
object IsSubscriptionActiveFingerprint : Fingerprint(
    returnType = "Z",
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.FINAL, AccessFlags.STATIC),
    parameters = listOf("Landroid/content/Context;"),
    filters = listOf(
        string("nova_billing"),
        string("subscription_active"),
        opcode(Opcode.XOR_INT_LIT8),
    ),
)
