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
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.reference.FieldReference

/**
 * Fingerprints for the Premium gates in Monet 1.1.2 - 1.1.10.
 *
 * The class names are R8-obfuscated and change every release, so the
 * fingerprints match on the stable shape of each method rather than on
 * the obfuscated class or field names.
 */

private const val MONET_CERT_HASH = "4bec386a6baae56f0694d3be54f67e0625b973109e0dbb947df2a5d0254975e0"

private val LICENSE_FLOW_OPCODES = listOf(
    Opcode.IGET_BOOLEAN,
    Opcode.IGET_BOOLEAN,
    Opcode.IGET_BOOLEAN,
    Opcode.IGET_BOOLEAN,
    Opcode.IF_EQZ,
    Opcode.GOTO,
    Opcode.IF_EQZ,
    Opcode.IF_NEZ,
    Opcode.IF_NEZ,
    Opcode.CONST_4,
    Opcode.RETURN,
    Opcode.CONST_4,
    Opcode.RETURN,
)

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
 * Build-authenticity gate for Monet 1.1.2 - 1.1.9.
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
        string(MONET_CERT_HASH),
    ),
)

/**
 * License-flow getter introduced in Monet 1.1.10 (La/a87;->a()Z).
 *
 * The original body reads four boolean fields and evaluates
 * `b || (a && (c || d))`. Matching the exact opcode sequence keeps this
 * fingerprint off the many other no-arg `a()Z` methods in the dex.
 */
internal object LicenseFlowFingerprint : Fingerprint(
    name = "a",
    accessFlags = listOf(AccessFlags.PUBLIC),
    returnType = "Z",
    parameters = listOf(),
    custom = { method, _ ->
        method.implementation
            ?.instructions
            ?.map { it.opcode } == LICENSE_FLOW_OPCODES
    },
)

/**
 * Build-authenticity gate for Monet 1.1.10 (La/ae0;->c()Ljava/lang/Object;).
 *
 * Same packed-switch + shipped cert-hash shape as the older gate, but the
 * method was renamed from `b` to `c` in 1.1.10.
 */
internal object AuthenticitySurgicalFingerprint : Fingerprint(
    name = "c",
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.FINAL),
    returnType = "Ljava/lang/Object;",
    parameters = listOf(),
    filters = listOf(
        opcode(Opcode.PACKED_SWITCH),
        string(MONET_CERT_HASH),
    ),
)

/**
 * Premium-state constructor for Monet 1.1.10
 * (La/te0;-><init>(Landroid/content/Context;La/h31;)V).
 *
 * The class holds the Premium feature flag `N:Z` and the Premium duration
 * `V:J`; the constructor writes `V` exactly once and never writes `N`.
 * Matching the unique `iput-wide ... V:J` keeps this off older targets.
 */
internal object PremiumStateInitFingerprint : Fingerprint(
    name = "<init>",
    returnType = "V",
    parameters = listOf("Landroid/content/Context;", "La/h31;"),
    isStatic = false,
    custom = { method, classDef ->
        val hasPremiumFlag = classDef.fields.any { it.name == "N" && it.type == "Z" }
        val hasDuration = classDef.fields.any { it.name == "V" && it.type == "J" }
        if (!hasPremiumFlag || !hasDuration) {
            false
        } else {
            val implementation = method.implementation
            if (implementation == null) {
                false
            } else {
                implementation.instructions.count { instruction ->
                    if (instruction.opcode != Opcode.IPUT_WIDE) {
                        false
                    } else {
                        val field = (instruction as? ReferenceInstruction)?.reference as? FieldReference
                        field != null &&
                            field.definingClass == classDef.type &&
                            field.name == "V" &&
                            field.type == "J"
                    }
                } == 1
            }
        }
    },
)
