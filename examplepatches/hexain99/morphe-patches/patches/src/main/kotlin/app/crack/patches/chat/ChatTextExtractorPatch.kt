package app.crack.patches.chat

import app.crack.patches.palace.embedPalacePlugin
import app.crack.patches.palace.palacePatch
import app.crack.patches.shared.Constants.COMPATIBILITY_CRACK
import app.morphe.patcher.patch.patch

/**
 * Saves a story chat's messages as text files.
 *
 * Crack's application logic is JavaScript, so the feature is the Palace plugin
 * `chat-text-extractor` in `crack/plugins`. This patch embeds it. The bridge method it saves
 * with (`saveTextToDownloads`) is part of the Palace extension.
 */
@Suppress("unused")
val chatTextExtractorPatch = patch(
    name = "Extract chat text",
    description = "Adds \"대화 텍스트 추출\" to story chat settings to save chats as txt files.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_CRACK)

    dependsOn(palacePatch)

    execute {
        embedPalacePlugin("chat-text-extractor")
    }
}
