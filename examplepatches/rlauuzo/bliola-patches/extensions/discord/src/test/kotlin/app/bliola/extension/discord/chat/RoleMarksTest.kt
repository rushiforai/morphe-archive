// SPDX-License-Identifier: AGPL-3.0-or-later

package app.bliola.extension.discord.chat

import app.bliola.extension.discord.phoenix.FakeDiscord
import app.bliola.extension.discord.phoenix.OwnCalls
import app.bliola.extension.discord.phoenix.ViewBatch
import app.bliola.extension.discord.phoenix.node
import app.bliola.extension.discord.phoenix.render
import app.bliola.extension.discord.settings.Applies
import app.bliola.extension.discord.settings.Switch
import app.bliola.extension.discord.settings.SwitchBoard
import app.reseam.discord.phoenix.Phoenix
import app.reseam.discord.phoenix.WireValue
import app.reseam.discord.phoenix.host.Host
import app.reseam.discord.phoenix.host.Networking
import app.reseam.discord.phoenix.host.event.Http
import app.reseam.discord.phoenix.opaque
import app.reseam.discord.phoenix.ui.ViewProps
import app.reseam.discord.phoenix.ui.Views
import app.reseam.discord.phoenix.wire
import kotlin.test.AfterTest
import kotlin.test.BeforeTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue
import org.junit.BeforeClass

// Colored names and Moderator badges in a rendered chat of server 50, whose role 1 is blue, 3 green and 5 an
// administrator.
class RoleMarksTest {
    private val requests = mutableListOf<Networking.Request>()
    private val queued = ArrayDeque<ByteArray>()

    @BeforeTest
    fun start() {
        board.set(colored, true)
        board.set(badges, true)
        // Rest sends nothing before Discord's own first request.
        FakeDiscord.request("GET", "$API/users/@me")
        FakeDiscord.received("READY", "{}")
    }

    @AfterTest
    fun stop() {
        board.set(colored, false)
        board.set(badges, false)
    }

    /** Sends message 60 of user 7, an administrator, which mentions user 8, Ocho in the server, with role 1. */
    private fun message() {
        FakeDiscord.received(
            "MESSAGE_CREATE",
            """{"id":"60","channel_id":"9","guild_id":"$SERVER","author":{"id":"7"},"member":{"roles":["5"]},
            "mentions":[{"id":"8","username":"eight","member":{"roles":["1"],"nick":"Ocho"}}]}"""
        )
    }

    /**
     * Renders the open server's chat with message 60, whose text shows [texts] as its spans, collects the requests
     * sent meanwhile, and returns the props of each view Discord gets back, by node.
     */
    private fun renderChat(vararg texts: String): Map<Int, Map<String, WireValue>> {
        Phoenix.connect(enqueue = { queued += it }, call = { requests += OwnCalls.request(it) })
        val spans = WireValue.Array(texts.map { text -> ViewProps.Span().also { it.text = text }.record })
        val author = node("view", "accessibilityId" to wire("message.author:60"), children = listOf(node("text", "text" to wire("Seven"))))
        val header = node("view", children = listOf(author))
        val timestamp = node("text", "accessibilityId" to wire("message.timestamp:60"), "text" to wire("1:05 PM"))
        val content = node("view", "accessibilityId" to wire("message.content:60"), children = listOf(node("text", "spans" to spans)))
        val row = node("view", "accessibilityId" to wire("message-row"), children = listOf(node("view", children = listOf(header, timestamp)), content))
        val server = node("view", "accessibilityId" to wire("navigation.server:$SERVER"), "accessibilitySelected" to wire(true))
        return ViewBatch.props(render(node("view", children = listOf(server, row))))
    }

    /** Answers every request for the server sent so far with its roles, as Discord gets the answers. */
    private fun answer() {
        requests.forEach { request ->
            Host.send(Http(id = request.id, status = 200, payload = GUILD.toByteArray()))
        }
        requests.clear()
        while (queued.isNotEmpty()) FakeDiscord.deliver(queued.removeFirst())
    }

    /** Renders a batch that changes no view, as Discord does after [Views.refresh], and returns what Discord gets back. */
    private fun renderNothing(): Map<Int, Map<String, WireValue>> {
        val batch = ViewBatch().bytes()
        return ViewBatch.props(Views.render(batch, batch.size))
    }

    private fun Map<Int, Map<String, WireValue>>.withProp(name: String, value: (WireValue) -> Boolean = { true }) =
        values.filter { props -> props[name]?.let(value) == true }

    // The colors of the message text's spans.
    private fun Map<Int, Map<String, WireValue>>.spanColors() =
        (withProp("spans").single()["spans"] as WireValue.Array).items.map { ViewProps.Span(it as WireValue.Record).color }

    private fun Map<Int, Map<String, WireValue>>.badges() = withProp("text") { it in StaffTag.entries.map { tag -> wire(tag.name) } }

    @Test
    fun `colors a mention by the role of the member it names, and no plain text with the same name`() {
        message()
        renderChat("hi ", "@\u2068Ocho\u2069", " and ", "Ocho")
        answer()
        val chat = renderChat("hi ", "@\u2068Ocho\u2069", " and ", "Ocho")
        assertEquals(listOf(null, opaque(255).toDouble(), null, null), chat.spanColors())
    }

    @Test
    fun `colors a mention again when the member's roles change`() {
        message()
        renderChat("@Ocho")
        answer()
        renderChat("@Ocho")
        FakeDiscord.received("GUILD_MEMBER_UPDATE", """{"guild_id":"$SERVER","user":{"id":"8"},"roles":["3"]}""")
        assertEquals(listOf(opaque(65280).toDouble()), renderNothing().spanColors())
    }

    @Test
    fun `marks an administrator with a badge that is no second timestamp`() {
        message()
        renderChat()
        answer()
        val chat = renderChat()
        assertEquals(1, chat.badges().size)
        assertEquals(listOf(wire(StaffTag.ADMIN.name)), chat.badges().map { it["text"] })
        assertEquals(1, chat.withProp("accessibilityId") { it == wire("message.timestamp:60") }.size)
    }

    @Test
    fun `drops the roles of a server fetched for the session before`() {
        message()
        renderChat()
        val asked = requests.toList()
        requests.clear()
        FakeDiscord.received("READY", "{}")
        message()
        Phoenix.connect(enqueue = { queued += it }, call = { requests += OwnCalls.request(it) })
        requests += asked
        answer()
        assertTrue(renderChat().badges().isEmpty())
        assertEquals(listOf("/guilds/$SERVER"), requests.map { it.url.substringAfter("/v9").substringBefore("?") })
    }

    @Test
    fun `marks nothing while both switches are off`() {
        message()
        renderChat("@Ocho")
        answer()
        stop()
        val chat = renderChat("@Ocho")
        assertTrue(chat.badges().isEmpty())
        assertEquals(listOf(null), chat.spanColors())
    }

    companion object {
        private const val API = "https://discord.com/api/v9"
        private const val SERVER = "50"
        private const val GUILD = """{"id":"50","owner_id":"99","roles":[{"id":"50","permissions":"0"},
            {"id":"1","color":255,"position":1,"permissions":"0"},{"id":"3","color":65280,"position":2,"permissions":"0"},
            {"id":"5","position":3,"permissions":"8"}]}"""
        private val board = SwitchBoard(read = { null }, write = { _, _ -> }, refresh = { })
        private lateinit var colored: Switch
        private lateinit var badges: Switch

        @JvmStatic
        @BeforeClass
        fun install() {
            FakeDiscord.install()
            colored = board.add("coloredNames", "Chat", "Colored names", "", default = false, Applies.AT_ONCE).also(::coloredNames)
            badges = board.add("moderatorBadges", "Chat", "Moderator badges", "", default = false, Applies.AT_ONCE).also(::moderatorBadges)
        }
    }
}
