package app.morphe.extension.shared.patches.toolkit

import java.io.File
import org.junit.After
import org.junit.Assert.assertArrayEquals
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test

class ExportStampTest {
    private lateinit var dir: File

    @Before
    fun setUp() {
        dir = File.createTempFile("export-stamp", "").also {
            it.delete()
            it.mkdirs()
        }
    }

    @After
    fun tearDown() {
        dir.deleteRecursively()
    }

    @Test
    fun `stamping replaces the file but keeps its modified time`() {
        val file = File(dir, "a.jpg").also { it.writeBytes(JPEG) }
        assertTrue(file.setLastModified(FIXED_DATE))

        assertTrue(ExportStamp.stampFile(file, "morphe-safe-offload source=abc"))

        assertTrue(file.length() > JPEG.size)
        assertTrue(String(file.readBytes(), Charsets.ISO_8859_1).contains("source=abc"))
        assertEquals(FIXED_DATE, file.lastModified())
        assertFalse(File(dir, "a.jpg.stamp").exists())
    }

    @Test
    fun `a format that cannot be stamped is left alone`() {
        val file = File(dir, "a.bin").also { it.writeBytes(ByteArray(32) { 7 }) }
        assertTrue(file.setLastModified(FIXED_DATE))

        assertFalse(ExportStamp.stampFile(file, "x"))

        assertEquals(32L, file.length())
        assertEquals(FIXED_DATE, file.lastModified())
    }

    @Test
    fun `tagging for a re-upload keeps the modified time too`() {
        val file = File(dir, "a.jpg").also { it.writeBytes(JPEG) }
        assertTrue(file.setLastModified(FIXED_DATE))

        assertTrue(DedupBreaker.tag(file, "morphe-reupload:abc"))

        assertTrue(file.length() > JPEG.size)
        assertEquals(FIXED_DATE, file.lastModified())
    }

    // An Ultra HDR photo keeps its gain map in a second picture behind the first, and a header among
    // the first segments says how far away it is.
    @Test
    fun `tagging moves nothing in a photo relative to its own header`() {
        val file = File(dir, "a.jpg").also { it.writeBytes(JPEG) }

        assertTrue(DedupBreaker.tag(file, "morphe-reupload:abc"))

        val tagged = file.readBytes()
        assertArrayEquals(
            JPEG.copyOfRange(2, JPEG.size),
            tagged.copyOfRange(tagged.size - JPEG.size + 2, tagged.size),
        )
    }

    @Test
    fun `a photo whose header does not parse is not tagged`() {
        val broken = JPEG.copyOf(12)
        val file = File(dir, "a.jpg").also { it.writeBytes(broken) }

        assertFalse(DedupBreaker.tag(file, "morphe-reupload:abc"))

        assertArrayEquals(broken, file.readBytes())
    }

    private companion object {
        // 2020-01-01T00:00:00Z
        const val FIXED_DATE = 1_577_836_800_000L

        // SOI, an APP0 segment (length 16), a DQT segment (length 4), then EOI: the smallest JPEG
        // whose segments both stampers can walk.
        val JPEG: ByteArray =
            byteArrayOf(0xFF.toByte(), 0xD8.toByte(), 0xFF.toByte(), 0xE0.toByte(), 0x00, 0x10) +
                "JFIF\u0000".toByteArray(Charsets.ISO_8859_1) +
                ByteArray(9) +
                byteArrayOf(0xFF.toByte(), 0xDB.toByte(), 0x00, 0x04, 0x00, 0x00) +
                byteArrayOf(0xFF.toByte(), 0xD9.toByte())
    }
}
