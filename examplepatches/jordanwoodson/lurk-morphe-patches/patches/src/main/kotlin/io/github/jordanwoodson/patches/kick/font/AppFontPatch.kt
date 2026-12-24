package io.github.jordanwoodson.patches.kick.font

import app.morphe.patcher.patch.bytecodePatch
import io.github.jordanwoodson.patches.kick.settings.kickSettings
import io.github.jordanwoodson.patches.kick.settings.kickSettingsPatch
import io.github.jordanwoodson.patches.kick.shared.Constants.COMPATIBILITY_KICK
import io.github.jordanwoodson.patches.shared.apps.appFontSettings
import io.github.jordanwoodson.patches.shared.apps.markIconFonts
import io.github.jordanwoodson.patches.shared.apps.replaceTypefaces

@Suppress("unused")
val appFontPatch = bytecodePatch(
    name = "App font",
    description = "Changes the font and the emojis of the whole app, also to font files of your own.",
) {
    compatibleWith(COMPATIBILITY_KICK)
    dependsOn(kickSettingsPatch)

    execute {
        // Insider's own dialogs draw icons with a font.
        replaceTypefaces("Lcom/useinsider/")
        markIconFonts()
        appFontSettings("Kick", " Chat font is for chat messages.").forEach { kickSettings.add(it) }
    }
}
