// SPDX-License-Identifier: AGPL-3.0-or-later

package app.bliola.extension.discord.phoenix

import app.reseam.discord.phoenix.WireValue
import app.reseam.discord.phoenix.host.Host
import app.reseam.discord.phoenix.host.MediaTranscoder
import app.reseam.discord.phoenix.ui.Views
import app.reseam.discord.phoenix.ui.accessibilityId
import app.reseam.discord.phoenix.ui.view
import app.reseam.discord.phoenix.wire
import com.discord.nativeapp.leyline.bridge.WasmRuntime
import kotlin.concurrent.thread
import kotlin.test.Test
import kotlin.test.assertContentEquals
import kotlin.test.assertEquals
import kotlin.test.assertSame
import kotlin.test.assertTrue

class GuestPostersTest {
    private class OpsBridge : WasmRuntime.Bridge {
        var ops: ByteArray? = null

        override fun invoke(frame: ByteArray): ByteArray? = null

        override fun applyOps(ops: ByteArray, length: Int) {
            this.ops = ops
        }

        override fun log(level: Int, message: String) {}

        override fun turnFailed() {}
    }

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

        /** How many frames and calls reached this host's guest since the last time. */
        fun reached(): Pair<Int, Int> {
            drain()
            return (dispatched.size to invoked.size).also {
                dispatched.clear()
                invoked.clear()
            }
        }
    }

    private val posters = GuestPosters()

    private fun draw(id: String) = ViewBatch().create(1, "view", mapOf("accessibilityId" to wire(id), "on" to WireValue.Array(listOf(wire("press"))))).bytes()

    private fun shown() = Views.all(view { }).map { it.accessibilityId }

    /** Has a feature's timer, which runs on no guest's thread, press the views it sees and make a call. */
    private fun act() = thread {
        Views.all(view { }).forEach { Views.send(it, "press", WireValue.Null) }
        Host.call(MediaTranscoder.TempFiles, MediaTranscoder.TempFiles())
    }.join()

    @Test
    fun `keeps the chats' views, events and calls while the share page opens and closes beside them`() {
        val chats = FakeHost()
        val share = FakeHost()
        FakeDiscord.install()
        posters.connect()
        posters.start(chats.poster)
        posters.register(1L, chats.poster)
        draw("composer").let { Views.render(it, it.size) }

        // Both guests number their views from 1.
        val drawn = draw("share")
        val discord = OpsBridge()
        onShareThread {
            posters.start(share.poster)
            posters.register(2L, share.poster)
            EditedBridge(discord).applyOps(drawn, drawn.size)
            Host.call(MediaTranscoder.TempFiles, MediaTranscoder.TempFiles())
        }
        assertSame(drawn, discord.ops)
        assertEquals(0 to 1, share.reached())
        assertEquals(0 to 0, chats.reached())

        posters.destroy(2L)
        assertEquals(listOf<String?>("composer"), shown())
        act()
        assertEquals(1 to 1, chats.reached())
    }

    @Test
    fun `follows the chats to the guest Discord starts anew`() {
        val old = FakeHost()
        val new = FakeHost()
        FakeDiscord.install()
        posters.connect()
        posters.start(old.poster)
        posters.register(1L, old.poster)
        draw("old").let { Views.render(it, it.size) }

        posters.start(new.poster)
        posters.register(2L, new.poster)
        assertEquals(emptyList(), shown())
        draw("new").let { Views.render(it, it.size) }
        act()
        assertEquals(1 to 1, new.reached())
        assertEquals(0 to 0, old.reached())
    }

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
