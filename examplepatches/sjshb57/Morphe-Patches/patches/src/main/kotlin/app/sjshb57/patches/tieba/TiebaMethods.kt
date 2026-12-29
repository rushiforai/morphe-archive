package app.sjshb57.patches.tieba

import app.morphe.patcher.extensions.InstructionExtensions.instructions
import app.morphe.patcher.extensions.InstructionExtensions.instructionsOrNull
import app.morphe.patcher.extensions.InstructionExtensions.replaceInstruction
import app.morphe.patcher.patch.classDefByStrings
import app.morphe.patcher.patch.mutableClassDefBy
import app.morphe.patcher.util.getMutableMethod
import app.morphe.patcher.util.getReference
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.builder.instruction.BuilderInstruction11n
import com.android.tools.smali.dexlib2.builder.instruction.BuilderInstruction21t
import com.android.tools.smali.dexlib2.iface.Method
import com.android.tools.smali.dexlib2.iface.instruction.TwoRegisterInstruction
import com.android.tools.smali.dexlib2.iface.reference.FieldReference
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import com.android.tools.smali.dexlib2.iface.reference.Reference
import com.android.tools.smali.dexlib2.iface.reference.StringReference

private const val PREFIX = "Lcom/baidu/tieba/"

internal fun tiebaMethod(owner: String, signature: String): MutableMethod =
    mutableClassDefBy("$PREFIX$owner;").methods.single {
        "${it.name}(${it.parameterTypes.joinToString("")})${it.returnType}" == signature
    }

internal fun MutableMethod.referenceIndex(opcode: Opcode, reference: String): Int =
    instructions.indices.single {
        val instruction = instructions[it]
        instruction.opcode == opcode && instruction.getReference<Reference>()?.toString() == reference
    }

internal fun Method.calls(owner: String): Boolean = instructionsOrNull?.any {
    it.getReference<MethodReference>()?.definingClass == owner
} == true

internal fun Method.hasString(value: String): Boolean = instructionsOrNull?.any {
    it.getReference<StringReference>()?.string == value
} == true

internal fun Method.readsObject(field: String): Boolean = instructionsOrNull?.any {
    it.opcode == Opcode.IGET_OBJECT && it.getReference<FieldReference>()?.toString() == field
} == true

internal fun MutableMethod.clearFieldRead(field: String, opcode: Opcode = Opcode.IGET_OBJECT) {
    require(opcode == Opcode.IGET_OBJECT || opcode == Opcode.IGET_BOOLEAN || opcode == Opcode.IGET)
    val index = referenceIndex(opcode, field)
    val read = instructions[index] as TwoRegisterInstruction
    replaceInstruction(index, BuilderInstruction11n(Opcode.CONST_4, read.registerA, 0))
}

internal fun MutableMethod.skipOptionalField(owner: String, name: String, listField: String? = null) {
    val body = instructions
    val index = body.indices.singleOrNull { i ->
        val read = body[i]
        if (read.opcode != Opcode.IGET_OBJECT) return@singleOrNull false
        val field = read.getReference<FieldReference>() ?: return@singleOrNull false
        if (field.definingClass != owner || field.name != name) return@singleOrNull false
        val register = (read as TwoRegisterInstruction).registerA
        val guard = body.getOrNull(i + 1) as? BuilderInstruction21t ?: return@singleOrNull false
        if (guard.opcode != Opcode.IF_EQZ || guard.registerA != register) return@singleOrNull false
        val exit = guard.target.location
        if (exit.index <= i + 2) {
            return@singleOrNull exit.index < i && listField == null &&
                exit.instruction?.getReference<MethodReference>()?.toString() == "Ljava/util/Iterator;->hasNext()Z"
        }
        if (listField == null) return@singleOrNull true
        val next = body[i + 2]
        next.opcode == Opcode.IGET_OBJECT && (next as TwoRegisterInstruction).registerB == register &&
            next.getReference<FieldReference>()?.toString() == "${field.type}->$listField:Ljava/util/List;"
    } ?: error("No unique null guard for $owner->$name")
    val register = (body[index] as TwoRegisterInstruction).registerA
    replaceInstruction(index, BuilderInstruction11n(Opcode.CONST_4, register, 0))
}

internal fun forumDataConverter(field: String): MutableMethod =
    classDefByStrings("page_data_tab_id").flatMap { it.methods }.single {
        it.parameterTypes == listOf("Ltbclient/FrsPage/DataRes;") &&
            it.returnType.startsWith(PREFIX) && it.readsObject(field)
    }.getMutableMethod()

internal fun postDataConverter(field: String): MutableMethod =
    classDefByStrings("game_ext").flatMap { it.methods }.single {
        it.parameterTypes == listOf("Ltbclient/PbPage/DataRes;") && it.returnType == "V" && it.readsObject(field)
    }.getMutableMethod()
