package app.template.patches.foodmandu.ui

import app.morphe.patcher.patch.patch
import app.morphe.patcher.util.returnEarly
import app.template.patches.shared.Constants.COMPATIBILITY_FOODMANDU

@Suppress("unused")
val hideStoreSubCategoryBannersPatch = patch(
    name = "Hide Foodmandu store subcategory banners",
    description = "Hides store subcategory banner cards by returning zero items from the subcategory banner adapter.",
    default = false,
) {
    compatibleWith(COMPATIBILITY_FOODMANDU)

    execute {
        StoreSubCategoryBannerAdapterGetItemCountFingerprint.method.returnEarly(0)
    }
}
