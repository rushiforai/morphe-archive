// patches/src/main/kotlin/app/zaxor/patches/youtubevr/YouTubeVrWaveVPatches.kt
// Kotlin / Morphe Patcher 2.7 (JVM 11, Android API 26) / 6 Wave V VR Comfort, Thermal, Audio & A11y Patches for YouTube VR X0R

package app.zaxor.patches.youtubevr

import app.morphe.patcher.patch.patch
import app.zaxor.patches.youtubevr.shared.YouTubeVrConstants.CATEGORY_NETWORK
import app.zaxor.patches.youtubevr.shared.YouTubeVrConstants.CATEGORY_PLAYBACK
import app.zaxor.patches.youtubevr.shared.YouTubeVrConstants.COMPATIBILITY_YOUTUBE_VR
import app.zaxor.patches.youtubevr.shared.YouTubeVrConstants.EXTENSION_FILE
import app.zaxor.patches.youtubevr.shared.YouTubeVrFeatureId

// 12. Comfort Vignette Motion Guard
@Suppress("unused")
val youtubeVrComfortVignetteMotionGuardPatch = patch(
    name = "Comfort vignette motion guard",
    description = "Applies progressive peripheral comfort vignetting during rapid 360°/180° pans to reduce VR motion sickness.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_YOUTUBE_VR)
    category(CATEGORY_PLAYBACK)
    dependsOn(youtubeVrExtensionPatch)
    extendWith(EXTENSION_FILE)

    execute {
        markVrFeatureApplied(YouTubeVrFeatureId.COMFORT_VIGNETTE_MOTION_GUARD)
    }
}

// 13. Thermal Frame Pacing Guard
@Suppress("unused")
val youtubeVrThermalFramePacingGuardPatch = patch(
    name = "Thermal frame pacing guard",
    description = "Monitors headset thermal status and smoothly steps down VR resolution and refresh pacing to avoid Quest reprojection stutter.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_YOUTUBE_VR)
    category(CATEGORY_NETWORK)
    dependsOn(youtubeVrExtensionPatch)
    extendWith(EXTENSION_FILE)

    execute {
        markVrFeatureApplied(YouTubeVrFeatureId.THERMAL_FRAME_PACING_GUARD)
    }
}

// 14. High-Contrast VR Subtitles
@Suppress("unused")
val youtubeVrHighContrastSubtitlesPatch = patch(
    name = "High-contrast VR subtitles",
    description = "Uses anti-halation warm-white stereoscopic subtitles on a dark translucent backdrop for effortless readability across 360° scenes.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_YOUTUBE_VR)
    category(CATEGORY_PLAYBACK)
    dependsOn(youtubeVrExtensionPatch)
    extendWith(EXTENSION_FILE)

    execute {
        markVrFeatureApplied(YouTubeVrFeatureId.HIGH_CONTRAST_VR_SUBTITLES)
    }
}

// 15. Spatial Audio Volume Ceiling
@Suppress("unused")
val youtubeVrSpatialAudioVolumeCeilingPatch = patch(
    name = "Spatial audio volume ceiling",
    description = "Caps headset spatial audio output at a configurable safe hearing ceiling (default 75%) on session resume.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_YOUTUBE_VR)
    category(CATEGORY_PLAYBACK)
    dependsOn(youtubeVrExtensionPatch)
    extendWith(EXTENSION_FILE)

    execute {
        markVrFeatureApplied(YouTubeVrFeatureId.SPATIAL_AUDIO_VOLUME_CEILING)
    }
}

// 16. Session Eye Break Reminder
@Suppress("unused")
val youtubeVrSessionEyeBreakReminderPatch = patch(
    name = "Session eye break reminder",
    description = "Tracks continuous headset viewing sessions and reminds you to rest your eyes after a configurable interval (default 30 min).",
    default = true,
) {
    compatibleWith(COMPATIBILITY_YOUTUBE_VR)
    category(CATEGORY_PLAYBACK)
    dependsOn(youtubeVrExtensionPatch)
    extendWith(EXTENSION_FILE)

    execute {
        markVrFeatureApplied(YouTubeVrFeatureId.SESSION_EYE_BREAK_REMINDER)
    }
}

// 17. Local VR Bookmark Notes
@Suppress("unused")
val youtubeVrLocalBookmarkNotesPatch = patch(
    name = "Local VR bookmark notes",
    description = "Saves offline 360°/8K video timestamp bookmarks and spatial scene notes strictly on-device with JSON export/import.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_YOUTUBE_VR)
    category(CATEGORY_NETWORK)
    dependsOn(youtubeVrExtensionPatch)
    extendWith(EXTENSION_FILE)

    execute {
        markVrFeatureApplied(YouTubeVrFeatureId.LOCAL_VR_BOOKMARK_NOTES)
    }
}
