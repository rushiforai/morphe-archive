// SPDX-License-Identifier: AGPL-3.0-or-later

package app.bliola.extension.discord.chat

import app.bliola.extension.discord.phoenix.FakeDiscord
import app.bliola.extension.discord.phoenix.Node
import app.bliola.extension.discord.phoenix.ViewBatch
import app.bliola.extension.discord.phoenix.node
import app.bliola.extension.discord.phoenix.render
import app.bliola.extension.discord.settings.Applies
import app.bliola.extension.discord.settings.Switch
import app.bliola.extension.discord.settings.SwitchBoard
import app.reseam.discord.phoenix.WireValue
import app.reseam.discord.phoenix.host.Host
import app.reseam.discord.phoenix.host.Networking
import app.reseam.discord.phoenix.host.event.Http
import app.reseam.discord.phoenix.ui.ViewProps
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
import org.json.JSONArray
import org.json.JSONObject
import org.junit.BeforeClass

/**
 * Messages of user 3, and of user 2 whom the account blocked, in channel 9 of server 50. The session remembers messages
 * between tests, so each test numbers its messages from a [first] of its own.
 */
class MessageHistoryTest {
    private val first = nextFirst.also { nextFirst += 100 }

    @BeforeTest
    fun start() {
        board.set(deletes, true)
        board.set(edits, true)
        FakeDiscord.received("READY", """{"relationships":[{"id":"2","type":2}]}""")
    }

    @AfterTest
    fun stop() {
        listOf(deletes, edits, hide).forEach { board.set(it, false) }
        archive.clear()
    }

    private fun json(id: Int, author: String = "3", content: String = "m$id", extra: String = "") =
        """{"id":"${first + id}","channel_id":"9","author":{"id":"$author"},"content":"$content"$extra}"""

    /** Sends [data] as Discord's gateway does and returns what Phoenix gets, or null when it gets nothing. */
    private fun event(type: String, data: String): JSONObject? =
        FakeDiscord.deliver(FakeDiscord.gatewayFrame("""{"t":"$type","s":1,"op":0,"d":$data}"""))?.decodeToString()
            ?.let { JSONObject(it.substring(it.indexOf('{'))).getJSONObject("d") }

    private fun create(id: Int, author: String = "3", content: String = "m$id", extra: String = "") =
        event("MESSAGE_CREATE", json(id, author, content, extra))

    private fun update(id: Int, fields: String) = event("MESSAGE_UPDATE", """{"id":"${first + id}","channel_id":"9",$fields}""")

    private fun delete(id: Int) = event("MESSAGE_DELETE", """{"id":"${first + id}","channel_id":"9","guild_id":"50"}""")

    /** Creates and deletes the messages [ids]. */
    private fun deleted(vararg ids: Int) = ids.forEach {
        create(it)
        assertNull(delete(it))
    }

    /** What Phoenix gets when Discord answers its request for the messages [query] names with [body]. */
    private fun answered(query: String, body: String): String {
        lateinit var response: ByteArray
        val request = Networking.Request(7, "GET", "$API/channels/9/messages?$query", emptyList(), payload = byteArrayOf())
        Host.invoke(FakeDiscord.phoenixCall(Networking.Request, request) { response = it })
        Host.send(Http(id = 7, status = 200, payload = body.toByteArray()))
        FakeDiscord.deliver(response)
        return received!!.payload.decodeToString()
    }

    private fun messages(answer: String): List<JSONObject> = JSONArray(answer).let { page -> (0 until page.length()).map(page::getJSONObject) }

    private fun page(query: String, vararg server: Int) = messages(answered(query, server.joinToString(",", "[", "]") { json(it) }))

    private fun ids(query: String, vararg server: Int) = page(query, *server).numbers()

    private fun List<JSONObject>.numbers() = map { it.getString("id").toInt() - first }

    // The answer to a delete arrives after [meanwhile], which is what the gateway sends before it.
    private fun deleteHere(id: Int, meanwhile: () -> Unit = { }) {
        lateinit var response: ByteArray
        val request = Networking.Request(7, "DELETE", "$API/channels/9/messages/${first + id}", emptyList(), payload = byteArrayOf())
        assertNotNull(Host.invoke(FakeDiscord.phoenixCall(Networking.Request, request) { }))
        meanwhile()
        FakeDiscord.phoenixCall(Networking.Request, request) { response = it }
        Host.send(Http(id = 7, status = 204))
        FakeDiscord.deliver(response)
    }

    @Test
    fun `keeps a message someone else deletes and puts it back as it last was`() {
        create(5)
        update(5, """"content":"edited"""")
        assertNull(delete(5))
        val kept = page("limit=50", 6, 4)
        assertEquals(listOf(6, 5, 4), kept.numbers())
        assertEquals("edited", kept[1].getString("content"))
        assertEquals("3", kept[1].getJSONObject("author").getString("id"))
    }

    @Test
    fun `passes on the delete of a message it never saw`() {
        assertNotNull(delete(5))
        update(6, """"content":"partial"""")
        assertNotNull(delete(6))
    }

    @Test
    fun `takes only the messages it keeps out of a bulk delete`() {
        create(5)
        create(6)
        val passed = assertNotNull(event("MESSAGE_DELETE_BULK", """{"ids":["${first + 5}","${first + 7}"],"channel_id":"9"}""")).getJSONArray("ids")
        assertEquals(listOf("${first + 7}"), (0 until passed.length()).map(passed::getString))
        assertNull(event("MESSAGE_DELETE_BULK", """{"ids":["${first + 6}"],"channel_id":"9"}"""))
        assertEquals(listOf(6, 5), ids("limit=50"))
    }

    @Test
    fun `lets a message deleted here go, whichever of the answer and the gateway comes first`() {
        create(5)
        create(6)
        deleteHere(5) { assertNotNull(delete(5)) }
        deleteHere(6)
        assertNotNull(delete(6))
        assertEquals(emptyList(), ids("limit=50"))
    }

    @Test
    fun `deletes a kept message from Phoenix alone, as Discord no longer has it`() {
        deleted(5)
        val frames = mutableListOf<ByteArray>()
        val request = Networking.Request(7, "DELETE", "$API/channels/9/messages/${first + 5}", emptyList(), payload = byteArrayOf())
        assertNull(Host.invoke(FakeDiscord.phoenixCall(Networking.Request, request) { frames += it }))
        val gone = frames.map { it.decodeToString() }.single { "MESSAGE_DELETE" in it }
            .let { JSONObject(it.substring(it.indexOf('{'))).getJSONObject("d") }
        assertEquals(listOf("${first + 5}", "9", "50"), listOf("id", "channel_id", "guild_id").map(gone::getString))
        received = null
        frames.forEach(FakeDiscord::deliver)
        assertEquals(204, received?.status)
        assertEquals(emptyList(), ids("limit=50"))
    }

    // Draft preview shows a draft as an ephemeral message and deletes it itself.
    @Test
    fun `lets ephemeral messages go`() {
        create(5, extra = ""","flags":64""")
        assertNotNull(delete(5))
        assertEquals(emptyList(), ids("limit=50"))
    }

    @Test
    fun `keeps no message Hide blocked messages hides`() {
        board.set(hide, true)
        assertNull(create(5, author = "2"))
        assertNotNull(delete(5))
        assertEquals(emptyList(), ids("limit=50"))
    }

    @Test
    fun `leaves out a kept message whose author was blocked since`() {
        deleted(5)
        board.set(hide, true)
        assertEquals(listOf(5), ids("limit=50"))
        event("RELATIONSHIP_ADD", """{"id":"3","type":2}""")
        assertEquals("[]", answered("limit=50", "[]"))
    }

    // Message 1 belongs to the next page, as Discord's answer is full with the hidden message.
    @Test
    fun `puts nothing past the end of a page with messages Hide blocked messages hides`() {
        deleted(1)
        board.set(hide, true)
        val answer = messages(answered("limit=3", "[${json(8)},${json(6)},${json(5, author = "2")}]"))
        assertEquals(listOf(8, 6), answer.take(2).numbers())
        assertEquals(listOf("{}"), answer.drop(2).map { it.toString() })
    }

    @Test
    fun `keeps no message of a page that Hide blocked messages hides`() {
        board.set(hide, true)
        answered("limit=50", "[${json(6)},${json(5, author = "2")}]")
        assertNotNull(delete(5))
        assertNull(delete(6))
    }

    @Test
    fun `fills pages as if Discord still had the deleted messages`() {
        deleted(1, 2, 5, 9, 12)
        val server = listOf(3, 4, 6, 7, 8, 10, 11)
        val all = (1..12).toList()

        val older = generateSequence(ids("limit=3", *server.reversed().take(3).toIntArray())) { page ->
            ids("before=${first + page.last()}&limit=3", *server.filter { it < page.last() }.reversed().take(3).toIntArray())
        }.takeWhile { it.isNotEmpty() }.toList()
        assertEquals(all.reversed(), older.flatten())
        assertTrue(older.all { it.size <= 3 })

        val newer = generateSequence(ids("after=$first&limit=3", *server.take(3).reversed().toIntArray())) { page ->
            ids("after=${first + page.first()}&limit=3", *server.filter { it > page.first() }.take(3).reversed().toIntArray())
        }.takeWhile { it.isNotEmpty() }.toList()
        assertEquals(all, newer.flatMap { it.reversed() })
        assertTrue(newer.all { it.size <= 3 })
    }

    @Test
    fun `fills only the stretch around a message that Discord answered with`() {
        deleted(1, 5, 9)
        assertEquals(listOf(8, 6, 5, 4, 3), ids("around=${first + 6}&limit=4", 8, 6, 4, 3))
    }

    @Test
    fun `adds no message Discord still answers with, nor one of another channel`() {
        deleted(5)
        event("MESSAGE_CREATE", """{"id":"${first + 6}","channel_id":"8","author":{"id":"3"},"content":""}""")
        assertNull(event("MESSAGE_DELETE", """{"id":"${first + 6}","channel_id":"8"}"""))
        assertEquals(listOf(5, 4), ids("limit=50", 5, 4))
    }

    @Test
    fun `forgets everything at a logout, also with the switches off`() {
        deleted(5)
        board.set(deletes, false)
        board.set(edits, false)
        FakeDiscord.request("POST", "$API/auth/logout", "{}")
        assertFalse(archive.isKept("${first + 5}"))
    }

    private fun row(vararg body: Node) = node(
        "view", "accessibilityId" to wire("message-row"),
        children = listOf(node("view", "accessibilityId" to wire("jump-flash")), node("view", "role" to wire("body"), children = body.toList()))
    )

    private fun content(id: Int) = node("view", "accessibilityId" to wire("message.content:${first + id}"), children = listOf(node("text", "color" to wire(0xFF112233L))))

    private fun chat(vararg rows: Node) = ViewBatch.props(render(node("list", children = rows.toList()))).toSortedMap().values

    /** Whether the body of each of [rows] is drawn red. */
    private fun red(vararg rows: Node) = chat(*rows).filter { it["role"] == wire("body") }.map { it["background"] != null }

    @Test
    fun `marks the rows of kept messages, also those that show media alone`() {
        val media = { id: Int, name: String ->
            create(id, content = "", extra = ""","attachments":[{"id":"$id","url":"https://cdn.discordapp.com/attachments/9/${first + id}/$name.png?ex=1"}]""")
            row(node("image", "uri" to wire("https://media.discordapp.net/attachments/9/${first + id}/$name.webp?width=100")))
        }
        val (gone, left) = listOf(media(5, "cat"), media(6, "dog"))
        delete(5)
        deleted(7)
        create(8)
        assertEquals(listOf(true, false, true, false), red(gone, left, row(content(7)), row(content(8))))
    }

    @Test
    fun `marks no media that a message still there shows too`() {
        val sticker = ""","sticker_items":[{"id":"71"}]"""
        create(5, content = "", extra = sticker)
        create(6, content = "", extra = sticker)
        delete(5)
        assertEquals(listOf(false), red(row(node("image", "uri" to wire("https://media.discordapp.net/stickers/71.webp")))))
    }

    @Test
    fun `marks no reply to a kept message`() {
        deleted(5)
        val author = node("view", "accessibilityId" to wire("message.author:${first + 6}"))
        assertEquals(listOf(false), red(row(content(5), author, content(6))))
    }

    /** The text of each quote shown under message [id]. */
    private fun quotes(id: Int) = chat(row(content(id))).filter { it["paragraphs"] != null }
        .map { ViewProps.Span((it["spans"] as WireValue.Array).items.single() as WireValue.Record).text }

    @Test
    fun `shows the last three versions of an edited message, newest first`() {
        create(5, content = "a")
        assertEquals(emptyList(), quotes(5))
        listOf("b", "c", "d", "e").forEach { update(5, """"content":"$it"""") }
        assertEquals(listOf<String?>("d\nc\nb"), quotes(5))
    }

    @Test
    fun `quotes earlier versions in the color of Discord's timestamps`() {
        create(5, content = "a")
        update(5, """"content":"b"""")
        val timestamp = node("text", "accessibilityId" to wire("message.timestamp:${first + 5}"), "color" to wire(0xFF445566L))
        val quote = chat(row(timestamp, content(5))).single { it["paragraphs"] != null }
        assertEquals(0xFF445566L.toDouble(), ViewProps.Span((quote["spans"] as WireValue.Array).items.single() as WireValue.Record).color)
    }

    @Test
    fun `takes no update that leaves the text as it was for an edit`() {
        create(5, content = "a")
        update(5, """"content":"a","embeds":[]""")
        update(5, """"embeds":[]""")
        page("limit=50")
        assertEquals(emptyList(), quotes(5))
    }

    @Test
    fun `keeps no versions of a message Hide blocked messages hides`() {
        board.set(hide, true)
        listOf("a", "b").forEach { answered("limit=50", "[${json(6)},${json(5, author = "2", content = it)}]") }
        assertEquals(emptyList(), quotes(5))
    }

    @Test
    fun `keeps no versions of an ephemeral message`() {
        create(5, content = "a", extra = ""","flags":64""")
        update(5, """"content":"b","flags":64""")
        assertEquals(emptyList(), quotes(5))
    }

    companion object {
        private var nextFirst = 1_000
        private const val API = "https://discord.com/api/v9"
        private val board = SwitchBoard(read = { null }, write = { _, _ -> }, refresh = { })
        private val archive = MessageArchive(File.createTempFile("bliola", null).apply { delete(); deleteOnExit() })
        private lateinit var deletes: Switch
        private lateinit var edits: Switch
        private lateinit var hide: Switch
        private var received: Http? = null

        @BeforeClass
        @JvmStatic
        fun install() {
            FakeDiscord.install()
            // Registered first, so its messages are gone before history is filled.
            hide = board.add("hideBlockedMessages", "Chat", "Hide blocked messages", "", default = false, Applies.AT_ONCE)
                .also { hideBlockedMessages(it, emptySet()) { } }
            deletes = board.add("keepDeletedMessages", "Chat", "Keep deleted messages", "", default = false, Applies.AT_ONCE)
                .also { keepDeletedMessages(it, archive) }
            edits = board.add("localEditHistory", "Chat", "Local edit history", "", default = false, Applies.AT_ONCE)
                .also { localEditHistory(it, archive) }
            clearOnLogout(archive)
            Host.onEvent(Http) { received = it }
        }
    }
}
