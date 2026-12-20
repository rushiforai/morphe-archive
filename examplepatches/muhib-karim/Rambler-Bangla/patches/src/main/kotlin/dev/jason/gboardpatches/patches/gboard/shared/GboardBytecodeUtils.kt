package dev.jason.gboardpatches.patches.gboard.shared

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.BytecodePatchContext
import app.morphe.patcher.util.proxy.mutableTypes.*
import app.morphe.patcher.util.proxy.mutableTypes.MutableField.Companion.toMutable
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod.Companion.toMutable
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.builder.MutableMethodImplementation
import com.android.tools.smali.dexlib2.iface.instruction.*
import com.android.tools.smali.dexlib2.iface.reference.*
import com.android.tools.smali.dexlib2.immutable.*
import java.nio.charset.StandardCharsets
import java.security.MessageDigest
import java.util.WeakHashMap

internal open class ContextMapSelectionStore<K : Any, ID, V>(private val family: String) {
    private val byCtx = WeakHashMap<K, MutableMap<ID, V>>()
    @Synchronized fun add(context: K, key: ID, value: V) {
        val existing = byCtx.getOrPut(context) { linkedMapOf() }.putIfAbsent(key, value)
        check(existing == null || existing == value) { "Conflicting $family feature spec for $key" }
    }
    @Synchronized fun take(context: K): Collection<V> = byCtx.remove(context)?.values.orEmpty()
}

internal open class ContextSetSelectionStore<K : Any, V> {
    private val byCtx = WeakHashMap<K, MutableSet<V>>()
    @Synchronized fun add(context: K, value: V) { byCtx.getOrPut(context) { linkedSetOf() }.add(value) }
    @Synchronized fun take(context: K): Collection<V> = byCtx.remove(context).orEmpty()
}

internal fun sha256Hex(bytes: ByteArray) = MessageDigest.getInstance("SHA-256").digest(bytes).joinToString("") { "%02x".format(it) }
internal fun sha256Hex(value: String) = sha256Hex(value.toByteArray(StandardCharsets.UTF_8))

internal fun BytecodePatchContext.mutableClass(type: String) = mutableClassDefBy(type)
internal fun BytecodePatchContext.mutableClassOrNull(type: String) = runCatching { mutableClassDefByOrNull(type) }.getOrNull()
internal fun BytecodePatchContext.addFieldIfMissing(classType: String, fieldName: String, fieldType: String, accessFlags: Int) =
    mutableClass(classType).addFieldIfMissing(fieldName, fieldType, accessFlags)

internal fun MutableClass.addFieldIfMissing(fieldName: String, fieldType: String, accessFlags: Int) {
    if (fields.none { it.name == fieldName && it.type == fieldType }) {
        fields.add(ImmutableField(type, fieldName, fieldType, accessFlags, null, null, null).toMutable())
    }
}

internal fun BytecodePatchContext.findMutableMethodOrThrow(classType: String, name: String, returnType: String, parameterTypes: List<String>) =
    mutableClass(classType).methods.firstOrNull { it.name == name && it.returnType == returnType && it.parameterTypes == parameterTypes }
        ?: error("Could not find $classType->$name(${parameterTypes.joinToString("")})$returnType")

internal fun BytecodePatchContext.findMutableMethodOrNull(classType: String, name: String, returnType: String, parameterTypes: List<String>) =
    runCatching { mutableClassDefByOrNull(classType)?.methods?.firstOrNull { it.name == name && it.returnType == returnType && it.parameterTypes == parameterTypes } }.getOrNull()

internal fun BytecodePatchContext.findMutableMethodOrThrow(binding: GboardMethodTarget) = binding.resolve(this)
internal fun BytecodePatchContext.findMutableMethodOrNull(binding: GboardMethodTarget) = binding.resolveOrNull(this)
internal fun BytecodePatchContext.mutableFieldOrThrow(binding: GboardFieldTarget) = binding.resolve(this)
internal fun BytecodePatchContext.mutableFieldOrNull(binding: GboardFieldTarget) = binding.resolveOrNull(this)

internal fun BytecodePatchContext.addHelperMethodIfMissing(
    classType: String, name: String, parameterTypes: List<String>, returnType: String, accessFlags: Int, registerCount: Int, body: String,
) = mutableClass(classType).addHelperMethodIfMissing(name, parameterTypes, returnType, accessFlags, registerCount, body)

internal fun MutableClass.addHelperMethodIfMissing(
    name: String, parameterTypes: List<String>, returnType: String, accessFlags: Int, registerCount: Int, body: String,
) {
    if (methods.any { it.name == name && it.returnType == returnType && it.parameterTypes == parameterTypes }) return
    val trimmed = body.trimIndent()
    methods.add(
        ImmutableMethod(type, name, parameterTypes.map { ImmutableMethodParameter(it, null, null) }, returnType, accessFlags, null, null, MutableMethodImplementation(registerCount))
            .toMutable().apply { addInstructions(0, trimmed); retainHelperExceptionMetadata(trimmed) },
    )
}

private fun MutableMethod.retainHelperExceptionMetadata(body: String) {
    val lines = body.lineSequence().map { it.substringBefore('#').trim() }.toList()
    val catchLines = lines.filter { it.startsWith(".catch") }
    if (catchLines.isEmpty()) return
    val pattern = Regex("""^\.catch(?:(all)|\s+(L[^;]+;))\s+\{(:[^\s}]+)\s+\.\.\s+(:[^\s}]+)\}\s+(:[^\s]+)$""")
    val catches = catchLines.map { checkNotNull(pattern.matchEntire(it)) { "Unsupported helper catch directive: $it" } }
    val labels = mutableMapOf<String, Int>(); var instructionCount = 0
    lines.forEach { line ->
        when {
            line.isEmpty() -> Unit
            line.startsWith(':') -> check(labels.put(line, instructionCount) == null) { "Duplicate helper label: $line" }
            line.startsWith('.') -> check(!line.startsWith(".packed-switch") && !line.startsWith(".sparse-switch") && !line.startsWith(".array-data")) {
                "Catch-bearing helper payloads require full-method assembly"
            }
            else -> instructionCount++
        }
    }
    val code = checkNotNull(implementation)
    check(instructionCount == code.instructions.size) { "Helper catch label/instruction layout drift: $definingClass->$name" }
    check(code.tryBlocks.isEmpty()) { "Helper assembler already supplied exception metadata" }
    catches.forEach { match ->
        fun idx(g: Int) = checkNotNull(labels[match.groupValues[g]]) { "Undefined helper catch label: ${match.groupValues[g]}" }
        val start = idx(3); val end = idx(4); val handler = idx(5)
        check(start < end && end <= instructionCount && handler < instructionCount) { "Invalid helper exception range: $definingClass->$name" }
        code.addCatch(match.groupValues[2].takeIf(String::isNotEmpty), code.newLabelForIndex(start), code.newLabelForIndex(end), code.newLabelForIndex(handler))
    }
}

internal fun MutableMethod.expandRegisterCount(newCount: Int): MutableMethod {
    val stock = implementation ?: error("No instructions in $definingClass->$name")
    return ImmutableMethod(
        definingClass, name, parameters, returnType, accessFlags, annotations, hiddenApiRestrictions,
        ImmutableMethodImplementation(newCount, stock.instructions, stock.tryBlocks, stock.debugItems),
    ).toMutable()
}

internal fun MutableMethod.indexOfFirstMethodCall(definingClass: String, name: String, returnType: String? = null, parameterTypes: List<String>? = null) =
    methodCallIndices(definingClass, name, returnType, parameterTypes).firstOrNull() ?: -1

internal fun MutableMethod.methodCallIndices(definingClass: String, name: String, returnType: String? = null, parameterTypes: List<String>? = null) =
    implementation?.instructions.orEmpty().mapIndexedNotNull { i, insn ->
        val ref = insn.methodReference() ?: return@mapIndexedNotNull null
        i.takeIf { ref.definingClass == definingClass && ref.name == name && (returnType == null || ref.returnType == returnType) && (parameterTypes == null || ref.parameterTypes.toList() == parameterTypes) }
    }

internal fun MutableMethod.indexOfFirstMoveResultAfter(instructionIndex: Int): Int {
    val insns = implementation?.instructions ?: return -1
    return ((instructionIndex + 1) until insns.size).firstOrNull {
        insns[it].isOpcode("MOVE_RESULT") || insns[it].isOpcode("MOVE_RESULT_OBJECT") || insns[it].isOpcode("MOVE_RESULT_WIDE")
    } ?: -1
}

internal fun MutableMethod.indexOfFirstConst4LiteralFollowedByIfEqz(literal: Int): Int {
    val insns = implementation?.instructions ?: return -1
    return (0 until insns.lastIndex).firstOrNull { i ->
        insns[i].isOpcode("CONST_4") && insns[i].isLiteralWrite((insns[i] as? OneRegisterInstruction)?.registerA ?: -1, literal.toLong()) && insns[i + 1].isOpcode("IF_EQZ")
    } ?: -1
}

internal fun MutableMethod.indexOfFirstInstructionWritingRegister(register: Int) =
    implementation?.instructions.orEmpty().indexOfFirst { it.definesRegister(register) }

internal fun MutableMethod.instructionIndices(opcodeName: String) =
    implementation?.instructions.orEmpty().mapIndexedNotNull { i, insn -> i.takeIf { insn.isOpcode(opcodeName) } }

internal fun MutableMethod.returnInstructionIndices(): List<Int> {
    val insns = implementation?.instructions ?: return emptyList()
    return insns.indices.filter { insns[it].isOpcode("RETURN") || insns[it].isOpcode("RETURN_OBJECT") || insns[it].isOpcode("RETURN_VOID") || insns[it].isOpcode("RETURN_WIDE") }
}

internal fun MutableMethod.indexOfFirstFieldAccess(definingClass: String, name: String, type: String, opcodeName: String? = null) =
    implementation?.instructions.orEmpty().indexOfFirst { insn ->
        val ref = insn.fieldReference() ?: return@indexOfFirst false
        ref.definingClass == definingClass && ref.name == name && ref.type == type && (opcodeName == null || insn.isOpcode(opcodeName))
    }

internal fun Instruction?.methodReference(): MethodReference? = (this as? ReferenceInstruction)?.reference as? MethodReference
internal fun Instruction?.fieldReference(): FieldReference? = (this as? ReferenceInstruction)?.reference as? FieldReference
internal fun FiveRegisterInstruction.registers() = listOf(registerC, registerD, registerE, registerF, registerG).take(registerCount)
internal fun MutableMethod.parameterWords() = parameterTypes.sumOf { if (it == "J" || it == "D") 2 else 1 }
internal fun MutableMethod.p0Register() = implementation!!.registerCount - parameterWords() - 1
internal fun Instruction?.isExactMove(opcode: String, destination: Int, source: Int) =
    this?.isOpcode(opcode) == true && this is TwoRegisterInstruction && registerA == destination && registerB == source
