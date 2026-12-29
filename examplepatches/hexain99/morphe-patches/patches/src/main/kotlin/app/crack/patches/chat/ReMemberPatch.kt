package app.crack.patches.chat

import app.crack.patches.palace.AI_PLUGIN
import app.crack.patches.palace.CHAT_PLUGIN
import app.crack.patches.palace.embedPalacePlugin
import app.crack.patches.palace.palacePatch
import app.crack.patches.shared.Constants.COMPATIBILITY_CRACK
import app.morphe.patcher.patch.patch

/**
 * Puts a story chat's long-term memories to use and rewrites the rest of its summary memory.
 *
 * The feature is the Palace plugin `re-member` in `crack/plugins`, a port of the userscript Crack RE-Member. The `chat`
 * plugin, which this patch embeds too, puts the memories the player picked into the message, or those a message calls for
 * by its words into the chat's last reply until the answer starts, and tells the plugin when Crack has summarized the chat. A text model of one of the `ai` plugin's
 * connections then writes the short-term, relationship, and goal cards anew. The plugin stores them only while Crack
 * takes changes for free. Both are off until the user turns them on, for every story chat or for one.
 */
@Suppress("unused")
val reMemberPatch = patch(
    name = "RE-Member",
    description = "Gives the AI the long-term memories that fit your message, and uses your AI connection to rewrite Crack's chat summaries. Off by default.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_CRACK)
    category("Long-term memory")

    dependsOn(palacePatch)

    execute {
        embedPalacePlugin(AI_PLUGIN)
        embedPalacePlugin(CHAT_PLUGIN)
        embedPalacePlugin("re-member")
    }
}
