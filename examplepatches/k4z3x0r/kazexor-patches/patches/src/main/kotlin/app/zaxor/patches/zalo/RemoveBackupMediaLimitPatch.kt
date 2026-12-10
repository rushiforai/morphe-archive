/*
 * KazeXor Patches — Copyright (C) 2026 k4z3x0r (https://github.com/k4z3x0r/kazexor-patches)
 * SPDX-License-Identifier: GPL-3.0-or-later
 *
 * Subject to GPL-3.0 Section 7(b) & 7(c) additional terms in NOTICE:
 * Any redistribution, fork, or derivative work MUST preserve this notice
 * and visibly credit https://github.com/k4z3x0r/kazexor-patches.
 */
package app.zaxor.patches.zalo

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.ApkFileType
import app.morphe.patcher.patch.AppTarget
import app.morphe.patcher.patch.Compatibility
import app.morphe.patcher.patch.classDefForEach
import app.morphe.patcher.patch.mutableClassDefBy
import app.morphe.patcher.patch.patch
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import com.android.tools.smali.dexlib2.iface.reference.StringReference

private const val BACKUP_MEDIA_LIMIT_KEY = "BACKUP_MEDIA_LIMIT_TIME_DAY"

private data class BackupLimitSite(
    val method: MutableMethod,
    val moveResultIndex: Int,
    val register: Int,
)

@Suppress("unused")
val removeBackupMediaLimitPatch = patch(
    name = "Remove media backup age limit",
    description = "Overrides BACKUP_MEDIA_LIMIT_TIME_DAY readers to 0 so Zalo backs up older media without an age cutoff.",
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
        registerApplied(PatchId.REMOVE_MEDIA_BACKUP_AGE_LIMIT)
        val sites = mutableListOf<BackupLimitSite>()

        classDefForEach { classDef ->
            classDef.methods.forEach { original ->
                val instructions = original.implementation?.instructions?.toList() ?: return@forEach
                instructions.forEachIndexed { index, instruction ->
                    if (instruction.opcode != Opcode.CONST_STRING) return@forEachIndexed
                    val str = ((instruction as ReferenceInstruction).reference as? StringReference)?.string
                    if (str != BACKUP_MEDIA_LIMIT_KEY) return@forEachIndexed

                    val window = (index + 1..minOf(index + 8, instructions.lastIndex - 1))
                    val invokeIndex = window.firstOrNull { i ->
                        val ref = (instructions[i] as? ReferenceInstruction)?.reference as? MethodReference
                        instructions[i].opcode == Opcode.INVOKE_STATIC && ref != null &&
                            ref.returnType == "I" &&
                            ref.parameterTypes.map { it.toString() } == listOf("I", "Ljava/lang/String;", "Z")
                    } ?: return@forEachIndexed

                    val moveResult = instructions[invokeIndex + 1]
                    if (moveResult.opcode != Opcode.MOVE_RESULT) return@forEachIndexed
                    val reg = (moveResult as OneRegisterInstruction).registerA
                    check(reg < 16) { "Backup media limit register v$reg out of const/4 range" }

                    val mutableMethod = mutableClassDefBy(classDef).methods.single {
                        it.name == original.name &&
                            it.parameterTypes == original.parameterTypes &&
                            it.returnType == original.returnType
                    }
                    sites += BackupLimitSite(mutableMethod, invokeIndex + 1, reg)
                }
            }
        }

        check(sites.size >= 2) { "Expected >=2 $BACKUP_MEDIA_LIMIT_KEY reader sites, found ${sites.size}" }

        sites.groupBy { it.method }.forEach { (method, methodSites) ->
            methodSites.sortedByDescending { it.moveResultIndex }.forEach { site ->
                method.addInstructions(site.moveResultIndex + 1, "const/4 v${site.register}, 0x0")
            }
        }

        registerHooks(PatchId.REMOVE_MEDIA_BACKUP_AGE_LIMIT, *sites.map { it.method }.distinct().toTypedArray())
    }
}
