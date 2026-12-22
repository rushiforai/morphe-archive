package app.crack.patches.chat

import app.crack.patches.palace.embedPalacePlugin
import app.crack.patches.palace.palacePatch
import app.crack.patches.shared.Constants.COMPATIBILITY_CRACK
import app.morphe.patcher.patch.patch

/**
 * Numbers the turns in story chats.
 *
 * Crack's application logic is JavaScript, so the feature is the Palace plugin
 * `chat-turn-numbers` in `crack/plugins`. This patch embeds it.
 */
@Suppress("unused")
val chatTurnNumbersPatch = patch(
    name = "Number chat turns",
    description = "Shows the turn number at the bottom of each reply in story chats.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_CRACK)

    dependsOn(palacePatch)

    execute {
        embedPalacePlugin("chat-turn-numbers")
    }
}
