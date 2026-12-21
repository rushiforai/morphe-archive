// SPDX-License-Identifier: AGPL-3.0-or-later

package app.bliola.extension.discord.chat

import java.io.File
import java.nio.file.Files
import kotlin.test.AfterTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertTrue
import org.json.JSONObject

class MessageArchiveTest {
    private val folder = Files.createTempDirectory("bliola").toFile()
    private val file = File(folder, "bliola/history.json")

    @AfterTest
    fun deleteFolder() {
        folder.deleteRecursively()
    }

    private fun open() = MessageArchive(file, saveDelayMs = 0)

    private fun message(id: Int, channel: String = "9") = JSONObject("""{"id":"$id","channel_id":"$channel","content":"m$id"}""")

    // The archive writes on its own thread, so a restart is tried until it finds what was saved.
    private fun assertAfterRestart(check: (MessageArchive) -> Boolean) {
        val deadline = System.nanoTime() + 10_000_000_000L
        while (!check(open())) {
            assertTrue(System.nanoTime() < deadline, "not saved")
            Thread.sleep(10)
        }
    }

    @Test
    fun `keeps messages and earlier versions through a restart, also when it saves again`() {
        val archive = open()
        archive.keep(message(1))
        archive.addEdit("2", "before")
        assertAfterRestart { it.isKept("1") && it.edits("2") == listOf("before") }
        archive.keep(message(3, channel = "8"))
        assertAfterRestart { again -> again.isKept("3") && again.kept("9").map { it.getString("content") } == listOf("m1") }
    }

    @Test
    fun `starts empty from a damaged file and saves over it`() {
        file.parentFile.mkdirs()
        listOf("", """{"kept":[{"id":"1"""", """{"kept":[{}],"edits":{}}""").forEach { damaged ->
            file.writeText(damaged)
            val archive = open()
            assertFalse(archive.isKept("1"))
            archive.keep(message(2))
            assertAfterRestart { it.isKept("2") }
        }
    }

    @Test
    fun `holds the latest thousand messages and three versions of each`() {
        val archive = open()
        (1..1001).forEach { archive.keep(message(it)) }
        (1..4).forEach { archive.addEdit("1", "v$it") }
        assertFalse(archive.isKept("1"))
        assertEquals(1000, archive.kept("9").size)
        assertEquals(listOf("v2", "v3", "v4"), archive.edits("1"))
    }

    @Test
    fun `hands out copies, as Phoenix's answers are edited in place`() {
        val archive = open()
        val message = message(1)
        archive.keep(message)
        message.put("content", "changed")
        archive.kept("9").single().put("content", "changed")
        assertEquals("m1", archive.kept("9").single().getString("content"))
    }

    @Test
    fun `forgets everything at once, also after a restart`() {
        val archive = open()
        archive.keep(message(1))
        archive.addEdit("1", "before")
        assertAfterRestart { it.isKept("1") }
        archive.clear()
        assertFalse(archive.isKept("1"))
        assertEquals(emptyList(), archive.edits("1"))
        assertAfterRestart { !it.isKept("1") }
    }
}
