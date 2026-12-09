// patches/src/main/kotlin/io/github/ryuuseiakira/locket/patches/shared/hermes/HbcOpcodes.kt
// Kotlin / Morphe Patcher (JVM 11, Android API 26) / Hermes HBC v96 opcode metadata & register analysis

package io.github.ryuuseiakira.locket.patches.shared.hermes

/**
 * Exact Hermes HBC v96 opcode constants, instruction widths, call-frame arities, jump widening
 * mappings, and register read/write analysis.
 */
object HbcOpcodes {
    const val OP_UNREACHABLE: Byte = 0x00
    const val OP_NEW_OBJECT: Byte = 0x03
    const val OP_NEW_ARRAY: Byte = 0x07
    const val OP_MOV: Byte = 0x08
    const val OP_MOV_LONG: Byte = 0x09
    const val OP_NOT: Byte = 0x0b
    const val OP_TYPEOF: Byte = 0x0d
    const val OP_STRICT_EQ: Byte = 0x0f
    const val OP_ADD: Byte = 0x16
    const val OP_MUL: Byte = 0x18
    const val OP_SUB: Byte = 0x1d
    const val OP_INC: Byte = 0x25
    const val OP_DEC: Byte = 0x26
    const val OP_GET_ENVIRONMENT: Byte = 0x29
    const val OP_STORE_TO_ENVIRONMENT: Byte = 0x2a
    const val OP_STORE_TO_ENVIRONMENT_L: Byte = 0x2b
    const val OP_STORE_NP_TO_ENVIRONMENT: Byte = 0x2c
    const val OP_STORE_NP_TO_ENVIRONMENT_L: Byte = 0x2d
    const val OP_LOAD_FROM_ENVIRONMENT: Byte = 0x2e
    const val OP_LOAD_FROM_ENVIRONMENT_L: Byte = 0x2f
    const val OP_GET_GLOBAL_OBJECT: Byte = 0x30
    const val OP_CREATE_ENVIRONMENT: Byte = 0x32
    const val OP_DECLARE_GLOBAL_VAR: Byte = 0x34
    const val OP_THROW_IF_HAS_RESTRICTED_GLOBAL_PROPERTY: Byte = 0x35
    const val OP_GET_BY_ID_SHORT: Byte = 0x36
    const val OP_GET_BY_ID: Byte = 0x37
    const val OP_GET_BY_ID_LONG: Byte = 0x38
    const val OP_TRY_GET_BY_ID: Byte = 0x39
    const val OP_TRY_GET_BY_ID_LONG: Byte = 0x3a
    const val OP_PUT_BY_ID: Byte = 0x3b
    const val OP_PUT_BY_ID_LONG: Byte = 0x3c
    const val OP_TRY_PUT_BY_ID: Byte = 0x3d
    const val OP_TRY_PUT_BY_ID_LONG: Byte = 0x3e
    const val OP_PUT_NEW_OWN_BY_ID_SHORT: Byte = 0x3f
    const val OP_PUT_NEW_OWN_BY_ID: Byte = 0x40
    const val OP_PUT_NEW_OWN_BY_ID_LONG: Byte = 0x41
    const val OP_PUT_NEW_OWN_NE_BY_ID: Byte = 0x42
    const val OP_PUT_NEW_OWN_NE_BY_ID_LONG: Byte = 0x43
    const val OP_DEFINE_OWN_BY_INDEX: Byte = 0x44
    const val OP_DEL_BY_ID: Byte = 0x47
    const val OP_DEL_BY_ID_LONG: Byte = 0x48
    const val OP_GET_BY_VAL: Byte = 0x49
    const val OP_PUT_BY_VAL: Byte = 0x4a
    const val OP_CALL: Byte = 0x4f
    const val OP_CONSTRUCT: Byte = 0x50
    const val OP_CALL1: Byte = 0x51
    const val OP_CALL_DIRECT: Byte = 0x52
    const val OP_CALL2: Byte = 0x53
    const val OP_CALL3: Byte = 0x54
    const val OP_CALL4: Byte = 0x55
    const val OP_CALL_LONG: Byte = 0x56
    const val OP_CONSTRUCT_LONG: Byte = 0x57
    const val OP_CALL_DIRECT_LONG_INDEX: Byte = 0x58
    const val OP_CALL_BUILTIN: Byte = 0x59
    const val OP_CALL_BUILTIN_LONG: Byte = 0x5a
    const val OP_RET: Byte = 0x5c
    const val OP_CATCH: Byte = 0x5d
    const val OP_THROW: Byte = 0x5f
    const val OP_ASYNC_BREAK_CHECK: Byte = 0x62
    const val OP_CREATE_CLOSURE: Byte = 0x64
    const val OP_CREATE_CLOSURE_LONG_INDEX: Byte = 0x65
    const val OP_CREATE_GENERATOR_CLOSURE: Byte = 0x66
    const val OP_CREATE_GENERATOR_CLOSURE_LONG_INDEX: Byte = 0x67
    const val OP_CREATE_ASYNC_CLOSURE: Byte = 0x68
    const val OP_CREATE_ASYNC_CLOSURE_LONG_INDEX: Byte = 0x69
    const val OP_LOAD_PARAM: Byte = 0x6c
    const val OP_LOAD_PARAM_LONG: Byte = 0x6d
    const val OP_LOAD_CONST_UINT8: Byte = 0x6e
    const val OP_LOAD_CONST_INT: Byte = 0x6f
    const val OP_LOAD_CONST_DOUBLE: Byte = 0x70
    const val OP_LOAD_CONST_STRING: Byte = 0x73
    const val OP_LOAD_CONST_STRING_LONG_INDEX: Byte = 0x74
    const val OP_LOAD_CONST_UNDEFINED: Byte = 0x76
    const val OP_LOAD_CONST_NULL: Byte = 0x77
    const val OP_LOAD_CONST_TRUE: Byte = 0x78
    const val OP_LOAD_CONST_FALSE: Byte = 0x79
    const val OP_LOAD_CONST_ZERO: Byte = 0x7a
    const val OP_REIFY_ARGUMENTS: Byte = 0x83.toByte()
    const val OP_SWITCH_IMM: Byte = 0x85.toByte()
    const val OP_START_GENERATOR: Byte = 0x86.toByte()
    const val OP_RESUME_GENERATOR: Byte = 0x87.toByte()
    const val OP_COMPLETE_GENERATOR: Byte = 0x88.toByte()
    const val OP_CREATE_GENERATOR: Byte = 0x89.toByte()
    const val OP_CREATE_GENERATOR_LONG_INDEX: Byte = 0x8a.toByte()
    const val OP_JMP: Byte = 0x8e.toByte()
    const val OP_JMP_LONG: Byte = 0x8f.toByte()
    const val OP_JMP_TRUE: Byte = 0x90.toByte()
    const val OP_JMP_TRUE_LONG: Byte = 0x91.toByte()
    const val OP_JMP_FALSE: Byte = 0x92.toByte()
    const val OP_JMP_FALSE_LONG: Byte = 0x93.toByte()
    const val OP_JLESS: Byte = 0x98.toByte()
    const val OP_JLESS_LONG: Byte = 0x99.toByte()
    const val OP_JLESS_EQUAL: Byte = 0xa0.toByte()
    const val OP_JLESS_EQUAL_LONG: Byte = 0xa1.toByte()
    const val OP_JGREATER: Byte = 0xa8.toByte()
    const val OP_JGREATER_LONG: Byte = 0xa9.toByte()
    const val OP_JGREATER_EQUAL: Byte = 0xb0.toByte()
    const val OP_JGREATER_EQUAL_LONG: Byte = 0xb1.toByte()
    const val OP_JEQUAL: Byte = 0xb8.toByte()
    const val OP_JEQUAL_LONG: Byte = 0xb9.toByte()
    const val OP_JNOT_EQUAL: Byte = 0xba.toByte()
    const val OP_JNOT_EQUAL_LONG: Byte = 0xbb.toByte()
    const val OP_JSTRICT_EQUAL_LONG: Byte = 0xbd.toByte()
    const val OP_JSTRICT_NOT_EQUAL: Byte = 0xbe.toByte()
    const val OP_JSTRICT_NOT_EQUAL_LONG: Byte = 0xbf.toByte()

    /** StackFrameLayout::CallerExtraRegistersAtEnd (6) + this + arg0 = 8 slots for Call2. */
    const val CALL_HEADER_SLOTS: Int = 6
    const val CALL2_OUTGOING_SLOTS: Int = CALL_HEADER_SLOTS + 2

    // Exact HBC v96 instruction widths indexed by opcode byte (0x00..0xbf).
    val OPCODE_LENGTHS = intArrayOf(
        1, 10, 14, 2, 3, 8, 10, 4, 3, 9, 3, 3, 3, 3, 4, 4,
        4, 4, 4, 4, 4, 4, 4, 4, 4, 4, 4, 4, 4, 4, 4, 4,
        4, 4, 4, 4, 4, 3, 3, 4, 4, 3, 4, 5, 4, 5, 4, 5,
        2, 2, 2, 7, 5, 5, 5, 6, 8, 6, 8, 6, 8, 6, 8, 4,
        5, 7, 5, 7, 4, 7, 5, 5, 7, 4, 4, 4, 6, 5, 6, 4,
        4, 4, 5, 5, 6, 7, 7, 7, 7, 4, 7, 3, 2, 2, 4, 2,
        3, 1, 1, 3, 5, 7, 5, 7, 5, 7, 4, 4, 3, 6, 3, 6,
        10, 4, 6, 4, 6, 2, 2, 2, 2, 2, 2, 3, 2, 3, 3, 3,
        3, 4, 3, 2, 14, 18, 1, 3, 1, 5, 7, 3, 4, 3, 2, 5,
        3, 6, 3, 6, 3, 6, 2, 5, 4, 7, 4, 7, 4, 7, 4, 7,
        4, 7, 4, 7, 4, 7, 4, 7, 4, 7, 4, 7, 4, 7, 4, 7,
        4, 7, 4, 7, 4, 7, 4, 7, 4, 7, 4, 7, 4, 7, 4, 7,
    )

    class RegAccess(val writes: IntArray, val reads: IntArray)

    fun stepInstruction(bytes: ByteArray, pos: Int, codeEnd: Int): Int {
        val op = bytes[pos].toInt() and 0xff
        val len = if (op < OPCODE_LENGTHS.size) OPCODE_LENGTHS[op] else 1
        return if (pos + len <= codeEnd) len else codeEnd - pos
    }

    /** True for call opcodes that read arguments relative to `frameSize - 1` (stack top). */
    fun isStackTopCallOpcode(op: Byte): Boolean = when (op) {
        OP_CALL,
        OP_CONSTRUCT,
        OP_CALL_DIRECT,
        OP_CALL_LONG,
        OP_CONSTRUCT_LONG,
        OP_CALL_DIRECT_LONG_INDEX,
        OP_CALL_BUILTIN,
        OP_CALL_BUILTIN_LONG,
        -> true
        else -> false
    }

    /** Outgoing `StackFrameLayout` slots written at the top of the caller frame (`frameSize - N .. frameSize - 1`). */
    fun fixedCallOutgoingSlots(op: Byte): Int = when (op) {
        OP_CALL1 -> CALL_HEADER_SLOTS + 1 // 7: 6 header + this
        OP_CALL2 -> CALL_HEADER_SLOTS + 2 // 8: 6 header + this + arg0
        OP_CALL3 -> CALL_HEADER_SLOTS + 3 // 9: 6 header + this + arg0 + arg1
        OP_CALL4 -> CALL_HEADER_SLOTS + 4 // 10: 6 header + this + arg0 + arg1 + arg2
        else -> 0
    }

    /** Maximum fixed-arity outgoing call slots (`Call1`..`Call4`) required anywhere inside [code]. */
    fun maxFixedCallOutgoingSlots(code: ByteArray): Int {
        var maxSlots = 0
        var pos = 0
        while (pos < code.size) {
            val slots = fixedCallOutgoingSlots(code[pos])
            if (slots > maxSlots) maxSlots = slots
            pos += stepInstruction(code, pos, code.size)
        }
        return maxSlots
    }

    /** True if [code] contains any lazy-arguments opcode (`0x81..0x83`) reading uninitialized registers as `undefined`. */
    fun hasLazyArgumentsOp(code: ByteArray): Boolean {
        var pos = 0
        while (pos < code.size) {
            val op = code[pos].toInt() and 0xff
            if (op in 0x81..0x83) return true
            pos += stepInstruction(code, pos, code.size)
        }
        return false
    }

    /** True if [op] is a jump opcode (`0x8e..0xbf`). Even opcodes are `Addr8` short jumps; odd are `Addr32` long jumps. */
    fun isJumpOpcode(op: Byte): Boolean = (op.toInt() and 0xff) in 0x8e..0xbf

    fun isShortJumpOpcode(op: Byte): Boolean {
        val id = op.toInt() and 0xff
        return id in 0x8e..0xbf && (id and 1) == 0
    }

    /** Widens an `Addr8` short jump opcode (even `0x8e..0xbe`) to its `Addr32` long counterpart (`op + 1`). */
    fun widenJumpOpcode(shortOp: Byte): Byte {
        require(isShortJumpOpcode(shortOp)) {
            "Expected short jump opcode, got 0x${(shortOp.toInt() and 0xff).toString(16)}."
        }
        return ((shortOp.toInt() and 0xff) + 1).toByte()
    }

    fun instructionRegAccess(
        bytes: ByteArray,
        pos: Int,
        codeEnd: Int,
        frameSize: Int = -1,
    ): RegAccess {
        val op = bytes[pos].toInt() and 0xff
        val len = if (op < OPCODE_LENGTHS.size) OPCODE_LENGTHS[op] else 1
        if (pos + len > codeEnd) return RegAccess(IntArray(0), IntArray(0))
        fun r(off: Int): Int = bytes[pos + off].toInt() and 0xff
        fun withStackTopArgs(baseReads: IntArray, argc: Int, includesThisArg: Boolean = true): IntArray {
            if (frameSize <= 0 || argc <= 0) return baseReads
            val topArgSlot = (frameSize - CALL_HEADER_SLOTS).coerceAtLeast(0)
            val argStart = (topArgSlot - argc).coerceAtLeast(0)
            // CallBuiltin[Long] does not read the implicit `thisArg` slot (topArgSlot - 1);
            // Call[Long], Construct[Long], and CallDirect[LongIndex] DO read it.
            val argEnd = (topArgSlot - if (includesThisArg) 0 else 1).coerceAtLeast(argStart)
            val extraCount = (argEnd - argStart).coerceAtLeast(0)
            if (extraCount == 0) return baseReads
            val out = IntArray(baseReads.size + extraCount)
            System.arraycopy(baseReads, 0, out, 0, baseReads.size)
            for (i in 0 until extraCount) {
                out[baseReads.size + i] = argStart + i
            }
            return out
        }

        return when (op) {
            // No register operands (includes Jmp[Long] 0x8e/0x8f and SaveGenerator[Long] 0x96/0x97)
            0x00, 0x34, 0x35, 0x61, 0x62, 0x63, 0x86, 0x88, 0x8e, 0x8f, 0x96, 0x97 ->
                RegAccess(IntArray(0), IntArray(0))
            // Writes r(1) only
            0x01, 0x02, 0x03, 0x05, 0x06, 0x07, 0x29, 0x30, 0x31, 0x32,
            0x5b, 0x5d, 0x6c, 0x6d, 0x6e, 0x6f,
            0x70, 0x71, 0x72, 0x73, 0x74, 0x75, 0x76, 0x77, 0x78, 0x79,
            0x7a, 0x7c, 0x84,
            -> RegAccess(intArrayOf(r(1)), IntArray(0))
            // ReifyArguments: reads & writes lazy register r(1)
            0x83 -> RegAccess(intArrayOf(r(1)), intArrayOf(r(1)))
            // Stack-top calls reading (frameSize - 6 - argc) until (frameSize - 6) [or -7 for CallBuiltin[Long]]
            0x4f, 0x50 -> RegAccess(intArrayOf(r(1)), withStackTopArgs(intArrayOf(r(2)), r(3), includesThisArg = true))
            0x52, 0x58 -> RegAccess(intArrayOf(r(1)), withStackTopArgs(IntArray(0), r(2), includesThisArg = true))
            0x56, 0x57 -> RegAccess(intArrayOf(r(1)), withStackTopArgs(intArrayOf(r(2)), readU32Le(bytes, pos + 3).toInt(), includesThisArg = true))
            0x59 -> RegAccess(intArrayOf(r(1)), withStackTopArgs(IntArray(0), r(3), includesThisArg = false))
            0x5a -> RegAccess(intArrayOf(r(1)), withStackTopArgs(IntArray(0), readU32Le(bytes, pos + 3).toInt(), includesThisArg = false))
            // Writes r(1), reads r(2)
            0x04, 0x08, 0x0a, 0x0b, 0x0c, 0x0d, 0x25, 0x26, 0x2e, 0x2f,
            0x33, 0x36, 0x37, 0x38, 0x39, 0x3a, 0x47, 0x48,
            0x5e, 0x60, 0x64, 0x65, 0x66, 0x67, 0x68, 0x69,
            0x7b, 0x7d, 0x7e, 0x7f, 0x80, 0x82, 0x89, 0x8a,
            -> RegAccess(intArrayOf(r(1)), intArrayOf(r(2)))
            // IteratorBegin: writes r(1) & r(2), reads r(2)
            0x8b -> RegAccess(intArrayOf(r(1), r(2)), intArrayOf(r(2)))
            // IteratorNext: writes r(1) & r(2), reads r(2) & r(3)
            0x8c -> RegAccess(intArrayOf(r(1), r(2)), intArrayOf(r(2), r(3)))
            // MovLong Reg32, Reg32
            0x09 -> RegAccess(intArrayOf(readU32Le(bytes, pos + 1).toInt()), intArrayOf(readU32Le(bytes, pos + 5).toInt()))
            // Writes r(1), reads r(2) & r(3)
            in 0x0e..0x24, 0x27, 0x28, 0x49, 0x4b, 0x51, 0x6a, 0x6b, 0x81 ->
                RegAccess(intArrayOf(r(1)), intArrayOf(r(2), r(3)))
            // StoreToEnvironment[NP]: reads env=r(1), val=r(3) (slot is u8 at +2)
            0x2a, 0x2c -> RegAccess(IntArray(0), intArrayOf(r(1), r(3)))
            // StoreToEnvironmentL[NP]: reads env=r(1), val=r(4) (slot is u16 at +2..+3)
            0x2b, 0x2d -> RegAccess(IntArray(0), intArrayOf(r(1), r(4)))
            // Put*ById / PutOwnByIndex: reads r(1), r(2)
            0x3b, 0x3c, 0x3d, 0x3e, 0x3f, 0x40, 0x41, 0x42, 0x43, 0x44, 0x45 ->
                RegAccess(IntArray(0), intArrayOf(r(1), r(2)))
            // PutOwnByVal / PutByVal: reads r(1), r(2), r(3)
            0x46, 0x4a -> RegAccess(IntArray(0), intArrayOf(r(1), r(2), r(3)))
            // PutOwnGetterSetterByVal: reads r(1..4)
            0x4c -> RegAccess(IntArray(0), intArrayOf(r(1), r(2), r(3), r(4)))
            // GetPNameList: writes r(1), r(3), r(4); reads r(2)
            0x4d -> RegAccess(intArrayOf(r(1), r(3), r(4)), intArrayOf(r(2)))
            // GetNextPName: writes r(1), r(4); reads r(2), r(3), r(4), r(5)
            0x4e -> RegAccess(intArrayOf(r(1), r(4)), intArrayOf(r(2), r(3), r(4), r(5)))
            // Call2 / Call3 / Call4
            0x53 -> RegAccess(intArrayOf(r(1)), intArrayOf(r(2), r(3), r(4)))
            0x54 -> RegAccess(intArrayOf(r(1)), intArrayOf(r(2), r(3), r(4), r(5)))
            0x55 -> RegAccess(intArrayOf(r(1)), intArrayOf(r(2), r(3), r(4), r(5), r(6)))
            // Reads r(1) only (Ret, Throw, SwitchImm, IteratorClose)
            0x5c, 0x5f, 0x85, 0x8d -> RegAccess(IntArray(0), intArrayOf(r(1)))
            // ResumeGenerator: writes r(1), r(2)
            0x87 -> RegAccess(intArrayOf(r(1), r(2)), IntArray(0))
            // Conditional 1-reg jumps (JmpTrue, JmpFalse, JmpUndefined)
            0x90, 0x92, 0x94 -> RegAccess(IntArray(0), intArrayOf(r(2)))
            0x91, 0x93, 0x95 -> RegAccess(IntArray(0), intArrayOf(r(5)))
            // Conditional 2-reg jumps
            in 0x98..0xbf -> if ((op and 1) == 0) {
                RegAccess(IntArray(0), intArrayOf(r(2), r(3)))
            } else {
                RegAccess(IntArray(0), intArrayOf(r(5), r(6)))
            }
            else -> RegAccess(IntArray(0), IntArray(0))
        }
    }

    internal fun readU16Le(bytes: ByteArray, offset: Int): Int =
        (bytes[offset].toInt() and 0xff) or ((bytes[offset + 1].toInt() and 0xff) shl 8)

    internal fun readI32Le(bytes: ByteArray, offset: Int): Int =
        (bytes[offset].toInt() and 0xff) or
            ((bytes[offset + 1].toInt() and 0xff) shl 8) or
            ((bytes[offset + 2].toInt() and 0xff) shl 16) or
            ((bytes[offset + 3].toInt() and 0xff) shl 24)

    internal fun readU32Le(bytes: ByteArray, offset: Int): Long =
        readI32Le(bytes, offset).toLong() and 0xffffffffL

    internal fun readU64Le(bytes: ByteArray, offset: Int): Long {
        var value = 0L
        for (i in 0 until 8) {
            value = value or ((bytes[offset + i].toLong() and 0xffL) shl (i * 8))
        }
        return value
    }

    internal fun writeU16Le(bytes: ByteArray, offset: Int, value: Int) {
        bytes[offset] = (value and 0xff).toByte()
        bytes[offset + 1] = ((value ushr 8) and 0xff).toByte()
    }

    internal fun writeU32Le(bytes: ByteArray, offset: Int, value: Long) {
        bytes[offset] = (value and 0xffL).toByte()
        bytes[offset + 1] = ((value ushr 8) and 0xffL).toByte()
        bytes[offset + 2] = ((value ushr 16) and 0xffL).toByte()
        bytes[offset + 3] = ((value ushr 24) and 0xffL).toByte()
    }

    internal fun align4(value: Long): Long = (value + 3L) and -4L
    internal fun align4(value: Int): Int = (value + 3) and -4
}
