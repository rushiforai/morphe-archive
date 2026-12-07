// patches/src/main/kotlin/io/github/ryuuseiakira/locket/patches/locket/privacy/GhostModePatch.kt
// Kotlin / Morphe Patcher (JVM 11, Android API 26) / Unified Locket Widget Ghost mode (Moments, Chat & React-unseen) patch

package io.github.ryuuseiakira.locket.patches.locket.privacy

import app.morphe.patcher.patch.booleanOption
import app.morphe.patcher.patch.patch
import app.morphe.patches.all.misc.fix.spoofsignature.spoofSignaturePatch
import io.github.ryuuseiakira.locket.patches.locket.settings.locketSettingsMenuPatch
import io.github.ryuuseiakira.locket.patches.shared.Constants.CATEGORY_FEED_PRIVACY
import io.github.ryuuseiakira.locket.patches.shared.Constants.COMPATIBILITY_LOCKET
import io.github.ryuuseiakira.locket.patches.shared.PatchFeatureId
import io.github.ryuuseiakira.locket.patches.shared.PatchOptionId
import io.github.ryuuseiakira.locket.patches.shared.applyPatchDefaultInMainApplication
import io.github.ryuuseiakira.locket.patches.shared.hermes.HermesMutation
import io.github.ryuuseiakira.locket.patches.shared.markFeatureAppliedInMainApplication
import io.github.ryuuseiakira.locket.patches.shared.queueBundleMutations

/**
 * Attachment:
 * - History & Catch-Up moment view tracking (`addViewedMoment` / `androidMarkMomentAsViewed`) and
 *   `HistoryCellMetadata` manual mark-as-viewed eye button (`HermesMutation.GhostMomentManualView`).
 * - `ConversationScreen` DM `markAsRead` effect, Group Chat `markAsRead` generator, and chat header
 *   manual mark-as-read eye button (`HermesMutation.GuardChatReadReceipts`).
 * - History & Catch-Up reaction handlers (`ReactionSelectorWithEmojiPicker`, `useCatchUpReactionSend`)
 *   wired to the universal Ghost Mode dispatcher (`HermesMutation.GhostReactWithoutViewing`).
 * Mechanism: Provides a unified Ghost Mode master switch (default OFF) with independent sub-toggles
 * for Locket moments, 1-on-1 DM & Group Chat read receipts, and keeping moments unviewed when
 * reacting (off = reacting marks the moment viewed; reacting still sends a reaction notification).
 * Constraint: Toggleable via `Locket Patches` Settings (Restart, default OFF).
 */
@Suppress("unused")
val ghostModePatch = patch(
    name = "Ghost mode",
    description = "Hides viewed receipts on Locket moments and read receipts in 1-on-1 DMs & Group Chats (with manual mark-as-viewed / mark-as-read eye icons), plus an independent option to react to moments without marking them viewed. [Toggle in Settings: Restart, default OFF]",
    default = true,
) {
    compatibleWith(COMPATIBILITY_LOCKET)
    category(CATEGORY_FEED_PRIVACY)

    dependsOn(spoofSignaturePatch, locketSettingsMenuPatch)

    val ghostMoments by booleanOption(
        key = "ghostMoments",
        default = true,
        title = "Hide Locket moment views",
        description = "Hide viewed receipts on History & Catch-Up moments and show a manual mark-as-viewed eye icon.",
        required = false,
    ) { value -> value == null || value == true || value == false }

    val ghostChat by booleanOption(
        key = "ghostChat",
        default = true,
        title = "Hide chat read receipts",
        description = "Suppress read receipts in 1-on-1 DMs & Group Chats (while clearing local unread badges) and show a manual mark-as-read eye icon.",
        required = false,
    ) { value -> value == null || value == true || value == false }

    val ghostReactUnseen by booleanOption(
        key = "ghostReactUnseen",
        default = true,
        title = "React without marking as viewed",
        description = "Keep moments unviewed even when you react to them (off = reacting marks the moment viewed; reacting still sends a reaction notification).",
        required = false,
    ) { value -> value == null || value == true || value == false }

    execute {
        markFeatureAppliedInMainApplication(PatchFeatureId.GHOST_MODE)
        applyPatchDefaultInMainApplication(PatchOptionId.GHOST_MOMENTS, (ghostMoments ?: true).toString())
        applyPatchDefaultInMainApplication(PatchOptionId.GHOST_CHAT, (ghostChat ?: true).toString())
        applyPatchDefaultInMainApplication(PatchOptionId.GHOST_REACT_UNSEEN, (ghostReactUnseen ?: true).toString())

        queueBundleMutations(
            "Ghost mode",
            HermesMutation.GhostMomentManualView(
                configKey = "android_mark_moment_as_viewed",
            ),
            HermesMutation.GuardChatReadReceipts(
                configKey = "read_receipts",
            ),
            HermesMutation.GhostReactWithoutViewing(
                ghostMomentsConfigKey = "android_mark_moment_as_viewed",
                reactUnseenConfigKey = "reactToMoment",
            ),
        )
    }
}
