package app.zaxor.patches.maps.misc

import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.bytecodePatch
import app.zaxor.patches.maps.shared.Constants.COMPATIBILITY_MAPS
import app.zaxor.patches.maps.shared.addInstructionsAtLabel
import app.zaxor.patches.maps.ui.activityContextHookPatch
import app.zaxor.patches.maps.ui.markZaxorPatched
import app.zaxor.patches.maps.ui.ownExtensionClass
import app.zaxor.patches.maps.ui.sharedExtensionPatch
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.Method
import com.android.tools.smali.dexlib2.iface.instruction.FiveRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.Instruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.instruction.RegisterRangeInstruction
import com.android.tools.smali.dexlib2.iface.reference.MethodReference

private const val CLEAN_SHARE = "Lapp/zaxor/extension/maps/MapsCleanShare;"
private const val INTENT_TYPE = "Landroid/content/Intent;"

private fun Instruction.isCreateChooser(): Boolean {
    if (opcode != Opcode.INVOKE_STATIC && opcode != Opcode.INVOKE_STATIC_RANGE) return false
    val ref = (this as? ReferenceInstruction)?.reference as? MethodReference ?: return false
    return ref.definingClass == INTENT_TYPE && ref.name == "createChooser" &&
        ref.parameterTypes.firstOrNull()?.toString() == INTENT_TYPE
}

/**
 * Original Zaxor Feature: Strips Google Maps tracking query parameters (`g_st`, `entry`, `coh`,
 * `g_ep`, `utm_*`, `fbclid`, `gclid`) from shared links before Android's share sheet opens.
 * Toggleable live in Customization Hub (default ON).
 */
@Suppress("unused")
val cleanShareLinksPatch = bytecodePatch(
    name = "Clean shared Maps links",
    description = "Automatically strips tracking parameters (g_st, entry, coh, g_ep, utm_*, etc.) from outgoing " +
        "Google Maps share links before opening Android's share sheet. Toggleable live in Customization.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_MAPS)
    dependsOn(sharedExtensionPatch, activityContextHookPatch)

    execute {
        val work = mutableListOf<Pair<String, Method>>()
        classDefForEach { cls ->
            if (ownExtensionClass(cls.type)) return@classDefForEach
            for (m in cls.methods) {
                if (m.implementation?.instructions?.any { it.isCreateChooser() } == true) {
                    work += cls.type to m
                }
            }
        }
        if (work.isEmpty()) throw PatchException("Clean share links: no Intent.createChooser call sites found")

        for ((type, raw) in work) {
            val method = mutableClassDefBy(type).methods.single {
                it.name == raw.name && it.returnType == raw.returnType && it.parameterTypes == raw.parameterTypes
            }
            val code = method.implementation!!.instructions
            for (i in code.indices.reversed()) {
                val insn = code[i]
                if (!insn.isCreateChooser()) continue
                val intentReg = when (insn) {
                    is FiveRegisterInstruction -> insn.registerC
                    is RegisterRangeInstruction -> insn.startRegister
                    else -> continue
                }
                val invoke = if (intentReg <= 15) {
                    "invoke-static { v$intentReg }, $CLEAN_SHARE->sanitizeIntent($INTENT_TYPE)$INTENT_TYPE"
                } else {
                    "invoke-static/range { v$intentReg .. v$intentReg }, $CLEAN_SHARE->sanitizeIntent($INTENT_TYPE)$INTENT_TYPE"
                }
                method.addInstructionsAtLabel(i, invoke)
            }
        }

        markZaxorPatched("cleanSharePatched")
    }
}
