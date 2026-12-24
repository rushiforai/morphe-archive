package io.github.jordanwoodson.patches.shared.hermes

/**
 * What differs between the Hermes Static bytecode versions the apps ship: the opcode numbering with each
 * instruction's length, and the size of the large function header. Everything else [HermesBundle] reads
 * (file header, tables, small function headers, serialized literals, exception tables, switch tables) is
 * the same in both. Format reference:
 * https://github.com/facebook/hermes/blob/static_h/include/hermes/BCGen/HBC/BytecodeFileFormat.h
 * Opcode reference: the same branch's BytecodeList.def. Older Hermes main has a different layout.
 */
internal class HermesFormat private constructor(
    /** The bytecode version in the file header. */
    val version: Int,
    /** Byte length of each instruction, by this version's opcode, in base 36. */
    private val lengths: String,
    /** Bytes of a large function header, which ends in the flags byte; the exception table follows it. */
    val largeHeaderSize: Int,
    /** This version's opcode as its [HermesOp] number. */
    private val named: (Int) -> Int,
) {
    private val ops = IntArray(lengths.length) { named(it) }
    private val opcodes = ops.withIndex().associate { (opcode, op) -> op to opcode }

    /** How many opcodes the version has. */
    val opcodeCount: Int get() = lengths.length

    /** The byte length of the instruction with [opcode], or null when the version has no such opcode. */
    fun length(opcode: Int): Int? = if (opcode in lengths.indices) lengths[opcode].digitToInt(36) else null

    /** [opcode] of this version as its [HermesOp] number, which is the same in every version; -1 for no opcode. */
    fun op(opcode: Int): Int = if (opcode in ops.indices) ops[opcode] else -1

    /** This version's opcode for [op], a [HermesOp] number: the byte to match or write. */
    fun opcode(op: Int): Int = opcodes[op] ?: throw IllegalArgumentException("Hermes v$version has no opcode for HermesOp $op")

    override fun toString() = "Hermes v$version"

    companion object {
        /**
         * Kick's. Lengths generated from hermes-dec 0.1.7's hbc99 definitions (BytecodeList.def of the
         * static_h branch): 220 opcodes, Unreachable (0) through JmpBuiltinIsNotLong (219). [HermesOp]
         * uses this version's numbers.
         */
        val V99 = HermesFormat(
            99,
            "16abc238a4434433393333444444444444444444444444334455343454545223367556896866886688474768474554454465" +
                "45565644455675747322423321136879574543636a464622222232333336443223eii5734332536363684747474747474747" +
                "47474747474747474747",
            largeHeaderSize = 36,
        ) { it }

        /**
         * Twitch's. Lengths generated from hermes-dec 0.1.7's hbc98 definitions: 219 opcodes, Unreachable
         * (0) through JmpBuiltinIsNotLong (218). Against v99 it has no NewTypedObjectWithBuffer (v99's 4)
         * and no ToUint32 (v99's 0x9d), which shifts the opcodes after each by one, and it has
         * CacheNewObject (15), which v99 dropped together with a byte of the large function header.
         */
        val V98 = HermesFormat(
            98,
            "16ab238a4434433839333344444444444444444444444433445534345454522336755689686688668847476847455445" +
                "446545565644455675747322423321136879574543636a46462222223233336443223eii573433253636368474747474" +
                "747474747474747474747474747",
            largeHeaderSize = 37,
        ) { opcode ->
            when {
                opcode < 0x04 -> opcode
                opcode < 0x0f -> opcode + 1
                opcode == 0x0f -> HermesOp.CACHE_NEW_OBJECT
                opcode < 0x9d -> opcode
                else -> opcode + 1
            }
        }

        init {
            // The same instruction has the same operands in both versions, so the same length: a slip in
            // either table or in the renumbering shows here, before anything is decoded with it.
            for (opcode in 0 until V98.opcodeCount) {
                val op = V98.op(opcode)
                check(op == HermesOp.CACHE_NEW_OBJECT || V98.length(opcode) == V99.length(op)) {
                    "Hermes v98 opcode $opcode and v99 opcode $op differ in length"
                }
            }
        }
    }
}

/**
 * Hermes instructions by name, numbered as in v99, the newest version here (BytecodeList.def of the
 * static_h branch). These are Kick's opcodes as they are; Twitch's bundle is v98, where the opcodes
 * from 0x04 to 0x0f and from 0x9d on differ: [HermesInstruction.op] is an instruction under these
 * numbers whatever the version, and [HermesFormat.opcode] the byte a version writes for one.
 */
internal object HermesOp {
    const val UNREACHABLE = 0x00
    const val NEW_OBJECT_WITH_BUFFER = 0x01
    const val NEW_OBJECT_WITH_BUFFER_LONG = 0x02
    const val NEW_OBJECT_WITH_BUFFER_AND_PARENT = 0x03
    const val NEW_OBJECT = 0x05
    const val NEW_ARRAY_WITH_BUFFER = 0x07
    const val NEW_ARRAY_WITH_BUFFER_LONG = 0x08
    const val NEW_ARRAY = 0x09
    const val MOV = 0x10
    const val EQ = 0x16
    const val STRICT_EQ = 0x17
    const val MOD = 0x25
    const val SUB = 0x26
    const val GET_PARENT_ENVIRONMENT = 0x34
    const val STORE_TO_ENVIRONMENT = 0x37
    const val LOAD_FROM_ENVIRONMENT = 0x3b
    const val GET_GLOBAL_OBJECT = 0x3d
    const val CREATE_FUNCTION_ENVIRONMENT = 0x40
    const val CREATE_TOP_LEVEL_ENVIRONMENT = 0x41
    const val GET_BY_ID_SHORT = 0x44
    const val GET_BY_ID = 0x45
    const val GET_BY_ID_LONG = 0x46
    const val TRY_GET_BY_ID = 0x48
    const val TRY_GET_BY_ID_LONG = 0x49
    const val PUT_BY_ID_LOOSE = 0x4a
    const val PUT_BY_ID_STRICT = 0x4b
    const val PUT_OWN_BY_SLOT_IDX = 0x52
    const val DEFINE_OWN_IN_DENSE_ARRAY = 0x5a
    const val GET_BY_INDEX = 0x5e
    const val PUT_BY_VAL_STRICT = 0x61
    const val CALL1 = 0x6c
    const val CALL2 = 0x6e
    const val CALL3 = 0x6f
    const val CALL4 = 0x70
    const val RET = 0x76
    const val CATCH = 0x77
    const val CREATE_CLOSURE = 0x84
    const val CREATE_CLOSURE_LONG_INDEX = 0x85
    const val LOAD_PARAM = 0x89
    const val LOAD_CONST_UINT8 = 0x8b
    const val LOAD_CONST_INT = 0x8c
    const val LOAD_CONST_DOUBLE = 0x8d
    const val LOAD_CONST_STRING = 0x90
    const val LOAD_CONST_STRING_LONG_INDEX = 0x91
    const val LOAD_CONST_UNDEFINED = 0x93
    const val LOAD_CONST_NULL = 0x94
    const val LOAD_CONST_TRUE = 0x95
    const val LOAD_CONST_FALSE = 0x96
    const val LOAD_CONST_ZERO = 0x97
    const val LOAD_THIS_NS = 0x99
    const val CREATE_REG_EXP = 0xa6
    const val UINT_SWITCH = 0xa7
    const val STRING_SWITCH = 0xa8
    const val ITERATOR_NEXT = 0xac
    /** The first jump. Every instruction from here to [JMP_BUILTIN_IS_NOT_LONG] is one, its target the first operand. */
    const val JMP = 0xaf
    const val JMP_TRUE = 0xb1
    const val JMP_TRUE_LONG = 0xb2
    const val JMP_FALSE = 0xb3
    const val J_LESS = 0xb8
    const val J_NOT_LESS_EQUAL = 0xc2
    const val J_NOT_GREATER = 0xca
    const val J_STRICT_EQUAL = 0xd4
    const val JMP_BUILTIN_IS_NOT_LONG = 0xdb

    /** v98 only, so outside v99's numbers. */
    const val CACHE_NEW_OBJECT = 0x100
}
