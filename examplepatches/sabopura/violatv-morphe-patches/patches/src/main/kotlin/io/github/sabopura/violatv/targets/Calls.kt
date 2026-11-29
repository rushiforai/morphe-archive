package io.github.sabopura.violatv.targets

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.Match
import app.morphe.patcher.patch.BytecodePatchContext
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.FiveRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.instruction.RegisterRangeInstruction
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
 * StringBuilder it passes along; the value printed right after the label is the field.
 */
fun Match.fieldAfter(label: String): String {
    val code = originalMethod.implementation?.instructions?.toList().orEmpty()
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
                registers.filter { held[it] !== BUILDER }.forEach { printed += held[it] }
                lastCallBuilds = reference.returnType == "Ljava/lang/StringBuilder;" ||
                    (reference.definingClass == "Ljava/lang/StringBuilder;" && reference.name == "<init>")
                if (reference.definingClass == "Ljava/lang/StringBuilder;" && reference.name == "<init>") held[registers.first()] = BUILDER
            }
            i.opcode == Opcode.MOVE_RESULT_OBJECT -> held[(i as OneRegisterInstruction).registerA] = if (lastCallBuilds) BUILDER else Unit
            i is OneRegisterInstruction -> held.remove(i.registerA)
        }
    }
    val at = printed.indexOf(label)
    if (at < 0) throw PatchException("${originalMethod.definingClass} does not print \"$label\"")
    val field = printed.getOrNull(at + 1) as? FieldReference
        ?: throw PatchException("${originalMethod.definingClass} prints no field after \"$label\"")
    return "${field.definingClass}->${field.name}:${field.type}"
}

private val BUILDER = Any()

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
