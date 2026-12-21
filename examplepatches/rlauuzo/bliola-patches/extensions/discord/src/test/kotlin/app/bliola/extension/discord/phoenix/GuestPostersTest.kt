// SPDX-License-Identifier: AGPL-3.0-or-later

package app.bliola.extension.discord.phoenix

import kotlin.test.Test
import kotlin.test.assertContentEquals
import kotlin.test.assertEquals
import kotlin.test.assertTrue

class GuestPostersTest {
    private class FakeHost {
        private val queue = ArrayDeque<() -> Unit>()
        val dispatched = mutableListOf<Pair<Long, ByteArray>>()
        val invoked = mutableListOf<ByteArray>()
        val rendered = mutableListOf<ByteArray>()

        val poster = GuestPoster(
            post = { queue += it },
            nativeDispatch = { handle, frame -> dispatched += handle to frame },
            invoke = { invoked += it },
            applyOps = { rendered += it }
        )

        fun drain() {
            while (queue.isNotEmpty()) queue.removeFirst()()
        }
    }

    private val posters = GuestPosters()

    @Test
    fun `drops queued tasks for an old host destroyed after a newer host starts`() {
        val oldHost = FakeHost()
        val newHost = FakeHost()
        posters.register(101L, oldHost.poster)
        posters.register(202L, newHost.poster)

        oldHost.poster.dispatch(byteArrayOf(1))
        oldHost.poster.call(byteArrayOf(2))
        oldHost.poster.render(byteArrayOf(3))
        newHost.poster.dispatch(byteArrayOf(4))

        posters.destroy(101L)
        oldHost.drain()
        newHost.drain()

        assertEquals(0L, oldHost.poster.handle)
        assertTrue(oldHost.dispatched.isEmpty())
        assertTrue(oldHost.invoked.isEmpty())
        assertTrue(oldHost.rendered.isEmpty())

        assertEquals(202L, newHost.poster.handle)
        assertEquals(1, newHost.dispatched.size)
        assertEquals(202L, newHost.dispatched.single().first)
        assertContentEquals(byteArrayOf(4), newHost.dispatched.single().second)
    }

    @Test
    fun `runs tasks queued during creation once the guest handle is registered`() {
        val host = FakeHost()
        host.poster.dispatch(byteArrayOf(7))
        posters.register(303L, host.poster)

        host.drain()

        assertEquals(1, host.dispatched.size)
        assertEquals(303L, host.dispatched.single().first)
        assertContentEquals(byteArrayOf(7), host.dispatched.single().second)
    }

    @Test
    fun `keeps queued tasks skipped when creation returns a zero handle`() {
        val host = FakeHost()
        host.poster.dispatch(byteArrayOf(8))
        posters.register(0L, host.poster)

        host.drain()

        assertEquals(0L, host.poster.handle)
        assertTrue(host.dispatched.isEmpty())
    }

    @Test
    fun `ignores destroying an unknown or already destroyed handle`() {
        val host = FakeHost()
        posters.register(404L, host.poster)

        posters.destroy(999L)
        assertEquals(404L, host.poster.handle)

        posters.destroy(404L)
        posters.destroy(404L)
        assertEquals(0L, host.poster.handle)
    }
}
