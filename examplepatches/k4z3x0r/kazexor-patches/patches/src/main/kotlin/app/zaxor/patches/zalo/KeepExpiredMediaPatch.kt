/*
 * KazeXor Patches — Copyright (C) 2026 k4z3x0r (https://github.com/k4z3x0r/kazexor-patches)
 * SPDX-License-Identifier: GPL-3.0-or-later
 *
 * Subject to GPL-3.0 Section 7(b) & 7(c) additional terms in NOTICE:
 * Any redistribution, fork, or derivative work MUST preserve this notice
 * and visibly credit https://github.com/k4z3x0r/kazexor-patches.
 */
// patches/src/main/kotlin/app/zaxor/patches/zalo/KeepExpiredMediaPatch.kt
// Kotlin / Morphe Patcher 2.7 (JVM 11, Android API 26) / Clean-room KazeXor ZaloPolicyKernel expired-media redirect

package app.zaxor.patches.zalo

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.fieldAccess
import app.morphe.patcher.patch.patch
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.reference.FieldReference

private object ExpiredMediaStatusFingerprint : Fingerprint(
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.STATIC, AccessFlags.FINAL),
    returnType = "L",
    parameters = listOf("L", "L"),
    filters = listOf(
        fieldAccess(opcode = Opcode.SGET_OBJECT, name = "BIG_FILE_EXPIRED"),
        fieldAccess(opcode = Opcode.SGET_OBJECT, name = "BIG_FILE_NOT_EXPIRED"),
    ),
)

internal val keepExpiredMediaPatch = patch {
    compatibleWith(ZALO_COMPATIBILITY)

    dependsOn(nativeSignaturePatch)
    extendWith(ZALO_EXTENSION_FILE)

    execute {
        registerApplied(PatchId.KEEP_EXPIRED_MEDIA_ACCESSIBLE)
        check(ExpiredMediaStatusFingerprint.matchAll(1..1).size == 1)

        val method = ExpiredMediaStatusFingerprint.method
        val matches = ExpiredMediaStatusFingerprint.instructionMatches
        val expiredRef = (matches[0].instruction as ReferenceInstruction).reference as FieldReference
        val notExpiredRef = (matches[1].instruction as ReferenceInstruction).reference as FieldReference

        val replaced = ZaloPolicyKernel.redirectStaticObjectFieldReads(
            method = method,
            sourceField = expiredRef,
            replacementField = notExpiredRef,
        )
        check(replaced >= 1) { "Expected at least one BIG_FILE_EXPIRED read, replaced $replaced" }

        registerHooks(PatchId.KEEP_EXPIRED_MEDIA_ACCESSIBLE, method)
    }
}
