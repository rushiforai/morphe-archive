/*
 * KazeXor Patches — Copyright (C) 2026 k4z3x0r (https://github.com/k4z3x0r/kazexor-patches)
 * SPDX-License-Identifier: GPL-3.0-or-later
 *
 * Subject to GPL-3.0 Section 7(b) & 7(c) additional terms in NOTICE:
 * Any redistribution, fork, or derivative work MUST preserve this notice
 * and visibly credit https://github.com/k4z3x0r/kazexor-patches.
 */
// patches/src/main/kotlin/app/zaxor/patches/locket/widget/WidgetBatteryThrottlePatch.kt
// Kotlin / Morphe Patcher (JVM 11, Android API 26) / Battery-aware home-screen widget refresh throttle

package app.zaxor.patches.locket.widget

import app.morphe.patcher.patch.patch
import app.zaxor.patches.locket.network.spoofFirebaseCertPatch
import app.zaxor.patches.locket.settings.locketSettingsMenuPatch
import app.zaxor.patches.locket.shared.Constants.CATEGORY_SYSTEM_TOOLS
import app.zaxor.patches.locket.shared.Constants.COMPATIBILITY_LOCKET
import app.zaxor.patches.locket.shared.PatchFeatureId
import app.zaxor.patches.locket.shared.markFeatureAppliedInMainApplication

@Suppress("unused")
val widgetBatteryThrottlePatch = patch(
    name = "Battery-aware widget refresh throttle",
    description = "Automatically relaxes home-screen widget background polling to 60 minutes when Android Battery Saver is active or battery drops to <=15%, without mutating your saved refresh interval. [Toggle in Settings: Live]",
    default = true,
) {
    compatibleWith(COMPATIBILITY_LOCKET)
    category(CATEGORY_SYSTEM_TOOLS)

    dependsOn(spoofFirebaseCertPatch, locketSettingsMenuPatch, widgetControlPatch)

    execute {
        markFeatureAppliedInMainApplication(PatchFeatureId.WIDGET_BATTERY_THROTTLE)
    }
}
