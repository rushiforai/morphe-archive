// SPDX-License-Identifier: AGPL-3.0-or-later

package app.bliola.extension.discord.chat

import app.bliola.extension.discord.phoenix.FakeDiscord
import app.bliola.extension.discord.phoenix.SameFrame
import app.bliola.extension.discord.phoenix.ViewBatch
import app.bliola.extension.discord.settings.Applies
import app.bliola.extension.discord.settings.Switch
import app.bliola.extension.discord.settings.SwitchBoard
import app.reseam.discord.phoenix.WireValue
import app.reseam.discord.phoenix.ui.Views
import app.reseam.discord.phoenix.ui.view
import app.reseam.discord.phoenix.wire
import kotlin.test.Test
import kotlin.test.assertFalse
import kotlin.test.assertTrue
import org.junit.BeforeClass

class DeleteConfirmationTest {
    private val presses = WireValue.Array(listOf(wire("press")))

    /** Taps Delete in a message's action sheet, as Discord sends the tap. */
    private fun tapDelete() {
        Views.reset()
        val bytes = ViewBatch().create(DELETE_NODE, "view", mapOf("accessibilityId" to wire("message.actions.delete"), "on" to presses)).bytes()
        Views.render(bytes, bytes.size)
        lateinit var frame: ByteArray
        Views.connect { frame = it }
        Views.send(Views.all(view { accessibilityId("message.actions.delete") }).single(), "press", WireValue.Record())
        SameFrame.dispatch(frame)
    }

    /** How Discord's batches bring a confirmation's views: all at once, the timestamp first, or the timestamp later. */
    private enum class Arrival { TOGETHER, TIMESTAMP_FIRST, TIMESTAMP_LATER }

    /**
     * Shows a new delete confirmation, its preview with the message's timestamp, and returns whether its primary
     * action was pressed. Each confirmation gets views of its own, as each one Discord opens does.
     */
    private fun confirmationAccepted(arrival: Arrival = Arrival.TOGETHER): Boolean {
        val modal = nextNode
        nextNode += 4
        val (action, preview, timestamp) = Triple(modal + 1, modal + 2, modal + 3)
        val pressed = mutableListOf<ByteArray>()
        Views.connect { pressed += it }
        fun ViewBatch.alert() = create(modal, "modal", emptyMap())
            .create(action, "view", mapOf("accessibilityId" to wire("alert-action:0"), "on" to presses))
            .create(preview, "view", mapOf("accessibilityId" to wire("alert-message-preview")))
        fun ViewBatch.timestamp() = create(timestamp, "text", mapOf("accessibilityId" to wire("message.timestamp:1")))
        fun render(batch: ViewBatch) = batch.bytes().let { Views.render(it, it.size) }
        Views.reset()
        when (arrival) {
            Arrival.TOGETHER -> render(ViewBatch().alert().timestamp().children(modal, listOf(action, preview)).children(preview, listOf(timestamp)))
            Arrival.TIMESTAMP_FIRST -> render(ViewBatch().timestamp().alert().children(preview, listOf(timestamp)).children(modal, listOf(action, preview)))
            Arrival.TIMESTAMP_LATER -> {
                render(ViewBatch().alert().children(modal, listOf(action, preview)))
                if (pressed.flatMap { ViewBatch.eventNodes(it, "press") }.isNotEmpty()) return false
                render(ViewBatch().timestamp().children(preview, listOf(timestamp)))
            }
        }
        return pressed.flatMap { ViewBatch.eventNodes(it, "press") } == listOf(action)
    }

    private fun withSwitch(test: () -> Unit) {
        board.set(deleteSwitch, true)
        try {
            test()
        } finally {
            board.set(deleteSwitch, false)
        }
    }

    @Test
    fun `accepts the confirmation a tap on Delete opens`() = withSwitch {
        tapDelete()
        assertTrue(confirmationAccepted())
    }

    @Test
    fun `accepts the confirmation when its timestamp comes before the alert`() = withSwitch {
        tapDelete()
        assertTrue(confirmationAccepted(Arrival.TIMESTAMP_FIRST))
    }

    @Test
    fun `accepts the confirmation once its timestamp comes in a later batch`() = withSwitch {
        tapDelete()
        assertTrue(confirmationAccepted(Arrival.TIMESTAMP_LATER))
    }

    @Test
    fun `leaves a confirmation no Delete tap opened`() = withSwitch {
        assertFalse(confirmationAccepted())
    }

    @Test
    fun `leaves a confirmation that opens three seconds after the tap or later`() = withSwitch {
        tapDelete()
        now += 2_999_999_999
        assertTrue(confirmationAccepted())
        tapDelete()
        now += 3_000_000_000
        assertFalse(confirmationAccepted())
    }

    @Test
    fun `accepts only one confirmation for one tap on Delete`() = withSwitch {
        tapDelete()
        assertTrue(confirmationAccepted())
        assertFalse(confirmationAccepted())
    }

    @Test
    fun `leaves the confirmation while the switch is off`() {
        tapDelete()
        assertFalse(confirmationAccepted())
    }

    companion object {
        private const val DELETE_NODE = 1
        private var nextNode = 10
        private var now = 1L
        private val board = SwitchBoard(read = { null }, write = { _, _ -> }, refresh = { })
        private lateinit var deleteSwitch: Switch

        @BeforeClass
        @JvmStatic
        fun install() {
            FakeDiscord.install()
            deleteSwitch = board.add("deleteWithoutConfirmation", "Chat", "Delete without confirmation", "", default = false, Applies.AT_ONCE)
                .also { deleteWithoutConfirmation(it) { now } }
        }
    }
}
