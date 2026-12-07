package app.likith007.patches.shared

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.instructionsOrNull
import app.morphe.patcher.patch.classDefForEach
import app.morphe.patcher.patch.mutableClassDefBy
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.ClassDef

/**
 * Forces every app-owned [android.location.Location] mock check to report a real location.
 *
 * Both `isFromMockProvider()` and the newer `isMock()` are matched because apps commonly
 * call an SDK compatibility wrapper that forwards to one of them.
 */
internal fun hideMockLocationChecks() {
    val classes = mutableListOf<ClassDef>()

    classDefForEach { classDef ->
        val hasMockLocationCheck = classDef.methods.any { method ->
            method.implementation?.instructions?.any { instruction ->
                instruction.isMockLocationCall()
            } == true
        }

        if (hasMockLocationCheck) classes += classDef
    }

    classes.forEach { classDef ->
        val mutableClass = mutableClassDefBy(classDef)

        mutableClass.methods.forEach { method ->
            val instructions = method.instructionsOrNull ?: return@forEach
            val checkIndexes = instructions.indices.filter { index ->
                instructions[index].isMockLocationCall()
            }

            // Patch from the end so earlier instruction indexes stay valid.
            checkIndexes.asReversed().forEach { checkIndex ->
                val resultIndex = checkIndex + 1
                if (resultIndex < instructions.size) {
                    val result = instructions[resultIndex]
                    if (result.opcode == Opcode.MOVE_RESULT) {
                        val register = result.resultRegister()
                        method.addInstructions(
                            resultIndex + 1,
                            constantInstruction(register, 0),
                        )
                    }
                }
            }
        }
    }
}
