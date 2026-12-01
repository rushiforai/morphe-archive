package io.github.jordanwoodson.patches.twitch.chatbars

import app.morphe.patcher.patch.bytecodePatch
import io.github.jordanwoodson.patches.shared.invokeStatic
import io.github.jordanwoodson.patches.shared.parameterRegister
import io.github.jordanwoodson.patches.shared.settings.ChoiceSetting
import io.github.jordanwoodson.patches.shared.settings.Section
import io.github.jordanwoodson.patches.shared.settings.SwitchSetting
import io.github.jordanwoodson.patches.twitch.settings.twitchSettings
import io.github.jordanwoodson.patches.twitch.settings.twitchSettingsPatch
import io.github.jordanwoodson.patches.twitch.shared.Constants.COMPATIBILITY_TWITCH
import io.github.jordanwoodson.patches.twitch.shared.addInstructions
import io.github.jordanwoodson.patches.twitch.shared.twitchMatch

private const val CHAT_BARS_CLASS = "Lio/github/jordanwoodson/extension/shared/twitch/TwitchChatBars;"
private const val HIDE_HEADER = "chat_hide_landscape_header"
private const val HIDE_INPUT = "chat_hide_input"

@Suppress("unused")
val hideChatBarsPatch = bytecodePatch(
    name = "Hide chat header and input",
    description = "Hides the native chat header in landscape and the message box in the orientations you choose.",
) {
    compatibleWith(COMPATIBILITY_TWITCH)
    dependsOn(twitchSettingsPatch)
    execute {
        // Both bars are containers of the inflated chat the constructor is given. The extension gives them no
        // height while they should be hidden, and never touches what Twitch puts in them or their visibility.
        val method = ChatViewDelegateFingerprint.twitchMatch("chat view delegate").method
        method.addInstructions(0,
            invokeStatic("$CHAT_BARS_CLASS->attach(Landroid/view/View;)V", method.parameterRegister(2)))

        twitchSettings.add(
            SwitchSetting(HIDE_HEADER, "Hide landscape chat header",
                "The \"Chat\" bar above the chat column in landscape, with its leaderboard and extension buttons.",
                Section.CHAT, default = false),
            ChoiceSetting(HIDE_INPUT, "Hide chat input",
                "The message box under native live chat, with the emote, Bits and channel points buttons beside it. " +
                    "Show it again to send a message.",
                Section.CHAT, "0", listOf("Off" to "0", "In landscape" to "1", "Always" to "2")),
        )
    }
}
