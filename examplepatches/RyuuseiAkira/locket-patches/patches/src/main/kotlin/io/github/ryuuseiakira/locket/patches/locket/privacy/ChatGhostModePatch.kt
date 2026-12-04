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
 * Attachment: `ConversationScreen` DM `markAsRead` effect (`t7`) and Group Chat `markAsRead` generator.
 * Mechanism: Suppresses outbound 1-on-1 DM `markAsRead` calls and bypasses the remote Group Chat
 * `groupChatOp` RPC while preserving local `storage.setLastRead` so your unread badge still clears.
 * Constraint: Defaults OFF in `Locket Patches` Settings (Restart), matching History Ghost mode.
 */
@Suppress("unused")
val chatGhostModePatch = patch(
    name = "Chat ghost mode",
    description = "Suppresses read receipts in 1-on-1 DMs and Group Chats while still clearing your local unread badge. [Toggle in Settings: Restart (defaults OFF)]",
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
