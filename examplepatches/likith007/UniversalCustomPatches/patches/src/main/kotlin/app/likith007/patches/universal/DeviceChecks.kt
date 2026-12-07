package app.likith007.patches.universal

import app.likith007.patches.shared.SETTINGS_CLASSES
import app.likith007.patches.shared.constStringValue
import app.likith007.patches.shared.constantInstruction
import app.likith007.patches.shared.isInvoke
import app.likith007.patches.shared.isReturn
import app.likith007.patches.shared.methodReference
import app.likith007.patches.shared.resultRegister
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.instructions
import app.morphe.patcher.extensions.InstructionExtensions.instructionsOrNull
import app.morphe.patcher.patch.classDefByStrings
import app.morphe.patcher.patch.mutableClassDefBy
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.Instruction

internal fun bypassSettingsReads(settingNames: Set<String>, forcedValue: Int) {
    val classes = settingNames
        .flatMap { classDefByStrings(it) }
        .distinctBy { it.type }

    classes.forEach { classDef ->
        val mutableClass = mutableClassDefBy(classDef)

        mutableClass.methods.forEach { method ->
            val instructions = method.instructionsOrNull ?: return@forEach
            val resultIndexes = findSettingResultIndexes(instructions, settingNames)

            // Patch from the end so earlier instruction indexes stay valid.
            resultIndexes.asReversed().forEach { resultIndex ->
                val register = method.instructions[resultIndex].resultRegister()
                method.addInstructions(
                    resultIndex + 1,
                    constantInstruction(register, forcedValue),
                )
            }
        }
    }
}

private fun findSettingResultIndexes(
    instructions: List<Instruction>,
    settingNames: Set<String>,
): List<Int> {
    val resultIndexes = mutableSetOf<Int>()

    instructions.forEachIndexed { index, instruction ->
        val settingName = instruction.constStringValue() ?: return@forEachIndexed
        if (settingName !in settingNames) return@forEachIndexed

        var nextIndex = index + 1
        while (nextIndex < instructions.size) {
            val next = instructions[nextIndex]

            // The setting name is passed to the first invoke after it. Stop at another
            // string or a return so an unrelated Settings.getInt() further away is ignored.
            if (next.constStringValue() != null || next.isReturn()) break

            if (next.isInvoke()) {
                val calledMethod = next.methodReference()
                if (calledMethod != null &&
                    calledMethod.definingClass in SETTINGS_CLASSES &&
                    calledMethod.name == "getInt" &&
                    calledMethod.returnType == "I"
                ) {
                    val resultIndex = nextIndex + 1
                    if (resultIndex < instructions.size &&
                        instructions[resultIndex].opcode == Opcode.MOVE_RESULT
                    ) {
                        resultIndexes += resultIndex
                    }
                }
                break
            }

            nextIndex++
        }
    }

    return resultIndexes.toList()
}
