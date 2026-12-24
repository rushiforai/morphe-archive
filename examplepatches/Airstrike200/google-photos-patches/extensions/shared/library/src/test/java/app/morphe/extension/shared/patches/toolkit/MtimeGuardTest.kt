package app.morphe.extension.shared.patches.toolkit

import java.io.File
import java.io.IOException
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Assert.fail
import org.junit.Before
import org.junit.Test

class MtimeGuardTest {
    private lateinit var dir: File
    private lateinit var file: File

    @Before
    fun setUp() {
        dir = File.createTempFile("mtime-guard", "").also {
            it.delete()
            it.mkdirs()
        }
        file = File(dir, "photo.jpg").also { it.writeBytes(byteArrayOf(1, 2, 3)) }
        assertTrue(file.setLastModified(ORIGINAL_TIME))
    }

    @After
    fun tearDown() {
        dir.deleteRecursively()
    }

    @Test
    fun `rewriting in place keeps the modified time`() {
        MtimeGuard.preserving(file) { file.appendBytes(byteArrayOf(4, 5)) }
        assertEquals(5L, file.length())
        assertEquals(ORIGINAL_TIME, file.lastModified())
    }

    @Test
    fun `replacing the file keeps the modified time`() {
        MtimeGuard.preserving(file) {
            val replacement = File(dir, "photo.jpg.tmp").also { it.writeBytes(byteArrayOf(9)) }
            assertTrue(replacement.renameTo(file))
        }
        assertEquals(1L, file.length())
        assertEquals(ORIGINAL_TIME, file.lastModified())
    }

    @Test
    fun `a failing rewrite still restores the time and rethrows`() {
        try {
            MtimeGuard.preserving(file) {
                file.appendBytes(byteArrayOf(4))
                throw IOException("disk full")
            }
            fail("expected the IOException")
        } catch (expected: IOException) {
            assertEquals("disk full", expected.message)
        }
        assertEquals(ORIGINAL_TIME, file.lastModified())
    }

    @Test
    fun `a file removed by the block is not recreated`() {
        MtimeGuard.preserving(file) { file.delete() }
        assertFalse(file.exists())
    }

    @Test
    fun `restore ignores an unset time`() {
        MtimeGuard.restore(file, 0L)
        assertEquals(ORIGINAL_TIME, file.lastModified())
    }

    private companion object {
        // 2020-01-01T00:00:00Z, a whole second so every file system keeps it exactly.
        const val ORIGINAL_TIME = 1_577_836_800_000L
    }
}
