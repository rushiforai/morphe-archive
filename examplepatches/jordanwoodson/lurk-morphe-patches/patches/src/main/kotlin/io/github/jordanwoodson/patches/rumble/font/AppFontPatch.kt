package io.github.jordanwoodson.patches.rumble.font

import app.morphe.patcher.patch.bytecodePatch
import io.github.jordanwoodson.patches.rumble.settings.rumbleSettings
import io.github.jordanwoodson.patches.rumble.settings.settingsPatch
import io.github.jordanwoodson.patches.rumble.shared.Constants.COMPATIBILITY_RUMBLE
import io.github.jordanwoodson.patches.shared.apps.appFontSettings
import io.github.jordanwoodson.patches.shared.apps.replaceTypefaces

@Suppress("unused")
val appFontPatch = bytecodePatch(
    name = "App font",
    description = "Changes the font and the emojis of the whole app, also to font files of your own.",
) {
    compatibleWith(COMPATIBILITY_RUMBLE)
    dependsOn(settingsPatch)

    execute {
        replaceTypefaces()
        appFontSettings("Rumble").forEach { rumbleSettings.add(it) }
    }
}
