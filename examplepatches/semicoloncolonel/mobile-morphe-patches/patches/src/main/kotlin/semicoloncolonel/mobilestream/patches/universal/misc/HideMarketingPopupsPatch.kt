package semicoloncolonel.mobilestream.patches.universal.misc

import app.morphe.patcher.patch.bytecodePatch
import semicoloncolonel.mobilestream.patches.universal.shared.applySdkHooks
import semicoloncolonel.mobilestream.patches.shared.misc.discardBrazeInAppMessages
import semicoloncolonel.mobilestream.patches.shared.misc.hideAirshipInAppMessages

// Universal: hides in-app messages from whichever marketing SDK the app
// bundles (see shared/misc/BrazeInAppMessages.kt and AirshipInAppMessages.kt).
// Push notifications and Braze's Content Cards come through other parts of
// these SDKs and are not affected. An app with neither is left unchanged.
@Suppress("unused")
val hideMarketingPopupsPatch = bytecodePatch(
    name = "Hide marketing pop-ups",
    description = "Hides the marketing pop-ups that apps show through Braze or Airship. Push notifications " +
        "still arrive. Apps without them are left unchanged.",
    default = false,
) {
    category("Universal")
    extendWith("extensions/extension.mpe")

    execute {
        applySdkHooks(
            "Hide marketing pop-ups",
            mapOf(
                "Braze" to { discardBrazeInAppMessages() },
                "Airship" to { hideAirshipInAppMessages() },
            ),
        )
    }
}
