package app.voidhack.patches.applemusic.lyrics

import app.morphe.patcher.patch.bytecodePatch
import app.voidhack.patches.applemusic.shared.appleMusicLyricsExtension
import app.voidhack.patches.applemusic.shared.appleMusicSettingsPatch
import app.voidhack.patches.applemusic.shared.enableSettingsEntry
import app.voidhack.patches.applemusic.shared.settingsStrings

private val lyricsSettingsResources = settingsStrings("lyrics", "voidhack_lrclib_lyrics")

internal val lyricsSettingsPatch = bytecodePatch {
    dependsOn(appleMusicLyricsExtension)

    dependsOn(lyricsSettingsResources, appleMusicSettingsPatch)

    execute {
        enableSettingsEntry("lyrics")
        preserveLargerTextPreference()
    }
}
