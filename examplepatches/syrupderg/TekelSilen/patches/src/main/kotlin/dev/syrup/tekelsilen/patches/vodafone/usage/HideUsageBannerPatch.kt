package dev.syrup.tekelsilen.patches.vodafone.usage

import app.morphe.patcher.patch.patch
import dev.syrup.tekelsilen.patches.vodafone.shared.Constants.COMPATIBILITY_VODAFONE
import dev.syrup.tekelsilen.patches.vodafone.shared.extensionPatch
import dev.syrup.tekelsilen.patches.vodafone.shared.offerSwitch
import dev.syrup.tekelsilen.patches.vodafone.shared.returnNull

private const val USAGE_MODEL = "Lcom/vodafone/selfservis/feature/squad/care/model/remaining"
private const val USAGE_BANNERS = "$USAGE_MODEL/RemainingUsageBannerResponse;"
private const val USAGE_TARGETED_BANNER = "$USAGE_MODEL/RemainingUsageBannerComponentResponse;"

@Suppress("unused")
val hideUsageBannerPatch =
    patch(
        name = "Hide remaining usage banner",
        description = "Hides the tariff promotion on the remaining usage page.",
        default = true,
    ) {
        compatibleWith(COMPATIBILITY_VODAFONE)
        dependsOn(extensionPatch)

        execute {
            offerSwitch("hide_usage_banner")

            // The banner comes from Vodafone's own API and, aimed at the customer, from Tealium.
            returnNull(USAGE_BANNERS, "getItems", "hide_usage_banner")
            returnNull(USAGE_TARGETED_BANNER, "getRemainingUsageBannerComponent", "hide_usage_banner")
        }
    }
