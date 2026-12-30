package app.template.patches.waze

import app.morphe.patcher.patch.PatchException
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.ClassDef
import com.android.tools.smali.dexlib2.iface.Method
import com.android.tools.smali.dexlib2.iface.instruction.FiveRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.Instruction
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.instruction.RegisterRangeInstruction
import com.android.tools.smali.dexlib2.iface.instruction.TwoRegisterInstruction
import com.android.tools.smali.dexlib2.iface.reference.FieldReference
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import com.android.tools.smali.dexlib2.iface.reference.StringReference
import com.android.tools.smali.dexlib2.iface.reference.TypeReference

internal const val OBJECT = "Ljava/lang/Object;"
internal const val STRING = "Ljava/lang/String;"
internal const val LIST = "Ljava/util/List;"
internal const val VIEW = "Landroid/view/View;"

/** The only item, so that a patch fails instead of using a wrong one. */
internal fun <T> Iterable<T>.only(what: String): T {
    val found = toList()
    return found.singleOrNull()
        ?: throw PatchException("Expected to find $what once in Waze, but found it ${found.size} times")
}

internal val Method.isStatic get() = AccessFlags.STATIC.isSet(accessFlags)
internal val MethodReference.typeList get() = parameterTypes.map { it.toString() }

/** The only method of a class with this signature. The names of Waze's methods are minified. */
internal fun ClassDef.method(
    returnType: String,
    vararg parameters: String,
    isStatic: Boolean = false,
    where: (Method) -> Boolean = { true },
) = methods.filter {
    it.name != "<init>" && it.returnType == returnType && it.typeList == parameters.toList() &&
        it.isStatic == isStatic && where(it)
}.only("the method (${parameters.joinToString("")})$returnType of $type")

internal fun ClassDef.fieldOfType(fieldType: String) =
    fields.filter { it.type == fieldType }.only("the field of type $fieldType in $type")

internal val Instruction.methodReference
    get() = (this as? ReferenceInstruction)?.reference as? MethodReference
internal val Instruction.fieldReference
    get() = (this as? ReferenceInstruction)?.reference as? FieldReference

internal val Method.instructions: List<Instruction>
    get() = implementation?.instructions?.toList().orEmpty()

/** The register of each argument of a call, starting with the object. */
internal fun Instruction.argumentRegisters(): List<Int> {
    val registers = when (this) {
        is FiveRegisterInstruction ->
            listOf(registerC, registerD, registerE, registerF, registerG).take(registerCount)
        is RegisterRangeInstruction -> (startRegister until startRegister + registerCount).toList()
        else -> throw IllegalArgumentException("Not a call: $opcode")
    }
    var next = 0
    val result = mutableListOf<Int>()
    if (opcode != Opcode.INVOKE_STATIC && opcode != Opcode.INVOKE_STATIC_RANGE) result += registers[next++]
    methodReference!!.parameterTypes.forEach {
        result += registers[next]
        next += it.width
    }
    return result
}

private val CharSequence.width get() = if (this == "J" || this == "D") 2 else 1

/** A parameter of a method, not counting the object. */
internal data class Parameter(val index: Int)

/** An object that a method makes. Two of the same type are not equal. */
internal class NewObject(val type: String)

/**
 * Goes through a method from top to bottom, and tells for each instruction what is in the registers
 * before it: a [Parameter], a [NewObject], a [String], or the [FieldReference] that was read. Does not
 * follow jumps, so it is only for simple methods.
 */
internal fun Method.trace(visit: (instruction: Instruction, values: Map<Int, Any>) -> Unit) {
    val code = implementation ?: return
    val values = HashMap<Int, Any>()
    var register = code.registerCount - parameterTypes.sumOf { it.width }
    parameterTypes.forEachIndexed { index, type ->
        values[register] = Parameter(index)
        register += type.width
    }

    var result: Any? = null
    code.instructions.forEach { instruction ->
        visit(instruction, values)

        val opcode = instruction.opcode
        val call = instruction.methodReference
        if (call != null && opcode.name.startsWith("invoke-static")) {
            // The text of a field, which Compose makes for a color.
            result = if (call.returnType != STRING) null else instruction.argumentRegisters()
                .mapNotNull { values[it] }.singleOrNull() as? FieldReference
        } else if (call != null) {
            result = null
        }
        if (!opcode.setsRegister() || opcode == Opcode.CHECK_CAST) return@forEach

        val target = (instruction as OneRegisterInstruction).registerA
        val reference = (instruction as? ReferenceInstruction)?.reference
        val value = when {
            opcode.name.startsWith("move-result") -> result
            opcode.name.startsWith("move") && instruction is TwoRegisterInstruction ->
                values[instruction.registerB]
            reference is StringReference -> reference.string
            reference is FieldReference -> reference
            opcode == Opcode.NEW_INSTANCE -> NewObject((reference as TypeReference).type)
            else -> null
        }
        if (value == null) values.remove(target) else values[target] = value
        if (opcode.setsWideRegister()) values.remove(target + 1)
    }
}

private val Instruction.setsField
    get() = opcode.name.startsWith("iput") || opcode.name.startsWith("sput")

/** The field that a constructor puts each of its parameters in, by the index of the parameter. */
internal fun Method.parameterFields(): Map<Int, FieldReference> {
    val fields = LinkedHashMap<Int, FieldReference>()
    trace { instruction, values ->
        if (!instruction.setsField) return@trace
        val value = values[(instruction as OneRegisterInstruction).registerA]
        if (value is Parameter) fields.putIfAbsent(value.index, instruction.fieldReference!!)
    }
    return fields
}

/** The field that a method puts a new object of the type in. */
internal fun Method.fieldOfNew(type: String): FieldReference {
    val fields = mutableListOf<FieldReference>()
    trace { instruction, values ->
        if (!instruction.setsField) return@trace
        val value = values[(instruction as OneRegisterInstruction).registerA]
        if (value is NewObject && value.type == type) fields += instruction.fieldReference!!
    }
    return fields.only("the field for a new $type in $definingClass")
}

/** The type of the parameter with this name in Waze's source, which Kotlin's null checks contain. */
internal fun Method.typeOfParameter(name: String): String {
    val types = mutableListOf<String>()
    trace { instruction, values ->
        if (!instruction.opcode.name.startsWith("invoke-static")) return@trace
        val arguments = instruction.argumentRegisters().map { values[it] }
        val parameter = arguments.firstOrNull()
        if (arguments.size == 2 && parameter is Parameter && arguments[1] == name) {
            types += typeList[parameter.index]
        }
    }
    return types.distinct().only("the parameter $name of $definingClass->${this.name}")
}

/** The static field that holds the constant of an enum with this name. */
internal fun ClassDef.enumConstant(name: String): FieldReference {
    val fields = mutableListOf<FieldReference>()
    val named = mutableSetOf<Any>()
    methods.filter { it.name == "<clinit>" }.only("the constants of $type").trace { instruction, values ->
        if (instruction.methodReference?.name == "<init>") {
            val arguments = instruction.argumentRegisters().map { values[it] }
            if (arguments.getOrNull(1) == name) arguments[0]?.let { named += it }
        } else if (instruction.setsField) {
            if (values[(instruction as OneRegisterInstruction).registerA] in named) {
                fields += instruction.fieldReference!!
            }
        }
    }
    return fields.only("the constant $name of $type")
}
