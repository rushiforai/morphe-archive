package app.shoppatches.patches.shop

import app.morphe.patcher.patch.patch
import app.morphe.patcher.util.returnEarly
import app.shoppatches.patches.shared.SHOP_COMPATIBILITY

@Suppress("unused")
val hideOrdersDealsPatch = patch(
    name = "Hide suggested deals on Orders tab",
    description = "Removes the Buy again rail and the \"Deals based on your orders\" " +
        "section from the Orders tab. The order list itself is left in place.",
    default = true,
) {
    compatibleWith(SHOP_COMPATIBILITY)

    execute {
        // Each of these is a Compose section. Returning before it emits nodes
        // drops the section and leaves the order rows, which are drawn elsewhere.
        BuyAgainSectionFingerprint.method.returnEarly()
        OrdersDealsSectionFingerprint.matchAll().forEach { match ->
            match.method.returnEarly()
        }
    }
}
