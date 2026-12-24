package dev.rea.morphe.patches.common

internal data class DexInstructionPools(
    val strings: Long, val types: Long, val fields: Long, val methods: Long, val protos: Long,
    val callSites: Long, val methodHandles: Long,
)

/** Structural instruction and entry-reachability checks, not a full DEX verifier. */
internal class DexInstructions(
    private val data: ByteArray,
    private val byteStart: Int,
    private val size: Int,
    private val node: String,
    private val targetId: String,
    private val siteId: String?,
    private val version: Int,
    private val pools: DexInstructionPools,
) {
    data class Instruction(val codeUnitOffset: Int, val widthUnits: Int, val firstUnit: Int) {
        val byteOffset: Int get() = codeUnitOffset * 2
        val opcode: Int get() = firstUnit and 0xff
        val highByte: Int get() = firstUnit ushr 8
    }

    val terminalPair: Pair<Instruction, Instruction>? = decode()

    private fun decode(): Pair<Instruction, Instruction>? {
        if (byteStart < 0 || size < 0 || byteStart + 2L * size > data.size) invalid()
        val starts = ByteArray(size)
        var cursor = 0
        while (cursor < size) {
            val first = unit(cursor)
            val opcode = first and 0xff
            val kind = if (opcode == 0 && first != 0) first ushr 8 else 0
            val width = if (kind == 0) widths[opcode].toLong() else payloadWidth(cursor, kind)
            if (width <= 0 || cursor + width > size) invalid()
            if (kind == 0) checkReferences(cursor, opcode)
            else checkSwitchKeys(cursor, kind)
            starts[cursor] = (kind + 1).toByte()
            cursor += width.toInt()
        }
        fun explicitTargets(start: Int, visit: (Int) -> Unit) {
            val first = unit(start)
            fun branch(delta: Int, allowZero: Boolean = false) {
                if (!allowZero && delta == 0) invalid()
                val destination = target(starts, start, delta, EXECUTABLE)
                if ((unit(destination) and 0xff) in 0x0a..0x0d) invalid()
                visit(destination)
            }
            when (first and 0xff) {
                0x28 -> branch((first ushr 8).toByte().toInt())
                0x29, in 0x32..0x3d -> branch(unit(start + 1).toShort().toInt())
                0x2a -> branch(uint(start + 1).toInt(), allowZero = true)
                0x26 -> target(starts, start, uint(start + 1).toInt(), ARRAY_PAYLOAD)
                0x2b, 0x2c -> {
                    val packed = first and 0xff == 0x2b
                    val payload = target(starts, start, uint(start + 1).toInt(),
                        if (packed) PACKED_PAYLOAD else SPARSE_PAYLOAD)
                    val count = unit(payload + 1)
                    val targets = payload + if (packed) 4 else 2 + 2 * count
                    repeat(count) { branch(uint(targets + 2 * it).toInt(), allowZero = true) }
                }
            }
        }
        for (start in starts.indices) {
            if (starts[start] == EXECUTABLE) explicitTargets(start) { }
        }
        val reachable = BooleanArray(size)
        val pending = ArrayDeque<Int>()
        fun enqueue(start: Int) {
            if (start !in starts.indices || starts[start] != EXECUTABLE) invalid()
            if (!reachable[start]) {
                reachable[start] = true
                pending.addLast(start)
            }
        }
        enqueue(0)
        if ((unit(0) and 0xff) in 0x0a..0x0d) invalid()
        while (pending.isNotEmpty()) {
            val start = pending.removeLast()
            val opcode = unit(start) and 0xff
            explicitTargets(start, ::enqueue)
            if (opcode in 0x0e..0x11 || opcode == 0x27 || opcode in 0x28..0x2a) continue
            val next = start + widths[opcode]
            enqueue(next)
            when (unit(next) and 0xff) {
                // The immediate result consumer of an invoke/filled-new-array is legal fallthrough.
                in 0x0a..0x0c -> if (opcode !in 0x6e..0x72 && opcode !in 0x74..0x78 &&
                    opcode !in 0xfa..0xfd && opcode !in 0x24..0x25) invalid()
                0x0d -> invalid()
            }
        }
        var lastReachable: Instruction? = null
        for (start in starts.indices.reversed()) {
            if (starts[start] == 0.toByte()) continue
            if (reachable[start]) {
                val first = unit(start)
                val instruction = Instruction(start, widths[first and 0xff].toInt(), first)
                val last = lastReachable
                if (last != null) {
                    return if (start + instruction.widthUnits == last.codeUnitOffset) instruction to last else null
                }
                lastReachable = instruction
            } else if (lastReachable == null && starts[start] == EXECUTABLE) {
                if (unit(start) != 0 || start % 2 == 0 || start + 1 >= size ||
                    starts[start + 1] <= EXECUTABLE
                ) return null
            }
        }
        return null
    }

    fun unit(index: Int): Int {
        val offset = byteStart + 2 * index
        return (data[offset].toInt() and 0xff) or ((data[offset + 1].toInt() and 0xff) shl 8)
    }

    fun uint(index: Int): Long = unit(index).toLong() or (unit(index + 1).toLong() shl 16)

    private fun payloadWidth(start: Int, kind: Int): Long {
        if (start % 2 != 0 || start + 2L > size) invalid()
        val operand = unit(start + 1)
        return when (kind) {
            1, 2 -> {
                if (operand == 0) invalid()
                if (kind == 1) 4 + 2L * operand else 2 + 4L * operand
            }
            3 -> {
                if (start + 4L > size) invalid()
                val count = uint(start + 2)
                if (count != 0L && operand !in arrayElementWidths) invalid()
                4 + (count * operand + 1) / 2
            }
            else -> invalid()
        }
    }

    private fun checkSwitchKeys(start: Int, kind: Int) {
        if (kind != 1 && kind != 2) return
        val count = unit(start + 1)
        val first = uint(start + 2).toInt()
        if (kind == 1) {
            if (first.toLong() + count - 1 > Int.MAX_VALUE) invalid()
        } else {
            var previous = first
            for (index in 1 until count) {
                val key = uint(start + 2 + index * 2).toInt()
                if (key <= previous) invalid()
                previous = key
            }
        }
    }

    private fun checkReferences(start: Int, opcode: Int) {
        if (opcode in 0xfa..0xfd && version < 38 || opcode in 0xfe..0xff && version < 39) invalid()
        fun check(index: Long, count: Long) {
            if (index >= count) invalid()
        }
        when (opcode) {
            0x1a -> check(unit(start + 1).toLong(), pools.strings)
            0x1b -> check(uint(start + 1), pools.strings)
            0x1c, 0x1f, 0x20, in 0x22..0x25 -> check(unit(start + 1).toLong(), pools.types)
            in 0x52..0x6d -> check(unit(start + 1).toLong(), pools.fields)
            in 0x6e..0x72, in 0x74..0x78 -> check(unit(start + 1).toLong(), pools.methods)
            0xfa, 0xfb -> {
                check(unit(start + 1).toLong(), pools.methods)
                check(unit(start + 3).toLong(), pools.protos)
            }
            0xfc, 0xfd -> check(unit(start + 1).toLong(), pools.callSites)
            0xfe -> check(unit(start + 1).toLong(), pools.methodHandles)
            0xff -> check(unit(start + 1).toLong(), pools.protos)
        }
    }

    private fun target(starts: ByteArray, start: Int, delta: Int, kind: Byte): Int {
        val destination = start.toLong() + delta
        if (destination !in 0L until size.toLong() || starts[destination.toInt()] != kind) invalid()
        return destination.toInt()
    }

    private fun invalid(): Nothing =
        failDiagnostic(ValidationPhase.STRUCTURAL_DECODING, DiagnosticCode.INVALID_ARTIFACT,
            node, targetId, siteId, "instructions")

    private companion object {
        const val EXECUTABLE: Byte = 1
        const val PACKED_PAYLOAD: Byte = 2
        const val SPARSE_PAYLOAD: Byte = 3
        const val ARRAY_PAYLOAD: Byte = 4
        val arrayElementWidths = setOf(1, 2, 4, 8)

        // Indexed by opcode, one row per high nibble. Zero marks unused standard opcodes.
        val widths = byteArrayOf(
            1,1,2,3,1,2,3,1,2,3,1,1,1,1,1,1,
            1,1,1,2,3,2,2,3,5,2,2,3,2,1,1,2,
            2,1,2,2,3,3,3,1,1,2,3,3,3,2,2,2,
            2,2,2,2,2,2,2,2,2,2,2,2,2,2,0,0,
            0,0,0,0,2,2,2,2,2,2,2,2,2,2,2,2,
            2,2,2,2,2,2,2,2,2,2,2,2,2,2,2,2,
            2,2,2,2,2,2,2,2,2,2,2,2,2,2,3,3,
            3,3,3,0,3,3,3,3,3,0,0,1,1,1,1,1,
            1,1,1,1,1,1,1,1,1,1,1,1,1,1,1,1,
            2,2,2,2,2,2,2,2,2,2,2,2,2,2,2,2,
            2,2,2,2,2,2,2,2,2,2,2,2,2,2,2,2,
            1,1,1,1,1,1,1,1,1,1,1,1,1,1,1,1,
            1,1,1,1,1,1,1,1,1,1,1,1,1,1,1,1,
            2,2,2,2,2,2,2,2,2,2,2,2,2,2,2,2,
            2,2,2,0,0,0,0,0,0,0,0,0,0,0,0,0,
            0,0,0,0,0,0,0,0,0,0,4,4,3,3,2,2,
        )
    }
}
