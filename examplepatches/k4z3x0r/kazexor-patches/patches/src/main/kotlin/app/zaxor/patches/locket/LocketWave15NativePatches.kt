/*
 * KazeXor Patches — Copyright (C) 2026 k4z3x0r (https://github.com/k4z3x0r/kazexor-patches)
 * SPDX-License-Identifier: GPL-3.0-or-later
 *
 * Subject to GPL-3.0 Section 7(b) & 7(c) additional terms in NOTICE:
 * Any redistribution, fork, or derivative work MUST preserve this notice
 * and visibly credit https://github.com/k4z3x0r/kazexor-patches.
 */
// patches/src/main/kotlin/app/zaxor/patches/locket/LocketWave15NativePatches.kt
// Kotlin / Morphe Patcher 2.7 (JVM 11, Android API 26) / Locket Wave 15 Native 2.5.0 Expansion (7 original patches -> 107 total)

package app.zaxor.patches.locket

import app.morphe.patcher.patch.document
import app.morphe.patcher.patch.patch
import app.zaxor.patches.locket.network.spoofFirebaseCertPatch
import app.zaxor.patches.locket.settings.locketSettingsMenuPatch
import app.zaxor.patches.locket.shared.Constants.CATEGORY_CAMERA_MEDIA
import app.zaxor.patches.locket.shared.Constants.CATEGORY_FEED_PRIVACY
import app.zaxor.patches.locket.shared.Constants.CATEGORY_SYSTEM_TOOLS
import app.zaxor.patches.locket.shared.Constants.COMPATIBILITY_LOCKET
import app.zaxor.patches.locket.shared.PatchFeatureId
import app.zaxor.patches.locket.shared.ensureNative251CameraXHooked
import app.zaxor.patches.locket.shared.ensureWave15ClockSpoofHookInstalled
import app.zaxor.patches.locket.shared.ensureWave15StreakSpoofHookInstalled
import app.zaxor.patches.locket.shared.markFeatureAppliedInMainApplication
import org.w3c.dom.Element

@Suppress("unused")
val locketMultiWindowSupportPatch = patch(
    name = "Split-Screen & Freeform Multi-Window",
    description = "Enables Android split-screen, freeform, and foldable multi-window support across Locket activities.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_LOCKET)
    category(CATEGORY_SYSTEM_TOOLS)
    dependsOn(locketSettingsMenuPatch)
    execute {
        markFeatureAppliedInMainApplication(PatchFeatureId.MULTI_WINDOW_SUPPORT)
        document("AndroidManifest.xml").use { manifest ->
            val apps = manifest.getElementsByTagName("application")
            for (i in 0 until apps.length) {
                val appEl = apps.item(i) as? Element ?: continue
                appEl.setAttribute("android:resizeableActivity", "true")
            }
            val activities = manifest.getElementsByTagName("activity")
            for (i in 0 until activities.length) {
                val actEl = activities.item(i) as? Element ?: continue
                actEl.setAttribute("android:resizeableActivity", "true")
                if (actEl.hasAttribute("android:maxAspectRatio")) {
                    actEl.removeAttribute("android:maxAspectRatio")
                }
            }
        }
    }
}

@Suppress("unused")
val locketMotionPhotoVideoExtractorPatch = patch(
    name = "Motion Photo Live-Video Extractor",
    description = "Detects Google/Samsung/Xiaomi Motion Photos picked from the gallery, extracts the embedded MP4 stream, and stages it as a video moment.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_LOCKET)
    category(CATEGORY_CAMERA_MEDIA)
    dependsOn(locketSettingsMenuPatch)
    execute {
        markFeatureAppliedInMainApplication(PatchFeatureId.MOTION_PHOTO_VIDEO_EXTRACTOR)
    }
}

@Suppress("unused")
val locketCameraRollVideoUploadPatch = patch(
    name = "Camera Roll Video Moment Uploader",
    description = "Expands the gallery picker to select MP4 videos up to 60 seconds and stages them cleanly into Locket's video upload flow.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_LOCKET)
    category(CATEGORY_CAMERA_MEDIA)
    dependsOn(spoofFirebaseCertPatch, locketSettingsMenuPatch)
    execute {
        markFeatureAppliedInMainApplication(PatchFeatureId.CAMERA_ROLL_VIDEO_UPLOAD)
    }
}

@Suppress("unused")
val locketSettingsPrivacyMaskerPatch = patch(
    name = "Settings Contact & PII Masker",
    description = "Masks personal email addresses and phone numbers in Settings and exported diagnostics so screenshots stay private.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_LOCKET)
    category(CATEGORY_FEED_PRIVACY)
    dependsOn(locketSettingsMenuPatch)
    execute {
        markFeatureAppliedInMainApplication(PatchFeatureId.SETTINGS_PRIVACY_MASKER)
    }
}

@Suppress("unused")
val locketCameraFilmStylesPatch = patch(
    name = "Camera Film Styles & Theme Studio",
    description = "Unlocks Locket's native camera theme gate and adds 6 curated film styles (Classic, 90s Disposable, CineStill, Pastel, Noir, Sunset).",
    default = true,
) {
    compatibleWith(COMPATIBILITY_LOCKET)
    category(CATEGORY_CAMERA_MEDIA)
    dependsOn(spoofFirebaseCertPatch, locketSettingsMenuPatch)
    execute {
        markFeatureAppliedInMainApplication(PatchFeatureId.CAMERA_FILM_STYLES)
        ensureNative251CameraXHooked()
    }
}

@Suppress("unused")
val locketStreakCounterSpooferPatch = patch(
    name = "Custom Streak Counter Spoofer",
    description = "Overrides local streak configuration and dynamic streak badge counts with your chosen custom streak number.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_LOCKET)
    category(CATEGORY_CAMERA_MEDIA)
    dependsOn(spoofFirebaseCertPatch, locketSettingsMenuPatch)
    execute {
        markFeatureAppliedInMainApplication(PatchFeatureId.STREAK_COUNTER_SPOOFER)
        ensureWave15StreakSpoofHookInstalled()
    }
}

@Suppress("unused")
val locketMomentTimeSpooferPatch = patch(
    name = "Moment Capture Timestamp Spoofer",
    description = "Lets you pin a custom HH:mm time or apply an hour offset to retro date stamps and time overlay badges.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_LOCKET)
    category(CATEGORY_CAMERA_MEDIA)
    dependsOn(locketSettingsMenuPatch)
    execute {
        markFeatureAppliedInMainApplication(PatchFeatureId.MOMENT_TIME_SPOOFER)
        ensureWave15ClockSpoofHookInstalled()
    }
}

@Suppress("unused")
val locketCoverScreenCompactLayoutPatch = patch(
    name = "Foldable Cover Screen & Compact Viewfinder",
    description = "Adapts camera viewfinder spacing and control margins automatically for foldable cover screens, compact phones, and split-screen windows.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_LOCKET)
    category(CATEGORY_CAMERA_MEDIA)
    dependsOn(locketSettingsMenuPatch)
    execute {
        markFeatureAppliedInMainApplication(PatchFeatureId.COVER_SCREEN_COMPACT_LAYOUT)
    }
}
