// SPDX-License-Identifier: AGPL-3.0-or-later

package app.bliola.extension.discord.layout

import app.bliola.extension.discord.phoenix.FakeDiscord
import app.bliola.extension.discord.phoenix.ViewBatch
import app.bliola.extension.discord.phoenix.node
import app.bliola.extension.discord.phoenix.render
import app.reseam.discord.phoenix.WireValue
import app.reseam.discord.phoenix.ui.View
import app.reseam.discord.phoenix.ui.Views
import app.reseam.discord.phoenix.ui.accessibilityId
import app.reseam.discord.phoenix.ui.view
import app.reseam.discord.phoenix.wire
import kotlin.test.Test
import kotlin.test.assertEquals
import org.junit.BeforeClass

class RowsTest {
    /**
     * Renders a list of [children], each a row's id or [SEPARATOR], with the row "target" hidden, and returns the
     * children Phoenix still shows.
     */
    private fun visible(vararg children: String): List<String> {
        val batch = ViewBatch().create(1, "stack", emptyMap())
        children.forEachIndexed { index, child ->
            val props = if (child == SEPARATOR) mapOf("height" to wire(1.0)) else mapOf("accessibilityId" to wire(child), "role" to wire("button"))
            batch.create(index + 2, "view", props)
        }
        val bytes = batch.children(1, children.indices.map { it + 2 }).bytes()
        Views.reset()
        val rendered = ViewBatch.props(Views.render(bytes, bytes.size))
        return children.filterIndexed { index, _ -> rendered[index + 2]?.get("hidden") != wire(true) }
    }

    @Test
    fun `hides a row with the separator after it`() =
        assertEquals(listOf("a", SEPARATOR, "c"), visible("a", SEPARATOR, "target", SEPARATOR, "c"))

    @Test
    fun `hides the separator before the last row of a list`() =
        assertEquals(listOf("a"), visible("a", SEPARATOR, "target"))

    @Test
    fun `keeps the rows next to it in a list with borders`() {
        assertEquals(listOf("a", "c"), visible("a", "target", "c"))
        assertEquals(listOf("a", "b"), visible("a", "b", "target"))
    }

    /** Renders a list, rounded by [corner] if given, of a row with a separator and then the [styled] row, and returns the latter. */
    private fun style(styled: String, corner: Double?, vararg props: Pair<String, WireValue>): View {
        val list = listOfNotNull(corner?.let { "radius" to wire(it) }).toTypedArray()
        render(node("view", *list, children = listOf(
            node("view", "role" to wire("button"), "borderWidth" to wire(1.0), "borderColor" to wire(5L)),
            node("view", "accessibilityId" to wire(styled), "role" to wire("button"), *props)
        )))
        return Views.all(view { accessibilityId(styled) }).single()
    }

    private val topCorners = arrayOf("radiusTopLeft" to wire(12.0), "radiusTopRight" to wire(12.0))

    // A view's typed props read what Discord sent, so the edited ones are read by name.
    private fun View.edited(vararg names: String) = names.map { props[it] }

    @Test
    fun `styles a last row with square top corners, no separator, and the list's bottom corners`() {
        val row = style(LAST, 12.0, *topCorners, "borderWidth" to wire(1.0))
        assertEquals(
            listOf(wire(0.0), wire(0.0), wire(0.0), wire(12.0), wire(12.0)),
            row.edited("radiusTopLeft", "radiusTopRight", "borderWidth", "radiusBottomLeft", "radiusBottomRight")
        )
    }

    @Test
    fun `styles a last row in a list without corners with square top corners and no separator`() {
        val row = style(LAST, null, *topCorners, "borderWidth" to wire(1.0))
        assertEquals(listOf(wire(0.0), wire(0.0), wire(0.0), null), row.edited("radiusTopLeft", "radiusTopRight", "borderWidth", "radiusBottomLeft"))
    }

    @Test
    fun `styles an inner row with the separator of the row before it and square bottom corners`() {
        val row = style(INNER, 12.0, "radiusBottomLeft" to wire(12.0), "radiusBottomRight" to wire(12.0))
        assertEquals(
            listOf(wire(1.0), wire(5L), wire(0.0), wire(0.0)),
            row.edited("borderWidth", "borderColor", "radiusBottomLeft", "radiusBottomRight")
        )
    }

    companion object {
        private const val SEPARATOR = "-"
        private const val LAST = "rows-test-last"
        private const val INNER = "rows-test-inner"

        @BeforeClass
        @JvmStatic
        fun install() {
            FakeDiscord.install()
            hideRow { it.accessibilityId == "target" }
            Views.edit(view { accessibilityId(LAST) }) { lastRow() }
            Views.edit(view { accessibilityId(INNER) }) { previous?.let { innerRow(it) } }
        }
    }
}
