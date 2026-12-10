/*
 * KazeXor Patches — Copyright (C) 2026 k4z3x0r (https://github.com/k4z3x0r/kazexor-patches)
 * SPDX-License-Identifier: GPL-3.0-or-later
 *
 * Subject to GPL-3.0 Section 7(b) & 7(c) additional terms in NOTICE:
 * Any redistribution, fork, or derivative work MUST preserve this notice
 * and visibly credit https://github.com/k4z3x0r/kazexor-patches.
 */
// patches/src/main/kotlin/app/zaxor/patches/netflix/playback/EarHealthGuardPatch.kt
// Kotlin / Morphe Patcher 2.7 (JVM 11, Android API 26) / Local Ear Health & Safe Listening Guard

package app.zaxor.patches.netflix.playback

import app.morphe.patcher.patch.booleanOption
import app.morphe.patcher.patch.intOption
import app.morphe.patcher.patch.patch
import app.zaxor.patches.netflix.settings.netflixSettingsMenuPatch
import app.zaxor.patches.netflix.shared.NetflixConstants.CATEGORY_PLAYBACK
import app.zaxor.patches.netflix.shared.NetflixConstants.COMPATIBILITY_NETFLIX
import app.zaxor.patches.netflix.shared.NetflixConstants.EXTENSION_FILE
import app.zaxor.patches.netflix.shared.NetflixFeatureId
import app.zaxor.patches.netflix.shared.applyNetflixDefault
import app.zaxor.patches.netflix.shared.markNetflixFeatureApplied

@Suppress("unused")
val earHealthGuardPatch = patch(
    name = "Ear health & safe listening guard",
    description = "Locally tracks continuous high-volume (>= 80%) headphone/Bluetooth playback and alerts you or gently lowers volume by 15% to protect hearing (100% on-device). [Toggle in Settings: Live]",
    default = false,
) {
    category(CATEGORY_PLAYBACK)
    compatibleWith(COMPATIBILITY_NETFLIX)
    dependsOn(netflixSettingsMenuPatch, playerABLoopPatch)
    extendWith(EXTENSION_FILE)

    val thresholdMin by intOption(
        key = "earHealthThresholdMin",
        default = 45,
        values = mapOf(
            "15 min" to 15,
            "30 min" to 30,
            "45 min" to 45,
            "60 min" to 60,
            "90 min" to 90,
            "120 min" to 120,
        ),
        title = "High-volume exposure threshold (minutes)",
        description = "Continuous headphone/Bluetooth playback minutes at >= 80% volume before alerting.",
        required = true,
    ) { it in 15..120 }

    val autoStepDown by booleanOption(
        key = "earHealthAutoStepDown",
        default = false,
        title = "Auto gentle volume step-down (-15%)",
        description = "When threshold is reached, gently reduce STREAM_MUSIC by 15% if the output volume is adjustable.",
        required = true,
    )

    execute {
        markNetflixFeatureApplied(NetflixFeatureId.EAR_HEALTH_GUARD)
        applyNetflixDefault("nf_ear_health_threshold_min", (thresholdMin ?: 45).toString())
        applyNetflixDefault("nf_ear_health_auto_step_down", (autoStepDown == true).toString())
    }
}
