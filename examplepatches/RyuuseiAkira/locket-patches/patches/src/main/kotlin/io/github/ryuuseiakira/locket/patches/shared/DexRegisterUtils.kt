// patches/src/main/kotlin/io/github/ryuuseiakira/locket/patches/shared/DexRegisterUtils.kt
// Kotlin / Morphe Patcher (JVM 11, Android API 26) / Dalvik register liveness, label-preserving shifts & synthetic delegation

package io.github.ryuuseiakira.locket.patches.shared

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.instructions
import app.morphe.patcher.extensions.InstructionExtensions.replaceInstruction
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.mutableClassDefBy
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod.Companion.toMutable
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.builder.Label
import com.android.tools.smali.dexlib2.builder.MutableMethodImplementation
import com.android.tools.smali.dexlib2.iface.Annotation
import com.android.tools.smali.dexlib2.iface.instruction.FiveRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.Instruction
import com.android.tools.smali.dexlib2.iface.instruction.OffsetInstruction
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.instruction.RegisterRangeInstruction
import com.android.tools.smali.dexlib2.iface.instruction.SwitchPayload
import com.android.tools.smali.dexlib2.iface.instruction.ThreeRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.TwoRegisterInstruction
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import com.android.tools.smali.dexlib2.immutable.ImmutableMethod
import com.android.tools.smali.dexlib2.immutable.ImmutableMethodParameter

internal fun MutableMethod.parameterWordCount(): Int {
    val thisSlot = if (AccessFlags.STATIC.isSet(accessFlags)) 0 else 1
    var paramWords = 0
    for (p in parameterTypes) {
        val s = p.toString()
        paramWords += if (s == "J" || s == "D") 2 else 1
    }
    return thisSlot + paramWords
}

internal fun MutableMethod.localRegisterCount(): Int {
    val impl = implementation ?: return 0
    return (impl.registerCount - parameterWordCount()).coerceAtLeast(0)
}

/** Returns `true` iff parameter slot [paramSlot] (`0` for `p0`) is never overwritten by a narrow or wide instruction. */
internal fun MutableMethod.isParamIntact(paramSlot: Int): Boolean {
    val impl = implementation ?: return false
    val paramWords = parameterWordCount()
    if (paramSlot !in 0 until paramWords) return false
    val targetReg = impl.registerCount - paramWords + paramSlot
    return impl.instructions.none { ins ->
        ins is OneRegisterInstruction && (
            (ins.opcode.setsRegister() && ins.registerA == targetReg) ||
                (ins.opcode.setsWideRegister() && ins.registerA + 1 == targetReg)
            )
    }
}

private val SMALI_PARAM_REG_REGEX = Regex("""\bp(\d+)\b""")
private val SMALI_PARAM_RANGE_REGEX = Regex("""\bp(\d+)\s*\.\.\s*p(\d+)\b""")
private val SMALI_NON_OPERAND_REGEX = Regex("""#.*|L[^;\s]+;|->[^\r\n]*""")

/** Formats a raw Dalvik register index (`0 until registerCount`) into its exact smali name (`vN` or `pN`). */
internal fun MutableMethod.smaliRegisterName(rawReg: Int): String {
    val locals = localRegisterCount()
    return if (rawReg < locals) "v$rawReg" else "p${rawReg - locals}"
}

/**
 * Returns the raw Dalvik register indices occupied by 64-bit wide (`J`/`D`) parameter register
 * pairs derived from [parameterTypes] (both low and high halves of each wide parameter).
 */
internal fun MutableMethod.wideParameterRegisters(): Set<Int> {
    var slot = localRegisterCount() + if (AccessFlags.STATIC.isSet(accessFlags)) 0 else 1
    val wideRegs = mutableSetOf<Int>()
    for (paramType in parameterTypes) {
        val typeStr = paramType.toString()
        if (typeStr == "J" || typeStr == "D") {
            wideRegs.add(slot)
            wideRegs.add(slot + 1)
            slot += 2
        } else {
            slot += 1
        }
    }
    return wideRegs
}

/**
 * Wide-pair (`J`/`D`) and backward-edge-aware register liveness check: returns `true` if raw
 * Dalvik register [reg] (`0 until registerCount`) belongs to a wide parameter pair or may be read
 * at or after [startIndex] (scanning from `0` whenever any branch, `packed-switch`/`sparse-switch`
 * target, or `try`/`catch` handler reachable from `[startIndex, end)` transfers control before
 * [startIndex]).
 */
internal fun MutableMethod.isRegisterReadFrom(startIndex: Int, reg: Int): Boolean {
    if (reg in wideParameterRegisters()) return true
    val insns = instructions
    if (insns.isEmpty() || startIndex >= insns.size) return false

    val safeStart = startIndex.coerceAtLeast(0)
    val unitOffsets = IntArray(insns.size)
    val unitToIndex = HashMap<Int, Int>(insns.size * 2)
    var unitPos = 0
    for (idx in insns.indices) {
        unitOffsets[idx] = unitPos
        unitToIndex[unitPos] = idx
        unitPos += insns[idx].codeUnits
    }
    val startUnit = unitOffsets[safeStart]

    var hasBackwardEdgeBeforeStart = false
    var hasBackwardEdgeToOrBeforeStart = false
    for (idx in safeStart until insns.size) {
        val insn = insns[idx]
        val offInsn = insn as? OffsetInstruction ?: continue
        val op = insn.opcode
        if (op == Opcode.PACKED_SWITCH || op == Opcode.SPARSE_SWITCH) {
            val payloadUnit = unitOffsets[idx] + offInsn.codeOffset
            val payloadIdx = unitToIndex[payloadUnit]
            val payload = if (payloadIdx != null) insns[payloadIdx] as? SwitchPayload else null
            payload?.switchElements?.forEach { elem ->
                val targetUnit = unitOffsets[idx] + elem.offset
                if (targetUnit < startUnit) hasBackwardEdgeBeforeStart = true
                if (targetUnit <= startUnit) hasBackwardEdgeToOrBeforeStart = true
            }
        } else if (offInsn.codeOffset < 0) {
            val targetUnit = unitOffsets[idx] + offInsn.codeOffset
            if (targetUnit < startUnit) hasBackwardEdgeBeforeStart = true
            if (targetUnit <= startUnit) hasBackwardEdgeToOrBeforeStart = true
        }
    }

    val tryBlocks = implementation?.tryBlocks.orEmpty()
    for (tryBlock in tryBlocks) {
        val tryEndUnit = tryBlock.startCodeAddress + tryBlock.codeUnitCount
        if (tryEndUnit > startUnit) {
            for (handler in tryBlock.exceptionHandlers) {
                if (handler.handlerCodeAddress < startUnit) hasBackwardEdgeBeforeStart = true
                if (handler.handlerCodeAddress <= startUnit) hasBackwardEdgeToOrBeforeStart = true
            }
        }
    }

    // A local register that has never been written in `0 until safeStart` and cannot be reached
    // via any backward branch/switch/catch-handler targeting `<= startUnit` is provably
    // uninitialized (dead) at `safeStart` by Dalvik's definite-assignment rules.
    if (!hasBackwardEdgeToOrBeforeStart && reg < localRegisterCount()) {
        val writtenBeforeStart = (0 until safeStart).any { idx ->
            val insn = insns[idx] as? OneRegisterInstruction ?: return@any false
            val op = insn.opcode
            (op.setsRegister() && insn.registerA == reg) ||
                (op.setsWideRegister() && (insn.registerA == reg || insn.registerA + 1 == reg))
        }
        if (!writtenBeforeStart) {
            return false
        }
    }

    val scanFrom = if (hasBackwardEdgeBeforeStart) 0 else safeStart

    fun matchesSlot(baseReg: Int, wide: Boolean): Boolean =
        reg == baseReg || (wide && reg == baseReg + 1)

    for (i in scanFrom until insns.size) {
        val insn = insns[i]
        val op = insn.opcode
        val opName = op.name.uppercase().replace('-', '_').replace('/', '_')
        when (insn) {
            is FiveRegisterInstruction -> {
                val c = insn.registerCount
                if ((c >= 1 && insn.registerC == reg) ||
                    (c >= 2 && insn.registerD == reg) ||
                    (c >= 3 && insn.registerE == reg) ||
                    (c >= 4 && insn.registerF == reg) ||
                    (c >= 5 && insn.registerG == reg)
                ) {
                    return true
                }
            }
            is RegisterRangeInstruction -> {
                if (reg in insn.startRegister until (insn.startRegister + insn.registerCount)) {
                    return true
                }
            }
            is ThreeRegisterInstruction -> {
                if (!op.setsRegister() && !op.setsWideRegister()) {
                    val aWide = op == Opcode.APUT_WIDE
                    if (matchesSlot(insn.registerA, aWide) || insn.registerB == reg || insn.registerC == reg) {
                        return true
                    }
                } else {
                    val bWide = op == Opcode.CMP_LONG ||
                        op == Opcode.CMPL_DOUBLE ||
                        op == Opcode.CMPG_DOUBLE ||
                        opName.endsWith("_LONG") ||
                        opName.endsWith("_DOUBLE")
                    val cWide = bWide &&
                        op != Opcode.SHL_LONG &&
                        op != Opcode.SHR_LONG &&
                        op != Opcode.USHR_LONG
                    if (matchesSlot(insn.registerB, bWide) || matchesSlot(insn.registerC, cWide)) {
                        return true
                    }
                }
            }
            is TwoRegisterInstruction -> {
                if (opName.endsWith("_2ADDR")) {
                    val aWide = op.setsWideRegister()
                    val bWide = aWide &&
                        op != Opcode.SHL_LONG_2ADDR &&
                        op != Opcode.SHR_LONG_2ADDR &&
                        op != Opcode.USHR_LONG_2ADDR
                    if (matchesSlot(insn.registerA, aWide) || matchesSlot(insn.registerB, bWide)) {
                        return true
                    }
                } else if (!op.setsRegister() && !op.setsWideRegister()) {
                    val aWide = opName.startsWith("IPUT_WIDE")
                    if (matchesSlot(insn.registerA, aWide) || insn.registerB == reg) {
                        return true
                    }
                } else {
                    val bWide = op == Opcode.MOVE_WIDE ||
                        op == Opcode.MOVE_WIDE_FROM16 ||
                        op == Opcode.MOVE_WIDE_16 ||
                        op == Opcode.NEG_LONG ||
                        op == Opcode.NOT_LONG ||
                        op == Opcode.NEG_DOUBLE ||
                        opName.startsWith("LONG_TO_") ||
                        opName.startsWith("DOUBLE_TO_")
                    if (matchesSlot(insn.registerB, bWide)) {
                        return true
                    }
                }
            }
            is OneRegisterInstruction -> {
                if (!op.setsRegister() && !op.setsWideRegister()) {
                    val aWide = op == Opcode.RETURN_WIDE || opName.startsWith("SPUT_WIDE")
                    if (matchesSlot(insn.registerA, aWide)) {
                        return true
                    }
                }
            }
        }
    }
    return false
}

/**
 * Finds the lowest local register in `0 until min(localRegisterCount(), maxRegisterExclusive)`
 * that is not in [excludedRegs] and is verified dead at [startIndex] via [isRegisterReadFrom].
 */
internal fun MutableMethod.findDeadLocalRegister(
    startIndex: Int,
    excludedRegs: Set<Int> = emptySet(),
    maxRegisterExclusive: Int = 16,
): Int? {
    val upperBound = localRegisterCount().coerceAtMost(maxRegisterExclusive)
    return (0 until upperBound).firstOrNull { r ->
        r !in excludedRegs && !isRegisterReadFrom(startIndex, r)
    }
}

/**
 * Finds the instruction index immediately after `invoke-super ... -> <superMethodName>`,
 * falling back to `1` if the method body is minimal or already normalized.
 */
internal fun MutableMethod.indexAfterSuperCall(superMethodName: String): Int {
    val superIdx = instructions.indexOfFirst { insn ->
        insn.opcode == Opcode.INVOKE_SUPER &&
            ((insn as? ReferenceInstruction)?.reference as? MethodReference)?.name == superMethodName
    }
    return if (superIdx >= 0) superIdx + 1 else 1.coerceAtMost(instructions.size)
}

/**
 * Finds the instruction index immediately after `LocketPatchesSettings.init(Context)V` when
 * already injected into `MainApplication.onCreate`, falling back to `indexAfterSuperCall("onCreate")`
 * so `setDefaultLogMode` + `LocketPatchesSettings.init(p0)` always execute first right after `super.onCreate()`.
 */
internal fun MutableMethod.indexAfterSettingsInitOrSuper(): Int {
    val initIdx = instructions.indexOfFirst { insn ->
        val ref = (insn as? ReferenceInstruction)?.reference as? MethodReference
        ref != null &&
            ref.definingClass == LOCKET_PATCHES_SETTINGS_CLASS &&
            ref.name == "init" &&
            ref.parameterTypes.size == 1 &&
            ref.parameterTypes[0].toString() == "Landroid/content/Context;" &&
            ref.returnType == "V"
    }
    return if (initIdx >= 0) initIdx + 1 else indexAfterSuperCall("onCreate")
}

/**
 * Clones this method's original implementation into a private synthetic helper on its defining
 * class and replaces this method in `hostClass.methods` with a delegating wrapper having
 * [newLocalCount] local registers, preserving all original annotations (such as `@ReactMethod`)
 * exclusively on the wrapper so `0`-local methods keep 100% live toggle & Master-Pause support.
 */
internal fun MutableMethod.delegateOriginalBodyToSyntheticHelper(newLocalCount: Int): MutableMethod {
    require(name != "<init>" && name != "<clinit>") {
        "Cannot delegate constructor or static initializer $definingClass->$name to a synthetic helper."
    }
    val origImpl = implementation
        ?: throw PatchException("Method $definingClass->$name has no implementation.")
    val hostClass = mutableClassDefBy(definingClass)
    val isStatic = AccessFlags.STATIC.isSet(accessFlags)
    val inWords = parameterWordCount()
    val minReturnLocals = when (returnType) {
        "V" -> 0
        "J", "D" -> 2
        else -> 1
    }
    val effectiveLocals = maxOf(newLocalCount, minReturnLocals)

    val paramTypeStrings = parameterTypes.map { it.toString() }
    val paramSignature = paramTypeStrings.joinToString("")
    val sanitizedName = name.replace('<', '_').replace('>', '_')
    val helperName = "lp\$orig\$$sanitizedName\$${hostClass.methods.size}"
    val helperFlags = AccessFlags.PRIVATE.value or
        AccessFlags.SYNTHETIC.value or
        (if (isStatic) AccessFlags.STATIC.value else 0)

    val helperParams = parameters.map { param ->
        ImmutableMethodParameter(param.type, emptySet<Annotation>(), param.name)
    }
    val clonedParams = parameters.map { param ->
        ImmutableMethodParameter(param.type, param.annotations, param.name)
    }

    val syntheticHelper = ImmutableMethod(
        definingClass,
        helperName,
        helperParams,
        returnType,
        helperFlags,
        null,
        hiddenApiRestrictions,
        MutableMethodImplementation(origImpl),
    ).toMutable()

    val wrapperMethod = ImmutableMethod(
        definingClass,
        name,
        clonedParams,
        returnType,
        accessFlags,
        annotations,
        hiddenApiRestrictions,
        MutableMethodImplementation(inWords + effectiveLocals),
    ).toMutable()

    val invokeLine = if (inWords == 0) {
        "invoke-static {}, $definingClass->$helperName($paramSignature)$returnType"
    } else {
        val invokeOp = if (isStatic) "invoke-static/range" else "invoke-direct/range"
        val lastParam = inWords - 1
        "$invokeOp {p0 .. p$lastParam}, $definingClass->$helperName($paramSignature)$returnType"
    }
    val returnLines = when (returnType) {
        "V" -> "return-void"
        "J", "D" -> "move-result-wide v0\nreturn-wide v0"
        "Z", "B", "S", "C", "I", "F" -> "move-result v0\nreturn v0"
        else -> "move-result-object v0\nreturn-object v0"
    }
    wrapperMethod.addInstructions(0, "$invokeLine\n$returnLines")

    val targetInHost = hostClass.methods.firstOrNull { candidate ->
        candidate === this || (
            candidate.name == name &&
                candidate.returnType == returnType &&
                candidate.parameterTypes.size == paramTypeStrings.size &&
                candidate.parameterTypes.map { it.toString() } == paramTypeStrings
            )
    } ?: throw PatchException("Could not locate $definingClass->$name in ${hostClass.type}.methods.")

    hostClass.methods.remove(targetInHost)
    hostClass.methods.add(syntheticHelper)
    hostClass.methods.add(wrapperMethod)
    return wrapperMethod
}

/**
 * Replaces the instruction at [index] with [singleSmaliInstruction] (preserving all incoming
 * branch `Label`s and try-block boundaries attached to `instructions[index]`) and re-inserts
 * [displacedSmali] immediately afterward at `index + 1`.
 *
 * `dexlib2`'s `MutableMethodImplementation.addInstruction(index, insn)` inserts before `index`
 * without moving labels from the old `MethodLocation`, which turns code inserted before a
 * branch-targeted `return-object` (such as `UniversalFirebaseConfigModule.getAllValuesForApp`'s
 * loop exit after an unconditional `goto`) into unreachable dead code.
 */
internal fun MutableMethod.replaceAndShiftPreservingLabels(
    index: Int,
    singleSmaliInstruction: String,
    displacedSmali: String,
) {
    val trimmed = singleSmaliInstruction.trim()
    require(trimmed.isNotEmpty() && !trimmed.contains('\n') && !trimmed.contains('\r')) {
        "replaceAndShiftPreservingLabels requires exactly one Dalvik instruction: '$singleSmaliInstruction'"
    }
    replaceInstruction(index, trimmed)
    addInstructions(index + 1, displacedSmali)
}

/**
 * Inserts one or more smali instructions (including internal or trailing labels) immediately BEFORE
 * `instructions[index]` while migrating all pre-existing incoming `Label`s (branches, switch cases,
 * try-block boundaries, and catch handlers) from `instructions[index]` onto the first inserted
 * instruction. Any trailing label declared inside [smali] remains attached to the original
 * instruction so internal skip-branches jump cleanly over the hook directly to the displaced op.
 */
internal fun MutableMethod.hookBeforeInstructionPreservingLabels(
    index: Int,
    smali: String,
) {
    val impl = implementation
        ?: throw PatchException("Method $definingClass->$name has no implementation.")
    val beforeSize = impl.instructions.size
    if (index !in 0 until beforeSize) {
        throw PatchException("Invalid hook index $index for $definingClass->$name (size=$beforeSize).")
    }
    val preExistingLabels = impl.instructions[index].location.labels.toList()
    addInstructions(index, smali)
    val insertedCount = impl.instructions.size - beforeSize
    if (insertedCount <= 0 || preExistingLabels.isEmpty()) {
        return
    }
    val newFirstLoc = impl.instructions[index].location
    val shiftedOrigLoc = impl.instructions[index + insertedCount].location
    val movedLabels = ArrayList<Label>(preExistingLabels.size)
    val iter = shiftedOrigLoc.labels.iterator()
    while (iter.hasNext()) {
        val label = iter.next()
        if (preExistingLabels.any { it === label }) {
            iter.remove()
            movedLabels.add(label)
        }
    }
    for (label in movedLabels) {
        newFirstLoc.labels.add(label)
    }
}

/**
 * Inserts the smali returned by [smaliProvider] before EVERY instruction matching [returnOpcode]
 * in descending index order while preserving all incoming branch and try/catch labels via
 * [hookBeforeInstructionPreservingLabels]. Returns the original matching indices (descending).
 */
internal fun MutableMethod.hookBeforeAllReturns(
    returnOpcode: Opcode = Opcode.RETURN_VOID,
    smaliProvider: (retIdx: Int, returnInsn: Instruction) -> String,
): List<Int> {
    val returnIndices = instructions.withIndex()
        .filter { it.value.opcode == returnOpcode }
        .map { it.index }
        .sortedDescending()
    if (returnIndices.isEmpty()) {
        throw PatchException("Expected ${returnOpcode.name} in $definingClass->$name.")
    }
    // Check pre-hook D8/R8 parameter clobbering once before mutating instructions on all return opcodes.
    val locals = localRegisterCount()
    val clobberedParams = (0 until parameterWordCount()).filterNot { isParamIntact(it) }.toSet()
    for (retIdx in returnIndices) {
        val retInsn = instructions[retIdx]
        val returnedParamSlots = if (returnOpcode != Opcode.RETURN_VOID && retInsn is OneRegisterInstruction) {
            val reg = retInsn.registerA
            buildSet {
                if (reg >= locals) add(reg - locals)
                if (returnOpcode == Opcode.RETURN_WIDE && reg + 1 >= locals) add(reg + 1 - locals)
            }
        } else {
            emptySet()
        }
        val forbiddenParams = clobberedParams - returnedParamSlots
        val smali = smaliProvider(retIdx, retInsn)
        if (forbiddenParams.isNotEmpty()) {
            for (line in smali.lineSequence()) {
                val trimmed = line.trim()
                if (trimmed.isEmpty() || trimmed.startsWith(":") || trimmed.startsWith("#")) continue
                val operandsOnly = SMALI_NON_OPERAND_REGEX.replace(trimmed, " ")
                for (m in SMALI_PARAM_RANGE_REGEX.findAll(operandsOnly)) {
                    val start = m.groupValues[1].toInt()
                    val end = m.groupValues[2].toInt()
                    for (slot in start..end) {
                        if (slot in forbiddenParams) {
                            throw PatchException(
                                "Parameter p$slot is clobbered in $definingClass->$name before ${returnOpcode.name} hook.",
                            )
                        }
                    }
                }
                for (m in SMALI_PARAM_REG_REGEX.findAll(operandsOnly)) {
                    val slot = m.groupValues[1].toInt()
                    if (slot in forbiddenParams) {
                        throw PatchException(
                            "Parameter p$slot is clobbered in $definingClass->$name before ${returnOpcode.name} hook.",
                        )
                    }
                }
            }
        }
        hookBeforeInstructionPreservingLabels(retIdx, smali)
    }
    return returnIndices
}
