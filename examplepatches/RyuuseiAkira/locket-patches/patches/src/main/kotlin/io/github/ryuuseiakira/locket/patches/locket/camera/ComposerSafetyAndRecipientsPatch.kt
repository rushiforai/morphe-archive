// patches/src/main/kotlin/io/github/ryuuseiakira/locket/patches/locket/camera/ComposerSafetyAndRecipientsPatch.kt
// Kotlin / Morphe Patcher (JVM 11, Android API 26) / Composer recipients/presets memory & 2-tap Send confirmation guard

package io.github.ryuuseiakira.locket.patches.locket.camera

import app.morphe.patcher.patch.patch
import app.morphe.patcher.patch.stringOption
import app.morphe.patches.all.misc.fix.spoofsignature.spoofSignaturePatch
import io.github.ryuuseiakira.locket.patches.locket.settings.locketSettingsMenuPatch
import io.github.ryuuseiakira.locket.patches.shared.Constants
import io.github.ryuuseiakira.locket.patches.shared.Constants.COMPATIBILITY_LOCKET
import io.github.ryuuseiakira.locket.patches.shared.PatchFeatureId
import io.github.ryuuseiakira.locket.patches.shared.PatchOptionId
import io.github.ryuuseiakira.locket.patches.shared.applyPatchDefaultInMainApplication
import io.github.ryuuseiakira.locket.patches.shared.hermes.HermesMutation
import io.github.ryuuseiakira.locket.patches.shared.markFeatureAppliedInMainApplication
import io.github.ryuuseiakira.locket.patches.shared.queueBundleMutations

private val VALID_RECIPIENTS_MODES = setOf("remember_last", "active_preset")
private val VALID_CONFIRM_SEND_SCOPES = setOf("everyone_only", "always")

@Suppress("unused")
val composerSafetyAndRecipientsPatch = patch(
    name = "Composer recipients & send guard",
    description = "Remembers last-used recipients or applies a saved friend preset after capture, and adds an optional 2-tap Send confirmation guard (both toggles default OFF in Akira Patches Settings). [Toggle in Settings: Live]",
    default = true,
) {
    compatibleWith(COMPATIBILITY_LOCKET)
    category(Constants.CATEGORY_CAMERA_MEDIA)
    dependsOn(spoofSignaturePatch, locketSettingsMenuPatch)

    val defaultRecipientsMode by stringOption(
        key = "defaultRecipientsMode",
        default = "remember_last",
        values = mapOf(
            "Remember last recipients" to "remember_last",
            "Always use active preset" to "active_preset",
        ),
        title = "Recipient auto-select mode",
        description = "Restore the recipients from your last sent moment or always apply your active friend preset.",
        required = false,
    ) { it == null || it in VALID_RECIPIENTS_MODES }

    val defaultConfirmSendScope by stringOption(
        key = "defaultConfirmSendScope",
        default = "everyone_only",
        values = mapOf(
            "Everyone only" to "everyone_only",
            "Always confirm" to "always",
        ),
        title = "Confirmation scope",
        description = "Confirm only when sending to Everyone, or require a second tap on every send.",
        required = false,
    ) { it == null || it in VALID_CONFIRM_SEND_SCOPES }

    execute {
        val recipientsMode = defaultRecipientsMode ?: "remember_last"
        val confirmScope = defaultConfirmSendScope ?: "everyone_only"

        markFeatureAppliedInMainApplication(PatchFeatureId.REMEMBER_RECIPIENTS)
        markFeatureAppliedInMainApplication(PatchFeatureId.CONFIRM_BEFORE_SEND)
        applyPatchDefaultInMainApplication(PatchOptionId.RECIPIENTS_MODE, recipientsMode)
        applyPatchDefaultInMainApplication(PatchOptionId.CONFIRM_SEND_SCOPE, confirmScope)

        queueBundleMutations(
            "Composer recipients & send guard",
            HermesMutation.FriendDirectorySync,
            HermesMutation.CommandChannel,
            HermesMutation.RememberRecipients(
                configKey = "selectedUsers",
                payloadKey = "recipient",
            ),
            HermesMutation.ConfirmBeforeSend(
                configKey = "confirmation",
                everyoneOnlyKey = "everyone",
            ),
        )
    }
}
