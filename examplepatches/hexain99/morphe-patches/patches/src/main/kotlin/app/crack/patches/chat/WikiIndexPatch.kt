package app.crack.patches.chat

import app.crack.patches.palace.CHAT_PLUGIN
import app.crack.patches.palace.embedPalacePlugin
import app.crack.patches.palace.palacePatch
import app.crack.patches.shared.Constants.COMPATIBILITY_CRACK
import app.morphe.patcher.patch.patch

/**
 * Gives the AI of a story chat the parts of the story's own wiki that fit the user's message.
 *
 * The feature is the Palace plugin `wiki-index` in `crack/plugins`. The user turns it on per chat. The
 * plugin picks the wiki text. The `chat` plugin, which this patch embeds too, adds it to the chat's last
 * reply just before a message is sent and takes it out once the story starts its answer.
 */
@Suppress("unused")
val wikiIndexPatch = patch(
    name = "Wiki index",
    description = "Gives the AI the parts of a story's wiki that fit your message, in the chats where you turn it on.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_CRACK)

    dependsOn(palacePatch)

    execute {
        embedPalacePlugin(CHAT_PLUGIN)
        embedPalacePlugin("wiki-index")
    }
}
