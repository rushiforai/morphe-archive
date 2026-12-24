// SPDX-License-Identifier: AGPL-3.0-or-later

package app.bliola.extension.discord.layout

import app.bliola.extension.discord.phoenix.FakeDiscord
import app.bliola.extension.discord.phoenix.Node
import app.bliola.extension.discord.phoenix.node
import app.bliola.extension.discord.phoenix.render
import app.bliola.extension.discord.settings.Applies
import app.bliola.extension.discord.settings.SwitchBoard
import app.reseam.discord.phoenix.ui.Views
import app.reseam.discord.phoenix.ui.accessibilityLabel
import app.reseam.discord.phoenix.ui.text
import app.reseam.discord.phoenix.ui.uri
import app.reseam.discord.phoenix.ui.view
import app.reseam.discord.phoenix.wire
import kotlin.test.Test
import kotlin.test.assertEquals
import org.junit.BeforeClass

class GiftCardsTest {
    private fun text(name: String) = node("text", "text" to wire(name))

    private fun group(vararg children: Node) = node("view", "direction" to wire("column"), children = children.toList())

    private fun image(art: String) = node("image", "uri" to wire("res://$art"))

    /** The card Discord draws for one of its links: a stack with one more view for its content, and [art] in the row below its header. */
    private fun card(name: String, art: Node) = node(
        "stack", "accessibilityLabel" to wire("$name card"),
        children = listOf(group(group(text("$name header"), group(art, group(text("$name title"))), group(text("$name button")))))
    )

    /** Renders a message with a text and [cards], and returns the cards, texts and images Phoenix still shows. */
    private fun visible(vararg cards: Node): List<String> {
        val content = node("view", "accessibilityId" to wire("message.content:1"), children = listOf(text("message")))
        render(node("stack", "accessibilityId" to wire("message-row"), children = listOf(group(content, *cards))))
        return Views.all(view { }).filter { shown -> (shown.ancestors + shown).none { it.props["hidden"] == wire(true) } }.mapNotNull { it.accessibilityLabel ?: it.text ?: it.uri }
    }

    @Test
    fun `hides the card of a gift and keeps the text of its message and its other cards`() {
        val arts = listOf(
            "rn_gift_premium", "rn_gift_premium_basic", "rn_gift_premium_classic", "rn_gifting_standard_box", "rn_gifting_seasonal_cake"
        )
        arts.forEach { art ->
            val other = card("other", image("rn_guild_template"))
            assertEquals(listOf("message", "other card", "other header", "res://rn_guild_template", "other title", "other button"), visible(card("gift", image(art)), other), art)
        }
    }

    @Test
    fun `hides the card of a gift that still loads`() {
        val loading = node("view", "accessibilityId" to wire("gift-embed-resolving"), children = listOf(text("loading")))
        assertEquals(listOf("message"), visible(loading))
    }

    // Discord draws the same art for every dead link.
    @Test
    fun `keeps the card of an invalid invite`() =
        assertEquals(
            listOf("message", "invite card", "invite header", "res://rn_media_poop_dark", "invite title", "invite button"),
            visible(card("invite", image("rn_media_poop_dark")))
        )

    companion object {
        @BeforeClass
        @JvmStatic
        fun install() {
            FakeDiscord.install()
            val board = SwitchBoard(read = { null }, write = { _, _ -> }, refresh = { })
            hideGiftCards(board.add("hideGiftCards", "Chat", "Hide gift cards", "", default = true, Applies.AT_ONCE))
        }
    }
}
