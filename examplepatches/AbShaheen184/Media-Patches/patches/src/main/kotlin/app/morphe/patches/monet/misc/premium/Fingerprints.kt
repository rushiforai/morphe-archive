/*
 * Copyright (C) 2026 AbShaheen184
 * SPDX-License-Identifier: GPL-3.0-only
 */
package app.morphe.patches.monet.misc.premium

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.opcode
import app.morphe.patcher.string
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode

/**
 * Fingerprints for the three Premium gates in Monet 1.1.9.
 *
 * The class names are R8-obfuscated and change every release, so the
 * fingerprints match on the stable shape of each method rather than on
 * the obfuscated class or field names.
 */

/**
 * Cached entitlement gate.
 *
 * Original method reads two long fields (f and g) and compares them with
 * `cmp-long`, inside a synchronized block (monitor-enter/exit). The patched
 * method is a one-instruction `return true`, so the fingerprint must match
 * the *original* shape.
 */
internal object CachedEntitlementFingerprint : Fingerprint(
    name = "b",
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.FINAL),
    returnType = "Z",
    parameters = listOf(),
    filters = listOf(
        opcode(Opcode.CMP_LONG),
        opcode(Opcode.MONITOR_ENTER),
    ),
)

/**
 * Computed entitlement gate.
 *
 * Original method reads four boolean fields (via sget-boolean) and returns
 * a boolean expression. It has no monitor-enter/exit.
 */
internal object ComputedEntitlementFingerprint : Fingerprint(
    name = "s",
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.STATIC),
    returnType = "Z",
    parameters = listOf(),
    filters = listOf(
        opcode(Opcode.SGET_BOOLEAN),
        opcode(Opcode.IF_EQZ),
    ),
)

/**
 * Build-authenticity gate.
 *
 * The method dispatches on an int field with a packed-switch and computes a
 * SHA-256 hash of a cert-hash string in the default case. The cert hash is
 * a stable anchor across releases.
 */
internal object AuthenticityFingerprint : Fingerprint(
    name = "b",
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.FINAL),
    returnType = "Ljava/lang/Object;",
    parameters = listOf(),
    filters = listOf(
        opcode(Opcode.PACKED_SWITCH),
        string("4bec386a6baae56f0694d3be54f67e0625b973109e0dbb947df2a5d0254975e0"),
    ),
)
