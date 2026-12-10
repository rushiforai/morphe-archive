/*
 * KazeXor Patches — Copyright (C) 2026 k4z3x0r (https://github.com/k4z3x0r/kazexor-patches)
 * SPDX-License-Identifier: GPL-3.0-or-later
 *
 * Subject to GPL-3.0 Section 7(b) & 7(c) additional terms in NOTICE:
 * Any redistribution, fork, or derivative work MUST preserve this notice
 * and visibly credit https://github.com/k4z3x0r/kazexor-patches.
 */
// patches/src/main/kotlin/app/zaxor/patches/photos/viewer/PhotosWaveRPatches.kt
// Kotlin / Morphe Patcher 2.7 (JVM 11, Android API 26) / 6 Wave R Original Innovations for Google Photos X0R

package app.zaxor.patches.photos.viewer

import app.morphe.patcher.patch.patch
import app.zaxor.patches.photos.settings.photosSettingsMenuPatch
import app.zaxor.patches.photos.shared.PhotosConstants.CATEGORY_PRIVACY
import app.zaxor.patches.photos.shared.PhotosConstants.CATEGORY_SYSTEM
import app.zaxor.patches.photos.shared.PhotosConstants.CATEGORY_VIEWER
import app.zaxor.patches.photos.shared.PhotosConstants.COMPATIBILITY_PHOTOS
import app.zaxor.patches.photos.shared.PhotosConstants.EXTENSION_FILE
import app.zaxor.patches.photos.shared.PhotosFeatureId
import app.zaxor.patches.photos.shared.markPhotosFeatureApplied

// ---------------------------------------------------------------------------
// 1. Grayscale Monochrome Viewing Mode (GPU ColorMatrixColorFilter)
// ---------------------------------------------------------------------------
@Suppress("unused")
val photosMonochromeViewingPatch = patch(
    name = "Grayscale monochrome viewing mode",
    description = "Applies a hardware-accelerated B&W grayscale layer across Google Photos for tonal composition checks and eye comfort (live toggleable in Photos X0R).",
    default = false,
) {
    compatibleWith(COMPATIBILITY_PHOTOS)
    category(CATEGORY_VIEWER)
    dependsOn(photosSettingsMenuPatch)
    extendWith(EXTENSION_FILE)

    execute {
        markPhotosFeatureApplied(PhotosFeatureId.MONOCHROME_VIEWING_MODE)
    }
}

// ---------------------------------------------------------------------------
// 2. Viewer Orientation Lock (Auto / Portrait / Landscape / Sensor Landscape)
// ---------------------------------------------------------------------------
@Suppress("unused")
val photosViewerOrientationLockPatch = patch(
    name = "Viewer orientation lock",
    description = "Locks full-screen photo and video viewer screens to Portrait, Landscape, or Sensor Landscape and restores system orientation automatically on exit.",
    default = false,
) {
    compatibleWith(COMPATIBILITY_PHOTOS)
    category(CATEGORY_VIEWER)
    dependsOn(photosSettingsMenuPatch)
    extendWith(EXTENSION_FILE)

    execute {
        markPhotosFeatureApplied(PhotosFeatureId.VIEWER_ORIENTATION_LOCK)
    }
}

// ---------------------------------------------------------------------------
// 3. Custom UI Font Scale Studio (0.85x - 1.30x)
// ---------------------------------------------------------------------------
@Suppress("unused")
val photosCustomUiFontScalePatch = patch(
    name = "Custom UI font scale",
    description = "Scales Google Photos interface text cleanly between 85% and 130% without altering system-wide font size.",
    default = false,
) {
    compatibleWith(COMPATIBILITY_PHOTOS)
    category(CATEGORY_VIEWER)
    dependsOn(photosSettingsMenuPatch)
    extendWith(EXTENSION_FILE)

    execute {
        markPhotosFeatureApplied(PhotosFeatureId.CUSTOM_UI_FONT_SCALE)
    }
}

// ---------------------------------------------------------------------------
// 4. Gallery Session Timer & Eye-Rest Guard (100% Offline)
// ---------------------------------------------------------------------------
@Suppress("unused")
val photosViewerSessionTimerPatch = patch(
    name = "Gallery session timer & eye-rest guard",
    description = "Tracks daily offline gallery viewing time on-device and displays gentle 20-second eye-rest reminders at your chosen interval with zero telemetry.",
    default = false,
) {
    compatibleWith(COMPATIBILITY_PHOTOS)
    category(CATEGORY_VIEWER)
    dependsOn(photosSettingsMenuPatch)
    extendWith(EXTENSION_FILE)

    execute {
        markPhotosFeatureApplied(PhotosFeatureId.VIEWER_SESSION_TIMER)
    }
}

// ---------------------------------------------------------------------------
// 5. Offline Photo Journal & Album Notes Vault (100% Local)
// ---------------------------------------------------------------------------
@Suppress("unused")
val photosJournalNotesVaultPatch = patch(
    name = "Offline photo journal & album notes",
    description = "Adds a private 100% offline photo journal & caption notes vault (up to 100 entries with search & plain-text export) inside Photos X0R with zero cloud upload.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_PHOTOS)
    category(CATEGORY_PRIVACY)
    dependsOn(photosSettingsMenuPatch)
    extendWith(EXTENSION_FILE)

    execute {
        markPhotosFeatureApplied(PhotosFeatureId.PHOTO_JOURNAL_VAULT)
    }
}

// ---------------------------------------------------------------------------
// 6. Per-App HTTP & SOCKS5 Proxy Router (Non-Root ProxySelector)
// ---------------------------------------------------------------------------
@Suppress("unused")
val photosPerAppProxyRouterPatch = patch(
    name = "Per-app HTTP & SOCKS5 proxy router",
    description = "Routes in-app Java HTTP/HTTPS/SOCKS5 network requests through your configured proxy endpoint while bypassing localhost cleanly without root.",
    default = false,
) {
    compatibleWith(COMPATIBILITY_PHOTOS)
    category(CATEGORY_SYSTEM)
    dependsOn(photosSettingsMenuPatch)
    extendWith(EXTENSION_FILE)

    execute {
        markPhotosFeatureApplied(PhotosFeatureId.PER_APP_PROXY_ROUTER)
    }
}
