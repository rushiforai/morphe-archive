/*
 * KazeXor Patches — Copyright (C) 2026 k4z3x0r (https://github.com/k4z3x0r/kazexor-patches)
 * SPDX-License-Identifier: GPL-3.0-or-later
 *
 * Subject to GPL-3.0 Section 7(b) & 7(c) additional terms in NOTICE:
 * Any redistribution, fork, or derivative work MUST preserve this notice
 * and visibly credit https://github.com/k4z3x0r/kazexor-patches.
 */
// patches/src/main/kotlin/app/zaxor/patches/locket/camera/HalfFrameDiptychPatch.kt
// Kotlin / Morphe Patcher (JVM 11, Android API 26) / Olympus Pen F 35mm Half-Frame Diptych Camera & Studio

package app.zaxor.patches.locket.camera

import app.morphe.patcher.patch.booleanOption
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

private val ALLOWED_HALF_FRAME_STYLES = setOf("kodak_sprocket", "classic_black", "minimal_white")

/**
 * Adds an Olympus Pen F 35mm Half-Frame 2-in-1 Diptych camera capture pipeline (2 sequential shots
 * merged into one 17A | 18A split film frame) plus an interactive 2-photo Gallery Half-Frame Studio.
 */
@Suppress("unused")
val halfFrameDiptychPatch = patch(
    name = "35mm Half-Frame Diptych camera",
    description = "Adds an Olympus Pen F 35mm Half-Frame 2-shot split camera pipeline (17A | 18A) with Kodak sprockets, Classic Black & Minimal White frames, plus an interactive 2-photo Gallery Studio. [Toggle in Settings: Live]",
    default = true,
) {
    compatibleWith(COMPATIBILITY_LOCKET)
    category(CATEGORY_CAMERA_MEDIA)

    dependsOn(spoofFirebaseCertPatch, locketSettingsMenuPatch, liveCameraFiltersPatch)

    val halfFrameStyle by stringOption(
        key = "halfFrameStyle",
        default = "kodak_sprocket",
        values = mapOf(
            "Kodak 35mm Sprocket (Default)" to "kodak_sprocket",
            "Classic Black Film" to "classic_black",
            "Minimal White Gallery" to "minimal_white",
        ),
        title = "Half-Frame film strip style",
        description = "Default border style for 35mm Half-Frame 2-in-1 diptychs.",
        required = false,
    ) { value -> value in ALLOWED_HALF_FRAME_STYLES }

    val halfFrameSwapSides by booleanOption(
        key = "halfFrameSwapSides",
        default = false,
        title = "Swap Left & Right frames",
        description = "Places Shot #2 on the left half (17A) and Shot #1 on the right half (18A).",
        required = false,
    )

    execute {
        markFeatureAppliedInMainApplication(PatchFeatureId.HALF_FRAME_DIPTYCH)

        val resolvedStyle = (halfFrameStyle ?: "kodak_sprocket")
            .takeIf { it in ALLOWED_HALF_FRAME_STYLES } ?: "kodak_sprocket"
        applyPatchDefaultInMainApplication(PatchOptionId.HALF_FRAME_STYLE, resolvedStyle)
        applyPatchDefaultInMainApplication(PatchOptionId.HALF_FRAME_SWAP_SIDES, (halfFrameSwapSides ?: false).toString())
    }
}
