package dev.abotmaker.ramblerenhancements.patches

import app.morphe.patcher.patch.BytecodePatchContext
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.builder.BuilderOffsetInstruction
import com.android.tools.smali.dexlib2.iface.Method
import com.android.tools.smali.dexlib2.iface.MethodImplementation
import com.android.tools.smali.dexlib2.iface.instruction.FiveRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.Instruction
import com.android.tools.smali.dexlib2.iface.instruction.NarrowLiteralInstruction
import com.android.tools.smali.dexlib2.iface.instruction.OffsetInstruction
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.instruction.RegisterRangeInstruction
import com.android.tools.smali.dexlib2.iface.instruction.SwitchPayload
import com.android.tools.smali.dexlib2.iface.instruction.ThreeRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.TwoRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.WideLiteralInstruction
import com.android.tools.smali.dexlib2.iface.instruction.formats.ArrayPayload
import com.android.tools.smali.dexlib2.iface.reference.FieldReference
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import com.android.tools.smali.dexlib2.iface.reference.StringReference
import com.android.tools.smali.dexlib2.iface.reference.TypeReference

internal const val GBOARD_DSL_TYPE_OBJECT = "Ljava/lang/Object;"
internal const val GBOARD_DSL_TYPE_OBJECT_ARRAY = "[Ljava/lang/Object;"
internal const val GBOARD_DSL_TYPE_STRING = "Ljava/lang/String;"
internal const val GBOARD_DSL_TYPE_VIEW = "Landroid/view/View;"

internal fun failGboardPatch(message: String): Nothing = throw PatchException(message)

internal val Instruction.methodRefOrNull: MethodReference?
    get() = (this as? ReferenceInstruction)?.reference as? MethodReference
internal val Instruction.fieldRefOrNull: FieldReference?
    get() = (this as? ReferenceInstruction)?.reference as? FieldReference
internal val Instruction.stringRefOrNull: String?
    get() = ((this as? ReferenceInstruction)?.reference as? StringReference)?.string
internal val Instruction.typeRefOrNull: String?
    get() = ((this as? ReferenceInstruction)?.reference as? TypeReference)?.type

internal fun Instruction.gboardIsInvokeStatic(): Boolean =
    opcode == Opcode.INVOKE_STATIC || opcode == Opcode.INVOKE_STATIC_RANGE
internal fun Instruction.gboardIsInvokeVirtual(): Boolean =
    opcode == Opcode.INVOKE_VIRTUAL || opcode == Opcode.INVOKE_VIRTUAL_RANGE
internal fun Instruction.gboardIsInvokeSuper(): Boolean =
    opcode == Opcode.INVOKE_SUPER || opcode == Opcode.INVOKE_SUPER_RANGE
internal fun Instruction.gboardIsGoto(): Boolean =
    opcode == Opcode.GOTO || opcode == Opcode.GOTO_16 || opcode == Opcode.GOTO_32
internal fun Instruction.gboardLiteralIntValue(): Int? = (this as? NarrowLiteralInstruction)?.narrowLiteral
internal fun Instruction.gboardLiteralLongValue(): Long? = when (this) {
    is WideLiteralInstruction -> wideLiteral
    is NarrowLiteralInstruction -> narrowLiteral.toLong()
    else -> null
}
internal fun Instruction.gboardInvokeRegisters(): List<Int>? = when (this) {
    is RegisterRangeInstruction -> (startRegister until startRegister + registerCount).toList()
    is FiveRegisterInstruction -> listOf(registerC, registerD, registerE, registerF, registerG).take(registerCount)
    else -> null
}
internal fun Instruction.gboardWritesRegister(reg: Int): Boolean =
    this is OneRegisterInstruction &&
        ((opcode.setsRegister() && registerA == reg) || (opcode.setsWideRegister() && registerA == reg - 1))
internal fun Instruction.gboardIsExactMethodRef(descriptor: String): Boolean = methodRefOrNull?.toString() == descriptor
internal fun Instruction.gboardFieldRefIf(
    opcode: Opcode,
    owner: String? = null,
    type: String? = null,
    name: String? = null,
): FieldReference? = fieldRefOrNull?.takeIf {
    this.opcode == opcode && (owner == null || it.definingClass == owner) &&
        (type == null || it.type == type) && (name == null || it.name == name)
}
internal fun Instruction.gboardMethodRefIf(
    owner: String? = null,
    name: String? = null,
    params: List<String>? = null,
    returnType: String? = null,
): MethodReference? = methodRefOrNull?.takeIf {
    (owner == null || it.definingClass == owner) && (name == null || it.name == name) &&
        (returnType == null || it.returnType == returnType) &&
        (params == null || it.parameterTypes.map { p -> p.toString() } == params)
}

internal fun List<Instruction>.gboardBuildCodeAddresses(): IntArray {
    var addr = 0
    return IntArray(size) { i -> addr.also { addr += this[i].codeUnits } }
}
internal fun List<Instruction>.gboardResolveBranchTargetIndex(codeAddrs: IntArray, branchIdx: Int): Int? {
    val insn = this[branchIdx]
    val targetAddr = if (insn is BuilderOffsetInstruction) {
        insn.target.location.codeAddress
    } else {
        codeAddrs[branchIdx] + ((insn as? OffsetInstruction)?.codeOffset ?: return null)
    }
    return codeAddrs.indexOfFirst { it == targetAddr }.takeIf { it >= 0 }
}

internal fun Method.gboardIsStatic(): Boolean = AccessFlags.STATIC.isSet(accessFlags)
internal fun Method.gboardIsPublic(): Boolean = AccessFlags.PUBLIC.isSet(accessFlags)
internal fun Method.gboardIsAbstract(): Boolean = AccessFlags.ABSTRACT.isSet(accessFlags)
internal fun Method.gboardIsFinal(): Boolean = AccessFlags.FINAL.isSet(accessFlags)
internal fun Method.gboardParamTypeList(): List<String> = parameterTypes.map { it.toString() }
internal fun Method.gboardInsns(): List<Instruction> =
    implementation?.instructions?.let { it as? List<Instruction> ?: it.toList() }.orEmpty()

internal fun Method.gboardContainsAllStrings(vararg needles: String): Boolean {
    val remaining = needles.toMutableSet()
    for (insn in implementation?.instructions ?: return false) {
        if (remaining.remove(insn.stringRefOrNull) && remaining.isEmpty()) return true
    }
    return false
}
internal fun Method.gboardHasInstruction(predicate: (Instruction) -> Boolean): Boolean =
    implementation?.instructions?.any(predicate) == true
internal fun Method.gboardHasMethodCall(definingClass: String, methodName: String): Boolean =
    gboardHasInstruction { it.gboardMethodRefIf(definingClass, methodName) != null }
internal fun Method.gboardHasMethodDescriptor(descriptor: String): Boolean =
    gboardHasInstruction { it.gboardIsExactMethodRef(descriptor) }
internal fun Method.gboardMatchesSig(
    name: String? = null,
    params: List<String>? = null,
    returnType: String? = null,
    static: Boolean? = null,
    public: Boolean? = null,
    abstract: Boolean? = null,
    final: Boolean? = null,
): Boolean =
    (name == null || this.name == name) && (returnType == null || this.returnType == returnType) &&
        (static == null || gboardIsStatic() == static) &&
        (public == null || gboardIsPublic() == public) &&
        (abstract == null || gboardIsAbstract() == abstract) &&
        (final == null || gboardIsFinal() == final) &&
        (params == null || gboardParamTypeList() == params)
internal fun Method.gboardReturnVoidIndices(): List<Int> =
    gboardInsns().let { list -> list.indices.filter { list[it].opcode == Opcode.RETURN_VOID } }

internal fun BytecodePatchContext.gboardFindMutableMethodWithStrings(vararg required: String): MutableMethod? {
    var matchedType: String? = null
    classDefForEach { cls ->
        if (matchedType != null) return@classDefForEach
        if (cls.methods.any { it.gboardContainsAllStrings(*required) }) {
            matchedType = cls.type
        }
    }
    val type = matchedType ?: return null
    return runCatching {
        mutableClassDefBy(type).methods.firstOrNull { it.gboardContainsAllStrings(*required) }
    }.getOrNull()
}

private val GBOARD_RETURN_OR_THROW_OPCODES = setOf(
    Opcode.RETURN_VOID, Opcode.RETURN, Opcode.RETURN_WIDE, Opcode.RETURN_OBJECT, Opcode.THROW,
)
private val GBOARD_IF_BRANCH_OPCODES = setOf(
    Opcode.IF_EQ, Opcode.IF_NE, Opcode.IF_LT, Opcode.IF_GE, Opcode.IF_GT, Opcode.IF_LE,
    Opcode.IF_EQZ, Opcode.IF_NEZ, Opcode.IF_LTZ, Opcode.IF_GEZ, Opcode.IF_GTZ, Opcode.IF_LEZ,
)
private val GBOARD_WIDE_UNARY_SOURCE_OPCODES = setOf(
    Opcode.MOVE_WIDE, Opcode.MOVE_WIDE_FROM16, Opcode.MOVE_WIDE_16, Opcode.NEG_LONG, Opcode.NOT_LONG,
    Opcode.NEG_DOUBLE, Opcode.LONG_TO_INT, Opcode.LONG_TO_FLOAT, Opcode.LONG_TO_DOUBLE,
    Opcode.DOUBLE_TO_INT, Opcode.DOUBLE_TO_LONG, Opcode.DOUBLE_TO_FLOAT,
)

/**
 * Conservatively proves that [targetReg] is dead at [startIndex]: no reachable path from
 * [startIndex] (including exception handlers of enclosing try blocks and switch targets) reads
 * [targetReg] narrowly or as part of a wide register pair before overwriting it.
 * Fails closed (`false`) on any live read, unresolved branch/switch target, or unknown opcode.
 */
internal fun gboardIsRegisterDeadAt(implementation: MethodImplementation, startIndex: Int, targetReg: Int): Boolean {
    val instructions = implementation.instructions.toList()
    if (startIndex !in instructions.indices) return false
    val codeAddrs = instructions.gboardBuildCodeAddresses()
    val addrToIdx = HashMap<Int, Int>(instructions.size * 2).apply { for (i in instructions.indices) put(codeAddrs[i], i) }
    val visited = BooleanArray(instructions.size)
    val worklist = ArrayDeque<Int>()
    fun enqueue(nextIdx: Int): Boolean {
        if (nextIdx !in instructions.indices) return false
        if (!visited[nextIdx]) {
            visited[nextIdx] = true
            worklist.addLast(nextIdx)
        }
        return true
    }
    enqueue(startIndex)
    while (worklist.isNotEmpty()) {
        val idx = worklist.removeFirst()
        val insn = instructions[idx]
        if (insn.gboardMayReadRegisterOrWidePair(targetReg)) return false
        val insnAddr = codeAddrs[idx]
        for (tb in implementation.tryBlocks) {
            val start = tb.startCodeAddress
            val end = start + tb.codeUnitCount
            if (insnAddr in start until end || (idx == startIndex && start < end && insnAddr == end)) {
                for (h in tb.exceptionHandlers) {
                    if (!enqueue(addrToIdx[h.handlerCodeAddress] ?: return false)) return false
                }
            }
        }
        if (insn.gboardWritesRegisterOrWideHighHalf(targetReg)) continue
        when {
            insn.opcode in GBOARD_RETURN_OR_THROW_OPCODES -> Unit
            insn.gboardIsGoto() ->
                if (!enqueue(instructions.gboardResolveBranchTargetIndex(codeAddrs, idx) ?: return false)) return false
            insn.opcode in GBOARD_IF_BRANCH_OPCODES ->
                if (!enqueue(idx + 1) || !enqueue(instructions.gboardResolveBranchTargetIndex(codeAddrs, idx) ?: return false)) {
                    return false
                }
            insn.opcode == Opcode.PACKED_SWITCH || insn.opcode == Opcode.SPARSE_SWITCH -> {
                if (!enqueue(idx + 1)) return false
                val payload = instructions[instructions.gboardResolveBranchTargetIndex(codeAddrs, idx) ?: return false] as? SwitchPayload
                    ?: return false
                for (el in payload.switchElements) {
                    if (!enqueue(addrToIdx[insnAddr + el.offset] ?: return false)) return false
                }
            }
            else -> if (!enqueue(idx + 1)) return false
        }
    }
    return true
}

private fun Instruction.gboardWritesRegisterOrWideHighHalf(reg: Int): Boolean =
    this is OneRegisterInstruction && opcode != Opcode.CHECK_CAST && opcode.setsRegister() &&
        (registerA == reg || (opcode.setsWideRegister() && registerA + 1 == reg))

private fun Instruction.gboardMayReadRegisterOrWidePair(targetReg: Int): Boolean {
    val op = opcode.name.lowercase()
    return when (this) {
        is RegisterRangeInstruction -> targetReg in startRegister until (startRegister + registerCount)
        is FiveRegisterInstruction -> targetReg in gboardInvokeRegisters().orEmpty()
        is ThreeRegisterInstruction -> if (!opcode.setsRegister()) {
            registerA == targetReg || (opcode == Opcode.APUT_WIDE && registerA + 1 == targetReg) ||
                registerB == targetReg || registerC == targetReg
        } else {
            val wideB = "-long" in op || "-double" in op
            val wideC = wideB && !op.startsWith("shl-") && !op.startsWith("shr-") && !op.startsWith("ushr-")
            registerB == targetReg || (wideB && registerB + 1 == targetReg) ||
                registerC == targetReg || (wideC && registerC + 1 == targetReg)
        }
        is TwoRegisterInstruction -> when {
            !opcode.setsRegister() ->
                registerA == targetReg || (opcode == Opcode.IPUT_WIDE && registerA + 1 == targetReg) || registerB == targetReg
            op.endsWith("/2addr") -> {
                val wideA = "-long/" in op || "-double/" in op
                val wideB = wideA && !op.startsWith("shl-") && !op.startsWith("shr-") && !op.startsWith("ushr-")
                registerA == targetReg || (wideA && registerA + 1 == targetReg) ||
                    registerB == targetReg || (wideB && registerB + 1 == targetReg)
            }
            else -> registerB == targetReg || (opcode in GBOARD_WIDE_UNARY_SOURCE_OPCODES && registerB + 1 == targetReg)
        }
        is OneRegisterInstruction -> when {
            opcode == Opcode.CHECK_CAST -> registerA == targetReg
            opcode.setsRegister() -> false
            else -> registerA == targetReg ||
                ((opcode == Opcode.RETURN_WIDE || opcode == Opcode.SPUT_WIDE) && registerA + 1 == targetReg)
        }
        else -> opcode != Opcode.NOP && opcode != Opcode.RETURN_VOID && !gboardIsGoto() &&
            this !is SwitchPayload && this !is ArrayPayload
    }
}
