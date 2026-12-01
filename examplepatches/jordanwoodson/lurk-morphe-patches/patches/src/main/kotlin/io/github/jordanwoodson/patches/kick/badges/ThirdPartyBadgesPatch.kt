package io.github.jordanwoodson.patches.kick.badges

import app.morphe.patcher.patch.bytecodePatch
import io.github.jordanwoodson.patches.kick.chat.kickChatPagePatch
import io.github.jordanwoodson.patches.kick.chat.kickHttpPatch
import io.github.jordanwoodson.patches.kick.settings.kickSettings
import io.github.jordanwoodson.patches.kick.shared.Constants.COMPATIBILITY_KICK
import io.github.jordanwoodson.patches.shared.settings.Section
import io.github.jordanwoodson.patches.shared.settings.SwitchSetting

@Suppress("unused")
val thirdPartyBadgesPatch = bytecodePatch(
    name = "Third-party badges",
    description = "Shows 7TV badges beside chatters' names. 7TV receives the channel owner's ID.",
) {
    compatibleWith(COMPATIBILITY_KICK)
    // The chat page script draws the badges; KickHttp reads the channel's owner from Kick's own channel responses.
    dependsOn(kickChatPagePatch, kickHttpPatch)

    execute {
        kickSettings.add(
            SwitchSetting(
                "badges_7tv",
                "7TV badges",
                "Shows 7TV badges beside chatters' names. A connection to 7TV shares the channel ID while chat is " +
                    "open.",
                Section.CHAT,
                default = false,
                // KickHttp, which learns the channel's owner, is added to Kick's HTTP clients when they are built.
                restart = true,
            ),
        )
    }
}
