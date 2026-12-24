package app.morphe.extension.shared.patches.toolkit

import android.media.ExifInterface
import android.os.Build
import java.io.File
import java.io.RandomAccessFile
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.util.SimpleTimeZone
import java.util.TimeZone
import java.util.zip.CRC32

/**
 * Writes a fallback timestamp into staged media files that lack embedded capture metadata, so
 * Google Photos assigns the intended date instead of "today" when re-uploading.
 */
internal object MediaDateStamper {
    private const val EXIF_DATE_PATTERN = "yyyy:MM:dd HH:mm:ss"
    private const val PNG_DATE_PATTERN = "yyyy-MM-dd'T'HH:mm:ssXXX"
    private const val EPOCH_1904_TO_1970_SECONDS = DateStampPolicy.EPOCH_1904_TO_1970_SECONDS
    private const val MAX_BOX_STEPS = 4_096
    private const val MAX_PNG_CHUNKS = 4_096
    private const val COPY_BUFFER = 65_536

    private val PNG_SIGNATURE = byteArrayOf(-119, 80, 78, 71, 13, 10, 26, 10)

    /**
     * Stamps [millis] into [file] if the file has no embedded capture date, and sets `lastModified`.
     * Returns true when embedded metadata was written. [offsetMillis] is the zone the item was taken
     * in; without it the device's zone is used for the wall-clock time that is written.
     */
    @JvmStatic
    fun stampIfMissing(file: File, mime: String?, millis: Long, offsetMillis: Int? = null): Boolean {
        if (millis <= 0L || !file.exists() || file.length() < 12L) return false
        val stamped =
            when {
                isJpeg(file, mime) -> stampJpegExif(file, millis, zoneOf(offsetMillis))
                isIsoBmff(file, mime) -> stampIsoBmff(file, millis)
                isPng(file, mime) -> stampPng(file, millis, zoneOf(offsetMillis))
                else -> false
            }
        file.setLastModified(millis)
        return stamped
    }

    private fun stampJpegExif(file: File, millis: Long, zone: TimeZone): Boolean =
        runCatching {
                val exif = ExifInterface(file.absolutePath)
                // A blank, zeroed or pre-1990 date is what an editor leaves after stripping the
                // real one, and Photos ignores it, so it is overwritten like a missing one.
                if (
                    DateStampPolicy.isUsableExifDate(
                        exif.getAttribute(ExifInterface.TAG_DATETIME_ORIGINAL)
                    )
                ) {
                    return false
                }
                val formatted = formatExifDate(millis, zone)
                exif.setAttribute(ExifInterface.TAG_DATETIME_ORIGINAL, formatted)
                exif.setAttribute(ExifInterface.TAG_DATETIME, formatted)
                exif.setAttribute(ExifInterface.TAG_DATETIME_DIGITIZED, formatted)
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                    exif.setAttribute(
                        ExifInterface.TAG_OFFSET_TIME_ORIGINAL,
                        formatExifOffset(millis, zone),
                    )
                }
                exif.saveAttributes()
                true
            }
            .getOrDefault(false)

    private fun stampIsoBmff(file: File, millis: Long): Boolean =
        runCatching {
                val qtSeconds = (millis / 1000L) + EPOCH_1904_TO_1970_SECONDS
                if (qtSeconds <= 0L) return false
                RandomAccessFile(file, "rw").use { raf ->
                    patchContainerBoxes(raf, 0L, raf.length(), qtSeconds, depth = 0)
                }
            }
            .getOrDefault(false)

    private fun patchContainerBoxes(
        raf: RandomAccessFile,
        start: Long,
        end: Long,
        qtSeconds: Long,
        depth: Int,
    ): Boolean {
        if (depth > 8) return false
        var pos = start
        var patched = false
        var steps = 0
        val header = ByteArray(8)
        while (pos + 8 <= end && steps++ < MAX_BOX_STEPS) {
            raf.seek(pos)
            if (raf.read(header) != 8) break
            val size32 = readUInt32(header, 0)
            val type = String(header, 4, 4, Charsets.US_ASCII)
            var headerSize = 8L
            val boxSize =
                when (size32) {
                    0L -> end - pos
                    1L -> {
                        if (pos + 16 > end) break
                        headerSize = 16L
                        raf.readLong()
                    }
                    else -> size32
                }
            if (boxSize < headerSize || pos + boxSize > end) break
            val bodyStart = pos + headerSize
            val boxEnd = pos + boxSize
            when (type) {
                "moov", "trak", "mdia" ->
                    if (patchContainerBoxes(raf, bodyStart, boxEnd, qtSeconds, depth + 1)) {
                        patched = true
                    }
                "mvhd", "tkhd", "mdhd" ->
                    if (patchTimeHeaderBox(raf, bodyStart, boxEnd, qtSeconds)) {
                        patched = true
                    }
            }
            pos = boxEnd
        }
        return patched
    }

    private fun patchTimeHeaderBox(
        raf: RandomAccessFile,
        bodyStart: Long,
        boxEnd: Long,
        qtSeconds: Long,
    ): Boolean {
        if (bodyStart + 12 > boxEnd) return false
        raf.seek(bodyStart)
        val version = raf.readUnsignedByte()
        raf.skipBytes(3) // flags
        return when (version) {
            0 -> {
                if (bodyStart + 12 > boxEnd) return false
                val existing = raf.readInt().toLong() and 0xFFFFFFFFL
                if (DateStampPolicy.isUsableQuickTimeSeconds(existing)) return false
                raf.seek(bodyStart + 4)
                raf.writeInt(qtSeconds.toInt())
                raf.writeInt(qtSeconds.toInt())
                true
            }
            1 -> {
                if (bodyStart + 20 > boxEnd) return false
                val existing = raf.readLong()
                if (DateStampPolicy.isUsableQuickTimeSeconds(existing)) return false
                raf.seek(bodyStart + 4)
                raf.writeLong(qtSeconds)
                raf.writeLong(qtSeconds)
                true
            }
            else -> false
        }
    }

    private fun stampPng(file: File, millis: Long, zone: TimeZone): Boolean =
        runCatching {
                RandomAccessFile(file, "rw").use { raf ->
                    val sig = ByteArray(8)
                    if (raf.read(sig) != 8 || !sig.contentEquals(PNG_SIGNATURE)) return false
                    var pos = 8L
                    val len = raf.length()
                    var iendPos = -1L
                    var steps = 0
                    while (pos + 12 <= len && steps++ < MAX_PNG_CHUNKS) {
                        raf.seek(pos)
                        val chunkLen = raf.readInt().toLong() and 0xFFFFFFFFL
                        val typeBytes = ByteArray(4)
                        raf.readFully(typeBytes)
                        val type = String(typeBytes, Charsets.US_ASCII)
                        if (type == "tEXt" && chunkLen in 14..1024) {
                            val preview = ByteArray(minOf(chunkLen.toInt(), 32))
                            raf.readFully(preview)
                            if (String(preview, Charsets.ISO_8859_1).startsWith("Creation Time\u0000")) {
                                return false
                            }
                        }
                        if (type == "IEND") {
                            iendPos = pos
                            break
                        }
                        pos += 12L + chunkLen
                    }
                    if (iendPos < 0L) return false
                    val value =
                        SimpleDateFormat(PNG_DATE_PATTERN, Locale.US)
                            .apply { timeZone = zone }
                            .format(Date(millis))
                    val text = "Creation Time\u0000$value".toByteArray(Charsets.ISO_8859_1)
                    val type = "tEXt".toByteArray(Charsets.US_ASCII)
                    val crc =
                        CRC32().apply {
                            update(type)
                            update(text)
                        }
                    val totalInsert = 12 + text.size
                    shiftTail(raf, iendPos, totalInsert)
                    raf.seek(iendPos)
                    raf.writeInt(text.size)
                    raf.write(type)
                    raf.write(text)
                    raf.writeInt(crc.value.toInt())
                    true
                }
            }
            .getOrDefault(false)

    private fun shiftTail(raf: RandomAccessFile, offset: Long, delta: Int) {
        val originalLen = raf.length()
        raf.setLength(originalLen + delta)
        val buf = ByteArray(COPY_BUFFER)
        var remaining = originalLen - offset
        while (remaining > 0) {
            val chunk = minOf(remaining, buf.size.toLong()).toInt()
            val src = offset + remaining - chunk
            raf.seek(src)
            raf.readFully(buf, 0, chunk)
            raf.seek(src + delta)
            raf.write(buf, 0, chunk)
            remaining -= chunk
        }
    }

    private fun zoneOf(offsetMillis: Int?): TimeZone =
        offsetMillis?.let { SimpleTimeZone(it, "GMT") } ?: TimeZone.getDefault()

    private fun formatExifDate(millis: Long, zone: TimeZone): String =
        SimpleDateFormat(EXIF_DATE_PATTERN, Locale.US).apply { timeZone = zone }.format(Date(millis))

    private fun formatExifOffset(millis: Long, zone: TimeZone): String {
        val offsetMinutes = zone.getOffset(millis) / 60_000
        val sign = if (offsetMinutes >= 0) "+" else "-"
        val abs = kotlin.math.abs(offsetMinutes)
        return String.format(Locale.US, "%s%02d:%02d", sign, abs / 60, abs % 60)
    }

    private fun isJpeg(file: File, mime: String?): Boolean {
        if (mime.equals("image/jpeg", ignoreCase = true)) return true
        val head = readHeader(file, 2)
        return head.size >= 2 && head[0] == 0xFF.toByte() && head[1] == 0xD8.toByte()
    }

    private fun isPng(file: File, mime: String?): Boolean {
        if (mime.equals("image/png", ignoreCase = true)) return true
        val head = readHeader(file, 8)
        return head.size == 8 && head.contentEquals(PNG_SIGNATURE)
    }

    private fun isIsoBmff(file: File, mime: String?): Boolean {
        if (mime != null && (mime.contains("mp4") || mime.contains("quicktime") || mime.contains("3gpp"))) {
            return true
        }
        val head = readHeader(file, 8)
        return head.size == 8 && String(head, 4, 4, Charsets.US_ASCII) == "ftyp"
    }

    private fun readHeader(file: File, count: Int): ByteArray =
        runCatching {
                RandomAccessFile(file, "r").use { raf ->
                    val len = minOf(count.toLong(), raf.length()).toInt()
                    ByteArray(len).also { raf.readFully(it) }
                }
            }
            .getOrDefault(ByteArray(0))

    private fun readUInt32(buf: ByteArray, off: Int): Long =
        ((buf[off].toLong() and 0xFF) shl 24) or
            ((buf[off + 1].toLong() and 0xFF) shl 16) or
            ((buf[off + 2].toLong() and 0xFF) shl 8) or
            (buf[off + 3].toLong() and 0xFF)
}
