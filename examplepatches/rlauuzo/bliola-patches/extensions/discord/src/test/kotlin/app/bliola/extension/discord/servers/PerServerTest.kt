// SPDX-License-Identifier: AGPL-3.0-or-later

package app.bliola.extension.discord.servers

import java.io.IOException
import java.util.concurrent.CompletableFuture
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertSame
import kotlin.test.assertTrue

class PerServerTest {
    private val fetched = mutableListOf<String>()

    /** Values whose fetches answer with [answers] in turn, a throw where an answer is null. */
    private fun fetching(vararg answers: CompletableFuture<String>?): PerServer<String> {
        val pending = ArrayDeque(answers.toList())
        return PerServer { server ->
            fetched += server
            pending.removeFirst() ?: throw IllegalStateException("Discord has sent no API request yet")
        }
    }

    private fun answer() = CompletableFuture.completedFuture("guild")

    @Test
    fun `fetches each server once`() {
        val guilds = fetching(answer(), answer())
        assertSame(guilds["1"], guilds["1"])
        guilds["2"]
        assertEquals(listOf("1", "2"), fetched)
    }

    @Test
    fun `fetches a server again after its fetch failed`() {
        val failing = CompletableFuture<String>()
        val guilds = fetching(failing, answer())
        guilds["1"]
        failing.completeExceptionally(IOException("500"))
        assertEquals("guild", guilds["1"].get())
        assertEquals(listOf("1", "1"), fetched)
    }

    // Rest throws, instead of failing its future, until Discord has sent a request of its own.
    @Test
    fun `gives a failed future when the fetch throws, and fetches again`() {
        val guilds = fetching(null, answer())
        assertTrue(guilds["1"].isCompletedExceptionally)
        assertEquals("guild", guilds["1"].get())
    }

    @Test
    fun `fetches every server again once cleared`() {
        val guilds = fetching(answer(), answer())
        guilds["1"]
        guilds.clear()
        guilds["1"]
        assertEquals(listOf("1", "1"), fetched)
    }
}
