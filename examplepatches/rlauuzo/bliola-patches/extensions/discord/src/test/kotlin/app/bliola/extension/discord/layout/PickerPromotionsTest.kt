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

class PickerPromotionsTest {
    private val presses = WireValue.Array(listOf(wire("press")))
    private val nitroIcon = mapOf("uri" to wire("res://ic_mana_nitro_wheel"))

    /**
     * Renders an expression list holding an emoji and a Nitro row, beside a Nitro button outside the list, and
     * returns the views Phoenix still shows.
     */
    private fun visible(): Set<String> {
        val names = mapOf(
            1 to "screen", 2 to "list", 3 to "emoji", 4 to "nitro row", 5 to "nitro row button", 6 to "nitro row icon",
            7 to "wrapper", 8 to "nitro button", 9 to "nitro button icon"
        )
        val parents = mapOf(2 to 1, 3 to 2, 4 to 2, 5 to 4, 6 to 5, 7 to 1, 8 to 7, 9 to 8)
        val bytes = ViewBatch()
            .create(1, "view", emptyMap())
            .create(2, "list", emptyMap())
            .create(3, "view", mapOf("accessibilityId" to wire("expression.emoji:1")))
            .create(4, "view", emptyMap())
            .create(5, "view", mapOf("on" to presses))
            .create(6, "image", nitroIcon)
            .create(7, "view", emptyMap())
            .create(8, "view", mapOf("on" to presses))
            .create(9, "image", nitroIcon)
            .children(1, listOf(2, 7))
            .children(2, listOf(3, 4))
            .children(4, listOf(5))
            .children(5, listOf(6))
            .children(7, listOf(8))
            .children(8, listOf(9))
            .bytes()
        Views.reset()
        val rendered = ViewBatch.props(Views.render(bytes, bytes.size))
        fun shown(node: Int): Boolean =
            rendered[node]?.get("hidden") != wire(true) && parents[node]?.let(::shown) != false
        return names.filterKeys(::shown).values.toSet()
    }

    @Test
    fun `hides the Nitro row of an expression list and keeps Nitro buttons elsewhere`() =
        assertEquals(setOf("screen", "list", "emoji", "wrapper", "nitro button", "nitro button icon"), visible())

    companion object {
        @BeforeClass
        @JvmStatic
        fun install() {
            FakeDiscord.install()
            val board = SwitchBoard(read = { null }, write = { _, _ -> }, refresh = { })
            hidePickerPromotions(board.add("hidePickerPromotions", "Promotions", "Hide picker promotions", "", default = true, Applies.AT_ONCE))
        }
    }
}
