/*
 * KazeXor Patches — Copyright (C) 2026 k4z3x0r (https://github.com/k4z3x0r/kazexor-patches)
 * SPDX-License-Identifier: GPL-3.0-or-later
 *
 * Subject to GPL-3.0 Section 7(b) & 7(c) additional terms in NOTICE:
 * Any redistribution, fork, or derivative work MUST preserve this notice
 * and visibly credit https://github.com/k4z3x0r/kazexor-patches.
 */
// patches/src/main/kotlin/app/zaxor/patches/locket/camera/RetroDateStampPatch.kt
// Kotlin / Morphe Patcher (JVM 11, Android API 26) / Glowing 90s film-camera date stamp on photos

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
import app.zaxor.patches.locket.shared.ensurePhotoPipelineHooked
import app.zaxor.patches.locket.shared.markFeatureAppliedInMainApplication

private val ALLOWED_STAMP_STYLES = setOf(
    "film_yy_mm_dd",
    "film_dd_mm_yy",
    "film_datetime",
    "minimal_white",
)

private val ALLOWED_STAMP_POSITIONS = setOf("bottom_right", "bottom_left", "top_right", "top_left")
private val ALLOWED_STAMP_COLORS = setOf("amber", "gold", "white", "red", "cyan")

/**
 * Imprints an authentic glowing amber-orange 90s film-camera date stamp (e.g. `'26 12 06`) onto
 * the bottom-right corner of captured camera snapshots and gallery uploads inside Locket's native
 * Bitmap pipeline. Defaults to OFF in Zaxor Locket Settings and toggles live with 4 format styles.
 */
@Suppress("unused")
val retroDateStampPatch = patch(
    name = "Retro film date stamp",
    description = "Imprints a glowing 90s film-camera date stamp ('26 12 06) in the bottom-right corner of captured and uploaded Moment photos with 4 styles. [Toggle in Settings: Live, default OFF]",
    default = true,
) {
    compatibleWith(COMPATIBILITY_LOCKET)
    category(CATEGORY_CAMERA_MEDIA)

    dependsOn(spoofFirebaseCertPatch, locketSettingsMenuPatch)

    val dateStampStyle by stringOption(
        key = "dateStampStyle",
        default = "film_yy_mm_dd",
        values = mapOf(
            "Retro '26 12 06 (Default)" to "film_yy_mm_dd",
            "Film 06.12.26" to "film_dd_mm_yy",
            "Full '26 12 06  20:30" to "film_datetime",
            "Minimal White 2026.12.06" to "minimal_white",
        ),
        title = "Default date stamp style",
        description = "Initial format for the film date imprint (can be changed live in Settings).",
        required = false,
    ) { value -> value in ALLOWED_STAMP_STYLES }

    val dateStampPosition by stringOption(
        key = "dateStampPosition",
        default = "bottom_right",
        values = mapOf(
            "Bottom-right (Default)" to "bottom_right",
            "Bottom-left" to "bottom_left",
            "Top-right" to "top_right",
            "Top-left" to "top_left",
        ),
        title = "Default date stamp corner",
        description = "Corner position for the retro date imprint (can be changed live in Settings).",
        required = false,
    ) { value -> value in ALLOWED_STAMP_POSITIONS }

    val dateStampColor by stringOption(
        key = "dateStampColor",
        default = "amber",
        values = mapOf(
            "Classic Amber Orange (Default)" to "amber",
            "Golden Yellow" to "gold",
            "Crisp White" to "white",
            "Vintage Red" to "red",
            "Neon Cyan" to "cyan",
        ),
        title = "Default LED glow color",
        description = "Quartz LED glow color for the date stamp (can be changed live in Settings).",
        required = false,
    ) { value -> value in ALLOWED_STAMP_COLORS }

    execute {
        markFeatureAppliedInMainApplication(PatchFeatureId.RETRO_DATE_STAMP)

        val resolvedStyle = (dateStampStyle ?: "film_yy_mm_dd").takeIf { it in ALLOWED_STAMP_STYLES }
            ?: "film_yy_mm_dd"
        val resolvedPos = (dateStampPosition ?: "bottom_right").takeIf { it in ALLOWED_STAMP_POSITIONS }
            ?: "bottom_right"
        val resolvedColor = (dateStampColor ?: "amber").takeIf { it in ALLOWED_STAMP_COLORS }
            ?: "amber"
        applyPatchDefaultInMainApplication(PatchOptionId.DATE_STAMP_STYLE, resolvedStyle)
        applyPatchDefaultInMainApplication(PatchOptionId.DATE_STAMP_POSITION, resolvedPos)
        applyPatchDefaultInMainApplication(PatchOptionId.DATE_STAMP_COLOR, resolvedColor)

        ensurePhotoPipelineHooked()
    }
}
