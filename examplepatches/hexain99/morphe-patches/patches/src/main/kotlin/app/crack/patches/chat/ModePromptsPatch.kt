package app.crack.patches.chat

import app.crack.patches.palace.CHAT_PLUGIN
import app.crack.patches.palace.embedPalacePlugin
import app.crack.patches.palace.palacePatch
import app.crack.patches.shared.Constants.COMPATIBILITY_CRACK
import app.morphe.patcher.patch.patch

/**
 * Adds the user's own prompt for a chat mode to the messages of the chats on that mode.
 *
 * The feature is the Palace plugin `mode-prompts` in `crack/plugins`. The user writes a prompt for each mode in the
 * app's settings. The `chat` plugin, which this patch embeds too, puts the prompt before or
 * after the message as it is sent and takes it out of the stored message when the reply starts.
 */
@Suppress("unused")
val modePromptsPatch = patch(
    name = "Chat mode prompts",
    description = "Adds a prompt you write for each chat mode to messages sent in that mode, then removes it from the chat.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_CRACK)

    dependsOn(palacePatch)

    execute {
        embedPalacePlugin(CHAT_PLUGIN)
        embedPalacePlugin("mode-prompts")
    }
}
