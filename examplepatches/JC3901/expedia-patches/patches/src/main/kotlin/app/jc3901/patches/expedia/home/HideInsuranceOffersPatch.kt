package app.jc3901.patches.expedia.home

import app.jc3901.patches.expedia.shared.Constants.COMPATIBILITY_EXPEDIA
import app.jc3901.patches.expedia.shared.addSetting
import app.jc3901.patches.expedia.shared.homeCardsPatch
import app.morphe.patcher.patch.bytecodePatch

@Suppress("unused")
val hideInsuranceOffersPatch = bytecodePatch(
    name = "Hide insurance offers",
    description = "Takes the travel insurance carousel (\"Protect your trip\") off the home screen. Insurance " +
            "offered during checkout comes from Expedia's checkout page and stays. Can be switched off in " +
            "Patch settings.",
    default = true
) {
    category("Shopping")
    compatibleWith(COMPATIBILITY_EXPEDIA)

    dependsOn(homeCardsPatch)

    execute {
        // The carousel is taken out of the home screen's list (homeCardsPatch).
        addSetting("hide_insurance")
    }
}
