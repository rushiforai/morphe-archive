/*
 * Copyright 2025 Morphe (https://github.com/MorpheApp/morphe-patches)
 * Hard forked from ReVanced (https://gitlab.com/ReVanced/revanced-patches).
 * Licensed under GNU GPLv3 with Additional Terms under Section 7 (see NOTICE).
 * Section 7b attribution satisfied by retaining this comment block.
 */
@file:Suppress("CONTEXT_RECEIVERS_DEPRECATED")

package app.morphe.util

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.addInstruction
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.addInstructionsWithLabels
import app.morphe.patcher.extensions.InstructionExtensions.getInstruction
import app.morphe.patcher.extensions.InstructionExtensions.instructions
import app.morphe.patcher.extensions.InstructionExtensions.removeInstruction
import app.morphe.patcher.patch.BytecodePatchContext
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.util.proxy.mutableTypes.MutableClass
import app.morphe.patcher.util.proxy.mutableTypes.MutableField
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod.Companion.toMutable
import app.morphe.patcher.util.smali.ExternalLabel
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.Opcode.*
import com.android.tools.smali.dexlib2.iface.*
import com.android.tools.smali.dexlib2.iface.instruction.*
import com.android.tools.smali.dexlib2.iface.reference.*
import com.android.tools.smali.dexlib2.immutable.*
import com.android.tools.smali.dexlib2.util.MethodUtil

fun MutableClass.findMutableMethodOf(method: MethodReference) = methods.first { MethodUtil.methodSignaturesMatch(it, method) }

fun MutableMethod.injectHideViewCall(insertIndex: Int, viewRegister: Int, classDescriptor: String, targetMethod: String) {
    val invoke = if (viewRegister < 16) "invoke-static { v$viewRegister }" else "invoke-static/range { v$viewRegister .. v$viewRegister }"
    addInstruction(insertIndex, "$invoke, $classDescriptor->$targetMethod(Landroid/view/View;)V")
}

fun MutableMethod.addInstructionsAtControlFlowLabel(insertIndex: Int, instructions: String, vararg externalLabels: ExternalLabel) {
    addInstruction(insertIndex + 1, getInstruction(insertIndex))
    addInstructionsWithLabels(insertIndex + 1, instructions, *externalLabels)
    removeInstruction(insertIndex)
}

fun Method.indexOfFirstLiteralInstruction(literal: Long) =
    implementation?.instructions?.indexOfFirst { (it as? WideLiteralInstruction)?.wideLiteral == literal } ?: -1

fun Method.indexOfFirstLiteralInstructionOrThrow(literal: Long): Int =
    indexOfFirstLiteralInstruction(literal).takeIf { it >= 0 } ?: throw PatchException("Could not find long literal: $literal")

fun Method.containsLiteralInstruction(literal: Long) = indexOfFirstLiteralInstruction(literal) >= 0

inline fun <reified T : Reference> Instruction.getReference() = (this as? ReferenceInstruction)?.reference as? T

fun Method.indexOfFirstInstruction(targetOpcode: Opcode) = indexOfFirstInstruction(0, targetOpcode)
fun Method.indexOfFirstInstruction(startIndex: Int = 0, targetOpcode: Opcode) = indexOfFirstInstruction(startIndex) { opcode == targetOpcode }
fun Method.indexOfFirstInstruction(startIndex: Int = 0, filter: Instruction.() -> Boolean): Int {
    val insns = implementation?.instructions ?: return -1
    val idx = (if (startIndex != 0) insns.drop(startIndex) else insns).indexOfFirst(filter)
    return if (idx >= 0) startIndex + idx else -1
}

fun Method.indexOfFirstInstructionOrThrow(targetOpcode: Opcode) = indexOfFirstInstructionOrThrow(0, targetOpcode)
fun Method.indexOfFirstInstructionOrThrow(startIndex: Int = 0, targetOpcode: Opcode) = indexOfFirstInstructionOrThrow(startIndex) { opcode == targetOpcode }
fun Method.indexOfFirstInstructionOrThrow(startIndex: Int = 0, filter: Instruction.() -> Boolean): Int =
    indexOfFirstInstruction(startIndex, filter).takeIf { it >= 0 } ?: throw PatchException("Could not find instruction index")

fun Method.indexOfFirstStringInstruction(str: String) =
    indexOfFirstInstruction { opcode == CONST_STRING && getReference<StringReference>()?.string == str }

fun Method.indexOfFirstStringInstructionOrThrow(str: String): Int =
    indexOfFirstStringInstruction(str).takeIf { it >= 0 }
        ?: throw PatchException("Found string value for: '$str' but method does not contain the id: $this")

fun Method.findInstructionIndicesReversed(filter: Instruction.() -> Boolean): List<Int> =
    instructions.withIndex().filter { (_, ins) -> filter(ins) }.map { (i, _) -> i }.asReversed()

fun Method.findInstructionIndicesReversedOrThrow(filter: Instruction.() -> Boolean): List<Int> =
    findInstructionIndicesReversed(filter).ifEmpty { throw PatchException("No matching instructions found in: $this") }

internal fun MutableMethod.insertLiteralOverride(literal: Long, extensionMethodDescriptor: String) =
    insertLiteralOverride(indexOfFirstLiteralInstructionOrThrow(literal), extensionMethodDescriptor)

internal fun MutableMethod.insertLiteralOverride(literalIndex: Int, extensionMethodDescriptor: String) {
    val index = indexOfFirstInstructionOrThrow(literalIndex, MOVE_RESULT)
    val reg = getInstruction<OneRegisterInstruction>(index).registerA
    val op = if (reg < 16) "invoke-static { v$reg }" else "invoke-static/range { v$reg .. v$reg }"
    addInstructions(index + 1, "$op, $extensionMethodDescriptor\nmove-result v$reg")
}

internal fun MutableMethod.insertLiteralOverride(literal: Long, override: Boolean) =
    insertLiteralOverride(indexOfFirstLiteralInstructionOrThrow(literal), override)

internal fun MutableMethod.insertLiteralOverride(literalIndex: Int, override: Boolean) {
    val index = indexOfFirstInstructionOrThrow(literalIndex, MOVE_RESULT)
    val reg = getInstruction<OneRegisterInstruction>(index).registerA
    addInstruction(index + 1, "const v$reg, ${override.toHexString()}")
}

fun Method.cloneMutable(
    name: String = this.name,
    accessFlags: Int = this.accessFlags,
    parameters: List<MethodParameter> = this.parameters,
    returnType: String = this.returnType,
    additionalRegisters: Int = 0,
): MutableMethod {
    check(additionalRegisters >= 0) { "Additional registers cannot be negative" }
    val hasImpl = implementation != null
    val oldP0 = if (hasImpl) p0Register else 0
    val clonedImpl = implementation?.let {
        ImmutableMethodImplementation(it.registerCount + additionalRegisters, it.instructions, it.tryBlocks, it.debugItems)
    }
    return ImmutableMethod(definingClass, name, parameters, returnType, accessFlags, annotations, hiddenApiRestrictions, clonedImpl).toMutable().apply {
        val isInstance = !AccessFlags.STATIC.isSet(accessFlags)
        if (hasImpl && additionalRegisters > 0 && (parameters.isNotEmpty() || isInstance)) {
            var idx = 0
            var added = 0
            var dest = oldP0
            var src = 0
            if (isInstance) {
                addInstructions(idx++, "move-object/from16 v$dest, p$src")
                added++
                dest++
                src++
            }
            for (p in parameters) {
                val op = when {
                    p.type == "J" || p.type == "D" -> "move-wide/from16"
                    p.type.startsWith('L') || p.type.startsWith('[') -> "move-object/from16"
                    else -> "move/from16"
                }
                addInstructions(idx++, "$op v$dest, p$src")
                added++
                val w = if (op == "move-wide/from16") 2 else 1
                dest += w
                src += w
            }
            if (added != numberOfParameterRegistersLogical) {
                throw IllegalStateException("Added instructions ($added) != parameter registers ($numberOfParameterRegistersLogical)")
            }
        }
    }
}

fun Boolean.toHexString() = if (this) "0x1" else "0x0"

val Method.numberOfParameterRegistersLogical: Int
    get() = parameters.size + if (AccessFlags.STATIC.isSet(accessFlags)) 0 else 1

val Method.p0Register: Int
    get() {
        val impl = implementation ?: throw IllegalStateException("Method has no implementation: $this")
        val paramRegs = parameterTypes.sumOf { if (it == "J" || it == "D") 2 else 1 } + if (AccessFlags.STATIC.isSet(accessFlags)) 0 else 1
        return impl.registerCount - paramRegs
    }

private const val RETURN_TYPE_MISMATCH = "Mismatch between override type and Method return type"

private fun MutableMethod.checkAndOverride(expected: Char, value: String, late: Boolean) {
    check(returnType.first() == expected) { RETURN_TYPE_MISMATCH }
    overrideReturnValue(value, late)
}

fun MutableMethod.returnEarly() = checkAndOverride('V', false.toHexString(), false)
fun MutableMethod.returnEarly(value: Boolean) = checkAndOverride('Z', value.toHexString(), false)
fun MutableMethod.returnEarly(value: Byte) = checkAndOverride('B', value.toString(), false)
fun MutableMethod.returnEarly(value: Short) = checkAndOverride('S', value.toString(), false)
fun MutableMethod.returnEarly(value: Char) = checkAndOverride('C', value.code.toString(), false)
fun MutableMethod.returnEarly(value: Int) = checkAndOverride('I', value.toString(), false)
fun MutableMethod.returnEarly(value: Long) = checkAndOverride('J', value.toString(), false)
fun MutableMethod.returnEarly(value: Float) = checkAndOverride('F', "0x" + Integer.toHexString(java.lang.Float.floatToRawIntBits(value)), false)
fun MutableMethod.returnEarly(value: Double) = checkAndOverride('D', value.toString(), false)
fun MutableMethod.returnEarly(value: String) {
    check(returnType == "Ljava/lang/String;" || returnType == "Ljava/lang/CharSequence;") { RETURN_TYPE_MISMATCH }
    overrideReturnValue(value, false)
}
fun MutableMethod.returnEarly(value: Void?) {
    check(returnType.first() == 'L' || returnType.first() == '[') { RETURN_TYPE_MISMATCH }
    overrideReturnValue(false.toHexString(), false)
}

fun MutableMethod.returnLate(value: Boolean) = checkAndOverride('Z', value.toHexString(), true)
fun MutableMethod.returnLate(value: Byte) = checkAndOverride('B', value.toString(), true)
fun MutableMethod.returnLate(value: Short) = checkAndOverride('S', value.toString(), true)
fun MutableMethod.returnLate(value: Char) = checkAndOverride('C', value.code.toString(), true)
fun MutableMethod.returnLate(value: Int) = checkAndOverride('I', value.toString(), true)
fun MutableMethod.returnLate(value: Long) = checkAndOverride('J', value.toString(), true)
fun MutableMethod.returnLate(value: Float) = checkAndOverride('F', "0x" + Integer.toHexString(java.lang.Float.floatToRawIntBits(value)), true)
fun MutableMethod.returnLate(value: Double) = checkAndOverride('D', value.toString(), true)
fun MutableMethod.returnLate(value: String) {
    check(returnType == "Ljava/lang/String;" || returnType == "Ljava/lang/CharSequence;") { RETURN_TYPE_MISMATCH }
    overrideReturnValue(value, true)
}
fun MutableMethod.returnLate(value: Void?) {
    check(returnType.first() == 'L' || returnType.first() == '[') { RETURN_TYPE_MISMATCH }
    overrideReturnValue(false.toHexString(), true)
}

private fun MutableMethod.overrideReturnValue(value: String, returnLate: Boolean) {
    val instructions = if (returnType == "Ljava/lang/String;" || returnType == "Ljava/lang/CharSequence;") {
        val escaped = value.replace("\\", "\\\\").replace("\"", "\\\"").replace("\n", "\\n").replace("\r", "\\r").replace("\t", "\\t")
        "const-string v0, \"$escaped\"\nreturn-object v0"
    } else when (returnType.first()) {
        'L', '[' -> "const/4 v0, 0x0\nreturn-object v0"
        'V' -> "return-void"
        'B', 'Z' -> "const/4 v0, $value\nreturn v0"
        'S', 'C' -> "const/16 v0, $value\nreturn v0"
        'I', 'F' -> "const v0, $value\nreturn v0"
        'J', 'D' -> "const-wide v0, $value\nreturn-wide v0"
        else -> throw Exception("Return type is not supported: $this")
    }
    if (returnLate) {
        findInstructionIndicesReversedOrThrow { opcode == RETURN || opcode == RETURN_WIDE || opcode == RETURN_OBJECT }
            .forEach { addInstructionsAtControlFlowLabel(it, instructions) }
    } else addInstructions(0, instructions)
}

internal fun MutableField.removeFlags(vararg flags: AccessFlags) {
    if (flags.isEmpty()) return
    this.accessFlags = this.accessFlags and flags.fold(0) { acc, f -> acc or f.value }.inv()
}

context(patchContext: BytecodePatchContext)
internal fun setExtensionIsPatchIncluded(patchExtensionClassType: String, methodName: String = "isPatchIncluded") = with(patchContext) {
    val fp = Fingerprint(
        definingClass = patchExtensionClassType, name = methodName, returnType = "Z", parameters = emptyList(),
        custom = { m, _ -> AccessFlags.STATIC.isSet(m.accessFlags) },
    )
    (fp.methodOrNull ?: throw PatchException("Could not find required extension method: $patchExtensionClassType->$methodName()Z")).returnEarly(true)
}

context(patchContext: BytecodePatchContext)
fun Fingerprint.matchAllMethodIndicesForEach(requireMatches: Boolean = true, block: MutableMethod.(Int) -> Unit) = with(patchContext) {
    requireNotNull(filters)
    require(filters!!.size == 1) { "Fingerprint must contain exactly 1 filter" }
    val matches = matchAllOrNull()
    if (matches == null) {
        if (requireMatches) throw PatchException("Could not find any matches of $this")
        return@with
    }
    val filter = filters!!.first()
    matches.forEach { m ->
        val method = m.method
        method.findInstructionIndicesReversedOrThrow { filter.matches(method, this) }.forEach { block(method, it) }
    }
}

/** Static D8/R8 parameter-register clobber checks for return-site bytecode hooks. */
object ReturnVoidSafety {
    fun parameterRegister(method: Method, paramIndex: Int): Int? {
        val impl = method.implementation ?: return null
        val paramRegCount = (if (AccessFlags.STATIC.isSet(method.accessFlags)) 0 else 1) +
            method.parameterTypes.sumOf { if (it == "J" || it == "D") 2 else 1 }
        val firstParamReg = impl.registerCount - paramRegCount
        val target = firstParamReg + paramIndex
        return if (target in firstParamReg until impl.registerCount) target else null
    }

    fun isParameterSafeAt(method: Method, insertIndex: Int, paramIndex: Int): Boolean {
        val impl = method.implementation ?: return false
        val insns = impl.instructions.toList()
        if (insertIndex !in insns.indices) return false
        val targetReg = parameterRegister(method, paramIndex) ?: return false

        val n = insns.size
        val insnOffset = IntArray(n)
        val offsetToIdx = HashMap<Int, Int>(n * 2)
        var pc = 0
        for (i in 0 until n) {
            insnOffset[i] = pc
            offsetToIdx[pc] = i
            pc += insns[i].codeUnits
        }
        val preds = Array(n) { ArrayList<Int>(2) }
        for (i in 0 until n) {
            val ins = insns[i]
            val op = ins.opcode
            if (op == PACKED_SWITCH_PAYLOAD || op == SPARSE_SWITCH_PAYLOAD || op == ARRAY_PAYLOAD) continue
            val isTerm = op == RETURN_VOID || op == RETURN || op == RETURN_WIDE || op == RETURN_OBJECT ||
                op == THROW || op == GOTO || op == GOTO_16 || op == GOTO_32
            if (!isTerm && i + 1 < n) preds[i + 1].add(i)
            if (op == PACKED_SWITCH || op == SPARSE_SWITCH) {
                val payload = offsetToIdx[insnOffset[i] + (ins as OffsetInstruction).codeOffset]?.let { insns[it] as? SwitchPayload }
                payload?.switchElements?.forEach { elem -> offsetToIdx[insnOffset[i] + elem.offset]?.let { preds[it].add(i) } }
            } else if (ins is OffsetInstruction) offsetToIdx[insnOffset[i] + ins.codeOffset]?.let { preds[it].add(i) }
            for (tb in impl.tryBlocks) {
                if (insnOffset[i] in tb.startCodeAddress until (tb.startCodeAddress + tb.codeUnitCount)) {
                    for (eh in tb.exceptionHandlers) offsetToIdx[eh.handlerCodeAddress]?.let { preds[it].add(i) }
                }
            }
        }
        val visited = BooleanArray(n)
        val queue = ArrayDeque<Int>()
        for (p in preds[insertIndex]) {
            if (!visited[p]) {
                visited[p] = true
                queue.add(p)
            }
        }
        while (queue.isNotEmpty()) {
            val idx = queue.removeFirst()
            if (writesRegister(insns[idx], targetReg)) return false
            for (p in preds[idx]) {
                if (!visited[p]) {
                    visited[p] = true
                    queue.add(p)
                }
            }
        }
        return true
    }

    fun findSafeReturnIndices(method: Method, returnOpcode: Opcode = RETURN_VOID, vararg paramIndices: Int): List<Int> {
        val insns = method.implementation?.instructions?.toList() ?: return emptyList()
        return insns.indices.reversed().filter { insns[it].opcode == returnOpcode && paramIndices.all { p -> isParameterSafeAt(method, it, p) } }
    }

    private fun writesRegister(ins: Instruction, targetReg: Int): Boolean {
        val op = ins.opcode
        if (!op.setsRegister() && !op.setsWideRegister()) return false
        val destReg = (ins as? OneRegisterInstruction)?.registerA ?: return false
        return destReg == targetReg || (op.setsWideRegister() && destReg + 1 == targetReg)
    }
}
