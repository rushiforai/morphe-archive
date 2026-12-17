package dev.custom.gboardpatches.patches.enterkey

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.replaceInstruction
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.patch.resourcePatch
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.ClassDef
import com.android.tools.smali.dexlib2.iface.Method
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.instruction.WideLiteralInstruction
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import dev.custom.gboardpatches.patches.shared.EncarnianSettingsHubRegistry
import dev.custom.gboardpatches.patches.shared.EncarnianSettingsSection
import dev.custom.gboardpatches.patches.shared.GboardCompatibility
import dev.custom.gboardpatches.patches.shared.encarnianSettingsHubPatch
import dev.custom.gboardpatches.patches.shared.gboardSettingsUiBridgePatch

private const val UI_BRIDGE_CLASS = "Ldev/custom/gboardpatches/ui/GlideTrailPreferences;"
private const val SHOW_ONE_HANDED_MODE_SWITCH_STATE = 0x800000000L

internal val disableOneHandedEnterSettingsPatch = resourcePatch(
    description = "Registers Disable One-Handed Mode on Long-Press Enter toggle under Encarnian Patches -> Enter Key."
) {
    compatibleWith(GboardCompatibility.GBOARD)
    dependsOn(encarnianSettingsHubPatch)

    execute {
        EncarnianSettingsHubRegistry.register(EncarnianSettingsSection.DISABLE_ONE_HANDED_ENTER)
    }
}

/**
 * Prevents long-pressing the Enter key from switching Gboard into one-handed mode by clearing
 * Gboard's SHOW_ONE_HANDED_MODE_SWITCH keyboard-state bit (0x800000000L) when enabled under
 * Encarnian Patches -> Enter Key.
 *
 * One-handed mode remains fully accessible from the top toolbar and Gboard settings.
 */
val disableOneHandedEnterPatch = bytecodePatch(
    name = "Disable One-Handed Mode on Long-Press Enter",
    description = "Prevents long-pressing the Enter key from triggering one-handed mode while keeping toolbar and settings one-handed mode working (live toggleable under Encarnian Patches).",
    default = true
) {
    compatibleWith(GboardCompatibility.GBOARD)
    dependsOn(disableOneHandedEnterSettingsPatch, gboardSettingsUiBridgePatch)

    execute {
        var matchedClass: ClassDef? = null
        var matchedMethod: Method? = null

        classDefForEach { cls ->
            if (matchedMethod != null) return@classDefForEach
            for (m in cls.methods) {
                if (m.returnType != "J") continue
                if (m.parameterTypes.size != 2) continue
                if (m.parameterTypes[1].toString() != "Landroid/view/inputmethod/EditorInfo;") continue
                val instrs = m.implementation?.instructions ?: continue
                val loadsFlag = instrs.any { ins ->
                    ins.opcode == Opcode.CONST_WIDE &&
                        (ins as? WideLiteralInstruction)?.wideLiteral == SHOW_ONE_HANDED_MODE_SWITCH_STATE
                }
                if (loadsFlag) {
                    matchedClass = cls
                    matchedMethod = m
                    return@classDefForEach
                }
            }
        }

        val ownerDef = matchedClass
            ?: error("Could not locate Gboard keyboard-state helper emitting SHOW_ONE_HANDED_MODE_SWITCH (0x800000000L)")
        val targetDef = matchedMethod!!

        val mutableOwner = mutableClassDefBy(ownerDef.type)

        // 1. Cache Context from owner's <init>(Context, ...) so runtime pref checks never rely on reflection
        val ctorWithContext = mutableOwner.methods.firstOrNull { m ->
            m.name == "<init>" &&
                m.parameterTypes.any { it.toString() == "Landroid/content/Context;" } &&
                m.implementation != null
        }
        if (ctorWithContext != null) {
            val instrs = ctorWithContext.implementation!!.instructions.toList()
            val superType = mutableOwner.superclass ?: "Ljava/lang/Object;"
            val superInitIdx = instrs.indexOfFirst { ins ->
                ins.opcode == Opcode.INVOKE_DIRECT &&
                    ((ins as? ReferenceInstruction)?.reference as? MethodReference)?.let { mr ->
                        mr.name == "<init>" && (mr.definingClass == superType || mr.definingClass == mutableOwner.type)
                    } == true
            }
            val ctxParamPos = ctorWithContext.parameterTypes.indexOfFirst {
                it.toString() == "Landroid/content/Context;"
            }
            if (superInitIdx >= 0 && ctxParamPos >= 0) {
                val paramReg = "p${ctxParamPos + 1}"
                val totalRegs = ctorWithContext.implementation!!.registerCount
                val paramSlots = 1 + ctorWithContext.parameterTypes.sumOf {
                    val t = it.toString()
                    if (t == "J" || t == "D") 2 else 1
                }
                val absReg = (totalRegs - paramSlots) + 1 + ctorWithContext.parameterTypes.take(ctxParamPos).sumOf {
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

        // 2. Filter SHOW_ONE_HANDED_MODE_SWITCH at every RETURN_WIDE (descending order preserves branch labels)
        val targetMethod = mutableOwner.methods.first {
            it.name == targetDef.name &&
                it.returnType == targetDef.returnType &&
                it.parameterTypes == targetDef.parameterTypes
        }

        val instrs = targetMethod.implementation!!.instructions.toList()
        val returnWideIndices = instrs.indices.filter { instrs[it].opcode == Opcode.RETURN_WIDE }
        if (returnWideIndices.isEmpty()) {
            error("No RETURN_WIDE found in ${ownerDef.type}->${targetDef.name}")
        }

        for (retIdx in returnWideIndices.sortedDescending()) {
            val retReg = (instrs[retIdx] as OneRegisterInstruction).registerA
            val invokeLine = if (retReg < 15) {
                "invoke-static {v$retReg, v${retReg + 1}}, $UI_BRIDGE_CLASS->filterOneHandedEnterFlag(J)J"
            } else {
                "invoke-static/range {v$retReg .. v${retReg + 1}}, $UI_BRIDGE_CLASS->filterOneHandedEnterFlag(J)J"
            }
            targetMethod.replaceInstruction(retIdx, invokeLine)
            targetMethod.addInstructions(
                retIdx + 1,
                """
                move-result-wide v$retReg
                return-wide v$retReg
                """.trimIndent()
            )
        }
    }
}
