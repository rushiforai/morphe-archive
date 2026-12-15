package app.brokenn.patches.zee5.shared

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.builder.BuilderInstruction
import com.android.tools.smali.dexlib2.builder.instruction.BuilderInstruction10x
import com.android.tools.smali.dexlib2.builder.instruction.BuilderInstruction11n
import com.android.tools.smali.dexlib2.builder.instruction.BuilderInstruction11x
import com.android.tools.smali.dexlib2.builder.instruction.BuilderInstruction21c
import com.android.tools.smali.dexlib2.builder.instruction.BuilderInstruction35c
import com.android.tools.smali.dexlib2.immutable.reference.ImmutableFieldReference
import com.android.tools.smali.dexlib2.immutable.reference.ImmutableMethodReference
import com.android.tools.smali.dexlib2.immutable.reference.ImmutableStringReference
import com.android.tools.smali.dexlib2.immutable.reference.ImmutableTypeReference

internal fun returnVoidInstruction(): BuilderInstruction = BuilderInstruction10x(Opcode.RETURN_VOID)

internal fun returnConstantInstruction(value: Int): List<BuilderInstruction> = listOf(
    BuilderInstruction11n(Opcode.CONST_4, 0, value),
    BuilderInstruction11x(Opcode.RETURN, 0),
)

internal fun returnObjectInstruction(): List<BuilderInstruction> = listOf(
    BuilderInstruction11n(Opcode.CONST_4, 0, 0),
    BuilderInstruction11x(Opcode.RETURN_OBJECT, 0),
)

internal fun returnStaticObjectInstruction(type: String, field: String, fieldType: String): List<BuilderInstruction> = listOf(
    BuilderInstruction21c(Opcode.SGET_OBJECT, 0, ImmutableFieldReference(type, field, fieldType)),
    BuilderInstruction11x(Opcode.RETURN_OBJECT, 0),
)

internal fun returnBoxedInstruction(value: Boolean): List<BuilderInstruction> = listOf(
    BuilderInstruction21c(
        Opcode.SGET_OBJECT, 0,
        ImmutableFieldReference("Ljava/lang/Boolean;", if (value) "TRUE" else "FALSE", "Ljava/lang/Boolean;"),
    ),
    BuilderInstruction11x(Opcode.RETURN_OBJECT, 0),
)

internal fun returnListInstructions(values: List<String>): List<BuilderInstruction> = buildList {
    add(BuilderInstruction21c(Opcode.NEW_INSTANCE, 0, ImmutableTypeReference("Ljava/util/ArrayList;")))
    add(BuilderInstruction35c(Opcode.INVOKE_DIRECT, 1, 0, 0, 0, 0, 0,
        ImmutableMethodReference("Ljava/util/ArrayList;", "<init>", emptyList(), "V")))
    values.forEach { v ->
        add(BuilderInstruction21c(Opcode.CONST_STRING, 1, ImmutableStringReference(v)))
        add(BuilderInstruction35c(Opcode.INVOKE_VIRTUAL, 2, 0, 1, 0, 0, 0,
            ImmutableMethodReference("Ljava/util/ArrayList;", "add", listOf("Ljava/lang/Object;"), "Z")))
    }
    add(BuilderInstruction11x(Opcode.RETURN_OBJECT, 0))
}

internal fun Fingerprint.setBody(instructions: List<BuilderInstruction>) = runCatching {
    method.addInstructions(0, instructions)
}

internal fun Fingerprint.returnVoid() = setBody(listOf(returnVoidInstruction()))
internal fun Fingerprint.returnNull() = setBody(returnObjectInstruction())
internal fun Fingerprint.returnFalse() = setBody(returnConstantInstruction(0))
internal fun Fingerprint.returnTrue() = setBody(returnConstantInstruction(1))

internal fun Fingerprint.returnBoxed(value: Boolean) = setBody(returnBoxedInstruction(value))

internal fun Fingerprint.returnList(vararg values: String) = runCatching {
    if ((method.implementation?.registerCount ?: 0) < 2) return@runCatching
    method.addInstructions(0, returnListInstructions(values.toList()))
}

internal fun Fingerprint.silence() = runCatching {
    when {
        method.returnType.trim() == "V" -> returnVoid()
        method.returnType.trim() == "Z" -> returnFalse()
        method.name == "acceptEvent" || method.name == "acceptProperty" -> returnBoxed(true)
        else -> returnNull()
    }
}
