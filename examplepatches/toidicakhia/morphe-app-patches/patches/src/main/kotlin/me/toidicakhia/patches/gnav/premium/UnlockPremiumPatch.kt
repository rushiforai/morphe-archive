package me.toidicakhia.patches.gnav.premium

import app.morphe.patcher.extensions.InstructionExtensions.addInstruction
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.replaceInstruction
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod
import app.morphe.patcher.util.returnEarly
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.Instruction
import com.android.tools.smali.dexlib2.iface.instruction.OffsetInstruction
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.instruction.SwitchPayload
import com.android.tools.smali.dexlib2.iface.instruction.ThreeRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.TwoRegisterInstruction
import com.android.tools.smali.dexlib2.iface.reference.FieldReference
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import com.android.tools.smali.dexlib2.iface.reference.StringReference
import me.toidicakhia.patches.gnav.LIFETIME_PRODUCT_ID
import me.toidicakhia.patches.gnav.extractInvokeRegisters
import me.toidicakhia.patches.gnav.integrity.gnavBypassIntegrityPatch
import me.toidicakhia.patches.gnav.referencesDescriptorSubstring
import me.toidicakhia.patches.gnav.referencesString
import me.toidicakhia.patches.shared.Constants.GNAV_COMPATIBILITY

private fun MutableMethod.firstInstructionIndexMatching(predicate: (Int) -> Boolean): Int {
    val insns = implementation?.instructions ?: return -1
    for (idx in insns.indices) {
        if (predicate(idx)) return idx
    }
    return -1
}

private fun MutableMethod.collectInstructionMethods(): List<MethodReference> = implementation?.instructions.orEmpty()
    .mapNotNull { (it as? ReferenceInstruction)?.reference as? MethodReference }

private fun MutableMethod.collectInstructionFields(): List<FieldReference> = implementation?.instructions.orEmpty()
    .mapNotNull { (it as? ReferenceInstruction)?.reference as? FieldReference }

private fun formatConstBit(reg: Int, value: Int): String =
    if (reg < 16) "const/4 v$reg, 0x$value" else "const/16 v$reg, 0x$value"

internal fun requireRegisterCount(method: MutableMethod,
    minRegisters: Int, label: String = "${method.definingClass}->${method.name}") {
    val actual = method.implementation?.registerCount
        ?: throw PatchException("Missing implementation in $label")
    if (actual < minRegisters) {
        throw PatchException("Expected at least $minRegisters registers in $label, found $actual")
    }
}

internal fun smaliParamRegister(method: MutableMethod,
    smaliParamIndex: Int, label: String = "${method.definingClass}->${method.name}"): Int {
    val impl = method.implementation
        ?: throw PatchException("Missing implementation in $label")
    val isStatic = AccessFlags.STATIC.isSet(method.accessFlags)
    val totalParamWords = (if (isStatic) 0 else 1) + method.parameterTypes.sumOf {
        val t = it.toString()
        if (t == "J" || t == "D") 2 else 1
    }
    if (smaliParamIndex < 0 || smaliParamIndex >= totalParamWords) {
        throw PatchException(
            "Parameter register p$smaliParamIndex out of range in $label (totalParamWords=$totalParamWords)",
        )
    }
    val reg = impl.registerCount - totalParamWords + smaliParamIndex
    if (reg < 0) {
        throw PatchException(
            "Invalid register layout in $label: registerCount=${impl.registerCount}, totalParamWords=$totalParamWords",
        )
    }
    return reg
}

internal fun requireParamRegisterBelow16(method: MutableMethod,
    smaliParamIndex: Int, label: String = "${method.definingClass}->${method.name}") {
    val reg = smaliParamRegister(method, smaliParamIndex, label)
    if (reg >= 16) {
        throw PatchException(
            "Expected parameter register p$smaliParamIndex (< 16) in $label, got v$reg (registerCount=${method.implementation?.registerCount})",
        )
    }
}

internal fun validateStampCtorParameters(paramTypes: List<CharSequence>, ctorDesc: String) {
    if (paramTypes.size != 5) {
        throw PatchException("Expected 5 parameters on $ctorDesc, found ${paramTypes.size}")
    }
    val p0 = paramTypes[0].toString()
    val p1 = paramTypes[1].toString()
    val p2 = paramTypes[2].toString()
    val p3 = paramTypes[3].toString()
    val p4 = paramTypes[4].toString()
    if (p0 != "J" ||
        p1 != "Ljava/lang/String;" ||
        p2 != "Ljava/lang/String;" ||
        p3 != "J" ||
        p4 == "J" ||
        p4 == "D" ||
        p4 == "V"
    ) {
        throw PatchException(
            "Unexpected stamp constructor parameter shape on $ctorDesc: ($p0, $p1, $p2, $p3, $p4); expected (J, Ljava/lang/String;, Ljava/lang/String;, J, 1-word)",
        )
    }
}

internal fun requireFirstInsnHoldsThisInV0(method: MutableMethod) {
    val impl = method.implementation
        ?: throw PatchException("Missing implementation in ${method.definingClass}->${method.name}")
    if (AccessFlags.STATIC.isSet(method.accessFlags)) {
        throw PatchException("Expected instance method for ${method.definingClass}->${method.name}")
    }
    val insn0 = impl.instructions.firstOrNull()
        ?: throw PatchException("Empty method body in ${method.definingClass}->${method.name}")
    val thisReg = smaliParamRegister(method, 0)
    val movesThisToV0 = (
        insn0.opcode == Opcode.MOVE_OBJECT ||
            insn0.opcode == Opcode.MOVE_OBJECT_FROM16 ||
            insn0.opcode == Opcode.MOVE_OBJECT_16
        ) &&
        (insn0 as? TwoRegisterInstruction)?.let { it.registerA == 0 && it.registerB == thisReg } == true
    val alreadyThisInV0 = thisReg == 0 &&
        !(insn0.opcode.setsRegister() && (insn0 as? OneRegisterInstruction)?.registerA == 0)
    if (!movesThisToV0 && !alreadyThisInV0) {
        throw PatchException(
            "Expected instruction 0 in ${method.definingClass}->${method.name} to load/hold 'this' (v$thisReg) in v0, found ${insn0.opcode}",
        )
    }
}

internal fun injectNullSafeStringEmptyCheck(method: MutableMethod, ownerType: String,
    fieldName: String, presentLabel: String) {
    requireRegisterCount(method, 1)
    requireParamRegisterBelow16(method, 0)
    method.addInstructions(
        0,
        """
            iget-object v0, p0, $ownerType->$fieldName:Ljava/lang/String;
            if-eqz v0, :empty
            invoke-virtual {v0}, Ljava/lang/String;->length()I
            move-result v0
            if-nez v0, :$presentLabel
            :empty
            const/4 v0, 0x1
            return v0
            :$presentLabel
            const/4 v0, 0x0
            return v0
        """.trimIndent(),
    )
}

internal fun neutralizeFileDelete(method: MutableMethod): Int {
    val insns = method.implementation?.instructions
        ?: throw PatchException("Missing implementation in sign-out handler ${method.definingClass}->${method.name}")
    val fileDeleteIdx = method.firstInstructionIndexMatching { idx ->
        val mr = (insns[idx] as? ReferenceInstruction)?.reference as? MethodReference
        mr?.definingClass == "Ljava/io/File;" && mr.name == "delete"
    }
    if (fileDeleteIdx < 0) {
        throw PatchException("Missing File.delete() in sign-out handler ${method.definingClass}->${method.name}")
    }
    val nextInsn = insns.getOrNull(fileDeleteIdx + 1)
    if (nextInsn?.opcode == Opcode.MOVE_RESULT) {
        val reg = (nextInsn as OneRegisterInstruction).registerA
        method.replaceInstruction(fileDeleteIdx + 1, formatConstBit(reg, 0))
    }
    method.replaceInstruction(fileDeleteIdx, "nop")
    return fileDeleteIdx
}

private val INVOKE_OR_FILLED_NEW_ARRAY_OPCODES = setOf(Opcode.INVOKE_VIRTUAL, Opcode.INVOKE_SUPER, Opcode.INVOKE_DIRECT,
    Opcode.INVOKE_STATIC, Opcode.INVOKE_INTERFACE, Opcode.INVOKE_VIRTUAL_RANGE, Opcode.INVOKE_SUPER_RANGE,
    Opcode.INVOKE_DIRECT_RANGE, Opcode.INVOKE_STATIC_RANGE, Opcode.INVOKE_INTERFACE_RANGE, Opcode.INVOKE_POLYMORPHIC,
    Opcode.INVOKE_POLYMORPHIC_RANGE, Opcode.INVOKE_CUSTOM, Opcode.INVOKE_CUSTOM_RANGE,
    Opcode.FILLED_NEW_ARRAY, Opcode.FILLED_NEW_ARRAY_RANGE)

private val IF_BRANCH_OPCODES = setOf(Opcode.IF_EQ, Opcode.IF_NE, Opcode.IF_LT, Opcode.IF_GE, Opcode.IF_GT,
    Opcode.IF_LE, Opcode.IF_EQZ, Opcode.IF_NEZ, Opcode.IF_LTZ, Opcode.IF_GEZ, Opcode.IF_GTZ, Opcode.IF_LEZ)

private val GOTO_OPCODES = setOf(Opcode.GOTO, Opcode.GOTO_16, Opcode.GOTO_32)

private val CONST_OPCODES = setOf(Opcode.CONST_4, Opcode.CONST_16, Opcode.CONST, Opcode.CONST_HIGH16,
    Opcode.CONST_WIDE_16, Opcode.CONST_WIDE_32, Opcode.CONST_WIDE, Opcode.CONST_WIDE_HIGH16, Opcode.CONST_STRING,
    Opcode.CONST_STRING_JUMBO, Opcode.CONST_CLASS)

private val TWO_ADDR_OPCODES = setOf(Opcode.ADD_INT_2ADDR, Opcode.SUB_INT_2ADDR, Opcode.MUL_INT_2ADDR,
    Opcode.DIV_INT_2ADDR, Opcode.REM_INT_2ADDR, Opcode.AND_INT_2ADDR, Opcode.OR_INT_2ADDR, Opcode.XOR_INT_2ADDR,
    Opcode.SHL_INT_2ADDR, Opcode.SHR_INT_2ADDR, Opcode.USHR_INT_2ADDR, Opcode.ADD_LONG_2ADDR, Opcode.SUB_LONG_2ADDR,
    Opcode.MUL_LONG_2ADDR, Opcode.DIV_LONG_2ADDR, Opcode.REM_LONG_2ADDR, Opcode.AND_LONG_2ADDR, Opcode.OR_LONG_2ADDR,
    Opcode.XOR_LONG_2ADDR, Opcode.SHL_LONG_2ADDR, Opcode.SHR_LONG_2ADDR, Opcode.USHR_LONG_2ADDR, Opcode.ADD_FLOAT_2ADDR,
    Opcode.SUB_FLOAT_2ADDR, Opcode.MUL_FLOAT_2ADDR, Opcode.DIV_FLOAT_2ADDR, Opcode.REM_FLOAT_2ADDR,
    Opcode.ADD_DOUBLE_2ADDR, Opcode.SUB_DOUBLE_2ADDR, Opcode.MUL_DOUBLE_2ADDR,
    Opcode.DIV_DOUBLE_2ADDR, Opcode.REM_DOUBLE_2ADDR)

private val WIDE_TWO_REG_SOURCE_OPCODES = setOf(Opcode.MOVE_WIDE, Opcode.MOVE_WIDE_FROM16, Opcode.MOVE_WIDE_16,
    Opcode.NEG_LONG, Opcode.NOT_LONG, Opcode.NEG_DOUBLE, Opcode.LONG_TO_INT, Opcode.LONG_TO_FLOAT,
    Opcode.LONG_TO_DOUBLE, Opcode.DOUBLE_TO_INT, Opcode.DOUBLE_TO_LONG, Opcode.DOUBLE_TO_FLOAT, Opcode.ADD_LONG_2ADDR,
    Opcode.SUB_LONG_2ADDR, Opcode.MUL_LONG_2ADDR, Opcode.DIV_LONG_2ADDR, Opcode.REM_LONG_2ADDR, Opcode.AND_LONG_2ADDR,
    Opcode.OR_LONG_2ADDR, Opcode.XOR_LONG_2ADDR, Opcode.ADD_DOUBLE_2ADDR, Opcode.SUB_DOUBLE_2ADDR,
    Opcode.MUL_DOUBLE_2ADDR, Opcode.DIV_DOUBLE_2ADDR, Opcode.REM_DOUBLE_2ADDR)

private val WIDE_THREE_REG_SOURCE_B_OPCODES = setOf(Opcode.CMPL_DOUBLE, Opcode.CMPG_DOUBLE, Opcode.CMP_LONG,
    Opcode.ADD_LONG, Opcode.SUB_LONG, Opcode.MUL_LONG, Opcode.DIV_LONG, Opcode.REM_LONG, Opcode.AND_LONG,
    Opcode.OR_LONG, Opcode.XOR_LONG, Opcode.SHL_LONG, Opcode.SHR_LONG, Opcode.USHR_LONG, Opcode.ADD_DOUBLE,
    Opcode.SUB_DOUBLE, Opcode.MUL_DOUBLE, Opcode.DIV_DOUBLE, Opcode.REM_DOUBLE)

private val WIDE_THREE_REG_SOURCE_C_OPCODES =
    WIDE_THREE_REG_SOURCE_B_OPCODES - setOf(Opcode.SHL_LONG, Opcode.SHR_LONG, Opcode.USHR_LONG)

private fun isMoveResultOpcode(opcode: Opcode): Boolean = opcode == Opcode.MOVE_RESULT ||
    opcode == Opcode.MOVE_RESULT_WIDE ||
    opcode == Opcode.MOVE_RESULT_OBJECT

private fun isInvokeOrFilledNewArray(opcode: Opcode): Boolean = opcode in INVOKE_OR_FILLED_NEW_ARRAY_OPCODES

private fun isPreservedConstOpcode(opcode: Opcode): Boolean =
    opcode == Opcode.CONST_4 || opcode == Opcode.CONST_16 || opcode == Opcode.CONST

private fun isCodeBranchOpcode(opcode: Opcode): Boolean = opcode in GOTO_OPCODES || opcode in IF_BRANCH_OPCODES

private fun wideIf(reg: Int, wide: Boolean): List<Int> = if (wide) listOf(reg, reg + 1) else listOf(reg)

private fun instructionDefs(insn: Instruction): Set<Int> {
    val op = insn.opcode
    if (op == Opcode.CHECK_CAST || !op.setsRegister()) return emptySet()
    val reg = (insn as? OneRegisterInstruction)?.registerA ?: return emptySet()
    return if (op.setsWideRegister()) setOf(reg, reg + 1) else setOf(reg)
}

private fun instructionUses(insn: Instruction): Set<Int> {
    val op = insn.opcode
    if (op == Opcode.CHECK_CAST) {
        return setOf((insn as OneRegisterInstruction).registerA)
    }
    extractInvokeRegisters(insn)?.let { return it.toSet() }
    return when (insn) {
        is ThreeRegisterInstruction -> buildSet {
            if (op.setsRegister()) {
                addAll(wideIf(insn.registerB, op in WIDE_THREE_REG_SOURCE_B_OPCODES))
                addAll(wideIf(insn.registerC, op in WIDE_THREE_REG_SOURCE_C_OPCODES))
            } else {
                addAll(wideIf(insn.registerA, op == Opcode.APUT_WIDE))
                add(insn.registerB)
                add(insn.registerC)
            }
        }
        is TwoRegisterInstruction -> buildSet {
            if (op.setsRegister()) {
                addAll(wideIf(insn.registerB, op in WIDE_TWO_REG_SOURCE_OPCODES))
                if (op in TWO_ADDR_OPCODES) {
                    addAll(wideIf(insn.registerA, op.setsWideRegister()))
                }
            } else {
                addAll(wideIf(insn.registerA, op == Opcode.IPUT_WIDE))
                add(insn.registerB)
            }
        }
        is OneRegisterInstruction -> {
            if (op.setsRegister() || op in CONST_OPCODES || op == Opcode.NEW_INSTANCE) {
                emptySet()
            } else if (op == Opcode.RETURN_WIDE || op == Opcode.SPUT_WIDE) {
                setOf(insn.registerA, insn.registerA + 1)
            } else {
                setOf(insn.registerA)
            }
        }
        else -> emptySet()
    }
}

private fun computeLiveOutAfterRange(
    insns: List<Instruction>,
    offsets: IntArray,
    offsetToIndex: Map<Int, Int>,
    tryBlocks: List<com.android.tools.smali.dexlib2.iface.TryBlock<*>>,
    rangeEnd: Int,
): Set<Int> {
    val n = insns.size
    val uses = Array(n) { instructionUses(insns[it]) }
    val defs = Array(n) { instructionDefs(insns[it]) }
    val successors = Array(n) { idx ->
        val insn = insns[idx]
        val op = insn.opcode
        buildSet {
            if (op in GOTO_OPCODES) {
                val target = offsetToIndex[offsets[idx] + (insn as OffsetInstruction).codeOffset]
                if (target != null) add(target)
            } else if (op in IF_BRANCH_OPCODES && insn is OffsetInstruction) {
                if (idx + 1 < n) add(idx + 1)
                val target = offsetToIndex[offsets[idx] + insn.codeOffset]
                if (target != null) add(target)
            } else if ((op == Opcode.PACKED_SWITCH || op == Opcode.SPARSE_SWITCH) && insn is OffsetInstruction) {
                if (idx + 1 < n) add(idx + 1)
                val payloadIdx = offsetToIndex[offsets[idx] + insn.codeOffset]
                val payload = payloadIdx?.let { insns[it] as? SwitchPayload }
                payload?.switchElements?.forEach { elem ->
                    val target = offsetToIndex[offsets[idx] + elem.offset]
                    if (target != null) add(target)
                }
            } else if (op.canContinue() && idx + 1 < n) {
                add(idx + 1)
            }
            if (op.canThrow()) {
                val addr = offsets[idx]
                for (tb in tryBlocks) {
                    val start = tb.startCodeAddress
                    val end = start + tb.codeUnitCount
                    if (addr in start until end) {
                        for (handler in tb.exceptionHandlers) {
                            val target = offsetToIndex[handler.handlerCodeAddress]
                            if (target != null) add(target)
                        }
                    }
                }
            }
        }
    }

    val liveIn = Array(n) { mutableSetOf<Int>() }
    val liveOut = Array(n) { mutableSetOf<Int>() }
    var changed = true
    while (changed) {
        changed = false
        for (idx in (n - 1) downTo 0) {
            val newOut = mutableSetOf<Int>()
            for (succ in successors[idx]) {
                newOut.addAll(liveIn[succ])
            }
            val newIn = mutableSetOf<Int>()
            newIn.addAll(uses[idx])
            for (reg in newOut) {
                if (reg !in defs[idx]) newIn.add(reg)
            }
            if (newOut != liveOut[idx] || newIn != liveIn[idx]) {
                liveOut[idx] = newOut
                liveIn[idx] = newIn
                changed = true
            }
        }
    }
    return liveOut[rangeEnd]
}

internal fun neutralizeForcedSignOutWipe(method: MutableMethod, l86Type: String): IntRange {
    val label = "${method.definingClass}->${method.name}"
    val impl = method.implementation
        ?: throw PatchException("Missing implementation in forced sign-out handler $label")
    val insns = impl.instructions
    val premPrefsIdx = method.firstInstructionIndexMatching { idx ->
        val ref = (insns[idx] as? ReferenceInstruction)?.reference as? StringReference
        ref?.string == "premium_access"
    }
    if (premPrefsIdx < 0) {
        throw PatchException("Missing 'premium_access' string in forced sign-out handler $label")
    }
    val monitorExitIdx = (premPrefsIdx downTo 0).firstOrNull { idx ->
        insns[idx].opcode == Opcode.MONITOR_EXIT
    } ?: throw PatchException("Missing monitor-exit before premium wipe in forced sign-out handler $label")
    val staticCacheClearIdx = (premPrefsIdx until insns.size).firstOrNull { idx ->
        insns[idx].opcode == Opcode.SPUT_OBJECT &&
            ((insns[idx] as? ReferenceInstruction)?.reference as? FieldReference)?.definingClass == l86Type
    } ?: throw PatchException("Missing static cache clear in forced sign-out handler $label")

    val rangeStart = monitorExitIdx + 1
    val rangeEnd = staticCacheClearIdx
    if (rangeStart > rangeEnd) {
        throw PatchException("Invalid forced sign-out wipe range $rangeStart..$rangeEnd in $label")
    }

    val offsets = IntArray(insns.size + 1)
    val offsetToIndex = HashMap<Int, Int>(insns.size)
    for (idx in insns.indices) {
        offsetToIndex[offsets[idx]] = idx
        offsets[idx + 1] = offsets[idx] + insns[idx].codeUnits
    }
    val rangeStartOffset = offsets[rangeStart]
    val rangeEndExclusiveOffset = offsets[rangeEnd + 1]

    for (idx in rangeStart..rangeEnd) {
        val op = insns[idx].opcode
        if (op == Opcode.MONITOR_ENTER || op == Opcode.MONITOR_EXIT) {
            throw PatchException(
                "Nested $op at instruction $idx inside forced sign-out wipe range $rangeStart..$rangeEnd of $label",
            )
        }
    }

    for (tb in impl.tryBlocks) {
        val tryStart = tb.startCodeAddress
        val tryEnd = tryStart + tb.codeUnitCount
        val overlaps = tryStart < rangeEndExclusiveOffset && tryEnd > rangeStartOffset
        val enclosesAll = tryStart <= rangeStartOffset && tryEnd >= rangeEndExclusiveOffset
        if (overlaps && !enclosesAll) {
            throw PatchException(
                "TryBlock [$tryStart, $tryEnd) splits forced sign-out wipe range [$rangeStartOffset, $rangeEndExclusiveOffset) in $label",
            )
        }
        for (handler in tb.exceptionHandlers) {
            if (handler.handlerCodeAddress in rangeStartOffset until rangeEndExclusiveOffset) {
                throw PatchException(
                    "Exception handler at ${handler.handlerCodeAddress} lands inside forced sign-out wipe range [$rangeStartOffset, $rangeEndExclusiveOffset) in $label",
                )
            }
        }
    }

    for (idx in insns.indices) {
        val insn = insns[idx]
        val op = insn.opcode
        if (isCodeBranchOpcode(op) && insn is OffsetInstruction) {
            val target = offsets[idx] + insn.codeOffset
            if (target in rangeStartOffset until rangeEndExclusiveOffset) {
                throw PatchException(
                    "Branch at instruction $idx targets code offset $target inside forced sign-out wipe range [$rangeStartOffset, $rangeEndExclusiveOffset) in $label",
                )
            }
        } else if ((op == Opcode.PACKED_SWITCH || op == Opcode.SPARSE_SWITCH) && insn is OffsetInstruction) {
            val payloadIdx = offsetToIndex[offsets[idx] + insn.codeOffset]
            val payload = payloadIdx?.let { insns[it] as? SwitchPayload }
            if (payload != null) {
                for (elem in payload.switchElements) {
                    val target = offsets[idx] + elem.offset
                    if (target in rangeStartOffset until rangeEndExclusiveOffset) {
                        throw PatchException(
                            "Switch target at instruction $idx targets code offset $target inside forced sign-out wipe range [$rangeStartOffset, $rangeEndExclusiveOffset) in $label",
                        )
                    }
                }
            }
        }
    }

    for (idx in rangeStart..rangeEnd) {
        if (isMoveResultOpcode(insns[idx].opcode)) {
            val prevIdx = idx - 1
            if (prevIdx < rangeStart || !isInvokeOrFilledNewArray(insns[prevIdx].opcode)) {
                throw PatchException(
                    "Orphan ${insns[idx].opcode} at instruction $idx inside forced sign-out wipe range of $label",
                )
            }
        }
    }

    val liveAfterCurrent = computeLiveOutAfterRange(insns = insns, offsets = offsets, offsetToIndex = offsetToIndex,
        tryBlocks = impl.tryBlocks, rangeEnd = rangeEnd).toMutableSet()

    val preservedConsts = HashSet<Int>()
    for (idx in rangeEnd downTo rangeStart) {
        val insn = insns[idx]
        if (isPreservedConstOpcode(insn.opcode)) {
            preservedConsts.add(idx)
            liveAfterCurrent.removeAll(instructionDefs(insn))
        } else {
            val defs = instructionDefs(insn)
            val clobbered = defs.filter { it in liveAfterCurrent }
            if (clobbered.isNotEmpty()) {
                throw PatchException(
                    "Cannot neutralize ${insn.opcode} at instruction $idx in forced sign-out handler $label: register(s) $clobbered are live after wipe range",
                )
            }
        }
    }

    // Preserve integer constants (such as const/4 v0/v2 = 0) initialized for later instructions
    // while neutralizing SharedPreferences/cache wipe operations.
    // Iterate backwards so MOVE_RESULT* is cleared before its paired INVOKE_*.
    for (idx in rangeEnd downTo rangeStart) {
        if (idx !in preservedConsts) {
            method.replaceInstruction(idx, "nop")
        }
    }
    return rangeStart..rangeEnd
}

@Suppress("unused")
val gnavUnlockPremiumPatch = bytecodePatch(
    name = "Unlock G Navigation Premium",
    description = "Unlocks all client-side premium features (phone & watch navigation, route preview, voice reply, voice notes, account sync, and Zepp tickets) and preserves entitlement across restarts and sign-outs.",
    default = true,
) {
    compatibleWith(GNAV_COMPATIBILITY)

    dependsOn(gnavBypassIntegrityPatch)

    execute {
        // 1. Entitlement JSON parser (si3.k) + resolve core types dynamically.
        val parserMethod = EntitlementJsonParserFingerprint.method
        val si3Type = parserMethod.definingClass
        val ng1Type = parserMethod.returnType
        val parserMethods = parserMethod.collectInstructionMethods()
        val parserFields = parserMethod.collectInstructionFields()

        val hg1Ctor = parserMethods.firstOrNull { mr ->
            mr.name == "<init>" &&
                mr.parameterTypes.size == 3 &&
                mr.parameterTypes[0].toString() == "Ljava/lang/String;" &&
                mr.parameterTypes[2].toString() == "Ljava/lang/Long;"
        } ?: throw PatchException("Failed to locate lifetime entitlement constructor in $si3Type")
        val hg1Type = hg1Ctor.definingClass
        val of6Type = hg1Ctor.parameterTypes[1].toString()

        val il8Ctor = parserMethods.firstOrNull { mr ->
            mr.name == "<init>" && mr.parameterTypes.size == 2 && mr.parameterTypes[1].toString() == "Ljava/lang/Long;"
        } ?: throw PatchException("Failed to locate VoiceReplyAccess constructor in $si3Type")
        val il8Type = il8Ctor.definingClass
        val rl8Type = il8Ctor.parameterTypes[0].toString()

        val t26Ctor = parserMethods.firstOrNull { mr ->
            mr.name == "<init>" &&
                mr.parameterTypes.size == 3 &&
                mr.parameterTypes[1].toString() == "Ljava/lang/Long;" &&
                mr.parameterTypes[2].toString() == "Ljava/lang/Integer;"
        } ?: throw PatchException("Failed to locate PhoneNavigationAccess constructor in $si3Type")
        val t26Type = t26Ctor.definingClass
        val v26Type = t26Ctor.parameterTypes[0].toString()

        val callbackFields = parserFields.filter { fr ->
            fr.definingClass == si3Type && fr.type == "Lkotlin/jvm/functions/Function1;"
        }.distinct()
        if (callbackFields.size != 3) {
            throw PatchException("Expected 3 entitlement callbacks on $si3Type, found ${callbackFields.size}")
        }
        val voiceReplyCallback = callbackFields[0]
        val phoneNavCallback = callbackFields[1]
        val routePreviewCallback = callbackFields[2]

        requireRegisterCount(parserMethod, 7)
        parserMethod.addInstructions(
            0,
            """
                move-object/from16 v0, p0
                iget-object v1, v0, $si3Type->${voiceReplyCallback.name}:Lkotlin/jvm/functions/Function1;
                new-instance v2, $il8Type
                sget-object v3, $rl8Type->INCLUDED:$rl8Type
                const/4 v4, 0x0
                invoke-direct {v2, v3, v4}, $il8Type-><init>(${rl8Type}Ljava/lang/Long;)V
                invoke-interface {v1, v2}, Lkotlin/jvm/functions/Function1;->invoke(Ljava/lang/Object;)Ljava/lang/Object;

                iget-object v1, v0, $si3Type->${phoneNavCallback.name}:Lkotlin/jvm/functions/Function1;
                new-instance v2, $t26Type
                sget-object v3, $v26Type->FREE:$v26Type
                const-wide v5, 0x7fffffffffffffffL
                invoke-static {v5, v6}, Ljava/lang/Long;->valueOf(J)Ljava/lang/Long;
                move-result-object v5
                invoke-direct {v2, v3, v5, v4}, $t26Type-><init>(${v26Type}Ljava/lang/Long;Ljava/lang/Integer;)V
                invoke-interface {v1, v2}, Lkotlin/jvm/functions/Function1;->invoke(Ljava/lang/Object;)Ljava/lang/Object;

                iget-object v1, v0, $si3Type->${routePreviewCallback.name}:Lkotlin/jvm/functions/Function1;
                const/4 v2, 0x1
                invoke-static {v2}, Ljava/lang/Boolean;->valueOf(Z)Ljava/lang/Boolean;
                move-result-object v2
                invoke-interface {v1, v2}, Lkotlin/jvm/functions/Function1;->invoke(Ljava/lang/Object;)Ljava/lang/Object;

                new-instance v1, $hg1Type
                const-string v2, "$LIFETIME_PRODUCT_ID"
                sget-object v3, $of6Type->GOOGLE_PLAY:$of6Type
                invoke-direct {v1, v2, v3, v4}, $hg1Type-><init>(Ljava/lang/String;${of6Type}Ljava/lang/Long;)V
                return-object v1
            """.trimIndent(),
        )

        // 2. Local entitlement store (l86).
        val wipeStoreMethod = PremiumStoreWipeFingerprint.method
        val l86Class = mutableClassDefBy(wipeStoreMethod.definingClass)
        val l86Type = l86Class.type
        val wipeStoreMethodName = wipeStoreMethod.name
        wipeStoreMethod.returnEarly()

        var booleanGatesPatched = 0
        for (m in l86Class.methods) {
            if (m.returnType == "Z") {
                m.returnEarly(true)
                booleanGatesPatched++
            }
        }
        if (booleanGatesPatched < 4) {
            throw PatchException("Expected at least 4 boolean entitlement gates on $l86Type, found $booleanGatesPatched")
        }

        val phoneNavGetter = l86Class.methods.singleOrNull { m ->
            m.returnType == t26Type && m.parameterTypes.isEmpty()
        } ?: throw PatchException("Missing PhoneNavigationAccess getter on $l86Type")
        requireRegisterCount(phoneNavGetter, 4)
        phoneNavGetter.addInstructions(
            0,
            """
                new-instance v0, $t26Type
                sget-object v1, $v26Type->FREE:$v26Type
                const-wide v2, 0x7fffffffffffffffL
                invoke-static {v2, v3}, Ljava/lang/Long;->valueOf(J)Ljava/lang/Long;
                move-result-object v2
                const/4 v3, 0x0
                invoke-direct {v0, v1, v2, v3}, $t26Type-><init>(${v26Type}Ljava/lang/Long;Ljava/lang/Integer;)V
                return-object v0
            """,
        )

        val routePreviewGetter = l86Class.methods.singleOrNull { m ->
            m.returnType == "Ljava/lang/Boolean;" && m.parameterTypes.isEmpty()
        } ?: throw PatchException("Missing route preview getter on $l86Type")
        routePreviewGetter.addInstructions(
            0,
            """
                const/4 v0, 0x1
                invoke-static {v0}, Ljava/lang/Boolean;->valueOf(Z)Ljava/lang/Boolean;
                move-result-object v0
                return-object v0
            """,
        )

        val stampGetter = l86Class.methods.singleOrNull { m ->
            m.parameterTypes.isEmpty() &&
                m.returnType != "V" &&
                m.returnType != t26Type &&
                m.returnType != "Ljava/lang/Boolean;" &&
                m.referencesString("seal")
        } ?: throw PatchException("Missing sealed stamp getter on $l86Type")
        val k86Type = stampGetter.returnType
        val k86Ctor = mutableClassDefBy(k86Type).methods.singleOrNull { m ->
            m.name == "<init>" && m.parameterTypes.size == 5
        } ?: throw PatchException("Missing 5-arg stamp constructor on $k86Type")
        validateStampCtorParameters(k86Ctor.parameterTypes, "$k86Type-><init>")
        requireRegisterCount(stampGetter, 8)
        val k86ParamDesc = k86Ctor.parameterTypes.joinToString("") { it.toString() }
        stampGetter.addInstructions(
            0,
            """
                new-instance v0, $k86Type
                const-wide v1, 0x7fffffffffffffffL
                const-string v3, "ALL"
                const-string v4, "FREE"
                const-wide v5, 0x7fffffffffffffffL
                const/4 v7, 0x0
                invoke-direct/range {v0 .. v7}, $k86Type-><init>($k86ParamDesc)V
                return-object v0
            """,
        )

        // 3. PhoneNavigationAccess.a(J)Z & expired/paused status dialog gate (sl4.Q).
        val t26Class = mutableClassDefBy(t26Type)
        val t26ActiveMethod = t26Class.methods.singleOrNull { m ->
            m.returnType == "Z" && m.parameterTypes.size == 1 && m.parameterTypes[0].toString() == "J"
        } ?: throw PatchException("Missing active-check method on $t26Type")
        t26ActiveMethod.returnEarly(true)

        PhoneNavStatusGateFingerprint.method.returnEarly(null)

        // 4. Voice reply store (jl8 / il8).
        val jl8Class = mutableClassDefBy(VoiceReplyStoreFingerprint.classDef.type)
        val jl8Type = jl8Class.type
        val jl8CheckMethod = jl8Class.methods.singleOrNull { m ->
            m.returnType == "Z" && m.parameterTypes.size == 1 && m.parameterTypes[0].toString() == "J"
        } ?: throw PatchException("Missing voice-reply expiry check on $jl8Type")
        jl8CheckMethod.returnEarly(true)

        val jl8ReadMethod = jl8Class.methods.singleOrNull { m ->
            m.returnType == il8Type && m.parameterTypes.isEmpty()
        } ?: throw PatchException("Missing voice-reply reader on $jl8Type")
        requireRegisterCount(jl8ReadMethod, 3)
        jl8ReadMethod.addInstructions(
            0,
            """
                new-instance v0, $il8Type
                sget-object v1, $rl8Type->INCLUDED:$rl8Type
                const/4 v2, 0x0
                invoke-direct {v0, v1, v2}, $il8Type-><init>(${rl8Type}Ljava/lang/Long;)V
                return-object v0
            """,
        )

        val il8Class = mutableClassDefBy(il8Type)
        val il8ActiveMethod = il8Class.methods.singleOrNull { m ->
            m.returnType == "Z" && m.parameterTypes.size == 1 && m.parameterTypes[0].toString() == "J"
        } ?: throw PatchException("Missing active-check method on $il8Type")
        il8ActiveMethod.returnEarly(true)

        // 5. Voice Notes gate (jh7.a).
        VoiceNotesGateFingerprint.method.returnEarly(null)

        // 6. Huawei voice token refresh & clear (mn5.L & mn5.X).
        val voiceTokenCheckMethod = HuaweiVoiceTokenNeedsRefreshFingerprint.method
        val gm8Type = voiceTokenCheckMethod.parameterTypes[0].toString()
        val gm8TokenField = voiceTokenCheckMethod.collectInstructionFields().firstOrNull { fr ->
            fr.definingClass == gm8Type && fr.type == "Ljava/lang/String;"
        } ?: throw PatchException("Missing token field on $gm8Type")
        injectNullSafeStringEmptyCheck(method = voiceTokenCheckMethod, ownerType = gm8Type,
            fieldName = gm8TokenField.name, presentLabel = "token_present")

        val mn5Class = mutableClassDefBy(voiceTokenCheckMethod.definingClass)
        val voiceTokenClearMethod = mn5Class.methods.singleOrNull { m ->
            m.returnType == "V" &&
                m.parameterTypes.size == 1 &&
                m.parameterTypes[0].toString() == "Landroid/content/Context;" &&
                m.referencesDescriptorSubstring("$gm8Type-><init>") &&
                m.referencesString("")
        } ?: throw PatchException("Missing Huawei voice token clear method on ${mn5Class.type}")
        voiceTokenClearMethod.returnEarly()

        // 7. Account sync gates & revoker (hb8.l, hb8.D, z9.b, z9.f).
        val syncVerifyMethod = AccountSyncVerifyGrantFingerprint.method
        val hb8Class = mutableClassDefBy(syncVerifyMethod.definingClass)
        val hb8Type = hb8Class.type
        val q3Ctor = syncVerifyMethod.collectInstructionMethods().firstOrNull { mr ->
            mr.name == "<init>" &&
                mr.parameterTypes.size == 2 &&
                mr.parameterTypes[0].toString() == "Z" &&
                mr.parameterTypes[1].toString() != "Ljava/lang/Throwable;"
        } ?: throw PatchException("Missing AccountDataPremiumDecision constructor in $hb8Type")
        val q3Type = q3Ctor.definingClass
        val d4Type = q3Ctor.parameterTypes[1].toString()
        requireRegisterCount(syncVerifyMethod, 3)
        syncVerifyMethod.addInstructions(
            0,
            """
                new-instance v0, $q3Type
                const/4 v1, 0x1
                const/4 v2, 0x0
                invoke-direct {v0, v1, v2}, $q3Type-><init>(Z$d4Type)V
                return-object v0
            """,
        )

        val hb8LocalGrantMethod = hb8Class.methods.singleOrNull { m ->
            m.returnType == "Z" &&
                m.parameterTypes.size == 1 &&
                m.parameterTypes[0].toString() == "Ljava/lang/String;" &&
                m.referencesDescriptorSubstring("(JJ)Z")
        } ?: throw PatchException("Missing local account sync grant check on $hb8Type")
        hb8LocalGrantMethod.returnEarly(true)

        val syncRevokeMethod = SyncRevokeFingerprint.method
        val z9Class = mutableClassDefBy(syncRevokeMethod.definingClass)
        syncRevokeMethod.returnEarly()
        val syncAllowedMethod = z9Class.methods.singleOrNull { m ->
            m.returnType == "Z" &&
                m.parameterTypes.size == 1 &&
                m.parameterTypes[0].toString() == "Ljava/lang/String;" &&
                m.referencesDescriptorSubstring("$hb8Type->")
        } ?: throw PatchException("Missing account sync gate on ${z9Class.type}")
        syncAllowedMethod.returnEarly(true)

        // 8. Remote feature switches (u57.g & u57.h).
        VoiceNotesFeatureSwitchFingerprint.method.returnEarly()
        WearOsCallsFeatureSwitchFingerprint.method.returnEarly()

        // 9. Zepp watch ticket cache (yx9.a & ga9.d).
        val zeppGetMethod = ZeppTicketGetFingerprint.method
        val zeppInsns = zeppGetMethod.implementation!!.instructions
        val premReqStrIdx = zeppGetMethod.firstInstructionIndexMatching { idx ->
            val ref = (zeppInsns[idx] as? ReferenceInstruction)?.reference as? StringReference
            ref?.string == "premium_required"
        }
        if (premReqStrIdx < 2 || zeppInsns[premReqStrIdx - 1].opcode != Opcode.IF_NEZ) {
            throw PatchException("Unexpected instruction layout before 'premium_required' in ${zeppGetMethod.definingClass}")
        }
        val moveResInsn = zeppInsns[premReqStrIdx - 2] as? OneRegisterInstruction
            ?: throw PatchException("Missing condition register before 'premium_required' in ${zeppGetMethod.definingClass}")
        if (zeppInsns[premReqStrIdx - 2].opcode == Opcode.MOVE_RESULT) {
            zeppGetMethod.replaceInstruction(premReqStrIdx - 2, formatConstBit(moveResInsn.registerA, 1))
        } else {
            val ifReg = (zeppInsns[premReqStrIdx - 1] as OneRegisterInstruction).registerA
            zeppGetMethod.addInstruction(premReqStrIdx - 1, formatConstBit(ifReg, 1))
        }

        val zeppRefreshMethod = ZeppTicketNeedsRefreshFingerprint.method
        val xx9Type = zeppRefreshMethod.parameterTypes[0].toString()
        val xx9TicketField = zeppRefreshMethod.collectInstructionFields().firstOrNull { fr ->
            fr.definingClass == xx9Type && fr.type == "Ljava/lang/String;"
        } ?: throw PatchException("Missing ticket field on $xx9Type")
        injectNullSafeStringEmptyCheck(method = zeppRefreshMethod, ownerType = xx9Type,
            fieldName = xx9TicketField.name, presentLabel = "ticket_present")

        // 10. MainActivity gates, state initialization, expiry timer, and sign-out wipe guards.
        MainActivityIsPremiumFingerprint.method.returnEarly(true)

        val refreshUiMethod = MainActivityRefreshUiFingerprint.method
        val mainActivityClass = mutableClassDefBy(refreshUiMethod.definingClass)
        val mainActivityType = mainActivityClass.type

        val s3Field = refreshUiMethod.collectInstructionFields().firstOrNull { fr ->
            fr.definingClass == mainActivityType && fr.type == ng1Type
        } ?: throw PatchException("Missing entitlement field S3 on $mainActivityType")

        val tGetter = mainActivityClass.methods.singleOrNull { m ->
            m.returnType == il8Type && m.parameterTypes.isEmpty()
        } ?: throw PatchException("Missing VoiceReplyAccess StateFlow getter on $mainActivityType")
        val m3Field = tGetter.collectInstructionFields().firstOrNull { fr ->
            fr.definingClass == mainActivityType
        } ?: throw PatchException("Missing M3 field in $mainActivityType->${tGetter.name}")
        val xz5Class = mutableClassDefBy(m3Field.type)
        val setValueMethod = xz5Class.methods.singleOrNull { m ->
            m.name == "setValue" && m.parameterTypes.size == 1 && m.returnType == "V"
        } ?: throw PatchException("Missing setValue on ${xz5Class.type}")

        requireRegisterCount(refreshUiMethod, 5)
        requireFirstInsnHoldsThisInV0(refreshUiMethod)
        refreshUiMethod.addInstructions(
            1,
            """
                iget-object v1, v0, $mainActivityType->${s3Field.name}:$ng1Type
                instance-of v1, v1, $hg1Type
                if-nez v1, :s3_already_lifetime
                new-instance v1, $hg1Type
                const-string v2, "$LIFETIME_PRODUCT_ID"
                sget-object v3, $of6Type->GOOGLE_PLAY:$of6Type
                const/4 v4, 0x0
                invoke-direct {v1, v2, v3, v4}, $hg1Type-><init>(Ljava/lang/String;${of6Type}Ljava/lang/Long;)V
                iput-object v1, v0, $mainActivityType->${s3Field.name}:$ng1Type
                :s3_already_lifetime
                iget-object v1, v0, $mainActivityType->${m3Field.name}:${m3Field.type}
                new-instance v2, $il8Type
                sget-object v3, $rl8Type->INCLUDED:$rl8Type
                const/4 v4, 0x0
                invoke-direct {v2, v3, v4}, $il8Type-><init>(${rl8Type}Ljava/lang/Long;)V
                invoke-virtual {v1, v2}, ${xz5Class.type}->${setValueMethod.name}(${setValueMethod.parameterTypes[0]})V
            """,
        )

        // Neutralize signed-out local wipe in MainActivity.onCreate (if !(R3 instanceof c5) skip l86.e() & delete()).
        val onCreateMethod = MainActivityOnCreateFingerprint.method
        val onCreateInsns = onCreateMethod.implementation!!.instructions
        val wipeCallIdx = onCreateMethod.firstInstructionIndexMatching { idx ->
            val mr = (onCreateInsns[idx] as? ReferenceInstruction)?.reference as? MethodReference
            mr?.definingClass == l86Type && mr.name == wipeStoreMethodName && mr.parameterTypes.isEmpty()
        }
        if (wipeCallIdx < 3) {
            throw PatchException("Missing $l86Type->$wipeStoreMethodName call in MainActivity.onCreate")
        }
        val ifNezSignedOutIdx = (wipeCallIdx downTo 1).firstOrNull { idx ->
            onCreateInsns[idx].opcode == Opcode.IF_NEZ
        } ?: throw PatchException("Missing signed-out guard before store wipe in MainActivity.onCreate")
        if (onCreateInsns[ifNezSignedOutIdx - 1].opcode != Opcode.INSTANCE_OF) {
            throw PatchException("Unexpected opcode before signed-out guard in MainActivity.onCreate")
        }
        val signedInReg = (onCreateInsns[ifNezSignedOutIdx - 1] as TwoRegisterInstruction).registerA
        onCreateMethod.replaceInstruction(ifNezSignedOutIdx - 1, formatConstBit(signedInReg, 1))

        // Neutralize File.delete() in jl4.m sign-out handler.
        neutralizeFileDelete(SignOutHandlerFingerprint.method)

        // Upgrade non-lifetime entitlements entering jl4.n(MainActivity, ng1, int) & neutralize tm4.j0 expiry check.
        val applyStateMethod = EntitlementApplyStateFingerprint.method
        val expiryMethodRef = applyStateMethod.collectInstructionMethods().firstOrNull { mr ->
            mr.returnType == ng1Type &&
                mr.parameterTypes.size == 2 &&
                mr.parameterTypes[0].toString() == ng1Type &&
                mr.parameterTypes[1].toString() == "J"
        } ?: throw PatchException("Missing expiry downgrader call in ${applyStateMethod.definingClass}->${applyStateMethod.name}")
        val expiryMethod = mutableClassDefBy(expiryMethodRef.definingClass).methods.singleOrNull { m ->
            m.name == expiryMethodRef.name &&
                m.returnType == ng1Type &&
                m.parameterTypes.size == 2 &&
                m.parameterTypes[0].toString() == ng1Type &&
                m.parameterTypes[1].toString() == "J"
        } ?: throw PatchException("Missing expiry downgrader method $expiryMethodRef")
        expiryMethod.addInstructions(0, "return-object p0")

        requireRegisterCount(applyStateMethod, 6)
        requireParamRegisterBelow16(applyStateMethod, 1)
        applyStateMethod.addInstructions(
            0,
            """
                instance-of v0, p1, $hg1Type
                if-nez v0, :keep_lifetime
                new-instance p1, $hg1Type
                const-string v0, "$LIFETIME_PRODUCT_ID"
                sget-object v1, $of6Type->GOOGLE_PLAY:$of6Type
                const/4 v2, 0x0
                invoke-direct {p1, v0, v1, v2}, $hg1Type-><init>(Ljava/lang/String;${of6Type}Ljava/lang/Long;)V
                :keep_lifetime
                nop
            """,
        )

        // Neutralize premium_access SharedPreferences removal & l86.b clear in oj4.n(Context, Z).
        neutralizeForcedSignOutWipe(ForcedSignOutWipeFingerprint.method, l86Type)
    }
}
