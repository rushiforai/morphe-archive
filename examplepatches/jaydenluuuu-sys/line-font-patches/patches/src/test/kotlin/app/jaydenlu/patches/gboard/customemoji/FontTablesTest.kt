package app.jaydenlu.patches.gboard.customemoji

import app.morphe.patcher.patch.PatchException
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.assertDoesNotThrow
import org.junit.jupiter.api.assertThrows
import org.junit.jupiter.api.io.TempDir
import java.io.File
import java.nio.ByteBuffer

class FontTablesTest {
    @TempDir
    lateinit var directory: File

    @Test
    fun `reads the tables of a font file`() {
        val file = write("emoji.ttf", font("CBDT", "CBLC", "cmap"))
        assertEquals(setOf("CBDT", "CBLC", "cmap"), fontTableTags(file))
        assertDoesNotThrow { checkFontTables(file) }
    }

    @Test
    fun `reads the first font of a collection`() {
        val first = font("COLR", "CPAL")
        val second = font("sbix")
        val header = ByteBuffer.allocate(20)
            .put("ttcf".toByteArray()).putInt(0x00010000).putInt(2)
            .putInt(20).putInt(20 + first.size).array()
        val file = write("emoji.ttc", header + first + second)
        assertEquals(setOf("COLR", "CPAL"), fontTableTags(file))
        assertDoesNotThrow { checkFontTables(file) }
    }

    @Test
    fun `refuses Apple's sbix font`() {
        val file = write("AppleColorEmoji.ttf", font("sbix", "cmap"))
        val error = assertThrows<PatchException> { checkFontTables(file) }
        assert("sbix" in error.message.orEmpty())
    }

    @Test
    fun `refuses a font without color emoji`() {
        assertThrows<PatchException> { checkFontTables(write("plain.ttf", font("glyf", "cmap"))) }
    }

    @Test
    fun `refuses a file that is not a font`() {
        assertThrows<PatchException> { checkFontTables(write("notes.ttf", "not a font at all".toByteArray())) }
    }

    private fun write(name: String, bytes: ByteArray) = directory.resolve(name).apply { writeBytes(bytes) }

    /** An sfnt header and table directory naming [tags]. The tables themselves are left out. */
    private fun font(vararg tags: String): ByteArray {
        val buffer = ByteBuffer.allocate(12 + 16 * tags.size)
            .putInt(0x00010000).putShort(tags.size.toShort()).putShort(0).putShort(0).putShort(0)
        tags.forEach { buffer.put(it.toByteArray()).putInt(0).putInt(0).putInt(0) }
        return buffer.array()
    }
}
