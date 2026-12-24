package app.plexseek.patches.plex.player

import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.patch
import app.morphe.patcher.patch.resourceFile
import app.plexseek.patches.shared.Constants.COMPATIBILITY_PLEX
import java.security.MessageDigest

private const val BUNDLE = "assets/index.android.bundle"

// Hermes bytecode magic, little endian, followed by the bytecode version (uint32).
private val HERMES_MAGIC = byteArrayOf(
    0xc6.toByte(), 0x1f, 0xbc.toByte(), 0x03, 0xc1.toByte(), 0x03, 0x19, 0x1f
)
private const val VERSION_OFFSET = 8

private const val SHA1_BYTES = 20

/*
 * The player is chosen by `resolvePlayerNext(...)` in the JavaScript bundle. Its last step is
 *
 *     return isDev || isEmployeeAccount || gates.playerNext            (2026.23.1)
 *     return isDev || isExperimentalAccount || gates.playerNext        (2026.24.1)
 *
 * and is reached only when Vega/Kepler, the `player_next_kill` gate (`gates.kill`), Web TV
 * (2026.24.1) and the setting values "on" and "off" have not already decided. The patch turns
 * the first two operands into `true`:
 *
 *     JmpTrue rA (isDev) ; Mov rA, rE (isEmployee/isExperimentalAccount)
 *  -> LoadConstTrue rA   ; LoadConstTrue rA ; LoadConstTrue rA
 *
 * The next `JmpTrue rA` then always takes the "new player" exit. Same length, same instruction
 * boundaries everywhere else, no jump offset changes.
 *
 * Every pattern starts at the kill gate and also covers the "off" comparison, so a match proves
 * that both still return false before the replaced instructions: "Off" and the kill gate keep
 * winning.
 *
 * Hermes renumbered its opcodes between bytecode versions 96 and 99, and the 2026.24.1 compiler
 * inlines resolvePlayerNext into its two callers (isPlayerNext and the hook useIsPlayerNext),
 * so that build has three copies of the decision, all of which are patched. The standalone
 * function is no longer called there, but it is exported, so it is kept in line with its copies.
 */

/**
 * One shape of the decision in the bytecode. Pattern syntax, one instruction per line,
 * `//` starts a comment:
 * - `3f`: a literal byte;
 * - `..`: any byte (inline cache slots);
 * - `rX`: one byte, a register; every `rX` of one match holds the same value;
 * - `@name`: a 16-bit string table id; one bundle must use the same id at every site;
 * - `[` and `]`: the bytes the replacement overwrites.
 * The replacement uses literals and the registers captured by the pattern.
 */
private class Shape(
    val site: String,
    val bytecodeVersion: Int,
    val expectedSites: Int,
    pattern: String,
    replacement: String,
) {
    private val tokens = mutableListOf<Token>()
    private val replacementTokens: List<Token>
    val replacedOffset: Int

    init {
        var start = -1
        var end = -1
        var offset = 0
        for (word in pattern.lines().map { it.substringBefore("//") }.flatMap { it.split(WHITESPACE) }) {
            when (word) {
                "" -> continue
                "[" -> start = offset
                "]" -> end = offset
                else -> parseToken(word).also { tokens += it; offset += it.size }
            }
        }
        replacementTokens = replacement.split(WHITESPACE).filter { it.isNotEmpty() }.map(::parseToken)
        replacedOffset = start
        check(tokens.first() is Token.Literal) { "$site: a pattern must start with a literal byte" }
        check(start >= 0 && end - start == replacementTokens.sumOf { it.size }) {
            "$site: the replacement must be as long as the bracketed bytes"
        }
        check(replacementTokens.all { it is Token.Literal || it is Token.Register }) {
            "$site: a replacement holds only literals and registers"
        }
    }

    /** Start offsets and captures of every occurrence in [bytes]. */
    fun findIn(bytes: ByteArray): List<Match> {
        val size = tokens.sumOf { it.size }
        val first = (tokens.first() as Token.Literal).value
        val found = mutableListOf<Match>()
        for (start in 0..bytes.size - size) {
            if (bytes[start] != first) continue
            matchAt(bytes, start)?.let { found += Match(this, start, it) }
        }
        return found
    }

    private fun matchAt(bytes: ByteArray, start: Int): Map<String, Int>? {
        val captures = mutableMapOf<String, Int>()
        var at = start
        for (token in tokens) {
            when (token) {
                is Token.Literal -> if (bytes[at] != token.value) return null
                Token.Wildcard -> Unit
                is Token.Register, is Token.StringId -> {
                    val value = if (token is Token.StringId) {
                        (bytes[at].toInt() and 0xff) or ((bytes[at + 1].toInt() and 0xff) shl 8)
                    } else {
                        bytes[at].toInt() and 0xff
                    }
                    if (captures.getOrPut(token.name) { value } != value) return null
                }
            }
            at += token.size
        }
        return captures
    }

    fun replacementFor(match: Match): ByteArray = replacementTokens.map {
        when (it) {
            is Token.Literal -> it.value
            is Token.Register -> match.captures.getValue(it.name).toByte()
            else -> error("unreachable")
        }
    }.toByteArray()
}

private val WHITESPACE = Regex("\\s+")

private class Match(val shape: Shape, val start: Int, val captures: Map<String, Int>)

private sealed interface Token {
    val size: Int
    val name: String get() = ""

    class Literal(val value: Byte) : Token {
        override val size = 1
    }

    data object Wildcard : Token {
        override val size = 1
    }

    class Register(override val name: String) : Token {
        override val size = 1
    }

    class StringId(override val name: String) : Token {
        override val size = 2
    }
}

private fun parseToken(word: String): Token = when {
    word == ".." -> Token.Wildcard
    word.startsWith("r") && word.length > 1 -> Token.Register(word)
    word.startsWith("@") && word.length > 1 -> Token.StringId(word)
    word.length == 2 -> Token.Literal(word.toInt(16).toByte())
    else -> throw IllegalArgumentException("Bad pattern token: $word")
}

private val SHAPES = listOf(
    // Plex 2026.23.1. isPlayerNext and useIsPlayerNext call this function.
    Shape(
        site = "resolvePlayerNext",
        bytecodeVersion = 96,
        expectedSites = 1,
        pattern = """
            37 rK rG .. @kill        // GetById          rK, rG (gates), "kill"
            90 2c rK                 // JmpTrue          :killed, rK
            73 rS @on                // LoadConstString  rS, "on"
            bc 21 rV rS              // JStrictEqual     :on, rV (setting), rS
            73 rS @off               // LoadConstString  rS, "off"
            bc 15 rV rS              // JStrictEqual     :off, rV, rS
            [ 90 06 rA               // JmpTrue          :dev, rA (isDev)
              08 rA rE ]             // Mov              rA, rE (isEmployeeAccount)
            90 09 rA                 // dev: JmpTrue     :ret, rA
            37 rA rG .. @playerNext  // GetById          rA, rG, "playerNext"
            5c rA                    // ret: Ret         rA
            79 rR 5c rR              // off:    LoadConstFalse rR; Ret rR
            78 rR 5c rR              // on:     LoadConstTrue rR; Ret rR
            79 rR 5c rR              // killed: LoadConstFalse rR; Ret rR
            78 rR 5c rR              // (Vega/Kepler, tested first): LoadConstTrue rR; Ret rR
        """,
        replacement = "78 rA 78 rA 78 rA", // LoadConstTrue rA, three times
    ),
    // Plex 2026.24.1: the function itself, no longer called but exported.
    Shape(
        site = "resolvePlayerNext",
        bytecodeVersion = 99,
        expectedSites = 1,
        pattern = """
            45 rK rG .. @kill        // GetById          rK, rG (gates), "kill"
            b1 33 rK                 // JmpTrue          :killed, rK
            b1 2c rW                 // JmpTrue          :webtv, rW (isWebtv)
            90 rS @on                // LoadConstString  rS, "on"
            d4 21 rV rS              // JStrictEqual     :on, rV (setting), rS
            90 rS @off               // LoadConstString  rS, "off"
            d4 15 rV rS              // JStrictEqual     :off, rV, rS
            [ b1 06 rA               // JmpTrue          :dev, rA (isDev)
              10 rA rE ]             // Mov              rA, rE (isExperimentalAccount)
            b1 09 rA                 // dev: JmpTrue     :ret, rA
            45 rA rG .. @playerNext  // GetById          rA, rG, "playerNext"
            76 rA                    // ret: Ret         rA
            96 rR 76 rR              // off:    LoadConstFalse rR; Ret rR
            95 rR 76 rR              // on:     LoadConstTrue rR; Ret rR
            95 rR 76 rR              // webtv:  LoadConstTrue rR; Ret rR
            96 rR 76 rR              // killed: LoadConstFalse rR; Ret rR
            95 rR 76 rR              // (Vega/Kepler, tested first): LoadConstTrue rR; Ret rR
        """,
        replacement = "95 rA 95 rA 95 rA", // LoadConstTrue rA, three times
    ),
    // Plex 2026.24.1: the copies inlined into isPlayerNext and useIsPlayerNext, which every
    // caller uses. The result register rR is loaded before each conditional exit.
    Shape(
        site = "resolvePlayerNext inlined into isPlayerNext / useIsPlayerNext",
        bytecodeVersion = 99,
        expectedSites = 2,
        pattern = """
            45 rK rG .. @kill        // GetById          rK, rG (gates), "kill"
            96 rR                    // LoadConstFalse   rR
            b1 2e rK                 // JmpTrue          :ret, rK
            95 rR                    // LoadConstTrue    rR
            b1 29 rW                 // JmpTrue          :ret, rW (isWebtv)
            90 rS @on                // LoadConstString  rS, "on"
            95 rR                    // LoadConstTrue    rR
            d4 20 rV rS              // JStrictEqual     :ret, rV (setting), rS
            90 rS @off               // LoadConstString  rS, "off"
            96 rR                    // LoadConstFalse   rR
            d4 16 rV rS              // JStrictEqual     :ret, rV, rS
            [ b1 06 rA               // JmpTrue          :dev, rA (isDev)
              10 rA rE ]             // Mov              rA, rE (isExperimentalAccount)
            b1 09 rA                 // dev: JmpTrue     :gate, rA
            45 rA rG .. @playerNext  // GetById          rA, rG, "playerNext"
            10 rR rA                 // gate: Mov        rR, rA
            76 rR                    // ret: Ret         rR
        """,
        replacement = "95 rA 95 rA 95 rA", // LoadConstTrue rA, three times
    ),
)

@Suppress("unused")
val nextPlayerByDefaultPatch = patch(
    name = "Use the new player by default",
    description = "Makes the Next Player setting use the new player when it is left on Automatic, instead " +
        "of waiting for Plex to roll it out to your account. Choosing Off still gives the previous player.",
    default = true
) {
    compatibleWith(COMPATIBILITY_PLEX)

    execute {
        val file = resourceFile(BUNDLE)
        val bundle = file.readBytes()

        if (bundle.size < VERSION_OFFSET + 4 + SHA1_BYTES || !bundle.startsWith(HERMES_MAGIC)) {
            throw PatchException("$BUNDLE is not Hermes bytecode")
        }
        val version = bundle.readIntLe(VERSION_OFFSET)
        val shapes = SHAPES.filter { it.bytecodeVersion == version }
        if (shapes.isEmpty()) {
            val known = SHAPES.map { it.bytecodeVersion }.distinct().joinToString(" and ")
            throw PatchException("$BUNDLE is Hermes bytecode version $version, this patch knows versions $known")
        }

        val matches = shapes.flatMap { shape ->
            shape.findIn(bundle).also {
                if (it.size != shape.expectedSites) {
                    throw PatchException(
                        "Expected ${shape.expectedSites} match(es) for ${shape.site} in $BUNDLE " +
                            "(Hermes bytecode version $version), found ${it.size}"
                    )
                }
            }
        }

        // Every site must read the same "kill", "on", "off" and "playerNext" strings.
        val stringIds = matches.flatMap { it.captures.entries }.filter { it.key.startsWith("@") }
            .groupBy({ it.key }, { it.value }).mapValues { it.value.toSet() }
        if (stringIds.values.any { it.size != 1 } || stringIds.values.flatten().toSet().size != stringIds.size) {
            throw PatchException("The resolvePlayerNext sites in $BUNDLE do not use the same strings: $stringIds")
        }

        // The file ends with the SHA-1 of everything before it. Keep it valid if it was.
        val bodyLength = bundle.size - SHA1_BYTES
        val hadValidHash = sha1(bundle, bodyLength).contentEquals(bundle.copyOfRange(bodyLength, bundle.size))

        matches.forEach { it.shape.replacementFor(it).copyInto(bundle, it.start + it.shape.replacedOffset) }
        if (hadValidHash) sha1(bundle, bodyLength).copyInto(bundle, bodyLength)

        file.writeBytes(bundle)
    }
}

private fun sha1(bytes: ByteArray, length: Int): ByteArray =
    MessageDigest.getInstance("SHA-1").apply { update(bytes, 0, length) }.digest()

private fun ByteArray.startsWith(prefix: ByteArray) =
    size >= prefix.size && prefix.indices.all { this[it] == prefix[it] }

private fun ByteArray.readIntLe(at: Int): Int =
    (0 until 4).sumOf { (this[at + it].toInt() and 0xff) shl (8 * it) }
