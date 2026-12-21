// SPDX-License-Identifier: AGPL-3.0-or-later

package app.bliola.extension.discord.settings

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertTrue

class SwitchBoardTest {
    private val stored = HashMap<String, Boolean>()
    private var refreshes = 0

    /** The board of a launch, which reads what earlier launches stored. */
    private fun launch() = SwitchBoard(stored::get, stored::put) { refreshes++ }

    private val board = launch()

    private fun SwitchBoard.reactions(default: Boolean = false) =
        add("hideReactions", "Chat", "Hide reactions", "Hides the reactions on messages.", default, Applies.AFTER_RESTART)

    private fun SwitchBoard.giftButton(default: Boolean = true) =
        add("hideGiftButton", "Promotions", "Hide gift button", "Hides the gift button.", default, Applies.AT_ONCE)

    @Test
    fun `starts at the default until a value is stored, then at the stored one`() {
        assertTrue(board.giftButton(default = true).saved)

        stored["hideGiftButton"] = false

        assertFalse(launch().giftButton(default = true).saved)
    }

    @Test
    fun `keeps a feature that applies after a restart as it was at launch`() {
        val reactions = board.reactions(default = false)

        board.set(reactions, true)

        assertTrue(reactions.saved)
        assertFalse(reactions.enabled)
    }

    @Test
    fun `turns a feature that applies at once off at once`() {
        val giftButton = board.giftButton(default = true)

        board.set(giftButton, false)

        assertFalse(giftButton.enabled)
    }

    // The change can close Discord, which would lose a value not stored yet.
    @Test
    fun `tells the feature of a change once it is stored`() {
        val giftButton = board.giftButton(default = true)
        var storedAtChange: Boolean? = null
        giftButton.onChange = { storedAtChange = stored["hideGiftButton"] }

        board.set(giftButton, false)

        assertEquals(false, storedAtChange)
    }

    @Test
    fun `starts the next launch with the value set`() {
        board.set(board.reactions(default = false), true)

        val next = launch().reactions(default = false)

        assertTrue(next.saved)
        assertTrue(next.enabled)
    }

    @Test
    fun `waits for a restart only while a feature that needs one acts otherwise than its switch`() {
        val reactions = board.reactions(default = false)
        val giftButton = board.giftButton(default = true)
        assertFalse(board.pendingRestart)

        board.set(giftButton, false)
        assertFalse(board.pendingRestart)

        board.set(reactions, true)
        assertTrue(board.pendingRestart)

        board.set(reactions, false)
        assertFalse(board.pendingRestart)
    }

    @Test
    fun `registers a feature only when it can act before the next launch`() {
        val registered = mutableListOf<String>()

        board.reactions(default = false).gated { registered += "hideReactions" }
        board.add("hideLinkCards", "Chat", "Hide link cards", "", default = true, Applies.AFTER_RESTART).gated { registered += "hideLinkCards" }
        board.giftButton(default = false).gated { registered += "hideGiftButton" }

        assertEquals(listOf("hideLinkCards", "hideGiftButton"), registered)
    }

    @Test
    fun `refreshes Phoenix only for a feature that applies at once`() {
        board.set(board.giftButton(), false)
        board.set(board.reactions(), true)

        assertEquals(1, refreshes)
    }

    // Each switch patch puts its call first, so switches are added in the reverse order of the patches.
    @Test
    fun `groups switches by section name and sorts both groups and switches`() {
        board.add("hideNitroButtons", "Promotions", "Hide Nitro buttons", "Hides the Nitro buttons.", true, Applies.AT_ONCE)
        board.giftButton()
        board.reactions()
        board.add("hideLinkCards", "Chat", "Hide link cards", "Hides link previews.", false, Applies.AFTER_RESTART)

        assertEquals(
            listOf(
                "Chat" to listOf("Hide link cards", "Hide reactions"),
                "Promotions" to listOf("Hide gift button", "Hide Nitro buttons")
            ),
            board.groups.map { it.name to it.switches.map(Switch::label) }
        )
    }

    @Test
    fun `finds switches by label, description or group in any case, and leaves out groups without one`() {
        board.reactions()
        board.giftButton()
        board.add("freemoji", "Nitro", "Freemoji", "Sends locked custom emoji as image links.", true, Applies.AT_ONCE)

        fun found(query: String) = board.search(query).map { it.name to it.switches.map(Switch::label) }

        assertEquals(listOf("Promotions" to listOf("Hide gift button")), found("GIFT"))
        assertEquals(listOf("Chat" to listOf("Hide reactions")), found("on messages"))
        assertEquals(listOf("Nitro" to listOf("Freemoji")), found("nitro"))
        assertEquals(emptyList(), found("no such switch"))
    }
}
