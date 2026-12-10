package app.jc3901.patches.expedia.home

import app.jc3901.patches.expedia.shared.Constants.COMPATIBILITY_EXPEDIA
import app.jc3901.patches.expedia.shared.addSetting
import app.jc3901.patches.expedia.shared.filterBooleanReturns
import app.jc3901.patches.expedia.shared.homeCardsPatch
import app.jc3901.patches.expedia.shared.methodOf
import app.morphe.patcher.patch.bytecodePatch

@Suppress("unused")
val hideHomePromosPatch = bytecodePatch(
    name = "Hide home promos",
    description = "Takes Expedia's own promotions off the home screen: the credit card offer, refer a friend, the " +
            "One Key and \"why book with us\" banners, the sign-in card and the incentive offer. Your trips, " +
            "recent searches and deals stay. Can be switched off in Patch settings.",
    default = true
) {
    category("Shopping")
    compatibleWith(COMPATIBILITY_EXPEDIA)

    dependsOn(homeCardsPatch)

    execute {
        addSetting("hide_home_promos")

        // The incentive offer (a first-booking discount and the like) is shown once per run, when
        // "incentivesEmitted" is still false. Make it read as already shown.
        // The flow reads it through Kotlin's accessor.
        methodOf("Lcom/expedia/bookings/launch/PhoneLaunchFragmentViewModelImpl;", "access\$getIncentivesEmitted\$p")
            .filterBooleanReturns("incentivesShown")
        // The promotion cards themselves are taken out of the home screen's list (homeCardsPatch).
    }
}
