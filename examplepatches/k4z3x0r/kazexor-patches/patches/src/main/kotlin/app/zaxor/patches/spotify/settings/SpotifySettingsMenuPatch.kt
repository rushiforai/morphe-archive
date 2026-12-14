/*
 * KazeXor Patches — Copyright (C) 2026 k4z3x0r (https://github.com/k4z3x0r/kazexor-patches)
 * SPDX-License-Identifier: GPL-3.0-or-later
 *
 * Subject to GPL-3.0 Section 7(b) & 7(c) additional terms in NOTICE:
 * Any redistribution, fork, or derivative work MUST preserve this notice
 * and visibly credit https://github.com/k4z3x0r/kazexor-patches.
 */
// patches/src/main/kotlin/app/zaxor/patches/spotify/settings/SpotifySettingsMenuPatch.kt
// Kotlin / Morphe Patcher 2.7 / Base Spotify X0R Aurora v5.1 Control Hub, Lifecycle Bridge & Deep-Link

package app.zaxor.patches.spotify.settings

import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.document
import app.morphe.patcher.patch.patch
import app.morphe.patcher.patch.stringOption
import app.zaxor.patches.spotify.shared.SpotifyConstants.CATEGORY_SETTINGS
import app.zaxor.patches.spotify.shared.SpotifyConstants.COMPATIBILITY_SPOTIFY
import app.zaxor.patches.spotify.shared.SpotifyConstants.EXTENSION_FILE
import app.zaxor.patches.spotify.shared.SpotifyConstants.SETTINGS_ACTIVITY_NAME
import app.zaxor.patches.spotify.shared.SpotifyFeatureId
import app.zaxor.patches.spotify.shared.applySpotifyDefault
import app.zaxor.patches.spotify.shared.ensureSpotifyApplicationOnCreateHooked
import app.zaxor.patches.spotify.shared.markSpotifyFeatureApplied
import app.zaxor.patches.spotify.shared.spotifyEl
import org.w3c.dom.Element

private val spotifyDefaultLanguageOption = stringOption(
    key = "defaultLanguage",
    default = "auto",
    values = mapOf(
        "Auto (Follow System)" to "auto",
        "Tiếng Việt" to "vi",
        "English" to "en",
    ),
    title = "Default settings language",
    description = "Initial language for the Spotify Aurora in-app Aurora v6.0 control hub (switchable live anytime).",
    required = true,
) { it in setOf("auto", "vi", "en") }

@Suppress("unused")
val spotifySettingsMenuPatch = patch(
    name = "Spotify Aurora Settings Hub",
    description = "Installs the in-app Aurora v6.0 Spatial Glass Control Hub, 1-tap Restart Spotify button, draggable floating Aurora pill, CrashGuard Safe Mode, redacted diagnostics, .kxprof backup, and live isApplied feature registry for Spotify.",
    default = true,
) {
    category(CATEGORY_SETTINGS)
    compatibleWith(COMPATIBILITY_SPOTIFY)
    extendWith(EXTENSION_FILE)
    spotifyDefaultLanguageOption()

    execute {
        ensureSpotifyApplicationOnCreateHooked()
        applySpotifyDefault("sp_language", spotifyDefaultLanguageOption.value ?: "auto")
        markSpotifyFeatureApplied(SpotifyFeatureId.X0R_SETTINGS_HUB)

        document("AndroidManifest.xml").use { manifest ->
            val application = manifest.getElementsByTagName("application").item(0) as? Element
                ?: throw PatchException("Spotify: AndroidManifest.xml missing <application> element")

            val activities = application.getElementsByTagName("activity")
            var settingsExists = false
            var mainActivityEl: Element? = null
            for (i in 0 until activities.length) {
                val el = activities.item(i) as? Element ?: continue
                val name = el.getAttribute("android:name")
                if (name == SETTINGS_ACTIVITY_NAME) settingsExists = true
                if (name == "com.spotify.music.MainActivity" || name == "com.spotify.music.SpotifyMainActivity") {
                    if (mainActivityEl == null) mainActivityEl = el
                }
            }

            if (!settingsExists) {
                application.appendChild(
                    manifest.spotifyEl(
                        "activity",
                        "android:name" to SETTINGS_ACTIVITY_NAME,
                        "android:exported" to "true",
                        "android:label" to "Spotify Aurora",
                        "android:theme" to "@android:style/Theme.Translucent.NoTitleBar",
                        "android:configChanges" to "orientation|screenSize|uiMode",
                        children = listOf(
                            manifest.spotifyEl(
                                "intent-filter",
                                children = listOf(
                                    manifest.spotifyEl("action", "android:name" to "android.intent.action.VIEW"),
                                    manifest.spotifyEl("category", "android:name" to "android.intent.category.DEFAULT"),
                                    manifest.spotifyEl("category", "android:name" to "android.intent.category.BROWSABLE"),
                                    manifest.spotifyEl(
                                        "data",
                                        "android:scheme" to "zaxor-spotify",
                                        "android:host" to "settings",
                                    ),
                                ),
                            ),
                        ),
                    ),
                )
            }
        }
    }
}
