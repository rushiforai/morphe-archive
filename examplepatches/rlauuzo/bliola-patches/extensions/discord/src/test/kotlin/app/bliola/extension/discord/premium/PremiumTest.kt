// SPDX-License-Identifier: AGPL-3.0-or-later

package app.bliola.extension.discord.premium

import app.bliola.extension.discord.phoenix.FakeDiscord
import app.bliola.extension.discord.phoenix.ViewBatch
import app.bliola.extension.discord.settings.Applies
import app.bliola.extension.discord.settings.Switch
import app.bliola.extension.discord.settings.SwitchBoard
import app.reseam.discord.phoenix.WireValue
import app.reseam.discord.phoenix.string
import app.reseam.discord.phoenix.ui.Views
import app.reseam.discord.phoenix.wire
import kotlin.test.AfterTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNotNull
import kotlin.test.assertNull
import kotlin.test.assertTrue
import org.junit.BeforeClass

class PremiumTest {
    private val expectedPerkBits =
        (1L shl LocalNitro.CLIENT_THEMES) or
                (1L shl LocalNitro.STREAM_MID_QUALITY) or
                (1L shl LocalNitro.STREAM_HIGH_QUALITY)

    @AfterTest
    fun tearDown() {
        LocalNitro.resetForTest()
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
    fun `formats static and animated freemoji markdown links`() {
        assertEquals(
            "[blob](https://cdn.discordapp.com/emojis/123.webp?size=48&name=blob)",
            formatFreemoji("123", "blob", animated = false)
        )
        assertEquals(
            "[party dog](https://cdn.discordapp.com/emojis/456.webp?size=48&name=party+dog&animated=true)",
            formatFreemoji("456", "party dog", animated = true)
        )
        assertEquals(
            """[\_blob\_](https://cdn.discordapp.com/emojis/789.webp?size=48&name=_blob_)""",
            formatFreemoji("789", "_blob_", animated = false)
        )
    }

    @Test
    fun `formats png, gif, and webp sticker links and skips lottie or missing URIs`() {
        assertEquals(
            "[wave](https://media.discordapp.net/stickers/789.png?size=256)",
            formatStickerLink("wave", "https://media.discordapp.net/stickers/789.png?size=160&passthrough=false")
        )
        assertEquals(
            "[spin](https://media.discordapp.net/stickers/789.gif?size=256)",
            formatStickerLink("spin", "https://media.discordapp.net/stickers/789.gif?size=160")
        )
        assertEquals(
            "[hi](https://media.discordapp.net/stickers/789.webp?size=256)",
            formatStickerLink("hi", "https://media.discordapp.net/stickers/789.webp?size=160")
        )
        assertEquals(
            """[\[wave\] \*1\* \_2\_ \~3\~ \\](https://media.discordapp.net/stickers/789.png?size=256)""",
            formatStickerLink("""[wave] *1* _2_ ~3~ \""", "https://media.discordapp.net/stickers/789.png?size=160")
        )
        assertNull(formatStickerLink("lottie", "https://media.discordapp.net/stickers/789.json?size=160"))
        assertNull(formatStickerLink("missing", null))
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
