package app.template.patches.foodmandu.ui

import app.morphe.patcher.patch.patch
import app.morphe.patcher.util.returnEarly
import app.template.patches.shared.Constants.COMPATIBILITY_FOODMANDU

@Suppress("unused")
val hidePaymentPromoBannersPatch = patch(
    name = "Hide Foodmandu payment promo banners",
    description = "Hides payment promo banner cards by returning zero items from the payment promo banner adapter.",
    default = false,
) {
    compatibleWith(COMPATIBILITY_FOODMANDU)

    execute {
        PaymentPromoBannerAdapterGetItemCountFingerprint.method.returnEarly(0)
    }
}
