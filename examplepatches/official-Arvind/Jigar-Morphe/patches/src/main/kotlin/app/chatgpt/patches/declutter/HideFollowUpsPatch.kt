/*
 * Copyright (C) 2026 Lokesh Sparrow
 * SPDX-License-Identifier: GPL-3.0-or-later
 *
 * Modified for Jigar Morphe, 2026-12-18 (see NOTICE).
 */

package app.chatgpt.patches.declutter

import app.chatgpt.patches.extras.settingsRowPatch
import app.chatgpt.patches.shared.Constants.COMPATIBILITY_CHATGPT
import app.chatgpt.patches.shared.composable
import app.chatgpt.patches.shared.hideComposables
import app.chatgpt.patches.shared.hideValdiComponents
import app.jigar.patches.universal.menuFlagPatch
import app.jigar.patches.universal.menuPatch
import app.morphe.patcher.patch.bytecodePatch

@Suppress("unused")
val hideFollowUpsPatch = bytecodePatch(
    name = "Hide follow-up suggestions (ChatGPT)",
    description = "Hides the suggested next questions under answers and the floating follow-up button.",
    default = false,
) {
    category("Declutter")
    compatibleWith(COMPATIBILITY_CHATGPT)
    dependsOn(menuFlagPatch("app.jigar.menu.followups"))
    dependsOn(menuPatch)
    dependsOn(settingsRowPatch)

    execute {
        hideValdiComponents("chatgpt_followups", "FollowUpFloatingActionButton")
        // The same list is built in two places: one with its own state, one from a plain list.
        hideComposables(
            "chatgpt_followups",
            composable("FollowupPromptsContent", 8),
            composable("FollowupPromptsContent", 6),
            // Suggested next steps under a writing block (email, document); two versions of the same list.
            composable("NativeSuggestedFollowups", 5),
            composable("ValdiSuggestedFollowups", 5),
        )
    }
}
