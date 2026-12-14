/*
 * KazeXor Patches — Copyright (C) 2026 k4z3x0r (https://github.com/k4z3x0r/kazexor-patches)
 * SPDX-License-Identifier: GPL-3.0-or-later
 *
 * Subject to GPL-3.0 Section 7(b) & 7(c) additional terms in NOTICE:
 * Any redistribution, fork, or derivative work MUST preserve this notice
 * and visibly credit https://github.com/k4z3x0r/kazexor-patches.
 */
// patches/src/main/kotlin/app/zaxor/patches/netflix/playback/AudioDspSuitePatch.kt
// Kotlin / Morphe Patcher 2.7 (JVM 11, Android API 26) / Consolidated Cinema Audio DSP, EQ, Balance & Ear Guard

package app.zaxor.patches.netflix.playback

import app.morphe.patcher.patch.intOption
import app.morphe.patcher.patch.patch
import app.morphe.patcher.patch.stringOption
import app.zaxor.patches.netflix.settings.netflixSettingsMenuPatch
import app.zaxor.patches.netflix.shared.NetflixConstants.CATEGORY_PLAYBACK
import app.zaxor.patches.netflix.shared.NetflixConstants.COMPATIBILITY_NETFLIX
import app.zaxor.patches.netflix.shared.NetflixConstants.EXTENSION_FILE
import app.zaxor.patches.netflix.shared.NetflixFeatureId
import app.zaxor.patches.netflix.shared.markNetflixFeatureApplied

@Suppress("unused")
val audioDspSuitePatch = patch(
    name = "Cinema Loudness Boost, 5-Band EQ & Channel Balance",
    description = "Hardware LoudnessEnhancer (+3..+15 dB), 5-Band Cinema EQ, Night DRC, stereo L/R balance, per-device DSP profiles, and Ear Health Guard.",
    default = true,
) {
    category(CATEGORY_PLAYBACK)
    compatibleWith(COMPATIBILITY_NETFLIX)
    dependsOn(netflixSettingsMenuPatch)
    extendWith(EXTENSION_FILE)

    val defaultGainDb by intOption(
        key = "defaultAudioBoostDb",
        default = 6,
        title = "Default volume boost gain (dB)",
        description = "Initial LoudnessEnhancer boost level (0–15 dB).",
        required = true,
    ) { it in 0..15 }

    val defaultDspPreset by stringOption(
        key = "defaultAudioDspPreset",
        default = "off",
        title = "Default Cinema DSP preset",
        description = "Initial EQ/DRC preset (off, night, dialogue, bass).",
        required = true,
    ) { it in setOf("off", "night", "dialogue", "bass") }

    val defaultBalancePct by intOption(
        key = "defaultAudioBalancePct",
        default = 0,
        title = "Default stereo balance (%)",
        description = "Initial Left/Right channel bias (-100 to +100).",
        required = true,
    ) { it in -100..100 }

    execute {
        applyAudioVolumeBoost(defaultGainDb ?: 6, defaultDspPreset ?: "off")
        applyAudioChannelBalance(defaultBalancePct ?: 0)
        markNetflixFeatureApplied(NetflixFeatureId.PER_DEVICE_AUDIO_PROFILES)
        markNetflixFeatureApplied(NetflixFeatureId.EAR_HEALTH_GUARD)
    }
}
