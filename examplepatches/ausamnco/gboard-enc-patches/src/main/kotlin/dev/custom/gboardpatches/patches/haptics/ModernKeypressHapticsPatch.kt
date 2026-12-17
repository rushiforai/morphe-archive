package dev.custom.gboardpatches.patches.haptics

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.patch.resourcePatch
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import dev.custom.gboardpatches.patches.shared.EncarnianSettingsHubRegistry
import dev.custom.gboardpatches.patches.shared.EncarnianSettingsSection
import dev.custom.gboardpatches.patches.shared.GboardCompatibility
import dev.custom.gboardpatches.patches.shared.encarnianSettingsHubPatch
import dev.custom.gboardpatches.patches.shared.gboardSettingsUiBridgePatch

private const val UI_BRIDGE_CLASS = "Ldev/custom/gboardpatches/ui/GlideTrailPreferences;"

internal val modernKeypressHapticsSettingsPatch = resourcePatch(
    description = "Registers Modern Keypress Haptics toggle under Encarnian Patches -> Haptics."
) {
    compatibleWith(GboardCompatibility.GBOARD)
    dependsOn(encarnianSettingsHubPatch)

    execute {
        EncarnianSettingsHubRegistry.register(EncarnianSettingsSection.MODERN_HAPTICS)
    }
}

/**
 * Enables modern Android VibrationEffect.Composition (PRIMITIVE_CLICK) keypress haptics on
 * supported API 30+ devices by dynamically overriding the vibration_effect_min_sdk check inside
 * PressEffectPlayerImpl.k(Vibrator)Z.
 *
 * Unlike static flag patches that overwrite the 1024L constant in <clinit>, hooking k(Vibrator)Z
 * directly makes the feature live-toggleable in Encarnian Patches -> Haptics and 100% conflict-free
 * when stacked alongside third-party keypress vibration intensity patches.
 */
val modernKeypressHapticsPatch = bytecodePatch(
    name = "Modern Keypress Haptics",
    description = "Enables crisp Android VibrationEffect primitives (PRIMITIVE_CLICK) on supported devices for keypress and backspace haptics, with a live toggle under Encarnian Patches.",
    default = true
) {
    compatibleWith(GboardCompatibility.GBOARD)
    dependsOn(modernKeypressHapticsSettingsPatch, gboardSettingsUiBridgePatch)

    execute {
        val implClass = PressEffectPlayerHapticFingerprint.classDef

        // 1. Cache Context from PressEffectPlayerImpl.<init>(Context, ...) so runtime reads never rely on reflection
        val ctorWithContext = implClass.methods.firstOrNull { m ->
            m.name == "<init>" &&
                m.parameterTypes.any { it.toString() == "Landroid/content/Context;" } &&
                m.implementation != null
        }
        if (ctorWithContext != null) {
            val instrs = ctorWithContext.implementation!!.instructions.toList()
            val superType = implClass.superclass ?: "Ljava/lang/Object;"
            val superInitIdx = instrs.indexOfFirst { ins ->
                ins.opcode == Opcode.INVOKE_DIRECT &&
                    ((ins as? ReferenceInstruction)?.reference as? MethodReference)?.let { mr ->
                        mr.name == "<init>" && (mr.definingClass == superType || mr.definingClass == implClass.type)
                    } == true
            }
            val ctxParamPos = ctorWithContext.parameterTypes.indexOfFirst {
                it.toString() == "Landroid/content/Context;"
            }
            if (superInitIdx >= 0 && ctxParamPos >= 0) {
                val paramReg = "p${ctxParamPos + 1}"
                val totalRegs = ctorWithContext.implementation!!.registerCount
                val paramOffset = totalRegs - (1 + ctorWithContext.parameterTypes.sumOf {
                    val t = it.toString()
                    if (t == "J" || t == "D") 2 else 1
                })
                val absReg = paramOffset + 1 + ctorWithContext.parameterTypes.take(ctxParamPos).sumOf {
                    val t = it.toString()
                    if (t == "J" || t == "D") 2 else 1
                }
                val invokeLine = if (absReg < 16) {
                    "invoke-static {$paramReg}, $UI_BRIDGE_CLASS->rememberContext(Landroid/content/Context;)V"
                } else {
                    "invoke-static/range {$paramReg .. $paramReg}, $UI_BRIDGE_CLASS->rememberContext(Landroid/content/Context;)V"
                }
                ctorWithContext.addInstructions(superInitIdx + 1, invokeLine)
            }
        }

        // 2. Locate PressEffectPlayerImpl's primitive-support check method (Vibrator)Z
        //    Matches SDK_INT + Long.longValue() + Vibrator.areAllPrimitivesSupported([I)Z
        //    (handling both direct virtual calls and R8 $$ExternalSyntheticApiModelOutline0 static wrappers).
        val primitiveCheckMethod = implClass.methods.firstOrNull { m ->
            m.returnType == "Z" &&
                m.parameterTypes.size == 1 &&
                m.parameterTypes[0].toString() == "Landroid/os/Vibrator;" &&
                m.implementation?.instructions?.let { instrs ->
                    val callsPrimitives = instrs.any { ins ->
                        val mr = (ins as? ReferenceInstruction)?.reference as? MethodReference
                            ?: return@any false
                        val directCall = ins.opcode == Opcode.INVOKE_VIRTUAL &&
                            mr.definingClass == "Landroid/os/Vibrator;" &&
                            mr.name == "areAllPrimitivesSupported"
                        val outlinedCall = ins.opcode == Opcode.INVOKE_STATIC &&
                            mr.returnType == "Z" &&
                            mr.parameterTypes.size == 2 &&
                            mr.parameterTypes[0].toString() == "Landroid/os/Vibrator;" &&
                            mr.parameterTypes[1].toString() == "[I"
                        directCall || outlinedCall
                    }
                    val callsLongValue = instrs.any { ins ->
                        ins.opcode == Opcode.INVOKE_VIRTUAL &&
                            ((ins as? ReferenceInstruction)?.reference as? MethodReference)?.let { mr ->
                                mr.definingClass == "Ljava/lang/Long;" &&
                                    mr.name == "longValue"
                            } == true
                    }
                    callsPrimitives && callsLongValue
                } == true
        } ?: error("Could not locate PressEffectPlayerImpl primitive-support check method (Vibrator)Z on ${implClass.type}")

        val instrs = primitiveCheckMethod.implementation!!.instructions.toList()
        val longValueIdx = instrs.indexOfFirst { ins ->
            ins.opcode == Opcode.INVOKE_VIRTUAL &&
                ((ins as? ReferenceInstruction)?.reference as? MethodReference)?.let { mr ->
                    mr.definingClass == "Ljava/lang/Long;" && mr.name == "longValue"
                } == true
        }
        if (longValueIdx < 0 || longValueIdx + 1 >= instrs.size) {
            error("Could not locate Long.longValue() inside ${implClass.type}->${primitiveCheckMethod.name}")
        }

        val moveResultWide = instrs[longValueIdx + 1]
        if (moveResultWide.opcode != Opcode.MOVE_RESULT_WIDE) {
            error("Expected MOVE_RESULT_WIDE after Long.longValue() in ${implClass.type}->${primitiveCheckMethod.name}, got ${moveResultWide.opcode}")
        }

        val regA = (moveResultWide as OneRegisterInstruction).registerA
        val invokeCall = if (regA < 15) {
            "invoke-static {v$regA, v${regA + 1}}, $UI_BRIDGE_CLASS->overrideVibrationMinSdk(J)J"
        } else {
            "invoke-static/range {v$regA .. v${regA + 1}}, $UI_BRIDGE_CLASS->overrideVibrationMinSdk(J)J"
        }

        primitiveCheckMethod.addInstructions(
            longValueIdx + 2,
            """
            $invokeCall
            move-result-wide v$regA
            """.trimIndent()
        )
    }
}
