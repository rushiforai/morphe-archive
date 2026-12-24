// SPDX-License-Identifier: AGPL-3.0-or-later

package app.bliola.extension.discord.premium

import app.bliola.extension.discord.phoenix.BackPress
import app.bliola.extension.discord.phoenix.FakeDiscord
import app.bliola.extension.discord.phoenix.Node
import app.bliola.extension.discord.phoenix.ViewBatch
import app.bliola.extension.discord.phoenix.forgetViews
import app.bliola.extension.discord.phoenix.node
import app.bliola.extension.discord.phoenix.render
import app.bliola.extension.discord.settings.Applies
import app.bliola.extension.discord.settings.Switch
import app.bliola.extension.discord.settings.SwitchBoard
import app.reseam.discord.phoenix.WireValue
import app.reseam.discord.phoenix.string
import app.reseam.discord.phoenix.ui.Views
import app.reseam.discord.phoenix.ui.accessibilityId
import app.reseam.discord.phoenix.ui.record
import app.reseam.discord.phoenix.ui.view
import app.reseam.discord.phoenix.wire
import kotlin.test.AfterTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNotNull
import kotlin.test.assertNull
import kotlin.test.assertTrue
import org.junit.AfterClass
import org.junit.BeforeClass

class PremiumTest {
    private val expectedPerkBits =
        (1L shl LocalNitro.CLIENT_THEMES) or
                (1L shl LocalNitro.STREAM_MID_QUALITY) or
                (1L shl LocalNitro.STREAM_HIGH_QUALITY)

    @AfterTest
    fun tearDown() {
        LocalNitro.resetForTest()
        forgetViews()
        LockedPress.now = System::nanoTime
    }

    @Test
    fun `grants theme and stream quality perks on Ready, UserUpdate, and GetCurrentUser without touching premium type`() {
        val ready = FakeDiscord.received(
            "READY",
            """{"user":{"id":"1","premium_type":0,"perks":{"active_perks_bitmask":[5],"config_by_perk":{"17":{"limited":true},"9":{"cap":720},"2":{"keep":true}}}}}"""
        )
        val readyUser = ready.getJSONObject("user")
        assertEquals(0, readyUser.getInt("premium_type"))
        val readyPerks = readyUser.getJSONObject("perks")
        assertEquals(5L or expectedPerkBits, readyPerks.getJSONArray("active_perks_bitmask").getLong(0))
        assertFalse(readyPerks.getJSONObject("config_by_perk").has("17"))
        assertFalse(readyPerks.getJSONObject("config_by_perk").has("9"))
        assertTrue(readyPerks.getJSONObject("config_by_perk").has("2"))

        val updated = FakeDiscord.received(
            "USER_UPDATE",
            """{"id":"1","perks":{"active_perks_bitmask":[]}}"""
        )
        assertEquals(expectedPerkBits, updated.getJSONObject("perks").getJSONArray("active_perks_bitmask").getLong(0))

        val fetched = FakeDiscord.response(
            "https://discord.com/api/v9/users/@me",
            """{"id":"1","perks":{"active_perks_bitmask":[0],"config_by_perk":{"17":{}}}}"""
        )
        assertEquals(expectedPerkBits, fetched.getJSONObject("perks").getJSONArray("active_perks_bitmask").getLong(0))
        assertFalse(fetched.getJSONObject("perks").getJSONObject("config_by_perk").has("17"))
    }

    @Test
    fun `leaves users without perks intact and keeps launch value until restart`() {
        val noPerks = FakeDiscord.received("USER_UPDATE", """{"id":"1","username":"alice"}""")
        assertFalse(noPerks.has("perks"))
        assertEquals("alice", noPerks.getString("username"))

        board.set(themesSwitch, false)
        try {
            val stillGranted = FakeDiscord.received("USER_UPDATE", """{"id":"1","perks":{"active_perks_bitmask":[0]}}""")
            assertEquals(expectedPerkBits, stillGranted.getJSONObject("perks").getJSONArray("active_perks_bitmask").getLong(0))
        } finally {
            board.set(themesSwitch, true)
        }
    }

    @Test
    fun `remembers the real current app icon and tells Phoenix the default icon is set`() {
        AppIcons.chosen = null
        var rewritten: WireValue? = null

        AppIcons.onCurrentReply(wire("InRainbowsIcon")) { rewritten = it }

        assertEquals("InRainbowsIcon", AppIcons.chosen)
        assertEquals(DEFAULT_ICON, rewritten?.string())
    }

    @Test
    fun `ignores missing or non-string id in AppIcon Current reply without crashing`() {
        AppIcons.chosen = null
        AppIcons.confirmed = null
        var rewritten: WireValue? = null

        AppIcons.onCurrentReply(null) { rewritten = it }
        assertNull(AppIcons.chosen)
        assertNull(rewritten)

        AppIcons.onCurrentReply(WireValue.Null) { rewritten = it }
        assertNull(AppIcons.chosen)
        assertNull(rewritten)
    }

    @Test
    fun `rolls back to the last confirmed app icon when overlapping icon requests fail`() {
        AppIcons.chosen = null
        AppIcons.confirmed = null
        AppIcons.onCurrentReply(wire("AppIcon")) { }

        lateinit var finishB: (String?) -> Unit
        lateinit var finishC: (String?) -> Unit
        var refreshes = 0

        AppIcons.select("IconB", refresh = { refreshes++ }) { finishB = it }
        AppIcons.select("IconC", refresh = { refreshes++ }) { finishC = it }
        assertEquals("IconC", AppIcons.chosen)

        // B fails first: C is still the latest selection, so no rollback yet.
        finishB("missing B")
        assertEquals("IconC", AppIcons.chosen)
        assertEquals(2, refreshes)

        // C then fails: rolls back to the last confirmed icon (AppIcon), not the unconfirmed IconB.
        finishC("missing C")
        assertEquals("AppIcon", AppIcons.chosen)
        assertEquals(3, refreshes)

        // If an earlier icon succeeded before a later one failed, rollback restores that confirmed icon.
        AppIcons.select("IconB", refresh = { refreshes++ }) { finishB = it }
        AppIcons.select("IconC", refresh = { refreshes++ }) { finishC = it }
        finishB(null)
        finishC("missing C")
        assertEquals("IconB", AppIcons.chosen)
        assertEquals("IconB", AppIcons.confirmed)

        // Out-of-order completion: starting at IconB, select C then D; D fails first, then C succeeds -> radio lands on C.
        lateinit var finishD: (String?) -> Unit
        val refreshesBefore = refreshes
        AppIcons.select("IconC", refresh = { refreshes++ }) { finishC = it }
        AppIcons.select("IconD", refresh = { refreshes++ }) { finishD = it }
        finishD("missing D")
        assertEquals("IconC", AppIcons.chosen)
        assertEquals(refreshesBefore + 3, refreshes)
        finishC(null)
        assertEquals("IconC", AppIcons.chosen)
        assertEquals("IconC", AppIcons.confirmed)

        // Out-of-order completion where newer D succeeds before older C finishes -> stays on D.
        AppIcons.select("IconE", refresh = { refreshes++ }) { finishC = it }
        AppIcons.select("IconF", refresh = { refreshes++ }) { finishD = it }
        finishD(null)
        assertEquals("IconF", AppIcons.chosen)
        assertEquals("IconF", AppIcons.confirmed)
        finishC(null)
        assertEquals("IconF", AppIcons.chosen)
        assertEquals("IconF", AppIcons.confirmed)
    }

    @Test
    fun `asks for a moving image in every link and escapes the Markdown of its name`() {
        assertEquals(
            "[party dog](https://cdn.discordapp.com/emojis/456.webp?size=48&name=party+dog&animated=true)",
            formatFreemoji("456", "party dog")
        )
        assertEquals(
            """[\_blob\_](https://cdn.discordapp.com/emojis/789.webp?size=48&name=_blob_&animated=true)""",
            formatFreemoji("789", "_blob_")
        )
        assertEquals(
            """[\[wave\] \*1\* \_2\_ \~3\~ \\](https://media.discordapp.net/stickers/789.webp?size=256&animated=true)""",
            formatStickerLink("789", """[wave] *1* _2_ ~3~ \""")
        )
    }

    @Test
    fun `grays out Nitro switches matching the account's real Nitro tier`() {
        LocalNitro.resetForTest()

        // Free account: all Nitro switches stay available.
        FakeDiscord.received(
            "READY",
            """{"user":{"id":"free","premium_type":0,"perks":{"active_perks_bitmask":[0]}}}"""
        )
        assertTrue(themesSwitch.available)
        assertTrue(iconsSwitch.available)
        assertTrue(streamSwitch.available)
        assertTrue(freemojiSwitch.available)
        assertTrue(stickersSwitch.available)

        // Nitro Basic (3): emoji, stickers and app icons are included, themes and HD streaming remain available.
        FakeDiscord.received(
            "READY",
            """{"user":{"id":"basic","premium_type":3,"perks":{"active_perks_bitmask":[0]}}}"""
        )
        assertTrue(themesSwitch.available)
        assertFalse(iconsSwitch.available)
        assertTrue(streamSwitch.available)
        assertFalse(freemojiSwitch.available)
        assertFalse(stickersSwitch.available)
        assertNotNull(freemojiSwitch.unavailableReason())

        // Nitro Classic (1): emoji is included, stickers/themes/icons remain available.
        FakeDiscord.received(
            "READY",
            """{"user":{"id":"classic","premium_type":1,"perks":{"active_perks_bitmask":[0]}}}"""
        )
        assertTrue(themesSwitch.available)
        assertTrue(iconsSwitch.available)
        assertFalse(freemojiSwitch.available)
        assertTrue(stickersSwitch.available)

        // Full Nitro (2): every Nitro switch is grayed out and does not trigger pendingRestart.
        FakeDiscord.received(
            "READY",
            """{"user":{"id":"full","premium_type":2,"perks":{"active_perks_bitmask":[${1L shl LocalNitro.CLIENT_THEMES}]}}}"""
        )
        assertFalse(themesSwitch.available)
        assertFalse(iconsSwitch.available)
        assertFalse(streamSwitch.available)
        assertFalse(freemojiSwitch.available)
        assertFalse(stickersSwitch.available)
        board.set(themesSwitch, false)
        try {
            assertFalse(themesSwitch.pendingRestart)
        } finally {
            board.set(themesSwitch, true)
        }
    }

    @Test
    fun `turns Sync across clients off once and grays it out, leaving the other switches alone`() {
        FakeDiscord.received("READY", """{"user":{"id":"u4","premium_type":0,"perks":{"active_perks_bitmask":[0]}}}""")
        val presses = pressesSent()

        val syncOn = themeCard(syncChecked = true)
        syncOn.rerender()
        assertEquals(listOf(SYNC_ROW), presses())
        assertTrue(syncOn.grayed(SYNC_ROW))

        val syncOff = themeCard(syncChecked = false)
        assertTrue(syncOff.grayed(SYNC_ROW))
        assertFalse(syncOff.grayed(DEVICE_THEME_ROW))
        assertFalse(syncOff.grayed(SWITCH_BELOW_SYNC))

        themeCard(syncChecked = true)
        assertEquals(listOf(SYNC_ROW, SYNC_ROW), presses())
        assertTrue(themeCard(syncChecked = false).grayed(SYNC_ROW))
    }

    @Test
    fun `presses Sync across clients again when Appearance redraws it before Discord turned it off`() {
        FakeDiscord.received("READY", """{"user":{"id":"u6","premium_type":0,"perks":{"active_perks_bitmask":[0]}}}""")
        val presses = pressesSent()

        themeCard(syncChecked = true)
        themeCard(syncChecked = true, syncRow = 12)
        assertEquals(listOf(SYNC_ROW, 12), presses())
        assertTrue(themeCard(syncChecked = false, syncRow = 12).grayed(12))
    }

    @Test
    fun `leaves Sync across clients alone for accounts with Nitro themes`() {
        FakeDiscord.received(
            "READY",
            """{"user":{"id":"u5","premium_type":2,"perks":{"active_perks_bitmask":[${1L shl LocalNitro.CLIENT_THEMES}]}}}"""
        )
        val presses = pressesSent()

        themeCard(syncChecked = true)
        assertEquals(emptyList(), presses())
        assertFalse(themeCard(syncChecked = false).grayed(SYNC_ROW))
    }

    @Test
    fun `hides the banner that offers every app icon with Nitro and keeps the icons`() {
        val icons = node("scroll", children = listOf(node("view", "accessibilityId" to wire("app-icon-AppIcon"), "role" to wire("radio"))))
        val banner = node("stack", children = listOf(node("stack", "accessibilityId" to wire("app-icons-nitro-upsell"), "role" to wire("button"))))
        val hidden = ViewBatch.props(render(node("view", children = listOf(icons, banner)))).filterValues { it["hidden"] == wire(true) }.keys
        assertEquals(setOf(4), hidden)
    }

    // Phoenix marks only the icon it believes is set.
    @Test
    fun `moves the mark to the app icon that is set`() {
        fun icon(id: String, marked: Boolean) = node("view", "accessibilityId" to wire("app-icon-$id"), "role" to wire("radio"), children = listOf(
            node("view", children = listOfNotNull(
                node("view", children = listOf(node("image"))),
                node("view", children = listOf(node("text"))),
                node("view", children = listOf(node("scroll"))).takeIf { marked }
            ))
        ))
        val page = node("view", children = listOf(icon("AppIcon", marked = true), icon("InRainbowsIcon", marked = false)))
        fun marked() = Views.all(view { kind("scroll") }).filter { mark -> mark.ancestors.none { it.props["hidden"] == wire(true) } }
            .map { mark -> mark.ancestors.firstNotNullOf { it.accessibilityId } }
        try {
            AppIcons.chosen = null
            render(page)
            assertEquals(listOf("app-icon-AppIcon"), marked())
            AppIcons.chosen = "InRainbowsIcon"
            render(page)
            assertEquals(listOf("app-icon-InRainbowsIcon"), marked())
        } finally {
            AppIcons.chosen = null
        }
    }

    @Test
    fun `puts the link of a locked emoji at the cursor and shrinks the picker when Discord offers Nitro`() {
        val picker = Picker()
        picker.send("composer", "selectionChange", record("start" to wire(5), "end" to wire(2)))
        picker.press("expression.emoji:custom:12")
        assertEquals(emptyList(), picker.pasted())

        picker.offerNitro()
        val link = "[blob](https://cdn.discordapp.com/emojis/12.webp?size=48&name=blob&animated=true)"
        assertEquals(listOf<WireValue>(record("text" to wire(link), "start" to wire(5), "end" to wire(2))), picker.pasted())
        assertEquals(1, picker.offersClosed())

        picker.showMessage(link)
        assertEquals(listOf("xp-backdrop-button"), picker.pressed())
    }

    @Test
    fun `puts the link of a locked emoji that Discord suggests after the typed word, and leaves the picker alone`() {
        val link = "[party](https://cdn.discordapp.com/emojis/90.webp?size=48&name=party&animated=true)"
        fun pasted(message: String, cursor: Int?): WireValue {
            forgetViews()
            val picker = Picker()
            picker.showMessage(message)
            cursor?.let { picker.send("composer", "selectionChange", record("start" to wire(it), "end" to wire(it))) }
            picker.press("emoji-suggestion-locked")
            assertEquals(emptyList(), picker.pasted())

            picker.offerNitro()
            assertEquals(1, picker.offersClosed())
            assertEquals(emptyList(), picker.pressed())
            assertEquals(0, picker.backs)
            return picker.pasted().single()
        }

        fun at(position: Int, text: String) = record("text" to wire(text), "start" to wire(position), "end" to wire(position))
        assertEquals(at(8, " $link "), pasted("hi party", cursor = 8))
        assertEquals(at(8, " $link "), pasted("hi party", cursor = null))
        assertEquals(at(8, " $link"), pasted("hi party tonight", cursor = 5))
        assertEquals(at(8, " $link"), pasted("hi party ", cursor = 9))
        assertEquals(at(link.length, " $link "), pasted(link, cursor = link.length))
    }

    @Test
    fun `sends the link of a locked sticker once the message shows it, and closes the picker`() {
        val picker = Picker()
        picker.showMessage("hi")
        picker.send("composer", "selectionChange", record("start" to wire(2), "end" to wire(2)))
        picker.press("expression.sticker:34")
        picker.offerNitro()
        val link = "[wave](https://media.discordapp.net/stickers/34.webp?size=256&animated=true)"
        assertEquals(listOf<WireValue>(record("text" to wire(link), "start" to wire(2), "end" to wire(2))), picker.pasted())
        assertEquals(1, picker.offersClosed())
        assertEquals(listOf("xp-backdrop-button"), picker.pressed())
        assertEquals(0, picker.backs)

        picker.showMessage("hi$link")
        assertEquals(listOf("xp-backdrop-button", "send"), picker.pressed())
        assertEquals(1, picker.backs)
        picker.showMessage("hi$link")
        assertEquals(2, picker.pressed().size)
        assertEquals(1, picker.backs)
    }

    @Test
    fun `leaves it to the user to save an edit that got the link of a locked sticker, and sends a reply`() {
        val link = "[wave](https://media.discordapp.net/stickers/34.webp?size=256&animated=true)"
        val picker = Picker()
        picker.banner = listOf("composer.context.cancel")
        picker.press("expression.sticker:34")
        picker.offerNitro()
        picker.showMessage(link)
        assertEquals(1, picker.pasted().size)
        assertEquals(listOf("xp-backdrop-button"), picker.pressed())
        assertEquals(0, picker.backs)

        picker.banner = listOf("composer.context.cancel", "composer.reply_mention")
        picker.showMessage("")
        picker.press("expression.sticker:34")
        picker.offerNitro()
        assertEquals(2, picker.pasted().size)
        assertFalse("send" in picker.pressed())
        picker.showMessage(link)
        assertEquals("send", picker.pressed().last())
        assertEquals(1, picker.backs)
    }

    @Test
    fun `stays in the chat when the picker is already closed as the sticker is sent`() {
        val picker = Picker()
        picker.press("expression.sticker:34")
        picker.offerNitro()
        picker.open = false
        picker.showMessage("[wave](https://media.discordapp.net/stickers/34.webp?size=256&animated=true)")
        assertEquals("send", picker.pressed().last())
        assertEquals(0, picker.backs)
    }

    @Test
    fun `pastes without the cursor of a composer from before Discord restarted its guest`() {
        Picker().send("composer", "selectionChange", record("start" to wire(5), "end" to wire(5)))
        forgetViews()

        val picker = Picker()
        picker.press("expression.emoji:custom:12")
        picker.offerNitro()
        val link = "[blob](https://cdn.discordapp.com/emojis/12.webp?size=48&name=blob&animated=true)"
        assertEquals(listOf<WireValue>(record("text" to wire(link))), picker.pasted())
    }

    @Test
    fun `leaves the Nitro offer open when another button or a Lottie sticker opened it`() {
        val picker = Picker()
        picker.press("expression.emoji:custom:12")
        picker.press("nitro")
        picker.offerNitro()
        picker.press("expression.sticker:56")
        picker.offerNitro()
        assertEquals(emptyList(), picker.pasted())
        assertEquals(0, picker.offersClosed())
        assertEquals(emptyList(), picker.pressed())
    }

    @Test
    fun `leaves the Nitro offer open for an emoji picked as a reaction, also while the composer's picker is open`() {
        val picker = Picker()
        picker.press("expression.emoji:custom:78")
        picker.offerNitro()
        assertEquals(emptyList(), picker.pasted())
        assertEquals(0, picker.offersClosed())
    }

    @Test
    fun `leaves a Nitro offer open that an unlocked emoji pressed before did not open`() {
        val picker = Picker()
        picker.press("expression.emoji:custom:12")
        picker.send("expression.sticker:34", "longPress", WireValue.Null)
        picker.offerNitro()
        assertEquals(0, picker.offersClosed())

        var time = 0L
        LockedPress.now = { time }
        picker.press("expression.emoji:custom:12")
        time = 3_000_000_000L
        picker.offerNitro()
        assertEquals(emptyList(), picker.pasted())
        assertEquals(0, picker.offersClosed())

        picker.press("expression.emoji:custom:12")
        time += 2_900_000_000L
        picker.offerNitro()
        assertEquals(1, picker.offersClosed())
    }

    @Test
    fun `forgets a pressed emoji and a sticker to send when Discord restarts its guest`() {
        Picker().press("expression.emoji:custom:12")
        forgetViews()
        val restarted = Picker()
        restarted.offerNitro()
        assertEquals(emptyList(), restarted.pasted())

        restarted.press("expression.sticker:34")
        restarted.offerNitro()
        forgetViews()
        val again = Picker()
        again.showMessage("[wave](https://media.discordapp.net/stickers/34.webp?size=256&animated=true)")
        assertEquals(emptyList(), again.pressed())
    }

    /**
     * The composer below a suggested emoji, a button that opens the Nitro offer, the expression picker over the whole
     * chat, and the picker for reactions. Cells below the Nitro line look the same whether or not the account can use them.
     */
    private class Picker {
        private val frames = mutableListOf<ByteArray>()
        private var message = ""
        var open = true

        /** The buttons above the message, while it is an edit or a reply. */
        var banner = emptyList<String>()

        /** How often the patch went back. */
        var backs = 0
            private set

        init {
            draw()
            Views.connect { frames += it }
            BackPress.connect { backs++ }
        }

        /** Sends [event] on the view [id], which must reach Discord. */
        fun send(id: String, event: String, value: WireValue) {
            Views.send(Views.all(view { accessibilityId(id) }).single(), event, value)
            assertNotNull(Views.dispatch(frames.removeLast()))
        }

        fun press(id: String) = send(id, "press", WireValue.Null)

        /** Discord opens its Nitro offer, then closes it. */
        fun offerNitro() {
            draw(node("sheet", "on" to events("dismiss"), children = listOf(node("stack", "accessibilityId" to wire("premium-upsell-get-nitro")))))
            draw()
        }

        /** Discord draws the composer with [text], and the button to send while there is any. */
        fun showMessage(text: String) {
            message = text
            draw()
        }

        fun pasted() = frames.flatMap { ViewBatch.eventValues(it, "pasteText") }

        fun offersClosed() = frames.sumOf { ViewBatch.eventNodes(it, "dismiss").size }

        /** The views the patch pressed, in order. */
        fun pressed(): List<String?> {
            val ids = Views.all(view { }).associate { it.id to it.accessibilityId }
            return frames.flatMap { ViewBatch.eventNodes(it, "press") }.map(ids::get)
        }

        // What comes and goes is last, so the other views keep their numbers from one drawing to the next.
        private fun draw(vararg offer: Node) {
            val sendButton = listOf(button("send")).filter { message.isNotEmpty() }
            render(
                node(
                    "view",
                    children = listOf(
                        node("input", "accessibilityId" to wire("composer"), "value" to wire(message), "on" to events("selectionChange", "pasteText")),
                        node("view", "accessibilityId" to wire("composer.expressions"), "accessibilityExpanded" to wire(open), "on" to events("press")),
                        button("xp-backdrop-button"),
                        button("nitro"),
                        node(
                            "stack", "accessibilityId" to wire("emoji-suggestion-locked"), "accessibilityLabel" to wire("party"),
                            "on" to events("press", "longPress"),
                            children = listOf(
                                image("https://cdn.discordapp.com/emojis/90.webp?size=100"),
                                node("view", children = listOf(node("image", "uri" to wire("res://ic_mana_lock"))))
                            )
                        ),
                        node(
                            "stack", "accessibilityId" to wire("xp-layer"),
                            children = listOf(
                                cell("expression.emoji:custom:12", "blob", image("https://cdn.discordapp.com/emojis/12.webp?size=100")),
                                cell("expression.sticker:34", "wave", image("https://media.discordapp.net/stickers/34.png?size=160")),
                                cell("expression.sticker:56", "cheer", node("lottie", children = listOf(image("res://emoji_picker_placeholder"))))
                            )
                        ),
                        node("sheet", children = listOf(cell("expression.emoji:custom:78", "react", image("https://cdn.discordapp.com/emojis/78.webp?size=100"))))
                    ) + sendButton + banner.map(::button) + offer
                )
            )
        }

        private fun button(id: String) = node("view", "accessibilityId" to wire(id), "on" to events("press"))

        private fun image(uri: String) = node("image", "uri" to wire(uri), "scale" to wire("fit"))

        private fun cell(id: String, label: String, image: Node) =
            node("view", "accessibilityId" to wire(id), "accessibilityLabel" to wire(label), "on" to events("press", "longPress"), children = listOf(image))

        private fun events(vararg names: String) = WireValue.Array(names.map(::wire))
    }

    /** The views Discord is told were pressed, from this call on. */
    private fun pressesSent(): () -> List<Int> {
        val frames = mutableListOf<ByteArray>()
        Views.connect { frames += it }
        return { frames.flatMap { ViewBatch.eventNodes(it, "press") } }
    }

    /**
     * Appearance's Theme card as Discord draws it: "Same as Device Theme", the theme row, then "Sync across clients",
     * plus a switch below sync that is on, standing for one Discord could add there.
     */
    private fun themeCard(syncChecked: Boolean, syncRow: Int = SYNC_ROW): RenderedViews {
        fun switchRow(checked: Boolean) = mapOf("role" to wire("switch"), "accessibilityChecked" to wire(checked))
        val bytes = ViewBatch()
            .create(1, "stack", emptyMap())
            .create(DEVICE_THEME_ROW, "view", switchRow(false))
            .create(3, "text", emptyMap()).create(4, "text", emptyMap())
            .create(5, "view", mapOf("accessibilityId" to wire("settings.appearance.theme"), "on" to wire(listOf("press")) { wire(it) }))
            .create(syncRow, "view", switchRow(syncChecked))
            .create(7, "text", emptyMap()).create(8, "text", emptyMap())
            .create(SWITCH_BELOW_SYNC, "view", switchRow(true))
            .create(10, "text", emptyMap()).create(11, "text", emptyMap())
            .children(DEVICE_THEME_ROW, listOf(3, 4))
            .children(syncRow, listOf(7, 8))
            .children(SWITCH_BELOW_SYNC, listOf(10, 11))
            .children(1, listOf(DEVICE_THEME_ROW, 5, syncRow, SWITCH_BELOW_SYNC))
            .bytes()
        Views.reset()
        return RenderedViews().apply { apply(Views.render(bytes, bytes.size)) }
    }

    /** The props of each view after every batch Phoenix has rendered so far. */
    private class RenderedViews {
        private val views = mutableMapOf<Int, MutableMap<String, WireValue>>()

        fun apply(rendered: ByteArray) =
            ViewBatch.props(rendered).forEach { (node, props) -> views.getOrPut(node, ::mutableMapOf).putAll(props) }

        /** Views.refresh, then Phoenix redrawing every view. */
        fun rerender() {
            Views.refresh()
            val empty = ViewBatch().bytes()
            apply(Views.render(empty, empty.size))
        }

        fun grayed(node: Int) = views[node]?.get("enabled") == wire(false)
    }

    companion object {
        private const val DEVICE_THEME_ROW = 2
        private const val SYNC_ROW = 6
        private const val SWITCH_BELOW_SYNC = 9
        private val board = SwitchBoard(read = { null }, write = { _, _ -> }, refresh = { })
        private lateinit var themesSwitch: Switch
        private lateinit var iconsSwitch: Switch
        private lateinit var streamSwitch: Switch
        private lateinit var freemojiSwitch: Switch
        private lateinit var stickersSwitch: Switch

        // Every test class adds its features to the same Phoenix, so these would act in the next one too.
        @AfterClass
        @JvmStatic
        fun turnOff() = listOf(freemojiSwitch, stickersSwitch).forEach { board.set(it, false) }

        @BeforeClass
        @JvmStatic
        fun install() {
            FakeDiscord.install()
            themesSwitch = board.add("localThemes", "Nitro", "Local themes", "", default = true, Applies.AFTER_RESTART)
                .also(::localThemes)
            iconsSwitch = board.add("premiumAppIcons", "Nitro", "Premium app icons", "", default = true, Applies.AFTER_RESTART)
                .also(::premiumAppIcons)
            streamSwitch = board.add("betterStreamQuality", "Nitro", "Better stream quality", "", default = true, Applies.AFTER_RESTART)
                .also(::betterStreamQuality)
            freemojiSwitch = board.add("freemoji", "Nitro", "Freemoji", "", default = true, Applies.AT_ONCE)
                .also(::freemoji)
            stickersSwitch = board.add("stickerLinks", "Nitro", "Sticker links", "", default = true, Applies.AT_ONCE)
                .also(::stickerLinks)
        }
    }
}
