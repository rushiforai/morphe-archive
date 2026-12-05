package app.hagiahaya.patches.pepper.calendar

import app.hagiahaya.patches.pepper.api.processApiResponseData
import app.hagiahaya.patches.pepper.deal.addDealMenuItem
import app.hagiahaya.patches.shared.Constants.COMPATIBILITY_PEPPER_SITES
import app.hagiahaya.patches.shared.requireExtensionMethods
import app.morphe.patcher.patch.patch

private const val EXTENSION_CLASS = "Lapp/hagiahaya/extension/pepper/DealCalendarPatch;"

@Suppress("unused")
val addDealsToCalendarPatch = patch(
    name = "Add deals to calendar",
    description = "Adds \"Add to calendar\" to the menu of a deal, which creates an event when the deal " +
        "starts, or before it expires.",
    default = true
) {
    compatibleWith(*COMPATIBILITY_PEPPER_SITES)

    extendWith("extensions/extension.mpe")

    execute {
        requireExtensionMethods(EXTENSION_CLASS, "rememberDeal", "addMenuItem", "onMenuItemSelected")

        // Keep the details of the deals the app loads, as the screen of a deal only knows its ID.
        processApiResponseData("$EXTENSION_CLASS->rememberDeal")

        addDealMenuItem(EXTENSION_CLASS)
    }
}
