/*
 * Copyright 2026 hxreborn
 * https://github.com/hxreborn/morphe-patches
 *
 * Ported from the Symfonium "Unlock premium" patch in hxreborn/morphe-patches
 * (GPL-3.0-only), re-resolved for 16.0.0 TV (versionCode 227964).
 */

package dev.hyzor.patches.symfonium.premium

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.getInstruction
import app.morphe.patcher.patch.patch
import com.android.tools.smali.dexlib2.iface.instruction.WideLiteralInstruction
import dev.hyzor.patches.shared.signature.spoofCertificateHeaderPatch
import dev.hyzor.patches.symfonium.shared.Constants.SYMFONIUM
import dev.hyzor.patches.util.returnEarlyNull
import dev.hyzor.patches.util.returnEarlyVoid

/**
 * Unlocks Symfonium's client-side premium checks.
 *
 * Symfonium keeps the license in an obfuscated license manager (`Lffc;` in 16.0.0 TV):
 *
 * - `o()Z` is the root "is licensed" predicate. It reads the persisted state (`42` / `0x2a`)
 *   and compares it with `cmp-long`; the patch extracts that literal and writes it in the
 *   state setter below, so the check always sees a licensed state.
 * - `x(J)V` writes that persisted state under a monitor; forcing `p1` to the licensed literal
 *   at entry makes every write — startup load, purchase callback and native restore — store
 *   a valid license.
 * - `b(Lnr2;)Object` is the suspend native key check. It Base64-decodes `"KeyCheck"`, asks the
 *   native `libsymfonik.so` bridge for the key result and compares it with the embedded
 *   constant. Returning boxed `Boolean.TRUE` at entry makes the check accept a re-signed
 *   build before the native comparison runs.
 * - `A(Lnr2;)Object` formats the trial end date and returns `"Probably soon"` on failure; it is
 *   made to return null so the trial notice is hidden.
 * - `HandlerInitializable$handler$1.init(I)V` receives the native verdict and forwards it to
 *   the license manager; returning early leaves the native "key check failed" verdict unable
 *   to halt playback.
 *
 * The stock signing certificate is spoofed in the `X-Android-Cert` request header because
 * Android re-signing with the project key breaks signature-derived checks.
 */
@Suppress("unused")
val unlockPremiumPatch = patch(
    name = "Unlock Premium",
    description = "Unlocks all premium features.",
    default = true,
) {
    compatibleWith(SYMFONIUM)
    dependsOn(spoofCertificateHeaderPatch)

    execute {
        val (licensedStateLiteral) = IsLicensedFingerprint.match().instructionMatches
        val licensedState = licensedStateLiteral
            .getInstruction<WideLiteralInstruction>()
            .wideLiteral

        LicenseStateWriterFingerprint.method
            .addInstructions(0, "const-wide p1, ${licensedState}L")

        LicenseKeyCheckFingerprint.method.addInstructions(
            0,
            """
                sget-object v0, Ljava/lang/Boolean;->TRUE:Ljava/lang/Boolean;
                return-object v0
            """.trimIndent(),
        )

        TrialExpiryTextFingerprint.method.returnEarlyNull()

        NativeVerdictHandlerFingerprint.method.returnEarlyVoid()
    }
}
