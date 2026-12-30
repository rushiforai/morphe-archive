/*
 * Copyright (C) 2026 Lokesh Sparrow
 * SPDX-License-Identifier: GPL-3.0-or-later
 *
 * Modified for Jigar Morphe, 2026-12-18 (see NOTICE).
 */

package app.chatgpt.patches.ads

import app.chatgpt.patches.extras.settingsRowPatch
import app.chatgpt.patches.shared.Constants.COMPATIBILITY_CHATGPT
import app.chatgpt.patches.shared.composable
import app.chatgpt.patches.shared.hideComposables
import app.jigar.patches.universal.menuFlagPatch
import app.jigar.patches.universal.menuPatch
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
    dependsOn(menuFlagPatch("app.jigar.menu.hideads"))
    dependsOn(menuPatch)
    dependsOn(settingsRowPatch)

    execute {
        hideComposables(
            "chatgpt_ads",
            composable("AdCard", 13), // one sponsored card, any format
            composable("AdHeader", 12), // advertiser icon and name
            composable("AdDisclosureBadge", 7), // the "Sponsored" label
            composable("HorizontalAdCardSurface", 7), // frame of side-scrolling ad carousels
            composable("AdFollowUpQuestion", 6), // "Ask about this product" under an ad
            composable("SearchAdsContent", 16), // sponsored results in search
            composable("SearchAdsOverlayContent", 5, static = false), // the overlay that hosts them
        )
    }
}
