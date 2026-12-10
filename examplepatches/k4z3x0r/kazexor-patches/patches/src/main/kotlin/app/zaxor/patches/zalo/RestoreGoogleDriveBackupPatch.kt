/*
 * KazeXor Patches — Copyright (C) 2026 k4z3x0r (https://github.com/k4z3x0r/kazexor-patches)
 * SPDX-License-Identifier: GPL-3.0-or-later
 *
 * Subject to GPL-3.0 Section 7(b) & 7(c) additional terms in NOTICE:
 * Any redistribution, fork, or derivative work MUST preserve this notice
 * and visibly credit https://github.com/k4z3x0r/kazexor-patches.
 */
package app.zaxor.patches.zalo

import app.morphe.patcher.extensions.InstructionExtensions.addInstructionsWithLabels
import app.morphe.patcher.patch.ApkFileType
import app.morphe.patcher.patch.AppTarget
import app.morphe.patcher.patch.Compatibility
import app.morphe.patcher.patch.classDefForEach
import app.morphe.patcher.patch.mutableClassDefBy
import app.morphe.patcher.patch.patch
import app.morphe.patcher.util.smali.ExternalLabel
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.iface.ClassDef
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.instruction.WideLiteralInstruction
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import com.android.tools.smali.dexlib2.iface.reference.StringReference

private fun ClassDef.usesStrings(vararg targets: String): Boolean {
    val needed = targets.toMutableSet()
    for (m in methods) {
        val insns = m.implementation?.instructions ?: continue
        for (ins in insns) {
            val s = ((ins as? ReferenceInstruction)?.reference as? StringReference)?.string ?: continue
            needed.remove(s)
            if (needed.isEmpty()) return true
        }
    }
    return false
}

@Suppress("unused")
val restoreGoogleDriveBackupPatch = patch(
    name = "Restore Google Drive backup",
    description = "Unhides Zalo's hidden and maintenance-only Google Drive backup sections in Backup & Restore settings (enabled by default; toggleable in Zaxor Settings).",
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
        registerApplied(PatchId.RESTORE_GOOGLE_DRIVE_BACKUP)

        var smlBackupCls: ClassDef? = null
        var zCloudMgrCls: ClassDef? = null
        val planGetters = HashSet<String>()

        classDefForEach { cls ->
            if (cls.usesStrings("AUTO_BACKUP_PENDING_TIME", "SMLBackupManager", "BACKUP_RESTORE_SKIP_REASON_")) {
                smlBackupCls = cls
            }
            if (cls.usesStrings("?e2esession=", "&version=", "SMLZCloud")) {
                zCloudMgrCls = cls
            }
            for (m in cls.methods) {
                if ((m.accessFlags and AccessFlags.STATIC.value) != 0 && m.parameterTypes.isEmpty() && m.returnType == "I") {
                    val hasPlan = m.implementation?.instructions?.any { ins ->
                        ((ins as? ReferenceInstruction)?.reference as? StringReference)?.string ==
                            "ZALO_CLOUD_SUBSCRIPTION_PLAN_"
                    } == true
                    if (hasPlan) planGetters += "${cls.type}->${m.name}()I"
                }
            }
        }

        // Gate 1: SMLBackupManager old Google Drive backup section visibility (()Z using literals 2, 3).
        val backupCls = checkNotNull(smlBackupCls) { "SMLBackupManager class not found" }
        val oldGate = mutableClassDefBy(backupCls.type).methods.single { m ->
            m.parameterTypes.isEmpty() && m.returnType == "Z" &&
                (m.accessFlags and AccessFlags.STATIC.value) == 0 &&
                m.implementation?.instructions?.let { insns ->
                    val lits = insns.mapNotNull { (it as? WideLiteralInstruction)?.wideLiteral }.toSet()
                    2L in lits && 3L in lits
                } == true
        }
        check(oldGate.implementation!!.registerCount >= 2) {
            "SMLBackupManager oldGate lacks free local register v0: regs=${oldGate.implementation!!.registerCount}"
        }
        oldGate.addInstructionsWithLabels(
            0,
            """
                invoke-static {}, $ZAXOR_EXTRAS->isRestoreGoogleDriveBackupEnabled()Z
                move-result v0
                if-eqz v0, :zaxor_drive_old_orig
                const/4 v0, 0x1
                return v0
            """.trimIndent(),
            ExternalLabel("zaxor_drive_old_orig", oldGate.implementation!!.instructions.first()),
        )

        // Gate 2: SMLZCloudManager static ()Z method delegating to static ()Z reading ZALO_CLOUD_SUBSCRIPTION_PLAN_.
        val zCloudCls = checkNotNull(zCloudMgrCls) { "SMLZCloud manager class not found" }
        val zCloudMutable = mutableClassDefBy(zCloudCls.type)
        val innerPlanCheckers = zCloudMutable.methods.filter { m ->
            (m.accessFlags and AccessFlags.STATIC.value) != 0 && m.parameterTypes.isEmpty() && m.returnType == "Z" &&
                m.implementation?.instructions?.any { ins ->
                    val ref = (ins as? ReferenceInstruction)?.reference as? MethodReference
                    ref != null && "${ref.definingClass}->${ref.name}()${ref.returnType}" in planGetters
                } == true &&
                m.implementation?.instructions?.any { ins ->
                    val ref = (ins as? ReferenceInstruction)?.reference as? MethodReference
                    ref != null && ref.definingClass == zCloudCls.type && ref.parameterTypes.isEmpty() && ref.returnType == "Z"
                } == true
        }.map { it.name }.toSet()

        val newGate = zCloudMutable.methods.single { m ->
            (m.accessFlags and AccessFlags.STATIC.value) != 0 && m.parameterTypes.isEmpty() && m.returnType == "Z" &&
                m.name !in innerPlanCheckers &&
                m.implementation?.instructions?.any { ins ->
                    val ref = (ins as? ReferenceInstruction)?.reference as? MethodReference
                    ref != null && ref.definingClass == zCloudCls.type && ref.name in innerPlanCheckers
                } == true
        }
        check(newGate.implementation!!.registerCount >= 1) {
            "SMLZCloudManager newGate lacks free local register v0: regs=${newGate.implementation!!.registerCount}"
        }
        newGate.addInstructionsWithLabels(
            0,
            """
                invoke-static {}, $ZAXOR_EXTRAS->isRestoreGoogleDriveBackupEnabled()Z
                move-result v0
                if-eqz v0, :zaxor_drive_new_orig
                const/4 v0, 0x1
                return v0
            """.trimIndent(),
            ExternalLabel("zaxor_drive_new_orig", newGate.implementation!!.instructions.first()),
        )

        registerHooks(PatchId.RESTORE_GOOGLE_DRIVE_BACKUP, oldGate, newGate)
        attachZaxorSettings("attachRestoreGoogleDriveBackup")
    }
}
