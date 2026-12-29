/*
 * SPDX-License-Identifier: GPL-3.0-only
 */

package app.warunglife.patches.mods

import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.rawResourcePatch
import app.warunglife.patches.shared.Constants.COMPATIBILITY_WARUNGLIFE
import io.airlift.compress.zstd.ZstdDecompressor
import java.nio.ByteBuffer
import java.nio.ByteOrder
import java.security.MessageDigest

private const val INTRO_SCRIPT = "assets/scripts/intro.gdc"

// Godot 4 compiled-script tokens: low 7 bits of the low byte are the type (bit 7 set), bits 8-31 the
// identifier/constant index, upper 32 bits the line.
private const val TOKEN_IDENTIFIER = 2
private const val TOKEN_FUNC = 60
private const val TOKEN_PAREN_OPEN = 77
private const val TOKEN_PAREN_CLOSE = 78

private fun type(token: Long): Int = (token and 0x7F).toInt()

private fun data(token: Long): Int = ((token shr 8) and 0xFFFFFF).toInt()

private fun identifierIndex(buffer: ByteBuffer, name: String): Int {
    val count = buffer.getInt(0)
    var offset = 16
    repeat(count) { index ->
        val length = buffer.getInt(offset)
        val candidate = CharArray(length) {
            (buffer.getInt(offset + 4 + it * 4) xor 0xB6B6B6B6.toInt()).toChar()
        }
        if (String(candidate) == name) return index
        offset += 4 + length * 4
    }
    throw PatchException("Warung Life: identifier $name was not found in $INTRO_SCRIPT.")
}

/**
 * Makes the intro jump straight to the menu. `_ready` ends by calling `_berikutnya()`, which plays the
 * studio-logo (the Neopaw cat) and intro videos before `_ke_menu()` (language choice when none is picked yet,
 * then the main menu). Pointing that one call at `_ke_menu()` skips both videos and keeps the language-choice
 * and menu flow.
 *
 * aircompressor's recompression of this script lands a few bytes over the stock size (libzstd packed it
 * tighter), so the edited script ships pre-edited as a resource named by the stock file's SHA-256 digest —
 * the same pattern `Disable analytics` uses for `papan_online.gdc`. A build whose intro differs has no
 * matching resource and fails here rather than silently producing a corrupt script.
 */
@Suppress("unused")
val warungLifeSkipIntroPatch = rawResourcePatch(
    name = "Skip intro",
    description = "Skips the opening logo/intro videos and goes straight to the menu (the tap-to-skip delay too).",
    default = true,
) {
    compatibleWith(COMPATIBILITY_WARUNGLIFE)
    category("Mods")

    execute {
        val file = get(INTRO_SCRIPT)
        val script = file.readBytes()
        val digest = MessageDigest.getInstance("SHA-256").digest(script).take(6).joinToString("") { "%02x".format(it) }
        val preEdited = object {}.javaClass.getResourceAsStream("/warunglife/intro-$digest.gdc")?.use {
            it.readBytes()
        } ?: throw PatchException(
            "Warung Life: no pre-edited $INTRO_SCRIPT for this build (digest $digest); the intro may have changed.",
        )
        if (preEdited.size != script.size) {
            throw PatchException("Warung Life: pre-edited $INTRO_SCRIPT has the wrong size for this build.")
        }

        val header = ByteBuffer.wrap(script).order(ByteOrder.LITTLE_ENDIAN)
        if (script.size < 21 || String(script, 0, 4, Charsets.US_ASCII) != "GDSC" || header.getInt(4) != 101 ||
            header.getInt(8) == 0
        ) {
            throw PatchException("Warung Life: $INTRO_SCRIPT is not a compressed version 101 GDScript.")
        }
        val original = ByteArray(header.getInt(8))
        ZstdDecompressor().decompress(script, 12, script.size - 12, original, 0, original.size)

        // Verify the pre-edited resource carries exactly the intended single-token change.
        val buffer = ByteBuffer.wrap(original).order(ByteOrder.LITTLE_ENDIAN)
        val tokenCount = buffer.getInt(12)
        // Locate the token array by walking identifiers and constants (same layout checks as GameScript).
        var offset = 16
        repeat(buffer.getInt(0)) { offset += 4 + buffer.getInt(offset) * 4 }
        val floats = mapOf(5 to 2, 7 to 4, 9 to 3, 11 to 4, 13 to 4, 14 to 4, 19 to 4)
        val ints = mapOf(6 to 2, 8 to 4, 10 to 3, 12 to 4)
        fun variantEnd(start: Int): Int {
            val head = buffer.getInt(start)
            val wide = head and (1 shl 16) != 0
            var pos = start + 4
            val kind = head and 0xFFFF
            return when (kind) {
                0 -> pos
                1 -> pos + 4
                2, 3 -> pos + if (wide) 8 else 4
                4, 20, 21 -> pos + 4 + ((buffer.getInt(pos) + 3) and 3.inv())
                26, 27 -> {
                    val count = buffer.getInt(pos) and 0x7FFFFFFF
                    pos += 4
                    repeat(if (kind == 26) count * 2 else count) { pos = variantEnd(pos) }
                    pos
                }
                else -> pos + (floats[kind]?.times(if (wide) 8 else 4) ?: ints[kind]?.times(4)
                    ?: throw PatchException("Warung Life: constant of type $kind in $INTRO_SCRIPT is not supported."))
            }
        }
        repeat(buffer.getInt(4)) { offset = variantEnd(offset) }
        val tokenOffset = offset + buffer.getInt(8) * 16
        if (tokenOffset + tokenCount * 8 != original.size) {
            throw PatchException("Warung Life: $INTRO_SCRIPT has an unexpected layout.")
        }

        fun tokenAt(index: Int): Long = buffer.getLong(tokenOffset + index * 8)

        fun isCall(index: Int, identifier: Int): Boolean =
            index + 2 < tokenCount && type(tokenAt(index)) == TOKEN_IDENTIFIER && data(tokenAt(index)) == identifier &&
                type(tokenAt(index + 1)) == TOKEN_PAREN_OPEN && type(tokenAt(index + 2)) == TOKEN_PAREN_CLOSE

        val berikutnya = identifierIndex(buffer, "_berikutnya")
        val keMenu = identifierIndex(buffer, "_ke_menu")
        val ready = identifierIndex(buffer, "_ready")

        val readyFunctions = (0 until tokenCount - 1).filter { index ->
            type(tokenAt(index)) == TOKEN_FUNC && type(tokenAt(index + 1)) == TOKEN_IDENTIFIER &&
                data(tokenAt(index + 1)) == ready
        }
        if (readyFunctions.size != 1) {
            throw PatchException("Warung Life: expected one _ready function in $INTRO_SCRIPT, found ${readyFunctions.size}.")
        }
        val bodyEnd = ((readyFunctions[0] + 2 until tokenCount).firstOrNull { type(tokenAt(it)) == TOKEN_FUNC }
            ?: tokenCount)
        val calls = (readyFunctions[0] until bodyEnd).filter { isCall(it, berikutnya) }
        if (calls.size != 1) {
            throw PatchException(
                "Warung Life: expected one _berikutnya() call in _ready of $INTRO_SCRIPT, found ${calls.size}.",
            )
        }
        val at = calls[0]
        val expected = original.copyOf()
        // Keep the type byte (bit 7 set + identifier type) and the line in the upper 32 bits; point the
        // index (bits 8-31) at _ke_menu instead of _berikutnya.
        val replacement = (tokenAt(at) and (-0x100000000L or 0xFFL)) or (keMenu.toLong() shl 8)
        ByteBuffer.wrap(expected).order(ByteOrder.LITTLE_ENDIAN).putLong(tokenOffset + at * 8, replacement)

        val preHeader = ByteBuffer.wrap(preEdited).order(ByteOrder.LITTLE_ENDIAN)
        if (String(preEdited, 0, 4, Charsets.US_ASCII) != "GDSC" || preHeader.getInt(4) != 101 ||
            preHeader.getInt(8) != expected.size
        ) {
            throw PatchException("Warung Life: pre-edited $INTRO_SCRIPT does not match this build.")
        }
        val prePayload = ByteArray(preHeader.getInt(8))
        // The pre-edited frame carries a 1-byte dictID field (value 0) so its size lands exactly on the stock
        // size: aircompressor rejects dictID frames, libzstd (the game) accepts them. Strip the field for
        // this verification decode only; the file written below keeps it.
        val frameDescriptor = preEdited[16].toInt() and 0xFF
        val frame = if (frameDescriptor and 3 != 0) {
            val dictIdSize = when (frameDescriptor and 3) { 1 -> 1; 2 -> 2; else -> 4 }
            val stripped = preEdited.copyOfRange(0, 17) + preEdited.copyOfRange(17 + dictIdSize, preEdited.size)
            stripped[16] = (frameDescriptor and 0xFC).toByte()
            stripped
        } else preEdited
        ZstdDecompressor().decompress(frame, 12, frame.size - 12, prePayload, 0, prePayload.size)
        if (!prePayload.contentEquals(expected)) {
            throw PatchException("Warung Life: pre-edited $INTRO_SCRIPT does not carry the expected skip-intro edit.")
        }

        file.writeBytes(preEdited)
    }
}
