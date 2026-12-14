/*
 * KazeXor Patches — Copyright (C) 2026 k4z3x0r (https://github.com/k4z3x0r/kazexor-patches)
 * SPDX-License-Identifier: GPL-3.0-or-later
 *
 * Subject to GPL-3.0 Section 7(b) & 7(c) additional terms in NOTICE:
 * Any redistribution, fork, or derivative work MUST preserve this notice
 * and visibly credit https://github.com/k4z3x0r/kazexor-patches.
 */
// patches/src/main/kotlin/app/zaxor/patches/netflix/appearance/WatchTimeGuardPatch.kt
// Kotlin / Morphe Patcher 2.7 (JVM 11, Android API 26) / Local binge-watch time reminder

package app.zaxor.patches.netflix.appearance

import app.morphe.patcher.patch.intOption
import app.morphe.patcher.patch.patch
import app.zaxor.patches.netflix.playback.playerToolboxAndDownloadsPatch
import app.zaxor.patches.netflix.settings.netflixSettingsMenuPatch
import app.zaxor.patches.netflix.shared.NetflixConstants.CATEGORY_APPEARANCE
import app.zaxor.patches.netflix.shared.NetflixConstants.COMPATIBILITY_NETFLIX
import app.zaxor.patches.netflix.shared.NetflixConstants.EXTENSION_FILE
import app.zaxor.patches.netflix.shared.NetflixFeatureId
import app.zaxor.patches.netflix.shared.applyNetflixDefault
import app.zaxor.patches.netflix.shared.markNetflixFeatureApplied

private val watchGuardMinutesOption = intOption(
    key = "watchGuardIntervalMinutes",
    default = 60,
    values = mapOf(
        "30 min" to 30,
        "45 min" to 45,
        "60 min" to 60,
        "90 min" to 90,
        "120 min" to 120,
    ),
    title = "Watch-time reminder interval",
    description = "Continuous playback minutes before showing a gentle local break reminder.",
    required = true,
) { it in 15..240 }

@Suppress("unused")
val watchTimeGuardPatch = patch(
    name = "Watch-Time Binge Guard & Sparkline",
    description = "Tracks local 7-day watch-time sparklines and provides gentle binge-session and bedtime pacer alerts.",
    default = true,
) {
    category(CATEGORY_APPEARANCE)
    compatibleWith(COMPATIBILITY_NETFLIX)
    dependsOn(netflixSettingsMenuPatch, playerToolboxAndDownloadsPatch)
    extendWith(EXTENSION_FILE)
    watchGuardMinutesOption()

    execute {
        markNetflixFeatureApplied(NetflixFeatureId.WATCH_TIME_GUARD)
        markNetflixFeatureApplied(NetflixFeatureId.TRAKT_SCROBBLER)
        applyNetflixDefault("nf_watch_guard_minutes", (watchGuardMinutesOption.value ?: 60).toString())
    }
}
