package app.morphe.extension.shared.patches.privacy

import java.io.File
import java.io.IOException
import java.io.RandomAccessFile
import java.nio.ByteBuffer
import org.junit.Assert.assertArrayEquals
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertThrows
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.rules.TemporaryFolder

class HeifCleanerTest {
    @get:Rule val folder = TemporaryFolder()

    private val picture = bytes("PICTURE-PICTURE-PICTURE")
    private val exif = bytes(0, 0, 0, 6, "Exif", 0, 0, tiff(6), "SECRET thumbnail")
    private val xmp = bytes("<x:xmpmeta>SECRET place ${"and more ".repeat(5)}</x:xmpmeta>")

    private fun int(value: Int) = ByteBuffer.allocate(4).putInt(value).array()

    private fun short(value: Int) = ByteBuffer.allocate(2).putShort(value.toShort()).array()

    private fun box(type: String, vararg body: Any) = bytes(*body).let { bytes(int(it.size + 8), type, it) }

    private fun entry(id: Int, type: String, vararg more: Any) =
        box("infe", int(2 shl 24), short(id), short(0), type, "name", 0, *more)

    /** Item [id] in [pieces] of position and length; [method] 1 counts from the idat box. */
    private fun place(id: Int, method: Int, vararg pieces: Pair<Int, Int>) =
        bytes(
            short(id), short(method), short(0), short(pieces.size),
            *pieces.flatMap { listOf(int(it.first), int(it.second)) }.toTypedArray(),
        )

    /** A photo whose EXIF is in two pieces after the picture, with its XMP inside the index. */
    private fun photo(front: ByteArray = ByteArray(0), tail: ByteArray = ByteArray(0), method: Int = 0): ByteArray {
        val head = box("ftyp", "heic", int(0), "mif1", "heic")
        fun index(data: Int) =
            box(
                "meta",
                int(0),
                box("hdlr", int(0), int(0), "pict", ByteArray(13)),
                box(
                    "iinf", int(0), short(4),
                    entry(1, "hvc1"),
                    entry(2, "Exif"),
                    entry(3, "mime", "application/rdf+xml", 0),
                    entry(4, "mime", "image/jpeg", 0),
                ),
                box(
                    "iprp",
                    box("ipco", box("ispe", int(0), int(64), int(48)), box("udes", int(0), "en", 0, "SECRET", 0)),
                    box("ipma", int(0), int(0)),
                ),
                box("uuid", "0123456789abcdefSECRET"),
                box("idat", "keep", xmp),
                box(
                    "iloc", int(1 shl 24), 0x44, 0, short(4),
                    place(1, 0, data to picture.size),
                    place(2, method, data + picture.size to 30, data + picture.size + 34 to exif.size - 30),
                    place(3, 1, 4 to xmp.size),
                    place(4, 1, 0 to 4),
                ),
            )
        val before = head.size + index(0).size + front.size + 8
        return bytes(
            head,
            index(before),
            front,
            box("mdat", picture, exif.copyOf(30), "gap!", exif.copyOfRange(30, exif.size)),
            tail,
        )
    }

    private fun clean(content: ByteArray): ByteArray {
        val file: File = folder.newFile().apply { writeBytes(content) }
        RandomAccessFile(file, "rw").use(HeifCleaner::clean)
        return file.readBytes()
    }

    @Test
    fun theMetadataIsOverwrittenAndNothingMoves() {
        val before = photo()
        val after = clean(before)
        assertTrue(before.has("SECRET place") && before.has("SECRET thumbnail"))
        assertFalse(after.has("SECRET"))
        assertEquals(before.size, after.size)
        assertTrue(after.has("PICTURE-PICTURE-PICTURE"))
        assertTrue(after.has("keep<x:xmpmeta xmlns:x=\"adobe:ns:meta/\"/>  "))
        assertEquals(String(before, Charsets.ISO_8859_1).indexOf("mdat"), String(after, Charsets.ISO_8859_1).indexOf("mdat"))
    }

    @Test
    fun theOrientationStaysReadable() {
        val after = clean(photo())
        val at = String(after, Charsets.ISO_8859_1).indexOf("Exif", startIndex = after.size - exif.size - 4)
        // The first piece holds 30 bytes, 26 of them after the position; the rest is past the gap.
        val block = after.copyOfRange(at, at + 26) + after.copyOfRange(at + 30, at + 36)
        assertArrayEquals(MinimalExif.block(6), block)
    }

    @Test
    fun aMakersBoxInFrontIsBlankedAndOneBehindIsCutOff() {
        val front = box("uuid", "0123456789abcdefSECRET")
        val whole = clean(photo(front, box("mpvd", "SECRET clip")))
        assertFalse(whole.has("SECRET"))
        assertEquals(photo(front).size, whole.size)
        assertTrue(whole.has("PICTURE-PICTURE-PICTURE"))
        assertArrayEquals(clean(photo()), clean(photo(tail = bytes(0, 0, 1, "SECRET, not a box"))))
    }

    @Test
    fun aFileItCannotReadIsRefused() {
        assertThrows(IOException::class.java) { clean(photo(method = 2)) }
        assertThrows(IOException::class.java) { clean(photo().copyOf(200)) }
        assertThrows(IOException::class.java) { clean(bytes("not a photo at all")) }
        assertThrows(IOException::class.java) { clean(box("ftyp", "heic", int(0))) }
    }

    @Test
    fun theBytesDecideWhatAFileIs() {
        fun format(head: ByteArray, mime: String?) = PhotoCleaner.formatOf(head, mime)
        assertEquals(PhotoCleaner.Format.HEIF, format(photo().copyOf(64), "image/jpeg"))
        assertEquals(
            PhotoCleaner.Format.HEIF,
            format(box("ftyp", "MiHE", int(0), "mif1", "miaf"), null),
        )
        assertEquals(PhotoCleaner.Format.JPEG, format(bytes(0xFF, 0xD8, 0xFF, 0xE1), "image/heic"))
        assertEquals(
            PhotoCleaner.Format.OTHER,
            format(box("ftyp", "isom", int(0), "mp42"), "video/mp4"),
        )
        assertEquals(PhotoCleaner.Format.OTHER, format(bytes(0x89, "PNG", 13, 10, 26, 10), "image/jpeg"))
        assertThrows(IOException::class.java) { format(bytes("something else"), "image/jpeg") }
    }
}
