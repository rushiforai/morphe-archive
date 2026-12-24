// SPDX-License-Identifier: AGPL-3.0-or-later

package app.bliola.extension.discord.premium

import app.bliola.extension.discord.phoenix.FakeDiscord
import app.bliola.extension.discord.phoenix.Node
import app.bliola.extension.discord.phoenix.node
import app.bliola.extension.discord.phoenix.render
import app.bliola.extension.discord.settings.Applies
import app.bliola.extension.discord.settings.Switch
import app.bliola.extension.discord.settings.SwitchBoard
import app.reseam.discord.phoenix.WireValue
import app.reseam.discord.phoenix.ui.Views
import app.reseam.discord.phoenix.ui.view
import app.reseam.discord.phoenix.wire
import kotlin.test.AfterTest
import kotlin.test.Test
import kotlin.test.assertEquals
import org.junit.BeforeClass

class PickerLocksTest {
    private val absolute = "absolute" to wire(true)
    private val lock = node("image", "uri" to wire("res://ic_mana_lock"))

    private fun group(vararg children: Node) = node("view", children = children.toList())

    private fun name(name: String) = "name" to wire(name)

    /** A lock over a cell or a server's icon, which the tests know by [name]. */
    private fun cover(name: String) = node("view", absolute, name(name), children = listOf(lock))

    private fun emoji(id: String, vararg over: Node) = node(
        "stack", "accessibilityId" to wire("expression.emoji:custom:$id"),
        children = listOf(node("image", "uri" to wire("https://cdn.discordapp.com/emojis/$id.webp"))) + over
    )

    private fun lockedSticker(id: String, art: Node) = node(
        "stack", "accessibilityId" to wire("expression.sticker:$id"),
        children = listOf(group(node("view", "opacity" to wire(0.3f.toDouble()), name("art $id"), children = listOf(art)), cover("sticker $id")))
    )

    private fun color(name: String) = node("stack", absolute, "opacity" to wire(0.1f.toDouble()), name(name))

    private fun line(name: String, vararg over: Node) = node("stack", name(name), "height" to wire(28.0), children = listOf(
        group(node("stack", absolute, children = listOf(color("glow"))), node("view", "height" to wire(1.0)), *over)
    ))

    /** A tab of the picker: a list of [cells] between two lines and [recent] above them, over the bar of servers, which [first] starts. */
    private fun tab(vararg cells: Node, recent: Node = group(), first: Node = group()) = group(
        node("view", "accessibilityId" to wire("xp.grid"), children = listOf(node("list", children = listOf(
            recent,
            line("line", node("view", absolute, children = listOf(group(lock)))),
            node("stack", children = listOf(group(color("color"), *cells))),
            line("end")
        )))),
        node("hscroll", children = listOf(group(first, group(group(node("image"), cover("server"))))))
    )

    private val emojiTab = tab(emoji("1"), emoji("2", cover("emoji")), first = node("view", "accessibilityId" to wire("expression.category:recent")))

    // A row of stickers has a height, as the line has.
    private val stickerTab = tab(
        lockedSticker("2", node("lottie")),
        recent = node("view", "height" to wire(72.0), children = listOf(lockedSticker("1", node("image", "uri" to wire("https://media.discordapp.net/stickers/1.webp")))))
    )

    /** Renders [tab] in the composer's picker or in [host], and returns the names of what Phoenix still shows. */
    private fun shown(tab: Node, host: Pair<String, WireValue> = "accessibilityId" to wire("xp-layer")): List<String> {
        render(node("stack", host, children = listOf(tab)))
        return Views.all(view { }).filter { view -> (sequenceOf(view) + view.ancestors).none { it.props["hidden"] == wire(true) } }
            .mapNotNull { (it.props["name"] as? WireValue.Bytes)?.let { name -> String(name.value) } }
    }

    @AfterTest
    fun turnOn() = listOf(freemojiSwitch, stickersSwitch).forEach { board.set(it, true) }

    @Test
    fun `shows no locks among emoji`() = assertEquals(emptyList(), shown(emojiTab))

    @Test
    fun `shows no locks among stickers but on those without an image, which stay locked`() =
        assertEquals(listOf("art 1", "art 2", "sticker 2"), shown(stickerTab))

    @Test
    fun `shows a locked sticker as bright as the others unless it stays locked`() {
        shown(stickerTab)
        val opacity = Views.all(view { }).mapNotNull { it.props["opacity"] }.filter { it != wire(0.1f.toDouble()) }
        assertEquals(listOf(wire(1.0), wire(0.3f.toDouble())), opacity)
    }

    @Test
    fun `keeps the locks of the tab whose switch is off`() {
        board.set(freemojiSwitch, false)
        assertEquals(listOf("line", "glow", "color", "emoji", "end", "glow", "server"), shown(emojiTab))
        assertEquals(listOf("art 1", "art 2", "sticker 2"), shown(stickerTab))
        board.set(freemojiSwitch, true)
        board.set(stickersSwitch, false)
        assertEquals(emptyList(), shown(emojiTab))
        assertEquals(listOf("art 1", "sticker 1", "line", "glow", "color", "art 2", "sticker 2", "end", "glow", "server"), shown(stickerTab))
    }

    // A reaction can't be a link.
    @Test
    fun `keeps the locks in the picker for reactions`() =
        assertEquals(listOf("line", "glow", "color", "emoji", "end", "glow", "server"), shown(emojiTab, host = name("sheet")).drop(1))

    @Test
    fun `shows no lock on an emoji that Discord suggests while typing`() {
        val suggestion = node("stack", "accessibilityId" to wire("emoji-suggestion-locked"), children = listOf(node("image"), cover("suggestion")))
        assertEquals(emptyList(), shown(suggestion, host = "accessibilityId" to wire("chat-body")))
    }

    companion object {
        private val board = SwitchBoard(read = { null }, write = { _, _ -> }, refresh = { })
        private lateinit var freemojiSwitch: Switch
        private lateinit var stickersSwitch: Switch

        @BeforeClass
        @JvmStatic
        fun install() {
            FakeDiscord.install()
            freemojiSwitch = board.add("freemoji", "Nitro", "Freemoji", "", default = true, Applies.AT_ONCE).also(::freemoji)
            stickersSwitch = board.add("stickerLinks", "Nitro", "Sticker links", "", default = true, Applies.AT_ONCE).also(::stickerLinks)
        }
    }
}
