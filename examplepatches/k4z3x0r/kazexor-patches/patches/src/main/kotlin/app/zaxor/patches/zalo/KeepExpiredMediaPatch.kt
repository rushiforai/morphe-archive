/*
 * KazeXor Patches — Copyright (C) 2026 k4z3x0r (https://github.com/k4z3x0r/kazexor-patches)
 * SPDX-License-Identifier: GPL-3.0-or-later
 *
 * Subject to GPL-3.0 Section 7(b) & 7(c) additional terms in NOTICE:
 * Any redistribution, fork, or derivative work MUST preserve this notice
 * and visibly credit https://github.com/k4z3x0r/kazexor-patches.
 */
package app.zaxor.patches.zalo

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.replaceInstruction
import app.morphe.patcher.fieldAccess
import app.morphe.patcher.patch.ApkFileType
import app.morphe.patcher.patch.AppTarget
import app.morphe.patcher.patch.Compatibility
import app.morphe.patcher.patch.patch
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.reference.FieldReference

// 26.12.01: a84.m(h04, zek) -> d24 evaluates whether a big file / media attachment has expired.
private object ExpiredMediaStatusFingerprint : Fingerprint(
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.STATIC, AccessFlags.FINAL),
    returnType = "L",
    parameters = listOf("L", "L"),
    filters = listOf(
        fieldAccess(opcode = Opcode.SGET_OBJECT, name = "BIG_FILE_EXPIRED"),
        fieldAccess(opcode = Opcode.SGET_OBJECT, name = "BIG_FILE_NOT_EXPIRED"),
    ),
)

@Suppress("unused")
val keepExpiredMediaPatch = patch(
    name = "Keep expired media accessible",
    description = "Prevents Zalo from marking old chat files and media as expired when still locally or remotely readable.",
    default = true,
) {
    compatibleWith(Compatibility(
        name = "Zalo",
        packageName = "com.zing.zalo",
        description = "Fast and reliable messaging, HD voice and video calls, file sharing, and social moments.",
        apkFileType = ApkFileType.APKM,
        appIconColor = 0x0068FF,
        targets = listOf(AppTarget(version = "26.12.01", minSdk = 32), AppTarget(version = null, minSdk = 26, isExperimental = true)),
    ))

    dependsOn(nativeSignaturePatch)
    extendWith("extensions/zalo.mpe")

    execute {
        registerApplied(PatchId.KEEP_EXPIRED_MEDIA_ACCESSIBLE)
        check(ExpiredMediaStatusFingerprint.matchAll(1..1).size == 1)

        val method = ExpiredMediaStatusFingerprint.method
        val matches = ExpiredMediaStatusFingerprint.instructionMatches
        val expiredRef = (matches[0].instruction as ReferenceInstruction).reference as FieldReference
        val notExpiredRef = (matches[1].instruction as ReferenceInstruction).reference as FieldReference
        check(expiredRef.definingClass == notExpiredRef.definingClass && expiredRef.type == notExpiredRef.type) {
            "BIG_FILE_EXPIRED and BIG_FILE_NOT_EXPIRED types differ: $expiredRef vs $notExpiredRef"
        }

        val instructions = method.implementation!!.instructions.toList()
        var replaced = 0
        instructions.forEachIndexed { index, instruction ->
            if (instruction.opcode != Opcode.SGET_OBJECT) return@forEachIndexed
            val ref = (instruction as ReferenceInstruction).reference as? FieldReference ?: return@forEachIndexed
            if (ref.definingClass == expiredRef.definingClass && ref.name == "BIG_FILE_EXPIRED") {
                val reg = (instruction as OneRegisterInstruction).registerA
                method.replaceInstruction(index, "sget-object v$reg, $notExpiredRef")
                replaced++
            }
        }
        check(replaced >= 1) { "Expected at least one BIG_FILE_EXPIRED read, replaced $replaced" }

        registerHooks(PatchId.KEEP_EXPIRED_MEDIA_ACCESSIBLE, method)
    }
}
