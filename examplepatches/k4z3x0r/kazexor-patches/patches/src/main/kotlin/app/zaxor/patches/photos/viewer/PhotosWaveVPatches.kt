/*
 * KazeXor Patches — Copyright (C) 2026 k4z3x0r (https://github.com/k4z3x0r/kazexor-patches)
 * SPDX-License-Identifier: GPL-3.0-or-later
 *
 * Subject to GPL-3.0 Section 7(b) & 7(c) additional terms in NOTICE:
 * Any redistribution, fork, or derivative work MUST preserve this notice
 * and visibly credit https://github.com/k4z3x0r/kazexor-patches.
 */
// patches/src/main/kotlin/app/zaxor/patches/photos/viewer/PhotosWaveVPatches.kt
// Kotlin / Morphe Patcher 2.7 (JVM 11, Android API 26) / 5 Wave V Original Non-Root Patches for Google Photos X0R

package app.zaxor.patches.photos.viewer

import app.morphe.patcher.patch.patch
import app.zaxor.patches.photos.settings.photosSettingsMenuPatch
import app.zaxor.patches.photos.shared.PhotosConstants.CATEGORY_MEDIA_DCIM
import app.zaxor.patches.photos.shared.PhotosConstants.CATEGORY_PRIVACY
import app.zaxor.patches.photos.shared.PhotosConstants.CATEGORY_SYSTEM
import app.zaxor.patches.photos.shared.PhotosConstants.CATEGORY_VIEWER
import app.zaxor.patches.photos.shared.PhotosConstants.COMPATIBILITY_PHOTOS
import app.zaxor.patches.photos.shared.PhotosConstants.EXTENSION_FILE
import app.zaxor.patches.photos.shared.PhotosFeatureId
import app.zaxor.patches.photos.shared.markPhotosFeatureApplied

// ---------------------------------------------------------------------------
// 1. Local Duplicate Photo Size/Hash Inspector (Scoped Storage Read-Only)
// ---------------------------------------------------------------------------
@Suppress("unused")
val photosDuplicateHashScannerPatch = patch(
    name = "Local duplicate photo size/hash inspector",
    description = "Performs a read-only Scoped Storage MediaStore scan grouping exact byte-size and SHA-256 photo duplicates locally to estimate reclaimable storage without root or broad file permissions.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_PHOTOS)
    category(CATEGORY_MEDIA_DCIM)
    dependsOn(photosSettingsMenuPatch)
    extendWith(EXTENSION_FILE)

    execute {
        markPhotosFeatureApplied(PhotosFeatureId.PHOTOS_DUPLICATE_HASH_SCANNER)
    }
}

// ---------------------------------------------------------------------------
// 2. Pre-Share EXIF & GPS Privacy Audit Badge
// ---------------------------------------------------------------------------
@Suppress("unused")
val photosExifPrivacyPreviewPatch = patch(
    name = "Pre-share EXIF & GPS privacy audit badge",
    description = "Audits JPEG photos for embedded GPS coordinates, EXIF camera tags, XMP data, and motion trailers and surfaces a non-blocking privacy guard badge inside the full-screen viewer.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_PHOTOS)
    category(CATEGORY_PRIVACY)
    dependsOn(photosSettingsMenuPatch)
    extendWith(EXTENSION_FILE)

    execute {
        markPhotosFeatureApplied(PhotosFeatureId.PHOTOS_EXIF_PRIVACY_PREVIEW)
    }
}

// ---------------------------------------------------------------------------
// 3. Night-Safe OLED Viewer Comfort Dimmer
// ---------------------------------------------------------------------------
@Suppress("unused")
val photosOledViewerDimmerPatch = patch(
    name = "Night-safe OLED viewer comfort dimmer",
    description = "Applies a dedicated viewer-only touch-passthrough OLED comfort dimming veil on full-screen photo/video viewer screens and removes it automatically on exit or toggle OFF.",
    default = false,
) {
    compatibleWith(COMPATIBILITY_PHOTOS)
    category(CATEGORY_VIEWER)
    dependsOn(photosSettingsMenuPatch)
    extendWith(EXTENSION_FILE)

    execute {
        markPhotosFeatureApplied(PhotosFeatureId.PHOTOS_OLED_VIEWER_DIMMER)
    }
}

// ---------------------------------------------------------------------------
// 4. High-Contrast Timeline Date Headers (WCAG AA)
// ---------------------------------------------------------------------------
@Suppress("unused")
val photosHighContrastDatesPatch = patch(
    name = "High-contrast timeline date headers (WCAG AA)",
    description = "Boosts timeline date header legibility to WCAG AA/AAA contrast ratios with high-contrast pill surfaces and cleanly restores original styling when toggled OFF.",
    default = false,
) {
    compatibleWith(COMPATIBILITY_PHOTOS)
    category(CATEGORY_VIEWER)
    dependsOn(photosSettingsMenuPatch)
    extendWith(EXTENSION_FILE)

    execute {
        markPhotosFeatureApplied(PhotosFeatureId.PHOTOS_HIGH_CONTRAST_DATES)
    }
}

// ---------------------------------------------------------------------------
// 5. Low-Memory Gallery Thumbnail Trim Guard
// ---------------------------------------------------------------------------
@Suppress("unused")
val photosThumbnailMemGuardPatch = patch(
    name = "Low-memory gallery thumbnail trim guard",
    description = "Listens to Android ComponentCallbacks2 memory-pressure trim signals and safely trims expired temporary thumbnail cache files under app cache without touching user media.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_PHOTOS)
    category(CATEGORY_SYSTEM)
    dependsOn(photosSettingsMenuPatch)
    extendWith(EXTENSION_FILE)

    execute {
        markPhotosFeatureApplied(PhotosFeatureId.PHOTOS_THUMBNAIL_MEM_GUARD)
    }
}
