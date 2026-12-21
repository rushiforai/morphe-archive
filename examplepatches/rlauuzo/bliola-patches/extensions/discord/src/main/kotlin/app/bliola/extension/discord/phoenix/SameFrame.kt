// SPDX-License-Identifier: AGPL-3.0-or-later

package app.bliola.extension.discord.phoenix

import app.reseam.discord.phoenix.ui.View
import app.reseam.discord.phoenix.ui.Views

/**
 * Lets a view handler have Phoenix handle an event on a second view in the same frame as the one it handles. An
 * event a handler sends with [Views.send] arrives in a later frame, after Phoenix has rendered the first.
 */
internal object SameFrame {
    // Handlers and the dispatch both run on the guest's thread.
    private var also: Pair<Int, Int>? = null

    /** From a handler of [target]'s event: Phoenix gets that event on [view] too, right before [target]'s. */
    fun alsoSend(target: View, view: View) {
        also = target.id to view.id
    }

    /** Runs the handlers on view input [frame] and returns what Phoenix gets, or null when nothing is left. */
    fun dispatch(frame: ByteArray): ByteArray? {
        val dispatched = Views.dispatch(frame)
        val (target, view) = also ?: return dispatched
        also = null
        return dispatched?.let { alsoSend(it, target, view) }
    }
}
