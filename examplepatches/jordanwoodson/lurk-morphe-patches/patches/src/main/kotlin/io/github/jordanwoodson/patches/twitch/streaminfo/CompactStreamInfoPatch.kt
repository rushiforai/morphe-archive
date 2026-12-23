package io.github.jordanwoodson.patches.twitch.streaminfo

import app.morphe.patcher.patch.bytecodePatch
import io.github.jordanwoodson.patches.shared.invokeStatic
import io.github.jordanwoodson.patches.shared.parameterRegister
import io.github.jordanwoodson.patches.shared.settings.Section
import io.github.jordanwoodson.patches.shared.settings.SwitchSetting
import io.github.jordanwoodson.patches.twitch.chat.twitchRNChatPatch
import io.github.jordanwoodson.patches.twitch.settings.twitchSettings
import io.github.jordanwoodson.patches.twitch.settings.twitchSettingsPatch
import io.github.jordanwoodson.patches.twitch.shared.Constants.COMPATIBILITY_TWITCH
import io.github.jordanwoodson.patches.twitch.shared.addInstructions
import io.github.jordanwoodson.patches.twitch.shared.twitchMatch

private const val STREAM_INFO_CLASS = "Lio/github/jordanwoodson/extension/shared/twitch/TwitchStreamInfo;"
private const val COMPACT = "compact_stream_info"
private const val HIDE_CATEGORY = "compact_stream_info_category"

@Suppress("unused")
val compactStreamInfoPatch = bytecodePatch(
    name = "Compact stream info",
    description = "Moves the channel buttons beside the stream title in landscape and can hide the category.",
) {
    compatibleWith(COMPATIBILITY_TWITCH)
    // The React Native theatre's bar is rearranged by chat.js (channelMetadata), the native player's here.
    dependsOn(twitchRNChatPatch, twitchSettingsPatch)
    execute {
        // The bar's views are all in the inflated layout the constructor is given, so the extension can take them
        // before the delegate does. It only rearranges them while the switch is on and the phone is in landscape.
        val method = StreamInfoBarFingerprint.twitchMatch("stream info bar").method
        method.addInstructions(0,
            invokeStatic("$STREAM_INFO_CLASS->attach(Landroid/view/View;)V", method.parameterRegister(2)))

        twitchSettings.add(
            SwitchSetting(COMPACT, "Compact stream info",
                "Moves Follow and Subscribe beside the stream title in landscape.",
                Section.INTERFACE, default = false),
            SwitchSetting(HIDE_CATEGORY, "Hide category",
                "Leaves the category line out of the bar as well, and the tags in Twitch's newer player.",
                Section.INTERFACE, default = false, parent = COMPACT),
        )
    }
}
