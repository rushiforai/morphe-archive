// SPDX-License-Identifier: AGPL-3.0-or-later

package app.bliola.extension.discord.servers

import app.bliola.extension.discord.phoenix.FakeDiscord
import app.bliola.extension.discord.phoenix.Node
import app.bliola.extension.discord.phoenix.ViewBatch
import app.bliola.extension.discord.phoenix.node
import app.bliola.extension.discord.phoenix.render
import app.bliola.extension.discord.settings.Applies
import app.bliola.extension.discord.settings.Switch
import app.bliola.extension.discord.settings.SwitchBoard
import app.reseam.discord.phoenix.WireValue
import app.reseam.discord.phoenix.ui.View
import app.reseam.discord.phoenix.ui.Views
import app.reseam.discord.phoenix.ui.accessibilityId
import app.reseam.discord.phoenix.ui.record
import app.reseam.discord.phoenix.ui.view
import app.reseam.discord.phoenix.wire
import java.util.concurrent.CopyOnWriteArrayList
import kotlin.test.AfterTest
import kotlin.test.BeforeTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull
import kotlin.test.assertTrue
import org.junit.BeforeClass

class MarkAllServersReadTest {
    private val frames = CopyOnWriteArrayList<ByteArray>()

    private val button = "role" to wire("button")

    private fun menuRow(id: String, icon: String, vararg props: Pair<String, WireValue>) = node(
        "view", "accessibilityId" to wire("menu-row-$id"), button, *props,
        children = listOf(node("image", "uri" to wire("res://$icon")), node("text", "text" to wire(id)))
    )

    private val moreOptions = menuRow("more-options", "ic_mana_settings")

    /**
     * Renders a rail of [count] servers that draws the first [servers], whose last holds its open menu of [menu] rows.
     * [folders] stand in their place in a rail of closed folders, which have no id.
     */
    private fun rail(servers: Int, vararg menu: Node, count: Int = servers, folders: Boolean = false) = render(
        node("list", "count" to wire(count), "epoch" to wire(EPOCH), children = (1..servers).map { server ->
            val marks = "accessibilityActions" to WireValue.Array(listOf(record("name" to wire("mark-as-read"))))
            val opened = if (server == servers) listOf(node("popover", "radius" to wire(12.0), children = menu.toList())) else emptyList()
            if (folders) node("view", marks, children = opened) else node("view", "accessibilityId" to wire("navigation.server:$server"), marks, children = opened)
        })
    )

    private fun menuRows(): List<View> = Views.all(view { kind("popover") }).single().children

    private fun markAll() = menuRows().single { it.accessibilityId == "bliola.mark-all-servers-read" }

    private fun events(name: String) = frames.flatMap { ViewBatch.eventNodes(it, name) }

    // A pass may send Discord a Mark As Read meanwhile, so the press is found among the frames by its event.
    private fun press(target: View) {
        Views.send(target, "press", WireValue.Record())
        Views.dispatch(frames.last { ViewBatch.eventNodes(it, "press").isNotEmpty() })
    }

    private fun marked() = events("accessibilityAction").size

    private fun awaitMarked(count: Int) {
        val until = System.nanoTime() + 5_000_000_000L
        while (marked() < count && System.nanoTime() < until) Thread.sleep(10)
    }

    @BeforeTest
    fun connect() {
        board.set(switch, true)
        Views.connect { frames += it }
    }

    @AfterTest
    fun turnOff() = board.set(switch, false)

    @Test
    fun `adds Mark All after More Options when Discord leaves out Mark As Read`() {
        rail(1, moreOptions)
        assertEquals(listOf("menu-row-more-options", "bliola.mark-all-servers-read"), menuRows().map { it.accessibilityId })
    }

    @Test
    fun `does not copy a disabled Mark As Read into Mark All`() {
        rail(1, menuRow("mark-as-read", "ic_mana_envelope", "enabled" to wire(false), "opacity" to wire(0.5)), moreOptions)
        assertNull(markAll().props["enabled"])
        assertNull(markAll().props["opacity"])
    }

    @Test
    fun `styles Mark All as the menu's last row, and More Options as a row before it`() {
        val markAsRead = menuRow("mark-as-read", "ic_mana_envelope", "radiusTopLeft" to wire(12.0), "borderWidth" to wire(1.0))
        rail(1, markAsRead, menuRow("more-options", "ic_mana_settings", "radiusBottomLeft" to wire(12.0)))
        val (more, all) = menuRows().drop(1)
        assertEquals(listOf(wire(1.0), wire(0.0)), listOf(more.props["borderWidth"], more.props["radiusBottomLeft"]))
        assertEquals(listOf(wire(0.0), wire(0.0), wire(12.0)), listOf(all.props["borderWidth"], all.props["radiusTopLeft"], all.props["radiusBottomLeft"]))
    }

    // Each pass acks every server, so a second pass while one runs would send Discord each ack twice.
    @Test
    fun `marks each server once however often Mark All is pressed during a pass`() {
        rail(2, moreOptions)
        press(markAll())
        press(markAll())
        awaitMarked(2)
        Thread.sleep(SPACING_MS + 200)
        assertEquals(2, marked())
    }

    // Discord draws every row once the visible range says so, for the range's own epoch, and drops rows as the user scrolls.
    @Test
    fun `marks the servers that Discord did not draw, also when the user scrolls during a pass`() {
        val marked = CopyOnWriteArrayList<String?>()
        rail(2, moreOptions, count = 4)
        Views.connect { frame ->
            frames += frame
            val whole = record("start" to wire(0), "end" to wire(4), "epoch" to wire(EPOCH), "scrolling" to wire(false))
            if (whole in ViewBatch.eventValues(frame, "range")) rail(4, count = 4)
            ViewBatch.eventNodes(frame, "accessibilityAction").forEach { node ->
                marked += Views.all(view { kind("view") }).single { it.id == node }.accessibilityId
                rail(2, count = 4)
            }
        }
        press(markAll())
        Thread.sleep(5 * SPACING_MS + 500)
        assertEquals((1..4).map { "navigation.server:$it" }, marked.sortedBy { it })
    }

    @Test
    fun `marks the folders of a rail that shows no server of its own`() {
        rail(2, moreOptions, folders = true)
        press(markAll())
        awaitMarked(2)
        assertEquals(2, marked())
    }

    @Test
    fun `stops marking once the switch is off`() {
        rail(3, moreOptions)
        press(markAll())
        board.set(switch, false)
        Thread.sleep(2 * SPACING_MS + 200)
        assertTrue(marked() <= 1)
    }

    companion object {
        private const val SPACING_MS = 500L
        private const val EPOCH = 3
        private val board = SwitchBoard(read = { null }, write = { _, _ -> }, refresh = { })
        private lateinit var switch: Switch

        @BeforeClass
        @JvmStatic
        fun install() {
            FakeDiscord.install()
            switch = board.add("markAllServersRead", "Test", "Mark all servers read", "", default = false, Applies.AT_ONCE)
            markAllServersRead(switch)
        }
    }
}
