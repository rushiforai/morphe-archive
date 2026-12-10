/*
 * KazeXor Patches — Copyright (C) 2026 k4z3x0r (https://github.com/k4z3x0r/kazexor-patches)
 * SPDX-License-Identifier: GPL-3.0-or-later
 *
 * Subject to GPL-3.0 Section 7(b) & 7(c) additional terms in NOTICE:
 * Any redistribution, fork, or derivative work MUST preserve this notice
 * and visibly credit https://github.com/k4z3x0r/kazexor-patches.
 */
// patches/src/main/kotlin/app/zaxor/patches/locket/camera/BurstPhotoboothPatch.kt
// Kotlin / Morphe Patcher (JVM 11, Android API 26) / Live 4-Shot Burst-to-Photobooth Camera Pipeline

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

internal val VALID_BURST_PHOTOBOOTH_LAYOUTS = setOf("grid_2x2", "split_2x1", "strip_3", "strip_4", "polaroid_duo")
internal val VALID_BURST_PHOTOBOOTH_THEMES = setOf("white", "black", "cream", "pink", "lavender", "charcoal", "mint", "sky", "gold", "cherry", "holo", "peach")

/**
 * Enables live sequential 2-shot or 4-shot camera capture inside `LocketPhotoProcessor` via
 * `LocketBurstPhotoboothEngine` (mutually exclusive with Dual-Cam PiP & 35mm Half-Frame),
 * auto-composing a crisp `1440×1440` Photobooth collage directly onto Locket's review screen.
 */
@Suppress("unused")
val burstPhotoboothPatch = patch(
    name = "Live 4-Shot Burst Photobooth Camera",
    description = "Arm sequential 2-shot or 4-shot live camera bursts (2×2 Grid, 4-Strip, or Polaroid Duo) that auto-compose a crisp 1440×1440 Photobooth directly onto the review screen. [Toggle in Settings: Live]",
    default = true,
) {
    compatibleWith(COMPATIBILITY_LOCKET)
    category(CATEGORY_CAMERA_MEDIA)

    dependsOn(spoofFirebaseCertPatch, locketSettingsMenuPatch, liveCameraFiltersPatch, proCameraStudioPatch)

    val defaultLayout by stringOption(
        key = "defaultLayout",
        default = "grid_2x2",
        values = mapOf(
            "2×2 Grid (4 shots — Default)" to "grid_2x2",
            "2×1 Top-Bottom Split (2 shots)" to "split_2x1",
            "3-Shot Editorial Triptych (3 shots)" to "strip_3",
            "4-Photo Film Strip (4 shots)" to "strip_4",
            "Polaroid Duo (2 shots)" to "polaroid_duo",
        ),
        title = "Default Live Burst layout",
        description = "Collage layout auto-composed when armed live burst completes.",
        required = false,
    ) { value -> value in VALID_BURST_PHOTOBOOTH_LAYOUTS }

    val defaultTheme by stringOption(
        key = "defaultTheme",
        default = "white",
        values = mapOf(
            "Classic White (Default)" to "white",
            "Darkroom Black" to "black",
            "Cream Film" to "cream",
            "Pastel Pink" to "pink",
            "Soft Lavender" to "lavender",
            "Film Charcoal" to "charcoal",
            "Pastel Mint" to "mint",
            "Pastel Sky" to "sky",
            "Locket Gold" to "gold",
            "Cherry Cream" to "cherry",
            "Holo Prism" to "holo",
            "Peach Sorbet" to "peach",
        ),
        title = "Default Live Burst frame palette",
        description = "Border color used for auto-composed live Photobooth collages.",
        required = false,
    ) { value -> value in VALID_BURST_PHOTOBOOTH_THEMES }

    execute {
        val resolvedLayout = defaultLayout ?: "grid_2x2"
        if (resolvedLayout !in VALID_BURST_PHOTOBOOTH_LAYOUTS) {
            throw PatchException("defaultLayout must be one of $VALID_BURST_PHOTOBOOTH_LAYOUTS (got '$resolvedLayout').")
        }
        val resolvedTheme = defaultTheme ?: "white"
        if (resolvedTheme !in VALID_BURST_PHOTOBOOTH_THEMES) {
            throw PatchException("defaultTheme must be one of $VALID_BURST_PHOTOBOOTH_THEMES (got '$resolvedTheme').")
        }

        markFeatureAppliedInMainApplication(PatchFeatureId.BURST_PHOTOBOOTH_LIVE)
        applyPatchDefaultInMainApplication(PatchOptionId.BURST_PHOTOBOOTH_LAYOUT, resolvedLayout)
        applyPatchDefaultInMainApplication(PatchOptionId.BURST_PHOTOBOOTH_THEME, resolvedTheme)
    }
}
