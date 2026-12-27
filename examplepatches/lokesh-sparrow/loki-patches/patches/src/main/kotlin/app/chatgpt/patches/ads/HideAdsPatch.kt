/*
 * Copyright (C) 2026 Lokesh Sparrow
 * SPDX-License-Identifier: GPL-3.0-or-later
 */

package app.chatgpt.patches.ads

import app.chatgpt.patches.extras.settingsRowPatch
import app.chatgpt.patches.shared.Constants.COMPATIBILITY_CHATGPT
import app.chatgpt.patches.shared.composable
import app.chatgpt.patches.shared.hideComposables
import app.loki.patches.universal.menuFlagPatch
import app.loki.patches.universal.menuPatch
import app.morphe.patcher.patch.bytecodePatch

@Suppress("unused")
val hideAdsPatch = bytecodePatch(
    name = "Hide ads (ChatGPT)",
    description = "Hides the sponsored cards ChatGPT shows below answers and in search on the Free and Go plans. " +
        "Answers, chats and images are not changed.",
    default = true,
) {
    category("Declutter")
    compatibleWith(COMPATIBILITY_CHATGPT)
    dependsOn(menuFlagPatch("app.loki.menu.hideads"))
    dependsOn(menuPatch)
    dependsOn(settingsRowPatch)

    execute {
        hideComposables(
            "chatgpt_ads",
            composable("AdCard"), // one sponsored card, any format
            composable("AdHeader"), // advertiser icon and name
            composable("AdDisclosureBadge"), // the "Sponsored" label
            composable("HorizontalAdCardSurface"), // frame of side-scrolling ad carousels
            composable("AdFollowUpQuestion"), // "Ask about this product" under an ad
            composable("AdFollowUpQuestions"), // the list of them, from 1.2026.356
            composable("AdsOnboardingSheet"), // the pop-up introducing ads
            composable("SearchAdsContent"), // sponsored results in search
            composable("SearchAdsOverlayContent", static = false), // the overlay that hosts them
        )
    }
}
