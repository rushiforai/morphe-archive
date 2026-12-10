/*
 * KazeXor Patches — Copyright (C) 2026 k4z3x0r (https://github.com/k4z3x0r/kazexor-patches)
 * SPDX-License-Identifier: GPL-3.0-or-later
 *
 * Subject to GPL-3.0 Section 7(b) & 7(c) additional terms in NOTICE:
 * Any redistribution, fork, or derivative work MUST preserve this notice
 * and visibly credit https://github.com/k4z3x0r/kazexor-patches.
 */
// patches/src/main/kotlin/app/zaxor/patches/netflix/ads/DeclutterHomeFeedPatch.kt
// Kotlin / Morphe Patcher 2.7 (JVM 11, Android API 26) / Filter Billboard, Coming Soon, Top 10 & Clips from Home

package app.zaxor.patches.netflix.ads

import app.morphe.patcher.patch.booleanOption
import app.morphe.patcher.patch.patch
import app.zaxor.patches.netflix.settings.netflixSettingsMenuPatch
import app.zaxor.patches.netflix.shared.NetflixConstants.CATEGORY_ADS
import app.zaxor.patches.netflix.shared.NetflixConstants.COMPATIBILITY_NETFLIX
import app.zaxor.patches.netflix.shared.NetflixConstants.EXTENSION_FILE
import app.zaxor.patches.netflix.shared.NetflixFeatureId
import app.zaxor.patches.netflix.shared.applyNetflixDefault
import app.zaxor.patches.netflix.shared.ensureHomeRowsFiltered
import app.zaxor.patches.netflix.shared.markNetflixFeatureApplied

@Suppress("unused")
val declutterHomeFeedPatch = patch(
    name = "Declutter Home feed rows",
    description = "Selectively hides promo Billboard, Coming Soon / Trailers / Reminders, Top 10, and Clips / Trending rows from the Home feed. [Toggle in Settings: Live (pull-to-refresh)]",
    default = false,
) {
    category(CATEGORY_ADS)
    compatibleWith(COMPATIBILITY_NETFLIX)
    dependsOn(netflixSettingsMenuPatch)
    extendWith(EXTENSION_FILE)

    val hideBillboard by booleanOption(
        key = "hideBillboard",
        default = false,
        title = "Hide top Billboard hero banner",
        description = "Hide the large top promo Billboard row on Home.",
        required = true,
    )
    val hideComingSoon by booleanOption(
        key = "hideComingSoon",
        default = true,
        title = "Hide Coming Soon / Reminders / Trailers",
        description = "Hide upcoming promo rows, reminders, and trailer carousels.",
        required = true,
    )
    val hideTopTen by booleanOption(
        key = "hideTopTen",
        default = false,
        title = "Hide Top 10 rows",
        description = "Hide Top 10 (mostWatched) ranking rows.",
        required = true,
    )
    val hideTrendingClips by booleanOption(
        key = "hideTrendingClips",
        default = true,
        title = "Hide Clips / Trending / Behind-the-Scenes",
        description = "Hide verticalClipSingleModule, trendingNow, and behind-the-scenes promo rows.",
        required = true,
    )

    execute {
        markNetflixFeatureApplied(NetflixFeatureId.DECLUTTER_HOME_FEED)
        applyNetflixDefault("nf_hide_billboard", (hideBillboard == true).toString())
        applyNetflixDefault("nf_hide_coming_soon", (hideComingSoon == true).toString())
        applyNetflixDefault("nf_hide_top_ten", (hideTopTen == true).toString())
        applyNetflixDefault("nf_hide_trending_clips", (hideTrendingClips == true).toString())

        ensureHomeRowsFiltered()
    }
}
