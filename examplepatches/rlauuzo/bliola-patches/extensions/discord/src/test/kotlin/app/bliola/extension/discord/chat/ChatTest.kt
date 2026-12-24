// SPDX-License-Identifier: AGPL-3.0-or-later

package app.bliola.extension.discord.chat

import app.bliola.extension.discord.phoenix.FakeDiscord
import app.bliola.extension.discord.phoenix.ViewBatch
import app.bliola.extension.discord.phoenix.forgetViews
import app.bliola.extension.discord.phoenix.node
import app.bliola.extension.discord.phoenix.render
import app.bliola.extension.discord.settings.Applies
import app.bliola.extension.discord.settings.SwitchBoard
import app.reseam.discord.phoenix.WireValue
import app.reseam.discord.phoenix.ui.Views
import app.reseam.discord.phoenix.ui.record
import app.reseam.discord.phoenix.wire
import kotlin.test.Test
import kotlin.test.assertEquals

class ChatTest {
    @Test
    fun `adds seconds to a 12-hour clock Discord sets with a narrow space`() {
        val clocks = listOf("1:05 PM" to "1:05:42 PM", "13:05" to "13:05:42")
        assertEquals("Today at 1:05:42 PM", withSeconds("Today at 1:05\u202FPM", clocks))
    }

    @Test
    fun `adds seconds to the clock after a date that holds the same digits`() {
        val clocks = listOf("1.05 ap." to "1.05.42 ap.", "1.05" to "1.05.42")
        assertEquals("11.05.2026 klo 1.05.42", withSeconds("11.05.2026 klo 1.05", clocks))
    }

    @Test
    fun `leaves a date alone when it only holds the clock's digits`() {
        val clocks = listOf("1.05" to "1.05.42", "01.05" to "01.05.42")
        listOf("21.05.2026", "1.05.2026", "01.05.2026").forEach { assertEquals(it, withSeconds(it, clocks)) }
    }

    @Test
    fun `adds seconds to the clock before a date that starts with the same digits`() {
        assertEquals("1.05.42 1.05.2026", withSeconds("1.05 1.05.2026", listOf("1.05" to "1.05.42")))
    }

    // Discord puts the action on the row itself, and gives a message without spoilers none.
    @Test
    fun `reveals the spoilers of each row that offers to`() {
        FakeDiscord.install()
        forgetViews()
        val board = SwitchBoard(read = { null }, write = { _, _ -> }, refresh = { })
        val switch = board.add("revealSpoilers", "Chat", "Reveal spoilers", "", default = false, Applies.AT_ONCE).also(::revealSpoilers)
        val sent = mutableListOf<ByteArray>()
        Views.connect { sent += it }
        fun row(vararg actions: String) = node(
            "view", "accessibilityId" to wire("message-row"),
            "accessibilityActions" to WireValue.Array(actions.map { record("name" to wire(it)) }),
            children = listOf(node("view", "accessibilityId" to wire("message.content:12")))
        )
        board.set(switch, true)
        try {
            render(node("list", children = listOf(row("reply"), row("reply", "reveal_spoilers"))))
        } finally {
            board.set(switch, false)
        }
        // The list is view 1 and its rows are 2 and 4.
        assertEquals(listOf(4), sent.flatMap { ViewBatch.eventNodes(it, "accessibilityAction") })
    }
}
