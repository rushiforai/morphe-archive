/*
 * KazeXor Patches — Copyright (C) 2026 k4z3x0r (https://github.com/k4z3x0r/kazexor-patches)
 * SPDX-License-Identifier: GPL-3.0-or-later
 *
 * Subject to GPL-3.0 Section 7(b) & 7(c) additional terms in NOTICE:
 * Any redistribution, fork, or derivative work MUST preserve this notice
 * and visibly credit https://github.com/k4z3x0r/kazexor-patches.
 */
// patches/src/main/kotlin/app/zaxor/patches/netflix/playback/PlayerOrientationPatch.kt
// Kotlin / Morphe Patcher 2.7 (JVM 11, Android API 26) / Custom player orientation lock

package app.zaxor.patches.netflix.playback

import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.patch.stringOption
import app.zaxor.patches.netflix.settings.netflixSettingsMenuPatch
import app.zaxor.patches.netflix.shared.NetflixConstants.CATEGORY_PLAYBACK
import app.zaxor.patches.netflix.shared.NetflixConstants.COMPATIBILITY_NETFLIX
import app.zaxor.patches.netflix.shared.NetflixConstants.EXTENSION_FILE
import app.zaxor.patches.netflix.shared.NetflixFeatureId
import app.zaxor.patches.netflix.shared.applyNetflixDefault
import app.zaxor.patches.netflix.shared.ensureOrientationIntercepted
import app.zaxor.patches.netflix.shared.markNetflixFeatureApplied

@Suppress("unused")
val playerOrientationPatch = bytecodePatch(
    name = "Custom player orientation lock",
    description = "Lets you lock PlayerActivity to Landscape, Reverse Landscape, Sensor Landscape, Auto-Sensor, or Portrait (one-handed viewing in bed). [Toggle in Settings: Live]",
    default = false,
) {
    category(CATEGORY_PLAYBACK)
    compatibleWith(COMPATIBILITY_NETFLIX)
    dependsOn(netflixSettingsMenuPatch)
    extendWith(EXTENSION_FILE)

    val defaultOrientation by stringOption(
        key = "defaultPlayerOrientation",
        default = "default",
        values = mapOf(
            "Default (Follow Netflix / Rotation Lock)" to "default",
            "Auto-Sensor (All rotations)" to "auto_sensor",
            "Landscape" to "landscape",
            "Reverse Landscape" to "reverse_landscape",
            "Sensor Landscape (2-way)" to "sensor_landscape",
            "Portrait (One-handed)" to "portrait",
        ),
        title = "Default player orientation lock",
        description = "Initial player orientation when enabled in Settings.",
        required = true,
    ) { it in setOf("default", "auto_sensor", "landscape", "reverse_landscape", "sensor_landscape", "portrait") }

    execute {
        markNetflixFeatureApplied(NetflixFeatureId.PLAYER_ORIENTATION)
        applyNetflixDefault("nf_player_orientation_mode", defaultOrientation ?: "default")
        ensureOrientationIntercepted()
    }
}
