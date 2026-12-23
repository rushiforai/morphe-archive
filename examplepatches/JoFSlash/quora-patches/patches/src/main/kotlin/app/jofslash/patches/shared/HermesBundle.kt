package app.jofslash.patches.shared

import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.ResourcePatchContext
import java.nio.ByteBuffer
import java.nio.ByteOrder
import java.security.MessageDigest

private const val BUNDLE = "assets/index.android.bundle"
private const val MAGIC = 0x1F1903C103BC1FC6L

/** The bytecode version the offsets and opcodes below are for. Another one has to be looked at first. */
private const val VERSION = 96

private const val HEADER_SIZE = 128
private const val FUNCTION_HEADER_SIZE = 16
private const val OVERFLOWED = 0x20

private const val LOAD_THIS: Byte = 0x7C
private const val GET_BY_ID: Byte = 0x37

// LoadConstUndefined r0; Ret r0
private val RETURN_UNDEFINED = byteArrayOf(0x76, 0x00, 0x5C, 0x00)

/**
 * The code of a React Native app: JavaScript compiled to Hermes bytecode. Everything is changed in place, so no
 * offset in the file moves.
 */
internal class HermesBundle(private val bytes: ByteArray) {
    private val data = ByteBuffer.wrap(bytes).order(ByteOrder.LITTLE_ENDIAN)

    private val functionCount: Int
    private val stringCount: Int
    private val smallStrings: Int
    private val overflowStrings: Int
    private val storage: Int

    private class Text(val offset: Int, val size: Int, val utf16: Boolean)

    init {
        if (data.getLong(0) != MAGIC) throw PatchException("$BUNDLE isn't Hermes bytecode")
        val version = data.getInt(8)
        if (version != VERSION) throw PatchException("$BUNDLE is Hermes bytecode $version, not $VERSION")

        // After the magic (8), the version (4), the source hash (20), the file length and the global code index.
        functionCount = data.getInt(40)
        val stringKindCount = data.getInt(44)
        val identifierCount = data.getInt(48)
        stringCount = data.getInt(52)
        val overflowStringCount = data.getInt(56)

        val stringKinds = HEADER_SIZE + functionCount * FUNCTION_HEADER_SIZE
        smallStrings = stringKinds + (stringKindCount + identifierCount) * 4
        overflowStrings = smallStrings + stringCount * 4
        storage = overflowStrings + overflowStringCount * 8
    }

    private fun text(index: Int): Text {
        val entry = data.getInt(smallStrings + index * 4)
        val utf16 = entry and 1 != 0
        val offset = (entry ushr 1) and 0x7FFFFF
        val length = entry ushr 24
        if (length != 0xFF) return Text(offset, if (utf16) length * 2 else length, utf16)
        // A long string: the offset is its place in the overflow table.
        val overflow = overflowStrings + offset * 8
        val size = data.getInt(overflow + 4)
        return Text(data.getInt(overflow), if (utf16) size * 2 else size, utf16)
    }

    private fun Text.value() = if (utf16) null else String(bytes, storage + offset, size, Charsets.ISO_8859_1)

    /**
     * Makes each string that is a key of [replacements] read as its value. The value has to be a string
     * the bundle already has: the entry in the string table is pointed at it, and no text is overwritten,
     * as Hermes lets strings share their bytes ("#1F2127" and "27%"). Throws when either is gone.
     */
    fun replaceStrings(replacements: Map<String, String>) {
        val wanted = replacements.keys + replacements.values
        val indices = mutableMapOf<String, Int>()
        for (index in 0 until stringCount) {
            val value = text(index).takeIf { it.size < 0xFF }?.value() ?: continue
            if (value in wanted) indices[value] = index
        }
        val entries = wanted.associateWith {
            val index = indices[it] ?: throw PatchException("Couldn't find the string \"$it\" in $BUNDLE")
            smallStrings + index * 4 to data.getInt(smallStrings + index * 4)
        }
        replacements.forEach { (old, new) ->
            data.putInt(entries.getValue(old).first, entries.getValue(new).second)
        }
    }

    private data class Function(val name: String?, val offset: Int, val size: Int)

    private fun function(index: Int): Function {
        val header = HEADER_SIZE + index * FUNCTION_HEADER_SIZE
        val offset = data.getInt(header) and 0x1FFFFFF
        if (bytes[header + 15].toInt() and OVERFLOWED != 0) {
            // The full header is elsewhere; the small one only holds its address.
            val large = ((data.getInt(header + 8) and 0x1FFFFFF) shl 16) or (offset and 0xFFFF)
            return Function(text(data.getInt(large + 12)).value(), data.getInt(large), data.getInt(large + 8))
        }
        val sizeAndName = data.getInt(header + 4)
        return Function(text(sizeAndName ushr 15).value(), offset, sizeAndName and 0x7FFF)
    }

    /** Whether the function at [offset] starts by reading [property] of this: LoadThisNS, GetById. */
    private fun readsFirst(offset: Int, property: String) =
        bytes[offset] == LOAD_THIS && bytes[offset + 2] == GET_BY_ID &&
                text(data.getShort(offset + 6).toInt() and 0xFFFF).value() == property

    /**
     * Makes the one function called [name] return undefined at once. When several have that name,
     * [using] is a property only the right one reads first.
     */
    fun returnEarly(name: String, using: String? = null) {
        val functions = List(functionCount, ::function)
        val found = functions.filter { it.name == name && (using == null || readsFirst(it.offset, using)) }
        if (found.size != 1) throw PatchException("Expected one function $name in $BUNDLE, found ${found.size}")
        val (_, offset, size) = found.single()
        // Functions with the same code share it.
        if (functions.count { it.offset == offset } != 1) throw PatchException("$name shares its code in $BUNDLE")
        RETURN_UNDEFINED.copyInto(bytes, offset)
        // The rest is never reached: Unreachable instructions, so that tools can still read the function.
        bytes.fill(0, offset + RETURN_UNDEFINED.size, offset + size)
    }
}

/** Edits the app's JavaScript bundle. */
internal fun ResourcePatchContext.editBundle(block: HermesBundle.() -> Unit) {
    val file = get(BUNDLE)
    if (!file.exists()) throw PatchException("Couldn't find $BUNDLE")
    val bytes = file.readBytes()
    HermesBundle(bytes).block()
    // The file ends with the hash of the rest.
    val sha1 = MessageDigest.getInstance("SHA-1")
    sha1.update(bytes, 0, bytes.size - sha1.digestLength)
    sha1.digest().copyInto(bytes, bytes.size - sha1.digestLength)
    file.writeBytes(bytes)
}
