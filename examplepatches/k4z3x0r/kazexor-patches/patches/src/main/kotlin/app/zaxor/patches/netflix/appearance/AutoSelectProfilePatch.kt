/*
 * KazeXor Patches — Copyright (C) 2026 k4z3x0r (https://github.com/k4z3x0r/kazexor-patches)
 * SPDX-License-Identifier: GPL-3.0-or-later
 *
 * Subject to GPL-3.0 Section 7(b) & 7(c) additional terms in NOTICE:
 * Any redistribution, fork, or derivative work MUST preserve this notice
 * and visibly credit https://github.com/k4z3x0r/kazexor-patches.
 */
// patches/src/main/kotlin/app/zaxor/patches/netflix/appearance/AutoSelectProfilePatch.kt
// Kotlin / Morphe Patcher 2.7 (JVM 11, Android API 26) / Auto-select saved profile on startup

package app.zaxor.patches.netflix.appearance

import app.morphe.patcher.extensions.InstructionExtensions.addInstruction
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.booleanOption
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.patch.classDefForEach
import app.morphe.patcher.patch.mutableClassDefBy
import app.zaxor.patches.netflix.settings.netflixSettingsMenuPatch
import app.zaxor.patches.netflix.shared.NetflixConstants.CATEGORY_APPEARANCE
import app.zaxor.patches.netflix.shared.NetflixConstants.COMPATIBILITY_NETFLIX
import app.zaxor.patches.netflix.shared.NetflixConstants.EXTENSION_FILE
import app.zaxor.patches.netflix.shared.NetflixConstants.EXTENSION_PREFIX
import app.zaxor.patches.netflix.shared.NetflixConstants.RUNTIME_CLASS
import app.zaxor.patches.netflix.shared.NetflixFeatureId
import app.zaxor.patches.netflix.shared.applyNetflixDefault
import app.zaxor.patches.netflix.shared.markNetflixFeatureApplied
import app.zaxor.patches.netflix.shared.stringConstantOrNull
import app.zaxor.patches.netflix.shared.stringConstants
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.FiveRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.instruction.RegisterRangeInstruction
import com.android.tools.smali.dexlib2.iface.reference.MethodReference

@Suppress("unused")
val autoSelectProfilePatch = bytecodePatch(
    name = "Auto-select profile",
    description = "Remembers your chosen profile and automatically skips the \"Who's Watching?\" profile gate on cold startup (skips PIN-locked profiles). [Toggle in Settings: Live]",
    default = false,
) {
    category(CATEGORY_APPEARANCE)
    compatibleWith(COMPATIBILITY_NETFLIX)
    dependsOn(netflixSettingsMenuPatch)
    extendWith(EXTENSION_FILE)

    val coldLaunchOnly by booleanOption(
        key = "coldLaunchOnly",
        default = true,
        title = "Cold launch only",
        description = "Only auto-select on the first profile gate after launch so manual Switch Profile still works.",
        required = true,
    )

    execute {
        markNetflixFeatureApplied(NetflixFeatureId.AUTO_SELECT_PROFILE)
        applyNetflixDefault("nf_auto_profile_cold_only", (coldLaunchOnly == true).toString())

        var boundHooked = 0
        var clickHooked = 0
        val hookedLambdaClasses = mutableSetOf<String>()

        classDefForEach { cls ->
            if (cls.type.startsWith(EXTENSION_PREFIX)) return@classDefForEach
            for (m in cls.methods) {
                val impl = m.implementation ?: continue
                val strings = m.stringConstants()
                if ("promo_profile_gate_profile" !in strings || "promo_profile_gate_kids_profile" !in strings) {
                    continue
                }
                val mutMethod = mutableClassDefBy(cls.type).methods.first {
                    it.name == m.name && it.parameterTypes == m.parameterTypes && it.returnType == m.returnType
                }
                val insns = mutMethod.implementation!!.instructions.toList()
                val tagIdx = insns.indexOfFirst { it.stringConstantOrNull() == "promo_profile_gate_profile" }
                if (tagIdx <= 0) continue

                // Walk backward from promo_profile_gate_profile to find the Compose onClick lambda <init>
                var initIdx = -1
                var lambdaType: String? = null
                var lambdaReg = -1
                for (i in (tagIdx - 1) downTo maxOf(0, tagIdx - 45)) {
                    val ins = insns[i]
                    if (ins.opcode != Opcode.INVOKE_DIRECT && ins.opcode != Opcode.INVOKE_DIRECT_RANGE) continue
                    val ref = (ins as? ReferenceInstruction)?.reference as? MethodReference ?: continue
                    if (ref.name != "<init>" || ref.parameterTypes.size < 4) continue
                    val defCls = classDefByOrNull(ref.definingClass) ?: continue
                    val hasInvokeZero = defCls.methods.any {
                        !AccessFlags.STATIC.isSet(it.accessFlags) &&
                            it.parameterTypes.isEmpty() &&
                            it.returnType == "Ljava/lang/Object;" &&
                            it.implementation != null
                    }
                    if (!hasInvokeZero) continue
                    val reg = when (ins) {
                        is FiveRegisterInstruction -> ins.registerC
                        is RegisterRangeInstruction -> ins.startRegister
                        else -> -1
                    }
                    if (reg >= 0) {
                        initIdx = i
                        lambdaType = ref.definingClass
                        lambdaReg = reg
                        break
                    }
                }
                if (initIdx < 0 || lambdaType == null || lambdaReg < 0) continue

                mutMethod.addInstruction(
                    initIdx + 1,
                    "invoke-static/range { v$lambdaReg .. v$lambdaReg }, $RUNTIME_CLASS->onProfileTileBound(Ljava/lang/Object;)V",
                )
                boundHooked++

                if (hookedLambdaClasses.add(lambdaType)) {
                    val mutLambda = mutableClassDefBy(lambdaType)
                    val invokeZero = mutLambda.methods.firstOrNull {
                        !AccessFlags.STATIC.isSet(it.accessFlags) &&
                            it.parameterTypes.isEmpty() &&
                            it.returnType == "Ljava/lang/Object;" &&
                            it.implementation != null
                    }
                    if (invokeZero != null) {
                        invokeZero.addInstruction(
                            0,
                            "invoke-static/range { p0 .. p0 }, $RUNTIME_CLASS->onProfileTileClicked(Ljava/lang/Object;)V",
                        )
                        clickHooked++
                    }
                }
            }
        }

        if (boundHooked == 0 || clickHooked == 0) {
            throw PatchException("Netflix profile gate Compose tile hook not found (bound=$boundHooked, click=$clickHooked)")
        }
    }
}
