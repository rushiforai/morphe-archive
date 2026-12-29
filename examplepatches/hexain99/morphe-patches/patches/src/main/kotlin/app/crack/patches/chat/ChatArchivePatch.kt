package app.crack.patches.chat

import app.crack.patches.palace.embedPalacePlugin
import app.crack.patches.palace.palacePatch
import app.crack.patches.shared.Constants.COMPATIBILITY_CRACK
import app.morphe.patcher.patch.patch

/**
 * Saves a chat as one HTML file that any browser reads and edits.
 *
 * Crack's application logic is JavaScript, so the feature is the Palace plugin `chat-archive` in
 * `crack/plugins`. This patch embeds it. The bridge methods it saves with (`appendFile`,
 * `moveFileToDownloads`, `openFile`, and `shareFile`) are part of the Palace extension.
 */
@Suppress("unused")
val chatArchivePatch = patch(
    name = "C4 · Crack Chat arChiving Cabinet",
    description = "A port of the C4 userscript. Adds \"대화 HTML로 보관\" to chat settings to save a chat, " +
        "with its pictures and memory, as an HTML file that reads offline.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_CRACK)

    dependsOn(palacePatch)

    execute {
        embedPalacePlugin("chat-archive")
    }
}
