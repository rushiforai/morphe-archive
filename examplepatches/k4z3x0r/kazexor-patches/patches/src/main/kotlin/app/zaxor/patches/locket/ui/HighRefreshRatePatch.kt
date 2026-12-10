/*
 * KazeXor Patches — Copyright (C) 2026 k4z3x0r (https://github.com/k4z3x0r/kazexor-patches)
 * SPDX-License-Identifier: GPL-3.0-or-later
 *
 * Subject to GPL-3.0 Section 7(b) & 7(c) additional terms in NOTICE:
 * Any redistribution, fork, or derivative work MUST preserve this notice
 * and visibly credit https://github.com/k4z3x0r/kazexor-patches.
 */
// patches/src/main/kotlin/app/zaxor/patches/locket/ui/HighRefreshRatePatch.kt
// Kotlin / Morphe Patcher (JVM 11, Android API 26) / Locket Widget High Refresh Rate (120Hz / Max Display Mode) patch

package app.zaxor.patches.locket.ui

import app.morphe.patcher.patch.patch
import app.morphe.patcher.patch.stringOption
import app.zaxor.patches.locket.network.spoofFirebaseCertPatch
import app.zaxor.patches.locket.settings.locketSettingsMenuPatch
import app.zaxor.patches.locket.shared.Constants.CATEGORY_GOLD_APPEARANCE
import app.zaxor.patches.locket.shared.Constants.COMPATIBILITY_LOCKET
import app.zaxor.patches.locket.shared.PatchFeatureId
import app.zaxor.patches.locket.shared.PatchOptionId
import app.zaxor.patches.locket.shared.applyPatchDefaultInMainApplication
import app.zaxor.patches.locket.shared.markFeatureAppliedInMainApplication

private val ALLOWED_REFRESH_MODES = setOf("max", "hz90", "hz60")

/**
 * Attachment: `MainActivity.onResume` via `LocketPatchesEntry.applyWindowPreferences` and
 * `LocketDisplayRefresh.applyRefreshRate`.
 * Mechanism: Selects the highest matching physical-resolution `Display.Mode` (`preferredDisplayModeId`
 * + `preferredRefreshRate`) so Android OEM skins (HyperOS, MIUI, OneUI) keep Locket rendering at
 * 120Hz / 144Hz instead of throttling React Native surfaces to 60Hz.
 * Constraint: Live toggleable and mode-switchable in Zaxor Locket Settings (default ON).
 */
@Suppress("unused")
val highRefreshRatePatch = patch(
    name = "High refresh rate (120Hz)",
    description = "Locks Locket's display window to your screen's highest supported refresh rate (120Hz/144Hz, or optional 90Hz/60Hz cap) to prevent OEM 60Hz throttling. [Toggle in Settings: Live]",
    default = true,
) {
    compatibleWith(COMPATIBILITY_LOCKET)
    category(CATEGORY_GOLD_APPEARANCE)

    dependsOn(spoofFirebaseCertPatch, locketSettingsMenuPatch)

    val refreshMode by stringOption(
        key = "refreshMode",
        default = "max",
        values = mapOf(
            "Maximum Hz (120Hz / 144Hz)" to "max",
            "Balanced (90Hz cap)" to "hz90",
            "Battery saver (60Hz cap)" to "hz60",
        ),
        title = "Default target refresh rate",
        description = "Preferred display refresh rate mode requested on MainActivity (live customizable in Settings).",
        required = false,
    ) { value -> value in ALLOWED_REFRESH_MODES }

    execute {
        markFeatureAppliedInMainApplication(PatchFeatureId.HIGH_REFRESH_RATE)
        val resolvedMode = (refreshMode ?: "max").takeIf { it in ALLOWED_REFRESH_MODES } ?: "max"
        applyPatchDefaultInMainApplication(PatchOptionId.DISPLAY_REFRESH_MODE, resolvedMode)
    }
}
