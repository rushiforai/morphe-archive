package app.morphe.patches.xphero

import app.morphe.patches.xphero.shared.Constants.XP_HERO
import app.morphe.patcher.patch.rawResourcePatch

/**
 * Independent S-ticket cost editor. Can now be selected in either order
 * alongside the ticket-refill patch because XP134TicketEditor verifies
 * the complete original Unity file after normalizing all known edits.
 */
@Suppress("unused")
val xpHeroFreeSTicketRolls = rawResourcePatch(
    name = "XP Hero | Free S-Ticket Rolls",
    description = "Experimental: make S-Ticket rolls cost 0 in XP Hero 26.2.0.",
    default = false,
) {
    compatibleWith(XP_HERO)
    execute {
        val v291 = get(XP134TicketEditor.REMOTE_29_1)
        val v29 = get(XP134TicketEditor.REMOTE_29)
        val v272 = get(XP134TicketEditor.REMOTE_27_2)
        val v27 = get(XP134TicketEditor.REMOTE_27)
        val file = when {
            v291.isFile -> v291
            v29.isFile -> v29
            v272.isFile -> v272
            v27.isFile -> v27
            else -> get(XP134TicketEditor.REMOTE)
        }
        file.writeBytes(XP134TicketEditor.sTicket(file.readBytes()))
    }
}
