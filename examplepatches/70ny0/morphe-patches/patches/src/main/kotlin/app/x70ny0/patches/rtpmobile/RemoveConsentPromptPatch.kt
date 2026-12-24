package app.x70ny0.patches.rtpmobile

import app.morphe.patcher.patch.patch
import app.x70ny0.patches.rtpcommon.removeDidomiConsent

@Suppress("unused")
val removeConsentPromptPatch = patch(
    name = "Remove consent prompt",
    description = "Skips the first-run Didomi privacy consent and preferences screens, so the app " +
        "opens straight to its content with no consent prompt and no Didomi network traffic.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_RTP_MOBILE)

    execute {
        // On the mobile build the Didomi UI methods take androidx.fragment.app.h (the
        // obfuscated-but-named FragmentActivity).
        removeDidomiConsent("Landroidx/fragment/app/h;")
    }
}
