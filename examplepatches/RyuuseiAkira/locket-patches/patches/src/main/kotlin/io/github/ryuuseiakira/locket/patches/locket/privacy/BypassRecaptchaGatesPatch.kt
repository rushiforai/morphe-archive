// patches/src/main/kotlin/io/github/ryuuseiakira/locket/patches/locket/privacy/BypassRecaptchaGatesPatch.kt
// Kotlin / Morphe Patcher (JVM 11, Android API 26) / Bypass remaining Android reCAPTCHA gates on patched APKs
//
// Upstream inspiration & attribution (GPL-3.0):
// - k4z3x0r/kazexor-patches (reCAPTCHA Remote Config gate bypasses)

package io.github.ryuuseiakira.locket.patches.locket.privacy

import app.morphe.patcher.patch.patch
import app.morphe.patches.all.misc.fix.spoofsignature.spoofSignaturePatch
import io.github.ryuuseiakira.locket.patches.locket.settings.locketSettingsMenuPatch
import io.github.ryuuseiakira.locket.patches.shared.Constants.CATEGORY_WIDGETS_SYSTEM
import io.github.ryuuseiakira.locket.patches.shared.Constants.COMPATIBILITY_LOCKET
import io.github.ryuuseiakira.locket.patches.shared.PatchFeatureId
import io.github.ryuuseiakira.locket.patches.shared.hermes.HbcOpcodes
import io.github.ryuuseiakira.locket.patches.shared.hermes.HermesMutation
import io.github.ryuuseiakira.locket.patches.shared.markFeatureAppliedInMainApplication
import io.github.ryuuseiakira.locket.patches.shared.queueBundleMutations

/**
 * Attachment: Five Android reCAPTCHA Remote Config getters inside Hermes HBC v96:
 * 1. `androidFriendingRecaptchaEnabled` (adding/accepting friends)
 * 2. `androidGroupMembershipRecaptchaEnabled` (joining/leaving groups)
 * 3. `androidUsernamesRecaptchaEnabled` (setting/changing `@username`)
 * 4. `androidDataExportRecaptchaEnabled` (requesting account data export)
 * 5. `androidSignupRecaptchaEnabled` (account onboarding/signup verification)
 * Mechanism: Guards all five getters via `GuardWithRNFBConfig` under
 * `android_friending_recaptcha_enabled` to return `false` when active so re-signed APKs do not fail
 * signature attestation.
 * Constraint: Restart required after toggling in Locket Patches Settings (default ON).
 */
@Suppress("unused")
val bypassRecaptchaGatesPatch = patch(
    name = "Bypass remaining reCAPTCHA gates",
    description = "Disables broken Android reCAPTCHA checks on friending, group joins, username edits, data export, and signup that otherwise fail signature attestation on patched APKs. [Toggle in Settings: Restart]",
    default = true,
) {
    compatibleWith(COMPATIBILITY_LOCKET)
    category(CATEGORY_WIDGETS_SYSTEM)

    dependsOn(spoofSignaturePatch, locketSettingsMenuPatch)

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
