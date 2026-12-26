package app.morphe.patches.shared.extension.app.morphe.patcher.util.proxy.mutableTypes

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod
import app.morphe.patches.shared.Type
import app.morphe.patches.shared.morphe.java.lang.Integer
import app.morphe.patches.shared.morphe.java.lang.Object
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.builder.instruction.BuilderInstruction11x
import com.android.tools.smali.dexlib2.builder.instruction.BuilderInstruction31i
import com.android.tools.smali.dexlib2.builder.instruction.BuilderInstruction35c
import com.android.tools.smali.dexlib2.immutable.reference.ImmutableMethodReference

private const val RETURN_TYPE_MISMATCH = "Mismatch between override type and Method return type"

fun MutableMethod.returnBoxedIntegerEarly(value: Int) {
    check(returnType == Integer.toString() || returnType == Object.toString()) {
        RETURN_TYPE_MISMATCH
    }

    addInstructions(
        0,
        listOf(
            BuilderInstruction31i(Opcode.CONST, 0, value),
            BuilderInstruction35c(
                Opcode.INVOKE_STATIC,
                1,
                0,
                0,
                0,
                0,
                0,
                ImmutableMethodReference(
                    Integer.toString(),
                    "valueOf",
                    listOf(Type.int),
                    Integer.toString(),
                ),
            ),
            BuilderInstruction11x(Opcode.MOVE_RESULT_OBJECT, 0),
            BuilderInstruction11x(Opcode.RETURN_OBJECT, 0),
        ),
    )
}
