package app.bensonheimer.backup

import java.io.ByteArrayOutputStream
import java.io.File
import java.io.IOException
import java.io.InputStream
import java.io.OutputStream
import kotlin.io.path.createTempDirectory
import kotlin.test.Test
import kotlin.test.assertContentEquals
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith
import kotlin.test.assertFalse
import kotlin.test.assertNotEquals
import kotlin.test.assertNull
import kotlin.test.assertTrue

class BackupFilesTest {
    @Test
    fun `local imports are isolated and can be claimed only once`() {
        val id = BackupFiles.newId()
        assertTrue(BackupFiles.isLocal(id))
        assertFalse(BackupFiles.isLocal("google-id"))
        assertEquals("drive-restore", BackupFiles.directory("google-id"))
        assertNotEquals(BackupFiles.directory(id), BackupFiles.directory(BackupFiles.newId()))
        assertFailsWith<IllegalArgumentException> { BackupFiles.directory("local:../outside") }
        val cache = createTempDirectory().toFile()
        try {
            val directory = File(cache, BackupFiles.directory(id))
            assertTrue(directory.mkdir())
            assertNull(BackupFiles.claim(directory))
            val bytes = ByteArray(70000) { it.toByte() }
            "T-DB".toByteArray().copyInto(bytes, 16)
            File(directory, "incoming").outputStream().use { BackupFiles.copy(bytes.inputStream(), it) }
            val file = BackupFiles.claim(directory)
            BackupFiles.check(file)
            val copy = ByteArrayOutputStream()
            file.inputStream().use { BackupFiles.copy(it, copy) }
            assertContentEquals(bytes, copy.toByteArray())
            assertNull(BackupFiles.claim(directory))
        } finally {
            cache.deleteRecursively()
        }
    }

    @Test
    fun `empty responses truncated headers and login pages are rejected`() {
        val temp = File.createTempFile("planner", ".realm")
        try {
            for (text in listOf("", " ".repeat(16) + "T-DB", "<html>Sign in to your account</html>")) {
                temp.writeText(text)
                assertFailsWith<IOException> { BackupFiles.check(temp) }
            }
        } finally {
            temp.delete()
        }
    }

    @Test
    fun `streaming enforces limit without trusting a declared length`() {
        val endless = object : InputStream() {
            override fun read(): Int = 0
            override fun read(b: ByteArray, off: Int, len: Int) = len
        }
        assertFailsWith<IOException> { BackupFiles.copy(endless, OutputStream.nullOutputStream()) }
    }

    @Test
    fun `require a direct HTTPS file URL without embedded credentials or tokens`() {
        WebDav("https://example.org/dav/School%20Planner/backup-db.realm", "test")
        for (invalid in listOf(
            "http://example.org/foo.realm", "https://example.org", "https://example.org/path/",
            "https://user:pass@example.org/f.realm", "https://example.org/f.realm?token=abc",
            "https://example.org/f.realm#secret", "file:///tmp/backup.realm"
        )) {
            assertFailsWith<IllegalArgumentException> { WebDav(invalid, "test") }
        }
    }
}
