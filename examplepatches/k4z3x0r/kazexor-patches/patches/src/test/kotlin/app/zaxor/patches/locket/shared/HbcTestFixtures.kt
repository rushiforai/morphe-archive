// patches/src/test/kotlin/app/zaxor/patches/locket/shared/HbcTestFixtures.kt
// Kotlin / kotlin.test + JUnit (JVM 11) / Shared synthetic Hermes HBC v96 bundle builder for unit tests

package app.zaxor.patches.locket.shared

import app.zaxor.patches.locket.shared.hermes.HbcDocument
import app.zaxor.patches.locket.shared.hermes.HbcOpcodes
import app.zaxor.patches.locket.shared.hermes.HermesPatcher
import java.io.ByteArrayOutputStream
import java.nio.charset.StandardCharsets
import java.security.MessageDigest
import kotlin.test.assertTrue

internal data class SyntheticFunction(
    val nameId: Int,
    val code: ByteArray,
    val useLargeHeader: Boolean = false,
    val paramCount: Int = 2,
    val frameSize: Int = 16,
    val environmentSize: Int = 0,
    val readCacheCount: Int = 0,
    val flags: Int = 0x05,
    val exceptionHandlers: List<Triple<Int, Int, Int>> = emptyList(),
)

internal object HbcTestFixtures {

    /**
     * Builds a valid HBC v96 bundle complete with RLE `stringKindTable`, identifier hashes,
     * small/large function headers, optional `HBCExceptionHandlerInfo` tables, and SHA-1 footer.
     */
    fun buildBundle(
        version: Int = HbcDocument.HBC_VERSION,
        strings: List<String>,
        functions: List<SyntheticFunction>,
        nonIdentifierStrings: Set<String> = emptySet(),
        includeStringKindTable: Boolean = true,
        includeDebugTrailer: Boolean = false,
    ): ByteArray {
        val storage = ByteArrayOutputStream()
        val smallStrings = ByteArray(strings.size * 4)
        val overflowEntries = ArrayList<Pair<Int, Int>>()
        for ((idx, value) in strings.withIndex()) {
            val isUtf16 = value.any { it.code > 0xff }
            val encoded = if (isUtf16) {
                value.toByteArray(StandardCharsets.UTF_16LE)
            } else {
                value.toByteArray(StandardCharsets.ISO_8859_1)
            }
            val codeUnits = value.length
            val off = storage.size()
            storage.write(encoded)
            val utf16Bit = if (isUtf16) 1 else 0
            val entry = if (codeUnits < 0xff && off <= 0x7fffff) {
                utf16Bit or (off shl 1) or (codeUnits shl 24)
            } else {
                val ovfIdx = overflowEntries.size
                overflowEntries.add(off to codeUnits)
                utf16Bit or (ovfIdx shl 1) or (0xff shl 24)
            }
            writeI32Le(smallStrings, idx * 4, entry)
        }
        val storageBytes = storage.toByteArray()

        // Build RLE stringKindTable and identifier hash table.
        val stringKinds = ArrayList<Int>()
        val identifierHashes = ArrayList<Int>()
        if (includeStringKindTable && strings.isNotEmpty()) {
            var runIsIdent = strings[0] !in nonIdentifierStrings
            var runCount = 0
            for (s in strings) {
                val isIdent = s !in nonIdentifierStrings
                if (isIdent) identifierHashes.add(HermesPatcher.hermesIdentifierHash(s))
                if (isIdent == runIsIdent) {
                    runCount++
                } else {
                    stringKinds.add((if (runIsIdent) (1 shl 31) else 0) or runCount)
                    runIsIdent = isIdent
                    runCount = 1
                }
            }
            stringKinds.add((if (runIsIdent) (1 shl 31) else 0) or runCount)
        }

        val funcTableSize = functions.size * 16
        val kindOff = align4(HbcDocument.HEADER_SIZE + funcTableSize)
        val identOff = align4(kindOff + stringKinds.size * 4)
        val smallStrOff = align4(identOff + identifierHashes.size * 4)
        val ovfStrOff = align4(smallStrOff + smallStrings.size)
        val storageOff = align4(ovfStrOff + overflowEntries.size * 8)
        var cursor = align4(storageOff + storageBytes.size)

        val largeHeaderOffsets = IntArray(functions.size) { -1 }
        val codeOffsets = IntArray(functions.size)
        val infoOffsets = IntArray(functions.size) { 0 }
        for ((idx, fn) in functions.withIndex()) {
            if (fn.useLargeHeader) {
                largeHeaderOffsets[idx] = cursor
                cursor += 32
            }
            codeOffsets[idx] = cursor
            cursor = align4(cursor + fn.code.size)
            if (fn.exceptionHandlers.isNotEmpty()) {
                infoOffsets[idx] = cursor
                cursor = align4(cursor + 4 + fn.exceptionHandlers.size * 12)
            }
        }

        val dbgOff = if (includeDebugTrailer) align4(cursor) else 0
        val totalSize = (if (includeDebugTrailer) dbgOff + 28 else cursor) + HbcDocument.SHA1_SIZE
        val out = ByteArray(totalSize)

        writeI64Le(out, 0x00, HbcDocument.HBC_MAGIC)
        writeI32Le(out, 0x08, version)
        writeI32Le(out, 0x20, totalSize)
        writeI32Le(out, 0x28, functions.size)
        writeI32Le(out, 0x2c, stringKinds.size)
        writeI32Le(out, 0x30, identifierHashes.size)
        writeI32Le(out, 0x34, strings.size)
        writeI32Le(out, 0x38, overflowEntries.size)
        writeI32Le(out, 0x3c, storageBytes.size)
        if (includeDebugTrailer) {
            writeI32Le(out, 0x68, dbgOff)
        }

        for ((i, k) in stringKinds.withIndex()) writeI32Le(out, kindOff + i * 4, k)
        for ((i, h) in identifierHashes.withIndex()) writeI32Le(out, identOff + i * 4, h)
        System.arraycopy(smallStrings, 0, out, smallStrOff, smallStrings.size)
        for ((i, pair) in overflowEntries.withIndex()) {
            writeI32Le(out, ovfStrOff + i * 8, pair.first)
            writeI32Le(out, ovfStrOff + i * 8 + 4, pair.second)
        }
        System.arraycopy(storageBytes, 0, out, storageOff, storageBytes.size)

        for ((idx, fn) in functions.withIndex()) {
            val hOff = HbcDocument.HEADER_SIZE + idx * 16
            val effFlags = fn.flags or if (fn.exceptionHandlers.isNotEmpty()) HbcDocument.FLAG_HAS_EXCEPTION_HANDLER else 0
            if (!fn.useLargeHeader) {
                val w0 = (codeOffsets[idx] and 0x1ffffff) or ((fn.paramCount and 0x7f) shl 25)
                val w1 = (fn.code.size and 0x7fff) or ((fn.nameId and 0x1ffff) shl 15)
                val w2 = (infoOffsets[idx] and 0x1ffffff) or ((fn.frameSize and 0x7f) shl 25)
                val w3 = (fn.environmentSize and 0xff) or
                    ((fn.readCacheCount and 0xff) shl 8) or
                    ((effFlags and 0xff) shl 24)
                writeI32Le(out, hOff, w0)
                writeI32Le(out, hOff + 4, w1)
                writeI32Le(out, hOff + 8, w2)
                writeI32Le(out, hOff + 12, w3)
            } else {
                val lo = largeHeaderOffsets[idx]
                val w0 = lo and 0xffff
                val w2 = (lo ushr 16) and 0xffff
                val w3 = HbcDocument.FLAG_OVERFLOWED shl 24
                writeI32Le(out, hOff, w0)
                writeI32Le(out, hOff + 8, w2)
                writeI32Le(out, hOff + 12, w3)

                writeI32Le(out, lo, codeOffsets[idx])
                writeI32Le(out, lo + 4, fn.paramCount)
                writeI32Le(out, lo + 8, fn.code.size)
                writeI32Le(out, lo + 12, fn.nameId)
                writeI32Le(out, lo + 16, infoOffsets[idx])
                writeI32Le(out, lo + 20, fn.frameSize)
                writeI32Le(out, lo + 24, fn.environmentSize)
                writeI32Le(out, lo + 28, fn.readCacheCount and 0xff)
            }
            System.arraycopy(fn.code, 0, out, codeOffsets[idx], fn.code.size)
            if (fn.exceptionHandlers.isNotEmpty()) {
                val io = infoOffsets[idx]
                writeI32Le(out, io, fn.exceptionHandlers.size)
                for ((ei, eh) in fn.exceptionHandlers.withIndex()) {
                    writeI32Le(out, io + 4 + ei * 12, eh.first)
                    writeI32Le(out, io + 8 + ei * 12, eh.second)
                    writeI32Le(out, io + 12 + ei * 12, eh.third)
                }
            }
        }

        val contentEnd = totalSize - HbcDocument.SHA1_SIZE
        val digest = sha1(out, contentEnd)
        System.arraycopy(digest, 0, out, contentEnd, HbcDocument.SHA1_SIZE)
        return out
    }

    fun assertValidSha1Footer(bytes: ByteArray) {
        val contentEnd = bytes.size - HbcDocument.SHA1_SIZE
        val recomputed = sha1(bytes, contentEnd)
        val stored = bytes.copyOfRange(contentEnd, bytes.size)
        assertTrue(recomputed.contentEquals(stored), "SHA-1 footer mismatch.")
    }

    fun readRealBundleIfAvailable(): ByteArray? {
        val path = System.getenv("LOCKET_BUNDLE_PATH")?.takeIf { it.isNotBlank() } ?: return null
        val file = java.io.File(path)
        return if (file.isFile) file.readBytes() else null
    }

    fun sha1(bytes: ByteArray, length: Int): ByteArray =
        MessageDigest.getInstance("SHA-1").apply { update(bytes, 0, length) }.digest()

    fun u16Le(b: ByteArray, off: Int): Int = HbcOpcodes.readU16Le(b, off)
    fun i32Le(b: ByteArray, off: Int): Int = HbcOpcodes.readI32Le(b, off)
    fun u32Le(b: ByteArray, off: Int): Long = HbcOpcodes.readU32Le(b, off)

    private fun align4(v: Int): Int = (v + 3) and -4

    private fun writeI32Le(buf: ByteArray, offset: Int, value: Int) {
        buf[offset] = (value and 0xff).toByte()
        buf[offset + 1] = ((value ushr 8) and 0xff).toByte()
        buf[offset + 2] = ((value ushr 16) and 0xff).toByte()
        buf[offset + 3] = ((value ushr 24) and 0xff).toByte()
    }

    private fun writeI64Le(buf: ByteArray, offset: Int, value: Long) {
        for (i in 0 until 8) {
            buf[offset + i] = ((value ushr (i * 8)) and 0xffL).toByte()
        }
    }
}
