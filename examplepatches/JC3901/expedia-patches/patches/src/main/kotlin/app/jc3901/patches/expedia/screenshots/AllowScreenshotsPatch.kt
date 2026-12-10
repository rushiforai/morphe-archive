package app.jc3901.patches.expedia.screenshots

import app.jc3901.patches.expedia.shared.Constants.COMPATIBILITY_EXPEDIA
import app.jc3901.patches.expedia.shared.SETTINGS
import app.jc3901.patches.expedia.shared.addSetting
import app.jc3901.patches.expedia.shared.patchSettingsPatch
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.bytecodePatch
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.Method
import com.android.tools.smali.dexlib2.iface.instruction.FiveRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.Instruction
import com.android.tools.smali.dexlib2.iface.instruction.NarrowLiteralInstruction
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.reference.MethodReference

/** WindowManager.LayoutParams.FLAG_SECURE: the screen shows as black in screenshots and recordings. */
private const val FLAG_SECURE = 0x2000

private const val WINDOW = "Landroid/view/Window;"

/** Opcodes that load a constant int into a register. */
private val CONST_OPCODES = setOf(Opcode.CONST_4, Opcode.CONST_16, Opcode.CONST, Opcode.CONST_HIGH16)

private fun Instruction.isWindowFlagsCall(): Boolean {
    if (opcode != Opcode.INVOKE_VIRTUAL) return false
    val reference = (this as ReferenceInstruction).reference as? MethodReference ?: return false
    return reference.definingClass == WINDOW && (reference.name == "addFlags" || reference.name == "setFlags")
}

/**
 * The index of the constant that the flags argument of the Window call at [callIndex] comes from,
 * when it is set just before the call in [instructions] and has FLAG_SECURE in it.
 */
private fun secureFlagConstant(instructions: List<Instruction>, callIndex: Int): Int? {
    // invoke-virtual { window, flags[, mask] }
    val flagsRegister = (instructions[callIndex] as FiveRegisterInstruction).registerD
    for (i in callIndex - 1 downTo maxOf(0, callIndex - 8)) {
        val instruction = instructions[i]
        if (instruction !is OneRegisterInstruction || instruction.registerA != flagsRegister) continue
        // The nearest write to the flags register decides: only a constant with the flag counts.
        if (instruction.opcode !in CONST_OPCODES) return null
        val literal = (instruction as NarrowLiteralInstruction).narrowLiteral
        return if (literal and FLAG_SECURE != 0) i else null
    }
    return null
}

private fun Method.hasSecureFlagCall(): Boolean {
    val instructions = implementation?.instructions?.toList() ?: return false
    return instructions.indices.any { instructions[it].isWindowFlagsCall() && secureFlagConstant(instructions, it) != null }
}

@Suppress("unused")
val allowScreenshotsPatch = bytecodePatch(
    name = "Allow screenshots",
    description = "Lets you take screenshots and record the screen on checkout, payment and car rental pages, " +
            "which the app normally shows as a black image. Useful for keeping your own copy of a booking or " +
            "a price. Can be switched off in Patch settings.",
    default = true
) {
    category("App")
    compatibleWith(COMPATIBILITY_EXPEDIA)

    dependsOn(patchSettingsPatch)

    execute {
        addSetting("allow_screenshots")

        // Screens with your card or booking details call Window.addFlags(FLAG_SECURE) (the web
        // checkout and the car rental pages, among others). Find every such call in the app and
        // take FLAG_SECURE out of the flags it sets (while the switch is on), leaving any other
        // flags as they were.
        val matches = mutableListOf<Pair<String, Method>>()
        classDefForEach { classDef ->
            classDef.methods.filter { it.hasSecureFlagCall() }.forEach { matches += classDef.type to it }
        }
        if (matches.isEmpty()) throw PatchException("Couldn't find where the app blocks screenshots")

        matches.groupBy({ it.first }, { it.second }).forEach { (classType, methods) ->
            val mutableClass = mutableClassDefBy(classType)
            methods.forEach { method ->
                val mutableMethod = mutableClass.methods.first {
                    it.name == method.name && it.parameterTypes == method.parameterTypes &&
                            it.returnType == method.returnType
                }
                // From the end, so the indices still to come stay valid as code is added.
                val instructions = mutableMethod.implementation!!.instructions
                instructions.indices.filter { instructions[it].isWindowFlagsCall() }.reversed().forEach { callIndex ->
                    val constIndex = secureFlagConstant(instructions, callIndex) ?: return@forEach
                    val register = (instructions[constIndex] as OneRegisterInstruction).registerA
                    // Right after the constant: let the switch take FLAG_SECURE out of it.
                    mutableMethod.addInstructions(
                        constIndex + 1,
                        """
                            invoke-static/range { v$register .. v$register }, $SETTINGS->windowFlags(I)I
                            move-result v$register
                        """
                    )
                }
            }
        }
    }
}
