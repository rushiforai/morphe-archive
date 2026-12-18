/*
 * Copyright 2026 HushGram contributors
 * https://github.com/SysAdminDoc/HushGram
 *
 * Adapted for Melo. See the included NOTICE file for GPLv3 §7(b) terms.
 */

package app.crimera.patches.instagram.utils.bytecode

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.fieldAccess
import app.morphe.patcher.literal
import app.morphe.patcher.methodCall
import app.morphe.patcher.newInstance
import app.morphe.patcher.patch.BytecodePatchContext
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.ClassDef
import com.android.tools.smali.dexlib2.iface.Method
import com.android.tools.smali.dexlib2.iface.instruction.Instruction
import com.android.tools.smali.dexlib2.iface.instruction.NarrowLiteralInstruction
import com.android.tools.smali.dexlib2.iface.instruction.OffsetInstruction
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.instruction.SwitchPayload
import com.android.tools.smali.dexlib2.iface.instruction.formats.Instruction35c
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import com.android.tools.smali.dexlib2.iface.reference.StringReference
import java.util.BitSet

private const val EXTENSION_ROOT = "Lapp/morphe/extension/"
private const val STRING = "Ljava/lang/String;"

internal fun Method.loadsConstString(value: String) = stringsLoaded().any { it == value }

internal fun Method.loadsConstStringContaining(part: String) = stringsLoaded().any { part in it }

private fun Method.stringsLoaded(): Sequence<String> =
    readOnly().implementation?.instructions?.asSequence().orEmpty().mapNotNull { instruction ->
        if (instruction.opcode != Opcode.CONST_STRING && instruction.opcode != Opcode.CONST_STRING_JUMBO) null
        else ((instruction as ReferenceInstruction).reference as StringReference).string
    }

internal fun BytecodePatchContext.classesHolding(vararg strings: String): List<ClassDef> {
    require(strings.isNotEmpty()) { "no string to look for" }
    val sets = strings.map { string -> classDefByStrings(string) }
    val smallest = sets.minBy { it.size }
    val others = sets.filter { it !== smallest }.map { set -> set.mapTo(HashSet()) { it.type } }
    return smallest.filter { classDef -> !classDef.type.startsWith(EXTENSION_ROOT) && others.all { classDef.type in it } }
}

internal fun BytecodePatchContext.classesLoadingString(value: String): List<ClassDef> {
    val holders = classesHolding(value)
    val askers = holders.flatMap { holder ->
        holder.methods.mapNotNull { pool -> pool.numbersFor(value).takeIf { it.isNotEmpty() }?.let { pool to it } }
    }.flatMap { (pool, numbers) ->
        classesMightAsk(pool, numbers).filter { caller -> caller.methods.any { it.asksPool(pool, numbers) } }
    }
    return (holders + askers).distinctBy { it.type }
}

private fun BytecodePatchContext.classesMightAsk(pool: Method, numbers: Set<Int>): List<ClassDef> {
    val number = numbers.singleOrNull() ?: return classesCalling(pool.definingClass, pool.name)
    fun call() = methodCall(definingClass = pool.definingClass, name = pool.name)
    val before = classesMatching(Fingerprint(filters = listOf(literal(number.toLong()), call())))
    val after = classesMatching(Fingerprint(filters = listOf(call(), literal(number.toLong()))))
    return (before + after).distinctBy { it.type }
}

private fun Method.numbersFor(value: String): Set<Int> {
    if (!AccessFlags.STATIC.isSet(accessFlags) || returnType != STRING || parameterTypes.map(Any::toString) != listOf("I")) {
        return emptySet()
    }
    val code = readOnly().implementation?.instructions?.toList() ?: return emptySet()
    val address = IntArray(code.size + 1)
    code.forEachIndexed { index, instruction -> address[index + 1] = address[index] + instruction.codeUnits }
    val answered = HashSet<Int>()
    val numbers = HashSet<Int>()
    for (switch in code.indices) {
        if (code[switch].opcode != Opcode.PACKED_SWITCH && code[switch].opcode != Opcode.SPARSE_SWITCH) continue
        val payload = code.getOrNull(address.indexOf(address[switch] + (code[switch] as OffsetInstruction).codeOffset)) as? SwitchPayload
            ?: continue
        for (case in payload.switchElements) {
            val load = code.getOrNull(address.indexOf(address[switch] + case.offset)) ?: continue
            if ((load.opcode != Opcode.CONST_STRING && load.opcode != Opcode.CONST_STRING_JUMBO) || !answered.add(case.key)) continue
            if (((load as ReferenceInstruction).reference as StringReference).string == value) numbers += case.key
        }
    }
    return numbers
}

private fun Method.asksPool(pool: Method, numbers: Set<Int>): Boolean {
    val code = readOnly().implementation?.instructions?.toList() ?: return false
    return poolAsks(code).any { (at, number) ->
        val called = (code[at] as ReferenceInstruction).reference as MethodReference
        called.definingClass == pool.definingClass && called.name == pool.name && number in numbers
    }
}

internal fun BytecodePatchContext.pooledString(pool: MethodReference, number: Int): String? {
    val method = classDefByOrNull(pool.definingClass)?.methods?.singleOrNull {
        it.name == pool.name && it.parameterTypes.map(Any::toString) == listOf("I") && it.returnType == pool.returnType
    } ?: return null
    val code = method.readOnly().implementation?.instructions?.toList() ?: return null
    val address = IntArray(code.size + 1)
    code.forEachIndexed { index, instruction -> address[index + 1] = address[index] + instruction.codeUnits }
    code.indices.filter { code[it].opcode == Opcode.PACKED_SWITCH || code[it].opcode == Opcode.SPARSE_SWITCH }.forEach { switch ->
        val payload = code.getOrNull(address.indexOf(address[switch] + (code[switch] as OffsetInstruction).codeOffset)) as? SwitchPayload
            ?: return@forEach
        val case = payload.switchElements.firstOrNull { it.key == number } ?: return@forEach
        val load = code.getOrNull(address.indexOf(address[switch] + case.offset)) ?: return@forEach
        if (load.opcode == Opcode.CONST_STRING || load.opcode == Opcode.CONST_STRING_JUMBO) {
            return ((load as ReferenceInstruction).reference as StringReference).string
        }
    }
    return null
}

internal fun BytecodePatchContext.loadsString(method: Method, value: String): Boolean {
    if (value in method.strings()) return true
    val code = method.readOnly().implementation?.instructions?.toList() ?: return false
    return poolAsks(code).any { (at, number) -> pooledString((code[at] as ReferenceInstruction).reference as MethodReference, number) == value }
}

internal fun poolAsks(code: List<Instruction>): List<Pair<Int, Int>> {
    val calls = code.indices.filter { at ->
        val pool = (code[at] as? ReferenceInstruction)?.reference as? MethodReference
        code[at].opcode == Opcode.INVOKE_STATIC && pool != null && pool.returnType == STRING &&
            pool.parameterTypes.map(Any::toString) == listOf("I")
    }
    if (calls.isEmpty()) return emptyList()
    fun number(load: Int, call: Int): Int? {
        val literal = code.getOrNull(load) as? NarrowLiteralInstruction ?: return null
        return literal.narrowLiteral.takeIf { (literal as OneRegisterInstruction).registerA == (code[call] as Instruction35c).registerC }
    }
    val asks = calls.mapNotNullTo(mutableListOf()) { at -> number(at - 1, at)?.let { at to it } }
    val gotos = code.indices.filter { code[it].opcode == Opcode.GOTO || code[it].opcode == Opcode.GOTO_16 || code[it].opcode == Opcode.GOTO_32 }
    if (gotos.isEmpty()) return asks
    val address = IntArray(code.size + 1)
    code.forEachIndexed { index, instruction -> address[index + 1] = address[index] + instruction.codeUnits }
    val callAt = calls.associateBy { address[it] }
    for (jump in gotos) {
        val call = callAt[address[jump] + (code[jump] as OffsetInstruction).codeOffset] ?: continue
        number(jump - 1, call)?.let { asks += call to it }
    }
    return asks
}

internal fun BytecodePatchContext.stringLoadedAt(code: List<Instruction>, at: Int): String? {
    val load = code[at]
    if (load.opcode == Opcode.CONST_STRING || load.opcode == Opcode.CONST_STRING_JUMBO) {
        return ((load as ReferenceInstruction).reference as StringReference).string
    }
    val pool = (load as? ReferenceInstruction)?.reference as? MethodReference ?: return null
    val number = code.getOrNull(at - 1) as? NarrowLiteralInstruction ?: return null
    if (load.opcode != Opcode.INVOKE_STATIC || pool.parameterTypes.map(Any::toString) != listOf("I") ||
        pool.returnType != STRING || (number as OneRegisterInstruction).registerA != (load as Instruction35c).registerC
    ) {
        return null
    }
    return pooledString(pool, number.narrowLiteral)
}

private fun Method.strings(): Set<String> = readOnly().implementation?.instructions?.mapNotNull { instruction ->
    if (instruction.opcode != Opcode.CONST_STRING && instruction.opcode != Opcode.CONST_STRING_JUMBO) null
    else ((instruction as ReferenceInstruction).reference as StringReference).string
}?.toSet().orEmpty()

internal fun BytecodePatchContext.classesLoading(literal: Long): List<ClassDef> =
    classesMatching(Fingerprint(filters = listOf(literal(literal))))

internal fun BytecodePatchContext.classesCalling(
    definingClass: String,
    name: String,
    parameters: List<String>? = null,
    returnType: String? = null,
): List<ClassDef> = classesMatching(
    Fingerprint(
        filters = listOf(
            methodCall(definingClass = definingClass, name = name, parameters = parameters, returnType = returnType),
        ),
    ),
)

internal fun BytecodePatchContext.methodsCalling(definingClass: String, name: String): List<Method> =
    Fingerprint(filters = listOf(methodCall(definingClass = definingClass, name = name))).matchAllOrNull().orEmpty()
        .map { it.originalMethod }

internal fun BytecodePatchContext.classesCallingInto(definingClass: String): List<ClassDef> =
    classesMatching(Fingerprint(filters = listOf(methodCall(definingClass = definingClass))))

internal fun BytecodePatchContext.classesCreating(type: String): List<ClassDef> =
    classesMatching(Fingerprint(filters = listOf(newInstance(type))))

internal fun BytecodePatchContext.classesAccessing(definingClass: String, name: String, opcode: Opcode): List<ClassDef> =
    classesMatching(Fingerprint(filters = listOf(fieldAccess(definingClass = definingClass, name = name, opcode = opcode))))

internal fun BytecodePatchContext.classesTouching(definingClass: String, name: String): List<ClassDef> =
    classesMatching(Fingerprint(filters = listOf(fieldAccess(definingClass = definingClass, name = name, opcodes = null))))

internal fun BytecodePatchContext.classesReadingWide(definingClass: String): List<ClassDef> =
    classesMatching(Fingerprint(filters = listOf(fieldAccess(definingClass = definingClass, opcode = Opcode.IGET_WIDE))))

internal fun BytecodePatchContext.classesReadingObjects(definingClass: String, type: String): List<ClassDef> =
    classesMatching(Fingerprint(filters = listOf(fieldAccess(definingClass = definingClass, type = type, opcode = Opcode.IGET_OBJECT))))

internal fun BytecodePatchContext.classesReadingType(type: String): List<ClassDef> =
    classesMatching(Fingerprint(filters = listOf(fieldAccess(type = type, opcode = Opcode.IGET_OBJECT))))

private fun BytecodePatchContext.classesMatching(fingerprint: Fingerprint): List<ClassDef> =
    fingerprint.matchAllOrNull().orEmpty().map { it.originalMethod.definingClass }.distinct()
        .filterNot { it.startsWith(EXTENSION_ROOT) }
        .map { classDefBy(it) }

private fun CharSequence.width(): Int = if (toString() == "J" || toString() == "D") 2 else 1

internal fun Method.parameterRegister(index: Int): String {
    require(index in parameterTypes.indices) { "$definingClass->$name has no parameter $index" }
    val self = if (AccessFlags.STATIC.isSet(accessFlags)) 0 else 1
    return "p" + (self + parameterTypes.take(index).sumOf { it.width() })
}

internal fun Method.parameterRegisterNumber(index: Int): Int =
    localRegisterCount() + parameterRegister(index).removePrefix("p").toInt()

internal fun Method.requireParameterIntact(what: String, parameterIndex: Int, readAt: Collection<Int>) {
    val register = parameterRegisterNumber(parameterIndex)
    val registers = if (parameterTypes[parameterIndex].width() == 2) setOf(register, register + 1) else setOf(register)
    requireEntryValueAt(what, "parameter $parameterIndex (v$register)", registers, readAt)
}

internal fun Method.requireThisIntact(what: String, readAt: Collection<Int>) {
    if (AccessFlags.STATIC.isSet(accessFlags)) {
        throw PatchException("$what: $definingClass->$name is static, so it has no this for the hook to read")
    }
    val register = localRegisterCount()
    requireEntryValueAt(what, "this (v$register)", setOf(register), readAt)
}

private fun Method.requireEntryValueAt(what: String, held: String, registers: Set<Int>, readAt: Collection<Int>) {
    val flow = ControlFlow.of(this)
    val writes = flow.instructions.indices.filter { index ->
        val instruction = flow.instructions[index]
        val destination = (instruction as? OneRegisterInstruction)?.registerA
        instruction.opcode.setsRegister() && destination != null &&
            (destination in registers || (instruction.opcode.setsWideRegister() && destination + 1 in registers))
    }
    val reached = BitSet()
    val pending = ArrayDeque<Int>()
    fun visit(next: List<Int>) = next.forEach { if (!reached[it]) { reached.set(it); pending += it } }
    writes.forEach { visit(flow.normal[it]) }
    while (pending.isNotEmpty()) {
        val at = pending.removeFirst()
        visit(flow.normal[at])
        visit(flow.exceptional[at])
    }
    val spoiled = readAt.filter { reached[it] }.sorted()
    if (spoiled.isNotEmpty()) {
        throw PatchException(
            "$what: $definingClass->$name writes over $held at instruction(s) " +
                "${writes.joinToString()}, before instruction(s) ${spoiled.joinToString()} where the hook reads it",
        )
    }
}

internal fun Method.jumpTargets(): Set<Int> {
    val flow = ControlFlow.of(this)
    val targets = sortedSetOf<Int>()
    flow.instructions.forEachIndexed { at, instruction ->
        val next = flow.normal[at]
        when {
            instruction.opcode == Opcode.PACKED_SWITCH || instruction.opcode == Opcode.SPARSE_SWITCH ->
                targets += if (at + 1 < flow.instructions.size) next.dropLast(1) else next
            instruction.opcode == Opcode.FILL_ARRAY_DATA -> {}
            instruction is OffsetInstruction -> next.firstOrNull()?.let { targets += it }
        }
        targets += flow.exceptional[at]
    }
    return targets
}

internal fun Method.localRegisterCount(): Int {
    val implementation = implementation
        ?: throw PatchException("$definingClass->$name has no body")
    val self = if (AccessFlags.STATIC.isSet(accessFlags)) 0 else 1
    return implementation.registerCount - self - parameterTypes.sumOf { it.width() }
}

internal fun MutableMethod.requireLocals(what: String, count: Int) {
    val locals = localRegisterCount()
    if (locals < count) {
        throw PatchException("$what: $definingClass->$name has $locals local register(s), needs $count")
    }
}

internal fun Method.liveAcrossInjection(index: Int, targets: Collection<Int> = emptyList()): Set<Int> {
    val liveness = RegisterLiveness.of(this)
    val live = liveness.liveInto(index).toMutableSet()
    targets.forEach { live += liveness.liveInto(it) }
    if (index > 0) ControlFlow.of(this).exceptional[index - 1].forEach { live += liveness.liveInto(it) }
    return live
}

internal fun Method.freeLocalsAt(
    what: String,
    index: Int,
    count: Int,
    targets: Collection<Int> = emptyList(),
    highest: Int = 15,
    except: Collection<Int> = emptyList(),
): List<Int> {
    val live = liveAcrossInjection(index, targets)
    val free = (0 until minOf(localRegisterCount(), highest + 1)).filter { it !in live && it !in except }
    if (free.size < count) {
        throw PatchException(
            "$what: $definingClass->$name has ${free.size} local register(s) up to v$highest that nothing reads " +
                "after instruction $index, needs $count",
        )
    }
    return free.take(count)
}

internal fun Method.requireFreeAt(
    what: String,
    index: Int,
    borrowed: Collection<Int>,
    targets: Collection<Int> = emptyList(),
) {
    val locals = localRegisterCount()
    val parameters = borrowed.filter { it >= locals }.sorted()
    if (parameters.isNotEmpty()) {
        throw PatchException(
            "$what: $definingClass->$name keeps a parameter in ${parameters.joinToString { "v$it" }}, " +
                "which the hook at instruction $index can't borrow",
        )
    }
    val live = liveAcrossInjection(index, targets).filter { it in borrowed }.sorted()
    if (live.isNotEmpty()) {
        throw PatchException(
            "$what: $definingClass->$name still reads ${live.joinToString { "v$it" }} after instruction $index, " +
                "so the hook there can't borrow ${if (live.size == 1) "it" else "them"}",
        )
    }
}
