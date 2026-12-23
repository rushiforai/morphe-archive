/*
 * Copyright 2026 amfakh
 * SPDX-License-Identifier: GPL-3.0-only
 */

package app.fakh.patches.spotistats.shared

import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.resourceFile
import java.nio.ByteBuffer
import java.nio.ByteOrder

internal const val DART_AOT_LIBRARY = "lib/arm64-v8a/libapp.so"

/** One 32-bit ARM64 instruction that must match [word] on the bits set in [mask]. */
internal class Word(val word: Int, val mask: Int = -1)

/** An exact instruction. */
internal fun exact(hex: String): Word = Word(hex.toLong(16).toInt())

/** An instruction whose [mask]ed bits (an immediate, a pool slot or a branch target) are free. */
internal fun free(hex: String, mask: Long): Word = Word(hex.toLong(16).toInt(), mask.toInt())

/** Reads and rewrites the arm64 Dart snapshot of the app (`libapp.so`) as 32-bit instructions. */
internal class DartAot(private val code: ByteBuffer) {
    /** Offsets of every place where [pattern] matches. */
    fun find(pattern: List<Word>): List<Int> = (0..code.limit() - pattern.size * 4 step 4).filter { start ->
        pattern.indices.all { code.getInt(start + it * 4) and pattern[it].mask == pattern[it].word and pattern[it].mask }
    }

    /** The only match of [pattern], named [what] in the error. */
    fun single(pattern: List<Word>, what: String): Int {
        val sites = find(pattern)
        if (sites.size != 1) throw PatchException("Expected 1 $what in $DART_AOT_LIBRARY, found ${sites.size}")
        return sites.single()
    }

    /** The instruction at [offset]. */
    fun read(offset: Int): Int = code.getInt(offset)

    fun write(offset: Int, instruction: Int) {
        code.putInt(offset, instruction)
    }

    companion object {
        /** Runs [edit] on the library and saves it. */
        fun edit(edit: (DartAot) -> Unit) {
            val library = resourceFile(DART_AOT_LIBRARY).takeIf { it.exists() }
                ?: throw PatchException("Could not find $DART_AOT_LIBRARY")
            val code = ByteBuffer.wrap(library.readBytes()).order(ByteOrder.LITTLE_ENDIAN)
            edit(DartAot(code))
            library.writeBytes(code.array())
        }
    }
}
