package io.github.sabopura.violatv.targets

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.Match
import app.morphe.patcher.patch.BytecodePatchContext
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.classDefByOrNull
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.ClassDef
import com.android.tools.smali.dexlib2.iface.Method
import com.android.tools.smali.dexlib2.iface.instruction.FiveRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.instruction.RegisterRangeInstruction
import com.android.tools.smali.dexlib2.iface.instruction.TwoRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.WideLiteralInstruction
import com.android.tools.smali.dexlib2.iface.instruction.formats.PackedSwitchPayload
import com.android.tools.smali.dexlib2.iface.reference.FieldReference
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import com.android.tools.smali.dexlib2.iface.reference.StringReference
import com.android.tools.smali.dexlib2.iface.reference.TypeReference

/** `Lowner;->name(params)returns` of a method reference. */
fun MethodReference.descriptor() = "$definingClass->$name(${parameterTypes.joinToString("")})$returnType"

/**
 * The first static call returning [returns] after the instruction that loads [literal] (a resource id)
 * in the matched method: how a row's drawing function is found from the row's string, without
 * naming either. (The string lookup that comes first returns a String, so `V` skips it.)
 */
fun Match.firstStaticCallAfter(literal: Long, returns: String): MethodReference {
    val instructions = originalMethod.implementation?.instructions?.toList().orEmpty()
    val start = instructions.indexOfFirst { (it as? WideLiteralInstruction)?.wideLiteral == literal }
    if (start < 0) throw PatchException("${originalMethod.name} does not load 0x${literal.toString(16)}")
    return instructions.drop(start + 1)
        .filter { it.opcode == Opcode.INVOKE_STATIC || it.opcode == Opcode.INVOKE_STATIC_RANGE }
        .map { (it as ReferenceInstruction).reference as MethodReference }
        .firstOrNull { it.returnType == returns }
        ?: throw PatchException("${originalMethod.name} calls no static method returning $returns after 0x${literal.toString(16)}")
}

/**
 * `Lowner;->name:Ltype;` of the first constant of the matched method's own return type that it reads
 * (`sget-object`): the answer an enum-returning decision gives first, found without naming it.
 */
fun Match.firstReturnedConstant(): String {
    val returns = originalMethod.returnType
    val field = originalMethod.implementation?.instructions?.toList().orEmpty()
        .filter { it.opcode == Opcode.SGET_OBJECT }
        .map { (it as ReferenceInstruction).reference as FieldReference }
        .firstOrNull { it.type == returns }
        ?: throw PatchException("${originalMethod.name} reads no constant of $returns")
    return "${field.definingClass}->${field.name}:${field.type}"
}

/** The first static call in the matched method that takes [params] and returns [returns]. */
fun Match.firstStaticCall(params: List<String>, returns: String): MethodReference =
    originalMethod.implementation?.instructions?.toList().orEmpty()
        .filter { it.opcode == Opcode.INVOKE_STATIC || it.opcode == Opcode.INVOKE_STATIC_RANGE }
        .map { (it as ReferenceInstruction).reference as MethodReference }
        .firstOrNull { it.parameterTypes.map(CharSequence::toString) == params && it.returnType == returns }
        ?: throw PatchException("${originalMethod.name} calls no static method (${params.joinToString("")})$returns")

/** The first call of any kind in the matched method that takes [params] and returns [returns]. */
fun Match.firstCall(params: List<String>, returns: String): MethodReference =
    originalMethod.implementation?.instructions?.toList().orEmpty()
        .mapNotNull { (it as? ReferenceInstruction)?.reference as? MethodReference }
        .firstOrNull { it.parameterTypes.map(CharSequence::toString) == params && it.returnType == returns }
        ?: throw PatchException("${originalMethod.name} calls nothing taking (${params.joinToString("")}) and returning $returns")

/**
 * `Lowner;->name:Lowner;` of the last self-typed constant (an enum-like value, `sget-object`) the matched
 * method reads before it loads [string]: the case a `when` tested just before handling it, found without
 * naming it (the automatic case before its "player_rec_autoplay" report).
 */
fun Match.constantBefore(string: String): String {
    val instructions = originalMethod.implementation?.instructions?.toList().orEmpty()
    val at = instructions.indexOfFirst { ((it as? ReferenceInstruction)?.reference as? StringReference)?.string == string }
    if (at < 0) throw PatchException("${originalMethod.name} does not load \"$string\"")
    val field = instructions.take(at).asReversed()
        .filter { it.opcode == Opcode.SGET_OBJECT }
        .map { (it as ReferenceInstruction).reference as FieldReference }
        .firstOrNull { it.type == it.definingClass }
        ?: throw PatchException("${originalMethod.name} reads no constant before \"$string\"")
    return "${field.definingClass}->${field.name}:${field.type}"
}

/**
 * The one method in Twitch that reads [constant] (`Lowner;->name:Ltype;`) and makes the call [call]
 * (a descriptor): where the app sends that value on, such as a view's countdown sending its automatic event.
 */
fun BytecodePatchContext.senderOf(constant: String, call: String): MutableMethod {
    val senders = Fingerprint(custom = { method, _ ->
        inTwitch(method.definingClass) && method.implementation?.instructions?.let { code ->
            code.any { it.opcode == Opcode.SGET_OBJECT && ((it as ReferenceInstruction).reference as FieldReference).let { f ->
                "${f.definingClass}->${f.name}:${f.type}" == constant } } &&
                code.any { ((it as? ReferenceInstruction)?.reference as? MethodReference)?.descriptor() == call }
        } == true
    }).matchAllOrNull().orEmpty()
    return senders.singleOrNull()?.method ?: throw PatchException("${senders.size} methods send $constant through $call")
}

/**
 * The index of the move-result of the first call to [call] (a descriptor) after the matched method
 * loads [key]: where the method takes in the value it reads under that key.
 */
fun Match.resultOfRead(key: String, call: String): Int {
    val instructions = originalMethod.implementation?.instructions?.toList().orEmpty()
    val at = instructions.indexOfFirst { ((it as? ReferenceInstruction)?.reference as? StringReference)?.string == key }
    if (at < 0) throw PatchException("${originalMethod.name} does not load \"$key\"")
    val read = (at + 1 until instructions.size).firstOrNull {
        ((instructions[it] as? ReferenceInstruction)?.reference as? MethodReference)?.descriptor() == call
    } ?: throw PatchException("${originalMethod.name} does not read \"$key\" with $call")
    if (instructions.getOrNull(read + 1)?.opcode !in listOf(Opcode.MOVE_RESULT, Opcode.MOVE_RESULT_WIDE, Opcode.MOVE_RESULT_OBJECT)) {
        throw PatchException("${originalMethod.name} drops what it reads under \"$key\"")
    }
    return read + 1
}

/** The index of the move-result of the first call after the matched method loads [literal]. */
fun Match.resultAfterLiteral(literal: Long): Int {
    val instructions = originalMethod.implementation?.instructions?.toList().orEmpty()
    val at = instructions.indexOfFirst { (it as? WideLiteralInstruction)?.wideLiteral == literal }
    if (at < 0) throw PatchException("${originalMethod.name} does not load $literal")
    val call = (at + 1 until instructions.size).firstOrNull { (instructions[it] as? ReferenceInstruction)?.reference is MethodReference }
        ?: throw PatchException("${originalMethod.name} calls nothing after $literal")
    if (instructions.getOrNull(call + 1)?.opcode !in listOf(Opcode.MOVE_RESULT, Opcode.MOVE_RESULT_WIDE, Opcode.MOVE_RESULT_OBJECT)) {
        throw PatchException("${originalMethod.name} drops what it gets for $literal")
    }
    return call + 1
}

/** The one method in Twitch that makes an object of [type] (`new-instance`). */
fun BytecodePatchContext.makerOf(type: String): MutableMethod {
    val makers = Fingerprint(custom = { method, _ ->
        inTwitch(method.definingClass) && method.implementation?.instructions?.any {
            it.opcode == Opcode.NEW_INSTANCE && ((it as ReferenceInstruction).reference as TypeReference).type == type
        } == true
    }).matchAllOrNull().orEmpty()
    return makers.singleOrNull()?.method ?: throw PatchException("${makers.size} methods make $type")
}

/** Every method in Twitch that calls [call] (a descriptor): a drawing function and the scope that redraws it. */
fun BytecodePatchContext.callersOf(call: String): List<MutableMethod> {
    val callers = Fingerprint(custom = { method, _ ->
        inTwitch(method.definingClass) && method.implementation?.instructions?.any {
            ((it as? ReferenceInstruction)?.reference as? MethodReference)?.descriptor() == call
        } == true
    }).matchAllOrNull().orEmpty().map { it.method }
    if (callers.isEmpty()) throw PatchException("nothing calls $call")
    return callers
}

/**
 * The one method in Twitch that reads [constant] (`Lowner;->name:Ltype;`), and the first call it makes
 * after reading it: where the app hands that value on, such as a route to its navigator.
 */
fun BytecodePatchContext.firstUseOf(constant: String): Pair<MutableMethod, MethodReference> {
    fun reads(it: com.android.tools.smali.dexlib2.iface.instruction.Instruction) = it.opcode == Opcode.SGET_OBJECT &&
        ((it as ReferenceInstruction).reference as FieldReference).let { f -> "${f.definingClass}->${f.name}:${f.type}" == constant }
    val readers = Fingerprint(custom = { method, _ ->
        inTwitch(method.definingClass) && method.implementation?.instructions?.any(::reads) == true
    }).matchAllOrNull().orEmpty()
    val reader = readers.singleOrNull()?.method ?: throw PatchException("${readers.size} methods read $constant")
    val code = reader.implementation!!.instructions.toList()
    val call = code.drop(code.indexOfFirst(::reads) + 1).firstNotNullOfOrNull { (it as? ReferenceInstruction)?.reference as? MethodReference }
        ?: throw PatchException("${reader.name} calls nothing after reading $constant")
    return reader to call
}

/**
 * `Lowner;->name:Ltype;` of the field the matched toString prints after [label] (Kotlin's data classes print
 * each field after its name). R8 loads labels early and prints through shared helpers (label, value, label,
 * value...), so the toString is followed register by register: what each call prints, in order, skipping the
 * StringBuilder it passes along; the value printed right after the label is the field. A helper of Twitch's that
 * takes its labels and values in another order (32.1.0's `("ChatMessageUser(userId=", ", username=", id, name)`)
 * prints them in the order it appends them, read from its code.
 */
fun Match.fieldAfter(label: String): String = fieldAfter(originalMethod, label, ::classDefByOrNull)

internal fun fieldAfter(toString: Method, label: String, classes: (String) -> ClassDef?): String {
    val code = toString.implementation?.instructions?.toList().orEmpty()
    val held = HashMap<Int, Any>()  // register -> label String, FieldReference, or BUILDER
    val printed = ArrayList<Any?>()
    var lastCallBuilds = false
    for (i in code) {
        val reference = (i as? ReferenceInstruction)?.reference
        when {
            reference is StringReference && i is OneRegisterInstruction -> held[i.registerA] = reference.string
            reference is FieldReference && i.opcode.name.startsWith("iget") -> held[(i as OneRegisterInstruction).registerA] = reference
            reference is MethodReference -> {
                val registers = when (i) {
                    is FiveRegisterInstruction -> listOf(i.registerC, i.registerD, i.registerE, i.registerF, i.registerG).take(i.registerCount)
                    is RegisterRangeInstruction -> (i.startRegister until i.startRegister + i.registerCount).toList()
                    else -> emptyList()
                }
                val order = if (i.opcode == Opcode.INVOKE_STATIC || i.opcode == Opcode.INVOKE_STATIC_RANGE) appendOrder(reference, classes) else null
                val arguments = if (order == null) registers else argumentRegisters(reference, registers).let { at -> order.map { at[it] } }
                arguments.filter { held[it] !== BUILDER }.forEach { printed += held[it] }
                lastCallBuilds = reference.returnType == "Ljava/lang/StringBuilder;" ||
                    (reference.definingClass == "Ljava/lang/StringBuilder;" && reference.name == "<init>")
                if (reference.definingClass == "Ljava/lang/StringBuilder;" && reference.name == "<init>") held[registers.first()] = BUILDER
            }
            i.opcode == Opcode.MOVE_RESULT_OBJECT -> held[(i as OneRegisterInstruction).registerA] = if (lastCallBuilds) BUILDER else Unit
            i is OneRegisterInstruction -> held.remove(i.registerA)
        }
    }
    val at = printed.indexOf(label)
    if (at < 0) throw PatchException("${toString.definingClass} does not print \"$label\"")
    val field = printed.getOrNull(at + 1) as? FieldReference
        ?: throw PatchException("${toString.definingClass} prints no field after \"$label\"")
    return "${field.definingClass}->${field.name}:${field.type}"
}

private val BUILDER = Any()

/** The moves of one register's value to another (a long or double's take two and are not followed). */
private val MOVES = setOf(Opcode.MOVE, Opcode.MOVE_FROM16, Opcode.MOVE_16, Opcode.MOVE_OBJECT, Opcode.MOVE_OBJECT_FROM16, Opcode.MOVE_OBJECT_16)

/** The first register of each of [call]'s arguments among [registers] (a long or double takes two). */
private fun argumentRegisters(call: MethodReference, registers: List<Int>): List<Int> =
    call.parameterTypes.runningFold(0) { at, type -> at + if (type == "J" || type == "D") 2 else 1 }.dropLast(1).map { registers[it] }

/**
 * For a static method of Twitch's that only appends its parameters to a StringBuilder (R8's outlined string
 * helpers), the indexes of its parameters in the order it appends them; null for any other method, which prints its
 * arguments in their order. Each parameter but a StringBuilder must be appended once, and passed to nothing else (an int
 * may instead size the builder, and then prints nothing).
 */
private fun appendOrder(call: MethodReference, classes: (String) -> ClassDef?): List<Int>? {
    if (!inTwitch(call.definingClass)) return null
    val params = call.parameterTypes.map(CharSequence::toString)
    val method = classes(call.definingClass)?.methods?.firstOrNull {
        it.name == call.name && it.parameterTypes.map(CharSequence::toString) == params && it.returnType == call.returnType
    } ?: return null
    if (!AccessFlags.STATIC.isSet(method.accessFlags)) return null
    val implementation = method.implementation ?: return null
    val widths = params.map { if (it == "J" || it == "D") 2 else 1 }
    val first = implementation.registerCount - widths.sum()
    val parameterAt = widths.runningFold(first) { at, width -> at + width }.dropLast(1).withIndex()
        .associateTo(HashMap()) { (index, register) -> register to index }
    val order = ArrayList<Int>()
    val sized = HashSet<Int>()  // parameters a builder is made with as its capacity
    for (i in implementation.instructions) {
        val reference = (i as? ReferenceInstruction)?.reference
        if (reference is MethodReference) {
            val registers = when (i) {
                is FiveRegisterInstruction -> listOf(i.registerC, i.registerD, i.registerE, i.registerF, i.registerG).take(i.registerCount)
                is RegisterRangeInstruction -> (i.startRegister until i.startRegister + i.registerCount).toList()
                else -> emptyList()
            }
            if (reference.definingClass != "Ljava/lang/StringBuilder;") {
                if (registers.any { it in parameterAt }) return null
                continue
            }
            // The first register is the builder; the one after it is what is appended (or, for its toString, nothing).
            // A builder made from text starts with it; one made with a capacity (an int) prints nothing of it.
            val passed = registers.drop(1)
            val made = reference.name == "<init>"
            val takes = reference.parameterTypes.map(CharSequence::toString)
            when {
                reference.name == "append" || (made && (takes == listOf("Ljava/lang/String;") || takes == listOf("Ljava/lang/CharSequence;"))) ->
                    passed.forEach { register -> parameterAt[register]?.let(order::add) }
                made && takes == listOf("I") -> passed.forEach { register -> parameterAt[register]?.let(sized::add) }
                passed.any { it in parameterAt } -> return null
            }
        } else if (i.opcode in MOVES) {
            // A parameter moved to another register is still that parameter there.
            val move = i as TwoRegisterInstruction
            val from = parameterAt[move.registerB]
            if (from != null) parameterAt[move.registerA] = from else parameterAt.remove(move.registerA)
        } else if (i.opcode.setsRegister() && i is OneRegisterInstruction) {
            // Written over (D8 reuses a parameter's register for the result): no longer that parameter.
            parameterAt.remove(i.registerA)
        }
    }
    val printed = params.indices.filter { params[it] != "Ljava/lang/StringBuilder;" && it !in sized }
    return order.takeIf { it.sorted() == printed }
}

/**
 * The key of the matched method's packed switch whose case holds the instruction at [index]: the case
 * whose start is the last one at or before it. A lambda of several cases picks one by such a key.
 */
fun Match.switchKeyReaching(index: Int): Int {
    val code = originalMethod.implementation?.instructions?.toList().orEmpty()
    val offsets = code.runningFold(0) { at, instruction -> at + instruction.codeUnits }
    val switch = code.indexOfFirst { it.opcode == Opcode.PACKED_SWITCH }
    if (switch < 0) throw PatchException("${originalMethod.name} has no packed switch")
    val payload = code.filterIsInstance<PackedSwitchPayload>().singleOrNull()
        ?: throw PatchException("${originalMethod.name} has no single switch table")
    val starts = payload.switchElements.associate { it.key to offsets[switch] + it.offset }
    val at = offsets[index]
    return starts.filter { it.value <= at }.maxByOrNull { it.value }?.key
        ?: throw PatchException("${originalMethod.name}: instruction $index is in no case")
}
