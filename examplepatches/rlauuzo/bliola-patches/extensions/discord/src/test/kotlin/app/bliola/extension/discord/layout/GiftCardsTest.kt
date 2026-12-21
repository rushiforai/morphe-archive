// SPDX-License-Identifier: AGPL-3.0-or-later

package app.bliola.extension.discord.layout

import app.bliola.extension.discord.phoenix.FakeDiscord
import app.bliola.extension.discord.phoenix.ViewBatch
import app.bliola.extension.discord.settings.Applies
import app.bliola.extension.discord.settings.SwitchBoard
import app.reseam.discord.phoenix.WireValue
import app.reseam.discord.phoenix.ui.Views
import app.reseam.discord.phoenix.wire
import kotlin.test.Test
import kotlin.test.assertEquals
import org.junit.BeforeClass

class GiftCardsTest {
    /**
     * Renders a message row whose body stack holds the message's text and a gift card with the props [card], with
     * [part] in a layer of the card, and returns the views Phoenix still shows.
     */
    private fun visible(part: Map<String, WireValue>, card: Map<String, WireValue> = emptyMap()): Set<String> {
        val names = mapOf(1 to "row", 2 to "body", 3 to "content", 4 to "text", 5 to "card", 6 to "layer", 7 to "part", 8 to "title")
        val parents = mapOf(2 to 1, 3 to 2, 4 to 3, 5 to 2, 6 to 5, 7 to 6, 8 to 5)
        val bytes = ViewBatch()
            .create(1, "view", mapOf("accessibilityId" to wire("message-row")))
            .create(2, "stack", emptyMap())
            .create(3, "view", mapOf("accessibilityId" to wire("message.content:1")))
            .create(4, "text", emptyMap())
            .create(5, "stack", card)
            .create(6, "stack", emptyMap())
            .create(7, "image", part)
            .create(8, "text", emptyMap())
            .children(1, listOf(2))
            .children(2, listOf(3, 5))
            .children(3, listOf(4))
            .children(5, listOf(6, 8))
            .children(6, listOf(7))
            .bytes()
        Views.reset()
        val rendered = ViewBatch.props(Views.render(bytes, bytes.size))
        fun shown(node: Int): Boolean =
            rendered[node]?.get("hidden") != wire(true) && parents[node]?.let(::shown) != false
        return names.filterKeys(::shown).values.toSet()
    }

    @Test
    fun `hides a card with gift art and keeps the text of its message`() =
        assertEquals(setOf("row", "body", "content", "text"), visible(mapOf("uri" to wire("res://rn_media_poop_dark"))))

    @Test
    fun `hides a card with a gift id and keeps the text of its message`() =
        assertEquals(setOf("row", "body", "content", "text"), visible(mapOf("accessibilityId" to wire("gift-embed-1"))))

    @Test
    fun `hides a card that has the gift id itself`() =
        assertEquals(setOf("row", "body", "content", "text"), visible(emptyMap(), card = mapOf("accessibilityId" to wire("gift-embed-1"))))

    companion object {
        @BeforeClass
        @JvmStatic
        fun install() {
            FakeDiscord.install()
            val board = SwitchBoard(read = { null }, write = { _, _ -> }, refresh = { })
            hideGiftCards(board.add("hideGiftCards", "Chat", "Hide gift cards", "", default = true, Applies.AFTER_RESTART))
        }
    }
}
