package io.github.jordanwoodson.patches.twitch.streaminfo

import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.bytecodePatch
import io.github.jordanwoodson.patches.shared.Locators
import io.github.jordanwoodson.patches.shared.argumentRegister
import io.github.jordanwoodson.patches.shared.invokeStatic
import io.github.jordanwoodson.patches.shared.settings.ChoiceSetting
import io.github.jordanwoodson.patches.shared.settings.Section
import io.github.jordanwoodson.patches.shared.settings.SwitchSetting
import io.github.jordanwoodson.patches.twitch.settings.twitchSettings
import io.github.jordanwoodson.patches.twitch.settings.twitchSettingsPatch
import io.github.jordanwoodson.patches.twitch.shared.Constants.COMPATIBILITY_TWITCH
import io.github.jordanwoodson.patches.twitch.shared.addInstructions
import io.github.jordanwoodson.patches.twitch.shared.twitchMatch

private const val CHANNEL_BUTTONS = "Lio/github/jordanwoodson/extension/shared/twitch/TwitchChannelButtons;"

/** The names the extension tells the buttons apart by, and how many button objects have each. */
private val BUTTON_NAMES = mapOf(
    "FollowButton" to 2,  // one in the bar's row, one in chat's header
    "UnfollowIconButton" to 1,
    "PersonalizedNotificationsIconButton" to 1,
    "LiveOnlyNotificationsIconButton" to 1,
    "AllNotificationsIconButton" to 1,
    "NoneNotificationsIconButton" to 1,
)

@Suppress("unused")
val hideChannelButtonsPatch = bytecodePatch(
    name = "Hide follow and notification buttons",
    description = "Can hide the Follow, Following and notification buttons under the player.",
) {
    compatibleWith(COMPATIBILITY_TWITCH)
    dependsOn(twitchSettingsPatch)

    execute {
        // The extension knows a button by what its toString returns, so each name has to be there still.
        BUTTON_NAMES.forEach { (name, expected) ->
            val found = channelButtonFingerprint(name).matchAllOrNull().orEmpty()
            if (found.size != expected) {
                throw PatchException("Twitch: expected $expected channel button(s) named $name, found ${found.size}")
            }
            found.map { it.classDef.type }.sorted().forEachIndexed { number, type ->
                Locators.record("twitch.channel_buttons.${name.lowercase()}_${number + 1}", type)
            }
        }

        // Both rows are drawn from a state object that is made with the list of its buttons: the list is
        // filtered as the object is made, before anything reads it.
        listOf(
            Triple(StreamInfoButtonsFingerprint, "stream info buttons", "Ljava/util/ArrayList;"),
            Triple(ChatHeaderButtonsFingerprint, "chat header buttons", "Ljava/util/List;"),
        ).forEach { (fingerprint, what, list) ->
            val state = fingerprint.twitchMatch(what).classDef
            val constructor = state.methods.singleOrNull { it.name == "<init>" }
                ?: throw PatchException("Twitch: the $what state has more than one constructor")
            constructor.apply {
                val buttons = argumentRegister(0, list)
                addInstructions(0, """
                    ${invokeStatic("$CHANNEL_BUTTONS->visible($list)$list", buttons)}
                    move-result-object v$buttons
                """)
            }
        }

        twitchSettings.add(
            ChoiceSetting("hide_follow_button", "Hide follow button",
                "Leaves the Follow button, and the heart that unfollows, out of the stream info under the " +
                    "player and out of chat's header. A channel's profile keeps its button.",
                Section.INTERFACE, "0",
                listOf("Twitch's default (shown)" to "0", "On channels you follow" to "1", "Always" to "2")),
            SwitchSetting("hide_notification_button", "Hide notification button",
                "Leaves the notification bell out of the stream info under the player.",
                Section.INTERFACE, default = false),
        )
    }
}
