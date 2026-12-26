package app.template.patches.foodmandu.ui

import app.morphe.patcher.patch.patch
import app.morphe.patcher.util.returnEarly
import app.template.patches.shared.Constants.COMPATIBILITY_FOODMANDU

@Suppress("unused")
val hideStorePromoBannersPatch = patch(
    name = "Hide Foodmandu store promo banners",
    description = "Hides store promo banner cards by returning zero items from the promo banner adapter.",
    default = false,
) {
    compatibleWith(COMPATIBILITY_FOODMANDU)

    execute {
        StorePromoBannerAdapterGetItemCountFingerprint.method.returnEarly(0)
    }
}
