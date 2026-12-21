package io.github.wunderwungiel.patches.eduvulcan

import com.google.gson.JsonArray
import com.google.gson.JsonObject
import com.google.gson.JsonParser
import io.github.wunderwungiel.patches.eduvulcan.runtime.FolderSync
import io.github.wunderwungiel.patches.eduvulcan.runtime.FolderSync.Stored
import io.github.wunderwungiel.patches.eduvulcan.runtime.SessionException
import io.github.wunderwungiel.patches.eduvulcan.runtime.SessionException.Reason
import java.io.IOException
import java.util.Collections
import java.util.concurrent.atomic.AtomicInteger
import kotlin.test.*

class FolderSyncTest {
    /** The web folder, newest first. Like the real one, a page starts with the row of its cursor. */
    private inner class Web(var rows: List<JsonObject>) : FolderSync.Source {
        val cursors = mutableListOf<Long>()
        val fetched: MutableList<String> = Collections.synchronizedList(mutableListOf())
        var beforePage: (Int) -> Unit = { }
        var beforeMessage: (String) -> Unit = { }

        override fun page(cursor: Long, size: Int): JsonArray {
            cursors += cursor
            beforePage(cursors.size)
            return JsonArray().apply { rows.filter { cursor == 0L || it["id"].asLong <= cursor }.take(size).forEach(::add) }
        }

        override fun message(row: JsonObject): JsonObject {
            val key = row["apiGlobalKey"].asString
            beforeMessage(key)
            fetched += key
            return JsonObject().apply { addProperty("Id", key) }
        }
    }

    @Volatile private var now = 0L
    private val limit = java.util.concurrent.TimeUnit.SECONDS.toNanos(5)

    private fun row(id: Int, read: Boolean = true, important: Boolean = false, withdrawn: Boolean = false, readers: String? = null) =
        JsonParser.parseString("""{"apiGlobalKey":"m-$id","id":$id,"przeczytana":$read,"wazna":$important,"wycofana":$withdrawn,
            "nieprzeczytanePrzeczytanePrzez":${readers?.let { "\"$it\"" }}}""").asJsonObject

    private fun stored(folder: Int = 1, read: Boolean = true, important: Boolean = false, withdrawn: Boolean = false, readers: Int = 0, receivers: Int = 1) =
        Stored(folder, read, important, withdrawn, readers, receivers, true)

    private fun sync(web: Web, known: Map<String, Stored> = emptyMap(), folder: Int = 1, deadline: Long = limit, resume: Long = 0,
        failing: MutableSet<String> = mutableSetOf()) =
        FolderSync.run(web, folder, known, { now }, deadline, resume, failing)

    private fun ids(result: FolderSync.Result) = result.messages.map { it.asJsonObject["Id"].asString }

    @Test
    fun `read every page once although the cursor row repeats`() {
        for (count in listOf(0, 1, 49, 50, 51, 99, 100, 101, 148)) {
            val web = Web((count downTo 1).map { row(it) })
            val result = sync(web)
            assertEquals((count downTo 1).map { "m-$it" }, ids(result), "count $count")
            assertTrue(result.complete)
            assertEquals(count, web.fetched.size)
        }
    }

    @Test
    fun `return only messages that the app lacks or that changed`() {
        val known = mapOf(
            "m-8" to stored(),
            "m-7" to stored(read = false),
            "m-6" to stored(),
            "m-5" to stored(),
            "m-4" to stored(folder = 3),
            "m-3" to stored(read = false),
        )
        val web = Web(listOf(row(9), row(8), row(7), row(6, important = true), row(5, withdrawn = true), row(4), row(3, read = false)))
        assertEquals(listOf("m-9", "m-7", "m-6", "m-5", "m-4"), ids(sync(web, known)))
        assertEquals(5, web.fetched.size)
    }

    @Test
    fun `notice new readers of a sent message`() {
        val known = (1..5).associate { "m-$it" to stored(folder = 2, readers = 1, receivers = 3) }
        // The web counts unread recipients before read ones.
        val web = Web(listOf(row(5, readers = "2/1"), row(4, readers = "1/2"), row(3, readers = "3/1"), row(2), row(1, readers = "x")))
        assertEquals(listOf("m-4", "m-3", "m-2", "m-1"), ids(sync(web, known, folder = 2)))
    }

    @Test
    fun `survive arrivals and removals between two pages`() {
        val web = Web((120 downTo 1).map { row(it) })
        web.beforePage = { if (it == 2) web.rows = listOf(row(121)) + web.rows.filter { row -> row["id"].asInt != 71 } }
        val result = sync(web)
        // The removed row was already read. The new one belongs to the next sync.
        assertEquals((120 downTo 1).map { "m-$it" }, ids(result))
        assertTrue(result.complete)
    }

    @Test
    fun `refuse pages that do not move on`() {
        val rows = (60 downTo 1).map { row(it) }
        val stuck = object : FolderSync.Source {
            override fun page(cursor: Long, size: Int) = JsonArray().apply { rows.take(size).forEach(::add) }
            override fun message(row: JsonObject) = row
        }
        assertEquals(Reason.UNAVAILABLE, assertFailsWith<SessionException> { FolderSync.run(stuck, 1, emptyMap(), { 0 }, limit, 0, mutableSetOf()) }.reason)
        assertEquals(Reason.UNAVAILABLE, assertFailsWith<SessionException> { sync(Web(listOf(row(1), row(2)))) }.reason)
    }

    @Test
    fun `keep what was fetched before a later page or body failed`() {
        val web = Web((80 downTo 1).map { row(it) })
        web.beforePage = { if (it == 2) throw IOException("offline") }
        val first = sync(web)
        assertEquals((80 downTo 31).map { "m-$it" }, ids(first))
        assertFalse(first.complete)
        web.beforePage = { }
        web.beforeMessage = { if (it == "m-3") throw IOException("offline") }
        val second = sync(web)
        assertFalse(second.complete)
        assertFalse("m-3" in ids(second))
        assertTrue(ids(second).containsAll((80 downTo 31).map { "m-$it" }))
    }

    @Test
    fun `fail when nothing could be fetched`() {
        val web = Web((3 downTo 1).map { row(it) })
        web.beforeMessage = { throw IOException("offline") }
        assertFailsWith<IOException> { sync(web) }
        web.beforePage = { throw IOException("offline") }
        assertFailsWith<IOException> { sync(web) }
    }

    @Test
    fun `an account problem ends the sync whatever was fetched before`() {
        for (reason in listOf(Reason.LOGIN_NEEDED, Reason.IDENTITY, Reason.CLOSED)) {
            val web = Web((80 downTo 1).map { row(it) })
            web.beforePage = { if (it == 2) throw SessionException(reason) }
            assertEquals(reason, assertFailsWith<SessionException> { sync(web) }.reason)
        }
    }

    @Test
    fun `one message that cannot be shown does not stop the folder`() {
        val web = Web((60 downTo 1).map { row(it) })
        web.beforeMessage = { if (it == "m-40") throw IllegalStateException("Missing tresc") }
        val first = sync(web)
        assertEquals((60 downTo 1).filter { it != 40 }.map { "m-$it" }, ids(first))
        assertTrue(first.complete)
        // It must not turn every later sync into a failure either.
        assertEquals(0, sync(web, ids(first).associateWith { stored() }).messages.size())
        // When no message at all can be read, the portal has changed.
        web.beforeMessage = { throw IllegalStateException("Missing tresc") }
        assertEquals(Reason.UNAVAILABLE, assertFailsWith<SessionException> { sync(web) }.reason)
    }

    @Test
    fun `return the finished messages in time although others hang`() {
        val started = System.nanoTime()
        val release = java.util.concurrent.CountDownLatch(1)
        val web = Web((20 downTo 1).map { row(it) })
        web.beforeMessage = { if (it == "m-20" || it == "m-5") release.await(4, java.util.concurrent.TimeUnit.SECONDS) }
        try {
            val result = FolderSync.run(web, 1, emptyMap(), System::nanoTime, started + 500_000_000, 0, mutableSetOf())
            assertTrue(System.nanoTime() - started < 3_000_000_000)
            assertFalse(result.complete)
            assertEquals((20 downTo 1).filter { it != 20 && it != 5 }.map { "m-$it" }, ids(result))
        } finally { release.countDown() }
    }

    @Test
    fun `a hanging page does not lose the pages before it`() {
        val release = java.util.concurrent.CountDownLatch(1)
        val web = Web((80 downTo 1).map { row(it) })
        web.beforePage = { if (it == 2) release.await(4, java.util.concurrent.TimeUnit.SECONDS) }
        try {
            val result = FolderSync.run(web, 1, emptyMap(), System::nanoTime, System.nanoTime() + 500_000_000, 0, mutableSetOf())
            assertEquals((80 downTo 31).map { "m-$it" }, ids(result))
            assertFalse(result.complete)
        } finally { release.countDown() }
    }

    @Test
    fun `a huge unchanged folder is no failure and is checked in parts`() {
        val known = (500 downTo 1).associate { "m-$it" to stored() } - "m-20"
        val web = Web((500 downTo 1).map { row(it) })
        var resume = 0L
        val found = mutableListOf<String>()
        var runs = 0
        do {
            now = 0
            val first = web.cursors.size
            // Every run has time for four pages.
            web.beforePage = { if (web.cursors.size - first == 4) now = limit }
            val result = sync(web, known, resume = resume)
            found += ids(result)
            resume = result.resume
            assertEquals(0L, web.cursors[first], "new messages come first")
            assertEquals(result.complete, resume == 0L)
        } while (resume != 0L && ++runs < 20)
        assertTrue(runs in 1..10)
        assertEquals(listOf("m-20"), found.distinct())
    }

    @Test
    fun `new messages are complete before an earlier pass goes on`() {
        val web = Web((300 downTo 1).map { row(it) })
        val known = (220 downTo 1).associate { "m-$it" to stored() }
        val result = sync(web, known, resume = 100)
        assertEquals((300 downTo 221).map { "m-$it" }, ids(result))
        assertTrue(result.complete)
        // The page from 202 has no news, so the sync jumps from there.
        assertEquals(listOf(0L, 251L, 202L, 100L, 51L, 2L), web.cursors)
    }

    @Test
    fun `stop in time and continue with the next sync`() {
        val web = Web((120 downTo 1).map { row(it) })
        web.beforePage = { if (it == 2) now = limit }
        val first = sync(web)
        assertFalse(first.complete)
        assertEquals((120 downTo 71).map { "m-$it" }, ids(first))

        now = 0
        web.beforePage = { }
        val second = sync(web, ids(first).associateWith { stored() })
        assertTrue(second.complete)
        assertEquals((70 downTo 1).map { "m-$it" }, ids(second))
    }

    @Test
    fun `fail when the time was not enough for a single message`() {
        val web = Web(listOf(row(1)))
        web.beforePage = { now = limit }
        assertEquals(Reason.UNAVAILABLE, assertFailsWith<SessionException> { sync(web) }.reason)
        // Nothing to fetch is a success, however late.
        now = 0
        assertEquals(0, sync(web, mapOf("m-1" to stored())).messages.size())
    }

    @Test
    fun `fetch bodies with bounded concurrency`() {
        val running = AtomicInteger()
        val most = AtomicInteger()
        val web = Web((50 downTo 1).map { row(it) })
        web.beforeMessage = {
            most.accumulateAndGet(running.incrementAndGet(), ::maxOf)
            Thread.sleep(2)
            running.decrementAndGet()
        }
        sync(web)
        assertTrue(most.get() in 2..4, "${most.get()}")
    }

    @Test
    fun `only the first failure of a single message is reported`() {
        val web = Web((3 downTo 1).map { row(it) })
        val known = mapOf("m-3" to stored(), "m-1" to stored())
        val failing = mutableSetOf<String>()
        web.beforeMessage = { throw IOException("offline") }
        // The app repeats a failed sync at once, which is enough for a short outage.
        assertFailsWith<IOException> { sync(web, known, failing = failing) }
        assertEquals(0, sync(web, known, failing = failing).messages.size())
        web.beforeMessage = { }
        assertEquals(listOf("m-2"), ids(sync(web, known, failing = failing)))
        assertTrue(failing.isEmpty())
        // Without any stored message seen again, the portal itself may be the problem.
        web.beforeMessage = { throw IOException("offline") }
        repeat(3) { assertFails { sync(web, failing = failing) } }
    }

    @Test
    fun `a message that always fails does not hold up the rest of a huge folder`() {
        for (problem in listOf(IOException("offline"), IllegalStateException("Missing tresc"))) {
            val known = (500 downTo 1).associate { "m-$it" to stored() } - "m-499" - "m-20"
            val web = Web((500 downTo 1).map { row(it) })
            web.beforeMessage = { if (it == "m-499") throw problem }
            val failing = mutableSetOf("m-499")
            val found = mutableListOf<String>()
            var resume = 0L
            repeat(14) {
                now = 0
                val first = web.cursors.size
                // Every run has time for the newest page and one more. The third comes too late.
                web.beforePage = { if (web.cursors.size - first == 3) now = limit }
                val result = sync(web, known, resume = resume, failing = failing)
                found += ids(result)
                resume = result.resume
            }
            assertTrue("m-20" in found, "$problem")
        }
    }
}
