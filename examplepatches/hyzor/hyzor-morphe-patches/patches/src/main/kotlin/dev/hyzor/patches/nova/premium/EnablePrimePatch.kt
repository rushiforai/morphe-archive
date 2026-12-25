/*
 * Copyright 2026 rushiranpise and hoo-dles
 * https://github.com/rushiranpise/morphe-patches
 * https://github.com/hoo-dles/morphe-patches
 *
 * Ported from the 8.8.8 Nova Launcher patch in rushiranpise/morphe-patches and the 8.8.6
 * patch in hoo-dles/morphe-patches (both GPLv3), re-resolved for 9.0.8.
 */

package dev.hyzor.patches.nova.premium

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.patch
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import dev.hyzor.patches.nova.shared.Constants.NOVA_LAUNCHER
import dev.hyzor.patches.shared.signature.spoofCertificateHeaderPatch
import dev.hyzor.patches.util.returnEarly

/** The persisted `"1"` value Nova writes when it accepts a direct Prime licence. */
private const val PRIME_DIRECT_LICENSE = "0x200"

/**
 * Nova Launcher 9.0.8 keeps the Prime decision on the device, in two places that both have to
 * agree before the paid surfaces appear.
 *
 * ### The Prime state
 *
 * `jj0.g2.h` (held in `jj0.x2.a`) is the Prime boolean. The settings screens read it directly
 * for the version row and the Prime badges, and the static `ve0.l1.b()` gate reads it too and
 * ORs in two fallbacks: the separate Nova Prime unlocker APK (the `ve0.l1.b` field) and the
 * time-limited grant in `ag0.j1.a()`.
 *
 * `jj0.g2.a(SharedPreferences)` derives the field on every startup from the persisted `"1"`
 * integer: `h = value != 0` and `c = value == 0x200`, where `0x200` is the value the app
 * itself writes when it accepts the unlocker APK. Forcing that one read to `0x200` therefore
 * reproduces the app's own "Prime" state, including the marker that says Prime came from a
 * direct licence rather than from a subscription.
 *
 * ### The revocation path
 *
 * `ag0.g1.w(Context)` reports whether a fresh subscription is on record. `ve0.l1.c(Context)`
 * returns immediately when it does, so the licence/revocation setup is never installed; the
 * delayed re-check runnables re-enter through `c()` as well, so they become no-ops too.
 * Without this leg a re-signed build starts the licence path, which writes `"1"` back to 0 and
 * drops `jj0.g2.h`.
 *
 * 9.0.1 split the old `xx.b0.w(Context)` in two and every later release keeps the split:
 * `ag0.g1.w()` is the subscription-on-record check, while `ag0.g1.x()` additionally requires
 * `plus_active`, the newer Nova Plus tier. Only `w()` is forced here, so Prime is unlocked and
 * Plus is deliberately left gated. 9.0.8 moved the billing methods to `ag0.g1.w`/`x` (9.0.7:
 * `x00.v0.x`/`y`), the grant to `ag0.j1.a` (9.0.7: `x00.y0.a`), the gate and revocation setup
 * to `ve0.l1.b`/`c` (9.0.7: `tz.l1.b`/`c`) and the state to `jj0.g2`/`jj0.x2`
 * (9.0.7: `g40.h2`), but every method shape is unchanged from 9.0.5.
 *
 * ### Why not 8.9.5
 *
 * 8.9.5 has a settings regression of its own: its custom switches write the preference but
 * never repaint, so every toggle looks dead until the screen is recreated. 8.9.6 fixed that
 * in the app and every later release keeps the fix, so 8.9.5 remains deliberately
 * unsupported.
 */
@Suppress("unused")
val enablePrimePatch = patch(
    name = "Enable Prime",
    description = "Unlocks Nova Launcher Prime by starting the app in the prime state and " +
        "reporting an active subscription, so the settings and features gated on Prime are " +
        "available.",
    default = true,
) {
    compatibleWith(NOVA_LAUNCHER)
    dependsOn(spoofCertificateHeaderPatch)

    execute {
        // The static gate, so callers that use ve0.l1.b() instead of reading the field agree
        // with the field value forced below.
        IsPrimeFingerprint.method.returnEarly(true)

        // The startup read of the persisted Prime value. Overwriting the getInt() result with
        // 0x200 makes both the field and the "direct licence" marker come out as the app's own
        // Prime state; it is re-applied on every startup.
        val primeStateInit = PrimeStateInitFingerprint.method
        val persistedPrimeRead = PrimeStateInitFingerprint.instructionMatches.lastOrNull {
            it.instruction.opcode == Opcode.MOVE_RESULT
        } ?: throw PatchException(
            "Nova Launcher: PrimeStateInitFingerprint matched no getInt() move-result",
        )
        val valueRegister = persistedPrimeRead.getInstruction<OneRegisterInstruction>().registerA

        primeStateInit.addInstructions(
            persistedPrimeRead.index + 1,
            "const/16 v$valueRegister, $PRIME_DIRECT_LICENSE",
        )

        // Report an active subscription on record. Besides unlocking the subscription-gated
        // surfaces this keeps the licence revocation setup from ever starting.
        IsSubscriptionActiveFingerprint.method.returnEarly(true)
    }
}
