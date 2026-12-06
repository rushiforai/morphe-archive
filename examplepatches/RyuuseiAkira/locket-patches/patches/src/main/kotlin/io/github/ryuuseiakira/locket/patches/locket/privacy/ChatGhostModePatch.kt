// patches/src/main/kotlin/io/github/ryuuseiakira/locket/patches/locket/privacy/ChatGhostModePatch.kt
// Kotlin / Morphe Patcher (JVM 11, Android API 26) / Locket Widget Chat ghost mode patch

package io.github.ryuuseiakira.locket.patches.locket.privacy

import app.morphe.patcher.patch.patch
import app.morphe.patches.all.misc.fix.spoofsignature.spoofSignaturePatch
import io.github.ryuuseiakira.locket.patches.locket.settings.locketSettingsMenuPatch
import io.github.ryuuseiakira.locket.patches.shared.Constants.CATEGORY_FEED_PRIVACY
import io.github.ryuuseiakira.locket.patches.shared.Constants.COMPATIBILITY_LOCKET
import io.github.ryuuseiakira.locket.patches.shared.PatchFeatureId
import io.github.ryuuseiakira.locket.patches.shared.hermes.HermesMutation
import io.github.ryuuseiakira.locket.patches.shared.markFeatureAppliedInMainApplication
import io.github.ryuuseiakira.locket.patches.shared.queueBundleMutations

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

    dependsOn(spoofSignaturePatch, locketSettingsMenuPatch)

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
