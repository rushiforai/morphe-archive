// patches/src/main/kotlin/app/zaxor/patches/youtubeunplugged/YouTubeUnpluggedWaveVPatches.kt
// Kotlin / Morphe Patcher 2.7 (JVM 11, Android API 26) / 6 Wave V Mobile Live TV UX, Data Guard & A11y Patches for YouTube TV Mobile X0R

package app.zaxor.patches.youtubeunplugged

import app.morphe.patcher.patch.patch
import app.zaxor.patches.youtubeunplugged.shared.YouTubeUnpluggedConstants.CATEGORY_PLAYER
import app.zaxor.patches.youtubeunplugged.shared.YouTubeUnpluggedConstants.CATEGORY_SYSTEM
import app.zaxor.patches.youtubeunplugged.shared.YouTubeUnpluggedConstants.COMPATIBILITY_YOUTUBE_UNPLUGGED
import app.zaxor.patches.youtubeunplugged.shared.YouTubeUnpluggedConstants.EXTENSION_FILE
import app.zaxor.patches.youtubeunplugged.shared.YouTubeUnpluggedFeatureId

// 17. Metered Cellular Bitrate Guard
@Suppress("unused")
val youtubeUnpluggedMeteredCellularBitrateGuardPatch = patch(
    name = "Metered cellular bitrate guard",
    description = "Detects metered cellular connections and caps live TV streaming bitrate to protect mobile data plans.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_YOUTUBE_UNPLUGGED)
    category(CATEGORY_SYSTEM)
    dependsOn(youtubeUnpluggedSettingsMenuPatch)
    extendWith(EXTENSION_FILE)

    execute {
        markUnpluggedFeatureApplied(YouTubeUnpluggedFeatureId.METERED_CELLULAR_BITRATE_GUARD)
    }
}

// 18. High-Contrast Live Captions
@Suppress("unused")
val youtubeUnpluggedHighContrastLiveCaptionsPatch = patch(
    name = "High-contrast live captions",
    description = "Applies WCAG AA high-contrast closed-caption colors and enlarged scaling for live sports and news streams.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_YOUTUBE_UNPLUGGED)
    category(CATEGORY_PLAYER)
    dependsOn(youtubeUnpluggedSettingsMenuPatch)
    extendWith(EXTENSION_FILE)

    execute {
        markUnpluggedFeatureApplied(YouTubeUnpluggedFeatureId.HIGH_CONTRAST_LIVE_CAPTIONS)
    }
}

// 19. Sleep Timer Live TV
@Suppress("unused")
val youtubeUnpluggedSleepTimerLiveTvPatch = patch(
    name = "Sleep timer for live TV",
    description = "Adds a configurable sleep countdown timer (15–180 min) to stop live TV & DVR playback cleanly at bedtime.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_YOUTUBE_UNPLUGGED)
    category(CATEGORY_PLAYER)
    dependsOn(youtubeUnpluggedSettingsMenuPatch)
    extendWith(EXTENSION_FILE)

    execute {
        markUnpluggedFeatureApplied(YouTubeUnpluggedFeatureId.SLEEP_TIMER_LIVE_TV)
    }
}

// 20. Volume Key Fine Step
@Suppress("unused")
val youtubeUnpluggedVolumeKeyFineStepPatch = patch(
    name = "Volume key fine step",
    description = "Uses finer 3% volume adjustment steps for smoother late-night listening on phones and tablets.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_YOUTUBE_UNPLUGGED)
    category(CATEGORY_PLAYER)
    dependsOn(youtubeUnpluggedSettingsMenuPatch)
    extendWith(EXTENSION_FILE)

    execute {
        markUnpluggedFeatureApplied(YouTubeUnpluggedFeatureId.VOLUME_KEY_FINE_STEP)
    }
}

// 21. Thermal Stream Governor
@Suppress("unused")
val youtubeUnpluggedThermalStreamGovernorPatch = patch(
    name = "Thermal stream governor",
    description = "Monitors Android thermal status and low battery to recommend adaptive resolution step-down on warm devices.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_YOUTUBE_UNPLUGGED)
    category(CATEGORY_SYSTEM)
    dependsOn(youtubeUnpluggedSettingsMenuPatch)
    extendWith(EXTENSION_FILE)

    execute {
        markUnpluggedFeatureApplied(YouTubeUnpluggedFeatureId.THERMAL_STREAM_GOVERNOR)
    }
}

// 22. Local Channel Favorites & Notes
@Suppress("unused")
val youtubeUnpluggedLocalChannelFavoritesNotesPatch = patch(
    name = "Local channel favorites & notes",
    description = "Stores personal favorite channel numbers and broadcast schedule notes locally with offline JSON export/import.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_YOUTUBE_UNPLUGGED)
    category(CATEGORY_SYSTEM)
    dependsOn(youtubeUnpluggedSettingsMenuPatch)
    extendWith(EXTENSION_FILE)

    execute {
        markUnpluggedFeatureApplied(YouTubeUnpluggedFeatureId.LOCAL_CHANNEL_FAVORITES_NOTES)
    }
}
