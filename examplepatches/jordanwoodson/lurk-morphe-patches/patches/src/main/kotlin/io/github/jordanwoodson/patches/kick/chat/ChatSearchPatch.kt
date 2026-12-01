package io.github.jordanwoodson.patches.kick.chat

import app.morphe.patcher.patch.bytecodePatch
import io.github.jordanwoodson.patches.kick.settings.kickSettings
import io.github.jordanwoodson.patches.kick.shared.Constants.COMPATIBILITY_KICK
import io.github.jordanwoodson.patches.shared.settings.Section
import io.github.jordanwoodson.patches.shared.settings.SwitchSetting

@Suppress("unused")
val chatSearchPatch = bytecodePatch(
    name = "Chat search",
    description = "Filters messages in the current chat by word or username.",
) {
    compatibleWith(COMPATIBILITY_KICK)
    dependsOn(kickChatPagePatch)

    execute {
        // KickChat's page script adds the button and filters the page's chat lines (chat-page.js, search).
        kickSettings.add(
            SwitchSetting("chat_search", "Chat search",
                "A search button in chat that shows only the messages from or containing what you type. Applies to " +
                    "chats opened afterwards.", Section.CHAT, default = false),
        )
    }
}
