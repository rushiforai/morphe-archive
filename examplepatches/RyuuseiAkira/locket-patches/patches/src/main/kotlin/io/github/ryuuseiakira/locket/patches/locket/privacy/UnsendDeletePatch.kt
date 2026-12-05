// patches/src/main/kotlin/io/github/ryuuseiakira/locket/patches/locket/privacy/UnsendDeletePatch.kt
// Kotlin / Morphe Patcher (JVM 11, Android API 26) / Locket Widget Unsend & delete patch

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
import io.github.ryuuseiakira.locket.patches.shared.hermes.HbcOpcodes
import io.github.ryuuseiakira.locket.patches.shared.hermes.HermesMutation
import io.github.ryuuseiakira.locket.patches.shared.markFeatureAppliedInMainApplication
import io.github.ryuuseiakira.locket.patches.shared.queueBundleMutations

/**
 * Attachment: `androidUnsendMessageEnabled`, `ConversationScreen` DM long-press menu (`t25`),
 * `GroupConversation` long-press menu + destructive handler (`_t0`), `createGroupsClient.deleteMessage`,
 * `useCurrentHistoryMoment`, and (optionally) DM/History confirmation modals.
 * Mechanism: Wires Locket's hidden Group Chat `deleteMessage` RPC into the long-press menu with
 * immediate local sync, removes the 24h DM unsend cutoff and Remote Config kill-switch, and unlocks
 * deleting unmerged/stuck History moments.
 * Constraint: Toggleable via `Locket Patches` Settings (Restart); `skipConfirmation` defaults OFF.
 */
@Suppress("unused")
val unsendDeletePatch = patch(
    name = "Unsend & delete",
    description = "Unlocks Group Chat message unsend, removes the 24-hour DM unsend limit, and enables deleting any History moment. [Toggle in Settings: Restart]",
    default = true,
) {
    compatibleWith(COMPATIBILITY_LOCKET)
    category(CATEGORY_FEED_PRIVACY)

    dependsOn(spoofSignaturePatch, locketSettingsMenuPatch)

    val skipConfirmation by booleanOption(
        key = "skipConfirmation",
        default = false,
        title = "Skip confirmation prompts",
        description = "Unsend messages and delete moments immediately on tap without showing a confirmation dialog.",
        required = false,
    )

    execute {
        markFeatureAppliedInMainApplication(PatchFeatureId.UNSEND_DELETE)

        val skipConfirm = skipConfirmation ?: false
        applyPatchDefaultInMainApplication(PatchOptionId.UNSEND_SKIP_CONFIRMATION, skipConfirm.toString())

        queueBundleMutations(
            "Unsend & delete",
            HermesMutation.GuardWithRNFBConfig(
                functionName = "androidUnsendMessageEnabled",
                configKey = "android_unsend_message_enabled",
                stubReturnOpcode = HbcOpcodes.OP_LOAD_CONST_TRUE,
            ),
            HermesMutation.UnlockUnsendAndDelete(
                configKey = "android_unsend_message_enabled",
                skipConfirmation = skipConfirm,
            ),
        )
    }
}
