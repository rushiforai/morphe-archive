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
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.ApkFileType
import app.morphe.patcher.patch.AppTarget
import app.morphe.patcher.patch.Compatibility
import app.morphe.patcher.patch.patch
import app.morphe.patcher.string
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import com.android.tools.smali.dexlib2.iface.reference.StringReference

private const val INTERVAL_KEY = "SERVER_CONFIG_SYNC_MESSAGE_INTERVAL_"

private object BackupSchedulerFingerprint : Fingerprint(
    returnType = "Z",
    parameters = listOf("I"),
    filters = listOf(
        string("SERVER_CONFIG_ENABLE_AUTO_SYNC_MESSAGE_"),
        string(INTERVAL_KEY),
        string("Not reach Backup Division pending time"),
    ),
)

@Suppress("unused")
val configurableBackupIntervalPatch = patch(
    name = "Configurable backup interval",
    description = "Lets you customize Zalo's automatic Drive backup interval (default 24h, or 1 / 3 / 6 / 12 hours) live in Zaxor Settings.",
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
        registerApplied(PatchId.CONFIGURABLE_BACKUP_INTERVAL)
        check(BackupSchedulerFingerprint.matchAll(1..1).size == 1)

        val method = BackupSchedulerFingerprint.method
        val instructions = method.implementation!!.instructions.toList()
        val keyIndex = instructions.indices.single { idx ->
            ((instructions[idx] as? ReferenceInstruction)?.reference as? StringReference)?.string == INTERVAL_KEY
        }
        val getterIndex = (keyIndex + 1 until minOf(keyIndex + 16, instructions.size - 1)).first { idx ->
            val ins = instructions[idx]
            val ref = (ins as? ReferenceInstruction)?.reference as? MethodReference
            ins.opcode in setOf(Opcode.INVOKE_STATIC, Opcode.INVOKE_STATIC_RANGE) &&
                ref != null && ref.returnType == "J" &&
                instructions[idx + 1].opcode == Opcode.MOVE_RESULT_WIDE
        }
        val moveWideIndex = getterIndex + 1
        val wideReg = (instructions[moveWideIndex] as OneRegisterInstruction).registerA

        method.addInstructions(moveWideIndex + 1, """
            invoke-static/range {v$wideReg .. v${wideReg + 1}}, $ZAXOR_EXTRAS->overrideBackupInterval(J)J
            move-result-wide v$wideReg
        """.trimIndent())

        registerHooks(PatchId.CONFIGURABLE_BACKUP_INTERVAL, method)
        attachZaxorSettings("attachBackupInterval")
    }
}
