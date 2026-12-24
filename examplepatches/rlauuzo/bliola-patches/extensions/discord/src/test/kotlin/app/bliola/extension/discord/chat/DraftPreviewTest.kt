// SPDX-License-Identifier: AGPL-3.0-or-later

package app.bliola.extension.discord.chat

import app.bliola.extension.discord.phoenix.FakeDiscord
import app.bliola.extension.discord.phoenix.chatBody
import app.bliola.extension.discord.phoenix.node
import app.bliola.extension.discord.phoenix.onShareThread
import app.bliola.extension.discord.phoenix.render
import app.bliola.extension.discord.settings.Applies
import app.bliola.extension.discord.settings.Switch
import app.bliola.extension.discord.settings.SwitchBoard
import app.reseam.discord.phoenix.Phoenix
import app.reseam.discord.phoenix.WireValue
import app.reseam.discord.phoenix.gateway.Gateway
import app.reseam.discord.phoenix.gateway.Ready
import app.reseam.discord.phoenix.host.Host
import app.reseam.discord.phoenix.host.Networking
import app.reseam.discord.phoenix.ui.Views
import app.reseam.discord.phoenix.ui.view
import app.reseam.discord.phoenix.wire
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNotNull
import kotlin.test.assertTrue
import org.json.JSONObject
import org.junit.BeforeClass

class DraftPreviewTest {
    /**
     * Signs in and opens a chat of [server], or of direct messages when it is null, with [draft] in the message box. The
     * chat shows [messages], and the channel list still shows a server's channel 8.
     */
    private fun openChat(draft: String, server: String? = null, messages: List<String> = listOf("50")) {
        FakeDiscord.received("READY", """{"user":{"id":"$USER","username":"me","discriminator":"0"}}""")
        val open = server?.let { "navigation.server:$it" } ?: "navigation.messages"
        val composer = node("input", "accessibilityId" to wire("composer"), "value" to wire(draft))
        val send = node("view", "accessibilityId" to wire("send"), "on" to WireValue.Array(listOf(wire("press"))))
        render(
            node(
                "view",
                children = listOf(open, "navigation.channel:8").map { node("view", "accessibilityId" to wire(it), "accessibilitySelected" to wire(true)) } +
                        chatBody(messages, node("view", children = listOf(composer, send)))
            )
        )
    }

    /** Long-presses Send. Returns whether Phoenix gets the event, and the gateway events it gets meanwhile. */
    private fun sendLongPress(): Pair<Boolean, List<JSONObject>> {
        lateinit var frame: ByteArray
        Views.connect { frame = it }
        Views.send(Views.all(view { accessibilityId("send") }).single(), "longPress", WireValue.Record())
        val queued = mutableListOf<ByteArray>()
        Phoenix.connect(enqueue = { queued += it }, call = { })
        return (Views.dispatch(frame) != null) to gatewayEvents(queued)
    }

    private fun longPressSend() = sendLongPress().second

    private fun sendEvents() = Views.all(view { accessibilityId("send") }).single().props["on"]

    /** Whether Phoenix's request of [url] is answered as an unknown message without reaching Discord. */
    private fun answeredLocally(method: String, url: String, body: String = ""): Boolean {
        val (forwarded, reply) = FakeDiscord.request(method, "$API$url", body)
        return !forwarded && reply?.status == 404
    }

    /** Sends a message to channel 5 as Phoenix does, and returns the gateway events Phoenix gets meanwhile. */
    private fun sendMessage(): List<JSONObject> {
        val queued = mutableListOf<ByteArray>()
        val request = Networking.Request(7, "POST", "$API/channels/5/messages", emptyList(), payload = """{"content":"sent"}""".toByteArray())
        assertNotNull(Host.invoke(FakeDiscord.phoenixCall(Networking.Request, request) { queued += it }))
        return gatewayEvents(queued)
    }

    private fun gatewayEvents(frames: List<ByteArray>) = frames.map { it.decodeToString() }.filter { "\"t\":" in it }
        .map { JSONObject(it.substring(it.indexOf('{'))) }

    private fun List<JSONObject>.of(type: String) = filter { it.optString("t") == type }.map { it.getJSONObject("d") }

    private fun withSwitch(test: () -> Unit) {
        board.set(previewSwitch, true)
        try {
            test()
        } finally {
            board.set(previewSwitch, false)
            sendMessage()
        }
    }

    @Test
    fun `shows the draft as a message only the user sees in the open channel`() = withSwitch {
        openChat("hello")
        val created = longPressSend().of("MESSAGE_CREATE").single()
        assertEquals("hello", created.getString("content"))
        assertEquals("5", created.getString("channel_id"))
        assertEquals(USER, created.getJSONObject("author").getString("id"))
        assertEquals(EPHEMERAL, created.getLong("flags") and EPHEMERAL)
    }

    @Test
    fun `asks Discord for long presses of Send`() = withSwitch {
        openChat("hello")
        assertEquals(WireValue.Array(listOf(wire("press"), wire("longPress"))), sendEvents())
    }

    @Test
    fun `puts the preview in the open server, as Discord's own messages there are`() = withSwitch {
        openChat("hello", server = "7")
        assertEquals("7", longPressSend().of("MESSAGE_CREATE").single().getString("guild_id"))
        assertEquals(listOf("7"), sendMessage().of("MESSAGE_DELETE").map { it.getString("guild_id") })
        openChat("hello")
        assertFalse(longPressSend().of("MESSAGE_CREATE").single().has("guild_id"))
    }

    @Test
    fun `keeps the preview when the share page sends a message and removes it when the chat does`() = withSwitch {
        openChat("hello")
        val preview = longPressSend().of("MESSAGE_CREATE").single().getString("id")
        assertEquals(emptyList(), onShareThread(::sendMessage).of("MESSAGE_DELETE"))
        assertEquals(listOf(preview), sendMessage().of("MESSAGE_DELETE").map { it.getString("id") })
    }

    @Test
    fun `keeps the user through a Ready without one`() = withSwitch {
        openChat("hello")
        FakeDiscord.received("READY", "{}")
        assertEquals(USER, longPressSend().of("MESSAGE_CREATE").single().getJSONObject("author").getString("id"))
    }

    @Test
    fun `shows the user as their last update left them`() = withSwitch {
        openChat("hello")
        FakeDiscord.received("USER_UPDATE", """{"id":"$USER","username":"renamed","discriminator":"0"}""")
        assertEquals("renamed", longPressSend().of("MESSAGE_CREATE").single().getJSONObject("author").getString("username"))
    }

    @Test
    fun `shows the user as Discord sent it when a later feature edits it in place`() = withSwitch {
        renameInReady = true
        try {
            openChat("hello")
        } finally {
            renameInReady = false
        }
        assertEquals("me", longPressSend().of("MESSAGE_CREATE").single().getJSONObject("author").getString("username"))
    }

    @Test
    fun `answers every request that names the preview without Discord`() = withSwitch {
        openChat("hello")
        val id = longPressSend().of("MESSAGE_CREATE").single().getString("id")
        assertTrue(answeredLocally("DELETE", "/channels/5/messages/$id"))
        assertTrue(answeredLocally("POST", "/channels/5/messages/$id/ack", "{}"))
        assertTrue(answeredLocally("POST", "/channels/5/messages", """{"content":"hi","message_reference":{"message_id":"$id"}}"""))
        assertTrue(FakeDiscord.request("GET", "$API/channels/5").forwarded)
    }

    @Test
    fun `removes the preview when another replaces it or a message is sent`() = withSwitch {
        openChat("hello")
        val first = longPressSend().of("MESSAGE_CREATE").single().getString("id")
        openChat("hello again")
        val events = longPressSend()
        assertEquals(listOf(first), events.of("MESSAGE_DELETE").map { it.getString("id") })
        val second = events.of("MESSAGE_CREATE").single().getString("id")

        assertEquals(listOf(second), sendMessage().of("MESSAGE_DELETE").map { it.getString("id") })
    }

    @Test
    fun `leaves the long press to Discord while the message box is empty`() = withSwitch {
        openChat("")
        val (delivered, events) = sendLongPress()
        assertTrue(delivered)
        assertTrue(events.isEmpty())
    }

    @Test
    fun `leaves the long press to Discord while the chat's channel is unknown`() = withSwitch {
        openChat("hello", messages = listOf("70"))
        val (delivered, events) = sendLongPress()
        assertTrue(delivered)
        assertTrue(events.isEmpty())
    }

    @Test
    fun `shows no preview when the chat's messages come from two channels`() = withSwitch {
        openChat("hello", messages = listOf("60", "50"))
        assertTrue(longPressSend().isEmpty())
    }

    @Test
    fun `leaves the long press to Discord while the switch is off`() {
        openChat("hello")
        val (delivered, events) = sendLongPress()
        assertTrue(delivered)
        assertTrue(events.isEmpty())
        assertEquals(WireValue.Array(listOf(wire("press"))), sendEvents())
    }

    companion object {
        private const val API = "https://discord.com/api/v9"
        private const val USER = "11"
        private const val EPHEMERAL = 1L shl 6
        private val board = SwitchBoard(read = { null }, write = { _, _ -> }, refresh = { })
        private lateinit var previewSwitch: Switch

        @Volatile
        private var renameInReady = false

        @BeforeClass
        @JvmStatic
        fun install() {
            FakeDiscord.install()
            previewSwitch = board.add("draftPreview", "Chat", "Draft preview", "", default = false, Applies.AT_ONCE)
                .also(::draftPreview)
            FakeDiscord.received("MESSAGE_CREATE", """{"id":"50","channel_id":"5"}""")
            FakeDiscord.received("MESSAGE_CREATE", """{"id":"60","channel_id":"6"}""")
            Gateway.edit(Ready) { if (renameInReady) it.json.optJSONObject("user")?.put("username", "renamed") }
        }
    }
}
