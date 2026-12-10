/*
 * KazeXor Patches — Copyright (C) 2026 k4z3x0r (https://github.com/k4z3x0r/kazexor-patches)
 * SPDX-License-Identifier: GPL-3.0-or-later
 *
 * Subject to GPL-3.0 Section 7(b) & 7(c) additional terms in NOTICE:
 * Any redistribution, fork, or derivative work MUST preserve this notice
 * and visibly credit https://github.com/k4z3x0r/kazexor-patches.
 */
// patches/src/main/kotlin/app/zaxor/patches/locket/privacy/ChatGhostModePatch.kt
// Kotlin / Morphe Patcher (JVM 11, Android API 26) / Locket Widget Chat ghost mode patch

package app.zaxor.patches.locket.privacy

import app.morphe.patcher.patch.patch
import app.zaxor.patches.locket.network.spoofFirebaseCertPatch
import app.zaxor.patches.locket.settings.locketSettingsMenuPatch
import app.zaxor.patches.locket.shared.Constants.CATEGORY_FEED_PRIVACY
import app.zaxor.patches.locket.shared.Constants.COMPATIBILITY_LOCKET
import app.zaxor.patches.locket.shared.PatchFeatureId
import app.zaxor.patches.locket.shared.hermes.HermesMutation
import app.zaxor.patches.locket.shared.markFeatureAppliedInMainApplication
import app.zaxor.patches.locket.shared.queueBundleMutations

/**
 * Attachment: `ConversationScreen` DM `markAsRead` effect (`t7`), Group Chat `markAsRead` generator,
 * and `ConversationHeader`/`ConversationBaseHeader`/`ExistingGroupHeader` top-right header slots.
 * Mechanism: Suppresses automatic outbound 1-on-1 DM and Group Chat read receipts while clearing
 * local unread badges, and renders a manual Mark-as-Read eye icon (`ic_eye_slash` -> `ic_eye`) in
 * the chat header when active.
 * Constraint: Defaults OFF in `Locket Patches` Settings (Restart), matching History Ghost mode.
 */
@Suppress("unused")
val chatGhostModePatch = patch(
    name = "Chat ghost mode",
    description = "Suppresses read receipts in 1-on-1 DMs and Group Chats (while clearing local badges) and adds a manual mark-as-read eye icon in chat headers. [Toggle in Settings: Restart (defaults OFF)]",
    default = true,
) {
    compatibleWith(COMPATIBILITY_LOCKET)
    category(CATEGORY_FEED_PRIVACY)

    dependsOn(spoofFirebaseCertPatch, locketSettingsMenuPatch)

    execute {
        markFeatureAppliedInMainApplication(PatchFeatureId.CHAT_GHOST_MODE)

        queueBundleMutations(
            "Chat ghost mode",
            HermesMutation.GuardChatReadReceipts(
                configKey = "read_receipts",
            ),
        )
    }
}
