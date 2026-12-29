package app.sjshb57.patches.tieba.navigation

import app.morphe.patcher.patch.mutableClassDefBy
import app.morphe.patcher.patch.patch
import app.morphe.patcher.util.findMutableMethodOf
import app.morphe.patcher.util.getReference
import app.morphe.patcher.util.returnEarly
import app.sjshb57.patches.shared.compat.AppCompatibilities
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.formats.Instruction22b
import com.android.tools.smali.dexlib2.iface.reference.MethodReference

@Suppress("unused")
val hideStoreTabPatch = patch(
    name = "Hide Store Tab",
    description = "Replaces the store tab with the original bottom post button.",
    default = true
) {
    compatibleWith(AppCompatibilities.BAIDU_TIEBA)
    category("Navigation")

    execute {
        val helper = mutableClassDefBy("Lcom/baidu/tbadk/abtest/UbsABTestHelper;")
        val store = helper.methods.single {
            it.name == "retailStorePage" && it.parameterTypes.isEmpty() && it.returnType == "Z"
        }
        val instructions = checkNotNull(store.implementation).instructions
        val call = instructions.indices.single {
            val ref = instructions[it].getReference<MethodReference>()
            instructions[it].opcode == Opcode.INVOKE_STATIC && ref?.definingClass == helper.type &&
                ref.parameterTypes.isEmpty() && ref.returnType == "Z"
        }
        val publish = checkNotNull(instructions[call].getReference<MethodReference>())
        val result = instructions[call + 1] as OneRegisterInstruction
        val invert = instructions[call + 2] as Instruction22b
        val end = instructions[call + 3] as OneRegisterInstruction
        check(result.opcode == Opcode.MOVE_RESULT && invert.opcode == Opcode.XOR_INT_LIT8 &&
            invert.narrowLiteral == 1 && invert.registerB == result.registerA &&
            end.opcode == Opcode.RETURN && end.registerA == invert.registerA)
        helper.findMutableMethodOf(publish).returnEarly(true)
    }
}
