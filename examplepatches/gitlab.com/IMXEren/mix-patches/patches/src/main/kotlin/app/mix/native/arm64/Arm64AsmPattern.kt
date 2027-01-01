/*
 * Copyright 2026 IMXEren.
 * https://gitlab.com/IMXEren/mix-patches
 *
 * See the included NOTICE file for GPLv3 §7(b) and §7(c) terms that apply to this code.
 */

package app.mix.native.arm64

import app.mix.native.NativeInstruction

/**
 * One instruction per line. `.` matches any instruction; a mnemonic without operands accepts
 * any operands. `?` in an operand is one token wildcard, and `(operand)?` is an optional
 * trailing operand. Repetition is a separate `@?`, `@*`, `@+`, `@{M}`, `@{M,N}` or `@{M,}`
 * suffix, so `ret ?` always describes an operand and `. @*` skips any number of instructions.
 */
class Arm64AsmPattern internal constructor(private val lines: List<String>) {
    private data class Part(val regex: Regex?, val minimum: Int, val maximum: Int)

    private val quantifier = Regex("""^(.*?)\s+@([?*+]|\{\d+(?:,\d*)?\})$""")
    private val optionalOperand = Regex("""^(.*?)(,\s*|\s+)\(([^()]+)\)\?$""")
    private val parts = lines.map { source ->
        val match = quantifier.matchEntire(source)
        val line = match?.groupValues?.get(1) ?: source
        val suffix = match?.groupValues?.get(2)
        require(line.isNotEmpty() && line != "*" && line != "..." && "@" !in line) { "Invalid instruction pattern: $source" }
        val (minimum, maximum) = when (suffix) {
            null -> 1 to 1
            "?" -> 0 to 1
            "*" -> 0 to Int.MAX_VALUE
            "+" -> 1 to Int.MAX_VALUE
            else -> {
                val bounds = suffix.removePrefix("{").removeSuffix("}").split(',', limit = 2)
                val min = bounds[0].toInt()
                val max = bounds.getOrNull(1)?.takeIf { it.isNotEmpty() }?.toInt() ?: if (bounds.size == 1) min else Int.MAX_VALUE
                require(min <= max) { "Invalid repetition range: $source" }
                min to max
            }
        }
        val regex = if (line == ".") null else {
            fun literal(text: String): String = Regex.escape(text.lowercase()).replace("?", "\\E[^,\\[\\]\\s!]+\\Q")
            val optional = optionalOperand.matchEntire(line)
            val body = if (optional != null) {
                literal(optional.groupValues[1]) + "(?:" + literal(optional.groupValues[2] + optional.groupValues[3]) + ")?"
            } else if (line.matches(Regex("[a-z][a-z0-9.]*"))) {
                literal(line) + "(?:\\s+.*)?"
            } else literal(line)
            Regex("^$body$")
        }
        Part(regex, minimum, maximum)
    }

    init {
        require(lines.isNotEmpty()) { "Pattern must contain an instruction" }
    }

    fun bytes(address: Long = 0): ByteArray {
        val result = ByteArray(lines.size * 4)
        lines.forEachIndexed { index, line ->
            require(parts[index].minimum == 1 && parts[index].maximum == 1 && parts[index].regex != null &&
                '?' !in line && '(' !in line) { "Cannot assemble pattern wildcard: $line" }
            val word = encode(line, address + index * 4L)
            for (byteIndex in 0..3) result[index * 4 + byteIndex] = (word ushr (byteIndex * 8)).toByte()
        }
        return result
    }

    /** Match from [start], consuming no more than the supplied instruction window. */
    fun matches(instructions: List<NativeInstruction>, start: Int = 0): Boolean {
        if (start !in instructions.indices) return false
        val memo = HashMap<Pair<Int, Int>, Boolean>()
        fun match(line: Int, index: Int): Boolean = memo.getOrPut(line to index) {
            if (line == parts.size) true else {
                val part = parts[line]
                var position = index
                var count = 0
                while (count < part.minimum && position < instructions.size &&
                    (part.regex == null || part.regex.matches(Arm64Decoder.asm(instructions[position])))) {
                    count++
                    position++
                }
                if (count < part.minimum) false else {
                    var found = match(line + 1, position)
                    while (!found && count < part.maximum && position < instructions.size &&
                        (part.regex == null || part.regex.matches(Arm64Decoder.asm(instructions[position])))) {
                        count++
                        position++
                        found = match(line + 1, position)
                    }
                    found
                }
            }
        }
        return match(0, start)
    }

    private fun encode(line: String, address: Long): Int {
        val parts = line.trim().lowercase().split(Regex("\\s+"), limit = 2)
        val operands = parts.getOrNull(1)?.split(',')?.map(String::trim).orEmpty()
        fun reg(token: String): Int = token.drop(1).toInt()
        return when (parts[0]) {
            "b" -> {
                require(operands.size == 1) { "Unsupported $line" }
                val target = operands[0].removePrefix("0x").toLong(16)
                val delta = target - address
                require(delta % 4 == 0L && delta / 4 in -(1L shl 25) until (1L shl 25)) {
                    "Branch target out of range: $line at 0x${address.toString(16)}"
                }
                0x14000000 or ((delta / 4).toInt() and 0x03ffffff)
            }
            "ret" -> 0xd65f0000.toInt() or (if (operands.isEmpty()) 30 shl 5 else reg(operands[0]) shl 5)
            "nop" -> 0xd503201f.toInt()
            "add", "sub" -> {
                require(operands.size == 3 && operands[2].startsWith("#")) { "Unsupported $line" }
                val wide = operands[0].startsWith("x")
                val immediate = operands[2].removePrefix("#").let {
                    if (it.startsWith("0x")) it.removePrefix("0x").toInt(16) else it.toInt()
                }
                require(immediate in 0..0xfff) { "Immediate out of range: $line" }
                val base = when {
                    parts[0] == "add" && wide -> 0x91000000.toInt()
                    parts[0] == "add" -> 0x11000000
                    wide -> 0xd1000000.toInt()
                    else -> 0x51000000
                }
                base or (immediate shl 10) or (reg(operands[1]) shl 5) or reg(operands[0])
            }
            else -> error("Unsupported instruction: $line")
        }
    }
}

fun asmPattern(assembly: String): Arm64AsmPattern = Arm64AsmPattern(
    assembly.trimIndent().lines().map(String::trim).filter(String::isNotEmpty),
)
