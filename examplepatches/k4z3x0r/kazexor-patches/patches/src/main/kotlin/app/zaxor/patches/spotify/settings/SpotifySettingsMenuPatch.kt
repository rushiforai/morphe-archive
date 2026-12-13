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
import app.zaxor.patches.spotify.shared.hookRemoteConfigBooleanFlags
import app.zaxor.patches.spotify.shared.markSpotifyFeatureApplied
import app.zaxor.patches.spotify.shared.spotifyEl
import org.w3c.dom.Element

private val SPOTIFY_LAB_KARAOKE_FLAGS = listOf(
    "enable_vocal_removal",
    "enable_vocal_removal_mask_v2",
)

private val SPOTIFY_LAB_TRANSCRIPT_PIP_FLAGS = listOf(
    "enable_transcript_npv",
    "enable_transcript_translation",
    "enable_podcast_chapter_transcripts",
    "enable_pip_setting",
    "enable_video_quality_setting",
    "enable_video_selection_sheet",
)

private val SPOTIFY_LAB_PLAYBACK_UX_FLAGS = listOf(
    "enable_speed_control_page",
    "enable_speed_control_popup_page",
    "enable_speed_shortcuts_v2",
    "enable_sleeptimer_fade_out",
    "enable_queue_peek_on_add",
    "enable_queued_badge",
    "enable_equalizer",
)

private val SPOTIFY_LAB_DJ_CAR_FLAGS = listOf(
    "enable_dj_persona_v2",
    "enable_dj_voice_commentary_setting",
    "enable_lossless_signifiers_when_car_is_connected",
)

private val spotifyDefaultLanguageOption = stringOption(
    key = "defaultLanguage",
    default = "auto",
    values = mapOf(
        "Auto (Follow System)" to "auto",
        "Tiếng Việt" to "vi",
        "English" to "en",
    ),
    title = "Default settings language",
    description = "Initial language for the Spotify Aurora in-app Aurora v5.1 control hub (switchable live anytime).",
    required = true,
) { it in setOf("auto", "vi", "en") }

@Suppress("unused")
val spotifySettingsMenuPatch = patch(
    name = "Spotify Aurora Settings Hub",
    description = "Installs the in-app Aurora v5.1 Spatial Glass Control Hub, draggable floating Aurora pill, CrashGuard Safe Mode, redacted diagnostics, .kxprof backup, and live isApplied feature registry for Spotify.",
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
        hookRemoteConfigBooleanFlags(
            flagKeys = SPOTIFY_LAB_KARAOKE_FLAGS,
            predicateMethod = "isLabKaraokeVocalRemovalEnabled",
            forceTrue = true,
            requireAtLeast = 1,
            labelPrefix = "zx_lab_karaoke",
        )
        hookRemoteConfigBooleanFlags(
            flagKeys = SPOTIFY_LAB_TRANSCRIPT_PIP_FLAGS,
            predicateMethod = "isLabTranscriptAndPipEnabled",
            forceTrue = true,
            requireAtLeast = 4,
            labelPrefix = "zx_lab_txpip",
        )
        hookRemoteConfigBooleanFlags(
            flagKeys = SPOTIFY_LAB_PLAYBACK_UX_FLAGS,
            predicateMethod = "isLabPlaybackUxEnabled",
            forceTrue = true,
            requireAtLeast = 5,
            labelPrefix = "zx_lab_playux",
        )
        hookRemoteConfigBooleanFlags(
            flagKeys = SPOTIFY_LAB_DJ_CAR_FLAGS,
            predicateMethod = "isLabDjAndCarSignifiersEnabled",
            forceTrue = true,
            requireAtLeast = 2,
            labelPrefix = "zx_lab_djcar",
        )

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
                        "android:exported" to "false",
                        "android:label" to "Spotify Aurora",
                        "android:theme" to "@android:style/Theme.Translucent.NoTitleBar",
                        "android:configChanges" to "orientation|screenSize|uiMode",
                    ),
                )
            }

            if (mainActivityEl != null) {
                val hasFilter = (0 until mainActivityEl.childNodes.length).any { idx ->
                    val n = mainActivityEl.childNodes.item(idx) as? Element ?: return@any false
                    if (n.tagName != "intent-filter") return@any false
                    val dataNodes = n.getElementsByTagName("data")
                    (0 until dataNodes.length).any { dIdx ->
                        (dataNodes.item(dIdx) as? Element)?.getAttribute("android:scheme") == "zaxor-spotify"
                    }
                }
                if (!hasFilter) {
                    mainActivityEl.appendChild(
                        manifest.spotifyEl(
                            "intent-filter",
                            children = listOf(
                                manifest.spotifyEl("action", "android:name" to "android.intent.action.VIEW"),
                                manifest.spotifyEl("category", "android:name" to "android.intent.category.DEFAULT"),
                                manifest.spotifyEl(
                                    "data",
                                    "android:scheme" to "zaxor-spotify",
                                    "android:host" to "settings",
                                ),
                            ),
                        ),
                    )
                }
            }
        }
    }
}
