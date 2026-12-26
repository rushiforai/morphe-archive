package app.template.patches.foodmandu.ui

import app.morphe.patcher.patch.patch
import app.morphe.patcher.util.returnEarly
import app.template.patches.shared.Constants.COMPATIBILITY_FOODMANDU

@Suppress("unused")
val hideStorePromoCardsPatch = patch(
    name = "Hide Foodmandu store promo cards",
    description = "Hides store promo cards by returning zero items from the store promo adapter.",
    default = false,
) {
    compatibleWith(COMPATIBILITY_FOODMANDU)

    execute {
        StorePromoAdapterGetItemCountFingerprint.method.returnEarly(0)
    }
}
