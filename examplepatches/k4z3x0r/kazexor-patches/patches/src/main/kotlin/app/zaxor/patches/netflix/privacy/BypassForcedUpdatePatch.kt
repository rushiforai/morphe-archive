/*
 * KazeXor Patches — Copyright (C) 2026 k4z3x0r (https://github.com/k4z3x0r/kazexor-patches)
 * SPDX-License-Identifier: GPL-3.0-or-later
 *
 * Subject to GPL-3.0 Section 7(b) & 7(c) additional terms in NOTICE:
 * Any redistribution, fork, or derivative work MUST preserve this notice
 * and visibly credit https://github.com/k4z3x0r/kazexor-patches.
 */
// patches/src/main/kotlin/app/zaxor/patches/netflix/privacy/BypassForcedUpdatePatch.kt
// Kotlin / Morphe Patcher 2.7 (JVM 11, Android API 26) / Bypass forced update & app expiration

package app.zaxor.patches.netflix.privacy

import app.morphe.patcher.extensions.InstructionExtensions.addInstructionsWithLabels
import app.morphe.patcher.extensions.InstructionExtensions.getInstruction
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.util.smali.ExternalLabel
import app.zaxor.patches.netflix.settings.netflixSettingsMenuPatch
import app.zaxor.patches.netflix.shared.NetflixConstants.CATEGORY_PRIVACY
import app.zaxor.patches.netflix.shared.NetflixConstants.COMPATIBILITY_NETFLIX
import app.zaxor.patches.netflix.shared.NetflixConstants.EXTENSION_FILE
import app.zaxor.patches.netflix.shared.NetflixConstants.EXTENSION_PREFIX
import app.zaxor.patches.netflix.shared.NetflixConstants.RUNTIME_CLASS
import app.zaxor.patches.netflix.shared.NetflixFeatureId
import app.zaxor.patches.netflix.shared.markNetflixFeatureApplied
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.reference.FieldReference

@Suppress("unused")
val bypassForcedUpdatePatch = bytecodePatch(
    name = "Bypass forced update",
    description = "Prevents Netflix from blocking playback or forcing an app upgrade via DeviceConfigData appMinVersion / maxAppLifeDays. [Toggle in Settings: Live]",
    default = true,
) {
    category(CATEGORY_PRIVACY)
    compatibleWith(COMPATIBILITY_NETFLIX)
    dependsOn(netflixSettingsMenuPatch)
    extendWith(EXTENSION_FILE)

    execute {
        markNetflixFeatureApplied(NetflixFeatureId.BYPASS_FORCED_UPDATE)

        var configType: String? = null
        classDefForEach { cls ->
            if (cls.fields.any { it.name == "appMinVersion" } &&
                cls.fields.any { it.name == "maxAppLifeDays" }
            ) {
                configType = cls.type
            }
        }
        val targetConfigType = configType
            ?: throw PatchException("Netflix DeviceConfigData (appMinVersion/maxAppLifeDays) not found")

        var patchedCount = 0
        var labelId = 0

        classDefForEach { cls ->
            if (cls.type.startsWith(EXTENSION_PREFIX)) return@classDefForEach

            val matchingMethods = cls.methods.filter { m ->
                if (m.parameterTypes.isNotEmpty()) return@filter false
                val impl = m.implementation ?: return@filter false
                if (m.returnType != "Z" && m.returnType != "I") return@filter false
                impl.instructions.any { ins ->
                    ins.opcode == Opcode.IGET &&
                        ((ins as? ReferenceInstruction)?.reference as? FieldReference)?.let { f ->
                            f.definingClass == targetConfigType &&
                                (f.name == "appMinVersion" || f.name == "appRecommendedVersion" || f.name == "maxAppLifeDays")
                        } == true
                }
            }
            if (matchingMethods.isEmpty()) return@classDefForEach

            val mutableCls = mutableClassDefBy(cls)
            for (orig in matchingMethods) {
                val method = mutableCls.methods.first {
                    it.name == orig.name && it.parameterTypes == orig.parameterTypes && it.returnType == orig.returnType
                }
                val insns = method.implementation!!.instructions.toList()
                val readsMaxLife = insns.any { ins ->
                    ins.opcode == Opcode.IGET &&
                        ((ins as? ReferenceInstruction)?.reference as? FieldReference)?.name == "maxAppLifeDays"
                }

                for (i in insns.indices.reversed()) {
                    val ins = insns[i]
                    if (ins.opcode != Opcode.RETURN) continue
                    val reg = (ins as OneRegisterInstruction).registerA
                    if (reg >= 16) continue
                    val lbl = "zaxor_fu_keep_${labelId++}"
                    val overrideConst = if (readsMaxLife && method.returnType == "I") {
                        "const v$reg, 0x7fffffff"
                    } else {
                        "const/4 v$reg, 0x0"
                    }
                    val tmpReg = if (reg == 0) 1 else 0
                    if (method.implementation!!.registerCount < 2) continue

                    method.addInstructionsWithLabels(
                        i,
                        """
                            invoke-static {}, $RUNTIME_CLASS->shouldBypassForcedUpdate()Z
                            move-result v$tmpReg
                            if-eqz v$tmpReg, :$lbl
                            $overrideConst
                        """.trimIndent(),
                        ExternalLabel(lbl, method.getInstruction(i)),
                    )
                    patchedCount++
                }
            }
        }

        if (patchedCount == 0) {
            throw PatchException("Netflix forced-update reader methods not found")
        }
    }
}
