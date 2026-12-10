/*
 * KazeXor Patches — Copyright (C) 2026 k4z3x0r (https://github.com/k4z3x0r/kazexor-patches)
 * SPDX-License-Identifier: GPL-3.0-or-later
 *
 * Subject to GPL-3.0 Section 7(b) & 7(c) additional terms in NOTICE:
 * Any redistribution, fork, or derivative work MUST preserve this notice
 * and visibly credit https://github.com/k4z3x0r/kazexor-patches.
 */
// patches/src/main/kotlin/app/zaxor/patches/netflix/ads/BlockUmaPopupsPatch.kt
// Kotlin / Morphe Patcher 2.7 (JVM 11, Android API 26) / Suppress server-pushed UMA promo & upsell dialogs

package app.zaxor.patches.netflix.ads

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.addInstructionsWithLabels
import app.morphe.patcher.extensions.InstructionExtensions.getInstruction
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.booleanOption
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.patch.classDefForEach
import app.morphe.patcher.patch.mutableClassDefBy
import app.morphe.patcher.util.smali.ExternalLabel
import app.zaxor.patches.netflix.settings.netflixSettingsMenuPatch
import app.zaxor.patches.netflix.shared.NetflixConstants.CATEGORY_ADS
import app.zaxor.patches.netflix.shared.NetflixConstants.COMPATIBILITY_NETFLIX
import app.zaxor.patches.netflix.shared.NetflixConstants.EXTENSION_FILE
import app.zaxor.patches.netflix.shared.NetflixConstants.EXTENSION_PREFIX
import app.zaxor.patches.netflix.shared.NetflixConstants.RUNTIME_CLASS
import app.zaxor.patches.netflix.shared.NetflixFeatureId
import app.zaxor.patches.netflix.shared.applyNetflixDefault
import app.zaxor.patches.netflix.shared.markNetflixFeatureApplied
import app.zaxor.patches.netflix.shared.stringConstants
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.reference.MethodReference

@Suppress("unused")
val blockUmaPopupsPatch = bytecodePatch(
    name = "Block UMA promo & upsell popups",
    description = "Suppresses server-pushed UMA promo, survey, and plan-upsell dialogs/banners while preserving critical blocking account alerts unless overridden. [Toggle in Settings: Live]",
    default = false,
) {
    category(CATEGORY_ADS)
    compatibleWith(COMPATIBILITY_NETFLIX)
    dependsOn(netflixSettingsMenuPatch)
    extendWith(EXTENSION_FILE)

    val blockHardUma by booleanOption(
        key = "blockCriticalBlockingUma",
        default = false,
        title = "Also block critical/blocking UMAs",
        description = "When off (recommended), only non-blocking promo/upsell UMAs are suppressed.",
        required = true,
    )

    execute {
        markNetflixFeatureApplied(NetflixFeatureId.BLOCK_UMA_POPUPS)
        applyNetflixDefault("nf_block_hard_uma", (blockHardUma == true).toString())

        var umaUtilsHooked = 0
        var umaDialogHooked = 0

        classDefForEach { cls ->
            if (cls.type.startsWith(EXTENSION_PREFIX)) return@classDefForEach

            // 1. Gate UmaUtils.c(Context, UmaAlert, ...)Z — controls banners, modals, and tooltips
            val isUmaUtils = cls.methods.any { "UmaUtils" in it.stringConstants() } &&
                cls.methods.any { "CONNECT_TO_WHATSAPP" in it.stringConstants() }
            if (isUmaUtils) {
                val mutCls = mutableClassDefBy(cls.type)
                for (m in mutCls.methods) {
                    if (!AccessFlags.STATIC.isSet(m.accessFlags)) continue
                    if (m.returnType != "Z" || m.parameterTypes.size != 3) continue
                    if (m.parameterTypes[0].toString() != "Landroid/content/Context;") continue
                    val impl = m.implementation ?: continue
                    if (impl.registerCount < 5) continue // need v0, v1 free local regs
                    val insns = impl.instructions.toList()
                    for (i in insns.indices.reversed()) {
                        if (insns[i].opcode != Opcode.RETURN) continue
                        val reg = (insns[i] as OneRegisterInstruction).registerA
                        m.addInstructions(
                            i,
                            """
                                move/from16 v0, v$reg
                                move-object/from16 v1, p1
                                invoke-static {v0, v1}, $RUNTIME_CLASS->shouldAllowUmaAlert(ZLjava/lang/Object;)Z
                                move-result v$reg
                            """.trimIndent(),
                        )
                    }
                    umaUtilsHooked++
                }
            }

            // 2. Safety net on UmaDialogFrag.d(NetflixActivity)V posting modal dialog Runnable
            val isUmaDialogFrag = cls.methods.any { "UmaDialogFrag" in it.stringConstants() } &&
                cls.methods.any { "Uma Modal dismissed" in it.stringConstants() }
            if (isUmaDialogFrag) {
                val mutCls = mutableClassDefBy(cls.type)
                for (m in mutCls.methods) {
                    if (AccessFlags.STATIC.isSet(m.accessFlags)) continue
                    if (m.returnType != "V" || m.parameterTypes.size != 1) continue
                    val impl = m.implementation ?: continue
                    if (impl.registerCount <= 2) continue
                    val postsRunnable = impl.instructions.any { ins ->
                        (ins.opcode == Opcode.INVOKE_VIRTUAL || ins.opcode == Opcode.INVOKE_VIRTUAL_RANGE) &&
                            ((ins as? ReferenceInstruction)?.reference as? MethodReference)?.let { ref ->
                                ref.name == "post" && ref.parameterTypes.map { it.toString() } == listOf("Ljava/lang/Runnable;")
                            } == true
                    }
                    if (!postsRunnable) continue
                    m.addInstructionsWithLabels(
                        0,
                        """
                            invoke-static/range { p0 .. p0 }, $RUNTIME_CLASS->shouldBlockUmaDialog(Ljava/lang/Object;)Z
                            move-result v0
                            if-eqz v0, :zaxor_show_uma
                            return-void
                        """.trimIndent(),
                        ExternalLabel("zaxor_show_uma", m.getInstruction(0)),
                    )
                    umaDialogHooked++
                }
            }
        }

        if (umaUtilsHooked == 0 && umaDialogHooked == 0) {
            throw PatchException("Netflix UMA dialog/utils hooks not found")
        }
    }
}
