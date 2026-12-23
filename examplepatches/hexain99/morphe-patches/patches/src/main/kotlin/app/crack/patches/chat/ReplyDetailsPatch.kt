package app.crack.patches.chat

import app.crack.patches.palace.embedPalacePlugin
import app.crack.patches.palace.palacePatch
import app.crack.patches.shared.Constants.COMPATIBILITY_CRACK
import app.morphe.patcher.patch.patch

/**
 * Labels the replies in story chats with their turn number, length, time, and cost. It is on in every story chat until
 * the user turns it off for that chat from the chat's settings screen.
 *
 * Crack's application logic is JavaScript, so the feature is the Palace plugin
 * `reply-details` in `crack/plugins`. This patch embeds it.
 */
@Suppress("unused")
val replyDetailsPatch = patch(
    name = "Show reply details",
    description = "Shows the turn number, letter count, time, and crackers spent under each reply in story chats. On by default, with a switch per chat.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_CRACK)

    dependsOn(palacePatch)

    execute {
        embedPalacePlugin("reply-details")
    }
}
