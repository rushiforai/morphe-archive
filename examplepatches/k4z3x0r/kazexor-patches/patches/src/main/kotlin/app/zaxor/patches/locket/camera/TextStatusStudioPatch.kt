/*
 * KazeXor Patches — Copyright (C) 2026 k4z3x0r (https://github.com/k4z3x0r/kazexor-patches)
 * SPDX-License-Identifier: GPL-3.0-or-later
 *
 * Subject to GPL-3.0 Section 7(b) & 7(c) additional terms in NOTICE:
 * Any redistribution, fork, or derivative work MUST preserve this notice
 * and visibly credit https://github.com/k4z3x0r/kazexor-patches.
 */
// patches/src/main/kotlin/app/zaxor/patches/locket/camera/TextStatusStudioPatch.kt
// Kotlin / Morphe Patcher (JVM 11, Android API 26) / Text-Only Aesthetic Locket Status Studio

package app.zaxor.patches.locket.camera

import app.morphe.patcher.patch.PatchException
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

internal val VALID_TEXT_STATUS_THEMES = setOf(
    "midnight_gold",
    "ios_note",
    "aurora",
    "frosted_obsidian",
    "sunset_peach",
    "matcha_cream",
    "cyber_neon",
    "minimal_snow",
)

/**
 * Unlocks Studio #24 (`LocketTextStatusDialog` + `LocketTextStatusRenderer`): compose text-only
 * mood quotes & status cards across 8 themes (`1080×1080` gallery export) and stage directly for
 * the next camera capture inside `LocketPhotoProcessor.processCameraSnapshot`.
 */
@Suppress("unused")
val textStatusStudioPatch = patch(
    name = "Text-Only Aesthetic Locket Status Studio",
    description = "Compose square 1080×1080 text-only mood & quote Lockets across 8 themes without covering your camera, save to DCIM/Locket, or stage directly onto your next snap. [Toggle in Settings: Live]",
    default = true,
) {
    compatibleWith(COMPATIBILITY_LOCKET)
    category(CATEGORY_CAMERA_MEDIA)

    dependsOn(spoofFirebaseCertPatch, locketSettingsMenuPatch, liveCameraFiltersPatch)

    val defaultTheme by stringOption(
        key = "defaultTheme",
        default = "midnight_gold",
        values = mapOf(
            "Midnight Gold (Default)" to "midnight_gold",
            "iOS Paper Note" to "ios_note",
            "Aurora Gradient" to "aurora",
            "Frosted Obsidian" to "frosted_obsidian",
            "Sunset Peach" to "sunset_peach",
            "Matcha Cream" to "matcha_cream",
            "Cyber Neon" to "cyber_neon",
            "Minimal Snow" to "minimal_snow",
        ),
        title = "Default Text Status theme",
        description = "Visual theme preselected when opening Text-Only Locket Status Studio.",
        required = false,
    ) { value -> value in VALID_TEXT_STATUS_THEMES }

    execute {
        val resolvedTheme = defaultTheme ?: "midnight_gold"
        if (resolvedTheme !in VALID_TEXT_STATUS_THEMES) {
            throw PatchException("defaultTheme must be one of $VALID_TEXT_STATUS_THEMES (got '$resolvedTheme').")
        }
        markFeatureAppliedInMainApplication(PatchFeatureId.TEXT_STATUS_STUDIO)
        applyPatchDefaultInMainApplication(PatchOptionId.TEXT_STATUS_THEME, resolvedTheme)
        applyPatchDefaultInMainApplication(PatchOptionId.TEXT_STATUS_STAMP_CLOCK, "true")
    }
}
