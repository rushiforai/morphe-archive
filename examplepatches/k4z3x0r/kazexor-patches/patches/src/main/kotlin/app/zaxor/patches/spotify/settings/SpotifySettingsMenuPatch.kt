// patches/src/main/kotlin/app/zaxor/patches/spotify/settings/SpotifySettingsMenuPatch.kt
// Kotlin / Morphe Patcher 2.7 (JVM 11, Android API 26) / Base Spotify X0R bilingual Control Hub Activity

package app.zaxor.patches.spotify.settings

import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.document
import app.morphe.patcher.patch.patch
import app.morphe.patcher.patch.stringOption
import app.zaxor.patches.spotify.shared.SpotifyConstants.CATEGORY_SETTINGS
import app.zaxor.patches.spotify.shared.SpotifyConstants.COMPATIBILITY_SPOTIFY
import app.zaxor.patches.spotify.shared.SpotifyConstants.EXTENSION_FILE
import app.zaxor.patches.spotify.shared.SpotifyConstants.SETTINGS_ACTIVITY_NAME
import app.zaxor.patches.spotify.shared.applySpotifyDefault
import app.zaxor.patches.spotify.shared.ensureSpotifyLifecycleHooked
import app.zaxor.patches.spotify.shared.spEl
import org.w3c.dom.Element

private val settingsLanguageOption = stringOption(
    key = "defaultLanguage",
    default = "auto",
    values = mapOf(
        "Auto (Follow System)" to "auto",
        "Tiếng Việt" to "vi",
        "Türkçe" to "tr",
        "English" to "en",
    ),
    title = "Default settings language",
    description = "Initial language for the Spotify X0R in-app control hub (switchable live anytime).",
    required = true,
) { it in setOf("auto", "vi", "tr", "en") }

/**
 * Base settings hub patch for Spotify X0R. Wires Application + Activity lifecycle hooks,
 * registers the internal (non-exported) translucent Control Hub Activity launched via dynamic
 * shortcut or floating `X0R` pill, and configures the initial bilingual UI language.
 */
@Suppress("unused")
val spotifySettingsMenuPatch = patch(
    name = "Settings menu",
    description = "Adds the bilingual (Vietnamese/English) 'Spotify X0R' control hub accessible via launcher shortcut and floating X0R pill with live ON/OFF switches, search, presets, Audio Studio EQ, Sleep Timer, Trash Bin, Stats, Diagnostics, and JSON Backup.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_SPOTIFY)
    category(CATEGORY_SETTINGS)
    extendWith(EXTENSION_FILE)
    settingsLanguageOption()

    execute {
        ensureSpotifyLifecycleHooked()
        applySpotifyDefault("sp_language", settingsLanguageOption.value ?: "auto")

        document("AndroidManifest.xml").use { manifest ->
            val application = manifest.getElementsByTagName("application").item(0) as? Element
                ?: throw PatchException("Spotify: AndroidManifest.xml missing <application> element.")
            val activities = application.getElementsByTagName("activity")
            val exists = (0 until activities.length).any {
                (activities.item(it) as? Element)?.getAttribute("android:name") == SETTINGS_ACTIVITY_NAME
            }
            if (!exists) {
                application.appendChild(
                    manifest.spEl(
                        "activity",
                        "android:name" to SETTINGS_ACTIVITY_NAME,
                        "android:exported" to "false",
                        "android:label" to "Spotify X0R",
                        "android:theme" to "@android:style/Theme.Translucent.NoTitleBar",
                        "android:configChanges" to "orientation|screenSize|uiMode",
                    ),
                )
            }
        }
    }
}
