package io.github.jordanwoodson.patches.twitch.font

import app.morphe.patcher.patch.bytecodePatch
import io.github.jordanwoodson.patches.twitch.settings.twitchSettings
import io.github.jordanwoodson.patches.twitch.settings.twitchSettingsPatch
import io.github.jordanwoodson.patches.twitch.shared.Constants.COMPATIBILITY_TWITCH
import io.github.jordanwoodson.patches.shared.apps.appFontSettings
import io.github.jordanwoodson.patches.shared.apps.replaceTypefaces

@Suppress("unused")
val appFontPatch = bytecodePatch(
    name = "App font",
    description = "Changes the font and the emojis of the whole app, also to font files of your own.",
) {
    compatibleWith(COMPATIBILITY_TWITCH)
    dependsOn(twitchSettingsPatch)

    execute {
        replaceTypefaces()
        appFontSettings("Twitch").forEach { twitchSettings.add(it) }
    }
}
