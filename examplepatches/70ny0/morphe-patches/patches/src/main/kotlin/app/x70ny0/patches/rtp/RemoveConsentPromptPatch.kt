package app.x70ny0.patches.rtp

import app.morphe.patcher.patch.patch
import app.x70ny0.patches.rtpcommon.removeDidomiConsent

@Suppress("unused")
val removeConsentPromptPatch = patch(
    name = "Remove consent prompt",
    description = "Skips the first-run Didomi privacy consent and preferences screens, so the app " +
        "opens straight to its content with no consent prompt and no Didomi network traffic.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_RTP_TV)

    execute {
        // androidx.fragment.app.FragmentActivity is obfuscated in this build, so the UI methods'
        // parameter is declared as the bare object type "L".
        removeDidomiConsent("L")
    }
}
