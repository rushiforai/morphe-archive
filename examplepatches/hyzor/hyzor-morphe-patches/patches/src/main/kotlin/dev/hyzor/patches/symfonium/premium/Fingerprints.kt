/*
 * Copyright 2026 hxreborn
 * https://github.com/hxreborn/morphe-patches
 *
 * Ported from the Symfonium "Unlock premium" patch in hxreborn/morphe-patches
 * (GPL-3.0-only), re-resolved for 16.0.0 TV (versionCode 227964).
 */

package dev.hyzor.patches.symfonium.premium

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.InstructionLocation.MatchAfterImmediately
import app.morphe.patcher.anyInstruction
import app.morphe.patcher.opcode
import com.android.tools.smali.dexlib2.Opcode
import dev.hyzor.patches.symfonium.shared.Constants.LICENSE_KEY_CHECK_ANCHOR
import dev.hyzor.patches.symfonium.shared.Constants.NATIVE_VERDICT_HANDLER
import dev.hyzor.patches.symfonium.shared.Constants.NATIVE_VERDICT_INIT
import dev.hyzor.patches.symfonium.shared.Constants.TRIAL_EXPIRY_TEXT_ANCHOR

/**
 * The obfuscated license manager (`Lffc;` in 16.0.0 TV), anchored by its `"S2V5Q2hlY2s="`
 * (Base64 `"KeyCheck"`) literal instead of the R8-renamed class name. The method that loads
 * it is the suspend native key check that returns a boxed `Boolean`; the patch forces it to
 * `Boolean.TRUE`, which keeps the native license verdict from rejecting the re-signed build.
 */
internal object LicenseKeyCheckFingerprint : Fingerprint(
    strings = listOf(LICENSE_KEY_CHECK_ANCHOR),
)

/**
 * The license-state predicate (`Lffc;->o()Z` in 16.0.0 TV). It reads license state `42`
 * (`0x2a`, a valid license) and compares it to a `const-wide` literal with `cmp-long`; the
 * literal is extracted at patch time so the writer and the predicate cannot drift apart.
 */
internal object IsLicensedFingerprint : Fingerprint(
    classFingerprint = LicenseKeyCheckFingerprint,
    returnType = "Z",
    parameters = emptyList(),
    filters = listOf(
        anyInstruction(
            opcode(Opcode.CONST_WIDE_16),
            opcode(Opcode.CONST_WIDE_32),
            opcode(Opcode.CONST_WIDE),
        ),
        opcode(Opcode.CMP_LONG, MatchAfterImmediately()),
    ),
)

/** The synchronized license-state writer (`Lffc;->x(J)V` in 16.0.0 TV). */
internal object LicenseStateWriterFingerprint : Fingerprint(
    classFingerprint = LicenseKeyCheckFingerprint,
    returnType = "V",
    parameters = listOf("J"),
)

/**
 * The trial-expiry banner text method (`Lffc;->A(Lnr2;)Ljava/lang/Object;` in 16.0.0 TV).
 * It returns the formatted trial end date or the `"Probably soon"` fallback; returning null
 * hides the trial notice. Only the string is stable across versions.
 */
internal object TrialExpiryTextFingerprint : Fingerprint(
    classFingerprint = LicenseKeyCheckFingerprint,
    returnType = "Ljava/lang/Object;",
    strings = listOf(TRIAL_EXPIRY_TEXT_ANCHOR),
)

/**
 * The native verdict handler `app.symfonik.init.HandlerInitializable$handler$1.init(I)V`.
 * The app's non-obfuscated JNI bridge class name is stable; `libsymfonik.so` calls this
 * method with its native license verdict.
 */
internal object NativeVerdictHandlerFingerprint : Fingerprint(
    definingClass = NATIVE_VERDICT_HANDLER,
    name = NATIVE_VERDICT_INIT,
)
