/*
 * KazeXor Patches — Copyright (C) 2026 k4z3x0r (https://github.com/k4z3x0r/kazexor-patches)
 * SPDX-License-Identifier: GPL-3.0-or-later
 *
 * Subject to GPL-3.0 Section 7(b) & 7(c) additional terms in NOTICE:
 * Any redistribution, fork, or derivative work MUST preserve this notice
 * and visibly credit https://github.com/k4z3x0r/kazexor-patches.
 */
// patches/src/main/kotlin/app/zaxor/patches/photos/viewer/PhotosViewerAndDisplayPatches.kt
// Kotlin / Morphe Patcher 2.7 (JVM 11, Android API 26) / Modular Clean-Room AMOLED, Display, Viewer Gestures, EXIF HUD & Video Playback Patches

package app.zaxor.patches.photos.viewer

import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.booleanOption
import app.morphe.patcher.patch.decode
import app.morphe.patcher.patch.document
import app.morphe.patcher.patch.patch
import app.morphe.patcher.patch.resourceFile
import app.morphe.patcher.patch.stringOption
import app.zaxor.patches.photos.settings.photosSettingsMenuPatch
import app.zaxor.patches.photos.shared.PHOTOS_HOME_ACTIVITY_DESC
import app.zaxor.patches.photos.shared.PhotosConstants.CATEGORY_VIEWER
import app.zaxor.patches.photos.shared.PhotosConstants.COMPATIBILITY_PHOTOS
import app.zaxor.patches.photos.shared.PhotosConstants.EXTENSION_FILE
import app.zaxor.patches.photos.shared.PhotosConstants.WINDOW_CONTROLLER_CLASS
import app.zaxor.patches.photos.shared.PhotosFeatureId
import app.zaxor.patches.photos.shared.PhotosPatchKernel
import app.zaxor.patches.photos.shared.applyPhotosDefault
import app.zaxor.patches.photos.shared.ensurePhotosVideoPlaybackHooked
import app.zaxor.patches.photos.shared.markPhotosFeatureApplied
import java.io.File

// ---------------------------------------------------------------------------
// 1. AMOLED pure black dark theme (Dynamic semantic + sRGB luminance classifier)
// ---------------------------------------------------------------------------
@Suppress("unused")
val photosAmoledDarkThemePatch = patch(
    name = "AMOLED pure black dark theme",
    description = "Dynamic semantic-luminance pure #000000 dark surfaces, bars, and gallery backdrops while leaving Light Mode untouched.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_PHOTOS)
    category(CATEGORY_VIEWER)
    dependsOn(photosSettingsMenuPatch)
    extendWith(EXTENSION_FILE)

    execute {
        decode("res/values/colors.xml", "res/values-night*/colors.xml", "res/values-v*/colors.xml")
        val resDir = resourceFile("res")
        if (!resDir.isDirectory) {
            throw PatchException("Photos: Decoded res directory not found for AMOLED theme.")
        }
        var transformed = 0
        resDir.walkTopDown()
            .filter { f ->
                f.isFile && f.extension == "xml" &&
                    f.parentFile?.name?.startsWith("values") == true
            }
            .forEach { file: File ->
                if (!file.readText().contains("<color")) return@forEach
                val rel = "res/${file.relativeTo(resDir).invariantSeparatorsPath}"
                val isNight = file.parentFile?.name?.contains("-night") == true
                document(rel).use { doc ->
                    transformed += PhotosPatchKernel.applyAmoledColorTransform(doc, isNight)
                }
            }
        if (transformed == 0) {
            throw PatchException("Photos: Dynamic AMOLED color classifier matched 0 dark surface tokens.")
        }
        markPhotosFeatureApplied(PhotosFeatureId.AMOLED_DARK_THEME)
    }
}

// ---------------------------------------------------------------------------
// 2. 120Hz high refresh rate & keep viewer awake
// ---------------------------------------------------------------------------
@Suppress("unused")
val photosHighRefreshKeepAwakePatch = patch(
    name = "120Hz gallery refresh & keep viewer awake",
    description = "Negotiates max 90/120/144Hz gallery refresh rate (with 30s thermal/battery guard) and keeps the screen awake in full-screen photo/video viewer.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_PHOTOS)
    category(CATEGORY_VIEWER)
    dependsOn(photosSettingsMenuPatch)
    extendWith(EXTENSION_FILE)

    execute {
        markPhotosFeatureApplied(PhotosFeatureId.HIGH_REFRESH_RATE)
        markPhotosFeatureApplied(PhotosFeatureId.KEEP_SCREEN_ON_VIEWER)
    }
}

// ---------------------------------------------------------------------------
// 3. Viewer brightness boost & OLED night dimmer
// ---------------------------------------------------------------------------
@Suppress("unused")
val photosViewerBrightnessNightDimmerPatch = patch(
    name = "Viewer brightness boost & OLED night dimmer",
    description = "Auto-boosts brightness in full-screen viewer, applies an adjustable 0–65% warm amber OLED night dimmer, plus orientation lock & monochrome viewing.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_PHOTOS)
    category(CATEGORY_VIEWER)
    dependsOn(photosSettingsMenuPatch)
    extendWith(EXTENSION_FILE)

    execute {
        markPhotosFeatureApplied(PhotosFeatureId.VIEWER_MAX_BRIGHTNESS)
        markPhotosFeatureApplied(PhotosFeatureId.OLED_NIGHT_DIMMER)
    }
}

// ---------------------------------------------------------------------------
// 4. Anti-glare Ultra HDR SDR viewer lock
// ---------------------------------------------------------------------------
@Suppress("unused")
val photosDisableUltraHdrBoostPatch = patch(
    name = "Anti-glare Ultra HDR SDR viewer lock",
    description = "Locks viewer windows to SDR (COLOR_MODE_DEFAULT + 1.0x HDR headroom on Android 14+) to stop blinding Ultra HDR flashes at night.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_PHOTOS)
    category(CATEGORY_VIEWER)
    dependsOn(photosSettingsMenuPatch)
    extendWith(EXTENSION_FILE)

    execute {
        markPhotosFeatureApplied(PhotosFeatureId.DISABLE_ULTRA_HDR_BOOST)
    }
}

// ---------------------------------------------------------------------------
// 5. Hide or 2-tap confirm TV Cast button
// ---------------------------------------------------------------------------
@Suppress("unused")
val photosHideConfirmCastButtonPatch = patch(
    name = "Hide or 2-tap confirm TV Cast button",
    description = "Hides the Chromecast/TV Cast icon in the viewer or requires a 2-tap confirmation to prevent accidental living-room casting.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_PHOTOS)
    category(CATEGORY_VIEWER)
    dependsOn(photosSettingsMenuPatch)
    extendWith(EXTENSION_FILE)

    execute {
        markPhotosFeatureApplied(PhotosFeatureId.HIDE_CONFIRM_CAST_BUTTON)
    }
}

// ---------------------------------------------------------------------------
// 6. Double-back exit viewer guard
// ---------------------------------------------------------------------------
@Suppress("unused")
val photosDoubleBackExitPatch = patch(
    name = "Double-back exit viewer guard",
    description = "Requires pressing Back twice within 2 seconds on Home and full-screen viewer so accidental swipe gestures never close Photos.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_PHOTOS)
    category(CATEGORY_VIEWER)
    dependsOn(photosSettingsMenuPatch)
    extendWith(EXTENSION_FILE)

    execute {
        markPhotosFeatureApplied(PhotosFeatureId.DOUBLE_BACK_EXIT)
        PhotosPatchKernel.bindActivityBackPressGuard(
            startActivityDesc = PHOTOS_HOME_ACTIVITY_DESC,
            guardClass = WINDOW_CONTROLLER_CLASS,
            guardMethod = "shouldInterceptBackPress",
            labelName = "zaxor_photos_allow_back",
        )
    }
}

// ---------------------------------------------------------------------------
// 7. MX-style edge brightness & volume viewer gestures
// ---------------------------------------------------------------------------
@Suppress("unused")
val photosViewerSwipeGesturesPatch = patch(
    name = "MX-style edge brightness & volume viewer gestures",
    description = "Vertical drag along the outer-left edge adjusts brightness and outer-right edge adjusts volume in full-screen viewer without conflicting with zoom or swipe.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_PHOTOS)
    category(CATEGORY_VIEWER)
    dependsOn(photosSettingsMenuPatch)
    extendWith(EXTENSION_FILE)

    execute {
        markPhotosFeatureApplied(PhotosFeatureId.VIEWER_SWIPE_GESTURES)
    }
}

// ---------------------------------------------------------------------------
// 8. Live EXIF & camera info viewer HUD
// ---------------------------------------------------------------------------
@Suppress("unused")
val photosLiveExifHudPatch = patch(
    name = "Live EXIF & camera info viewer HUD",
    description = "Adds a compact viewer EXIF chip showing resolution, megapixels, camera lens, aperture, ISO, shutter speed, GPS risk, and 1-tap Clean Share.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_PHOTOS)
    category(CATEGORY_VIEWER)
    dependsOn(photosSettingsMenuPatch)
    extendWith(EXTENSION_FILE)

    execute {
        markPhotosFeatureApplied(PhotosFeatureId.LIVE_EXIF_HUD)
    }
}

// ---------------------------------------------------------------------------
// 9. Video Playback Speed (0.5x–2.0x), Hold-2x, Loop & Audio Normalizer
// ---------------------------------------------------------------------------
private val photosDefaultVideoSpeedOption = stringOption(
    key = "defaultVideoSpeedX100",
    default = "100",
    values = mapOf(
        "0.5× (Slow)" to "50",
        "0.75×" to "75",
        "1.0× (Normal)" to "100",
        "1.25×" to "125",
        "1.5×" to "150",
        "2.0× (Fast)" to "200",
    ),
    title = "Default video playback speed",
    description = "Initial video playback speed inside Google Photos viewer (switchable live via the compact viewer pill).",
    required = true,
) { it in setOf("50", "75", "100", "125", "150", "200") }

private val photosLoopVideosOption = booleanOption(
    key = "loopVideos",
    default = false,
    title = "Auto-loop videos by default",
    description = "Automatically loops videos in full-screen viewer (toggleable live).",
    required = true,
)

private val photosStartMutedOption = booleanOption(
    key = "startVideosMuted",
    default = false,
    title = "Start videos muted",
    description = "Starts full-screen videos muted until unmuted.",
    required = true,
)

@Suppress("unused")
val photosVideoPlaybackControlsPatch = patch(
    name = "Video playback speed, loop & autoplay guard",
    description = "Persistent video speed presets (0.5x–2.0x), outer-edge hold-to-2x boost, auto-loop, start muted, headphone-disconnect auto-pause, and session video loudness normalizer.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_PHOTOS)
    category(CATEGORY_VIEWER)
    dependsOn(photosSettingsMenuPatch)
    extendWith(EXTENSION_FILE)
    photosDefaultVideoSpeedOption()
    photosLoopVideosOption()
    photosStartMutedOption()

    execute {
        markPhotosFeatureApplied(PhotosFeatureId.VIDEO_PLAYBACK_CONTROLS)

        applyPhotosDefault("photos_video_speed_x100", photosDefaultVideoSpeedOption.value ?: "100")
        applyPhotosDefault("photos_video_loop", (photosLoopVideosOption.value == true).toString())
        applyPhotosDefault("photos_video_start_muted", (photosStartMutedOption.value == true).toString())
        ensurePhotosVideoPlaybackHooked()
    }
}

// ---------------------------------------------------------------------------
// 10. Disable grid video autoplay previews
// ---------------------------------------------------------------------------
@Suppress("unused")
val photosDisableGridVideoAutoplayPatch = patch(
    name = "Disable grid video autoplay previews",
    description = "Stops muted video previews from auto-playing while scrolling the main Photos grid to save battery and protect privacy in public.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_PHOTOS)
    category(CATEGORY_VIEWER)
    dependsOn(photosSettingsMenuPatch)
    extendWith(EXTENSION_FILE)

    execute {
        markPhotosFeatureApplied(PhotosFeatureId.DISABLE_GRID_VIDEO_AUTOPLAY)
        ensurePhotosVideoPlaybackHooked()
    }
}
