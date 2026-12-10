// patches/src/main/kotlin/io/github/ryuuseiakira/locket/patches/shared/hermes/HbcDecoder.kt
// Kotlin / Morphe Patcher (JVM 11, Android API 26) / Hermes HBC v96 instruction decoder & static liveness helpers

package io.github.ryuuseiakira.locket.patches.shared.hermes

import io.github.ryuuseiakira.locket.patches.shared.hermes.HbcOpcodes.OP_CALL
import io.github.ryuuseiakira.locket.patches.shared.hermes.HbcOpcodes.OP_CALL1
import io.github.ryuuseiakira.locket.patches.shared.hermes.HbcOpcodes.OP_CALL2
import io.github.ryuuseiakira.locket.patches.shared.hermes.HbcOpcodes.OP_CALL3
import io.github.ryuuseiakira.locket.patches.shared.hermes.HbcOpcodes.OP_CALL4
import io.github.ryuuseiakira.locket.patches.shared.hermes.HbcOpcodes.OP_CALL_DIRECT
import io.github.ryuuseiakira.locket.patches.shared.hermes.HbcOpcodes.OP_CALL_DIRECT_LONG_INDEX
import io.github.ryuuseiakira.locket.patches.shared.hermes.HbcOpcodes.OP_CALL_LONG
import io.github.ryuuseiakira.locket.patches.shared.hermes.HbcOpcodes.OP_CATCH
import io.github.ryuuseiakira.locket.patches.shared.hermes.HbcOpcodes.OP_CREATE_ASYNC_CLOSURE
import io.github.ryuuseiakira.locket.patches.shared.hermes.HbcOpcodes.OP_CREATE_ASYNC_CLOSURE_LONG_INDEX
import io.github.ryuuseiakira.locket.patches.shared.hermes.HbcOpcodes.OP_CREATE_CLOSURE
import io.github.ryuuseiakira.locket.patches.shared.hermes.HbcOpcodes.OP_CREATE_CLOSURE_LONG_INDEX
import io.github.ryuuseiakira.locket.patches.shared.hermes.HbcOpcodes.OP_CREATE_GENERATOR
import io.github.ryuuseiakira.locket.patches.shared.hermes.HbcOpcodes.OP_CREATE_GENERATOR_CLOSURE
import io.github.ryuuseiakira.locket.patches.shared.hermes.HbcOpcodes.OP_CREATE_GENERATOR_CLOSURE_LONG_INDEX
import io.github.ryuuseiakira.locket.patches.shared.hermes.HbcOpcodes.OP_CREATE_GENERATOR_LONG_INDEX
import io.github.ryuuseiakira.locket.patches.shared.hermes.HbcOpcodes.OP_DECLARE_GLOBAL_VAR
import io.github.ryuuseiakira.locket.patches.shared.hermes.HbcOpcodes.OP_DEL_BY_ID
import io.github.ryuuseiakira.locket.patches.shared.hermes.HbcOpcodes.OP_DEL_BY_ID_LONG
import io.github.ryuuseiakira.locket.patches.shared.hermes.HbcOpcodes.OP_GET_BY_ID
import io.github.ryuuseiakira.locket.patches.shared.hermes.HbcOpcodes.OP_GET_BY_ID_LONG
import io.github.ryuuseiakira.locket.patches.shared.hermes.HbcOpcodes.OP_GET_BY_ID_SHORT
import io.github.ryuuseiakira.locket.patches.shared.hermes.HbcOpcodes.OP_JGREATER
import io.github.ryuuseiakira.locket.patches.shared.hermes.HbcOpcodes.OP_JGREATER_LONG
import io.github.ryuuseiakira.locket.patches.shared.hermes.HbcOpcodes.OP_JMP_TRUE
import io.github.ryuuseiakira.locket.patches.shared.hermes.HbcOpcodes.OP_JMP_TRUE_LONG
import io.github.ryuuseiakira.locket.patches.shared.hermes.HbcOpcodes.OP_LOAD_CONST_STRING
import io.github.ryuuseiakira.locket.patches.shared.hermes.HbcOpcodes.OP_LOAD_CONST_STRING_LONG_INDEX
import io.github.ryuuseiakira.locket.patches.shared.hermes.HbcOpcodes.OP_LOAD_FROM_ENVIRONMENT
import io.github.ryuuseiakira.locket.patches.shared.hermes.HbcOpcodes.OP_LOAD_FROM_ENVIRONMENT_L
import io.github.ryuuseiakira.locket.patches.shared.hermes.HbcOpcodes.OP_LOAD_PARAM
import io.github.ryuuseiakira.locket.patches.shared.hermes.HbcOpcodes.OP_LOAD_PARAM_LONG
import io.github.ryuuseiakira.locket.patches.shared.hermes.HbcOpcodes.OP_PUT_BY_ID
import io.github.ryuuseiakira.locket.patches.shared.hermes.HbcOpcodes.OP_PUT_BY_ID_LONG
import io.github.ryuuseiakira.locket.patches.shared.hermes.HbcOpcodes.OP_PUT_NEW_OWN_BY_ID
import io.github.ryuuseiakira.locket.patches.shared.hermes.HbcOpcodes.OP_PUT_NEW_OWN_BY_ID_LONG
import io.github.ryuuseiakira.locket.patches.shared.hermes.HbcOpcodes.OP_PUT_NEW_OWN_BY_ID_SHORT
import io.github.ryuuseiakira.locket.patches.shared.hermes.HbcOpcodes.OP_PUT_NEW_OWN_NE_BY_ID
import io.github.ryuuseiakira.locket.patches.shared.hermes.HbcOpcodes.OP_PUT_NEW_OWN_NE_BY_ID_LONG
import io.github.ryuuseiakira.locket.patches.shared.hermes.HbcOpcodes.OP_RESUME_GENERATOR
import io.github.ryuuseiakira.locket.patches.shared.hermes.HbcOpcodes.OP_RET
import io.github.ryuuseiakira.locket.patches.shared.hermes.HbcOpcodes.OP_STORE_NP_TO_ENVIRONMENT
import io.github.ryuuseiakira.locket.patches.shared.hermes.HbcOpcodes.OP_STORE_NP_TO_ENVIRONMENT_L
import io.github.ryuuseiakira.locket.patches.shared.hermes.HbcOpcodes.OP_STORE_TO_ENVIRONMENT
import io.github.ryuuseiakira.locket.patches.shared.hermes.HbcOpcodes.OP_STORE_TO_ENVIRONMENT_L
import io.github.ryuuseiakira.locket.patches.shared.hermes.HbcOpcodes.OP_START_GENERATOR
import io.github.ryuuseiakira.locket.patches.shared.hermes.HbcOpcodes.OP_THROW
import io.github.ryuuseiakira.locket.patches.shared.hermes.HbcOpcodes.OP_THROW_IF_HAS_RESTRICTED_GLOBAL_PROPERTY
import io.github.ryuuseiakira.locket.patches.shared.hermes.HbcOpcodes.OP_TRY_GET_BY_ID
import io.github.ryuuseiakira.locket.patches.shared.hermes.HbcOpcodes.OP_TRY_GET_BY_ID_LONG
import io.github.ryuuseiakira.locket.patches.shared.hermes.HbcOpcodes.OP_TRY_PUT_BY_ID
import io.github.ryuuseiakira.locket.patches.shared.hermes.HbcOpcodes.OP_TRY_PUT_BY_ID_LONG

internal data class GetByIdMatch(
    val dstReg: Int,
    val objReg: Int,
    val cacheIdx: Int,
    val stringId: Int,
    val idOffset: Int,
    val idWidth: Int,
    val len: Int,
)

internal data class StoreEnvMatch(val envReg: Int, val slot: Int, val valReg: Int, val len: Int)

internal data class PutByIdMatch(
    val objReg: Int,
    val valReg: Int,
    val cacheIdx: Int,
    val stringId: Int,
    val len: Int,
)

internal data class PutNewOwnMatch(
    val objReg: Int,
    val valReg: Int,
    val stringId: Int,
    val idOffset: Int,
    val idWidth: Int,
    val len: Int,
)

internal data class ClosureMatch(
    val dstReg: Int,
    val envReg: Int,
    val funcIdx: Int,
    val isGenerator: Boolean,
    val len: Int,
)

internal data class JumpMatch(
    val isLong: Boolean,
    val origRel: Int,
    val targetRelPc: Int,
    val len: Int,
)

internal class LoadEnvMatch(
    val dstReg: Int,
    val envReg: Int,
    val slot: Int,
    val len: Int,
)

internal class CallMatch(
    val dstReg: Int,
    val calleeReg: Int,
    val argRegs: IntArray,
    val len: Int,
)

/**
 * Stateless instruction decoding, pattern matching, and CFG liveness helpers operating on a
 * function's standalone bytecode array (`ByteArray` sliced from [HbcDocument]).
 */
internal object HbcDecoder {

    fun decodeGetById(code: ByteArray, pos: Int, codeEnd: Int = code.size): GetByIdMatch? {
        val end = minOf(codeEnd, code.size)
        if (pos < 0 || pos >= end) return null
        return when (code[pos]) {
            OP_GET_BY_ID_SHORT -> if (pos + 5 <= end) {
                GetByIdMatch(
                    dstReg = code[pos + 1].toInt() and 0xff,
                    objReg = code[pos + 2].toInt() and 0xff,
                    cacheIdx = code[pos + 3].toInt() and 0xff,
                    stringId = code[pos + 4].toInt() and 0xff,
                    idOffset = pos + 4,
                    idWidth = 1,
                    len = 5,
                )
            } else null
            OP_GET_BY_ID, OP_TRY_GET_BY_ID -> if (pos + 6 <= end) {
                GetByIdMatch(
                    dstReg = code[pos + 1].toInt() and 0xff,
                    objReg = code[pos + 2].toInt() and 0xff,
                    cacheIdx = code[pos + 3].toInt() and 0xff,
                    stringId = HbcOpcodes.readU16Le(code, pos + 4),
                    idOffset = pos + 4,
                    idWidth = 2,
                    len = 6,
                )
            } else null
            OP_GET_BY_ID_LONG, OP_TRY_GET_BY_ID_LONG -> if (pos + 8 <= end) {
                GetByIdMatch(
                    dstReg = code[pos + 1].toInt() and 0xff,
                    objReg = code[pos + 2].toInt() and 0xff,
                    cacheIdx = code[pos + 3].toInt() and 0xff,
                    stringId = HbcOpcodes.readU32Le(code, pos + 4).toInt(),
                    idOffset = pos + 4,
                    idWidth = 4,
                    len = 8,
                )
            } else null
            else -> null
        }
    }

    fun decodePutById(code: ByteArray, pos: Int, codeEnd: Int = code.size): PutByIdMatch? {
        val end = minOf(codeEnd, code.size)
        if (pos < 0 || pos >= end) return null
        return when (code[pos]) {
            OP_PUT_BY_ID, OP_TRY_PUT_BY_ID -> if (pos + 6 <= end) {
                PutByIdMatch(
                    objReg = code[pos + 1].toInt() and 0xff,
                    valReg = code[pos + 2].toInt() and 0xff,
                    cacheIdx = code[pos + 3].toInt() and 0xff,
                    stringId = HbcOpcodes.readU16Le(code, pos + 4),
                    len = 6,
                )
            } else null
            OP_PUT_BY_ID_LONG, OP_TRY_PUT_BY_ID_LONG -> if (pos + 8 <= end) {
                PutByIdMatch(
                    objReg = code[pos + 1].toInt() and 0xff,
                    valReg = code[pos + 2].toInt() and 0xff,
                    cacheIdx = code[pos + 3].toInt() and 0xff,
                    stringId = HbcOpcodes.readU32Le(code, pos + 4).toInt(),
                    len = 8,
                )
            } else null
            else -> null
        }
    }

    fun decodePutNewOwnById(code: ByteArray, pos: Int, codeEnd: Int = code.size): PutNewOwnMatch? {
        val end = minOf(codeEnd, code.size)
        if (pos < 0 || pos >= end) return null
        return when (code[pos]) {
            OP_PUT_NEW_OWN_BY_ID_SHORT -> if (pos + 4 <= end) {
                PutNewOwnMatch(
                    objReg = code[pos + 1].toInt() and 0xff,
                    valReg = code[pos + 2].toInt() and 0xff,
                    stringId = code[pos + 3].toInt() and 0xff,
                    idOffset = pos + 3,
                    idWidth = 1,
                    len = 4,
                )
            } else null
            OP_PUT_NEW_OWN_BY_ID, OP_PUT_NEW_OWN_NE_BY_ID -> if (pos + 5 <= end) {
                PutNewOwnMatch(
                    objReg = code[pos + 1].toInt() and 0xff,
                    valReg = code[pos + 2].toInt() and 0xff,
                    stringId = HbcOpcodes.readU16Le(code, pos + 3),
                    idOffset = pos + 3,
                    idWidth = 2,
                    len = 5,
                )
            } else null
            OP_PUT_NEW_OWN_BY_ID_LONG, OP_PUT_NEW_OWN_NE_BY_ID_LONG -> if (pos + 7 <= end) {
                PutNewOwnMatch(
                    objReg = code[pos + 1].toInt() and 0xff,
                    valReg = code[pos + 2].toInt() and 0xff,
                    stringId = HbcOpcodes.readU32Le(code, pos + 3).toInt(),
                    idOffset = pos + 3,
                    idWidth = 4,
                    len = 7,
                )
            } else null
            else -> null
        }
    }

    fun decodeLoadFromEnvironment(code: ByteArray, pos: Int, codeEnd: Int = code.size): LoadEnvMatch? = when (code[pos]) {
        OP_LOAD_FROM_ENVIRONMENT -> if (pos + 4 <= codeEnd) {
            LoadEnvMatch(
                dstReg = code[pos + 1].toInt() and 0xff,
                envReg = code[pos + 2].toInt() and 0xff,
                slot = code[pos + 3].toInt() and 0xff,
                len = 4,
            )
        } else null
        OP_LOAD_FROM_ENVIRONMENT_L -> if (pos + 5 <= codeEnd) {
            LoadEnvMatch(
                dstReg = code[pos + 1].toInt() and 0xff,
                envReg = code[pos + 2].toInt() and 0xff,
                slot = HbcOpcodes.readU16Le(code, pos + 3),
                len = 5,
            )
        } else null
        else -> null
    }

    fun decodeCreateClosure(
        code: ByteArray,
        pos: Int,
        codeEnd: Int = code.size,
        generatorsOnly: Boolean? = null,
    ): ClosureMatch? {
        val m = when (code[pos]) {
            OP_CREATE_CLOSURE, OP_CREATE_ASYNC_CLOSURE -> if (pos + 5 <= codeEnd) {
                ClosureMatch(code[pos + 1].toInt() and 0xff, code[pos + 2].toInt() and 0xff, HbcOpcodes.readU16Le(code, pos + 3), false, 5)
            } else null
            OP_CREATE_CLOSURE_LONG_INDEX, OP_CREATE_ASYNC_CLOSURE_LONG_INDEX -> if (pos + 7 <= codeEnd) {
                ClosureMatch(code[pos + 1].toInt() and 0xff, code[pos + 2].toInt() and 0xff, HbcOpcodes.readU32Le(code, pos + 3).toInt(), false, 7)
            } else null
            OP_CREATE_GENERATOR_CLOSURE, OP_CREATE_GENERATOR -> if (pos + 5 <= codeEnd) {
                ClosureMatch(code[pos + 1].toInt() and 0xff, code[pos + 2].toInt() and 0xff, HbcOpcodes.readU16Le(code, pos + 3), true, 5)
            } else null
            OP_CREATE_GENERATOR_CLOSURE_LONG_INDEX, OP_CREATE_GENERATOR_LONG_INDEX -> if (pos + 7 <= codeEnd) {
                ClosureMatch(code[pos + 1].toInt() and 0xff, code[pos + 2].toInt() and 0xff, HbcOpcodes.readU32Le(code, pos + 3).toInt(), true, 7)
            } else null
            else -> null
        } ?: return null
        if (generatorsOnly != null && m.isGenerator != generatorsOnly) return null
        return m
    }

    fun decodeCall(code: ByteArray, pos: Int, codeEnd: Int = code.size): CallMatch? = when (code[pos]) {
        OP_CALL -> if (pos + 4 <= codeEnd) {
            CallMatch(code[pos + 1].toInt() and 0xff, code[pos + 2].toInt() and 0xff, IntArray(0), 4)
        } else null
        OP_CALL1 -> if (pos + 4 <= codeEnd) {
            CallMatch(code[pos + 1].toInt() and 0xff, code[pos + 2].toInt() and 0xff, intArrayOf(code[pos + 3].toInt() and 0xff), 4)
        } else null
        OP_CALL_DIRECT -> if (pos + 5 <= codeEnd) {
            CallMatch(code[pos + 1].toInt() and 0xff, -1, IntArray(0), 5)
        } else null
        OP_CALL2 -> if (pos + 5 <= codeEnd) {
            CallMatch(
                code[pos + 1].toInt() and 0xff,
                code[pos + 2].toInt() and 0xff,
                intArrayOf(code[pos + 3].toInt() and 0xff, code[pos + 4].toInt() and 0xff),
                5,
            )
        } else null
        OP_CALL3 -> if (pos + 6 <= codeEnd) {
            CallMatch(
                code[pos + 1].toInt() and 0xff,
                code[pos + 2].toInt() and 0xff,
                intArrayOf(code[pos + 3].toInt() and 0xff, code[pos + 4].toInt() and 0xff, code[pos + 5].toInt() and 0xff),
                6,
            )
        } else null
        OP_CALL4 -> if (pos + 7 <= codeEnd) {
            CallMatch(
                code[pos + 1].toInt() and 0xff,
                code[pos + 2].toInt() and 0xff,
                intArrayOf(
                    code[pos + 3].toInt() and 0xff,
                    code[pos + 4].toInt() and 0xff,
                    code[pos + 5].toInt() and 0xff,
                    code[pos + 6].toInt() and 0xff,
                ),
                7,
            )
        } else null
        OP_CALL_LONG -> if (pos + 7 <= codeEnd) {
            CallMatch(code[pos + 1].toInt() and 0xff, code[pos + 2].toInt() and 0xff, IntArray(0), 7)
        } else null
        OP_CALL_DIRECT_LONG_INDEX -> if (pos + 7 <= codeEnd) {
            CallMatch(code[pos + 1].toInt() and 0xff, -1, IntArray(0), 7)
        } else null
        else -> null
    }

    fun decodeJump(code: ByteArray, pos: Int, codeEnd: Int = code.size): JumpMatch? {
        val op = code[pos].toInt() and 0xff
        if (op !in 0x8e..0xbf) return null
        val len = HbcOpcodes.OPCODE_LENGTHS[op]
        if (pos + len > codeEnd) return null
        val isLong = (op and 1) == 1
        val rel = if (isLong) HbcOpcodes.readI32Le(code, pos + 1) else code[pos + 1].toInt()
        return JumpMatch(isLong = isLong, origRel = rel, targetRelPc = pos + rel, len = len)
    }

    /** Returns string ID referenced by an instruction at [pos], if it carries a string/identifier operand. */
    fun extractStringId(code: ByteArray, pos: Int, codeEnd: Int = code.size): Int? = when (code[pos]) {
        OP_DECLARE_GLOBAL_VAR, OP_THROW_IF_HAS_RESTRICTED_GLOBAL_PROPERTY ->
            if (pos + 5 <= codeEnd) HbcOpcodes.readU32Le(code, pos + 1).toInt() else null
        OP_GET_BY_ID_SHORT -> if (pos + 5 <= codeEnd) code[pos + 4].toInt() and 0xff else null
        OP_GET_BY_ID, OP_TRY_GET_BY_ID, OP_PUT_BY_ID, OP_TRY_PUT_BY_ID ->
            if (pos + 6 <= codeEnd) HbcOpcodes.readU16Le(code, pos + 4) else null
        OP_GET_BY_ID_LONG, OP_TRY_GET_BY_ID_LONG, OP_PUT_BY_ID_LONG, OP_TRY_PUT_BY_ID_LONG ->
            if (pos + 8 <= codeEnd) HbcOpcodes.readU32Le(code, pos + 4).toInt() else null
        OP_PUT_NEW_OWN_BY_ID_SHORT -> if (pos + 4 <= codeEnd) code[pos + 3].toInt() and 0xff else null
        OP_PUT_NEW_OWN_BY_ID, OP_PUT_NEW_OWN_NE_BY_ID, OP_DEL_BY_ID ->
            if (pos + 5 <= codeEnd) HbcOpcodes.readU16Le(code, pos + 3) else null
        OP_PUT_NEW_OWN_BY_ID_LONG, OP_PUT_NEW_OWN_NE_BY_ID_LONG, OP_DEL_BY_ID_LONG ->
            if (pos + 7 <= codeEnd) HbcOpcodes.readU32Le(code, pos + 3).toInt() else null
        OP_LOAD_CONST_STRING -> if (pos + 4 <= codeEnd) HbcOpcodes.readU16Le(code, pos + 2) else null
        OP_LOAD_CONST_STRING_LONG_INDEX -> if (pos + 6 <= codeEnd) HbcOpcodes.readU32Le(code, pos + 2).toInt() else null
        else -> null
    }

    /** Returns the string ID if the instruction requires `StringKind::Identifier` in Hermes VM. */
    fun extractRequiredIdentifierId(code: ByteArray, pos: Int, codeEnd: Int = code.size): Int? = when (code[pos]) {
        OP_DECLARE_GLOBAL_VAR,
        OP_THROW_IF_HAS_RESTRICTED_GLOBAL_PROPERTY,
        OP_GET_BY_ID_SHORT,
        OP_GET_BY_ID,
        OP_GET_BY_ID_LONG,
        OP_TRY_GET_BY_ID,
        OP_TRY_GET_BY_ID_LONG,
        OP_PUT_BY_ID,
        OP_PUT_BY_ID_LONG,
        OP_TRY_PUT_BY_ID,
        OP_TRY_PUT_BY_ID_LONG,
        OP_PUT_NEW_OWN_BY_ID_SHORT,
        OP_PUT_NEW_OWN_BY_ID,
        OP_PUT_NEW_OWN_BY_ID_LONG,
        OP_PUT_NEW_OWN_NE_BY_ID,
        OP_PUT_NEW_OWN_NE_BY_ID_LONG,
        OP_DEL_BY_ID,
        OP_DEL_BY_ID_LONG,
        -> extractStringId(code, pos, codeEnd)
        else -> null
    }

    fun matchGetById(code: ByteArray, pos: Int, expectedId: Int, codeEnd: Int = code.size): Int {
        val m = decodeGetById(code, pos, codeEnd) ?: return 0
        return if (m.stringId == expectedId) m.len else 0
    }

    /** Decodes all 4 Hermes environment store opcodes (`Store[NP]ToEnvironment[L]`, `0x2a..0x2d`). */
    fun decodeStoreEnv(code: ByteArray, pos: Int, codeEnd: Int = code.size): StoreEnvMatch? = when (code[pos]) {
        OP_STORE_TO_ENVIRONMENT, OP_STORE_NP_TO_ENVIRONMENT -> if (pos + 4 <= codeEnd) {
            StoreEnvMatch(
                envReg = code[pos + 1].toInt() and 0xff,
                slot = code[pos + 2].toInt() and 0xff,
                valReg = code[pos + 3].toInt() and 0xff,
                len = 4,
            )
        } else null
        OP_STORE_TO_ENVIRONMENT_L, OP_STORE_NP_TO_ENVIRONMENT_L -> if (pos + 5 <= codeEnd) {
            StoreEnvMatch(
                envReg = code[pos + 1].toInt() and 0xff,
                slot = HbcOpcodes.readU16Le(code, pos + 2),
                valReg = code[pos + 4].toInt() and 0xff,
                len = 5,
            )
        } else null
        else -> null
    }

    /** Reads the string table ID from `LoadConstString[LongIndex]` at [pos], or `null` otherwise. */
    fun readLoadConstStringId(code: ByteArray, pos: Int, codeEnd: Int = code.size): Int? {
        val end = minOf(codeEnd, code.size)
        if (pos < 0 || pos >= end) return null
        return when (code[pos]) {
            OP_LOAD_CONST_STRING -> if (pos + 4 <= end) HbcOpcodes.readU16Le(code, pos + 2) else null
            OP_LOAD_CONST_STRING_LONG_INDEX -> if (pos + 6 <= end) HbcOpcodes.readI32Le(code, pos + 2) else null
            else -> null
        }
    }

    /** Matches `LoadConstString[LongIndex]` at [pos] for [expectedId]. */
    fun matchLoadConstString(code: ByteArray, pos: Int, expectedId: Int, codeEnd: Int = code.size): Int? = when (code[pos]) {
        OP_LOAD_CONST_STRING -> if (pos + 4 <= codeEnd && HbcOpcodes.readU16Le(code, pos + 2) == expectedId) 4 else null
        OP_LOAD_CONST_STRING_LONG_INDEX -> if (pos + 6 <= codeEnd && HbcOpcodes.readU32Le(code, pos + 2).toInt() == expectedId) 6 else null
        else -> null
    }

    fun containsAllStringRefs(
        code: ByteArray,
        requiredIds: List<Int>,
        startOff: Int = 0,
        endOff: Int = code.size,
    ): Boolean {
        val count = requiredIds.size
        if (count == 0) return true
        if (count <= 64) {
            var remainingMask = if (count == 64) -1L else (1L shl count) - 1L
            var pos = startOff
            while (pos < endOff && remainingMask != 0L) {
                val strId = extractStringId(code, pos, endOff)
                if (strId != null) {
                    for (i in 0 until count) {
                        val bit = 1L shl i
                        if ((remainingMask and bit) != 0L && requiredIds[i] == strId) {
                            remainingMask = remainingMask and bit.inv()
                        }
                    }
                }
                pos += HbcOpcodes.stepInstruction(code, pos, endOff)
            }
            return remainingMask == 0L
        }
        val remaining = requiredIds.toHashSet()
        var pos = startOff
        while (pos < endOff && remaining.isNotEmpty()) {
            val strId = extractStringId(code, pos, endOff)
            if (strId != null) remaining.remove(strId)
            pos += HbcOpcodes.stepInstruction(code, pos, endOff)
        }
        return remaining.isEmpty()
    }

    fun containsAllStringRefs(doc: HbcDocument, fn: FunctionMeta, requiredIds: List<Int>): Boolean =
        doc.containsAllStringRefs(fn, requiredIds)

    fun containsStackTopCallOp(code: ByteArray): Boolean {
        var pos = 0
        while (pos < code.size) {
            if (HbcOpcodes.isStackTopCallOpcode(code[pos])) return true
            pos += HbcOpcodes.stepInstruction(code, pos, code.size)
        }
        return false
    }

    fun findGeneratorResumeOffset(code: ByteArray): Int {
        if (code.size < 12 || code[0] != OP_START_GENERATOR) return -1
        var pos = 1
        while (pos < code.size && (code[pos] == OP_LOAD_PARAM || code[pos] == OP_LOAD_PARAM_LONG)) {
            val step = HbcOpcodes.stepInstruction(code, pos, code.size)
            if (step <= 0 || pos + step > code.size) return -1
            pos += step
        }
        return if (pos + 3 <= code.size && code[pos] == OP_RESUME_GENERATOR) pos else -1
    }

    fun generatorPostResumeOffset(code: ByteArray): Int {
        val resumePos = findGeneratorResumeOffset(code)
        if (resumePos < 0) return -1
        val afterResume = resumePos + 3
        if (afterResume >= code.size) return -1
        val afterBranch = when (code[afterResume]) {
            OP_JMP_TRUE -> if (afterResume + 3 <= code.size) afterResume + 3 else return -1
            OP_JMP_TRUE_LONG -> if (afterResume + 6 <= code.size) afterResume + 6 else return -1
            else -> return -1
        }
        return if (afterBranch + 5 <= code.size) afterBranch else -1
    }

    fun maxUsedReadCacheIndex(code: ByteArray): Int {
        var maxCache = -1
        var pos = 0
        while (pos < code.size) {
            val g = decodeGetById(code, pos)
            if (g != null && g.cacheIdx > maxCache) maxCache = g.cacheIdx
            pos += HbcOpcodes.stepInstruction(code, pos, code.size)
        }
        return maxCache
    }

    fun maxUsedLocalRegister(code: ByteArray): Int {
        var maxReg = -1
        var pos = 0
        while (pos < code.size) {
            val access = HbcOpcodes.instructionRegAccess(code, pos, code.size)
            for (r in access.writes) if (r > maxReg) maxReg = r
            for (r in access.reads) if (r > maxReg) maxReg = r
            pos += HbcOpcodes.stepInstruction(code, pos, code.size)
        }
        return maxReg
    }

    fun hasBranchIntoRange(code: ByteArray, startRel: Int, endRel: Int): Boolean {
        var pos = 0
        while (pos < code.size) {
            val jmp = decodeJump(code, pos)
            if (jmp != null && jmp.targetRelPc in startRel until endRel) return true
            pos += HbcOpcodes.stepInstruction(code, pos, code.size)
        }
        return false
    }

    fun collectChildClosures(code: ByteArray, generatorsOnly: Boolean?): List<Int> {
        val out = ArrayList<Int>()
        var pos = 0
        while (pos < code.size) {
            val closure = decodeCreateClosure(code, pos, generatorsOnly = generatorsOnly)
            if (closure != null) out.add(closure.funcIdx)
            pos += HbcOpcodes.stepInstruction(code, pos, code.size)
        }
        return out
    }

    fun isJGreaterWithReg(code: ByteArray, pos: Int, reg: Int): Boolean = when (code[pos]) {
        OP_JGREATER -> pos + 4 <= code.size && ((code[pos + 2].toInt() and 0xff) == reg || (code[pos + 3].toInt() and 0xff) == reg)
        OP_JGREATER_LONG -> pos + 7 <= code.size && ((code[pos + 5].toInt() and 0xff) == reg || (code[pos + 6].toInt() and 0xff) == reg)
        else -> false
    }

    fun findDeadLocalRegister(
        code: ByteArray,
        hasExceptionHandlers: Boolean,
        fromRelPc: Int,
        maxLocalRegs: Int,
        excluded: Set<Int>,
        frameSize: Int,
    ): Int {
        val roots = ArrayList<Int>(4)
        roots.add(fromRelPc)
        if (hasExceptionHandlers) {
            var scan = 0
            while (scan < code.size) {
                if (code[scan] == OP_CATCH) roots.add(scan)
                scan += HbcOpcodes.stepInstruction(code, scan, code.size)
            }
        }
        for (candidate in (maxLocalRegs - 1) downTo 0) {
            if (candidate in excluded) continue
            if (!canReadBeforeWrite(code, roots, candidate, frameSize)) return candidate
        }
        throw IllegalArgumentException("No dead scratch register available below $maxLocalRegs.")
    }

    fun canReadBeforeWrite(
        code: ByteArray,
        roots: List<Int>,
        targetReg: Int,
        frameSize: Int,
    ): Boolean {
        val visited = HashSet<Int>()
        val queue = ArrayDeque<Int>()
        for (root in roots) {
            if (root in 0 until code.size && visited.add(root)) queue.addLast(root)
        }
        while (queue.isNotEmpty()) {
            val pc = queue.removeFirst()
            if (pc !in 0 until code.size) continue
            val access = HbcOpcodes.instructionRegAccess(code, pc, code.size, frameSize)
            if (targetReg in access.reads) return true
            if (targetReg in access.writes) continue

            val op = code[pc].toInt() and 0xff
            val len = HbcOpcodes.stepInstruction(code, pc, code.size)
            val jmp = decodeJump(code, pc)
            if (jmp != null) {
                if (jmp.targetRelPc in 0 until code.size && visited.add(jmp.targetRelPc)) {
                    queue.addLast(jmp.targetRelPc)
                }
                if (op != 0x8e && op != 0x8f) {
                    val next = pc + len
                    if (next in 0 until code.size && visited.add(next)) queue.addLast(next)
                }
            } else if (op != (OP_RET.toInt() and 0xff) && op != (OP_THROW.toInt() and 0xff) && op != 0x00) {
                val next = pc + len
                if (next in 0 until code.size && visited.add(next)) queue.addLast(next)
            }
        }
        return false
    }

    fun findUnusedRegistersInRange(
        code: ByteArray,
        hasExceptionHandlers: Boolean,
        fromRelPc: Int,
        maxLocalRegs: Int,
        count: Int,
        excluded: Set<Int>,
        frameSize: Int,
    ): List<Int> {
        val roots = ArrayList<Int>(4)
        roots.add(fromRelPc)
        if (hasExceptionHandlers) {
            var scan = 0
            while (scan < code.size) {
                if (code[scan] == OP_CATCH) roots.add(scan)
                scan += HbcOpcodes.stepInstruction(code, scan, code.size)
            }
        }
        val result = ArrayList<Int>(count)
        for (candidate in (maxLocalRegs - 1) downTo 0) {
            if (candidate in excluded) continue
            if (!canReadBeforeWrite(code, roots, candidate, frameSize)) {
                result.add(candidate)
                if (result.size == count) return result
            }
        }
        throw IllegalArgumentException("Expected $count dead registers below $maxLocalRegs, found ${result.size}.")
    }
}
