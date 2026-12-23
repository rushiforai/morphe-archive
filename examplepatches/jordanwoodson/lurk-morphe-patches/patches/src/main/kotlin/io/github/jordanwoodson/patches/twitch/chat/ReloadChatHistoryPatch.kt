package io.github.jordanwoodson.patches.twitch.chat

import app.morphe.patcher.patch.bytecodePatch
import io.github.jordanwoodson.patches.shared.settings.Section
import io.github.jordanwoodson.patches.shared.settings.SwitchSetting
import io.github.jordanwoodson.patches.twitch.settings.twitchSettings
import io.github.jordanwoodson.patches.twitch.settings.twitchSettingsPatch
import io.github.jordanwoodson.patches.twitch.shared.Constants.COMPATIBILITY_TWITCH
import io.github.jordanwoodson.patches.twitch.shared.twitchHermes
import io.github.jordanwoodson.patches.twitch.shared.twitchHermesPatch

@Suppress("unused")
val reloadChatHistoryPatch = bytecodePatch(
    name = "Reload chat history",
    description = "Loads recent messages again each time a chat opens, so an offline channel's chat stays complete.",
) {
    compatibleWith(COMPATIBILITY_TWITCH)
    dependsOn(twitchSettingsPatch, twitchHermesPatch)
    execute {
        twitchHermes.reloadChatHistory()
        twitchSettings.add(SwitchSetting(RELOAD_CHAT_HISTORY, "Reload chat history",
            "Load recent messages again each time you open a chat. Twitch shows the list from the first time, so an " +
                "offline channel's chat misses messages after you leave its Chat section and come back.",
            Section.CHAT, restart = true))
    }
}
