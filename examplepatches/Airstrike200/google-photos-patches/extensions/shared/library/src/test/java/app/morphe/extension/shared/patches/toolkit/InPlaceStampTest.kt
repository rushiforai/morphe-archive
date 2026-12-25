package app.morphe.extension.shared.patches.toolkit

import java.io.File
import java.nio.ByteBuffer
import java.nio.ByteOrder
import java.security.MessageDigest
import java.util.Base64
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.rules.TemporaryFolder

class InPlaceStampTest {
    @get:Rule val folder = TemporaryFolder()

    private val latin1 = Charsets.ISO_8859_1
    private val body = ByteArray(300_000) { (it * 31 % 251).toByte() }

    private val jpeg = bytes(0xFF, 0xD8, 0xFF, 0xDA, 0, 2) + body
    private val png =
        bytes(0x89, 0x50, 0x4E, 0x47, 0x0D, 0x0A, 0x1A, 0x0A, 0, 0, 0, 13) +
            "IHDR".toByteArray(latin1) +
            ByteArray(17) +
            body
    private val gif = "GIF89a".toByteArray(latin1) + body + bytes(0x3B)
    private val heic = box("ftyp", "heic0000".toByteArray(latin1)) + box("mdat", body)
    private val webp =
        "RIFF".toByteArray(latin1) +
            ByteBuffer.allocate(4).order(ByteOrder.LITTLE_ENDIAN).putInt(4 + body.size).array() +
            "WEBP".toByteArray(latin1) +
            body

    private fun bytes(vararg values: Int) = ByteArray(values.size) { values[it].toByte() }

    private fun box(type: String, payload: ByteArray) =
        ByteBuffer.allocate(4).putInt(payload.size + 8).array() +
            type.toByteArray(latin1) +
            payload

    private fun file(content: ByteArray): File = folder.newFile().apply { writeBytes(content) }

    private fun keyOf(file: File): String =
        Base64.getUrlEncoder()
            .withoutPadding()
            .encodeToString(MessageDigest.getInstance("SHA-1").digest(file.readBytes()))

    private fun stamp(file: File, key: String) =
        assertTrue(ExportStamp.stampFile(file, ExportStamp.SOURCE_PREFIX + key))

    @Test
    fun everyStampedFormatGivesBackTheKeyItHad() {
        mapOf("jpeg" to jpeg, "png" to png, "gif" to gif, "heic" to heic, "webp" to webp).forEach {
            (name, content) ->
            val file = file(content)
            val before = keyOf(file)
            stamp(file, before)
            assertNotEquals(name, before, keyOf(file))
            assertEquals(name, before, InPlaceStamp.originalKeyOf(file))
        }
    }

    @Test
    fun aFileWithoutAStampHasNone() {
        listOf(jpeg, png, gif, heic, webp, ByteArray(0), bytes(0xFF, 0xD8), "text".toByteArray())
            .forEach { assertNull(InPlaceStamp.originalKeyOf(file(it))) }
    }

    @Test
    fun aStampedFileEditedSinceIsNotTakenForTheOriginal() {
        val file = file(jpeg)
        stamp(file, keyOf(file))
        val edited = file.readBytes()
        edited[edited.size - 1] = (edited.last() + 1).toByte()
        file.writeBytes(edited)
        assertNull(InPlaceStamp.originalKeyOf(file))
    }

    @Test
    fun anExportedCopyIsNotTakenForAFileStampedInPlace() {
        listOf(jpeg, heic).forEach {
            val file = file(it)
            val original = keyOf(file)
            assertTrue(DedupBreaker.tag(file, "morphe-reupload:$original"))
            stamp(file, original)
            assertNull(InPlaceStamp.originalKeyOf(file))
        }
    }

    // What a new run does with a file 1.4.5 changed: its copy must not reuse the stuck key.
    @Test
    fun aCopyOfAStampedFileGetsAKeyOfItsOwn() {
        listOf(jpeg, heic).forEach {
            val file = file(it)
            val original = keyOf(file)
            stamp(file, original)
            val stuck = keyOf(file)
            val copy = file(file.readBytes())
            assertTrue(DedupBreaker.tag(copy, "morphe-reupload:$original"))
            stamp(copy, original)
            assertNotEquals(original, keyOf(copy))
            assertNotEquals(stuck, keyOf(copy))
        }
    }
}
