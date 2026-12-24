package app.x70ny0.patches.cm

import app.morphe.patcher.patch.patch
import app.x70ny0.patches.shared.*

// CM gathers consent through Google UMP, wrapped by its own MLConsentManager (an unobfuscated class,
// so a stable anchor, unlike the R8-relocated `xg` UMP package it calls). gatherConsent(Activity) is
// the entry that runs requestConsentInfoUpdate and shows the consent form. The ads patch no-ops the
// Mobile Ads SDK but not this, so without this patch the UMP prompt still appears on launch.
private const val ML_CONSENT_MANAGER =
    "Lcom/mobinteg/medialivre/core/sdk/modules/ads/consent/MLConsentManager;"
private const val ACTIVITY = "Landroid/app/Activity;"

@Suppress("unused")
val removeConsentPromptPatch = patch(
    name = "Remove consent prompt",
    description = "Skips the Google UMP consent prompt, so the app opens straight to its content " +
        "with no consent dialog and no consent network traffic.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_CM)

    execute {
        // The consent gathering never runs: No requestConsentInfoUpdate call and no consent form.
        noOp(ML_CONSENT_MANAGER, "gatherConsent", ACTIVITY)
        // Nothing reports a privacy-options requirement, so the settings entry stays hidden.
        returnFalse(ML_CONSENT_MANAGER, "isPrivacyOptionsRequired")
    }
}
