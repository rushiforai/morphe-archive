/*
 * KazeXor Patches — Copyright (C) 2026 k4z3x0r (https://github.com/k4z3x0r/kazexor-patches)
 * SPDX-License-Identifier: GPL-3.0-or-later
 *
 * Subject to GPL-3.0 Section 7(b) & 7(c) additional terms in NOTICE:
 * Any redistribution, fork, or derivative work MUST preserve this notice
 * and visibly credit https://github.com/k4z3x0r/kazexor-patches.
 */
// patches/src/main/kotlin/app/zaxor/patches/locket/history/HistoryCacheAndEventsPatch.kt
// Kotlin / Morphe Patcher (JVM 11, Android API 26) / Deep History Cache Depth, Birthday Feature Config & Client Friend Cap

package app.zaxor.patches.locket.history

import app.morphe.patcher.patch.intOption
import app.morphe.patcher.patch.patch
import app.zaxor.patches.locket.network.spoofFirebaseCertPatch
import app.zaxor.patches.locket.settings.locketSettingsMenuPatch
import app.zaxor.patches.locket.shared.Constants.CATEGORY_FEED_PRIVACY
import app.zaxor.patches.locket.shared.Constants.COMPATIBILITY_LOCKET
import app.zaxor.patches.locket.shared.PatchFeatureId
import app.zaxor.patches.locket.shared.PatchOptionId
import app.zaxor.patches.locket.shared.applyPatchDefaultInMainApplication
import app.zaxor.patches.locket.shared.hermes.HermesMutation
import app.zaxor.patches.locket.shared.markFeatureAppliedInMainApplication
import app.zaxor.patches.locket.shared.queueBundleMutations

/**
 * Unlocks deeper offline History journal retention (`androidJournalingCachedMonths`, 12–60 months),
 * ignores early cache-end flags (`androidHistoryCacheIgnoreReachedEnd`), enables Locket's Birthday
 * profile menu & decorative frame (`getBirthdayFeatureConfig`), and raises `maxFriendsCount`.
 */
@Suppress("unused")
val historyCacheAndEventsPatch = patch(
    name = "Deep History cache, Birthday & client friend cap",
    description = "Expands offline History journal cache up to 60 months, unlocks Birthday frame/menu config, and raises client max_friends_count display cap. [Toggle in Settings: Restart]",
    default = true,
) {
    compatibleWith(COMPATIBILITY_LOCKET)
    category(CATEGORY_FEED_PRIVACY)

    dependsOn(spoofFirebaseCertPatch, locketSettingsMenuPatch)

    val journalCachedMonths by intOption(
        key = "journalCachedMonths",
        default = 36,
        title = "History journal cache depth (months)",
        description = "Months of History journal calendar kept cached locally (12–60 months).",
        required = false,
    ) { value -> value != null && value in 12..60 }

    val clientMaxFriendsCap by intOption(
        key = "clientMaxFriendsCap",
        default = 50,
        title = "Client max-friends cap",
        description = "Client-side max_friends_count display ceiling (20–100; server limits still apply).",
        required = false,
    ) { value -> value != null && value in 20..100 }

    execute {
        markFeatureAppliedInMainApplication(PatchFeatureId.HISTORY_CACHE_AND_EVENTS)

        val resolvedMonths = (journalCachedMonths ?: 36).coerceIn(12, 60)
        val resolvedFriends = (clientMaxFriendsCap ?: 50).coerceIn(20, 100)
        applyPatchDefaultInMainApplication(PatchOptionId.JOURNAL_CACHED_MONTHS, resolvedMonths.toString())
        applyPatchDefaultInMainApplication(PatchOptionId.CLIENT_MAX_FRIENDS_CAP, resolvedFriends.toString())

        queueBundleMutations(
            "Deep History cache, Birthday & client friend cap",
            HermesMutation.UnlockHistoryCacheAndEvents(
                configKey = "birthday_feature_config",
                cachedMonthsValueKey = "android_journaling_cached_months",
                defaultCachedMonths = resolvedMonths,
                maxFriendsValueKey = "max_friends_count",
                defaultMaxFriendsCap = resolvedFriends,
            ),
        )
    }
}
