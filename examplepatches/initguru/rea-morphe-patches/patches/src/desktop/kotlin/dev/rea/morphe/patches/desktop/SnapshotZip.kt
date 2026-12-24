package dev.rea.morphe.patches.desktop

import com.android.apksig.apk.ApkSigningBlockNotFoundException
import com.android.apksig.apk.ApkUtils
import com.android.apksig.util.DataSource
import java.nio.ByteBuffer
import java.nio.ByteOrder.LITTLE_ENDIAN
import java.util.Collections
import java.util.Locale
import java.util.zip.CRC32
import java.util.zip.Inflater
import java.util.zip.ZipEntry

internal class UnsupportedPublicationMetadata : Exception()

internal class SnapshotZip(snapshot: ByteArray, source: DataSource, private val forPublication: Boolean = false) {
    private val bytes = snapshot
    private val zip = ByteBuffer.wrap(bytes).order(LITTLE_ENDIAN)
    val records: Map<String, Record>
    val entrySizes: Map<String, Long>
    val size: Int get() = bytes.size
    val contentEnd: Int
    val comment: ByteArray
    private val v1Names: List<String>

    data class Record(
        val local: Int, val central: Int, val nameBytes: Int,
        val start: Int, val end: Int, val centralEnd: Int,
        val compressed: Int, val size: Int, val crc: Int, val method: Int, val flags: Int,
    )

    init {
        val sections = ApkUtils.findZipSections(source)
        val central = sections.zipCentralDirectoryOffset.toInt()
        val end = sections.zipEndOfCentralDirectoryOffset.toInt()
        val count = sections.zipCentralDirectoryRecordCount
        require(sections.zipCentralDirectoryOffset in 0..end.toLong() &&
            sections.zipCentralDirectorySizeBytes in 1..MAX_DIRECTORY_BYTES &&
            central + sections.zipCentralDirectorySizeBytes == end.toLong() &&
            end + 22 <= bytes.size && end + 22 + zip.u16(end + 20) == bytes.size)
        require(zip.u16(end + 4) == 0 && zip.u16(end + 6) == 0 &&
            count in 1..MAX_ENTRIES && zip.u16(end + 8) == count)
        require(end < 20 || zip.getInt(end - 20) != ZIP64_LOCATOR)

        val block = try {
            ApkUtils.findApkSigningBlock(source, sections)
        } catch (_: ApkSigningBlockNotFoundException) {
            throw IllegalArgumentException("Missing APK signing block")
        }
        require(block.startOffset in 0..central.toLong())
        contentEnd = block.startOffset.toInt()
        preflightSigningBlock(contentEnd, central)
        comment = bytes.copyOfRange(end + 22, bytes.size)

        val indexed = LinkedHashMap<String, Record>()
        val extents = ArrayList<Pair<Int, Int>>(count)
        val v1 = ArrayList<String>()
        var cursor = central
        var v1Bytes = 0L
        repeat(count) {
            require(cursor <= end - 46 && zip.getInt(cursor) == CENTRAL_HEADER)
            val flags = zip.u16(cursor + 8)
            val method = zip.u16(cursor + 10)
            val crc = zip.getInt(cursor + 16)
            val compressed = zip.getInt(cursor + 20)
            val size = zip.getInt(cursor + 24)
            val nameLength = zip.u16(cursor + 28)
            val extraLength = zip.u16(cursor + 30)
            val next = cursor + 46 + nameLength + extraLength + zip.u16(cursor + 32)
            val local = zip.getInt(cursor + 42)
            require(next <= end && nameLength in 1..MAX_NAME_BYTES && zip.u16(cursor + 34) == 0)
            require(method == ZipEntry.STORED || method == ZipEntry.DEFLATED)
            require(flags and (if (method == ZipEntry.STORED) 0x0808 else 0x080e).inv() == 0)
            require(compressed in 0..contentEnd && size in 0..MAX_ENTRY_BYTES &&
                (method != ZipEntry.STORED || size == compressed))
            val nameStart = cursor + 46
            val name = Charsets.UTF_8.newDecoder().decode(ByteBuffer.wrap(bytes, nameStart, nameLength)).toString()
            requireSafeZipName(name)
            require(name !in indexed)
            if (forPublication && isUnsupportedApkMetadata(name)) throw UnsupportedPublicationMetadata()
            val directory = name.endsWith('/')
            require(!directory || size == 0)
            if (!directory && (isRemovableV1SignatureEntry(name) || v1Candidate.matches(name))) {
                require(size <= MAX_V1_ENTRY_BYTES && compressed <= MAX_V1_ENTRY_BYTES)
                v1Bytes += size
                require(v1Bytes <= MAX_V1_TOTAL_BYTES)
                v1.add(name)
            }
            checkExtra(nameStart + nameLength, extraLength)

            require(local in 0..(contentEnd - 30) && zip.getInt(local) == LOCAL_HEADER &&
                zip.u16(local + 6) == flags && zip.u16(local + 8) == method &&
                zip.u16(local + 26) == nameLength)
            val localExtraLength = zip.u16(local + 28)
            val payload = local + 30 + nameLength + localExtraLength
            require(payload <= contentEnd && compressed <= contentEnd - payload)
            require((0 until nameLength).all { bytes[local + 30 + it] == bytes[nameStart + it] })
            checkExtra(local + 30 + nameLength, localExtraLength)

            val descriptor = flags and 8 != 0
            val declared = intArrayOf(crc, compressed, size)
            require(declared.indices.all { i ->
                val localValue = zip.getInt(local + 14 + 4 * i)
                localValue == declared[i] || (descriptor && localValue == 0)
            })
            var recordEnd = payload + compressed
            if (descriptor) {
                val starts = listOf(recordEnd, recordEnd + 4).filter { start ->
                    start <= contentEnd - 12 &&
                        (start == recordEnd || zip.getInt(recordEnd) == DESCRIPTOR_SIGNATURE) &&
                        declared.indices.all { i -> zip.getInt(start + 4 * i) == declared[i] }
                }
                require(starts.size == 1)
                recordEnd = starts.single() + 12
            }
            extents.add(local to recordEnd)
            indexed[name] = Record(local, cursor, nameLength, payload, recordEnd, next,
                compressed, size, crc, method, flags)
            cursor = next
        }
        require(cursor == end && indexed.isNotEmpty())
        extents.sortBy { it.first }
        require(extents.zipWithNext().all { (left, right) -> left.second <= right.first })
        records = Collections.unmodifiableMap(indexed)
        if (forPublication) {
            for (name in records.keys) if (name.endsWith('/')) readEntry(name, 0L)
        }
        entrySizes = Collections.unmodifiableMap(indexed.filterKeys { !it.endsWith('/') }
            .mapValues { it.value.size.toLong() })
        v1Names = v1
    }

    fun preflightV1() {
        for (name in v1Names) readEntry(name, MAX_V1_ENTRY_BYTES.toLong())
    }

    fun copyRangeTo(out: java.io.OutputStream, start: Int, end: Int) = out.write(bytes, start, end - start)
    fun range(start: Int, end: Int): ByteArray = bytes.copyOfRange(start, end)
    fun matches(other: SnapshotZip, start: Int, otherStart: Int, size: Int): Boolean =
        java.util.Arrays.equals(bytes, start, start + size, other.bytes, otherStart, otherStart + size)

    fun readEntry(name: String, maxBytes: Long): ByteArray {
        val entry = requireNotNull(records[name])
        require(entry.size <= maxBytes)
        val output = if (entry.method == ZipEntry.STORED) {
            bytes.copyOfRange(entry.start, entry.start + entry.size)
        } else {
            val result = ByteArray(entry.size)
            val inflater = Inflater(true)
            try {
                inflater.setInput(bytes, entry.start, entry.compressed)
                var written = 0
                while (written < result.size && !inflater.finished()) {
                    val n = inflater.inflate(result, written, result.size - written)
                    require(n > 0 || inflater.finished())
                    written += n
                }
                // One extra byte distinguishes a zero-output end marker from excess inflation.
                require(written == result.size && (inflater.finished() ||
                    inflater.inflate(ByteArray(1)) == 0) && inflater.finished() && inflater.remaining == 0)
            } finally {
                inflater.end()
            }
            result
        }
        require(CRC32().apply { update(output) }.value.toInt() == entry.crc)
        return output
    }

    private fun checkExtra(start: Int, length: Int) {
        val end = start + length
        var cursor = start
        // zipalign can fill the end of a local extra field with zero padding.
        while (cursor <= end - 4) {
            require(zip.u16(cursor) != 1) // ZIP64
            cursor += 4 + zip.u16(cursor + 2)
            require(cursor <= end)
        }
        require((cursor until end).all { bytes[it] == 0.toByte() })
    }

    private fun preflightSigningBlock(blockStart: Int, central: Int) {
        var cursor = blockStart + 8
        val end = central - 24
        val schemes = HashSet<Int>()
        var pairs = 0
        require(central - blockStart <= MAX_SIGNING_BLOCK_BYTES)
        while (cursor < end) {
            require(++pairs <= MAX_SIGNING_BLOCK_PAIRS)
            require(cursor <= end - 8)
            val size = zip.getLong(cursor)
            cursor += 8
            require(size in 4..(end - cursor).toLong())
            val id = zip.getInt(cursor)
            if (forPublication && (id == SOURCE_STAMP_BLOCK_ID || id == LEGACY_SOURCE_STAMP_BLOCK_ID)) {
                throw UnsupportedPublicationMetadata()
            }
            val next = cursor + size.toInt()
            if (id in modernSchemeIds) {
                require(schemes.add(id))
                preflightSigners(cursor + 4, next, v2 = id == V2_SCHEME_ID)
            }
            cursor = next
        }
        require(cursor == end && schemes.isNotEmpty())
    }

    private fun preflightSigners(start: Int, end: Int, v2: Boolean) {
        require(end - start in 4..MAX_SCHEME_BYTES)
        val size = zip.getInt(start)
        var cursor = start + 4
        require(size > 0 && size == end - cursor)
        var count = 0
        while (cursor < end) {
            require(++count <= MAX_SCHEME_SIGNERS && end - cursor >= 4)
            val recordBytes = zip.getInt(cursor)
            cursor += 4
            require(recordBytes in 1..MAX_SIGNER_BYTES && recordBytes <= end - cursor)
            val recordEnd = cursor + recordBytes
            fun skipField() {
                require(recordEnd - cursor >= 4)
                val length = zip.getInt(cursor)
                cursor += 4
                require(length in 1..(recordEnd - cursor))
                cursor += length
            }
            skipField() // signed data
            if (!v2) {
                require(recordEnd - cursor >= 8)
                val minSdk = zip.getInt(cursor)
                require(minSdk >= 0 && zip.getInt(cursor + 4) >= minSdk)
                cursor += 8
            }
            skipField() // signatures
            skipField() // public key
            require(cursor == recordEnd)
        }
    }

    private companion object {
        const val CENTRAL_HEADER = 0x02014b50
        const val LOCAL_HEADER = 0x04034b50
        const val ZIP64_LOCATOR = 0x07064b50
        const val DESCRIPTOR_SIGNATURE = 0x08074b50
        const val MAX_DIRECTORY_BYTES = 16L * 1024 * 1024
        const val MAX_ENTRIES = 20_000
        const val MAX_NAME_BYTES = 4096
        const val MAX_ENTRY_BYTES = 256 * 1024 * 1024
        const val MAX_V1_ENTRY_BYTES = 1024 * 1024
        const val MAX_V1_TOTAL_BYTES = 8L * 1024 * 1024
        const val MAX_SIGNING_BLOCK_BYTES = 1024 * 1024
        const val MAX_SCHEME_BYTES = 256 * 1024
        const val MAX_SIGNER_BYTES = 64 * 1024
        const val MAX_SCHEME_SIGNERS = 8
        const val MAX_SIGNING_BLOCK_PAIRS = 1024
        const val SOURCE_STAMP_BLOCK_ID = 0x6dff800d
        const val LEGACY_SOURCE_STAMP_BLOCK_ID = 0x2b09189e
        const val V2_SCHEME_ID = 0x7109871a
        val modernSchemeIds = setOf(V2_SCHEME_ID, 0xf05368c0.toInt(), 0x1b93ad61)
        // Bound all candidates the verifier may examine, even those the writer must preserve.
        val v1Candidate = Regex("META-INF/[^/]*(?:\\.SF|\\.RSA|\\.DSA|\\.EC|\\.MF)|META-INF/SIG-[^/]*",
            RegexOption.IGNORE_CASE)
    }
}

internal fun ByteBuffer.u16(offset: Int): Int = getShort(offset).toInt() and 0xffff

internal fun requireSafeZipName(name: String) {
    require(name.length in 1..4096 && Charsets.UTF_8.newEncoder().canEncode(name) &&
        name.toByteArray(Charsets.UTF_8).size <= 4096 &&
        name.none { it.isISOControl() || it == '\\' || it == ':' } &&
        name.removeSuffix("/").split('/').all { it.isNotBlank() && it != "." && it != ".." })
}

internal fun isRemovableV1SignatureEntry(name: String): Boolean {
    val direct = name.removePrefix("META-INF/")
    if (direct == name || direct.isEmpty() || '/' in direct) return false
    val lower = direct.lowercase(Locale.ROOT)
    return lower == "manifest.mf" || lower.startsWith("sig-") ||
        V1_SUFFIXES.any(lower::endsWith)
}

private val V1_SUFFIXES = listOf(".sf", ".rsa", ".dsa", ".ec")

internal fun isUnsupportedApkMetadata(name: String): Boolean =
    name.lowercase(Locale.ROOT) in UNSUPPORTED_APK_METADATA

private val UNSUPPORTED_APK_METADATA = setOf(
    "pinlist.meta", "stamp-cert-sha256", "meta-inf/stamp-cert-sha256", "assets/com.android.hints.pins.txt",
)
