package io.github.jordanwoodson.patches.kick.shared

import io.github.jordanwoodson.patches.kick.shared.Constants.KICK_VERSION
import io.github.jordanwoodson.patches.shared.hermes.HermesFormat
import io.github.jordanwoodson.patches.shared.hermes.hexBytes
import io.github.jordanwoodson.patches.shared.hermes.HermesBundle as SharedHermesBundle
import io.github.jordanwoodson.patches.shared.hermes.HermesOp as Op

/**
 * Kick's React Native bundle: Hermes Static v99, and the one file with [SOURCE_SHA256]. Finding code, the
 * equal-length edits, their safety checks and the manifest are patches/shared/hermes/HermesBundle.kt,
 * which Twitch's bundle uses too; this names Kick's version and bundle and keeps the names the Kick
 * patches import. No disassembled JavaScript is compiled, and no table, function or branch is relocated.
 */
internal class HermesBundle(input: ByteArray) : SharedHermesBundle(
    input,
    HermesFormat.V99,
    app = "Kick",
    manifestFormat = 2,
    sourceSha256 = SOURCE_SHA256,
    unrecognized = "unrecognized Kick ${KICK_VERSION} bundle",
) {
    /** [metroModule] for exports that may be set through a helper, which is most of Kick's. */
    fun metroModule(exports: List<String>): Int = metroModule(exports, direct = false)

    /** The shared class's constants under the name the Kick patches import. */
    typealias Constant = SharedHermesBundle.Constant

    companion object {
        /** The bundle of the supported Kick version. bin/hermes-pin rewrites it; the tests read it from here. */
        const val SOURCE_SHA256 = "977045626c1bfc171d08fbaa519cf5a1150cab03e89c4eba7891ad3a47e56bde"
    }
}

/* The shared classes under the names the Kick patches and probes use. */
internal typealias HermesFunction = io.github.jordanwoodson.patches.shared.hermes.HermesFunction
internal typealias HermesEdit = io.github.jordanwoodson.patches.shared.hermes.HermesEdit
internal typealias HermesInstruction = io.github.jordanwoodson.patches.shared.hermes.HermesInstruction
internal typealias HermesLiteral = io.github.jordanwoodson.patches.shared.hermes.HermesLiteral
internal typealias HermesLiteralValue = io.github.jordanwoodson.patches.shared.hermes.HermesLiteralValue

/**
 * The opcodes the Kick patches match or write, under the name they import them by. Kick's bundle is v99,
 * whose numbers the shared [Op] uses, so these are both an instruction's `opcode` and its `op`.
 */
internal object HermesOp {
    const val UNREACHABLE = Op.UNREACHABLE
    const val NEW_OBJECT_WITH_BUFFER = Op.NEW_OBJECT_WITH_BUFFER
    const val NEW_OBJECT_WITH_BUFFER_LONG = Op.NEW_OBJECT_WITH_BUFFER_LONG
    const val NEW_OBJECT_WITH_BUFFER_AND_PARENT = Op.NEW_OBJECT_WITH_BUFFER_AND_PARENT
    const val NEW_OBJECT = Op.NEW_OBJECT
    const val NEW_ARRAY_WITH_BUFFER = Op.NEW_ARRAY_WITH_BUFFER
    const val NEW_ARRAY_WITH_BUFFER_LONG = Op.NEW_ARRAY_WITH_BUFFER_LONG
    const val MOV = Op.MOV
    const val EQ = Op.EQ
    const val STRICT_EQ = Op.STRICT_EQ
    const val MOD = Op.MOD
    const val SUB = Op.SUB
    const val GET_PARENT_ENVIRONMENT = Op.GET_PARENT_ENVIRONMENT
    const val STORE_TO_ENVIRONMENT = Op.STORE_TO_ENVIRONMENT
    const val LOAD_FROM_ENVIRONMENT = Op.LOAD_FROM_ENVIRONMENT
    const val GET_BY_ID_SHORT = Op.GET_BY_ID_SHORT
    const val GET_BY_ID = Op.GET_BY_ID
    const val PUT_BY_ID_STRICT = Op.PUT_BY_ID_STRICT
    const val PUT_OWN_BY_SLOT_IDX = Op.PUT_OWN_BY_SLOT_IDX
    const val DEFINE_OWN_IN_DENSE_ARRAY = Op.DEFINE_OWN_IN_DENSE_ARRAY
    const val GET_BY_INDEX = Op.GET_BY_INDEX
    const val PUT_BY_VAL_STRICT = Op.PUT_BY_VAL_STRICT
    const val CALL1 = Op.CALL1
    const val CALL2 = Op.CALL2
    const val CALL3 = Op.CALL3
    const val CREATE_CLOSURE = Op.CREATE_CLOSURE
    const val CREATE_CLOSURE_LONG_INDEX = Op.CREATE_CLOSURE_LONG_INDEX
    const val LOAD_PARAM = Op.LOAD_PARAM
    const val LOAD_CONST_INT = Op.LOAD_CONST_INT
    const val RET = Op.RET
    const val LOAD_CONST_UINT8 = Op.LOAD_CONST_UINT8
    const val LOAD_CONST_STRING = Op.LOAD_CONST_STRING
    const val LOAD_CONST_STRING_LONG_INDEX = Op.LOAD_CONST_STRING_LONG_INDEX
    const val LOAD_CONST_UNDEFINED = Op.LOAD_CONST_UNDEFINED
    const val LOAD_CONST_NULL = Op.LOAD_CONST_NULL
    const val LOAD_CONST_TRUE = Op.LOAD_CONST_TRUE
    const val LOAD_CONST_FALSE = Op.LOAD_CONST_FALSE
    const val LOAD_CONST_ZERO = Op.LOAD_CONST_ZERO
    const val CREATE_REG_EXP = Op.CREATE_REG_EXP
    const val UINT_SWITCH = Op.UINT_SWITCH
    const val STRING_SWITCH = Op.STRING_SWITCH
    const val ITERATOR_NEXT = Op.ITERATOR_NEXT
    const val JMP_TRUE = Op.JMP_TRUE
    const val JMP_TRUE_LONG = Op.JMP_TRUE_LONG
    const val JMP_FALSE = Op.JMP_FALSE
    const val J_LESS = Op.J_LESS
    const val J_NOT_LESS_EQUAL = Op.J_NOT_LESS_EQUAL
    const val J_NOT_GREATER = Op.J_NOT_GREATER
    const val J_STRICT_EQUAL = Op.J_STRICT_EQUAL
}

internal fun hex(value: String): ByteArray = hexBytes(value, "Kick")
