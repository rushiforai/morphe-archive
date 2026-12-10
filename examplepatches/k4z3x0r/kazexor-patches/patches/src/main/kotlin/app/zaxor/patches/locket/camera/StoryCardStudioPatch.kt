/*
 * KazeXor Patches — Copyright (C) 2026 k4z3x0r (https://github.com/k4z3x0r/kazexor-patches)
 * SPDX-License-Identifier: GPL-3.0-or-later
 *
 * Subject to GPL-3.0 Section 7(b) & 7(c) additional terms in NOTICE:
 * Any redistribution, fork, or derivative work MUST preserve this notice
 * and visibly credit https://github.com/k4z3x0r/kazexor-patches.
 */
// patches/src/main/kotlin/app/zaxor/patches/locket/camera/StoryCardStudioPatch.kt
// Kotlin / Morphe Patcher (JVM 11, Android API 26) / Watermark-free 9:16 Instagram & TikTok Story Card Studio

package app.zaxor.patches.locket.camera

import app.morphe.patcher.patch.patch
import app.morphe.patcher.patch.stringOption
import app.zaxor.patches.locket.network.spoofFirebaseCertPatch
import app.zaxor.patches.locket.settings.locketSettingsMenuPatch
import app.zaxor.patches.locket.shared.Constants.CATEGORY_CAMERA_MEDIA
import app.zaxor.patches.locket.shared.Constants.COMPATIBILITY_LOCKET
import app.zaxor.patches.locket.shared.PatchFeatureId
import app.zaxor.patches.locket.shared.PatchOptionId
import app.zaxor.patches.locket.shared.applyPatchDefaultInMainApplication
import app.zaxor.patches.locket.shared.markFeatureAppliedInMainApplication

private val ALLOWED_STORY_THEMES = setOf(
    "frosted_glass",
    "amoled_midnight",
    "polaroid_story",
    "leica_editorial",
    "neon_accent",
)

/**
 * Adds the interactive 9:16 (`1080×1920`) Story Card Studio inside Locket Patches settings so
 * users can render and share watermark-free Instagram / TikTok / Threads Story cards from any
 * Locket draft or gallery photo across 5 handcrafted themes.
 */
@Suppress("unused")
val storyCardStudioPatch = patch(
    name = "Instagram & TikTok Story Card Studio",
    description = "Adds an interactive 9:16 (1080×1920) Story Card Studio to export or share watermark-free Locket moments across 5 themes (Frosted Glass, AMOLED Midnight, Polaroid Story, Leica Editorial, Neon Accent). [Toggle in Settings: Live]",
    default = true,
) {
    compatibleWith(COMPATIBILITY_LOCKET)
    category(CATEGORY_CAMERA_MEDIA)

    dependsOn(spoofFirebaseCertPatch, locketSettingsMenuPatch)

    val defaultStoryTheme by stringOption(
        key = "defaultStoryTheme",
        default = "frosted_glass",
        values = mapOf(
            "Frosted Glass (Default)" to "frosted_glass",
            "AMOLED Midnight" to "amoled_midnight",
            "Polaroid Story" to "polaroid_story",
            "Leica Editorial" to "leica_editorial",
            "Neon Accent" to "neon_accent",
        ),
        title = "Default Story Card theme",
        description = "Initial aesthetic theme selected when opening the 9:16 Story Card Studio.",
        required = false,
    ) { value -> value in ALLOWED_STORY_THEMES }

    execute {
        markFeatureAppliedInMainApplication(PatchFeatureId.STORY_CARD_STUDIO)

        val resolvedTheme = (defaultStoryTheme ?: "frosted_glass")
            .takeIf { it in ALLOWED_STORY_THEMES }
            ?: "frosted_glass"
        applyPatchDefaultInMainApplication(PatchOptionId.STORY_CARD_THEME, resolvedTheme)
    }
}
