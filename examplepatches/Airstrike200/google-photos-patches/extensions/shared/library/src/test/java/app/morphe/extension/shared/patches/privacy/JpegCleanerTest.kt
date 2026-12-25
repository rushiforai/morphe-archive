package app.morphe.extension.shared.patches.privacy

import java.io.ByteArrayOutputStream
import java.io.IOException
import org.junit.Assert.assertArrayEquals
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertThrows
import org.junit.Assert.assertTrue
import org.junit.Test

internal fun bytes(vararg parts: Any): ByteArray =
    ByteArrayOutputStream()
        .apply {
            parts.forEach {
                when (it) {
                    is Int -> write(it)
                    is String -> write(it.toByteArray(Charsets.ISO_8859_1))
                    is ByteArray -> write(it)
                }
            }
        }
        .toByteArray()

internal fun ByteArray.has(text: String): Boolean = text in String(this, Charsets.ISO_8859_1)

/** Little-endian EXIF with [orientation], a maker's name and nothing else. */
internal fun tiff(orientation: Int): ByteArray =
    bytes(
        "II", 42, 0, 8, 0, 0, 0, 2, 0,
        0x0F, 0x01, 2, 0, 6, 0, 0, 0, 38, 0, 0, 0,
        0x12, 0x01, 3, 0, 1, 0, 0, 0, orientation, 0, 0, 0,
        0, 0, 0, 0, "SECRET",
    )

class JpegCleanerTest {
    private val start = bytes(0xFF, 0xD8)
    private val end = bytes(0xFF, 0xD9)
    private val jfif = segment(0xE0, bytes("JFIF", 0, 1, 1, 0, 0, 1, 0, 1, 0, 0))
    private val profile = segment(0xE2, bytes("ICC_PROFILE", 0, 1, 1, "colours"))
    private val tables = segment(0xDB, bytes("table"))

    // The data holds an escaped FF, a restart marker and padding before the marker that ends it.
    private val scan = bytes(segment(0xDA, bytes("scan")), 1, 2, 0xFF, 0, 3, 0xFF, 0xD0, 4)

    private fun segment(marker: Int, body: ByteArray) =
        bytes(0xFF, marker, (body.size + 2) shr 8, (body.size + 2) and 0xFF, body)

    private fun exif(orientation: Int) = segment(0xE1, bytes("Exif", 0, 0, tiff(orientation)))

    private fun clean(vararg parts: Any): ByteArray =
        ByteArrayOutputStream()
            .also { JpegCleaner.clean(bytes(*parts).inputStream(), it) }
            .toByteArray()

    @Test
    fun onlyThePictureAndItsColoursStay() {
        val cleaned =
            clean(
                start, jfif, exif(1), segment(0xE1, bytes("http://ns.adobe.com/xap SECRET")),
                segment(0xED, bytes("Photoshop SECRET")), segment(0xE2, bytes("MPF", 0, "SECRET")),
                segment(0xE4, bytes("SECRET")), segment(0xFE, bytes("SECRET")), profile, tables,
                scan, end,
            )
        assertArrayEquals(bytes(start, jfif, profile, tables, scan, end), cleaned)
    }

    @Test
    fun aTurnedPhotoStaysTurned() {
        val cleaned = clean(start, exif(6), exif(3), tables, scan, end)
        assertArrayEquals(
            bytes(start, segment(0xE1, MinimalExif.block(6)), tables, scan, end),
            cleaned,
        )
        assertEquals(6, MinimalExif.orientation(MinimalExif.block(6), 6))
        assertFalse(cleaned.has("SECRET"))
    }

    @Test
    fun theClipBehindAMotionPhotoIsLeftOut() {
        assertArrayEquals(
            bytes(start, tables, scan, end),
            clean(start, tables, scan, end, "ftypmp42 SECRET", end),
        )
    }

    @Test
    fun aProgressivePhotoKeepsAllItsScans() {
        // The table between the scans holds the bytes of an end marker.
        val between = segment(0xC4, bytes(0xFF, 0xD9, 7))
        assertArrayEquals(
            bytes(start, tables, scan, between, scan, end),
            clean(start, tables, scan, between, segment(0xFE, bytes("SECRET")), scan, end),
        )
    }

    @Test
    fun aThumbnailInTheFirstSegmentIsDropped() {
        val withThumbnail =
            segment(0xE0, bytes("JFIF", 0, 1, 1, 0, 0, 1, 0, 1, 1, 1, 0x50, 0x51, 0x52))
        assertArrayEquals(
            bytes(start, jfif, tables, scan, end),
            clean(start, withThumbnail, tables, scan, end),
        )
    }

    @Test
    fun aPictureCutShortIsClosedAndAFileWithoutOneIsRefused() {
        assertArrayEquals(bytes(start, tables, scan, end), clean(start, tables, scan))
        assertThrows(IOException::class.java) { clean(start, exif(1)) }
        assertThrows(IOException::class.java) { clean(start, bytes(0xFF, 0xE1, 9, 9, "short")) }
        assertThrows(IOException::class.java) { clean("not a photo") }
    }

    @Test
    fun aBrokenOrientationIsUpright() {
        assertEquals(1, MinimalExif.orientation(tiff(9), 0))
        assertEquals(1, MinimalExif.orientation(tiff(6).copyOf(20), 0))
        assertEquals(1, MinimalExif.orientation(bytes("XX"), 0))
        assertEquals(8, MinimalExif.orientation(tiff(8), 0))
        assertTrue(MinimalExif.startsHere(MinimalExif.block(2)))
    }
}
