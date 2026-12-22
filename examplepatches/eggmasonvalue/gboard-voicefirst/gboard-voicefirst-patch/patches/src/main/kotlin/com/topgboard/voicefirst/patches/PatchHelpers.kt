package com.topgboard.voicefirst.patches

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.BytecodePatchContext
import app.morphe.patcher.util.proxy.mutableTypes.MutableClass
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.builder.MutableMethodImplementation
import com.android.tools.smali.dexlib2.iface.ClassDef
import com.android.tools.smali.dexlib2.iface.Method
import com.android.tools.smali.dexlib2.iface.instruction.FiveRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.Instruction
import com.android.tools.smali.dexlib2.iface.instruction.OffsetInstruction
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.instruction.RegisterRangeInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ThreeRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.TwoRegisterInstruction
import com.android.tools.smali.dexlib2.iface.reference.FieldReference
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import com.android.tools.smali.dexlib2.iface.reference.StringReference
import com.android.tools.smali.dexlib2.immutable.ImmutableMethod

internal fun Instruction.stringLiteralOrNull(): String? =
    if (opcode == Opcode.CONST_STRING || opcode == Opcode.CONST_STRING_JUMBO) {
        ((this as? ReferenceInstruction)?.reference as? StringReference)?.string
    } else {
        null
    }

internal fun Instruction.methodRefOrNull(): MethodReference? =
    (this as? ReferenceInstruction)?.reference as? MethodReference

internal fun Instruction.fieldRefOrNull(): FieldReference? =
    (this as? ReferenceInstruction)?.reference as? FieldReference

internal fun Method.containsString(value: String): Boolean =
    implementation?.instructions?.any { it.stringLiteralOrNull() == value } == true

internal fun ClassDef.containsString(value: String): Boolean =
    methods.any { it.containsString(value) }

internal fun BytecodePatchContext.findClassByString(value: String): MutableClass {
    val def = classDefByOrNull { it.containsString(value) }
        ?: error("Class containing string \"$value\" not found")
    return mutableClassDefBy(def)
}

internal fun BytecodePatchContext.findClassByStringOrNull(value: String): MutableClass? {
    val def = classDefByOrNull { it.containsString(value) } ?: return null
    return mutableClassDefBy(def)
}

internal fun BytecodePatchContext.findClassByPredicate(
    description: String,
    predicate: (ClassDef) -> Boolean,
): MutableClass {
    val def = classDefByOrNull(predicate) ?: error("Class matching [$description] not found")
    return mutableClassDefBy(def)
}

internal fun MutableClass.findMethod(
    description: String,
    predicate: (MutableMethod) -> Boolean,
): MutableMethod = methods.firstOrNull(predicate)
    ?: error("Method [$description] not found in $type")

internal fun MutableMethod.returnIndices(): List<Int> =
    implementation?.instructions?.withIndex()
        ?.filter {
            it.value.opcode == Opcode.RETURN ||
                it.value.opcode == Opcode.RETURN_OBJECT ||
                it.value.opcode == Opcode.RETURN_VOID ||
                it.value.opcode == Opcode.RETURN_WIDE
        }
        ?.map { it.index }
        ?: emptyList()

/**
 * Finds an aabw (AccessoryInputModeNotification) static `()Z` is-active check that
 * references exactly the given zyr enum field (e.g. isVoice / isRambler) and no other
 * zyr enum field. Shared by the Rambler-in-toolbar and auto-collapse patches.
 */
internal fun findAabwIsMethod(
    aabwClass: MutableClass,
    enumFieldRef: String,
): String {
    val m = aabwClass.methods.firstOrNull { method ->
        val insns = method.implementation?.instructions ?: return@firstOrNull false
        method.returnType == "Z" &&
            method.parameterTypes.isEmpty() &&
            insns.size in 2..35 &&
            insns.any { it.fieldRefOrNull()?.toString() == enumFieldRef } &&
            insns.none { it.fieldRefOrNull()?.definingClass == enumFieldRef.substringBefore("->") && it.fieldRefOrNull()?.toString() != enumFieldRef }
    } ?: error("No aabw is-active method referencing $enumFieldRef")
    return "${aabwClass.type}->${m.name}()Z"
}

/**
 * Replaces the bytecode body of [method] on [owner] with [smali] using [registerCount]
 * total registers (including parameters). Useful for rewriting stub host-bridge methods on
 * `VoiceFirstRuntime` with direct typed Dalvik instructions discovered at patch time.
 */
internal fun replaceMethodBody(
    owner: MutableClass,
    method: MutableMethod,
    registerCount: Int,
    smali: String,
): MutableMethod {
    val replacement = MutableMethod(
        ImmutableMethod(
            method.definingClass,
            method.name,
            method.parameters,
            method.returnType,
            method.accessFlags,
            method.annotations,
            method.hiddenApiRestrictions,
            MutableMethodImplementation(registerCount),
        ),
    )
    replacement.addInstructions(0, smali)
    val inDirect = owner.directMethods.contains(method)
    val inVirtual = owner.virtualMethods.contains(method)
    check(inDirect || inVirtual) {
        "Method ${method.definingClass}->${method.name} not found on owner ${owner.type}"
    }
    val targetSet = if (inDirect) owner.directMethods else owner.virtualMethods
    targetSet.remove(method)
    targetSet.add(replacement)
    return replacement
}

// ---------------------------------------------------------------------------
// Dead-register verification (fail-loud; never guess a scratch register)
// ---------------------------------------------------------------------------

private val PURE_WRITE_ONE_REGISTER = setOf(
    Opcode.MOVE_RESULT, Opcode.MOVE_RESULT_WIDE, Opcode.MOVE_RESULT_OBJECT,
    Opcode.MOVE_EXCEPTION,
    Opcode.CONST_4, Opcode.CONST_16, Opcode.CONST, Opcode.CONST_HIGH16,
    Opcode.CONST_WIDE_16, Opcode.CONST_WIDE_32, Opcode.CONST_WIDE, Opcode.CONST_WIDE_HIGH16,
    Opcode.CONST_STRING, Opcode.CONST_STRING_JUMBO, Opcode.CONST_CLASS,
    Opcode.SGET, Opcode.SGET_WIDE, Opcode.SGET_OBJECT, Opcode.SGET_BOOLEAN,
    Opcode.SGET_BYTE, Opcode.SGET_CHAR, Opcode.SGET_SHORT,
    Opcode.NEW_INSTANCE, Opcode.NEW_ARRAY,
)

private val PURE_WRITE_TWO_REGISTERS = setOf(
    Opcode.MOVE, Opcode.MOVE_WIDE, Opcode.MOVE_OBJECT,
    Opcode.MOVE_FROM16, Opcode.MOVE_WIDE_FROM16, Opcode.MOVE_OBJECT_FROM16,
    Opcode.MOVE_16, Opcode.MOVE_WIDE_16, Opcode.MOVE_OBJECT_16,
    Opcode.IGET, Opcode.IGET_WIDE, Opcode.IGET_OBJECT, Opcode.IGET_BOOLEAN,
    Opcode.IGET_BYTE, Opcode.IGET_CHAR, Opcode.IGET_SHORT,
    Opcode.ARRAY_LENGTH, Opcode.CHECK_CAST, Opcode.INSTANCE_OF,
)

private fun registersOf(insn: Instruction): List<Int> = when (insn) {
    is RegisterRangeInstruction ->
        (insn.startRegister until insn.startRegister + insn.registerCount).toList()
    is FiveRegisterInstruction ->
        listOf(insn.registerC, insn.registerD, insn.registerE, insn.registerF, insn.registerG)
            .take(insn.registerCount)
    is ThreeRegisterInstruction ->
        listOf(insn.registerA, insn.registerB, insn.registerC)
    is TwoRegisterInstruction ->
        listOf(insn.registerA, insn.registerB)
    is OneRegisterInstruction ->
        listOf(insn.registerA)
    else -> emptyList()
}

private fun isPureWriteTo(insn: Instruction, reg: Int): Boolean = when (insn) {
    is RegisterRangeInstruction, is FiveRegisterInstruction -> false
    is ThreeRegisterInstruction ->
        insn.registerA == reg && insn.registerB != reg && insn.registerC != reg
    is TwoRegisterInstruction ->
        insn.registerA == reg && insn.registerB != reg && insn.opcode in PURE_WRITE_TWO_REGISTERS
    is OneRegisterInstruction ->
        insn.registerA == reg && insn.opcode in PURE_WRITE_ONE_REGISTER
    else -> false
}

/**
 * Fails unless [reg] is dead at [fromIdx] along every control-flow path reachable
 * from [fromIdx] before [reg] is overwritten by a pure write. Handles branches,
 * diamonds, and loops exactly, without false positives from unrelated loops later
 * in the method. Switch payloads make target analysis unreliable, so any reachable
 * switch fails loud.
 */
internal fun checkRegisterDeadFrom(
    insns: List<Instruction>,
    fromIdx: Int,
    reg: Int,
    description: String,
) {
    check(fromIdx in insns.indices) { "$description: insertion index $fromIdx out of range" }
    val addresses = IntArray(insns.size)
    val indexByAddress = HashMap<Int, Int>()
    var address = 0
    for (i in insns.indices) {
        addresses[i] = address
        indexByAddress[address] = i
        address += insns[i].codeUnits
    }

    val visited = BooleanArray(insns.size)
    val stack = ArrayDeque<Int>()
    stack.addLast(fromIdx)

    while (stack.isNotEmpty()) {
        val i = stack.removeLast()
        if (i !in insns.indices || visited[i]) continue
        visited[i] = true

        val insn = insns[i]
        val op = insn.opcode
        check(
            op != Opcode.PACKED_SWITCH &&
                op != Opcode.SPARSE_SWITCH &&
                op != Opcode.PACKED_SWITCH_PAYLOAD &&
                op != Opcode.SPARSE_SWITCH_PAYLOAD,
        ) { "$description: switch instruction/payload reachable, cannot verify v$reg liveness" }

        if (reg in registersOf(insn)) {
            if (isPureWriteTo(insn, reg)) {
                continue // Path safely overwrites reg before any read
            }
            error("$description: v$reg is read before it is written at instruction $i ($op)")
        }

        val isReturnOrThrow = op == Opcode.RETURN || op == Opcode.RETURN_OBJECT ||
            op == Opcode.RETURN_VOID || op == Opcode.RETURN_WIDE || op == Opcode.THROW
        if (isReturnOrThrow) continue

        val isUnconditionalGoto = op == Opcode.GOTO || op == Opcode.GOTO_16 || op == Opcode.GOTO_32
        if (insn is OffsetInstruction) {
            val targetIdx = indexByAddress[addresses[i] + insn.codeOffset]
            if (targetIdx != null && !visited[targetIdx]) {
                stack.addLast(targetIdx)
            }
        }
        if (!isUnconditionalGoto && i + 1 in insns.indices && !visited[i + 1]) {
            stack.addLast(i + 1)
        }
    }
}
