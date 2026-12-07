package app.fyfix.patches.hidive.marketing

import app.fyfix.patches.hidive.shared.Constants.COMPATIBILITY_HIDIVE
import app.fyfix.patches.hidive.shared.Fingerprints.MainApplicationOnCreateFingerprint
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.patch

/**
 * Braze is configured lazily, so disabling the SDK outright would make
 * Braze.getInstance throw. Putting it into offline mode instead keeps the
 * SDK usable while every request is held back: no marketing events leave
 * the device, and promotional in-app messages are never fetched.
 */
@Suppress("unused")
val disableBrazePatch = patch(
    name = "Disable Braze marketing",
    description = "Puts Braze into offline mode at startup. Marketing events are no longer " +
        "sent, promotional in-app messages and banners stop appearing, and push " +
        "notifications delivered through Braze stop working.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_HIDIVE)

    execute {
        MainApplicationOnCreateFingerprint.method.addInstructions(
            0,
            """
                const/4 t0, 0x1
                invoke-static { t0 }, Lcom/braze/Braze;->setOutboundNetworkRequestsOffline(Z)V
            """,
        )
    }
}
