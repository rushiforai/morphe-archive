/*
 * KazeXor Patches — Copyright (C) 2026 k4z3x0r (https://github.com/k4z3x0r/kazexor-patches)
 * SPDX-License-Identifier: GPL-3.0-or-later
 *
 * Subject to GPL-3.0 Section 7(b) & 7(c) additional terms in NOTICE:
 * Any redistribution, fork, or derivative work MUST preserve this notice
 * and visibly credit https://github.com/k4z3x0r/kazexor-patches.
 */
// patches/src/main/kotlin/app/zaxor/patches/locket/LocketWave16ApexPatches.kt
// Kotlin / Morphe Patcher 2.7 (JVM 11, Android API 26) / Locket Wave 16 Apex Studio & WebApp-Killer Suite (5 original patches)

package app.zaxor.patches.locket

import app.morphe.patcher.patch.patch
import app.zaxor.patches.locket.settings.locketSettingsMenuPatch
import app.zaxor.patches.locket.shared.Constants.CATEGORY_CAMERA_MEDIA
import app.zaxor.patches.locket.shared.Constants.CATEGORY_FEED_PRIVACY
import app.zaxor.patches.locket.shared.Constants.CATEGORY_GOLD_APPEARANCE
import app.zaxor.patches.locket.shared.Constants.COMPATIBILITY_LOCKET
import app.zaxor.patches.locket.shared.PatchFeatureId
import app.zaxor.patches.locket.shared.markFeatureAppliedInMainApplication

@Suppress("unused")
val locketPortraitSkinGlowPatch = patch(
    name = "Soft-Skin & Portrait Glow Enhancer",
    description = "Applies an adjustable natural soft-skin smoothing and warm portrait lighting pass to captured Locket photos.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_LOCKET)
    category(CATEGORY_CAMERA_MEDIA)
    dependsOn(locketSettingsMenuPatch)
    execute {
        markFeatureAppliedInMainApplication(PatchFeatureId.PORTRAIT_SKIN_GLOW)
    }
}

@Suppress("unused")
val locketGradientCaptionStudioPatch = patch(
    name = "Gradient & Glass Caption Pill Studio",
    description = "Brings WebApp-style custom gradient, neon, and liquid-glass caption pills with emoji prefixes directly into Locket.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_LOCKET)
    category(CATEGORY_GOLD_APPEARANCE)
    dependsOn(locketSettingsMenuPatch)
    execute {
        markFeatureAppliedInMainApplication(PatchFeatureId.GRADIENT_CAPTION_STUDIO)
    }
}

@Suppress("unused")
val locketSendCirclesPresetsPatch = patch(
    name = "One-Tap Close-Friend Send Circles",
    description = "Saves named recipient circles locally so you can select close friends, partner, or family in a single tap.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_LOCKET)
    category(CATEGORY_FEED_PRIVACY)
    dependsOn(locketSettingsMenuPatch)
    execute {
        markFeatureAppliedInMainApplication(PatchFeatureId.SEND_CIRCLES_PRESETS)
    }
}

@Suppress("unused")
val locketSmartCaptionChipsPatch = patch(
    name = "Smart Quick-Fill Caption Chips",
    description = "Provides one-tap chips to insert Now Playing music, current time, battery level, or location/weather into captions.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_LOCKET)
    category(CATEGORY_CAMERA_MEDIA)
    dependsOn(locketSettingsMenuPatch)
    execute {
        markFeatureAppliedInMainApplication(PatchFeatureId.SMART_CAPTION_CHIPS)
    }
}

@Suppress("unused")
val locketOnThisDayMemoriesPatch = patch(
    name = "On This Day Offline Memory Deck",
    description = "Surfaces saved Locket photos from this exact day in previous months or years offline in a scrollable memory deck.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_LOCKET)
    category(CATEGORY_FEED_PRIVACY)
    dependsOn(locketSettingsMenuPatch)
    execute {
        markFeatureAppliedInMainApplication(PatchFeatureId.ON_THIS_DAY_MEMORIES)
    }
}
