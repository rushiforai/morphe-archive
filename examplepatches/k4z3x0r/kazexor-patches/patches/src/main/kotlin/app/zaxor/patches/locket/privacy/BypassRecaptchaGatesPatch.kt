// patches/src/main/kotlin/app/zaxor/patches/locket/privacy/BypassRecaptchaGatesPatch.kt
// Kotlin / Morphe Patcher (JVM 11, Android API 26) / Bypass remaining Android reCAPTCHA gates on patched APKs

package app.zaxor.patches.locket.privacy

import app.morphe.patcher.patch.patch
import app.zaxor.patches.locket.network.spoofFirebaseCertPatch
import app.zaxor.patches.locket.settings.locketSettingsMenuPatch
import app.zaxor.patches.locket.shared.Constants.CATEGORY_SYSTEM_TOOLS
import app.zaxor.patches.locket.shared.Constants.COMPATIBILITY_LOCKET
import app.zaxor.patches.locket.shared.PatchFeatureId
import app.zaxor.patches.locket.shared.hermes.HbcOpcodes
import app.zaxor.patches.locket.shared.hermes.HermesMutation
import app.zaxor.patches.locket.shared.markFeatureAppliedInMainApplication
import app.zaxor.patches.locket.shared.queueBundleMutations

/**
 * Disables the 5 remaining Android reCAPTCHA Enterprise gates that fail signature attestation on
 * re-signed Locket APKs:
 * 1. `androidFriendingRecaptchaEnabled` (adding/accepting friends)
 * 2. `androidGroupMembershipRecaptchaEnabled` (joining/leaving groups)
 * 3. `androidUsernamesRecaptchaEnabled` (setting/changing @username)
 * 4. `androidDataExportRecaptchaEnabled` (requesting account data export)
 * 5. `androidSignupRecaptchaEnabled` (account onboarding/signup verification)
 */
@Suppress("unused")
val bypassRecaptchaGatesPatch = patch(
    name = "Bypass remaining reCAPTCHA gates",
    description = "Disables broken Android reCAPTCHA checks on friending, group joins, username edits, data export, and signup that otherwise fail signature attestation on patched APKs. [Toggle in Settings: Restart]",
    default = true,
) {
    compatibleWith(COMPATIBILITY_LOCKET)
    category(CATEGORY_SYSTEM_TOOLS)

    dependsOn(spoofFirebaseCertPatch, locketSettingsMenuPatch)

    execute {
        markFeatureAppliedInMainApplication(PatchFeatureId.BYPASS_RECAPTCHA_GATES)

        queueBundleMutations(
            "Bypass remaining reCAPTCHA gates",
            HermesMutation.GuardWithRNFBConfig(
                functionName = "androidFriendingRecaptchaEnabled",
                configKey = "android_friending_recaptcha_enabled",
                stubReturnOpcode = HbcOpcodes.OP_LOAD_CONST_FALSE,
            ),
            HermesMutation.GuardWithRNFBConfig(
                functionName = "androidGroupMembershipRecaptchaEnabled",
                configKey = "android_friending_recaptcha_enabled",
                stubReturnOpcode = HbcOpcodes.OP_LOAD_CONST_FALSE,
            ),
            HermesMutation.GuardWithRNFBConfig(
                functionName = "androidUsernamesRecaptchaEnabled",
                configKey = "android_friending_recaptcha_enabled",
                stubReturnOpcode = HbcOpcodes.OP_LOAD_CONST_FALSE,
            ),
            HermesMutation.GuardWithRNFBConfig(
                functionName = "androidDataExportRecaptchaEnabled",
                configKey = "android_friending_recaptcha_enabled",
                stubReturnOpcode = HbcOpcodes.OP_LOAD_CONST_FALSE,
            ),
            HermesMutation.GuardWithRNFBConfig(
                functionName = "androidSignupRecaptchaEnabled",
                configKey = "android_friending_recaptcha_enabled",
                stubReturnOpcode = HbcOpcodes.OP_LOAD_CONST_FALSE,
            ),
        )
    }
}
