package io.github.jordanwoodson.patches.kick.chat

import app.morphe.patcher.patch.bytecodePatch
import io.github.jordanwoodson.patches.kick.settings.kickSettings
import io.github.jordanwoodson.patches.kick.shared.Constants.COMPATIBILITY_KICK
import io.github.jordanwoodson.patches.shared.settings.ChoiceSetting
import io.github.jordanwoodson.patches.shared.settings.Section

@Suppress("unused")
val chatFontPatch = bytecodePatch(
    name = "Chat font",
    description = "Changes the font of chat messages.",
) {
    compatibleWith(COMPATIBILITY_KICK)
    dependsOn(kickChatPagePatch)

    execute {
        // The chat page sets one font for the whole page (html, body: Inter); KickChat's page script replaces it
        // with the chosen family, all of which Android itself has, or with a font file someone picked (chat-page.js).
        kickSettings.add(
            ChoiceSetting("chat_font", "Chat font",
                "The font of chat messages. Your own can be a TTF, OTF or WOFF file of up to 16 MB, also one with " +
                    "emojis. Applies to chats opened afterwards.", Section.CHAT, "0",
                listOf("Kick's font" to "0", "Phone's font" to "1", "Condensed" to "2", "Serif" to "3",
                    "Monospace" to "4", "Your own font file" to "5"), fontFile = "5"),
        )
    }
}
