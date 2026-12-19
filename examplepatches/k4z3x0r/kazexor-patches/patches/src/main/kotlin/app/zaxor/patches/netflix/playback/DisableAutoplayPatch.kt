/*
 * Portions derived from https://github.com/semicoloncolonel/mobile-morphe-patches (GPL-3.0)
 * Modified by https://github.com/k4z3x0r/kazexor-patches
 * SPDX-License-Identifier: GPL-3.0-or-later
 */
// patches/src/main/kotlin/app/zaxor/patches/netflix/playback/DisableAutoplayPatch.kt
// Kotlin / Morphe Patcher 2.7 (JVM 11, Android API 26) / KazeXor autoplay policy binder

package app.zaxor.patches.netflix.playback

import app.morphe.patcher.patch.booleanOption
import app.morphe.patcher.patch.patch
import app.zaxor.patches.netflix.settings.netflixSettingsMenuPatch
import app.zaxor.patches.netflix.shared.NetflixConstants.CATEGORY_PLAYBACK
import app.zaxor.patches.netflix.shared.NetflixConstants.COMPATIBILITY_NETFLIX
import app.zaxor.patches.netflix.shared.NetflixConstants.EXTENSION_FILE
import app.zaxor.patches.netflix.shared.NetflixFeatureId
import app.zaxor.patches.netflix.shared.NetflixPolicyBinder.JsonBooleanKeyRule
import app.zaxor.patches.netflix.shared.NetflixPolicyBinder.bindProfileJsonBooleanGetters
import app.zaxor.patches.netflix.shared.applyNetflixDefault
import app.zaxor.patches.netflix.shared.markNetflixFeatureApplied

@Suppress("unused")
val disableAutoplayPatch = patch(
    name = "Disable Trailer & Episode Autoplay",
    description = "Prevents automatic trailer and next-episode autoplay across browse and playback.",
    default = true,
) {
    category(CATEGORY_PLAYBACK)
    compatibleWith(COMPATIBILITY_NETFLIX)
    dependsOn(netflixSettingsMenuPatch)
    extendWith(EXTENSION_FILE)

    val disablePreviews by booleanOption(
        key = "disablePreviews",
        default = true,
        title = "Stop preview autoplay",
        description = "Stops preview trailers from auto-playing while browsing.",
        required = true,
    )
    val disableNextEpisode by booleanOption(
        key = "disableNextEpisode",
        default = true,
        title = "Stop next-episode autoplay",
        description = "Stops the next episode from starting automatically when one ends.",
        required = true,
    )

    execute {
        markNetflixFeatureApplied(NetflixFeatureId.DISABLE_AUTOPLAY)
        applyNetflixDefault("nf_disable_previews", (disablePreviews == true).toString())
        applyNetflixDefault("nf_disable_next_episode", (disableNextEpisode == true).toString())

        bindProfileJsonBooleanGetters(
            rules = listOf(
                JsonBooleanKeyRule(
                    jsonKey = "disableVideoMerchAutoPlay",
                    unObfuscatedGetterName = "disableVideoMerchAutoPlay",
                    runtimeFilterMethod = "shouldDisablePreviews",
                ),
                JsonBooleanKeyRule(
                    jsonKey = "autoPlayOn",
                    unObfuscatedGetterName = "isAutoPlayEnabled",
                    runtimeFilterMethod = "shouldAllowNextEpisode",
                ),
            ),
            description = "UserProfile autoplay flags",
        )
    }
}
