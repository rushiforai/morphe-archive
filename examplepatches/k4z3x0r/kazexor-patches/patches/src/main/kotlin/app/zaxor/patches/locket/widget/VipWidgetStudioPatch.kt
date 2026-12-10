/*
 * KazeXor Patches — Copyright (C) 2026 k4z3x0r (https://github.com/k4z3x0r/kazexor-patches)
 * SPDX-License-Identifier: GPL-3.0-or-later
 *
 * Subject to GPL-3.0 Section 7(b) & 7(c) additional terms in NOTICE:
 * Any redistribution, fork, or derivative work MUST preserve this notice
 * and visibly credit https://github.com/k4z3x0r/kazexor-patches.
 */
// patches/src/main/kotlin/app/zaxor/patches/locket/widget/VipWidgetStudioPatch.kt
// Kotlin / Morphe Patcher (JVM 11, Android API 26) / VIP-Only Home Widget, Slideshow & Decorative Frames

package app.zaxor.patches.locket.widget

import app.morphe.patcher.patch.patch
import app.morphe.patcher.patch.stringOption
import app.zaxor.patches.locket.network.spoofFirebaseCertPatch
import app.zaxor.patches.locket.settings.locketSettingsMenuPatch
import app.zaxor.patches.locket.share.autoSaveVipMomentsPatch
import app.zaxor.patches.locket.shared.Constants.CATEGORY_SYSTEM_TOOLS
import app.zaxor.patches.locket.shared.Constants.COMPATIBILITY_LOCKET
import app.zaxor.patches.locket.shared.PatchFeatureId
import app.zaxor.patches.locket.shared.PatchOptionId
import app.zaxor.patches.locket.shared.applyPatchDefaultInMainApplication
import app.zaxor.patches.locket.shared.markFeatureAppliedInMainApplication

private val ALLOWED_WIDGET_MODES = setOf("off", "vip_latest", "vip_slideshow", "favorites_slideshow")
private val ALLOWED_WIDGET_FRAMES = setOf("none", "gold_glow", "neon_cyber", "polaroid", "pastel_sakura", "retro_vhs", "mint_sky", "y2k_chrome", "starry_night", "floral_rose", "cherry", "holo", "peach", "blue_cloud", "daily_rotate")

/**
 * Attachment: Shares `AppWidgetManager.updateAppWidget(I, RemoteViews)` hook via
 * `cleanMinimalWidgetPatch` (`LocketCleanWidget.apply` -> `LocketVipWidgetEngine.apply`).
 * Mechanism: Replaces `locket_image_view` on the home-screen widget with latest or rotating
 * VIP/Favorites photos framed in Gold Glow, Neon Cyber, or Polaroid borders, plus live preview studio.
 */
@Suppress("unused")
val vipWidgetStudioPatch = patch(
    name = "VIP home widget, slideshow & frames",
    description = "Pin VIP or Favorite photos onto the home-screen widget with rotating slideshow and Gold Glow, Neon Cyber or Polaroid frames. [Toggle in Settings: Live]",
    default = true,
) {
    compatibleWith(COMPATIBILITY_LOCKET)
    category(CATEGORY_SYSTEM_TOOLS)

    dependsOn(
        spoofFirebaseCertPatch,
        locketSettingsMenuPatch,
        cleanMinimalWidgetPatch,
        autoSaveVipMomentsPatch,
    )

    val vipWidgetMode by stringOption(
        key = "vipWidgetMode",
        default = "off",
        values = mapOf(
            "Off (Stock feed)" to "off",
            "Latest VIP Photo Only" to "vip_latest",
            "VIP Photo Slideshow" to "vip_slideshow",
            "Pinned Favorites Slideshow" to "favorites_slideshow",
        ),
        title = "Default VIP Widget photo mode",
        description = "Controls whether the home widget stays stock or displays VIP/Favorite photos.",
        required = false,
    ) { value -> value in ALLOWED_WIDGET_MODES }

    val vipWidgetFrame by stringOption(
        key = "vipWidgetFrame",
        default = "none",
        values = mapOf(
            "None (Clean)" to "none",
            "Gold Glow Border" to "gold_glow",
            "Neon Cyber Glow" to "neon_cyber",
            "Classic Polaroid VIP" to "polaroid",
            "Pastel Sakura Glow" to "pastel_sakura",
            "Retro VHS Film" to "retro_vhs",
            "Pastel Mint Sky" to "mint_sky",
            "Y2K Chrome" to "y2k_chrome",
            "Starry Night" to "starry_night",
            "Floral Rose" to "floral_rose",
            "Cherry Cream" to "cherry",
            "Holo Prism" to "holo",
            "Peach Sorbet" to "peach",
            "Sky Cloud" to "blue_cloud",
            "Daily Auto-Rotate" to "daily_rotate",
        ),
        title = "Default VIP Widget frame style",
        description = "Decorative frame painted around the widget photo.",
        required = false,
    ) { value -> value in ALLOWED_WIDGET_FRAMES }

    execute {
        markFeatureAppliedInMainApplication(PatchFeatureId.VIP_WIDGET_STUDIO)
        val resolvedMode = (vipWidgetMode ?: "off").takeIf { it in ALLOWED_WIDGET_MODES } ?: "off"
        val resolvedFrame = (vipWidgetFrame ?: "none").takeIf { it in ALLOWED_WIDGET_FRAMES } ?: "none"
        applyPatchDefaultInMainApplication(PatchOptionId.VIP_WIDGET_MODE, resolvedMode)
        applyPatchDefaultInMainApplication(PatchOptionId.VIP_WIDGET_FRAME, resolvedFrame)
    }
}
