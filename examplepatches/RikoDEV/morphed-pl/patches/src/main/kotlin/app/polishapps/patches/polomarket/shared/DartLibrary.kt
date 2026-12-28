package app.polishapps.patches.polomarket.shared

import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.ResourcePatchContext

/**
 * POLOmarket is written in Dart, which is compiled into this library. The patches find their targets by
 * text or by the shape of the code instead of by address, and stop when a target is not there exactly once.
 */
private const val DART_LIBRARY = "lib/arm64-v8a/libapp.so"

internal fun ResourcePatchContext.editDartLibrary(edit: ByteArray.() -> Unit) {
    val file = get(DART_LIBRARY)
    if (!file.exists()) throw PatchException("$DART_LIBRARY not found, use the arm64-v8a version of the app")
    file.writeBytes(file.readBytes().apply(edit))
}

/** Replaces a whole Dart string constant. Both texts must be plain ASCII of the same length. */
internal fun ByteArray.replaceDartString(original: String, replacement: String) {
    require(original.length == replacement.length) { "\"$replacement\" must be as long as \"$original\"" }

    // The snapshot stores the doubled length in front of the text, 7 bits per byte, with the last byte marked.
    // Including it keeps the search from matching a longer string that contains this one.
    var length = original.length shl 1
    val header = buildList {
        while (length > 0x7f) {
            add((length and 0x7f).toByte())
            length = length shr 7
        }
        add((length or 0x80).toByte())
    }.toByteArray()

    val target = header + original.toByteArray(Charsets.US_ASCII)
    val offset = (0..size - target.size).filter { start -> target.indices.all { this[start + it] == target[it] } }
        .singleOrNull() ?: throw PatchException("$DART_LIBRARY: expected the text \"$original\" once")
    replacement.toByteArray(Charsets.US_ASCII).copyInto(this, offset + header.size)
}

/** One AArch64 instruction to look for. Only the bits in [mask] have to match. */
internal class CodeWord(val value: Long, val mask: Long = 0xffffffffL)

/** An `add` or `ldr` with any immediate, used to load a constant whose place changes between builds. */
internal fun anyImmediate(value: Long) = CodeWord(value and IMMEDIATE_MASK, IMMEDIATE_MASK)

private const val IMMEDIATE_MASK = 0xffc003ffL

/** Returns the offset of the only place with [code]. */
internal fun ByteArray.findCode(description: String, code: List<CodeWord>): Int =
    (0..size - code.size * 4 step 4).filter { start ->
        code.indices.all { word(start + it * 4) and code[it].mask == code[it].value }
    }.singleOrNull() ?: throw PatchException("$DART_LIBRARY: expected one $description")

/** Finds the only place with [code] and writes [replacement] over its start. */
internal fun ByteArray.replaceCode(description: String, code: List<CodeWord>, vararg replacement: Long) {
    val offset = findCode(description, code)
    replacement.forEachIndexed { index, instruction -> writeWord(offset + index * 4, instruction) }
}

internal fun ByteArray.word(offset: Int) =
    (0..3).fold(0L) { word, index -> word or ((this[offset + index].toLong() and 0xff) shl (8 * index)) }

internal fun ByteArray.writeWord(offset: Int, value: Long) =
    repeat(4) { this[offset + it] = (value shr (8 * it)).toByte() }

/** `b <to>` */
internal fun branch(from: Int, to: Int) = 0x14000000L or ((to - from) / 4 and 0x3ffffff).toLong()

/** `b.eq <to>` */
internal fun branchIfEqual(from: Int, to: Int) = 0x54000000L or (((to - from) / 4 and 0x7ffff).toLong() shl 5)

/**
 * Makes room for [count] new instructions in the empty space between the code segment and the next one, and
 * returns their offset, which is also their address. The code there must not call anything, because the Dart
 * runtime does not know it and could not walk a stack that contains it.
 */
internal fun ByteArray.reserveCode(count: Int): Int {
    // ELF64: e_phoff at 0x20 and e_phnum at 0x38. The values that matter here all fit in 32 bits.
    val headers = List(word(0x38).toInt() and 0xffff) { word(0x20).toInt() + it * 56 }
    val segment = headers.singleOrNull { word(it) == 1L && word(it + 4) == 5L } // PT_LOAD, readable + executable
        ?: throw PatchException("$DART_LIBRARY: expected one code segment")

    val start = word(segment + 8).toInt()
    val fileSize = word(segment + 32).toInt()
    if (word(segment + 16).toInt() != start || word(segment + 40).toInt() != fileSize) {
        throw PatchException("$DART_LIBRARY: unexpected code segment layout")
    }

    val offset = start + fileSize
    val end = offset + count * 4
    val isFree = headers.none { word(it) == 1L && word(it + 8) in offset until end } &&
        end <= size && (offset until end).all { this[it] == 0.toByte() }
    if (!isFree) throw PatchException("$DART_LIBRARY: no space for new code")

    writeWord(segment + 32, (end - start).toLong())
    writeWord(segment + 40, (end - start).toLong())
    return offset
}
