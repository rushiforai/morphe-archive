/*
 * KazeXor Patches — Copyright (C) 2026 k4z3x0r (https://github.com/k4z3x0r/kazexor-patches)
 * SPDX-License-Identifier: GPL-3.0-or-later
 *
 * Subject to GPL-3.0 Section 7(b) & 7(c) additional terms in NOTICE:
 * Any redistribution, fork, or derivative work MUST preserve this notice
 * and visibly credit https://github.com/k4z3x0r/kazexor-patches.
 */
// patches/src/main/kotlin/app/zaxor/patches/netflix/ads/HideRatingPromptPatch.kt
// Kotlin / Morphe Patcher 2.7 (JVM 11, Android API 26) / Clean-room KazeXor NetflixPolicyBinder rating prompt filter

package app.zaxor.patches.netflix.ads

import app.morphe.patcher.patch.patch
import app.zaxor.patches.netflix.settings.netflixSettingsMenuPatch
import app.zaxor.patches.netflix.shared.NetflixConstants.CATEGORY_ADS
import app.zaxor.patches.netflix.shared.NetflixConstants.COMPATIBILITY_NETFLIX
import app.zaxor.patches.netflix.shared.NetflixConstants.EXTENSION_FILE
import app.zaxor.patches.netflix.shared.NetflixFeatureId
import app.zaxor.patches.netflix.shared.NetflixPolicyBinder
import app.zaxor.patches.netflix.shared.markNetflixFeatureApplied

@Suppress("unused")
val hideRatingPromptPatch = patch(
    name = "Hide Play Store Rating Prompts",
    description = "Suppresses in-app Play Store review and rating prompt dialogs.",
    default = true,
) {
    category(CATEGORY_ADS)
    compatibleWith(COMPATIBILITY_NETFLIX)
    dependsOn(netflixSettingsMenuPatch)
    extendWith(EXTENSION_FILE)

    execute {
        markNetflixFeatureApplied(NetflixFeatureId.HIDE_RATING_PROMPT)

        NetflixPolicyBinder.bindCalleeBooleanResultFilter(
            description = "Netflix Play Store In-App Review launcher (playstorereviewrequest)",
            requiredStrings = setOf("playstorereviewrequest", "reviewResponse"),
            calleeClass = "Ljava/lang/Boolean;",
            calleeName = "booleanValue",
            runtimeFilterMethod = "shouldAllowRatingPrompt",
        )
    }
}
