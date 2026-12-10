/*
 * KazeXor Patches — Copyright (C) 2026 k4z3x0r (https://github.com/k4z3x0r/kazexor-patches)
 * SPDX-License-Identifier: GPL-3.0-or-later
 *
 * Subject to GPL-3.0 Section 7(b) & 7(c) additional terms in NOTICE:
 * Any redistribution, fork, or derivative work MUST preserve this notice
 * and visibly credit https://github.com/k4z3x0r/kazexor-patches.
 */
// patches/src/main/kotlin/app/zaxor/patches/netflix/appearance/AppRefreshRatePatch.kt
// Kotlin / Morphe Patcher 2.7 (JVM 11, Android API 26) / Display refresh rate control (60Hz / 90Hz / 120Hz / Smart)

package app.zaxor.patches.netflix.appearance

import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.patch.stringOption
import app.zaxor.patches.netflix.settings.netflixSettingsMenuPatch
import app.zaxor.patches.netflix.shared.NetflixConstants.CATEGORY_APPEARANCE
import app.zaxor.patches.netflix.shared.NetflixConstants.COMPATIBILITY_NETFLIX
import app.zaxor.patches.netflix.shared.NetflixConstants.EXTENSION_FILE
import app.zaxor.patches.netflix.shared.NetflixFeatureId
import app.zaxor.patches.netflix.shared.applyNetflixDefault
import app.zaxor.patches.netflix.shared.ensureApplicationOnCreateHooked
import app.zaxor.patches.netflix.shared.markNetflixFeatureApplied

@Suppress("unused")
val appRefreshRatePatch = bytecodePatch(
    name = "App refresh rate (60Hz / 90Hz / 120Hz)",
    description = "Controls Netflix's display refresh rate: Smart Cinema (120Hz silky Browse + 60Hz battery-saving Player) or locked 60Hz, 90Hz, or 120Hz. [Toggle in Settings: Live]",
    default = false,
) {
    category(CATEGORY_APPEARANCE)
    compatibleWith(COMPATIBILITY_NETFLIX)
    dependsOn(netflixSettingsMenuPatch)
    extendWith(EXTENSION_FILE)

    val defaultMode by stringOption(
        key = "defaultRefreshRateMode",
        default = "smart",
        values = mapOf(
            "Smart Cinema (120Hz Browse + 60Hz Player)" to "smart",
            "System Auto" to "auto",
            "120Hz (Max Smooth)" to "120",
            "90Hz (Balanced)" to "90",
            "60Hz (Battery Saver)" to "60",
        ),
        title = "Default refresh rate mode",
        description = "Initial refresh rate profile when enabled in Settings.",
        required = true,
    ) { it in setOf("auto", "smart", "120", "90", "60") }

    execute {
        markNetflixFeatureApplied(NetflixFeatureId.APP_REFRESH_RATE)
        applyNetflixDefault("nf_refresh_rate_mode", defaultMode ?: "smart")
        ensureApplicationOnCreateHooked()
    }
}
