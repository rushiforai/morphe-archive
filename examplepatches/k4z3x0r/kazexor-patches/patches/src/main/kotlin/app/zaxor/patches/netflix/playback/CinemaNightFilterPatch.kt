/*
 * KazeXor Patches — Copyright (C) 2026 k4z3x0r (https://github.com/k4z3x0r/kazexor-patches)
 * SPDX-License-Identifier: GPL-3.0-or-later
 *
 * Subject to GPL-3.0 Section 7(b) & 7(c) additional terms in NOTICE:
 * Any redistribution, fork, or derivative work MUST preserve this notice
 * and visibly credit https://github.com/k4z3x0r/kazexor-patches.
 */
// patches/src/main/kotlin/app/zaxor/patches/netflix/playback/CinemaNightFilterPatch.kt
// Kotlin / Morphe Patcher 2.7 (JVM 11, Android API 26) / Cinema blue-light night filter, Extra-Dim & OLED Blackout

package app.zaxor.patches.netflix.playback

import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.patch.intOption
import app.morphe.patcher.patch.stringOption
import app.zaxor.patches.netflix.settings.netflixSettingsMenuPatch
import app.zaxor.patches.netflix.shared.NetflixConstants.CATEGORY_PLAYBACK
import app.zaxor.patches.netflix.shared.NetflixConstants.COMPATIBILITY_NETFLIX
import app.zaxor.patches.netflix.shared.NetflixConstants.EXTENSION_FILE
import app.zaxor.patches.netflix.shared.NetflixFeatureId
import app.zaxor.patches.netflix.shared.applyNetflixDefault
import app.zaxor.patches.netflix.shared.ensureApplicationOnCreateHooked
import app.zaxor.patches.netflix.shared.markNetflixFeatureApplied

@Suppress("unused")
val cinemaNightFilterPatch = bytecodePatch(
    name = "Cinema night filter, Extra-Dim & OLED Blackout",
    description = "Adds Extra-Dim (below 1% brightness), warm blue-light night tint (Warm / Candle / Amber), and 1-tap OLED pure-black screen blackout to PlayerActivity. [Toggle in Settings: Live]",
    default = false,
) {
    category(CATEGORY_PLAYBACK)
    compatibleWith(COMPATIBILITY_NETFLIX)
    dependsOn(netflixSettingsMenuPatch)
    extendWith(EXTENSION_FILE)

    val defaultDimPercent by intOption(
        key = "defaultNightDimPercent",
        default = 20,
        values = mapOf(
            "0% (Tint only)" to 0,
            "20% Extra-Dim" to 20,
            "40% Extra-Dim" to 40,
            "60% Extra-Dim" to 60,
            "75% Deep Dim" to 75,
        ),
        title = "Default Extra-Dim strength",
        description = "Initial dark dimming intensity layered over the player.",
        required = true,
    ) { it in 0..80 }

    val defaultTintMode by stringOption(
        key = "defaultNightTintMode",
        default = "warm",
        values = mapOf(
            "No Tint (Dim only)" to "off",
            "Warm 3400K" to "warm",
            "Candle 2700K" to "candle",
            "Deep Amber" to "amber",
        ),
        title = "Default blue-light tint",
        description = "Initial warm color filter for comfortable late-night watching.",
        required = true,
    ) { it in setOf("off", "warm", "candle", "amber") }

    execute {
        markNetflixFeatureApplied(NetflixFeatureId.CINEMA_NIGHT_FILTER)
        applyNetflixDefault("nf_night_dim_pct", (defaultDimPercent ?: 20).toString())
        applyNetflixDefault("nf_night_tint_mode", defaultTintMode ?: "warm")
        ensureApplicationOnCreateHooked()
    }
}
