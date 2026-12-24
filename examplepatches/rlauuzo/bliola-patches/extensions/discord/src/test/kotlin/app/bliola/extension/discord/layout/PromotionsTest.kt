// SPDX-License-Identifier: AGPL-3.0-or-later

package app.bliola.extension.discord.layout

import app.bliola.extension.discord.phoenix.FakeDiscord
import app.bliola.extension.discord.phoenix.Node
import app.bliola.extension.discord.phoenix.node
import app.bliola.extension.discord.phoenix.render
import app.bliola.extension.discord.settings.Applies
import app.bliola.extension.discord.settings.Switch
import app.bliola.extension.discord.settings.SwitchBoard
import app.reseam.discord.phoenix.WireValue
import app.reseam.discord.phoenix.ui.Views
import app.reseam.discord.phoenix.ui.text
import app.reseam.discord.phoenix.ui.view
import app.reseam.discord.phoenix.wire
import kotlin.test.Test
import kotlin.test.assertEquals
import org.junit.BeforeClass

class PromotionsTest {
    private val role = "role" to wire("button")
    private val presses = "on" to WireValue.Array(listOf(wire("press")))

    private fun text(name: String) = node("text", "text" to wire(name))

    private fun group(vararg children: Node) = node("view", "direction" to wire("column"), children = children.toList())

    /** A card that can hold layers: a stack with one more view for its content, and here a layer that covers it. */
    private fun card(vararg content: Node) =
        node("stack", children = listOf(node("stack", "absolute" to wire(true), children = listOf(text("layer"))), group(*content)))

    /** A button of Discord's button component, which gives its id to its own view. */
    private fun button(id: String) = node("stack", "accessibilityId" to wire(id), role, presses, children = listOf(text(id)))

    private fun icon(name: String) = node("image", "uri" to wire("res://$name"))

    /** Renders [root] and returns the texts Phoenix still shows. */
    private fun visible(root: Node): List<String?> {
        render(root)
        return Views.all(view { kind("text") }).filter { text -> text.ancestors.none { it.props["hidden"] == wire(true) } }.map { it.text }
    }

    @Test
    fun `hides the Nitro row of an expression list and keeps Nitro buttons elsewhere`() {
        fun nitro(name: String) = group(node("view", presses, children = listOf(icon("ic_mana_nitro_wheel"), text(name))))
        val list = node("list", children = listOf(node("view", "accessibilityId" to wire("expression.emoji:1"), children = listOf(text("emoji"))), nitro("row")))
        assertEquals(listOf<String?>("emoji", "elsewhere"), visible(group(list, nitro("elsewhere"))))
    }

    @Test
    fun `hides the whole bar that floats over the emoji or the stickers`() = listOf("emoji-offer-get", "sticker-offer-get").forEach { id ->
        val bar = node(
            "view", "direction" to wire("row"), "radius" to wire(9999.0),
            children = listOf(group(text("offer")), node("view", "gravity" to wire("center"), children = listOf(button(id))))
        )
        val overlay = node(
            "stack", "absolute" to wire(true), "gravity" to wire("bottom"),
            children = listOf(node("view", "opacity" to wire(1.0), children = listOf(bar)))
        )
        assertEquals(listOf<String?>("tabs", "grid"), visible(group(text("tabs"), node("list", children = listOf(text("grid"))), overlay)))
    }

    @Test
    fun `hides the contact sync card and keeps the rest of its screen`() {
        val card = group(text("title"), text("subtitle"), group(button("add-friends-contact-sync-find")))
        assertEquals(listOf<String?>("add by username"), visible(group(text("add by username"), group(card))))
    }

    @Test
    fun `hides the banner on the screens that start a group`() {
        val banner = card(group(text("title"), text("subtitle")), group(button("gdm-banner-cta")))
        assertEquals(listOf<String?>("friends"), visible(group(banner, text("friends"))))
    }

    @Test
    fun `hides the banner in a group chat with the space around it`() {
        val padding = "padding" to wire(24.0)
        val banner = card(group(text("title"), text("subtitle")), group(button("gdm-nitro-banner-button")))
        assertEquals(listOf<String?>("messages"), visible(group(text("messages"), node("view", padding, children = listOf(banner)))))
        assertEquals(wire(true), Views.all(view { has({ it.props["padding"] }, padding.second) }).single().props["hidden"])
    }

    // As it would be if Discord dropped the view that pads the banner or the button.
    @Test
    fun `never hides the chat or the wishlist itself`() {
        val banner = card(group(text("title")), group(button("gdm-nitro-banner-button")))
        assertEquals(listOf<String?>("messages", "layer", "title", "gdm-nitro-banner-button"), visible(group(text("messages"), banner)))
        assertEquals(listOf<String?>("wishlist", "wishlist-suggestions-shop-all"), visible(group(text("wishlist"), button("wishlist-suggestions-shop-all"))))
    }

    @Test
    fun `hides the trial offer on your profile`() {
        val offer = card(group(text("offer")), button("you-expiring-trial-claim"))
        assertEquals(listOf<String?>("name"), visible(group(text("name"), offer)))
    }

    @Test
    fun `hides Shop All on your profile and keeps the wishlist it is in`() {
        assertEquals(listOf<String?>("wishlist"), visible(group(text("wishlist"), group(button("wishlist-suggestions-shop-all")))))
    }

    @Test
    fun `hides the Nitro and Shop tabs on your profile and keeps the others`() {
        fun tab(name: String, icon: String) = node("view", role, presses, children = listOf(group(icon(icon)), text(name)))
        val tabs = group(tab("Nitro", "ic_mana_nitro_wheel"), tab("Shop", "ic_mana_shop"), tab("Settings", "ic_mana_settings"))
        val profile = node("view", "accessibilityId" to wire("you-nav"), "role" to wire("none"), presses, children = listOf(tabs))
        assertEquals(listOf<String?>("Settings"), visible(profile))
    }

    // The Phoenix setting shows its own icon and, in its badge, the Nitro icon.
    @Test
    fun `hides the Nitro setting and keeps the Phoenix setting`() {
        fun row(name: String, vararg icons: String) = node("view", role, children = icons.map(::icon) + text(name))
        val list = group(row("Nitro", "ic_mana_nitro_wheel"), row("Phoenix", "ic_mana_fire", "ic_mana_nitro_wheel"))
        assertEquals(listOf<String?>("Phoenix"), visible(node("view", "accessibilityId" to wire("settings-phone"), children = listOf(list))))
    }

    companion object {
        @BeforeClass
        @JvmStatic
        fun install() {
            FakeDiscord.install()
            val board = SwitchBoard(read = { null }, write = { _, _ -> }, refresh = { })
            fun switch(key: String): Switch = board.add(key, "Promotions", key, "", default = true, Applies.AT_ONCE)
            hidePickerPromotions(switch("hidePickerPromotions"))
            hideContactSyncPrompt(switch("hideContactSyncPrompt"))
            hideGroupChatPromotion(switch("hideGroupChatPromotion"))
            hideNitroButtons(switch("hideNitroButtons"))
            hideShopButtons(switch("hideShopButtons"))
        }
    }
}
