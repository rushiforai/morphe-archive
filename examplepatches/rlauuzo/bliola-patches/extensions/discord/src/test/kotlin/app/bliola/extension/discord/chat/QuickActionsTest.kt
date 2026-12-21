// SPDX-License-Identifier: AGPL-3.0-or-later

package app.bliola.extension.discord.chat

import app.bliola.extension.discord.phoenix.FakeDiscord
import app.bliola.extension.discord.phoenix.Node
import app.bliola.extension.discord.phoenix.SameFrame
import app.bliola.extension.discord.phoenix.ViewBatch
import app.bliola.extension.discord.phoenix.node
import app.bliola.extension.discord.phoenix.render
import app.bliola.extension.discord.settings.Applies
import app.bliola.extension.discord.settings.Switch
import app.bliola.extension.discord.settings.SwitchBoard
import app.reseam.discord.phoenix.WireValue
import app.reseam.discord.phoenix.ui.Views
import app.reseam.discord.phoenix.ui.on
import app.reseam.discord.phoenix.ui.record
import app.reseam.discord.phoenix.ui.view
import app.reseam.discord.phoenix.wire
import java.io.File
import kotlin.test.AfterTest
import kotlin.test.BeforeTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNotNull
import kotlin.test.assertNull
import kotlin.test.assertTrue
import org.json.JSONObject
import org.junit.BeforeClass

/** Messages of user 1, who is signed in, and of user 3, in channel 9. Each test numbers its messages from [first]. */
class QuickActionsTest {
    private val first = nextFirst.also { nextFirst += 100 }
    private val frames = mutableListOf<ByteArray>()

    @BeforeTest
    fun start() {
        // Discord's first API request gives the runtime the address and headers for its own.
        FakeDiscord.request("GET", "$API/users/@me")
        board.set(switch, true)
        FakeDiscord.received("READY", """{"user":{"id":"1"}}""")
        waiting.clear()
        Views.connect { frames += it }
        FakeDiscord.requests.clear()
    }

    @AfterTest
    fun stop() {
        // Ends a gesture the test left open.
        pass(1_000)
        pass(1_000)
        listOf(switch, keep).forEach { board.set(it, false) }
    }

    private fun create(id: Int, author: Int = 1, extra: String = ""","type":0""") =
        FakeDiscord.received("MESSAGE_CREATE", """{"id":"${first + id}","channel_id":"9","author":{"id":"$author"},"content":"m"$extra}""")

    private fun row(id: Int) = row(node("view", "accessibilityId" to wire("message.content:${first + id}")))

    private fun row(content: Node) = node("view", "accessibilityId" to wire("message-row"), children = listOf(content))

    /** Shows a chat of [rows]. Discord asks for double taps while its own Double tap to react is on. */
    private fun chat(vararg rows: Node, react: Boolean = true) {
        val events = listOfNotNull("rowPress", "rowLongPress", "rowDoubleTap".takeIf { react }).map(::wire)
        render(node("list", "on" to WireValue.Array(events), children = rows.toList()))
    }

    /** Sends [event] on the row at [index] as Discord does, and returns whether Phoenix gets it. */
    private fun send(event: String, index: Int): Boolean {
        Views.send(Views.all(view { kind("list") }).single(), event, record("index" to wire(index)))
        return SameFrame.dispatch(frames.removeLast()) != null
    }

    private fun press(index: Int = 0) = assertTrue(send("rowPress", index))

    /** Two taps. The second one's release arrives as a press after the double tap. */
    private fun doubleTap(index: Int = 0): Boolean {
        press(index)
        return send("rowDoubleTap", index).also { press(index) }
    }

    /** Lets [ms] pass, and runs each task when it is due. */
    private fun pass(ms: Long) {
        val end = now + ms
        while (true) {
            val next = waiting.filter { it.first <= end }.minByOrNull { it.first } ?: break
            waiting -= next
            now = next.first
            next.second()
        }
        now = end
    }

    private fun events(name: String) = frames.flatMap { ViewBatch.eventNodes(it, name) }

    private fun sheetsOpened() = events("rowLongPress").size

    /** Shows a message's sheet, and returns whether its Reply was pressed. */
    private fun replyPressed(): Boolean {
        val before = events("press").size
        render(node("view", "accessibilityId" to wire("message.actions.reply"), "on" to WireValue.Array(listOf(wire("press")))))
        return events("press").size > before
    }

    private fun deleted() = FakeDiscord.requests.map { "${it.method} ${it.url}" }

    private fun delete(id: Int) = "DELETE $API/channels/9/messages/${first + id}"

    @Test
    fun `replies to an own message after a double tap, once`() {
        create(1)
        chat(row(1))
        assertFalse(doubleTap())
        assertEquals(0, sheetsOpened())
        pass(700)
        assertEquals(1, sheetsOpened())
        assertTrue(replyPressed())
        assertFalse(replyPressed())
        assertEquals(emptyList(), deleted())
    }

    @Test
    fun `deletes exactly the tapped message on a third tap, and replies to none`() {
        create(1)
        create(2)
        chat(row(1), row(2))
        doubleTap(1)
        press(1)
        assertEquals(listOf(delete(2)), deleted())
        pass(700)
        assertEquals(0, sheetsOpened())
    }

    @Test
    fun `takes a third tap after the reply opened for a tap`() {
        create(1)
        chat(row(1))
        doubleTap()
        pass(700)
        press()
        press()
        assertEquals(emptyList(), deleted())
    }

    @Test
    fun `deletes nothing when the taps fall on two messages`() {
        create(1)
        create(2)
        chat(row(1), row(2))
        doubleTap(0)
        press(1)
        press(0)
        press(1)
        assertEquals(emptyList(), deleted())
    }

    // Rows keep their index while messages move through them.
    @Test
    fun `deletes nothing when another message takes the row between the taps`() {
        create(1)
        create(2)
        chat(row(1))
        doubleTap()
        chat(row(2))
        press()
        pass(700)
        assertEquals(emptyList(), deleted())
        assertEquals(0, sheetsOpened())
    }

    // Android makes a double tap of the third and fourth tap, and the row may hold the next message by then.
    @Test
    fun `ignores further taps on the message that takes a deleted one's place`() {
        create(1)
        create(2)
        chat(row(1))
        doubleTap()
        press()
        chat(row(2))
        assertFalse(send("rowDoubleTap", 0))
        repeat(3) { press() }
        assertEquals(listOf(delete(1)), deleted())
    }

    @Test
    fun `leaves Discord's double tap on messages of others and before the account is known`() {
        create(1, author = 3)
        chat(row(1))
        assertTrue(doubleTap())
        create(2)
        FakeDiscord.received("READY", "{}")
        chat(row(2))
        assertTrue(doubleTap())
        press()
        pass(700)
        assertEquals(0, sheetsOpened())
        assertEquals(emptyList(), deleted())
    }

    @Test
    fun `asks for double taps itself while Discord's setting is off, without reacting to others' messages`() {
        create(1, author = 3)
        create(2)
        chat(row(1), row(2), react = false)
        assertFalse(doubleTap(0))
        assertFalse(doubleTap(1))
        pass(700)
        assertEquals(1, sheetsOpened())
        val list = ViewBatch.props(render(node("list", "on" to WireValue.Array(listOf(wire("rowLongPress"))), children = listOf(row(1))))).getValue(1)
        assertTrue(wire("rowDoubleTap") in (list.getValue("on") as WireValue.Array).items)
    }

    @Test
    fun `does nothing on own messages that take no reply, as system and ephemeral ones`() {
        create(1, extra = ""","type":7""")
        create(2, extra = ""","type":0,"flags":64""")
        chat(row(1), row(2))
        for (index in 0..1) {
            assertFalse(doubleTap(index))
            press(index)
        }
        pass(700)
        assertEquals(0, sheetsOpened())
        assertEquals(emptyList(), deleted())
    }

    // A message not loaded yet may show the same sticker, so the row may be another message's.
    @Test
    fun `leaves a message known by its media alone to Discord`() {
        create(1, extra = ""","type":0,"sticker_items":[{"id":"${first}71"}]""")
        ChatRows.index(JSONObject("""{"id":"${first + 1}","sticker_items":[{"id":"${first}71"}]}"""))
        chat(row(node("image", "uri" to wire("https://media.discordapp.net/stickers/${first}71.webp"))))
        assertTrue(doubleTap())
        press()
        pass(700)
        assertEquals(emptyList(), deleted())
        assertEquals(0, sheetsOpened())
    }

    @Test
    fun `presses no Reply of a sheet opened long after its own never came`() {
        create(1)
        chat(row(1))
        doubleTap()
        pass(700)
        pass(1_000)
        assertFalse(replyPressed())
    }

    // The first reply's wait ends between the second one's long press and its sheet.
    @Test
    fun `replies to a second message while the first reply's wait still runs`() {
        create(1)
        create(2)
        chat(row(1), row(2))
        doubleTap(0)
        pass(700)
        assertTrue(replyPressed())
        chat(row(1), row(2))
        doubleTap(1)
        pass(700)
        assertEquals(2, sheetsOpened())
        pass(300)
        assertTrue(replyPressed())
    }

    @Test
    fun `leaves everything to Discord while the switch is off`() {
        create(1)
        board.set(switch, false)
        chat(row(1))
        assertTrue(doubleTap())
        press()
        pass(700)
        assertEquals(0, sheetsOpened())
        assertEquals(emptyList(), deleted())
    }

    @Test
    fun `lets Keep deleted messages take a delete for the phone's own`() {
        board.set(keep, true)
        create(1)
        create(2)
        chat(row(1), row(2))
        doubleTap(0)
        press(0)
        assertNotNull(gatewayDelete(1))

        pass(700)
        assertNull(gatewayDelete(2))
        assertTrue(archive.isKept("${first + 2}"))
        // Discord has no message 2 left to delete, so it goes from the chat alone.
        doubleTap(1)
        press(1)
        assertFalse(archive.isKept("${first + 2}"))
        assertEquals(listOf(delete(1)), deleted())
    }

    /** What Phoenix gets of Discord's delete of message [id]. */
    private fun gatewayDelete(id: Int): ByteArray? =
        FakeDiscord.deliver(FakeDiscord.gatewayFrame("""{"t":"MESSAGE_DELETE","s":1,"op":0,"d":{"id":"${first + id}","channel_id":"9"}}"""))

    companion object {
        private var nextFirst = 900_000
        private const val API = "https://discord.com/api/v9"
        private var now = 0L
        private val waiting = mutableListOf<Pair<Long, () -> Unit>>()
        private val board = SwitchBoard(read = { null }, write = { _, _ -> }, refresh = { })
        private val archive = MessageArchive(File.createTempFile("bliola", null).apply { delete(); deleteOnExit() })
        private lateinit var switch: Switch
        private lateinit var keep: Switch

        @BeforeClass
        @JvmStatic
        fun install() {
            FakeDiscord.install()
            keep = board.add("keepDeletedMessages", "Test", "Keep deleted messages", "", default = false, Applies.AT_ONCE)
                .also { keepDeletedMessages(it, archive) }
            switch = board.add("quickReplyAndDelete", "Test", "Quick reply and delete", "", default = false, Applies.AT_ONCE)
                .also { quickReplyAndDelete(it) { delayMs, task -> waiting += (now + delayMs) to task } }
        }
    }
}
