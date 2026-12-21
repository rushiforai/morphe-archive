// SPDX-License-Identifier: AGPL-3.0-or-later

package app.bliola.extension.discord.chat

import app.bliola.extension.discord.phoenix.FakeDiscord
import app.bliola.extension.discord.phoenix.Node
import app.bliola.extension.discord.phoenix.node
import app.bliola.extension.discord.phoenix.render
import app.bliola.extension.discord.settings.Applies
import app.bliola.extension.discord.settings.Switch
import app.bliola.extension.discord.settings.SwitchBoard
import app.reseam.discord.phoenix.WireValue
import app.reseam.discord.phoenix.ui.View
import app.reseam.discord.phoenix.ui.ViewProps
import app.reseam.discord.phoenix.ui.Views
import app.reseam.discord.phoenix.ui.accessibilityId
import app.reseam.discord.phoenix.ui.record
import app.reseam.discord.phoenix.ui.role
import app.reseam.discord.phoenix.ui.text
import app.reseam.discord.phoenix.ui.view
import app.reseam.discord.phoenix.wire
import java.io.File
import java.io.IOException
import java.util.Locale
import java.util.concurrent.CopyOnWriteArrayList
import kotlin.test.AfterTest
import kotlin.test.BeforeTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull
import org.json.JSONObject
import org.junit.BeforeClass

/**
 * Messages in channels 8 and 9 for account 1, translated by a Google that puts Dutch texts in brackets. The session
 * remembers messages between tests, so each test numbers its messages from a [first] of its own.
 */
class TranslateTest {
    private val first = nextFirst.also { nextFirst += 100 }
    private val locale = Locale.getDefault()

    @BeforeTest
    fun start() {
        Locale.setDefault(Locale.US)
        board.set(switch, true)
        signIn("1")
        sent.clear()
    }

    @AfterTest
    fun stop() {
        FakeDiscord.request("POST", "https://discord.com/api/v9/auth/logout", "{}")
        listOf(switch, edits).forEach { board.set(it, false) }
        failing = false
        Locale.setDefault(locale)
    }

    private fun signIn(user: String) = FakeDiscord.received("READY", """{"user":{"id":"$user"}}""")

    private fun create(id: Int, content: String = "hallo ${first + id}", channel: Int = 9, extra: String = "") = FakeDiscord.received(
        "MESSAGE_CREATE", """{"id":"${first + id}","channel_id":"$channel","author":{"id":"3"},"content":"$content"$extra}"""
    )

    private fun events(vararg names: String) = "on" to WireValue.Array(names.map { wire(it) })

    private fun row(vararg children: Node) = node("view", "accessibilityId" to wire("message-row"), children = children.toList())

    private fun textRow(id: Int) = row(
        node("view", "accessibilityId" to wire("message.content:${first + id}"), children = listOf(node("text", "color" to wire(0xFF112233L))))
    )

    private fun list(vararg rows: Node) = node("list", events("rowLongPress"), children = rows.toList())

    private fun action(id: String, vararg props: Pair<String, WireValue>) = node(
        "view", "accessibilityId" to wire("message.actions.$id"), "role" to wire("button"), *props,
        children = listOf(node("image", "uri" to wire("res://$id")), node("text", "text" to wire(id)))
    )

    /** The message menu of [actions], whose group has a view between its rows. */
    private fun sheet(vararg actions: Node) = node("sheet", events("dismiss"), children = listOf(
        node("view", children = listOf(node("view", "radius" to wire(12.0), children = actions.flatMap { listOf(node("view"), it) }.drop(1))))
    ))

    private val menu = sheet(action("copy_text"), action("copy_link"))

    /** Sends [event] to [target] as Discord does. */
    private fun send(target: View, event: String, value: WireValue = WireValue.Record()) {
        lateinit var frame: ByteArray
        Views.connect { frame = it }
        Views.send(target, event, value)
        Views.connect { }
        Views.dispatch(frame)
    }

    private fun longPressRow(list: Node, index: Int = 0) {
        render(list)
        send(Views.all(view { kind("list") }).single(), "rowLongPress", record("index" to wire(index)))
    }

    /** The rows Phoenix adds to [menu], a separator as null. */
    private fun added(menu: Node = this.menu): List<View?> {
        render(menu)
        val groups = Views.all(view { kind("sheet") }).single().children.single().children
        return groups.drop(1).singleOrNull()?.children.orEmpty().map { row -> row.takeIf { it.role == "button" } }
    }

    private fun labels() = added().filterNotNull().map { it.find(TEXT)?.text }

    /** Long-presses message [id] and presses the row [label] of its menu. */
    private fun choose(id: Int, label: String) {
        longPressRow(list(textRow(id)))
        val index = labels().indexOf(label)
        send(added().filterNotNull()[index], "press")
    }

    /** What Phoenix shows under Discord's own text of each of the messages [ids]. */
    private fun shown(vararg ids: Int): List<List<String>> {
        render(list(*ids.map(::textRow).toTypedArray()))
        return Views.all(view { kind("list") }).single().children.map { row ->
            row.children.single().children.drop(1).map { text ->
                (text.props["spans"] as WireValue.Array).items.joinToString("") { ViewProps.Span(it as WireValue.Record).text.orEmpty() }
            }
        }
    }

    private fun translated(id: Int) = "Translated from Dutch\n[hallo ${first + id}]"

    /** Draws the messages [ids] until Phoenix shows [expected], as Phoenix draws them again once an answer is in. */
    private fun awaitShown(vararg ids: Int, expected: List<List<String>>) {
        val until = System.nanoTime() + 5_000_000_000L
        while (shown(*ids) != expected && System.nanoTime() < until) Thread.sleep(5)
        assertEquals(expected, shown(*ids))
    }

    @Test
    fun `translates the message whose menu is open, and hides the translation again`() {
        create(1)
        create(2)
        longPressRow(list(textRow(1), textRow(2)), index = 1)
        assertEquals(listOf("Translate message", "Translate chat"), labels())
        send(added().first()!!, "press")
        awaitShown(1, 2, expected = listOf(emptyList(), listOf(translated(2))))
        choose(2, "Hide translation")
        assertEquals(listOf(emptyList(), emptyList()), shown(1, 2))
        assertEquals(listOf(listOf("hallo ${first + 2}")), sent)
    }

    @Test
    fun `translates every message drawn of a chat in one request, until it is turned off`() {
        create(1)
        create(2)
        create(3, channel = 8)
        choose(1, "Translate chat")
        assertEquals(setOf("1/9"), kept)
        awaitShown(1, 2, 3, expected = listOf(listOf(translated(1)), listOf(translated(2)), emptyList()))
        assertEquals(listOf(listOf("hallo ${first + 1}", "hallo ${first + 2}")), sent)
        choose(2, "Stop translating chat")
        assertEquals(listOf(emptyList(), emptyList()), shown(1, 2))
        assertEquals(emptySet(), kept)
    }

    @Test
    fun `sends nothing of a translated chat that is in the phone's language or shown to you alone`() {
        create(1)
        create(2, content = "hello")
        create(3, content = "klad", extra = ""","flags":64""")
        choose(1, "Translate chat")
        awaitShown(1, 2, 3, expected = listOf(listOf(translated(1)), emptyList(), emptyList()))
        assertEquals(listOf("hallo ${first + 1}"), sent.flatten())
    }

    @Test
    fun `tells when a message you ask for needs no translation`() {
        create(1, content = "hello")
        choose(1, "Translate message")
        awaitShown(1, expected = listOf(listOf("Nothing to translate")))
        assertEquals(emptyList(), sent)
    }

    @Test
    fun `translates an edited message anew, beside its edit history`() {
        board.set(edits, true)
        create(1)
        choose(1, "Translate message")
        awaitShown(1, expected = listOf(listOf(translated(1))))
        FakeDiscord.received("MESSAGE_UPDATE", """{"id":"${first + 1}","channel_id":"9","content":"dag ${first + 1}"}""")
        // An update without text, such as one that adds an embed, changes nothing.
        FakeDiscord.received("MESSAGE_UPDATE", """{"id":"${first + 1}","channel_id":"9","embeds":[]}""")
        awaitShown(1, expected = listOf(listOf("hallo ${first + 1}", "Translated from Dutch\n[dag ${first + 1}]")))
    }

    @Test
    fun `asks nothing for a while after a failure, then asks again`() {
        failing = true
        create(1)
        create(2)
        choose(1, "Translate chat")
        val failed = listOf("Couldn't translate, trying again soon")
        awaitShown(1, expected = listOf(failed))
        repeat(5) { assertEquals(listOf(failed, failed), shown(1, 2)) }
        Thread.sleep(PAUSE_MS / 4)
        assertEquals(1, sent.size)
        failing = false
        awaitShown(1, 2, expected = listOf(listOf(translated(1)), listOf(translated(2))))
        assertEquals(2, sent.size)
    }

    @Test
    fun `sends nothing and adds no rows while the switch is off`() {
        create(1)
        choose(1, "Translate chat")
        board.set(switch, false)
        assertEquals(listOf(emptyList()), shown(1))
        longPressRow(list(textRow(1)))
        assertEquals(emptyList(), labels())
        Thread.sleep(50)
        assertEquals(emptyList(), sent)
    }

    @Test
    fun `forgets the chats at a logout, also with the switch off, and translates none for another account`() {
        create(1)
        choose(1, "Translate chat")
        awaitShown(1, expected = listOf(listOf(translated(1))))
        signIn("2")
        assertEquals(listOf(emptyList()), shown(1))
        signIn("1")
        assertEquals(listOf(listOf(translated(1))), shown(1))
        board.set(switch, false)
        FakeDiscord.request("POST", "https://discord.com/api/v9/auth/logout", "{}")
        assertEquals(emptySet(), kept)
        board.set(switch, true)
        assertEquals(listOf(emptyList()), shown(1))
    }

    private fun attachment(id: Int) = create(
        id, content = "", extra = ""","attachments":[{"id":"$id","url":"https://cdn.discordapp.com/attachments/9/${first + id}/cat.png"}]"""
    ).let { row(avatar(id), node("image", "uri" to wire("https://media.discordapp.net/attachments/9/${first + id}/cat.webp"), events("longPress"))) }

    private fun avatar(id: Int) = node("view", "accessibilityId" to wire("message.avatar:${first + id}"))

    // Hide message menu items leaves Copy Message Link in the menu, hidden, and media alone has no Copy Text.
    @Test
    fun `offers the chat alone for media, also with the rows it copies hidden`() {
        longPressRow(list(attachment(1)))
        val rows = added(sheet(action("copy_link", "hidden" to wire(true))))
        assertEquals(listOf("bliola.translate-chat"), rows.map { it?.accessibilityId })
        assertEquals(wire(false), rows.single()?.props?.get("hidden"))
    }

    @Test
    fun `takes a long press on media inside a row for its message`() {
        create(1)
        render(list(textRow(1), attachment(2)))
        send(Views.all(view { kind("image") }).single(), "longPress")
        assertEquals(listOf("Translate chat"), labels())
    }

    // The same sticker may be a message's in another chat, which would then be the one translated.
    @Test
    fun `adds no rows for a message known by its media alone`() {
        create(1, content = "", channel = 8, extra = ""","sticker_items":[{"id":"${first}71"}]""")
        ChatRows.index(JSONObject("""{"id":"${first + 1}","sticker_items":[{"id":"${first}71"}]}"""))
        longPressRow(list(row(node("image", "uri" to wire("https://media.discordapp.net/stickers/${first}71.webp"), events("longPress")))))
        assertEquals(emptyList(), labels())
        send(Views.all(view { kind("image") }).first(), "longPress")
        assertEquals(emptyList(), labels())
    }

    @Test
    fun `adds no rows to a menu it did not see a message open`() {
        create(1)
        longPressRow(list(textRow(1)))
        assertEquals(2, labels().size)
        val other = node("view", children = listOf(node("view"), menu))
        render(other)
        assertEquals(emptyList(), Views.all(view { accessibilityIdStartingWith("bliola.translate") }))
        longPressRow(list(textRow(1)))
        longPressRow(list(node("view", "accessibilityId" to wire("navigation.channel:9"))))
        assertEquals(emptyList(), labels())
    }

    @Test
    fun `adds no empty group for a message shown to you alone`() {
        create(1, extra = ""","flags":64""")
        longPressRow(list(textRow(1)))
        render(menu)
        assertEquals(1, Views.all(view { kind("sheet") }).single().children.single().children.size)
    }

    @Test
    fun `offers no chat before Discord tells whose it is`() {
        create(1)
        FakeDiscord.received("READY", "{}")
        longPressRow(list(textRow(1)))
        assertEquals(listOf("Translate message"), labels())
    }

    @Test
    fun `draws again for a message whose text changed, not for one that Discord sends again`() {
        create(1)
        var draws = 0
        Views.connectRenderer { draws++ }
        create(1)
        assertEquals(0, draws)
        create(1, content = "dag")
        assertEquals(1, draws)
        Views.connectRenderer { }
    }

    @Test
    fun `styles its rows as a group of their own`() {
        create(1)
        longPressRow(list(textRow(1)))
        val corners = arrayOf("radiusTopLeft" to wire(12.0), "radiusTopRight" to wire(12.0))
        val rows = added(sheet(action("reply", *corners), action("copy_text"), action("copy_link", "radiusBottomLeft" to wire(12.0))))
        assertEquals(listOf("bliola.translate-message", null, "bliola.translate-chat"), rows.map { it?.accessibilityId })
        val (message, chat) = rows.filterNotNull()
        assertEquals(listOf(wire(12.0), wire(0.0)), listOf("radiusTopLeft", "radiusBottomLeft").map { message.props[it] })
        assertEquals(listOf(wire(0.0), wire(12.0)), listOf("radiusTopLeft", "radiusBottomLeft").map { chat.props[it] })
    }

    @Test
    fun `sends no markup, mentions, links or spoilers`() {
        assertEquals(
            "Kijk hier eens naar",
            translatable("<@123> Kijk [hier](https://a.example/b?c=1) <:kat:45> eens <#9> ||zij wint|| naar <t:1700000000:R> `x = 1` ```kt\nval a = 1\n``` <https://b.example>")
        )
        assertNull(translatable("<a:hoi:12> https://a.example </kick user:5> 😀 123"))
    }

    // The body Google answered a request of one text with.
    @Test
    fun `reads Google's answer`() = assertEquals(
        listOf(Translation.Done("nl", "It's raining today. <b> & \"sun\"\nTomorrow the sun will shine.")),
        googleAnswer("""[["It's raining today. <b> & \"sun\"\nTomorrow the sun will shine.","nl"]]""")
    )

    @Test
    fun `names languages as Google does`() = assertEquals(
        listOf("nl", "pt", "zh-CN", "zh-TW", "zh-TW", "iw", "id", "no"),
        listOf("nl-NL", "pt-BR", "zh-CN", "zh-Hant-SG", "zh-HK", "he", "id", "nb-NO").map { googleLanguage(Locale.forLanguageTag(it)) }
    )

    @Test
    fun `splits what is drawn into requests of at most 5000 characters`() {
        val requests = CopyOnWriteArrayList<List<String>>()
        val translator = Translator(detect = { null }, gatherMs = 50, translate = { texts, _ ->
            requests += texts
            texts.map { Translation.Done("nl", "[$it]") }
        })
        val texts = listOf("a", "b", "c").map { it.repeat(2_000) }
        texts.forEach { assertEquals(Translation.Pending, translator[it]) }
        val until = System.nanoTime() + 5_000_000_000L
        while (texts.any { translator[it] == Translation.Pending } && System.nanoTime() < until) Thread.sleep(5)
        assertEquals(listOf(texts.take(2), texts.drop(2)), requests)
    }

    @Test
    fun `gathers what is drawn during a request and just after it into the next one`() {
        val requests = CopyOnWriteArrayList<List<String>>()
        lateinit var translator: Translator
        translator = Translator(detect = { null }, gatherMs = 500, translate = { texts, _ ->
            requests += texts
            if (requests.size == 1) translator["b"]
            texts.map { Translation.Done("nl", "[$it]") }
        })
        fun await(text: String) {
            val until = System.nanoTime() + 5_000_000_000L
            while (translator[text] == Translation.Pending && System.nanoTime() < until) Thread.sleep(5)
        }
        await("a")
        await("c")
        assertEquals(listOf(listOf("a"), listOf("b", "c")), requests)
    }

    companion object {
        private const val PAUSE_MS = 400L
        private var nextFirst = 1_000
        private val board = SwitchBoard(read = { null }, write = { _, _ -> }, refresh = { })
        private val sent = CopyOnWriteArrayList<List<String>>()
        private lateinit var switch: Switch
        private lateinit var edits: Switch
        private var kept = emptySet<String>()

        @Volatile
        private var failing = false

        private fun google(texts: List<String>, to: String): List<Translation.Done> {
            assertEquals("en", to)
            sent += texts
            if (failing) throw IOException("429")
            return texts.map { Translation.Done("nl", "[$it]") }
        }

        @BeforeClass
        @JvmStatic
        fun install() {
            FakeDiscord.install()
            edits = board.add("localEditHistory", "Chat", "Local edit history", "", default = false, Applies.AT_ONCE)
                .also { localEditHistory(it, MessageArchive(File.createTempFile("bliola", null).apply { delete(); deleteOnExit() })) }
            switch = board.add("translateMessages", "Chat", "Translate messages", "", default = false, Applies.AT_ONCE)
            val translator = Translator(detect = { text -> "en".takeIf { text == "hello" } }, translate = ::google, pauseMs = PAUSE_MS, gatherMs = 30)
            translateMessages(switch, translator, saved = emptySet(), save = { kept = it })
        }
    }
}
