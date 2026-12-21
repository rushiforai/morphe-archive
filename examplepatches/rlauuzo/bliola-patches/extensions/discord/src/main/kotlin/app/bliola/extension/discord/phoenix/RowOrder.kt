// SPDX-License-Identifier: AGPL-3.0-or-later

package app.bliola.extension.discord.phoenix

import app.reseam.discord.phoenix.ui.View
import app.reseam.discord.phoenix.ui.Views
import app.reseam.discord.phoenix.ui.accessibilityId
import app.reseam.discord.phoenix.ui.view

/** Draws copied views after a view of their list. phoenix-runtime puts every copy at the end. */
internal object RowOrder {
    private class Move(val after: Int, val copies: List<String>)

    // Rendering and the features that copy views both run on the guest's thread.
    private var move: Move? = null

    /** From [Views.append] on [after]'s list: draws the copies with the ids [copies], in that order, after [after]. */
    fun moveAfter(after: View, vararg copies: String) {
        move = Move(after.id, copies.asList())
    }

    /** Adds the order to the rendered [ops], until the copies are gone. */
    fun apply(ops: ByteArray): ByteArray {
        val wanted = move ?: return ops
        val copies = wanted.copies.flatMap { id -> Views.all(view { accessibilityId(id) }) }
        val list = copies.firstOrNull()?.parent
        if (list == null) {
            move = null
            return ops
        }
        val moved = copies.map { it.id }
        val others = list.children.map { it.id } - moved.toSet()
        val at = others.indexOf(wanted.after) + 1
        if (at == 0) return ops
        // The later of two child lists for one view wins, as it does for phoenix-runtime's own.
        return ops + ViewOrder.children(list.id, others.take(at) + moved + others.drop(at))
    }
}
