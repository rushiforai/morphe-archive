/*
 * KazeXor Patches — Copyright (C) 2026 k4z3x0r (https://github.com/k4z3x0r/kazexor-patches)
 * SPDX-License-Identifier: GPL-3.0-or-later
 *
 * Subject to GPL-3.0 Section 7(b) & 7(c) additional terms in NOTICE:
 * Any redistribution, fork, or derivative work MUST preserve this notice
 * and visibly credit https://github.com/k4z3x0r/kazexor-patches.
 */
// patches/src/main/kotlin/app/zaxor/patches/locket/gold/CelebrityStarBadgePatch.kt
// Kotlin / Morphe Patcher (JVM 11, Android API 26) / Self-Only Verified Celebrity Star Badge Cosmetic

package app.zaxor.patches.locket.gold

import app.morphe.patcher.patch.patch
import app.zaxor.patches.locket.network.spoofFirebaseCertPatch
import app.zaxor.patches.locket.settings.locketSettingsMenuPatch
import app.zaxor.patches.locket.shared.Constants.CATEGORY_GOLD_APPEARANCE
import app.zaxor.patches.locket.shared.Constants.COMPATIBILITY_LOCKET
import app.zaxor.patches.locket.shared.PatchFeatureId
import app.zaxor.patches.locket.shared.hermes.HermesMutation
import app.zaxor.patches.locket.shared.markFeatureAppliedInMainApplication
import app.zaxor.patches.locket.shared.queueBundleMutations

/**
 * Displays Locket's verified Celebrity Star badge (`CelebBadge`) next to the current user's own
 * moments in History (`RegularHistoryCellMetadata`, strictly gated on `props.itsMe`). Defaults OFF
 * in Locket Patches settings so users opt in intentionally.
 */
@Suppress("unused")
val celebrityStarBadgePatch = patch(
    name = "Celebrity Star badge (self)",
    description = "Displays Locket's verified Celebrity star badge next to your own moments in History (strictly local & self-only; defaults OFF in Settings). [Toggle in Settings: Restart]",
    default = true,
) {
    compatibleWith(COMPATIBILITY_LOCKET)
    category(CATEGORY_GOLD_APPEARANCE)

    dependsOn(spoofFirebaseCertPatch, locketSettingsMenuPatch)

    execute {
        markFeatureAppliedInMainApplication(PatchFeatureId.CELEBRITY_STAR_BADGE)

        queueBundleMutations(
            "Celebrity Star badge (self)",
            HermesMutation.ForceSelfCelebrityBadge(
                configKey = "showCelebrityBadge",
            ),
        )
    }
}
