package app.morphe.extension.shared.patches.toolkit

import java.io.ByteArrayOutputStream
import java.io.DataOutputStream
import java.io.File
import java.nio.ByteBuffer
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test

class MediaDateStamperVideoTest {
    private lateinit var dir: File

    @Before
    fun setUp() {
        dir = File.createTempFile("date-stamper", "").also {
            it.delete()
            it.mkdirs()
        }
    }

    @After
    fun tearDown() {
        dir.deleteRecursively()
    }

    @Test
    fun `a video with no creation time gets one in every header`() {
        val file = mp4(creation = 0L)

        assertTrue(MediaDateStamper.stampIfMissing(file, "video/mp4", DATE))

        assertEquals(listOf(QT_DATE, QT_DATE, QT_DATE), creationTimes(file))
        assertEquals(DATE, file.lastModified())
    }

    @Test
    fun `a creation time muxers write for no date is replaced`() {
        val file = mp4(creation = DateStampPolicy.EPOCH_1904_TO_1970_SECONDS)

        assertTrue(MediaDateStamper.stampIfMissing(file, "video/mp4", DATE))

        assertEquals(listOf(QT_DATE, QT_DATE, QT_DATE), creationTimes(file))
    }

    @Test
    fun `a real embedded creation time is never overwritten`() {
        val real = DateStampPolicy.EPOCH_1904_TO_1970_SECONDS + 1_500_000_000L
        val file = mp4(creation = real)

        assertFalse(MediaDateStamper.stampIfMissing(file, "video/mp4", DATE))

        assertEquals(listOf(real, real, real), creationTimes(file))
        // The modified time still carries the date.
        assertEquals(DATE, file.lastModified())
    }

    @Test
    fun `a version 1 header is stamped too`() {
        val file = mp4(creation = 0L, version = 1)

        assertTrue(MediaDateStamper.stampIfMissing(file, "video/quicktime", DATE))

        assertEquals(listOf(QT_DATE, QT_DATE, QT_DATE), creationTimes(file, version = 1))
    }

    @Test
    fun `a file with no date to give is left untouched`() {
        val file = mp4(creation = 0L)
        val before = file.readBytes()

        assertFalse(MediaDateStamper.stampIfMissing(file, "video/mp4", 0L))

        assertTrue(before.contentEquals(file.readBytes()))
    }

    // ftyp, then moov holding mvhd and trak{tkhd, mdia{mdhd}}.
    private fun mp4(creation: Long, version: Int = 0): File {
        fun header(type: String) = box(type, timeHeaderBody(creation, version))
        val moov =
            box(
                "moov",
                header("mvhd") + box("trak", header("tkhd") + box("mdia", header("mdhd"))),
            )
        val ftyp = box("ftyp", "isom".toByteArray() + ByteArray(4))
        return File(dir, "clip.mp4").also {
            it.writeBytes(ftyp + moov)
            it.setLastModified(0L)
        }
    }

    private fun timeHeaderBody(creation: Long, version: Int): ByteArray {
        val out = ByteArrayOutputStream()
        DataOutputStream(out).use {
            it.writeByte(version)
            it.write(ByteArray(3)) // flags
            if (version == 1) {
                it.writeLong(creation)
                it.writeLong(creation) // modification
            } else {
                it.writeInt(creation.toInt())
                it.writeInt(creation.toInt())
            }
            it.write(ByteArray(80)) // the rest of the header, unused here
        }
        return out.toByteArray()
    }

    private fun box(type: String, body: ByteArray): ByteArray =
        ByteBuffer.allocate(8 + body.size)
            .putInt(8 + body.size)
            .put(type.toByteArray(Charsets.US_ASCII))
            .put(body)
            .array()

    // Creation time of every mvhd/tkhd/mdhd in the file, in file order.
    private fun creationTimes(file: File, version: Int = 0): List<Long> {
        val bytes = file.readBytes()
        val buffer = ByteBuffer.wrap(bytes)
        return listOf("mvhd", "tkhd", "mdhd").map { type ->
            val at = indexOf(bytes, type.toByteArray(Charsets.US_ASCII))
            val body = at + 4
            if (version == 1) {
                buffer.getLong(body + 4)
            } else {
                buffer.getInt(body + 4).toLong() and 0xFFFFFFFFL
            }
        }
    }

    private fun indexOf(bytes: ByteArray, needle: ByteArray): Int =
        (0..bytes.size - needle.size).first { start ->
            needle.indices.all { bytes[start + it] == needle[it] }
        }

    private companion object {
        // 2020-01-01T00:00:00Z
        const val DATE = 1_577_836_800_000L
        const val QT_DATE = 1_577_836_800L + 2_082_844_800L
    }
}
