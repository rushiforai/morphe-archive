package app.template.patches.minimax

import app.morphe.patcher.patch.document
import app.morphe.patcher.patch.patch
import app.template.patches.shared.Constants.MINIMAX_COMPATIBILITY
import org.w3c.dom.Document

/** Hides the native subscription banner without changing purchase or account screens. */
@Suppress("unused")
val miniMaxSuppressPremiumPromotionsPatch = patch(
    name = "Suppress premium promotions",
    description = "Sets the native common_subscription_banner layout to zero height and GONE, " +
        "removing its subscription upsell while leaving account, purchase and settings screens " +
        "unchanged. This does not add credits or unlock server-side models.",
    default = true,
) {
    compatibleWith(MINIMAX_COMPATIBILITY)

    execute {
        document("res/layout/common_subscription_banner.xml").use(::applySubscriptionBanner)
    }
}

internal fun applySubscriptionBanner(document: Document) {
    document.documentElement.apply {
        setAttribute("android:visibility", "gone")
        setAttribute("android:layout_height", "0dp")
        setAttribute("android:padding", "0dp")
    }
}
