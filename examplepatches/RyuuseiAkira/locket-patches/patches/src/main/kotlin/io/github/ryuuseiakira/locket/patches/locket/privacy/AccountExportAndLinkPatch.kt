// patches/src/main/kotlin/io/github/ryuuseiakira/locket/patches/locket/privacy/AccountExportAndLinkPatch.kt
// Kotlin / Morphe Patcher (JVM 11, Android API 26) / Locket Widget Account export & copy link patch

package io.github.ryuuseiakira.locket.patches.locket.privacy

import app.morphe.patcher.patch.patch
import app.morphe.patches.all.misc.fix.spoofsignature.spoofSignaturePatch
import io.github.ryuuseiakira.locket.patches.locket.settings.locketSettingsMenuPatch
import io.github.ryuuseiakira.locket.patches.shared.Constants.CATEGORY_FEED_PRIVACY
import io.github.ryuuseiakira.locket.patches.shared.Constants.COMPATIBILITY_LOCKET
import io.github.ryuuseiakira.locket.patches.shared.PatchFeatureId
import io.github.ryuuseiakira.locket.patches.shared.hermes.HbcOpcodes
import io.github.ryuuseiakira.locket.patches.shared.hermes.HermesMutation
import io.github.ryuuseiakira.locket.patches.shared.markFeatureAppliedInMainApplication
import io.github.ryuuseiakira.locket.patches.shared.queueBundleMutations

/**
 * Attachment: `androidUserDataExportEnabled` and `androidCopyLinkEnabled`.
 * Mechanism: Unlocks Locket's hidden Account Data Export workflow inside `AccountManagement` /
 * `PrivacyAndDataSheet` and enables direct 1-tap Copy Profile Link inside the Share/Invite sheet.
 * Constraint: Toggleable via `Locket Patches` Settings (Restart).
 */
@Suppress("unused")
val accountExportAndLinkPatch = patch(
    name = "Account export & copy link",
    description = "Unlocks Account Data Export in Privacy settings and 1-tap Copy Profile Link in the Invite sheet. [Toggle in Settings: Restart]",
    default = true,
) {
    compatibleWith(COMPATIBILITY_LOCKET)
    category(CATEGORY_FEED_PRIVACY)

    dependsOn(spoofSignaturePatch, locketSettingsMenuPatch)

    execute {
        markFeatureAppliedInMainApplication(PatchFeatureId.ACCOUNT_EXPORT_LINK)

        queueBundleMutations(
            "Account export & copy link",
            HermesMutation.GuardWithRNFBConfig(
                functionName = "androidUserDataExportEnabled",
                configKey = "android_user_data_export_enabled",
                stubReturnOpcode = HbcOpcodes.OP_LOAD_CONST_TRUE,
            ),
            HermesMutation.GuardWithRNFBConfig(
                functionName = "androidCopyLinkEnabled",
                configKey = "android_user_data_export_enabled",
                stubReturnOpcode = HbcOpcodes.OP_LOAD_CONST_TRUE,
            ),
        )
    }
}
