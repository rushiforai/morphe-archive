package io.github.jordanwoodson.patches.shared.hermes

import app.morphe.patcher.patch.PatchException
import io.github.jordanwoodson.patches.shared.hermes.HermesOp.CALL3
import io.github.jordanwoodson.patches.shared.hermes.HermesOp.CALL4
import io.github.jordanwoodson.patches.shared.hermes.HermesOp.CREATE_CLOSURE
import io.github.jordanwoodson.patches.shared.hermes.HermesOp.CREATE_CLOSURE_LONG_INDEX
import io.github.jordanwoodson.patches.shared.hermes.HermesOp.CREATE_FUNCTION_ENVIRONMENT
import io.github.jordanwoodson.patches.shared.hermes.HermesOp.CREATE_TOP_LEVEL_ENVIRONMENT
import io.github.jordanwoodson.patches.shared.hermes.HermesOp.GET_BY_ID
import io.github.jordanwoodson.patches.shared.hermes.HermesOp.GET_BY_ID_LONG
import io.github.jordanwoodson.patches.shared.hermes.HermesOp.GET_BY_ID_SHORT
import io.github.jordanwoodson.patches.shared.hermes.HermesOp.GET_GLOBAL_OBJECT
import io.github.jordanwoodson.patches.shared.hermes.HermesOp.GET_PARENT_ENVIRONMENT
import io.github.jordanwoodson.patches.shared.hermes.HermesOp.JMP
import io.github.jordanwoodson.patches.shared.hermes.HermesOp.JMP_BUILTIN_IS_NOT_LONG
import io.github.jordanwoodson.patches.shared.hermes.HermesOp.JMP_TRUE
import io.github.jordanwoodson.patches.shared.hermes.HermesOp.LOAD_CONST_DOUBLE
import io.github.jordanwoodson.patches.shared.hermes.HermesOp.LOAD_CONST_FALSE
import io.github.jordanwoodson.patches.shared.hermes.HermesOp.LOAD_CONST_INT
import io.github.jordanwoodson.patches.shared.hermes.HermesOp.LOAD_CONST_NULL
import io.github.jordanwoodson.patches.shared.hermes.HermesOp.LOAD_CONST_STRING
import io.github.jordanwoodson.patches.shared.hermes.HermesOp.LOAD_CONST_STRING_LONG_INDEX
import io.github.jordanwoodson.patches.shared.hermes.HermesOp.LOAD_CONST_TRUE
import io.github.jordanwoodson.patches.shared.hermes.HermesOp.LOAD_CONST_UINT8
import io.github.jordanwoodson.patches.shared.hermes.HermesOp.LOAD_CONST_UNDEFINED
import io.github.jordanwoodson.patches.shared.hermes.HermesOp.LOAD_CONST_ZERO
import io.github.jordanwoodson.patches.shared.hermes.HermesOp.LOAD_FROM_ENVIRONMENT
import io.github.jordanwoodson.patches.shared.hermes.HermesOp.LOAD_PARAM
import io.github.jordanwoodson.patches.shared.hermes.HermesOp.LOAD_THIS_NS
import io.github.jordanwoodson.patches.shared.hermes.HermesOp.MOV
import io.github.jordanwoodson.patches.shared.hermes.HermesOp.NEW_ARRAY
import io.github.jordanwoodson.patches.shared.hermes.HermesOp.NEW_ARRAY_WITH_BUFFER
import io.github.jordanwoodson.patches.shared.hermes.HermesOp.NEW_ARRAY_WITH_BUFFER_LONG
import io.github.jordanwoodson.patches.shared.hermes.HermesOp.NEW_OBJECT_WITH_BUFFER
import io.github.jordanwoodson.patches.shared.hermes.HermesOp.NEW_OBJECT_WITH_BUFFER_AND_PARENT
import io.github.jordanwoodson.patches.shared.hermes.HermesOp.NEW_OBJECT_WITH_BUFFER_LONG
import io.github.jordanwoodson.patches.shared.hermes.HermesOp.PUT_BY_ID_LOOSE
import io.github.jordanwoodson.patches.shared.hermes.HermesOp.PUT_BY_ID_STRICT
import io.github.jordanwoodson.patches.shared.hermes.HermesOp.PUT_OWN_BY_SLOT_IDX
import io.github.jordanwoodson.patches.shared.hermes.HermesOp.RET
import io.github.jordanwoodson.patches.shared.hermes.HermesOp.STRING_SWITCH
import io.github.jordanwoodson.patches.shared.hermes.HermesOp.TRY_GET_BY_ID
import io.github.jordanwoodson.patches.shared.hermes.HermesOp.TRY_GET_BY_ID_LONG
import io.github.jordanwoodson.patches.shared.hermes.HermesOp.UINT_SWITCH
import java.nio.charset.StandardCharsets
import java.security.MessageDigest

/**
 * The small part of a Hermes Static bytecode file needed for bounded edits, for every app whose code is a
 * React Native bundle: Twitch (v98) and Kick (v99), each through its own `HermesBundle` in its
 * `shared/Hermes.kt`, which names the [format] and the one bundle the patches are written for. What the
 * versions differ in is in [HermesFormat].
 *
 * It finds code (by function name, by what a function reads and loads, by instruction runs with register
 * flow, by byte patterns) and registers edits. Every edit keeps its byte length, so no table, function or
 * branch moves, and every edit of a function's code passes [requireSafeEdit]. The patched file is the
 * original with the edits a fresh install has on ([preview]); the manifest lists every edit with its
 * original bytes, for the app's runtime loader to switch them and to restore the original exactly.
 * No disassembled JavaScript is compiled here.
 */
internal open class HermesBundle(
    input: ByteArray,
    /** The bytecode version the file must have. */
    val format: HermesFormat,
    /** The app's name, which starts every error. */
    private val app: String,
    /** The manifest format the app's runtime loader reads: 1 has switch edits only, 2 choice edits too. */
    private val manifestFormat: Int,
    /** The SHA-256 the file must have, or null for a file that isn't an app's bundle. */
    private val sourceSha256: String?,
    /** The error for a file with another SHA-256. */
    unrecognized: String,
) {
    protected val bytes = input.copyOf()
    internal val strings: List<String>
    /** The small string table (one 32-bit entry per string: UTF-16 flag, storage offset, length) and the storage. */
    private val stringTable: Int
    private val stringStorage: Int
    private val stringStorageSize: Int
    /** Per string: its storage offset and byte length, whether its table entry holds them (not the overflow table). */
    private val stringOffsets: IntArray
    private val stringByteLengths: IntArray
    private val stringSmall: BooleanArray
    private val stringWide: BooleanArray
    /** Per string: whether it is an identifier (a property name), from the string-kind runs. */
    private val identifiers: BooleanArray
    /** Every function, by ID. Selection goes through [function], [functionUsing], [sequence] and the byte patterns. */
    val functions: List<HermesFunction>
    /** File offset of the literal value buffer, where array and object literals keep their values. */
    val literalStart: Int
    val literalSize: Int
    /**
     * Object literals: their key lists are in the object key buffer, and each NewObjectWithBuffer names a
     * shape (key list offset and property count) in the shape table after it.
     */
    private val keyStart: Int
    private val keySize: Int
    private val shapeTable: Int
    private val shapeCount: Int
    private val changes = mutableListOf<HermesEdit>()
    val edits: List<HermesEdit> get() = changes.toList()

    init {
        ensure(bytes.size >= 148, "truncated header")
        ensure(bytes.copyOfRange(0, 8).contentEquals(hexBytes("c61fbc03c103191f")), "invalid magic")
        ensure(u32(8) == format.version, "expected Hermes v${format.version}")
        ensure(u32(32) == bytes.size, "file length does not match header")
        ensure(digest("SHA-1", bytes.copyOfRange(0, bytes.size - 20))
            .contentEquals(bytes.copyOfRange(bytes.size - 20, bytes.size)), "invalid SHA-1 footer")
        if (sourceSha256 != null) ensure(bytes.sha256() == sourceSha256, unrecognized)
        val functionCount = u32(40)
        val stringCount = u32(52)
        val overflowCount = u32(56)
        val stringStorageSize = u32(60)
        ensure(functionCount in 1..bytes.size / 12, "invalid function count")
        ensure(stringCount in 1..bytes.size / 4, "invalid string count")
        var cursor = checkedEnd(128, functionCount, 12)
        val kindTable = align(cursor)
        cursor = checkedEnd(kindTable, u32(44), 4) // String-kind runs.
        cursor = checkedEnd(align(cursor), u32(48), 4) // Identifier hashes.
        stringTable = align(cursor)
        cursor = checkedEnd(stringTable, stringCount, 4)
        val overflowTable = align(cursor)
        cursor = checkedEnd(overflowTable, overflowCount, 8)
        stringStorage = align(cursor)
        this.stringStorageSize = stringStorageSize
        cursor = checkedEnd(stringStorage, stringStorageSize, 1)
        // Each run is a count (low 31 bits) of strings of one kind, identifiers with the top bit set.
        identifiers = BooleanArray(stringCount)
        var kindCursor = 0
        for (run in 0 until u32(44)) {
            val entry = u32Bits(kindTable + run * 4)
            val count = (entry and 0x7fffffff).toInt()
            ensure(kindCursor + count <= stringCount, "string kinds overrun the string table")
            if (entry and 0x80000000L != 0L) identifiers.fill(true, kindCursor, kindCursor + count)
            kindCursor += count
        }
        ensure(kindCursor == stringCount, "string kinds don't cover the string table")
        stringOffsets = IntArray(stringCount)
        stringByteLengths = IntArray(stringCount)
        stringSmall = BooleanArray(stringCount)
        stringWide = BooleanArray(stringCount)
        strings = List(stringCount) { index ->
            val entry = u32Bits(stringTable + index * 4)
            val utf16 = entry and 1L != 0L
            var offset = ((entry ushr 1) and 0x7fffff).toInt()
            var length = (entry ushr 24).toInt()
            stringSmall[index] = length != 255
            if (length == 255) {
                ensure(offset < overflowCount, "string overflow index outside table")
                length = u32(overflowTable + offset * 8 + 4)
                offset = u32(overflowTable + offset * 8)
            }
            val byteLength = length.toLong() * if (utf16) 2 else 1
            ensure(offset.toLong() + byteLength <= stringStorageSize, "string outside storage")
            stringOffsets[index] = offset
            stringByteLengths[index] = byteLength.toInt()
            stringWide[index] = utf16
            String(bytes, stringStorage + offset, byteLength.toInt(),
                if (utf16) StandardCharsets.UTF_16LE else StandardCharsets.ISO_8859_1)
        }
        literalStart = align(cursor)
        literalSize = u32(80)
        cursor = checkedEnd(literalStart, literalSize, 1)
        keyStart = align(cursor)
        keySize = u32(84)
        cursor = checkedEnd(keyStart, keySize, 1)
        shapeTable = align(cursor)
        shapeCount = u32(88)
        checkedEnd(shapeTable, shapeCount, 8)
        val largeHeader = format.largeHeaderSize
        functions = List(functionCount) { id ->
            val position = 128 + id * 12
            val first = u32Bits(position)
            val second = u32Bits(position + 4)
            val flags = u8(position + 11)
            val large = flags and OVERFLOWED != 0
            val header = if (large) {
                ((first and 0x1ffffff) or (((second ushr 14) and 0xff) shl 24)).toInt()
            } else position
            if (large) checkedEnd(header, largeHeader, 1)
            val offset = if (large) u32(header) else (first and 0x1ffffff).toInt()
            val size = if (large) u32(header + 12) else (second and 0x3fff).toInt()
            val name = if (large) u32(header + 16) else ((second ushr 14) and 0xff).toInt()
            val numbers = if (large) u32(header + 20) else ((second ushr 22) and 31).toInt()
            val nonPointers = if (large) u32(header + 24) else ((second ushr 27) and 31).toInt()
            val frame = if (large) u32(header + 28) else u8(header + 8)
            val actualFlags = if (large) u8(header + largeHeader - 1) else flags
            ensure(name < stringCount, "invalid function name index")
            checkedEnd(offset, size, 1)
            HermesFunction(id, strings[name], offset, bytes.copyOfRange(offset, offset + size),
                frame, numbers, nonPointers, actualFlags, header, large)
        }
    }

    // region Strings and functions

    fun stringId(value: String): Int = strings.indexOf(value).also { ensure(it >= 0, "missing string $value") }

    /** The text of string [id]. */
    fun string(id: Int): String = strings.getOrNull(id) ?: fail("string $id outside the table")

    /**
     * A string's ID as the operand bytes of an instruction pattern, so patterns survive the string
     * table being renumbered between app versions: one byte for the short forms (GetByIdShort),
     * two little-endian bytes for the 16-bit forms (GetById, TryGetById, LoadConstString).
     */
    fun id8(value: String): String = stringId(value).let { id ->
        ensure(id < 256, "$value has no 8-bit string ID")
        "%02x".format(id)
    }

    fun id16(value: String): String = stringId(value).let { id ->
        ensure(id < 65536, "$value has no 16-bit string ID")
        "%02x %02x".format(id and 255, id ushr 8)
    }

    /** The pattern (see [matches]) of the instruction that loads [value] into the register [name] stands for. */
    fun loadsString(name: String, value: String): String = stringId(value).let { id ->
        if (id < 65536) "90 $name ${id16(value)}" else "91 $name " + (0..3).joinToString(" ") { "%02x".format((id ushr (8 * it)) and 255) }
    }

    fun function(name: String): HermesFunction = functions.filter { it.name == name }.singleOrNull()
        ?: fail("expected one function named $name")

    /** Functions with [name] and a body; a generator's wrapper and body share their name. */
    fun functionsNamed(name: String): List<HermesFunction> = functions.filter { it.name == name && it.body.isNotEmpty() }

    /** An anonymous function must be selected by a unique bytecode anchor, never its build-local ID. */
    fun matchingFunction(anchor: ByteArray): HermesFunction {
        ensure(anchor.isNotEmpty(), "empty function anchor")
        return functions.filter { it.body.positions(anchor).isNotEmpty() }.singleOrNull()
            ?: fail("expected one function with bytecode anchor ${anchor.toHex()}")
    }

    /**
     * The one function that reads every property in [reads] (GetById and its variants) and loads every
     * string in [loads], for anonymous functions. Built from string IDs, so it survives a reordered
     * string table, unlike a byte anchor.
     */
    fun functionUsing(what: String, reads: List<String> = emptyList(), loads: List<String> = emptyList()): HermesFunction {
        ensure(reads.isNotEmpty() || loads.isNotEmpty(), "empty function description")
        val properties = reads.map(::stringId)
        val constants = loads.map(::stringId)
        return functions.filter { function ->
            val names = names[function.id] ?: return@filter false
            properties.all { it in names.read } && constants.all { it in names.loaded }
        }.singleOrNull() ?: fail("expected one $what function")
    }

    /** The string IDs in one function's code, and whether it has a string switch. */
    private class Names(instructions: List<HermesInstruction>) {
        /** Properties read, by GetById and its variants. */
        val read = instructions.mapNotNull { it.propertyId() }.distinct().toIntArray()
        /** Strings loaded, by LoadConstString. */
        val loaded = instructions.mapNotNull { it.stringLoaded() }.distinct().toIntArray()
        /** Properties written, by PutById. */
        val written = instructions.filter { it.op == PUT_BY_ID_LOOSE || it.op == PUT_BY_ID_STRICT }
            .map { it.u16(4) }.distinct().toIntArray()
        val switchesOnStrings = instructions.any { it.op == STRING_SWITCH }
    }

    /**
     * Every function's [Names], by function ID, so that the searches through the whole bundle decode it once and not for
     * each patch. Null for a function without a body and for one that doesn't decode. The instructions themselves
     * aren't kept: they would take hundreds of megabytes.
     */
    private val names: List<Names?> by lazy {
        functions.map { function ->
            if (function.body.isEmpty()) null
            else runCatching { instructions(function) }.getOrNull()?.let(::Names)
        }
    }

    /**
     * The functions [function] creates as plain closures (CreateClosure and its long-index form), in bytecode order:
     * an anonymous callback or producer is best found through the named function that makes it.
     */
    fun closures(function: HermesFunction): List<HermesFunction> = instructions(function).mapNotNull { instruction ->
        when (instruction.op) {
            CREATE_CLOSURE -> instruction.u16(3)
            CREATE_CLOSURE_LONG_INDEX -> instruction.u32(3)
            else -> null
        }?.let { id -> functions.getOrNull(id) ?: fail("closure outside the function table in ${function.label}") }
    }

    /** The one closure [function] creates that reads every property in [reads] and loads every string in [loads]. */
    fun closureUsing(function: HermesFunction, what: String, reads: List<String> = emptyList(),
                     loads: List<String> = emptyList()): HermesFunction {
        ensure(reads.isNotEmpty() || loads.isNotEmpty(), "empty closure description")
        val properties = reads.map(::stringId)
        val constants = loads.map(::stringId)
        return closures(function).distinctBy { it.id }.filter { closure ->
            val instructions = instructions(closure)
            properties.all { id -> instructions.any { it.propertyId() == id } } &&
                constants.all { id -> instructions.any { it.stringLoaded() == id } }
        }.singleOrNull() ?: fail("expected one $what closure in ${function.label}")
    }

    /**
     * The number a Metro module registers under, found from export names its factory writes, never from
     * an ID in the patch. A registration is `__d(factory, id, dependencies)` in the bundle's `global`
     * function with exact register flow, or `__d(factory, id)` where the bundler leaves out the
     * dependencies of a module that has none. The factory must write every name in [exports] as a
     * property (PutById); unless [direct], loading the name as a string constant counts too, for exports
     * set through a helper.
     */
    fun metroModule(exports: List<String>, direct: Boolean): Int {
        ensure(exports.isNotEmpty(), "empty Metro signature")
        val exportIds = exports.map(::stringId)
        val candidates = metroFactories.filter { (_, factory) ->
            val names = names[factory.id] ?: Names(instructions(factory)) // Fails as the decoder does.
            exportIds.all { (!direct && it in names.loaded) || it in names.written }
        }.map { it.first }
        return candidates.singleOrNull()
            ?: fail("expected one Metro factory exporting ${exports.joinToString()}, found $candidates")
    }

    /** Every module registration in the bundle's `global` function: the module's number and its factory. */
    private val metroFactories: List<Pair<Int, HermesFunction>> by lazy {
        val define = stringId("__d")
        val global = instructions(function("global"))
        val factories = mutableListOf<Pair<Int, HermesFunction>>()
        for (index in 0 until global.size - 3) {
            val load = global[index]
            if (load.propertyId() != define) continue
            val id = global[index + 1]
            if (id.op !in setOf(LOAD_CONST_UINT8, LOAD_CONST_INT)) continue
            val deps = global[index + 2].takeIf {
                it.op in setOf(NEW_ARRAY_WITH_BUFFER, NEW_ARRAY_WITH_BUFFER_LONG, NEW_ARRAY)
            }
            val closure = global[index + if (deps == null) 2 else 3]
            val call = global.getOrNull(index + if (deps == null) 3 else 4) ?: continue
            if (closure.op != CREATE_CLOSURE || call.op != if (deps == null) CALL3 else CALL4) continue
            // __d(factory, numericId, dependencies) or __d(factory, numericId): require exact register flow.
            if (call.u8(2) != load.u8(1) || call.u8(4) != closure.u8(1) || call.u8(5) != id.u8(1) ||
                (deps != null && call.u8(6) != deps.u8(1))) continue
            val factory = functions.getOrNull(closure.u16(3)) ?: continue
            factories += (if (id.op == LOAD_CONST_UINT8) id.u8(2) else id.u32(2)) to factory
        }
        factories
    }

    // endregion

    // region Instructions

    /**
     * [function]'s instructions, decoded with the version's length table up to the end of its bytecode or
     * its first switch's jump table. A switch's table follows the instructions, 4-byte aligned in the
     * file, inside or past the function's recorded size; its entries become the switch's
     * [HermesInstruction.switchTargets].
     */
    fun instructions(function: HermesFunction): List<HermesInstruction> = decode(function).instructions

    /** [function]'s instruction offsets, each with where it can jump; for tests and diagnostics. */
    internal fun controlFlow(function: HermesFunction): List<Pair<Int, List<Int>>> =
        instructions(function).map { it.offset to it.targets() }

    /**
     * [function]'s exception table: a (start, end, handler) triple of offsets from the function start
     * per try range. The table follows the large function header, which a function with handlers has.
     */
    internal fun exceptionHandlers(function: HermesFunction): List<IntArray> {
        if (function.flags and HAS_EXCEPTION_HANDLER == 0) return emptyList()
        ensure(function.largeHeader, "${function.label} has exception handlers without a large header")
        val table = align(function.headerOffset + format.largeHeaderSize)
        val count = u32(table)
        checkedEnd(table + 4, count, 12)
        return List(count) { entry ->
            IntArray(3) { field ->
                u32(table + 4 + entry * 12 + field * 4).also {
                    ensure(it in 0..function.body.size, "catch offset outside ${function.label}")
                }
            }
        }
    }

    private class Code(val instructions: List<HermesInstruction>, val end: Int)

    private fun decode(function: HermesFunction): Code =
        decode(function.body, function.offset, function.label, inFile = true)

    /**
     * Decodes [body] until its end or the first switch's jump table. [absolute] is the body's file
     * offset. Only code [inFile] (a function of this bundle, not an edit's replacement) may hold a
     * switch: its table is read from the file.
     *
     * UIntSwitchImm is (value, table, default, min, max) and its table one 32-bit offset per value from
     * min to max; StringSwitchImm is (value, string set, table, default, count) and its table a (string
     * ID, offset) pair per case. Offsets count from the switch. The table operand is where the
     * instructions end, and the table starts at the next 4-byte boundary of the file (the interpreter
     * aligns the mapped address).
     */
    private fun decode(body: ByteArray, absolute: Int, what: String, inFile: Boolean): Code {
        val instructions = ArrayList<HermesInstruction>()
        var end = body.size
        var offset = 0
        while (offset < end) {
            val opcode = body[offset].toInt() and 255
            val length = format.length(opcode) ?: fail("unknown opcode $opcode in $what")
            ensure(offset + length <= body.size, "truncated instruction in $what")
            val op = format.op(opcode)
            val plain = HermesInstruction(offset, opcode, body.copyOfRange(offset, offset + length), op = op)
            instructions += when {
                op == UINT_SWITCH || op == STRING_SWITCH -> {
                    ensure(inFile, "switch in an edit's replacement of $what")
                    val uint = op == UINT_SWITCH
                    val table = if (uint) plain.u32(2) else plain.u32(6)
                    val default = if (uint) plain.u32(6) else plain.u32(10)
                    val count = if (uint) plain.u32(14).toLong() - plain.u32(10) + 1 else plain.u32(14).toLong()
                    val width = if (uint) 4 else 8
                    ensure(table >= length && count in 1..65536, "switch table outside $what")
                    val start = align(absolute + offset + table)
                    checkedEnd(start, count.toInt(), width)
                    end = minOf(end, offset + table)
                    HermesInstruction(offset, opcode, plain.bytes, listOf(offset + default) +
                        (0 until count.toInt()).map { case -> offset + u32Bits(start + case * width + width - 4).toInt() }, op)
                }
                // The target is the first operand: an Addr8 in the short forms (2 to 4 bytes long), an
                // Addr32 in the long forms and JmpTypeOfIs (5 to 8 bytes).
                op in JMP..JMP_BUILTIN_IS_NOT_LONG -> HermesInstruction(offset, opcode, plain.bytes, op = op,
                    jump = offset + if (length >= 5) plain.u32(1) else plain.bytes[1].toInt())
                else -> plain
            }
            offset += length
        }
        return Code(instructions, offset)
    }

    /** Matches an instruction reading [property] by any GetById variant. */
    fun reads(property: String): (HermesInstruction) -> Boolean {
        val id = stringId(property)
        return { it.propertyId() == id }
    }

    /** Matches an object literal instruction whose keys are exactly [keys]. */
    fun creates(vararg keys: String): (HermesInstruction) -> Boolean = {
        it.op in setOf(NEW_OBJECT_WITH_BUFFER, NEW_OBJECT_WITH_BUFFER_LONG) && objectKeys(it) == keys.toList()
    }

    /**
     * The one run of consecutive instructions in [candidates] that matches [steps] in order and passes
     * [accept] (register flow). Opcodes, registers, strings and object keys select it, never the shape
     * or literal numbers, which every app version renumbers.
     */
    fun sequence(what: String, candidates: List<HermesFunction>, steps: List<(HermesInstruction) -> Boolean>,
                 accept: (List<HermesInstruction>) -> Boolean = { true }): Pair<HermesFunction, List<HermesInstruction>> {
        ensure(steps.isNotEmpty(), "empty instruction sequence")
        val found = candidates.flatMap { function ->
            val instructions = instructions(function)
            (0..instructions.size - steps.size).mapNotNull { start ->
                val run = instructions.subList(start, start + steps.size)
                if (run.indices.all { steps[it](run[it]) } && accept(run)) function to run else null
            }
        }
        return found.singleOrNull() ?: fail("expected one $what, found ${found.size}")
    }

    /**
     * GetById's encoding with the property's string ID of this bundle, for patterns and anchors. Registers
     * and the cache index come from the function; only the ID differs between app versions.
     */
    fun getById(result: Int, objectRegister: Int, cache: Int, property: String): ByteArray {
        val id = stringId(property)
        ensure(id <= 0xffff, "$property needs the long GetById form")
        return byteArrayOf(raw(GET_BY_ID), result.toByte(), objectRegister.toByte(), cache.toByte(),
            id.toByte(), (id ushr 8).toByte())
    }

    /**
     * Every instruction, in every function, that loads string [id] with LoadConstString, as (function, instruction).
     * Functions sharing one body are listed once.
     */
    fun stringLoads(id: Int): List<Pair<HermesFunction, HermesInstruction>> {
        val seen = HashSet<Int>()
        return functions.filter { it.body.isNotEmpty() && seen.add(it.offset) }.flatMap { function ->
            if (names[function.id]?.let { id !in it.loaded } == true) emptyList()
            else instructions(function).filter { it.stringLoaded() == id }.map { function to it }
        }
    }

    // endregion

    // region Byte patterns

    /** The offset in [function] of [pattern], which must occur there exactly once. */
    fun find(function: HermesFunction, pattern: ByteArray): Int = function.body.positions(pattern).singleOrNull()
        ?: fail("expected one ${pattern.toHex()} in ${function.label}")

    /**
     * The offset in [function] of [pattern], hexadecimal bytes in which `??` stands for any one byte, which must occur
     * there exactly once. For instructions whose registers the compiler renumbers from one app version to the next:
     * the opcodes, string IDs and constants are named, the registers are read from what was found.
     */
    fun findWild(function: HermesFunction, pattern: String): Int = findAllWild(function, pattern).singleOrNull()
        ?: fail("expected one $pattern in ${function.label}")

    /** Every offset in [function] of [pattern] (see [findWild]), in order. */
    fun findAllWild(function: HermesFunction, pattern: String): List<Int> {
        val wanted = wildcards(pattern)
        val body = function.body
        return (0..body.size - wanted.size).filter { at ->
            wanted.indices.all { i -> wanted[i] < 0 || (body[at + i].toInt() and 255) == wanted[i] }
        }
    }

    /**
     * Every function whose body has [pattern] (see [findWild]), with the offset of its one occurrence there. For
     * closures, which have no name to select them by; the caller checks how many it expects.
     */
    fun functionsWith(pattern: String): List<Pair<HermesFunction, Int>> {
        val wanted = wildcards(pattern)
        return functions.distinctBy { it.offset }.mapNotNull { function ->
            val body = function.body
            if (body.size < wanted.size) return@mapNotNull null
            var found = -1
            for (at in 0..body.size - wanted.size) {
                if ((body[at].toInt() and 255) != wanted[0]) continue
                if (wanted.indices.all { i -> wanted[i] < 0 || (body[at + i].toInt() and 255) == wanted[i] }) {
                    ensure(found < 0, "$pattern occurs twice in ${function.name.ifEmpty { "an anonymous function" }}")
                    found = at
                }
            }
            if (found < 0) null else function to found
        }
    }

    /**
     * Every place in [function] of [pattern]: hexadecimal bytes, `??` for any one byte, and names of three letters or
     * more for the bytes the compiler picks (registers, environment slots, cache indexes). A name stands for the same
     * byte everywhere in the pattern; two names may stand for equal bytes. The match says what each name stood for and
     * writes other instructions with them, so an edit names no register of the version it was written for.
     */
    fun matches(function: HermesFunction, pattern: String): List<HermesMatch> {
        val wanted = HermesPattern(pattern, ::fail)
        return (0..function.body.size - wanted.size).mapNotNull { at -> wanted.matchAt(function, at) }
    }

    /** The one place in [function] of [pattern] (see [matches]). */
    fun match(function: HermesFunction, pattern: String): HermesMatch = matches(function, pattern).singleOrNull()
        ?: fail("expected one $pattern in ${function.label}")

    /** The one place in the whole bundle of [pattern] (see [matches]), for functions without a name to select them by. */
    fun matchAnywhere(pattern: String): HermesMatch {
        val wanted = HermesPattern(pattern, ::fail)
        return functions.distinctBy { it.offset }.flatMap { function ->
            (0..function.body.size - wanted.size).mapNotNull { at -> wanted.matchAt(function, at) }
        }.singleOrNull() ?: fail("expected one $pattern in the bundle")
    }

    private fun wildcards(pattern: String): List<Int> {
        val tokens = pattern.trim().split(Regex("\\s+"))
        ensure(tokens.isNotEmpty() && tokens.first() != "??" && tokens.all { it == "??" || it.matches(Regex("[0-9a-fA-F]{2}")) },
            "invalid bytecode pattern $pattern")
        return tokens.map { if (it == "??") -1 else it.toInt(16) }
    }

    /**
     * Fails if an instruction of [function] in [from] until [to] loads a constant into [register] or moves into it:
     * the ways the compiler reuses a number register (r0 to r2 hold tab indexes and memo slot numbers in turn).
     */
    fun requireConstantKept(function: HermesFunction, register: Int, from: Int, to: Int, what: String) {
        // Their first operand is the target.
        val writers = setOf(LOAD_CONST_UINT8, LOAD_CONST_INT, LOAD_CONST_DOUBLE, LOAD_CONST_ZERO, MOV)
        val written = instructions(function).any { it.offset in from until to && it.op in writers && it.u8(1) == register }
        ensure(!written, "$what: r$register is reloaded between ${from.toString(16)} and ${to.toString(16)}")
    }

    // endregion

    // region Literals

    /** The keys of object literal shape [index], the shape operand of NewObjectWithBuffer: strings, numbers or null. */
    fun objectShapeKeys(index: Int): List<Any?> {
        ensure(index in 0 until shapeCount, "object shape $index outside the shape table")
        return serialized(keyStart, keySize, u32(shapeTable + index * 8), shapeSize(index)).take(shapeSize(index))
            .map(::literalValue)
    }

    /** The one object literal shape with exactly these keys, in this order. */
    fun objectShape(vararg keys: String): Int = (0 until shapeCount).singleOrNull { objectShapeKeys(it) == keys.toList() }
        ?: fail("expected one object shape {${keys.joinToString()}}")

    /** How many properties object literals of [shape] have. */
    fun shapeSize(shape: Int): Int {
        ensure(shape in 0 until shapeCount, "object shape outside the table")
        return u32(shapeTable + shape * 8 + 4)
    }

    /**
     * The property names of the object literal [instruction] creates (NewObjectWithBuffer or its long form),
     * in slot order, which is the order PutOwnBySlotIdx fills them. A key that isn't a string is null.
     */
    fun objectKeys(instruction: HermesInstruction): List<String?> {
        val shape = when (instruction.op) {
            NEW_OBJECT_WITH_BUFFER -> instruction.u16(2)
            NEW_OBJECT_WITH_BUFFER_LONG -> instruction.u32(2)
            else -> fail("not an object literal instruction")
        }
        val keys = serialized(keyStart, keySize, u32(shapeTable + shape * 8), shapeSize(shape))
        ensure(keys.size == shapeSize(shape), "object key run overruns its shape")
        return keys.map { literalValue(it) as? String }
    }

    /** The string IDs of the keys of object [shape]. */
    private fun shapeKeyIds(shape: Int): List<Int> =
        serialized(keyStart, keySize, u32(shapeTable + shape * 8), shapeSize(shape)).mapNotNull(::literalStringId)

    /** [count] values of the literal value buffer from [offset], the value operand of NewObjectWithBuffer. */
    fun literalValues(offset: Int, count: Int): List<Any?> =
        serialized(literalStart, literalSize, offset, count).take(count).map(::literalValue)

    /** One serialized literal: its type tag and the file offset and width of its value bytes. */
    private class Serialized(val type: Int, val at: Int, val width: Int)

    /**
     * Hermes' serialized literals from [offset] of the buffer at [start]: runs of one type, each a tag byte
     * (type in bits 4-6, the run's length in the low four bits, extended by a second byte when bit 7 is
     * set) and the values. Whole runs are read until there are [count] values, so the last run can give
     * more. Types: null, true, false, number (8 bytes), long string (a 4-byte string ID), short string
     * (2), undefined, integer (4). Since v98 type 6 is undefined, not a one-byte string ID.
     */
    private fun serialized(start: Int, size: Int, offset: Int, count: Int): List<Serialized> {
        ensure(offset in 0..size && count >= 0, "literal outside its buffer")
        val end = start + size
        var at = start + offset
        val values = ArrayList<Serialized>(count)
        while (values.size < count) {
            ensure(at < end, "literal outside its buffer")
            val tag = u8(at++)
            val length = if (tag and 0x80 != 0) {
                ensure(at < end, "truncated literal")
                ((tag and 0x0f) shl 8) or u8(at++)
            } else tag and 0x0f
            val type = (tag ushr 4) and 7
            val width = LITERAL_WIDTHS[type]
            ensure(at.toLong() + length.toLong() * width <= end, "truncated literal")
            repeat(length) {
                values += Serialized(type, at, width)
                at += width
            }
        }
        return values
    }

    private fun literalStringId(literal: Serialized): Int? = when (literal.type) {
        4 -> u32(literal.at)
        5 -> u8(literal.at) or (u8(literal.at + 1) shl 8)
        else -> null
    }

    private fun literalValue(literal: Serialized): Any? = when (literal.type) {
        0 -> null
        1 -> true
        2 -> false
        3 -> java.lang.Double.longBitsToDouble(u32Bits(literal.at) or (u32Bits(literal.at + 4) shl 32))
        4, 5 -> literalStringId(literal)!!.also { ensure(it < strings.size, "literal string outside table") }.let { strings[it] }
        6 -> Unit
        else -> u32Bits(literal.at).toInt()
    }

    /**
     * Where [count] serialized literal values starting at [start] end, in value-buffer offsets. The runs
     * must hold exactly [count] values.
     */
    fun valuesEnd(start: Int, count: Int): Int {
        var cursor = start
        var items = 0
        while (items < count) {
            ensure(cursor in 0 until literalSize, "literal values outside the value buffer")
            val tag = u8(literalStart + cursor++)
            val run = if (tag and 0x80 != 0) ((tag and 0x0f) shl 8) or u8(literalStart + cursor++) else tag and 0x0f
            cursor += run * LITERAL_WIDTHS[(tag ushr 4) and 7]
            items += run
        }
        ensure(items == count && cursor <= literalSize, "literal value run overruns its count")
        return cursor
    }

    /**
     * Every array and object literal instruction that reads the literal value buffer, with the bytes its
     * values occupy. Functions sharing one body are listed once. Fails if any function doesn't decode, so
     * a check over these readers can't miss one.
     */
    val literals: List<HermesLiteral> by lazy {
        val seen = HashSet<Int>()
        functions.filter { it.body.isNotEmpty() && seen.add(it.offset) }.flatMap { function ->
            instructions(function).mapNotNull { instruction ->
                val (count, start) = when (instruction.op) {
                    NEW_OBJECT_WITH_BUFFER -> shapeSize(instruction.u16(2)) to instruction.u16(4)
                    NEW_OBJECT_WITH_BUFFER_LONG -> shapeSize(instruction.u32(2)) to instruction.u32(6)
                    NEW_OBJECT_WITH_BUFFER_AND_PARENT -> shapeSize(instruction.u32(3)) to instruction.u32(7)
                    NEW_ARRAY_WITH_BUFFER -> instruction.u16(4) to instruction.u16(6)
                    NEW_ARRAY_WITH_BUFFER_LONG -> instruction.u16(4) to instruction.u32(6)
                    else -> return@mapNotNull null
                }
                val keys = when (instruction.op) {
                    NEW_OBJECT_WITH_BUFFER, NEW_OBJECT_WITH_BUFFER_LONG -> objectKeys(instruction)
                    else -> null
                }
                HermesLiteral(function, instruction, keys, start, valuesEnd(start, count))
            }
        }
    }

    /** The literals whose values cover any byte of the value-buffer range [start, end). */
    fun literalsReading(start: Int, end: Int): List<HermesLiteral> = literals.filter { it.start < end && start < it.end }

    /**
     * The array literals stored into [literal]'s slots right after the object is created: each a
     * NewArrayWithBuffer into a register, then PutOwnBySlotIdx of that register into the object. By slot.
     */
    fun slotArrays(literal: HermesLiteral): Map<Int, HermesLiteral> {
        val instructions = instructions(literal.function)
        val register = literal.instruction.u8(1)
        var index = instructions.indexOfFirst { it.offset == literal.instruction.offset } + 1
        ensure(index > 0, "literal outside its function")
        val result = mutableMapOf<Int, HermesLiteral>()
        while (index + 1 < instructions.size) {
            val array = instructions[index]
            val put = instructions[index + 1]
            if (array.op !in setOf(NEW_ARRAY_WITH_BUFFER, NEW_ARRAY_WITH_BUFFER_LONG) ||
                put.op != PUT_OWN_BY_SLOT_IDX || put.u8(1) != register || put.u8(2) != array.u8(1)) break
            val read = literals.single { it.function.offset == literal.function.offset && it.instruction.offset == array.offset }
            ensure(result.put(put.u8(3), read) == null, "slot ${put.u8(3)} assigned twice")
            index += 2
        }
        return result
    }

    /**
     * The values of [literal] in slot order: each one's type tag (4 long string, 5 short string, 3 number, 7
     * integer, others without bytes), its value (a string ID for strings) and where its bytes are, as a
     * value-buffer offset and width.
     */
    fun literalValues(literal: HermesLiteral): List<HermesLiteralValue> {
        val values = mutableListOf<HermesLiteralValue>()
        var cursor = literal.start
        while (cursor < literal.end) {
            val tag = u8(literalStart + cursor++)
            val run = if (tag and 0x80 != 0) ((tag and 0x0f) shl 8) or u8(literalStart + cursor++) else tag and 0x0f
            val type = (tag ushr 4) and 7
            val width = LITERAL_WIDTHS[type]
            repeat(run) {
                val value = when (width) {
                    2 -> u8(literalStart + cursor).toLong() or (u8(literalStart + cursor + 1).toLong() shl 8)
                    4 -> u32Bits(literalStart + cursor)
                    else -> 0L
                }
                values += HermesLiteralValue(type, value, cursor, width)
                cursor += width
            }
        }
        ensure(cursor == literal.end, "literal values overrun")
        return values
    }

    /** The literal value buffer's bytes at [offset], for checking a value before editing it. */
    fun literal(offset: Int, length: Int): ByteArray {
        ensure(offset >= 0 && length > 0 && offset.toLong() + length <= literalSize, "range outside the literal buffer")
        return bytes.copyOfRange(literalStart + offset, literalStart + offset + length)
    }

    /**
     * A value-buffer offset below 64 KiB, where the short NewObjectWithBuffer form can point, whose serialized values
     * are exactly [values]: the same tags and bytes, so an object made from it starts out with the same values. Null
     * when there is none.
     */
    fun shortLiteralOffset(values: ByteArray, count: Int): Int? {
        ensure(values.isNotEmpty(), "empty literal values")
        val limit = minOf(0x10000, literalSize - values.size + 1)
        return (0 until limit).firstOrNull { offset ->
            bytes[literalStart + offset] == values[0] && literal(offset, values.size).contentEquals(values) &&
                runCatching { valuesEnd(offset, count) }.getOrNull() == offset + values.size
        }
    }

    /**
     * A value-buffer offset below 64 KiB holding [count] nulls as one tag byte, for an object literal in the short
     * NewObjectWithBuffer form whose code then stores every one of its slots before anything reads them.
     */
    fun shortNullsOffset(count: Int): Int {
        ensure(count in 1..15, "a null run of $count needs more than one tag byte")
        val limit = minOf(0x10000, literalSize)
        return (0 until limit).firstOrNull { offset ->
            u8(literalStart + offset) == count && runCatching { valuesEnd(offset, count) }.getOrNull() == offset + 1
        } ?: fail("no run of $count nulls below 64 KiB")
    }

    // endregion

    // region Edits of a function's code

    /** A loaded constant: the instruction that writes it into a register. */
    enum class Constant(internal val op: Int) {
        UNDEFINED(LOAD_CONST_UNDEFINED),
        NULL(LOAD_CONST_NULL),
        TRUE(LOAD_CONST_TRUE),
        FALSE(LOAD_CONST_FALSE),
    }

    fun returnNull(functionName: String, key: String, defaultEnabled: Boolean = true) {
        val function = function(functionName)
        ensure(function.flags and METADATA == 0, "$functionName has exception/debug metadata")
        val body = function.body
        ensure(body.size >= 9 && opAt(body, 0) == GET_PARENT_ENVIRONMENT, "$functionName has an unexpected prologue")
        val length = when (opAt(body, 3)) {
            CREATE_FUNCTION_ENVIRONMENT, LOAD_PARAM -> 6 // GetParentEnvironment, then CreateFunctionEnvironment or LoadParam.
            CREATE_TOP_LEVEL_ENVIRONMENT -> 9 // GetParentEnvironment, CreateTopLevelEnvironment.
            else -> fail("$functionName has an unexpected environment instruction")
        }
        // A jump into the replaced bytes would land on the Unreachable padding, which aborts the process. add()
        // checks every edit for that too; this keeps returnAtEntry's message.
        ensure(instructions(function).none { instruction -> instruction.targets().any { it in 1 until length } },
            "$functionName branches into its prologue")
        add(function, key, 0, body.copyOfRange(0, length), returnOf(Constant.NULL, function, length), defaultEnabled)
    }

    fun returnUndefined(function: HermesFunction, key: String) {
        ensure(function.body.size >= 6 && opAt(function.body, 0) == GET_PARENT_ENVIRONMENT,
            "unexpected synchronous function prologue")
        val next = opAt(function.body, 3)
        ensure(next == LOAD_PARAM || next == LOAD_CONST_UNDEFINED, "unexpected second instruction")
        val length = if (next == LOAD_PARAM) 6 else 5
        add(function, key, 0, function.body.copyOfRange(0, length), returnOf(Constant.UNDEFINED, function, length), true)
    }

    /**
     * Returns [value] as the function's first instruction, for components and services that render or
     * subscribe nothing then, and for class methods whose result is discarded. Accepts any prologue made
     * of environment, global, parameter and property loads, such as `LoadThisNS` + `GetById` in class
     * methods, which [returnNull] and [returnUndefined] don't. Every call returns before any hook or
     * branch, so React hook order stays the same for the process (edits are restart-gated).
     */
    fun returnAtEntry(function: HermesFunction, key: String, value: Constant = Constant.NULL,
                      defaultEnabled: Boolean = true) {
        ensure(function.flags and METADATA == 0, "${function.label} has exception/debug metadata")
        val instructions = instructions(function)
        var length = 0
        for (instruction in instructions) {
            if (length >= 4) break
            ensure(instruction.op in PROLOGUE, "${function.label} has an unexpected prologue instruction at $length")
            length += instruction.bytes.size
        }
        ensure(length >= 4, "${function.label} is too short")
        ensure(instructions.none { instruction -> instruction.targets().any { it in 1 until length } },
            "${function.label} branches into its prologue")
        add(function, key, 0, function.body.copyOfRange(0, length), returnOf(value, function, length), defaultEnabled)
    }

    fun returnAtEntry(functionName: String, key: String, value: Constant = Constant.NULL, defaultEnabled: Boolean = true) =
        returnAtEntry(function(functionName), key, value, defaultEnabled)

    /** [returnAtEntry] returning undefined when [undefined], else null. */
    fun returnAtEntry(functionName: String, key: String, undefined: Boolean, defaultEnabled: Boolean = true) =
        returnAtEntry(function(functionName), key, if (undefined) Constant.UNDEFINED else Constant.NULL, defaultEnabled)

    /**
     * `LoadConst<value> r; Ret r` in [function]'s first general register, in [length] bytes: Unreachable (0)
     * pads through the last replaced instruction boundary, after Ret.
     */
    private fun returnOf(value: Constant, function: HermesFunction, length: Int): ByteArray {
        val register = function.numberRegisters + function.nonPointerRegisters
        ensure(register in 0..255 && register < function.frameSize, "${function.label} has no general register")
        return byteArrayOf(raw(value.op), register.toByte(), raw(RET), register.toByte()).copyOf(length)
    }

    /**
     * Turns the function's single read of [property] (GetById) into `false` in the same register, so
     * a prop such as `onShare` or `hasLeaderboard` reads as false while every other prop and hook stays.
     */
    fun falseProperty(functionName: String, property: String, key: String, defaultEnabled: Boolean = true) {
        val function = function(functionName)
        val id = stringId(property)
        // GetById takes a 16-bit string ID; past 65535 the compiler emits GetByIdLong (32-bit).
        val long = id > 65535
        val size = if (long) 8 else 6
        val idBytes = if (long) 4 else 2
        val read = raw(if (long) GET_BY_ID_LONG else GET_BY_ID)
        val matches = (0..function.body.size - size).filter { offset ->
            function.body[offset] == read &&
                (0 until idBytes).all { i -> (function.body[offset + 4 + i].toInt() and 255) == ((id ushr (8 * i)) and 255) }
        }
        val offset = matches.singleOrNull() ?: fail("expected one $property read in $functionName")
        val register = function.body[offset + 1]
        ensure((register.toInt() and 255) >= function.numberRegisters + function.nonPointerRegisters,
            "$property result has no general register")
        // LoadConstFalse in the read's register, repeated over the read's whole length.
        val loadFalse = raw(LOAD_CONST_FALSE)
        replace(function, key, function.body.copyOfRange(offset, offset + size),
            ByteArray(size) { i -> if (i % 2 == 0) loadFalse else register }, defaultEnabled)
    }

    /**
     * For handlers that open with `if (!event) return;`. The guard's JmpTrue becomes a Mov of the tested
     * register onto itself, so the handler always reaches its `return undefined` and nothing after the
     * guard runs. The guard is the first JmpTrue: either followed by `LoadConstUndefined rU; Ret rU`, or
     * between those two instructions.
     */
    fun skipGuard(function: HermesFunction, key: String, defaultEnabled: Boolean = true) {
        ensure(function.flags and METADATA == 0, "${function.label} has exception/debug metadata")
        val instructions = instructions(function)
        ensure(instructions.none { it.op == UINT_SWITCH || it.op == STRING_SWITCH }, "${function.label} has a switch")
        val index = instructions.indexOfFirst { it.op == JMP_TRUE }
        ensure(index >= 0, "${function.label} has no guard")
        val guard = instructions[index]
        val previous = instructions.getOrNull(index - 1)
        val next = instructions.getOrNull(index + 1)
        val after = instructions.getOrNull(index + 2)
        fun undefined(load: HermesInstruction?, ret: HermesInstruction?) = load?.op == LOAD_CONST_UNDEFINED &&
            ret?.op == RET && load.u8(1) == ret.u8(1)
        ensure(undefined(next, after) || undefined(previous, next), "${function.label} guard doesn't return undefined")
        ensure(guard.target()!! > guard.offset, "${function.label} guard jumps backwards")
        ensure(instructions.none { it !== guard && guard.offset in it.targets() }, "${function.label} branches to its guard")
        val tested = guard.bytes[2]
        add(function, key, guard.offset, guard.bytes, byteArrayOf(raw(MOV), tested, tested), defaultEnabled)
    }

    fun replace(functionName: String, key: String, before: ByteArray, after: ByteArray,
                defaultEnabled: Boolean = true) = replace(function(functionName), key, before, after, defaultEnabled)

    fun replaceMatchingFunction(anchor: ByteArray, key: String, before: ByteArray, after: ByteArray,
                                defaultEnabled: Boolean = true) =
        replace(matchingFunction(anchor), key, before, after, defaultEnabled)

    fun replace(function: HermesFunction, key: String, before: ByteArray, after: ByteArray,
                defaultEnabled: Boolean = true) {
        ensure(before.isNotEmpty(), "empty bytecode pattern")
        val offset = function.body.positions(before).singleOrNull()
            ?: fail("expected one pattern in ${function.label}")
        add(function, key, offset, before, after, defaultEnabled)
    }

    /**
     * Like [replace], at [relative] in [function], whose bytes there must be [before]: for an instruction whose bytes
     * recur in the function, found through a longer unique pattern with [find].
     */
    fun replaceAt(function: HermesFunction, key: String, relative: Int, before: ByteArray, after: ByteArray,
                  defaultEnabled: Boolean = true): HermesEdit {
        ensure(before.isNotEmpty() && relative >= 0 && relative.toLong() + before.size <= function.body.size &&
            function.body.copyOfRange(relative, relative + before.size).contentEquals(before),
            "unexpected bytes at ${relative.toString(16)} of ${function.label}")
        return add(function, key, relative, before, after, defaultEnabled)
    }

    /** Replaces one decoded instruction of [function] with [after], of the same length. */
    fun replaceInstruction(function: HermesFunction, key: String, instruction: HermesInstruction, after: ByteArray,
                           defaultEnabled: Boolean = true) =
        add(function, key, instruction.offset, instruction.bytes, after, defaultEnabled)

    /** Replaces the consecutive instructions [run] of [function] with [after], of the same total length. */
    fun replaceInstructions(function: HermesFunction, key: String, run: List<HermesInstruction>, after: ByteArray,
                            defaultEnabled: Boolean = true): HermesEdit {
        ensure(run.isNotEmpty() && run.zipWithNext().all { (a, b) -> a.offset + a.bytes.size == b.offset },
            "instructions to replace are not consecutive")
        val before = run.fold(ByteArray(0)) { all, instruction -> all + instruction.bytes }
        return add(function, key, run.first().offset, before, after, defaultEnabled)
    }

    fun replaceBody(functionName: String, key: String, body: ByteArray, defaultEnabled: Boolean = true): HermesEdit {
        val function = function(functionName)
        return add(function, key, 0, function.body, body, defaultEnabled)
    }

    private fun add(function: HermesFunction, key: String, relative: Int, before: ByteArray,
                    after: ByteArray, defaultEnabled: Boolean): HermesEdit {
        ensure(before.size == after.size && before.isNotEmpty(), "edit must preserve bytecode length")
        ensure(functions.count { it.offset == function.offset && it.body.isNotEmpty() } == 1,
            "function bytecode is shared")
        ensure(relative >= 0 && relative.toLong() + before.size <= function.body.size, "edit outside function")
        val edit = HermesEdit(key, function.offset + relative, before.copyOf(), after.copyOf(), defaultEnabled, function.id)
        requireNew(edit)
        requireSafeEdit(function, key, relative, after)
        changes += edit
        return edit
    }

    /**
     * Fails unless replacing [function]'s bytes at [relative] with [after] keeps its control flow intact:
     * the edit starts and ends on instruction boundaries, [after] decodes to whole instructions whose own
     * jumps land on instructions, and nothing outside the edit (a jump, a switch case or default, an
     * exception range or handler) leads into its interior. The padding the helpers use is Unreachable
     * (0x00), which aborts the process when executed, so a jump into it must be ruled out.
     *
     * A landing point inside the edit is fine in two cases, in which what runs from there is what the
     * edit means to run. Either the replacement is byte for byte the original from that instruction on:
     * the jump finds the code it always found. Or it is byte for byte the original up to that instruction:
     * the unchanged instructions before it are no part of the change, so the jump lands where the changed
     * code begins, as on the first instruction of any edit.
     */
    internal fun requireSafeEdit(function: HermesFunction, key: String, relative: Int, after: ByteArray) {
        val what = function.label
        val code = decode(function)
        val boundaries = code.instructions.map { it.offset }.toSet() + code.end
        val edit = Span(function, relative, after, what)
        ensure(relative in boundaries && edit.end in boundaries, "edit in $what does not start and end on instructions")
        val entries = code.instructions.filter { it.offset < relative || it.offset >= edit.end }.flatMap { it.targets() } +
            exceptionHandlers(function).flatMap { it.asList() }
        entries.forEach { edit.requireEntry(it, "$what jumps") }
        edit.targets.forEach { target ->
            ensure(edit.inside(target) || target == edit.end || target in boundaries,
                "replacement in $what jumps off an instruction boundary")
            ensure(!edit.inside(target) || target in edit.boundaries, "replacement in $what jumps into itself mid-instruction")
            ensure(target < code.end, "replacement in $what jumps past the last instruction")
        }
        // Edits under one key are switched together; under different keys, in any combination.
        changes.filter { it.functionId == function.id }.forEach { other ->
            val span = Span(function, other.offset - function.offset, other.replacement, what)
            val together = other.key == key
            span.targets.forEach { edit.requireEntry(it, "another edit in $what jumps", together) }
            edit.targets.forEach { span.requireEntry(it, "the edit in $what jumps", together) }
        }
    }

    /** An edit's bytes [relative] until [end] of [function], decoded as its [replacement]. */
    private inner class Span(val function: HermesFunction, val relative: Int, val replacement: ByteArray, what: String) {
        val end = relative + replacement.size
        private val decoded = decode(replacement, function.offset + relative, what, inFile = false)
        val boundaries = decoded.instructions.map { relative + it.offset }.toSet()
        /** Where the replacement's own jumps go, from the function start. */
        val targets = decoded.instructions.flatMap { it.targets() }.map { relative + it }

        init {
            ensure(decoded.end == replacement.size, "replacement in $what does not decode to whole instructions")
        }

        fun inside(target: Int) = target > relative && target < end

        /**
         * A jump from outside to [target] is safe unless it lands inside, where it must find an instruction
         * of the replacement with the original's bytes either from there on or up to there. A jump that is
         * itself part of an edit switched [together] with this one only runs with the replacement, so an
         * instruction start there is enough.
         */
        fun requireEntry(target: Int, who: String, together: Boolean = false) {
            if (!inside(target)) return
            val at = target - relative
            fun original(from: Int, to: Int) = (from until to).all { function.body[relative + it] == replacement[it] }
            ensure(target in boundaries && (together || original(at, replacement.size) || original(0, at)),
                "$who into the edited bytes at $at of ${replacement.size}")
        }
    }

    // endregion

    // region Edits of literal values and strings

    /**
     * A choice edit inside the literal value buffer, [offset] bytes from its start: a value array and object
     * literals read, such as a number or a string ID. Each choice value in [values] writes its bytes, and any
     * other value, normally "0", keeps [before]; the patched APK ships the bytes of [defaultValue]. Hermes shares
     * value bytes between literals, so the literals reading the edited bytes must be exactly [readers];
     * verify_literals.py checks the same.
     */
    fun dataChoice(offset: Int, key: String, before: ByteArray, values: Map<String, ByteArray>,
                   readers: Collection<HermesLiteral>, defaultValue: String = "0"): HermesEdit {
        val copies = choice(before, values, defaultValue)
        onlyReaders(offset, before.size, readers, key)
        return record(HermesEdit(key, literal(offset, before), before.copyOf(), before.copyOf(), false, DATA,
            copies, defaultValue))
    }

    /**
     * A choice edit in [function]'s code, at [relative], whose bytes there must be [before]: each choice value in
     * [values] writes its instructions, and any other value, normally "0", keeps [before]; the patched APK ships the
     * bytes of [defaultValue]. Every one of them has to be as safe as a switch's ([requireSafeEdit]).
     */
    fun codeChoice(function: HermesFunction, key: String, relative: Int, before: ByteArray, values: Map<String, ByteArray>,
                   defaultValue: String = "0"): HermesEdit {
        val copies = choice(before, values, defaultValue)
        val end = relative.toLong() + before.size
        ensure(relative >= 0 && end <= function.body.size &&
            function.body.copyOfRange(relative, end.toInt()).contentEquals(before),
            "unexpected bytes at ${relative.toString(16)} of ${function.label}")
        ensure(functions.count { it.offset == function.offset && it.body.isNotEmpty() } == 1, "function bytecode is shared")
        copies.values.forEach { requireSafeEdit(function, key, relative, it) }
        return record(HermesEdit(key, function.offset + relative, before.copyOf(), before.copyOf(), false, function.id,
            copies, defaultValue))
    }

    /** Checks a choice edit's bytes and values, and copies them. */
    private fun choice(before: ByteArray, values: Map<String, ByteArray>, defaultValue: String): Map<String, ByteArray> {
        ensure(manifestFormat >= 2, "$app's bundle loader reads no choice edits")
        ensure(before.isNotEmpty() && values.isNotEmpty() && values.values.all { it.size == before.size }, "choice must preserve length")
        ensure((values.keys + defaultValue).all { it.matches(Regex("-?[0-9]+")) }, "choice values must be numbers")
        return values.mapValues { it.value.copyOf() }
    }

    /**
     * A switch edit inside the literal value buffer, [offset] bytes from its start: while [key] is on, the literals
     * read [after] instead of [before]. The literals reading the edited bytes must be exactly [readers].
     */
    fun dataSwitch(offset: Int, key: String, before: ByteArray, after: ByteArray, readers: Collection<HermesLiteral>,
                   defaultEnabled: Boolean = true): HermesEdit {
        ensure(before.isNotEmpty() && before.size == after.size, "edit must preserve literal length")
        onlyReaders(offset, before.size, readers, key)
        return record(HermesEdit(key, literal(offset, before), before.copyOf(), after.copyOf(), defaultEnabled, DATA))
    }

    /**
     * Rewrites string [id] to [text] while [key] is on: its first bytes in the string storage and the length in its
     * string table entry, two equal-length edits. [text] must be ASCII and no longer than the string. Every use of
     * the string reads the new text, so only one that nothing else uses can be rewritten: no property name
     * (identifier), no function name, object key or string switch case, no storage byte shared with another
     * string (Hermes packs strings into each other), loaded by exactly [loads] and read by exactly [readers].
     */
    fun rewriteString(id: Int, text: String, key: String, loads: Collection<Pair<HermesFunction, HermesInstruction>>,
                      readers: Collection<HermesLiteral>, defaultEnabled: Boolean = true) {
        val original = string(id)
        val label = "string \"$original\""
        ensure(text.isNotEmpty() && text.length <= original.length && text.all { it.code in 0x20..0x7e },
            "$label can't hold \"$text\"")
        ensure(!identifiers[id] && stringSmall[id] && !stringWide[id], "$label is not a short one-byte literal string")
        val start = stringOffsets[id]
        val end = start + stringByteLengths[id]
        ensure(stringOffsets.indices.none { other ->
            other != id && stringOffsets[other] < end && start < stringOffsets[other] + stringByteLengths[other]
        }, "$label shares storage with another string")
        ensure(functions.none { it.name == original }, "$label names a function")
        ensure((0 until shapeCount).none { shape -> id in shapeKeyIds(shape) }, "$label is an object key")
        ensure(functions.filter { it.body.isNotEmpty() && names[it.id]?.switchesOnStrings != false }.none { function ->
            instructions(function).any { it.op == STRING_SWITCH && id in stringSwitchCases(function, it) }
        }, "$label is a string switch case")
        fun position(load: Pair<HermesFunction, HermesInstruction>) = load.first.offset + load.second.offset
        ensure(stringLoads(id).map(::position).toSet() == loads.map(::position).toSet(), "$label is loaded elsewhere")
        val read = literals.filter { literal ->
            literalValues(literal).any { it.type in setOf(4, 5) && it.value == id.toLong() }
        }.map { it.function.offset + it.instruction.offset }.toSet()
        ensure(read == readers.map { it.function.offset + it.instruction.offset }.toSet(), "$label is read by other literals")
        val entry = stringTable + id * 4 + 3
        record(HermesEdit(key, entry, byteArrayOf(bytes[entry]), byteArrayOf(text.length.toByte()), defaultEnabled, DATA))
        val storage = stringStorage + start
        record(HermesEdit(key, storage, bytes.copyOfRange(storage, storage + text.length),
            text.toByteArray(StandardCharsets.ISO_8859_1), defaultEnabled, DATA))
    }

    /** The string IDs of a StringSwitchImm's cases, from its (string ID, offset) jump table. */
    private fun stringSwitchCases(function: HermesFunction, switch: HermesInstruction): List<Int> {
        val start = align(function.offset + switch.offset + switch.u32(6))
        return (0 until switch.u32(14)).map { case -> u32(start + case * 8) }
    }

    private fun onlyReaders(offset: Int, length: Int, readers: Collection<HermesLiteral>, key: String) {
        ensure(readers.isNotEmpty(), "$key names no literal readers")
        fun HermesLiteral.position() = function.offset + instruction.offset
        val actual = literalsReading(offset, offset + length).map { it.position() }.toSet()
        ensure(actual == readers.map { it.position() }.toSet(), "$key: other literals share the edited values")
    }

    private fun literal(offset: Int, before: ByteArray): Int {
        literal(offset, before.size)
        return literalStart + offset
    }

    // endregion

    // region The edit list and what is written

    private fun record(edit: HermesEdit): HermesEdit {
        requireNew(edit)
        changes += edit
        return edit
    }

    private fun requireNew(edit: HermesEdit) {
        val offset = edit.offset
        val size = edit.original.size
        ensure(edit.key.matches(Regex("[a-z][a-z0-9_]*")), "invalid setting key")
        ensure(size > 0, "empty edit")
        ensure(bytes.copyOfRange(offset, offset + size).contentEquals(edit.original), "original bytes differ")
        ensure(changes.none { offset < it.offset + it.original.size && it.offset < offset + size },
            "overlapping Hermes edits")
        // The runtime loader keeps one value per key: a switch or a choice, with one default.
        ensure(changes.filter { it.key == edit.key }.all {
            (it.values == null) == (edit.values == null) && it.defaultEnabled == edit.defaultEnabled &&
                it.defaultValue == edit.defaultValue
        }, "${edit.key} mixes edit kinds or defaults")
    }

    /**
     * What Morphe's hermesPatch replaces, as (original, replacement) hexadecimal pairs. Full original
     * function bodies make its first-match byte replacement unambiguous. Literal and string edits get the
     * shortest window around them, in steps of 8 bytes, whose original bytes are unique.
     */
    fun replacements(): Set<Pair<String, String>> {
        val code = changes.filter { it.functionId != DATA }.groupBy { it.functionId }.map { (id, edits) ->
            val function = functions[id]
            ensure(bytes.positions(function.body).singleOrNull() == function.offset,
                "function pattern is not globally unique")
            val replacement = function.body.copyOf()
            edits.forEach { it.embedded.copyInto(replacement, it.offset - function.offset) }
            function.body.toHex() to replacement.toHex()
        }
        val data = dataWindows().map { window ->
            val original = bytes.copyOfRange(window.first, window.last + 1)
            val replacement = original.copyOf()
            changes.filter { it.functionId == DATA && it.offset in window }
                .forEach { it.embedded.copyInto(replacement, it.offset - window.first) }
            original.toHex() to replacement.toHex()
        }
        return (code + data).toSet()
    }

    private fun dataWindows(): List<IntRange> {
        // Data edits are literal values or strings (table entries and storage); a window stays in its edit's region.
        val regions = listOf(
            literalStart until literalStart + literalSize,
            stringTable until stringTable + strings.size * 4,
            stringStorage until stringStorage + stringStorageSize,
        )
        fun region(window: IntRange) = regions.singleOrNull { window.first in it && window.last in it }
            ?: fail("data edit outside the literal buffer and string tables")
        var windows = changes.filter { it.functionId == DATA }.sortedBy { it.offset }
            .map { it.offset until it.offset + it.original.size }
        val unique = HashSet<IntRange>()
        while (true) {
            // Merge windows that touch, then widen each one whose bytes also occur elsewhere.
            windows = windows.fold(mutableListOf<IntRange>()) { merged, window ->
                val last = merged.lastOrNull()
                if (last != null && window.first <= last.last + 1) {
                    merged[merged.size - 1] = last.first..maxOf(last.last, window.last)
                } else merged += window
                merged
            }
            val ambiguous = windows.indexOfFirst {
                it !in unique && bytes.positions(bytes.copyOfRange(it.first, it.last + 1)).size != 1
            }
            unique += if (ambiguous < 0) windows else windows.take(ambiguous)
            if (ambiguous < 0) return windows
            val window = windows[ambiguous]
            ensure(window.last - window.first < 256, "no unique window around data edit at ${window.first}")
            val bounds = region(window)
            windows = windows.toMutableList().also {
                it[ambiguous] = maxOf(bounds.first, window.first - 8)..minOf(bounds.last, window.last + 8)
            }
        }
    }

    /** The file the patched APK ships: every edit as a fresh install has it, and the SHA-1 footer over that. */
    open fun preview(): ByteArray = bytes.copyOf().also { result ->
        changes.forEach { it.embedded.copyInto(result, it.offset) }
        digest("SHA-1", result.copyOfRange(0, result.size - 20)).copyInto(result, result.size - 20)
    }

    /**
     * The runtime loader's edit list. A switch edit has `replacement` and a boolean `default`; a choice
     * edit has `values` (choice value to bytes) and the choice value it ships with as `default`.
     */
    fun manifest(): String {
        val entries = changes.sortedBy { it.offset }.joinToString(",") {
            "{\"key\":\"${it.key}\",\"offset\":${it.offset},\"original\":\"${it.original.toHex()}\"," +
                if (it.values == null) {
                    "\"replacement\":\"${it.replacement.toHex()}\",\"default\":${it.defaultEnabled}}"
                } else {
                    it.values.entries.joinToString(",", "\"values\":{", "}") { (value, replacement) ->
                        "\"$value\":\"${replacement.toHex()}\""
                    } + ",\"default\":\"${it.defaultValue}\"}"
                }
        }
        val source = sourceSha256 ?: fail("no manifest for a file that isn't $app's bundle")
        return "{\"format\":$manifestFormat,\"version\":${format.version},\"sourceSha256\":\"$source\"," +
            "\"embeddedSha256\":\"${preview().sha256()}\",\"edits\":[$entries]${manifestTail()}}"
    }

    /** What an app adds to the manifest after the edits: `,"name":value` members, or nothing. */
    protected open fun manifestTail(): String = ""

    // endregion

    protected fun ensure(condition: Boolean, message: String) { if (!condition) fail(message) }
    protected fun fail(message: String): Nothing = throw PatchException("$app Hermes: $message")

    private fun u8(offset: Int): Int = bytes[offset].toInt() and 255
    private fun u32Bits(offset: Int): Long {
        checkedEnd(offset, 4, 1)
        return (0..3).fold(0L) { value, index -> value or (u8(offset + index).toLong() shl (8 * index)) }
    }
    protected fun u32(offset: Int): Int = u32Bits(offset).also {
        ensure(it <= Int.MAX_VALUE, "integer outside supported file size")
    }.toInt()
    protected fun checkedEnd(offset: Int, count: Int, size: Int): Int {
        val end = offset.toLong() + count.toLong() * size
        ensure(offset >= 0 && count >= 0 && end <= bytes.size - 20, "table or function outside bundle")
        return end.toInt()
    }
    protected fun align(offset: Int) = (offset + 3) and -4

    /** The byte this bundle's version writes for [op], a [HermesOp]. */
    private fun raw(op: Int): Byte = format.opcode(op).toByte()

    /** The instruction at [offset] of [body] as a [HermesOp], or -1 for a byte that is no opcode. */
    private fun opAt(body: ByteArray, offset: Int): Int = format.op(body[offset].toInt() and 255)

    companion object {
        /** [HermesEdit.functionId] of an edit outside function bytecode: a literal value or a string. */
        const val DATA = -1

        /** Function flags: has an exception table, has debug information, has a large header. */
        private const val HAS_EXCEPTION_HANDLER = 0x08
        private const val METADATA = 0x18
        private const val OVERFLOWED = 0x20

        /** Value bytes of each serialized literal type. */
        private val LITERAL_WIDTHS = intArrayOf(0, 0, 0, 8, 4, 2, 0, 4)

        /** Instructions a replaced prologue may contain: environment, global, parameter and property loads. */
        private val PROLOGUE = setOf(GET_PARENT_ENVIRONMENT, LOAD_FROM_ENVIRONMENT, GET_GLOBAL_OBJECT,
            CREATE_FUNCTION_ENVIRONMENT, CREATE_TOP_LEVEL_ENVIRONMENT, GET_BY_ID_SHORT, GET_BY_ID, TRY_GET_BY_ID,
            LOAD_PARAM, LOAD_THIS_NS)
    }
}

/** A function of the bundle: its bytecode ([body], at file offset [offset]) and what its header says. */
internal data class HermesFunction(val id: Int, val name: String, val offset: Int, val body: ByteArray,
    val frameSize: Int, val numberRegisters: Int, val nonPointerRegisters: Int, val flags: Int,
    val headerOffset: Int = 0, val largeHeader: Boolean = false) {
    val label get() = name.ifEmpty { "anonymous function" }
}

/** A byte pattern with named bytes, as [HermesBundle.matches] describes it. */
internal class HermesPattern(pattern: String, private val fail: (String) -> Nothing) {
    private val tokens = pattern.trim().split(Regex("\\s+"))
    val size get() = tokens.size
    /** Per byte: its value, or -1 for one that is named or free. */
    private val bytes = IntArray(size) { if (tokens[it].matches(BYTE)) tokens[it].toInt(16) else -1 }

    init {
        if (bytes[0] < 0 || tokens.any { it != "??" && !it.matches(BYTE) && !it.matches(NAME) }) fail("invalid bytecode pattern $pattern")
    }

    fun matchAt(function: HermesFunction, at: Int): HermesMatch? {
        val body = function.body
        for (i in bytes.indices) if (bytes[i] >= 0 && (body[at + i].toInt() and 255) != bytes[i]) return null
        val named = HashMap<String, Int>()
        for (i in bytes.indices) {
            if (bytes[i] >= 0 || tokens[i] == "??") continue
            val value = body[at + i].toInt() and 255
            if (named.getOrPut(tokens[i]) { value } != value) return null
        }
        return HermesMatch(function, at, size, named, fail)
    }

    /** The pattern's bytes with the values of [named] for its names. */
    fun write(named: Map<String, Int>) = ByteArray(size) { i ->
        (if (bytes[i] >= 0) bytes[i] else named[tokens[i]] ?: fail("no value for ${tokens[i]}")).toByte()
    }

    private companion object {
        val BYTE = Regex("[0-9a-fA-F]{2}")
        val NAME = Regex("[a-z][A-Za-z0-9]{2,}")
    }
}

/** Where [HermesBundle.matches] found a pattern: [size] bytes at [at] of [function], and what its names stood for. */
internal class HermesMatch(val function: HermesFunction, val at: Int, val size: Int, private val named: Map<String, Int>,
                           private val fail: (String) -> Nothing) {
    val end get() = at + size

    operator fun get(name: String): Int = named[name] ?: fail("no $name in the match in ${function.label}")

    /** The bytes of [pattern], in which a name stands for what it stood for in this match. */
    fun bytes(pattern: String): ByteArray = HermesPattern(pattern, fail).write(named)
}

/**
 * One edit the runtime loader can switch. A switch edit writes [replacement] while its setting is on;
 * a choice edit writes the [values] entry of the setting's value, or keeps [original].
 */
internal data class HermesEdit(val key: String, val offset: Int, val original: ByteArray,
    val replacement: ByteArray, val defaultEnabled: Boolean, val functionId: Int,
    val values: Map<String, ByteArray>? = null, val defaultValue: String? = null) {
    /** The bytes the patched APK ships, which a fresh install with default settings runs. */
    val embedded: ByteArray get() = when {
        values != null -> values[defaultValue] ?: original
        defaultEnabled -> replacement
        else -> original
    }
}

/**
 * One decoded instruction at [offset] from its function's start: its [opcode] byte as the bundle's version
 * numbers it, and [op], the same instruction as a [HermesOp], which reads the same for every version. A
 * switch carries [switchTargets]: its default, then every case, from the function start, read from its jump
 * table by [HermesBundle.instructions].
 */
internal class HermesInstruction(val offset: Int, val opcode: Int, val bytes: ByteArray,
                                 val switchTargets: List<Int> = emptyList(), val op: Int = opcode,
                                 private val jump: Int? = null) {
    fun u8(index: Int) = bytes[index].toInt() and 255
    fun u16(index: Int) = u8(index) or (u8(index + 1) shl 8)
    fun u32(index: Int) = u16(index) or (u16(index + 2) shl 16)

    /** Where a plain jump goes, from the function start, or null for anything else, switches included. */
    fun target(): Int? = jump

    /** Every place this instruction can transfer control to other than the next instruction: a jump's or a switch's. */
    fun targets(): List<Int> = listOfNotNull(jump) + switchTargets

    /** The string ID of the property a GetById variant reads, or null. */
    fun propertyId(): Int? = when (op) {
        GET_BY_ID_SHORT -> u8(4)
        GET_BY_ID, TRY_GET_BY_ID -> u16(4)
        GET_BY_ID_LONG, TRY_GET_BY_ID_LONG -> u32(4)
        else -> null
    }

    /** The string ID a LoadConstString variant loads, or null. */
    fun stringLoaded(): Int? = when (op) {
        LOAD_CONST_STRING -> u16(2)
        LOAD_CONST_STRING_LONG_INDEX -> u32(2)
        else -> null
    }
}

/** An array or object literal [instruction] in [function], whose values occupy value-buffer bytes [start, end). */
internal class HermesLiteral(val function: HermesFunction, val instruction: HermesInstruction, val keys: List<String?>?,
    val start: Int, val end: Int)

/** One value of a literal: its type tag, its value (a string ID for strings), and its bytes' value-buffer offset and width. */
internal data class HermesLiteralValue(val type: Int, val value: Long, val offset: Int, val width: Int)

/** The bytes of [value], hexadecimal with optional whitespace; [app] starts the error. */
internal fun hexBytes(value: String, app: String = "Lurk"): ByteArray {
    val compact = value.filterNot { it.isWhitespace() }
    if (compact.length % 2 != 0) throw PatchException("$app Hermes: odd hexadecimal string")
    return compact.chunked(2).map { it.toInt(16).toByte() }.toByteArray()
}

internal fun ByteArray.toHex() = joinToString("") { "%02x".format(it.toInt() and 255) }
internal fun ByteArray.sha256() = digest("SHA-256", this).toHex()
internal fun digest(name: String, value: ByteArray): ByteArray = MessageDigest.getInstance(name).digest(value)
/** Every offset at which [pattern] occurs, overlapping ones too. */
internal fun ByteArray.positions(pattern: ByteArray): List<Int> {
    if (pattern.isEmpty() || pattern.size > size) return emptyList()
    val matches = mutableListOf<Int>()
    if (size > 4096 && pattern.size > 3) {
        // The whole bundle: Horspool's search, which skips ahead by how far the byte under the pattern's last one is
        // from the pattern's end.
        val last = pattern.size - 1
        val skip = IntArray(256) { pattern.size }
        for (index in 0 until last) skip[pattern[index].toInt() and 255] = last - index
        var offset = 0
        while (offset <= size - pattern.size) {
            val under = this[offset + last]
            if (under == pattern[last]) {
                var index = 0
                while (index < last && this[offset + index] == pattern[index]) index++
                if (index == last) matches += offset
            }
            offset += skip[under.toInt() and 255]
        }
        return matches
    }
    for (offset in 0..size - pattern.size) {
        if (this[offset] != pattern[0]) continue
        var index = 1
        while (index < pattern.size && this[offset + index] == pattern[index]) index++
        if (index == pattern.size) matches += offset
    }
    return matches
}
