package app.morphe.extension.shared.patches.privacy

import java.io.File
import java.io.IOException
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertThrows
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.rules.TemporaryFolder

class CleanCopiesTest {
    @get:Rule val folder = TemporaryFolder()

    private val jpeg =
        bytes(0xFF, 0xD8, 0xFF, 0xFE, 0, 8, "SECRET", 0xFF, 0xDA, 0, 4, 1, 2, "data", 0xFF, 0xD9)
    private var opened = 0

    private fun CleanCopies.ask(share: String, name: String, content: ByteArray = jpeg) =
        copyOf(share, "content://photos/$name", "image/jpeg") {
            opened++
            content.inputStream()
        }

    private fun dir(): File = File(folder.root, "copies")

    @Test
    fun aCopyIsMadeOnceForEachShare() {
        val copies = CleanCopies(dir())
        val first = checkNotNull(copies.ask("share-1", "a"))
        val times = opened
        assertEquals(first, copies.ask("share-1", "a"))
        assertEquals(times, opened)
        assertNotEquals(first, copies.ask("share-2", "a"))
        assertNotEquals(first, copies.ask("share-1", "b"))
        assertFalse(first.readBytes().has("SECRET"))
        assertTrue(first.readBytes().has("data"))
    }

    @Test
    fun aFailureLeavesNothingBehind() {
        val copies = CleanCopies(dir())
        val broken = jpeg.copyOf(10)
        assertThrows(IOException::class.java) { copies.ask("share", "a", broken) }
        assertEquals(0, dir().listFiles().orEmpty().size)
    }

    @Test
    fun otherFormatsHaveNoCopy() {
        assertNull(CleanCopies(dir()).ask("share", "a", bytes(0x89, "PNG", 13, 10, 26, 10)))
    }

    @Test
    fun theOldestCopiesGoFirstWhenRoomRunsOut() {
        val size = checkNotNull(CleanCopies(dir()).ask("x", "x")).length()
        dir().listFiles().orEmpty().forEach { it.delete() }
        val copies = CleanCopies(dir(), maxBytes = size * 2)
        val old = checkNotNull(copies.ask("share", "a")).apply { setLastModified(NOW - 9_000) }
        val newer = checkNotNull(copies.ask("share", "b")).apply { setLastModified(NOW - 5_000) }
        val newest = checkNotNull(copies.ask("share", "c"))
        assertEquals(listOf(false, true, true), listOf(old, newer, newest).map { it.exists() })
    }

    @Test
    fun copiesAreGoneAfterADay() {
        val copies = CleanCopies(dir())
        val old = checkNotNull(copies.ask("share", "a")).apply { setLastModified(NOW - DAY_AND_MORE) }
        copies.ask("share", "b")
        assertFalse(old.exists())
    }

    private companion object {
        val NOW = System.currentTimeMillis()
        const val DAY_AND_MORE = 25L * 60 * 60 * 1000
    }
}
