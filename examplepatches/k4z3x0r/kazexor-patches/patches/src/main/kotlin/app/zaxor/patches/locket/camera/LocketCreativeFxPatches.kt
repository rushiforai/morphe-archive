/*
 * Copyright (C) 2026 k4z3x0r (https://github.com/k4z3x0r/kazexor-patches)
 * SPDX-License-Identifier: GPL-3.0-or-later
 */
// patches/src/main/kotlin/app/zaxor/patches/locket/camera/LocketCreativeFxPatches.kt
// Kotlin / Morphe Patcher 2.7 / Independent Creative FX & Film Lab patches (7 patches) for Locket 2.6.0

package app.zaxor.patches.locket.camera

import app.morphe.patcher.patch.bytecodePatch
import app.zaxor.patches.locket.settings.locketAuroraHubPatch
import app.zaxor.patches.locket.shared.LocketConstants.CATEGORY_CREATIVE
import app.zaxor.patches.locket.shared.LocketConstants.COMPATIBILITY_LOCKET
import app.zaxor.patches.locket.shared.LocketFeatureId
import app.zaxor.patches.locket.shared.markLocketFeatureApplied

@Suppress("unused")
val locketAnalogFilmLabPatch = bytecodePatch(
    name = "Locket Analog Film Filters & Grain Lab",
    description = "Adds curated analog film presets (Classic, CineStill, Pastel, Noir) and organic 35mm film grain.",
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
    name = "Locket Custom 3D LUT Color Grading",
    description = "Applies local .cube 3D LUT color grading profiles alongside Kelvin warmth and contrast tuning.",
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
    name = "Locket Dual-Lens PiP & Photobooth Mode",
    description = "Combines dual-camera PiP layouts, 35mm half-frame diptychs, and 4-frame photobooth strips.",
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
    name = "Locket Retro Date Stamp & EXIF Badge",
    description = "Stamps vintage quartz film dates and optional camera model signatures onto captured moments.",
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
    name = "Locket Doodle Mosaic & Sticker Studio",
    description = "Provides freehand doodle drawing, privacy mosaic blur brushes, and PNG sticker overlays.",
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
    name = "Locket Video Passthrough & Audio FX",
    description = "Preserves square video streams without forced re-crop and adds slow-mo, 2x speed, and mute tools.",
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
    name = "Locket Offline Camera Drafts Vault",
    description = "Stores unfinished camera drafts offline and queues scheduled sends locally.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_LOCKET)
    category(CATEGORY_CREATIVE)
    dependsOn(locketAuroraHubPatch)
    execute {
        markLocketFeatureApplied(LocketFeatureId.DRAFTS_VAULT)
    }
}
