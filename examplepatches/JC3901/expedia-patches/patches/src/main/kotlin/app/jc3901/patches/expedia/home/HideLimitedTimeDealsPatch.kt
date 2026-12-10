package app.jc3901.patches.expedia.home

import app.jc3901.patches.expedia.shared.Constants.COMPATIBILITY_EXPEDIA
import app.jc3901.patches.expedia.shared.addSetting
import app.jc3901.patches.expedia.shared.methodOf
import app.jc3901.patches.expedia.shared.patchSettingsPatch
import app.jc3901.patches.expedia.shared.returnEarlyIfOn
import app.morphe.patcher.patch.bytecodePatch

private const val KEY = "hide_lto_deals"
private const val STOREFRONT_FACTORY = "Lcom/expedia/bookings/storefront/StorefrontItemFactoryImpl;"

@Suppress("unused")
val hideLimitedTimeDealsPatch = bytecodePatch(
    name = "Hide limited-time deals",
    description = "Takes the limited-time deals carousel (Black Friday and other sales) off the home screen. " +
            "Other deals and recommendations stay. Can be switched off in Patch settings.",
    default = true
) {
    category("Shopping")
    compatibleWith(COMPATIBILITY_EXPEDIA)

    dependsOn(patchSettingsPatch)

    execute {
        addSetting(KEY)

        // The carousel uses the same card type as other recommendations, so it is held off where
        // the home screen adds it: once for Expedia, once for Hotels.com-style home screens.
        methodOf(STOREFRONT_FACTORY, "addLTOCollectionBEX").returnEarlyIfOn(KEY)
        methodOf(STOREFRONT_FACTORY, "addLTOCollectionHCOM").returnEarlyIfOn(KEY)
    }
}
