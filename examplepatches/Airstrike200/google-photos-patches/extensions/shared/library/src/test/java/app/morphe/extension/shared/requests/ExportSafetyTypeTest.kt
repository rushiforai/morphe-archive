package app.morphe.extension.shared.requests

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class ExportSafetyTypeTest {
    private fun box(brand: String): ByteArray =
        byteArrayOf(0, 0, 0, 24) + "ftyp".toByteArray() + brand.toByteArray() + ByteArray(4)

    @Test
    fun `a HEIC file is told apart from a JPEG by its bytes`() {
        assertEquals("image/heic", ExportSafety.sniffImageMime(box("heic")))
        assertEquals("image/heic", ExportSafety.sniffImageMime(box("heix")))
        assertEquals("image/heif", ExportSafety.sniffImageMime(box("mif1")))
        assertEquals("image/avif", ExportSafety.sniffImageMime(box("avif")))
        assertEquals("image/jpeg", ExportSafety.sniffImageMime(byteArrayOf(-1, -40, -1, -32) + ByteArray(8)))
    }

    @Test
    fun `other formats are recognised`() {
        val png = byteArrayOf(-119, 80, 78, 71, 13, 10, 26, 10) + ByteArray(8)
        assertEquals("image/png", ExportSafety.sniffImageMime(png))
        assertEquals("image/gif", ExportSafety.sniffImageMime("GIF89a".toByteArray() + ByteArray(8)))
        val webp = "RIFF".toByteArray() + ByteArray(4) + "WEBPVP8 ".toByteArray()
        assertEquals("image/webp", ExportSafety.sniffImageMime(webp))
    }

    @Test
    fun `videos, unknown bytes and short input give no image type`() {
        assertNull(ExportSafety.sniffImageMime(box("isom")))
        assertNull(ExportSafety.sniffImageMime(box("mp42")))
        assertNull(ExportSafety.sniffImageMime(box("qt  ")))
        assertNull(ExportSafety.sniffImageMime(ByteArray(0)))
        assertNull(ExportSafety.sniffImageMime(byteArrayOf(1, 2, 3)))
        assertNull(ExportSafety.sniffImageMime("not an image at all".toByteArray()))
    }

    @Test
    fun `an extension that fits is kept`() {
        assertEquals("IMG_1.heic", ExportSafety.nameForMime("IMG_1.heic", "image/heic"))
        assertEquals("IMG_1.HEIC", ExportSafety.nameForMime("IMG_1.HEIC", "image/heic"))
        assertEquals("IMG_1.heif", ExportSafety.nameForMime("IMG_1.heif", "image/heic"))
        assertEquals("a.jpeg", ExportSafety.nameForMime("a.jpeg", "image/jpeg"))
        assertEquals("a.jpg", ExportSafety.nameForMime("a.jpg", "image/jpeg"))
    }

    @Test
    fun `an extension that disagrees is replaced, not stacked`() {
        // A thumbnail or cloud copy is a JPEG whatever the original was called.
        assertEquals("IMG_1.jpg", ExportSafety.nameForMime("IMG_1.heic", "image/jpeg"))
        assertEquals("IMG_1.heic", ExportSafety.nameForMime("IMG_1.jpg", "image/heic"))
        assertEquals("IMG_1.png", ExportSafety.nameForMime("IMG_1", "image/png"))
        assertEquals("my.photo.webp", ExportSafety.nameForMime("my.photo.png", "image/webp"))
    }

    @Test
    fun `the type follows the name between HEIC and HEIF`() {
        assertEquals("image/heic", ExportSafety.mimeForName("IMG_1.heic", "image/heif"))
        assertEquals("image/heif", ExportSafety.mimeForName("IMG_1.HEIF", "image/heic"))
        assertEquals("image/heic", ExportSafety.mimeForName("IMG_1.jpg", "image/heic"))
        assertEquals("image/jpeg", ExportSafety.mimeForName("IMG_1.heic", "image/jpeg"))
    }

    @Test
    fun `an unknown type leaves the name alone`() {
        assertEquals("clip.mp4", ExportSafety.nameForMime("clip.mp4", "video/mp4"))
    }

    @Test
    fun `the old resolver still lets the library mime win inside one kind`() {
        // What went wrong: .heic plus the cloud copy's image/jpeg resolved to image/jpeg.
        assertEquals("image/jpeg", ExportSafety.resolveMimeType("IMG_1.heic", "image/jpeg"))
        // With the bytes' type and the fixed name it agrees with the file.
        assertEquals("image/heic", ExportSafety.resolveMimeType("IMG_1.heic", "image/heic"))
    }
}
