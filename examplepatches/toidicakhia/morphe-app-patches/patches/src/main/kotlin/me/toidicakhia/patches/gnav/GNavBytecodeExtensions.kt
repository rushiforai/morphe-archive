package me.toidicakhia.patches.gnav

import app.morphe.patcher.patch.*

import app.morphe.patcher.extensions.InstructionExtensions.addInstruction
import app.morphe.patcher.extensions.InstructionExtensions.getInstruction
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.Method
import com.android.tools.smali.dexlib2.iface.TryBlock
import com.android.tools.smali.dexlib2.iface.instruction.FiveRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.Instruction
import com.android.tools.smali.dexlib2.iface.instruction.OffsetInstruction
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.instruction.RegisterRangeInstruction
import com.android.tools.smali.dexlib2.iface.instruction.SwitchPayload
import com.android.tools.smali.dexlib2.iface.instruction.ThreeRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.TwoRegisterInstruction
import com.android.tools.smali.dexlib2.iface.reference.StringReference

internal const val GNAV_MAIN_ACTIVITY_DESCRIPTOR = "Lcom/gnavigation/mobile/MainActivity;"
internal const val HUAWEI_HEALTH_PACKAGE_NAME = "com.huawei.health"
internal const val GNAV_ORIGINAL_CERT_SHA1 = "177dee4a9790e7bf529b45c16c11c68065445f70"
internal const val GNAV_SIGNATURE_SHA1_BASE64 = "F33uSpeQ579Sm0XBbBHGgGVEX3A="
internal const val GNAV_SIGNATURE_SHA256 =
    "aa43e2978fcc41aa7e6d0714b52e49b2e9b7c7d93b3f374ed3cff72230db8a07"
internal const val GNAV_SIGNATURE_SHA256_UPPER =
    "AA43E2978FCC41AA7E6D0714B52E49B2E9B7C7D93B3F374ED3CFF72230DB8A07"
internal const val GNAV_RELEASE_CERT_DER_BASE64 =
    "MIIFSzCCAzOgAwIBAgIIQdX0XEqK+I8wDQYJKoZIhvcNAQEMBQAwUzELMAkGA1UEBhMCVk4xFTATBgNVBAoTDEcgTmF2aWdhdGlvbjEPMA0GA1UECxMGTW9iaWxlMRwwGgYDVQQDExNHIE5hdmlnYXRpb24gVXBsb2FkMCAXDTI2MDgxNzA5NDcxNFoYDzIwNTQwMTAyMDk0NzE0WjBTMQswCQYDVQQGEwJWTjEVMBMGA1UEChMMRyBOYXZpZ2F0aW9uMQ8wDQYDVQQLEwZNb2JpbGUxHDAaBgNVBAMTE0cgTmF2aWdhdGlvbiBVcGxvYWQwggIiMA0GCSqGSIb3DQEBAQUAA4ICDwAwggIKAoICAQDJrb+ZAij6rNmiMX05LDhmMzCZrVDgt7bhZ6TKYwPFx1EhI8ISLOLwqFgobPgHUK0k231EFpu+MfJwG/1uUTQSl6jsb20rvieegHDWM2qv+dcIB7pr+gfZgb4QGn86CDm9VxtW+W+z/j/WhQMCqrET2bp9fGYPONIQ+VzI5ytbJoubqqrEx+gg6+u6G53Ipo/vNyVEg1r/rET4MvqVwzmebqZUM3Ea4uwcj1RYPxKjXIriVJaxRpL96ZbaEOYCT0KchuzPpqzZ9Ab7/tEjKuvkM5OdyGNcMiHAsS0xb5+Pfmnubr1tvz/H6lNj/9c+4ztgXpsn+8u3WC1tEYqt84xx6h3a86NFmd0YTbAZCPWBVIJW201jbuomCuw9F9VSgbTuBcMMboNXcCLPw9zwnMdaaK3WwlXfIiE50Pfj9PGuW1t3U+BNYUy37pVFdjGmMXmXLYze1nBzdS7c/QdvG24uVh7btUManJ5Lji4i7RbyVbRUxMMxCJmGNJCr2lznU8rv98u9E03dW2m5/vrpH0NhVCcM+1Os+raIHV1JK0qcFcuJDjogZa7F0Q8JjTdJK2u/ME2cVthUitwyGLFTUMCwAaMt9Mks1UmHcY9EJh+LhpDSzDJP2U5as4K7WOdkVOViPndjQCjoGilO4Ch4ZHcJPUXWoYKwglzNfNfZeigScQIDAQABoyEwHzAdBgNVHQ4EFgQUMFptwftItU/NeKQVub7q7yqm80gwDQYJKoZIhvcNAQEMBQADggIBAF1lZn3i1ym7gmbYfDZ4k59af4nd47bp7fuSFLtt8p8nV08Nj4wNJo9HDKdG/NExenM1PaqVuy2znrwwYGX1t3QYaY2svs8IK9Ywegddy0e4rJG3PkEoJLsy/TTqmGyld6A3ld0CBjPq4hygJYlENUvgt59UcOORajbZv7VwrbdaRLHUHubhwEEUxBarTj5HDg9eLQaM5ih9II4c+JDAw2CNlJs/WHK3hISgHYMDqoNNnAk1zyGoF3I+CA9QXdmUwV6+P+SP21vMDKeIRWlwsx77fPewKHRXhEAEKSiRBYa29XZtUmymU6BI1uBQ8FgZrnBPF3BoWQa39Ai8t127czPJbVaQqOXn+xlkjYe/fbio1YGMqj6QqFTlBXDC4gglV/Kiy4urimF8SCL/r6GbB91Zpfh9bhD+8An/VwwmigFqi+FzeKhA+xJrtNen8MymC1TJB6mbn0u8ICLBWQ22w80cklrFmY/V/b0qTTxgtwiBgzz/HdXTt9/uT0cO+cFxBB2sFcfCzx255VDDfEQPNJmaO1qDco9CkSzis08m3ZyXGSt+eEtdjkO25KarX55X/G7Nn+p2qpFmXKXi1tUvWO2rtFeuM+3p4HttPOlPpsu3ISP9F3oVgEb2NwI5e9kprng8FmW6aduv02zmboKnOhrprGXKbbHRIXsOl7J/UGGW"
internal const val GNAV_DEBUG_SIGNATURE_SHA256 =
    "aa3789b31095b7b602352fa8bf64bce3813cc7eb69f14ea4a1c00692cdb4d46d"
internal const val LIFETIME_PRODUCT_ID = "nav_premium_lifetime"

internal fun Method.referencesString(value: String): Boolean = implementation?.instructions?.any { insn ->
    val ref = (insn as? ReferenceInstruction)?.reference
    (ref as? StringReference)?.string == value
} == true

internal fun Method.referencesDescriptorSubstring(fragment: String): Boolean =
    implementation?.instructions?.any { insn ->
        (insn as? ReferenceInstruction)?.reference?.toString()?.contains(fragment) == true
    } == true

internal fun MutableMethod.setRegisterConstAfter(moveResultIndex: Int, value: Int) {
    val insn = getInstruction(moveResultIndex)
    if (insn.opcode != Opcode.MOVE_RESULT) {
        throw PatchException(
            "Expected MOVE_RESULT at index $moveResultIndex in $definingClass->$name, found ${insn.opcode}",
        )
    }
    if (value !in Short.MIN_VALUE..Short.MAX_VALUE) {
        throw PatchException(
            "Constant value $value out of 16-bit signed range in $definingClass->$name",
        )
    }
    val reg = (insn as OneRegisterInstruction).registerA
    val lit = if (value < 0) "-0x${(-value).toString(16)}" else "0x${value.toString(16)}"
    val constInsn = if (reg < 16 && value in -8..7) {
        "const/4 v$reg, $lit"
    } else {
        "const/16 v$reg, $lit"
    }
    addInstruction(moveResultIndex + 1, constInsn)
}

internal fun extractInvokeRegisters(insn: Instruction): List<Int>? = when (insn) {
    is FiveRegisterInstruction -> buildList {
        val count = insn.registerCount
        if (count > 0) add(insn.registerC)
        if (count > 1) add(insn.registerD)
        if (count > 2) add(insn.registerE)
        if (count > 3) add(insn.registerF)
        if (count > 4) add(insn.registerG)
    }
    is RegisterRangeInstruction -> (0 until insn.registerCount).map { insn.startRegister + it }
    else -> null
}

internal fun requireMinMatches(groupName: String, matched: Int, minRequired: Int = 1) {
    if (matched < minRequired) {
        throw PatchException(
            "Bytecode group '$groupName' matched $matched fingerprint(s) (expected at least $minRequired).",
        )
    }
}

internal data class MethodLiveness(val liveIn: Array<Set<Int>>, val liveOut: Array<Set<Int>>)

internal fun computeInstructionSuccessors(insns: List<Instruction>,
    tryBlocks: List<TryBlock<*>> = emptyList()): List<List<Int>> {
    val count = insns.size
    if (count == 0) return emptyList()

    val codeOffsets = IntArray(count + 1)
    val offsetToIdx = HashMap<Int, Int>(count * 2)
    for (i in 0 until count) {
        offsetToIdx[codeOffsets[i]] = i
        codeOffsets[i + 1] = codeOffsets[i] + insns[i].codeUnits
    }

    val tryHandlersByAddr = tryBlocks.map { tb ->
        val start = tb.startCodeAddress
        val end = start + tb.codeUnitCount
        val handlers = tb.exceptionHandlers.mapNotNull { h -> offsetToIdx[h.handlerCodeAddress] }
        Triple(start, end, handlers)
    }

    return List(count) { i ->
        val insn = insns[i]
        val op = insn.opcode
        if (op == Opcode.PACKED_SWITCH_PAYLOAD || op == Opcode.SPARSE_SWITCH_PAYLOAD || op == Opcode.ARRAY_PAYLOAD) {
            return@List emptyList<Int>()
        }
        buildList {
            when (op) {
                Opcode.GOTO, Opcode.GOTO_16, Opcode.GOTO_32 -> {
                    val target = offsetToIdx[codeOffsets[i] + (insn as OffsetInstruction).codeOffset]
                    if (target != null && target in 0 until count) add(target)
                }
                Opcode.IF_EQ, Opcode.IF_NE, Opcode.IF_LT, Opcode.IF_GE, Opcode.IF_GT, Opcode.IF_LE,
                Opcode.IF_EQZ, Opcode.IF_NEZ, Opcode.IF_LTZ, Opcode.IF_GEZ, Opcode.IF_GTZ, Opcode.IF_LEZ,
                -> {
                    if (i + 1 < count) add(i + 1)
                    val target = offsetToIdx[codeOffsets[i] + (insn as OffsetInstruction).codeOffset]
                    if (target != null && target in 0 until count) add(target)
                }
                Opcode.PACKED_SWITCH, Opcode.SPARSE_SWITCH -> {
                    if (i + 1 < count) add(i + 1)
                    val payloadIdx = offsetToIdx[codeOffsets[i] + (insn as OffsetInstruction).codeOffset]
                    val payload = payloadIdx?.let { insns[it] as? SwitchPayload }
                    if (payload != null) {
                        for (element in payload.switchElements) {
                            val target = offsetToIdx[codeOffsets[i] + element.offset]
                            if (target != null && target in 0 until count) add(target)
                        }
                    }
                }
                else -> {
                    if (op.canContinue() && i + 1 < count) add(i + 1)
                }
            }
            if (op.canThrow()) {
                val addr = codeOffsets[i]
                for ((start, end, handlers) in tryHandlersByAddr) {
                    if (addr in start until end) {
                        addAll(handlers)
                    }
                }
            }
        }
    }
}

/**
 * Returns registers written on any path starting at [fromIdx] that reaches [targetIdx],
 * excluding the target instruction itself. Used to find a scratch register whose written value
 * survives until the injected use point.
 */
internal fun registersWrittenOnPathsTo(insns: List<Instruction>, tryBlocks: List<TryBlock<*>> = emptyList(),
    fromIdx: Int, targetIdx: Int): Set<Int> {
    val count = insns.size
    if (count == 0 || fromIdx !in 0 until count || targetIdx !in 0 until count) return emptySet()
    val succs = computeInstructionSuccessors(insns, tryBlocks)

    val forward = BooleanArray(count)
    val stack = ArrayDeque<Int>()
    stack.add(fromIdx)
    forward[fromIdx] = true
    while (stack.isNotEmpty()) {
        val idx = stack.removeLast()
        for (next in succs[idx]) {
            if (!forward[next]) {
                forward[next] = true
                stack.add(next)
            }
        }
    }

    val backward = BooleanArray(count)
    val reverse = List(count) { mutableListOf<Int>() }
    for (i in 0 until count) for (next in succs[i]) reverse[next].add(i)
    stack.add(targetIdx)
    backward[targetIdx] = true
    while (stack.isNotEmpty()) {
        val idx = stack.removeLast()
        for (prev in reverse[idx]) {
            if (!backward[prev]) {
                backward[prev] = true
                stack.add(prev)
            }
        }
    }

    val written = HashSet<Int>()
    for (i in 0 until count) {
        if (i == targetIdx) continue
        if (forward[i] && backward[i]) written.addAll(instructionWrittenRegisters(insns[i]))
    }
    return written
}

internal fun computeLiveness(insns: List<Instruction>, tryBlocks: List<TryBlock<*>> = emptyList()): MethodLiveness {
    val count = insns.size
    if (count == 0) return MethodLiveness(emptyArray(), emptyArray())

    val readRegs = Array(count) { i -> instructionReadRegisters(insns[i]) }
    val writtenRegs = Array(count) { i -> instructionWrittenRegisters(insns[i]) }
    val succs = computeInstructionSuccessors(insns, tryBlocks)

    val liveIn = Array(count) { mutableSetOf<Int>() }
    val liveOut = Array(count) { mutableSetOf<Int>() }
    var changed = true
    while (changed) {
        changed = false
        for (i in count - 1 downTo 0) {
            val newOut = HashSet<Int>()
            for (s in succs[i]) {
                newOut.addAll(liveIn[s])
            }
            val newIn = HashSet<Int>(newOut)
            newIn.removeAll(writtenRegs[i])
            newIn.addAll(readRegs[i])
            if (newOut != liveOut[i]) {
                liveOut[i].clear()
                liveOut[i].addAll(newOut)
                changed = true
            }
            if (newIn != liveIn[i]) {
                liveIn[i].clear()
                liveIn[i].addAll(newIn)
                changed = true
            }
        }
    }

    return MethodLiveness(
        liveIn = Array(count) { i -> liveIn[i] },
        liveOut = Array(count) { i -> liveOut[i] },
    )
}

internal fun instructionReadRegisters(insn: Instruction): Set<Int> {
    val op = insn.opcode
    extractInvokeRegisters(insn)?.let { return it.toSet() }
    return when (insn) {
        is ThreeRegisterInstruction -> buildSet {
            val wide = isWideSourceOpcode(op)
            if (!op.setsRegister()) {
                add(insn.registerA)
                if (op == Opcode.APUT_WIDE) add(insn.registerA + 1)
                add(insn.registerB)
                add(insn.registerC)
            } else {
                add(insn.registerB)
                if (wide) add(insn.registerB + 1)
                add(insn.registerC)
                if (wide && !isLongShiftOpcode(op)) add(insn.registerC + 1)
            }
        }
        is TwoRegisterInstruction -> buildSet {
            val wide = isWideSourceOpcode(op)
            if (!op.setsRegister()) {
                add(insn.registerA)
                if (op == Opcode.IPUT_WIDE) add(insn.registerA + 1)
                add(insn.registerB)
            } else if (isTwoAddrOpcode(op)) {
                add(insn.registerA)
                if (wide) add(insn.registerA + 1)
                add(insn.registerB)
                if (wide && !isLongShiftOpcode(op)) add(insn.registerB + 1)
            } else {
                add(insn.registerB)
                if (wide) add(insn.registerB + 1)
            }
        }
        is OneRegisterInstruction -> when {
            op == Opcode.CHECK_CAST -> setOf(insn.registerA)
            op.setsRegister() -> emptySet()
            op == Opcode.RETURN_WIDE || op == Opcode.SPUT_WIDE -> setOf(insn.registerA, insn.registerA + 1)
            else -> setOf(insn.registerA)
        }
        else -> emptySet()
    }
}

internal fun instructionWrittenRegisters(insn: Instruction): Set<Int> {
    val op = insn.opcode
    if (op == Opcode.CHECK_CAST) return emptySet()
    if (!op.setsRegister() || insn !is OneRegisterInstruction) return emptySet()
    return if (op.setsWideRegister()) setOf(insn.registerA, insn.registerA + 1) else setOf(insn.registerA)
}

private fun isTwoAddrOpcode(op: Opcode): Boolean = when (op) {
    Opcode.ADD_INT_2ADDR, Opcode.SUB_INT_2ADDR, Opcode.MUL_INT_2ADDR, Opcode.DIV_INT_2ADDR, Opcode.REM_INT_2ADDR,
    Opcode.AND_INT_2ADDR, Opcode.OR_INT_2ADDR, Opcode.XOR_INT_2ADDR,
    Opcode.SHL_INT_2ADDR, Opcode.SHR_INT_2ADDR, Opcode.USHR_INT_2ADDR,
    Opcode.ADD_LONG_2ADDR, Opcode.SUB_LONG_2ADDR, Opcode.MUL_LONG_2ADDR, Opcode.DIV_LONG_2ADDR, Opcode.REM_LONG_2ADDR,
    Opcode.AND_LONG_2ADDR, Opcode.OR_LONG_2ADDR, Opcode.XOR_LONG_2ADDR,
    Opcode.SHL_LONG_2ADDR, Opcode.SHR_LONG_2ADDR, Opcode.USHR_LONG_2ADDR,
    Opcode.ADD_FLOAT_2ADDR, Opcode.SUB_FLOAT_2ADDR, Opcode.MUL_FLOAT_2ADDR, Opcode.DIV_FLOAT_2ADDR, Opcode.REM_FLOAT_2ADDR,
    Opcode.ADD_DOUBLE_2ADDR, Opcode.SUB_DOUBLE_2ADDR, Opcode.MUL_DOUBLE_2ADDR, Opcode.DIV_DOUBLE_2ADDR, Opcode.REM_DOUBLE_2ADDR,
    -> true
    else -> false
}

private fun isLongShiftOpcode(op: Opcode): Boolean = when (op) {
    Opcode.SHL_LONG, Opcode.SHR_LONG, Opcode.USHR_LONG,
    Opcode.SHL_LONG_2ADDR, Opcode.SHR_LONG_2ADDR, Opcode.USHR_LONG_2ADDR,
    -> true
    else -> false
}

private fun isWideSourceOpcode(op: Opcode): Boolean = when (op) {
    Opcode.MOVE_WIDE, Opcode.MOVE_WIDE_FROM16, Opcode.MOVE_WIDE_16,
    Opcode.CMPL_DOUBLE, Opcode.CMPG_DOUBLE, Opcode.CMP_LONG,
    Opcode.ADD_LONG, Opcode.SUB_LONG, Opcode.MUL_LONG, Opcode.DIV_LONG, Opcode.REM_LONG,
    Opcode.AND_LONG, Opcode.OR_LONG, Opcode.XOR_LONG,
    Opcode.SHL_LONG, Opcode.SHR_LONG, Opcode.USHR_LONG,
    Opcode.ADD_DOUBLE, Opcode.SUB_DOUBLE, Opcode.MUL_DOUBLE, Opcode.DIV_DOUBLE, Opcode.REM_DOUBLE,
    Opcode.ADD_LONG_2ADDR, Opcode.SUB_LONG_2ADDR, Opcode.MUL_LONG_2ADDR, Opcode.DIV_LONG_2ADDR, Opcode.REM_LONG_2ADDR,
    Opcode.AND_LONG_2ADDR, Opcode.OR_LONG_2ADDR, Opcode.XOR_LONG_2ADDR,
    Opcode.SHL_LONG_2ADDR, Opcode.SHR_LONG_2ADDR, Opcode.USHR_LONG_2ADDR,
    Opcode.ADD_DOUBLE_2ADDR, Opcode.SUB_DOUBLE_2ADDR, Opcode.MUL_DOUBLE_2ADDR, Opcode.DIV_DOUBLE_2ADDR, Opcode.REM_DOUBLE_2ADDR,
    Opcode.NEG_LONG, Opcode.NOT_LONG, Opcode.NEG_DOUBLE,
    Opcode.LONG_TO_INT, Opcode.LONG_TO_FLOAT, Opcode.LONG_TO_DOUBLE,
    Opcode.DOUBLE_TO_INT, Opcode.DOUBLE_TO_LONG, Opcode.DOUBLE_TO_FLOAT,
    -> true
    else -> false
}
