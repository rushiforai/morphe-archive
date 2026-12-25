/*
 * Copyright (C) 2026 k4z3x0r (https://github.com/k4z3x0r/kazexor-patches)
 * SPDX-License-Identifier: GPL-3.0-or-later
 */
// patches/src/main/kotlin/app/zaxor/patches/locket/camera/LocketCreativeFxPatches.kt
// Kotlin / Morphe Patcher 2.7 / Creative FX & Film Lab patches (9 patches) for Locket 2.6.0

package app.zaxor.patches.locket.camera

import app.morphe.patcher.patch.bytecodePatch
import app.zaxor.patches.locket.settings.locketAuroraHubPatch
import app.zaxor.patches.locket.shared.LocketConstants.CATEGORY_CREATIVE
import app.zaxor.patches.locket.shared.LocketConstants.COMPATIBILITY_LOCKET
import app.zaxor.patches.locket.shared.LocketFeatureId
import app.zaxor.patches.locket.shared.markLocketFeatureApplied

@Suppress("unused")
val locketAnalogFilmLabPatch = bytecodePatch(
    name = "Locket Film Tones",
    description = "Apply warm film or monochrome tones to a photo copy.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_LOCKET)
    category(CATEGORY_CREATIVE)
    dependsOn(locketAuroraHubPatch)
    execute {
        markLocketFeatureApplied(LocketFeatureId.FILM_FILTERS)
    }
}

@Suppress("unused")
val locketCustomLutGradingPatch = bytecodePatch(
    name = "Locket 3D LUT Photo Grading",
    description = "Apply a local 3D .cube file with a standard input range and a grid of up to 33 points per axis.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_LOCKET)
    category(CATEGORY_CREATIVE)
    dependsOn(locketAuroraHubPatch)
    execute {
        markLocketFeatureApplied(LocketFeatureId.LUT_GRADING)
    }
}

@Suppress("unused")
val locketDualPhotoboothPatch = bytecodePatch(
    name = "Locket Two-Photo Collage",
    description = "Place a second photo beside the first in the studio.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_LOCKET)
    category(CATEGORY_CREATIVE)
    dependsOn(locketAuroraHubPatch)
    execute {
        markLocketFeatureApplied(LocketFeatureId.DUAL_PHOTOBOOTH)
    }
}

@Suppress("unused")
val locketRetroDateStampPatch = bytecodePatch(
    name = "Locket Local Date Stamp",
    description = "Add the current local date to the photo copy.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_LOCKET)
    category(CATEGORY_CREATIVE)
    dependsOn(locketAuroraHubPatch)
    execute {
        markLocketFeatureApplied(LocketFeatureId.DATE_STAMP)
    }
}

@Suppress("unused")
val locketDoodleStickerStudioPatch = bytecodePatch(
    name = "Locket Photo Drawing",
    description = "Draw with your finger on a photo copy in the studio.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_LOCKET)
    category(CATEGORY_CREATIVE)
    dependsOn(locketAuroraHubPatch)
    execute {
        markLocketFeatureApplied(LocketFeatureId.DOODLE_STICKER)
    }
}

@Suppress("unused")
val locketVideoPassthroughFxPatch = bytecodePatch(
    name = "Locket Silent Video Copy",
    description = "Save an MP4 copy of a selected video without its audio track.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_LOCKET)
    category(CATEGORY_CREATIVE)
    dependsOn(locketAuroraHubPatch)
    execute {
        markLocketFeatureApplied(LocketFeatureId.VIDEO_FX)
    }
}

@Suppress("unused")
val locketOfflineDraftsVaultPatch = bytecodePatch(
    name = "Locket Private Photo Draft",
    description = "Save one photo draft on this device. Saving again replaces it.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_LOCKET)
    category(CATEGORY_CREATIVE)
    dependsOn(locketAuroraHubPatch)
    execute {
        markLocketFeatureApplied(LocketFeatureId.DRAFTS_VAULT)
    }
}

@Suppress("unused")
val locketFilmStripPatch = bytecodePatch(
    name = "Locket Film Strip Poster",
    description = "Arrange 2 to 4 selected photos in a vertical film strip.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_LOCKET)
    category(CATEGORY_CREATIVE)
    dependsOn(locketAuroraHubPatch)
    execute {
        markLocketFeatureApplied(LocketFeatureId.FILM_STRIP)
    }
}

@Suppress("unused")
val locketStudioSharePatch = bytecodePatch(
    name = "Locket Studio Share Sheet",
    description = "Save a JPEG copy and open the Android share sheet.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_LOCKET)
    category(CATEGORY_CREATIVE)
    dependsOn(locketAuroraHubPatch)
    execute {
        markLocketFeatureApplied(LocketFeatureId.STUDIO_SHARE)
    }
}

@Suppress("unused")
val locketLocalJpegModelPatch = bytecodePatch(
    name = "Locket Camera Model for JPEG Copies",
    description = "Add a camera model label to a new JPEG copy from Studio.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_LOCKET)
    category(CATEGORY_CREATIVE)
    dependsOn(locketAuroraHubPatch)
    execute {
        markLocketFeatureApplied(LocketFeatureId.LOCAL_JPEG_MODEL)
    }
}
