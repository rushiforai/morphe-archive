package dev.rea.morphe.patches.desktop

import java.io.ByteArrayOutputStream
import java.io.OutputStream
import java.nio.ByteBuffer
import java.nio.ByteOrder.LITTLE_ENDIAN
import java.nio.channels.Channels
import java.nio.channels.FileChannel
import java.nio.file.LinkOption.NOFOLLOW_LINKS
import java.nio.file.Path
import java.nio.file.StandardOpenOption.CREATE_NEW
import java.nio.file.StandardOpenOption.WRITE
import java.util.zip.CRC32
import java.util.zip.Deflater
import java.util.zip.DeflaterOutputStream
import java.util.zip.ZipEntry.DEFLATED
import java.util.zip.ZipEntry.STORED

internal const val MANIFEST_ENTRY = "AndroidManifest.xml"

internal sealed interface OuterOperation { val entry: String }
internal sealed interface OuterPayload : OuterOperation {
    val bytes: ByteArray
    val digest: String
}
internal data class ReplaceOuter(
    override val entry: String,
    val expectedOuterInputDigestSha256: String?,
    val replacementBytes: ByteArray,
    val replacementDigestSha256: String,
) : OuterPayload {
    override val bytes get() = replacementBytes
    override val digest get() = replacementDigestSha256
}
internal data class AddOuter(override val entry: String, override val bytes: ByteArray, override val digest: String) :
    OuterPayload
internal data class DeleteOuter(override val entry: String) : OuterOperation

internal class ApkRewritePlan(
    private val input: SnapshotZip,
    operations: List<OuterOperation>,
    private val manifest: ManifestValidation?,
) {
    private val operations = operations.associateBy(OuterOperation::entry)
    private val expectedOrder: List<String>

    init {
        require(this.operations.size == operations.size)
        val maximum = DesktopHost.admissionBudget
        var reads = 0L
        var generated = 0L
        for (op in operations) {
            val name = op.entry
            requireSafeZipName(name)
            require(!name.endsWith('/') && !isRemovableV1SignatureEntry(name) && !isUnsupportedApkMetadata(name))
            val exists = name in input.entrySizes
            require(exists == (op !is AddOuter))
            if (name == MANIFEST_ENTRY) require(op is ReplaceOuter && manifest != null)
            if (op is ReplaceOuter && op.expectedOuterInputDigestSha256 != null) {
                reads += input.entrySizes.getValue(name)
                require(reads <= maximum.maxInputBytes)
                require(digestHex("SHA-256", input.readEntry(name, maximum.maxInputBytes)) ==
                    op.expectedOuterInputDigestSha256)
            }
            if (op is OuterPayload) {
                generated += op.bytes.size
                require(generated <= maximum.maxStagedBytes && digestHex("SHA-256", op.bytes) == op.digest)
            }
        }
        require((MANIFEST_ENTRY in this.operations) == (manifest != null))
        expectedOrder = input.records.keys.filterNot {
            isRemovableV1SignatureEntry(it) || this.operations[it] is DeleteOuter
        } + operations.filterIsInstance<AddOuter>().map { it.entry }.sorted()
    }

    fun write(path: Path) {
        FileChannel.open(path, setOf(CREATE_NEW, WRITE, NOFOLLOW_LINKS),
            TrustedStagingLocation.ownerFile).use { channel ->
            val out = BoundedZipOutput(Channels.newOutputStream(channel).buffered())
            val central = ArrayList<ByteArray>(expectedOrder.size)
            var metadataBytes = 0
            for (name in expectedOrder) {
                val entry = writeEntry(out, channel, name)
                metadataBytes += entry.size
                require(metadataBytes <= 16 * 1024 * 1024)
                central += entry
            }
            val directoryOffset = out.count
            central.forEach(out::write)
            val directorySize = out.count - directoryOffset
            require(central.size <= 20_000 && directorySize <= 16 * 1024 * 1024)
            out.write(le(22).putInt(0x06054b50).putInt(0).putShort(central.size.toShort())
                .putShort(central.size.toShort()).putInt(directorySize).putInt(directoryOffset)
                .putShort(input.comment.size.toShort()).array())
            out.write(input.comment)
            out.flush()
        }
    }

    private fun writeEntry(out: BoundedZipOutput, channel: FileChannel, name: String): ByteArray {
        val old = input.records[name]
        val payload = operations[name] as? OuterPayload
        val method = old?.method ?: DEFLATED
        val flags = old?.flags ?: UTF8
        val nameBytes = name.toByteArray(Charsets.UTF_8)
        val localOffset = out.count
        val local = old?.let { input.range(it.local, it.local + LOCAL_HEADER) }?.let(::le)
            ?: le(LOCAL_HEADER).putInt(0x04034b50).putShort(20).putShort(flags.toShort())
                .putShort(method.toShort()).putShort(0).putShort(DOS_JAN_1_1980)
        val header = old?.let { input.range(it.central, it.central + CENTRAL_HEADER) }?.let(::le)
            ?: le(CENTRAL_HEADER).putInt(0x02014b50).putShort(20).putShort(20).putShort(flags.toShort())
                .putShort(method.toShort()).putShort(0).putShort(DOS_JAN_1_1980)
        val descriptor = flags and DESCRIPTOR != 0
        val baseExtra = old?.let { localExtra(input, it) } ?: ByteArray(0)
        val extra = alignedExtra(baseExtra, localOffset + LOCAL_HEADER + nameBytes.size, alignment(name, method))
        val centralExtra = old?.let { centralExtra(input, it) } ?: ByteArray(0)
        val comment = old?.let { entryComment(input, it) } ?: ByteArray(0)

        if (payload != null) {
            val crc = CRC32().apply { update(payload.bytes) }.value.toInt()
            val size = payload.bytes.size
            header.putInt(16, crc).putInt(24, size)
            local.putInt(14, if (descriptor) 0 else crc)
                .putInt(18, if (!descriptor && method == STORED) size else 0)
                .putInt(22, if (descriptor) 0 else size)
        }
        local.putShort(26, nameBytes.size.toShort()).putShort(28, extra.size.toShort())
        out.write(local.array())
        out.write(nameBytes)
        out.write(extra)
        if (payload == null) {
            checkNotNull(old)
            input.copyRangeTo(out, old.start, old.end)
        } else {
            val start = out.count
            if (method == STORED) {
                out.write(payload.bytes)
            } else {
                // Finish one raw deflate stream without closing the enclosing ZIP stream.
                val deflater = Deflater(Deflater.DEFAULT_COMPRESSION, true)
                try {
                    DeflaterOutputStream(out, deflater).apply { write(payload.bytes); finish() }
                } finally {
                    deflater.end()
                }
            }
            val compressed = out.count - start
            header.putInt(20, compressed)
            if (descriptor) out.write(le(16).putInt(0x08074b50).putInt(header.getInt(16))
                .putInt(header.getInt(20)).putInt(header.getInt(24)).array())
            else if (method == DEFLATED) {
                out.flush()
                val field = le(4).putInt(compressed).flip()
                var position = localOffset.toLong() + 18
                while (field.hasRemaining()) position += channel.write(field, position)
            }
        }
        header.putShort(28, nameBytes.size.toShort()).putShort(30, centralExtra.size.toShort())
            .putShort(32, comment.size.toShort()).putInt(42, localOffset)
        return header.array() + nameBytes + centralExtra + comment
    }

    fun validate(output: SnapshotZip) {
        require(output.records.keys.toList() == expectedOrder && output.comment.contentEquals(input.comment))
        require(output.records.values.sortedBy { it.local } == output.records.values.toList())
        for ((name, record) in output.records) {
            val old = input.records[name]
            require(record.start % alignment(name, record.method) == 0)
            if (old != null) {
                require(record.method == old.method && record.flags == old.flags)
                require(localExtra(input, old).contentEquals(localExtra(output, record)) &&
                    centralExtra(input, old).contentEquals(centralExtra(output, record)) &&
                    entryComment(input, old).contentEquals(entryComment(output, record)))
                // Versions, DOS timestamps, and external/internal attributes are opaque metadata.
                require(input.matches(output, old.local + 4, record.local + 4, 10) &&
                    input.matches(output, old.central + 4, record.central + 4, 12) &&
                    input.matches(output, old.central + 34, record.central + 34, 8))
            } else require(record.method == DEFLATED && record.flags == UTF8)
            val payload = operations[name] as? OuterPayload
            if (payload != null) {
                require(record.size == payload.bytes.size)
                val inflated = output.readEntry(name, payload.bytes.size.toLong())
                require(digestHex("SHA-256", inflated) == payload.digest)
                if (name == MANIFEST_ENTRY) checkNotNull(manifest).validate(inflated)
            } else {
                checkNotNull(old)
                require(record.crc == old.crc && record.size == old.size && record.compressed == old.compressed &&
                    record.end - record.start == old.end - old.start &&
                    input.matches(output, old.local + 14, record.local + 14, 12) &&
                    input.matches(output, old.start, record.start, old.end - old.start))
            }
        }
    }
}

private class BoundedZipOutput(private val output: OutputStream) : OutputStream() {
    var count = 0
        private set
    override fun write(value: Int) {
        reserve(1)
        output.write(value)
    }
    override fun write(bytes: ByteArray, offset: Int, length: Int) {
        reserve(length)
        output.write(bytes, offset, length)
    }
    override fun flush() = output.flush()
    private fun reserve(bytes: Int) {
        require(bytes <= DesktopHost.admissionBudget.maxStagedBytes - count)
        count += bytes
    }
}

private const val LOCAL_HEADER = 30
private const val CENTRAL_HEADER = 46
private const val DESCRIPTOR = 8
private const val UTF8 = 0x800
private const val DOS_JAN_1_1980: Short = 0x21
private const val ALIGNMENT_EXTRA = 0xd935
private const val LEGACY_ALIGNMENT_EXTRA = 0xd9d9
private const val NATIVE_ALIGNMENT = 16 * 1024
private const val STORED_ALIGNMENT = 4

private fun alignment(name: String, method: Int): Int = when {
    method != STORED -> 1
    name.startsWith("lib/") && name.endsWith(".so") -> NATIVE_ALIGNMENT
    else -> STORED_ALIGNMENT
}

private fun le(size: Int): ByteBuffer = le(ByteArray(size))
private fun le(bytes: ByteArray): ByteBuffer = ByteBuffer.wrap(bytes).order(LITTLE_ENDIAN)

private fun alignedExtra(base: ByteArray, withoutExtra: Int, alignment: Int): ByteArray {
    val current = withoutExtra + base.size
    if (current % alignment == 0) return base
    val headerSize = 6
    val padding = (alignment - (current + headerSize) % alignment) % alignment
    return (base + le(headerSize + padding).putShort(ALIGNMENT_EXTRA.toShort())
        .putShort((2 + padding).toShort()).putShort(alignment.toShort()).array())
        .also { require(it.size <= 0xffff) }
}

private fun localExtra(zip: SnapshotZip, record: SnapshotZip.Record): ByteArray =
    withoutAlignment(zip.range(record.local + LOCAL_HEADER + record.nameBytes, record.start))

private fun centralExtra(zip: SnapshotZip, record: SnapshotZip.Record): ByteArray {
    val start = record.central + CENTRAL_HEADER + record.nameBytes
    val length = le(zip.range(record.central + 30, record.central + 32)).u16(0)
    return withoutAlignment(zip.range(start, start + length))
}

private fun entryComment(zip: SnapshotZip, record: SnapshotZip.Record): ByteArray {
    val length = le(zip.range(record.central + 32, record.central + 34)).u16(0)
    return zip.range(record.centralEnd - length, record.centralEnd)
}

private fun withoutAlignment(extra: ByteArray): ByteArray {
    val bytes = le(extra)
    val output = ByteArrayOutputStream(extra.size)
    var offset = 0
    while (offset <= extra.size - 4) {
        val id = bytes.u16(offset)
        val fieldSize = 4 + bytes.u16(offset + 2)
        if (id != ALIGNMENT_EXTRA && id != LEGACY_ALIGNMENT_EXTRA && !(id == 0 && fieldSize == 4)) {
            output.write(extra, offset, fieldSize)
        }
        offset += fieldSize
    }
    return output.toByteArray()
}
