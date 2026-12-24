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

class MenusTest {
    private val presses = "on" to WireValue.Array(listOf(wire("press")))
    private val button = "role" to wire("button")

    /** A view that shows the text [name], which the tests know it by, and an icon if given. */
    private fun item(name: String, icon: String?, vararg props: Pair<String, WireValue>) =
        node("view", *props, children = listOfNotNull(icon?.let { node("image", "uri" to wire("res://$it")) }, node("text", "text" to wire(name))))

    private fun settingsRow(name: String, icon: String) = item(name, icon, button)

    private fun uploadItem(name: String, icon: String) = item(name, icon, presses)

    private fun action(name: String, vararg props: Pair<String, WireValue>) =
        item(name, null, "accessibilityId" to wire("message.actions.$name"), *props)

    /** Renders [root] and returns the names of the items Phoenix still shows. */
    private fun visible(root: Node): List<String?> {
        render(root)
        return Views.all(view { kind("text") }).filter { text -> text.ancestors.none { it.props["hidden"] == wire(true) } }.map { it.text }
    }

    private fun withSwitches(vararg switches: Switch, test: () -> Unit) {
        switches.forEach { board.set(it, true) }
        try {
            test()
        } finally {
            switches.forEach { board.set(it, false) }
        }
    }

    // Acknowledgements ends the Support list, and What's New, with the same icon, opens a list of its own.
    private val settings = node(
        "view", "accessibilityId" to wire("settings-phone"),
        children = listOf(
            node("view", children = listOf(
                settingsRow("Support", "ic_mana_circle_question"),
                settingsRow("Acknowledgements", "ic_mana_circle_information")
            )),
            node("view", children = listOf(settingsRow("What's New", "ic_mana_circle_information")))
        )
    )

    /** Whether each of the settings rows [names] still shows. */
    private fun shown(vararg names: String) = visible(settings).let { shown -> names.map { it in shown } }

    @Test
    fun `hides Acknowledgements and keeps What's New`() = withSwitches(acknowledgements) {
        assertEquals(listOf(false, true), shown("Acknowledgements", "What's New"))
    }

    @Test
    fun `hides What's New and keeps Acknowledgements`() = withSwitches(whatsNew) {
        assertEquals(listOf(true, false), shown("Acknowledgements", "What's New"))
    }

    @Test
    fun `still finds Acknowledgements once Support is hidden`() = withSwitches(support, acknowledgements) {
        assertEquals(listOf(false, false, true), shown("Support", "Acknowledgements", "What's New"))
    }

    @Test
    fun `hides a list with its header once switches of their own hide each of its rows`() {
        val row = settingsRow("Support", "ic_mana_circle_question")
        val list = node("view", children = listOf(row, node("view", "height" to wire(1.0)), settingsRow("Acknowledgements", "ic_mana_circle_information")))
        val page = node("view", "accessibilityId" to wire("settings-phone"), children = listOf(node("view", children = listOf(node("text", "text" to wire("Header")), list))))
        withSwitches(support) { assertEquals(listOf<String?>("Header", "Acknowledgements"), visible(page)) }
        withSwitches(acknowledgements) { assertEquals(listOf<String?>("Header", "Support"), visible(page)) }
        withSwitches(support, acknowledgements) { assertEquals(emptyList(), visible(page)) }
    }

    @Test
    fun `keeps a header whose list still shows a row beside a list that hides all of its rows`() = withSwitches(support, whatsNew) {
        val whatsNew = node("view", children = listOf(settingsRow("What's New", "ic_mana_circle_information")))
        val header = node("text", "text" to wire("Header"))
        val list = node("view", children = listOf(settingsRow("Support", "ic_mana_circle_question"), settingsRow("Other", "ic_mana_bell")))
        fun page(first: Node) = node("view", "accessibilityId" to wire("settings-phone"), children = listOf(node("view", children = listOf(first, header, list))))
        assertEquals(listOf<String?>("Header", "Other"), visible(page(whatsNew)))
        val section = node("view", children = listOf(node("text", "text" to wire("What's New header")), whatsNew))
        assertEquals(listOf<String?>("Header", "Other"), visible(page(section)))
    }

    @Test
    fun `hides a message action that is a row and keeps the others`() = withSwitches(bookmark) {
        val sheet = node("sheet", children = listOf(
            action("bookmark_save", button),
            action("forward", button)
        ))
        assertEquals(listOf("forward"), visible(sheet))
    }

    // A list without rows would count as one whose rows are all hidden, and go with them.
    @Test
    fun `keeps the menu when a message action is not a row`() = withSwitches(bookmark) {
        val sheet = node("sheet", children = listOf(
            action("bookmark_save"),
            action("forward")
        ))
        assertEquals(listOf("bookmark_save", "forward"), visible(sheet))
    }

    // The + button holds its long-press menu, and with it every item's icon, but none as its own child.
    @Test
    fun `hides upload items in the upload bar and the long-press menu and keeps the + button`() = withSwitches(poll, thread) {
        val composer = node("view", children = listOf(
            node("view", children = listOf(
                uploadItem("bar files", "ic_mana_attachment"),
                uploadItem("bar poll", "ic_mana_polls"),
                uploadItem("bar thread", "ic_mana_thread_plus")
            )),
            node("view", presses, children = listOf(
                node("view", children = listOf(
                    uploadItem("menu files", "ic_mana_attachment"),
                    uploadItem("menu poll", "ic_mana_polls"),
                    uploadItem("menu thread", "ic_mana_thread")
                ))
            ))
        ))
        assertEquals(listOf("bar files", "menu files"), visible(composer))
    }

    companion object {
        private val board = SwitchBoard(read = { null }, write = { _, _ -> }, refresh = { })
        private lateinit var support: Switch
        private lateinit var acknowledgements: Switch
        private lateinit var whatsNew: Switch
        private lateinit var bookmark: Switch
        private lateinit var poll: Switch
        private lateinit var thread: Switch

        private fun switch(key: String) = board.add(key, "Test", key, "", default = false, Applies.AT_ONCE)

        @BeforeClass
        @JvmStatic
        fun install() {
            FakeDiscord.install()
            support = switch("hideSupportRow").also(::hideSupportRow)
            acknowledgements = switch("hideAcknowledgementsRow").also(::hideAcknowledgementsRow)
            whatsNew = switch("hideWhatsNewRow").also(::hideWhatsNewRow)
            bookmark = switch("hideBookmarkAction").also(::hideBookmarkAction)
            poll = switch("hidePollUpload").also(::hidePollUpload)
            thread = switch("hideThreadUpload").also(::hideThreadUpload)
        }
    }
}
