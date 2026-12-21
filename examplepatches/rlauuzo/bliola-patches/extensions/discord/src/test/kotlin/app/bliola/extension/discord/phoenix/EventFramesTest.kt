// SPDX-License-Identifier: AGPL-3.0-or-later

package app.bliola.extension.discord.phoenix

import kotlin.test.Test
import kotlin.test.assertContentEquals
import kotlin.test.assertNull

class EventFramesTest {
    private val event = byteArrayOf(3, 10)
    private val otherEvent = byteArrayOf(3, 11, 12)
    private val viewInput = byteArrayOf(0, 0, 0, 0, 1, 1)

    /** A press of [node]: the view input header, the node, the event and its value. */
    private fun press(node: Int) = viewInput + byteArrayOf(node.toByte(), 0, 0, 0, 5, 0, 9)

    private fun batch(vararg elements: ByteArray) =
        byteArrayOf(4) + ByteArray(15) + elements.flatMap { byteArrayOf(it.size.toByte(), 0, 0, 0).asList() + it.asList() }

    @Test
    fun `edits the events of a batch in place`() {
        val edited = editEvents(batch(event, viewInput, otherEvent)) { if (it contentEquals event) byteArrayOf(3, 20, 21, 22) else it }

        assertContentEquals(batch(byteArrayOf(3, 20, 21, 22), viewInput, otherEvent), edited)
    }

    @Test
    fun `drops an event and keeps the rest of its batch`() =
        assertContentEquals(batch(viewInput, otherEvent), editEvents(batch(event, viewInput, otherEvent)) { it.takeUnless { it contentEquals event } })

    @Test
    fun `leaves nothing of a batch whose events are all dropped`() = assertNull(editEvents(batch(event, otherEvent)) { null })

    @Test
    fun `edits an event outside a batch`() = assertNull(editEvents(event) { null })

    @Test
    fun `sends a view input to a second view too, right before it in its batch`() =
        assertContentEquals(batch(event, press(9), press(7), otherEvent), alsoSend(batch(event, press(7), otherEvent), target = 7, also = 9))

    @Test
    fun `puts a lone view input and its copy in a batch`() = assertContentEquals(batch(press(9), press(7)), alsoSend(press(7), target = 7, also = 9))

    @Test
    fun `leaves a frame without a view input for the view`() {
        val frame = batch(event, press(8))
        assertContentEquals(frame, alsoSend(frame, target = 7, also = 9))
    }

    // Discord dispatches an empty frame to run Phoenix again after a failed turn.
    @Test
    fun `passes on frames without events`() {
        assertContentEquals(byteArrayOf(), editEvents(byteArrayOf()) { null })
        assertContentEquals(viewInput, editEvents(viewInput) { null })
    }
}
