package app.bensonheimer.backup

import java.io.File
import java.io.IOException
import kotlin.io.path.createTempDirectory
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith
import kotlin.test.assertFalse
import kotlin.test.assertTrue

class SyncTransferTest {
    private val fixture = ByteArray(64).also { "T-DB".toByteArray().copyInto(it, 16) }

    private inner class Database(var ids: List<String>) : PlannerData.Database {
        private var original = emptyList<String>()
        var failCopy = false
        var committed = false
        var cancelled = false
        var closed = false
        override fun getPath() = "planner-db.realm"
        override fun revision() = 7L
        override fun models() = arrayOf<Class<*>>(String::class.java)
        override fun rows(model: Class<*>) = ids
        override fun plannerId(planner: Any) = planner as String
        override fun beginTransaction() { original = ids }
        override fun clearRows(model: Class<*>) { ids = emptyList() }
        override fun copyRows(rows: Iterable<*>) {
            if (failCopy) throw IOException("Storage full")
            ids = rows.map { it as String }
        }
        override fun commitSync() { committed = true }
        override fun cancelSync() {
            ids = original
            cancelled = true
        }
        override fun writeSnapshot(destination: File) = destination.writeBytes(fixture)
        override fun close() { closed = true }
    }

    private inner class Devices : PlannerData.Host, SyncTransfer.Remote {
        val live = Database(listOf("local"))
        val source = Database(listOf("first", "second"))
        var selected = "local"
        var remoteTag: String? = "v1"
        var missingPutTag = false
        var corrupt = false
        val requests = mutableListOf<String>()

        override fun openDatabase(snapshot: File?) = if (snapshot == null) live else source
        override fun selectedPlanner() = selected
        override fun selectPlanner(id: String) { selected = id }
        override fun currentVersion(): String? {
            requests.add("HEAD")
            return remoteTag
        }
        override fun upload(file: File, previous: String?): String? {
            assertTrue(live.closed)
            assertTrue(file.readBytes().contentEquals(fixture))
            assertEquals(remoteTag, previous)
            requests.add("PUT $previous")
            remoteTag = "v2"
            return if (missingPutTag) null else remoteTag
        }
        override fun download(file: File, previous: String?): String? {
            requests.add("GET $previous")
            if (previous == remoteTag) return null
            file.writeBytes(if (corrupt) byteArrayOf(1) else fixture)
            return remoteTag
        }
        fun sync(role: String, previous: String? = null, revision: Long = -1): SyncTransfer {
            val dir = createTempDirectory().toFile()
            return try {
                SyncTransfer.run(this, this, dir, role, previous, revision)
            } finally {
                dir.deleteRecursively()
            }
        }
    }

    @Test
    fun `sender creates and updates only the version authorized by the user`() = with(Devices()) {
        remoteTag = null
        assertEquals("v2", sync("Sender").tag)
        assertEquals(7, sync("Sender", "v2", 7).revision)
        assertEquals(7, sync("Sender", "v2", 6).revision)
        assertEquals(listOf("HEAD", "PUT null", "HEAD", "HEAD", "PUT v2"), requests)
        assertFalse(live.committed)
    }

    @Test
    fun `a different sender or deleted file requires confirmation even if the device has edits`() = with(Devices()) {
        assertFailsWith<IOException> { sync("Sender", "old") }
        remoteTag = null
        assertFailsWith<IOException> { sync("Sender", "v1") }
        assertEquals(listOf("HEAD", "HEAD"), requests)
        assertFalse(live.closed)
    }

    @Test
    fun `sender verifies missing PUT tags and rejects a different file`() = with(Devices()) {
        missingPutTag = true
        assertEquals("v2", sync("Sender", "v1").tag)
        assertEquals(listOf("HEAD", "PUT v1", "GET null"), requests)
        corrupt = true
        assertFailsWith<IOException> { sync("Sender", "v2") }
        Unit
    }

    @Test
    fun `receiver only downloads and skips an unchanged file`() = with(Devices()) {
        assertEquals("v1", sync("Receiver", "v1").tag)
        assertFalse(live.committed)
        assertEquals("v1", sync("Receiver", "old").tag)
        assertTrue(live.committed && live.closed && source.closed)
        assertEquals(source.ids, live.ids)
        assertEquals("first", selected)
        assertEquals(listOf("GET v1", "GET old"), requests)
    }

    @Test
    fun `receiver retains a selected planner that is still present`() = with(Devices()) {
        selected = "second"
        sync("Receiver")
        assertEquals("second", selected)
    }

    @Test
    fun `invalid or empty remote planners never clear the live database`() = with(Devices()) {
        corrupt = true
        assertFailsWith<IOException> { sync("Receiver") }
        corrupt = false
        source.ids = emptyList()
        assertFailsWith<IOException> { sync("Receiver") }
        assertFalse(live.committed || live.cancelled)
        assertEquals(listOf("local"), live.ids)
        assertEquals("local", selected)
    }

    @Test
    fun `failed receiver transaction rolls back without changing selection`() = with(Devices()) {
        live.failCopy = true
        assertFailsWith<IOException> { sync("Receiver") }
        assertTrue(live.cancelled && live.closed && source.closed)
        assertFalse(live.committed)
        assertEquals(listOf("local"), live.ids)
        assertEquals("local", selected)
    }

    @Test
    fun `off and unknown roles never transfer anything`() = with(Devices()) {
        assertFailsWith<IOException> { sync("Off") }
        assertFailsWith<IOException> { sync("unknown") }
        assertTrue(requests.isEmpty())
    }
}
