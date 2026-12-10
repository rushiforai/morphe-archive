/*
 * KazeXor Patches — Copyright (C) 2026 k4z3x0r (https://github.com/k4z3x0r/kazexor-patches)
 * SPDX-License-Identifier: GPL-3.0-or-later
 *
 * Subject to GPL-3.0 Section 7(b) & 7(c) additional terms in NOTICE:
 * Any redistribution, fork, or derivative work MUST preserve this notice
 * and visibly credit https://github.com/k4z3x0r/kazexor-patches.
 */
package app.zaxor.patches.zalo

import app.morphe.patcher.extensions.InstructionExtensions.replaceInstruction
import app.morphe.patcher.patch.ApkFileType
import app.morphe.patcher.patch.AppTarget
import app.morphe.patcher.patch.Compatibility
import app.morphe.patcher.patch.classDefBy
import app.morphe.patcher.patch.classDefForEach
import app.morphe.patcher.patch.mutableClassDefBy
import app.morphe.patcher.patch.patch
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.reference.MethodReference

private const val DRIVE_MANAGE_VIEW = "Lcom/zing/zalo/ui/backuprestore/drive/ManageGoogleAccountView;"
private const val DRIVE_RESTORE_VIEW = "Lcom/zing/zalo/ui/backuprestore/drive/SyncGoogleAccountMediaRestoreView;"
private const val DRIVE_ZCLOUD_BS = "Lcom/zing/zalo/ui/zalocloud/migration/ZCloudDriveLoginBS;"
private val PERMISSION_CALLBACK_PARAMS = listOf("I", "[Ljava/lang/String;", "[I")

@Suppress("unused")
val bypassDriveContactsPermissionPatch = patch(
    name = "Bypass Drive Contacts permission",
    description = "Allows Google Drive backup and restore account selection without requiring the Contacts permission.",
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
        registerApplied(PatchId.BYPASS_DRIVE_CONTACTS_PERMISSION)

        // Discover the Contacts permission helper (e.g. Ldw20;->d(Ltfw;)Z) dynamically from MediaRestoreView.onActivityResult.
        val restoreClass = classDefBy(DRIVE_RESTORE_VIEW)
        val onResult = restoreClass.methods.single {
            it.name == "onActivityResult" &&
                it.parameterTypes.map { t -> t.toString() } == listOf("I", "I", "Landroid/content/Intent;") &&
                it.returnType == "V"
        }
        val permHelper = onResult.implementation!!.instructions
            .filter { it.opcode == Opcode.INVOKE_STATIC }
            .mapNotNull { (it as? ReferenceInstruction)?.reference as? MethodReference }
            .single { it.parameterTypes.size == 1 && it.returnType == "Z" && !it.definingClass.startsWith("Landroid/") && !it.definingClass.startsWith("Ljava/") }

        fun isPermCheck(ref: MethodReference?): Boolean =
            ref != null && ref.definingClass == permHelper.definingClass && ref.name == permHelper.name &&
                ref.parameterTypes == permHelper.parameterTypes && ref.returnType == permHelper.returnType

        // Collect all Drive view targets + click runnables referencing RestoreView / ZCloudDriveLoginBS that invoke permHelper.
        val driveOwners = setOf(DRIVE_MANAGE_VIEW, DRIVE_RESTORE_VIEW, DRIVE_ZCLOUD_BS)
        val targetMethods = mutableListOf<Triple<String, String, List<String>>>()
        classDefForEach { cd ->
            val isDirectOwner = cd.type in driveOwners
            val isClickRunnable = !isDirectOwner && cd.fields.any { it.type == DRIVE_RESTORE_VIEW || it.type == DRIVE_ZCLOUD_BS }
            if (!isDirectOwner && !isClickRunnable) return@classDefForEach

            for (m in cd.methods) {
                val impl = m.implementation ?: continue
                if (m.returnType != "V") continue
                val params = m.parameterTypes.map { it.toString() }
                if (isClickRunnable && (m.name != "run" || params.isNotEmpty())) continue
                if (isDirectOwner && cd.type == DRIVE_RESTORE_VIEW && m.name != "onActivityResult" && params != PERMISSION_CALLBACK_PARAMS) continue

                val calls = impl.instructions.count { ins ->
                    ins.opcode == Opcode.INVOKE_STATIC && isPermCheck((ins as? ReferenceInstruction)?.reference as? MethodReference)
                }
                if (calls == 1) {
                    targetMethods += Triple(cd.type, m.name, params)
                }
            }
        }
        check(targetMethods.size >= 6) {
            "Expected >=6 Drive Contacts permission gates, found ${targetMethods.size}: $targetMethods"
        }

        val patched = mutableListOf<MutableMethod>()
        for ((owner, name, params) in targetMethods) {
            val method = mutableClassDefBy(owner).methods.single {
                it.name == name && it.parameterTypes.map { t -> t.toString() } == params && it.returnType == "V"
            }
            val instructions = method.implementation!!.instructions.toList()
            val callIndex = instructions.indices.single { idx ->
                instructions[idx].opcode == Opcode.INVOKE_STATIC &&
                    isPermCheck((instructions[idx] as? ReferenceInstruction)?.reference as? MethodReference)
            }
            val moveIns = instructions.getOrNull(callIndex + 1) as? OneRegisterInstruction
            check(instructions.getOrNull(callIndex + 1)?.opcode == Opcode.MOVE_RESULT && moveIns != null) {
                "Drive Contacts gate in $owner->$name not followed by move-result"
            }
            val reg = moveIns.registerA
            method.replaceInstruction(callIndex, "const/16 v$reg, 0x1")
            method.replaceInstruction(callIndex + 1, "nop")
            patched += method
        }

        registerHooks(PatchId.BYPASS_DRIVE_CONTACTS_PERMISSION, *patched.toTypedArray())
    }
}
