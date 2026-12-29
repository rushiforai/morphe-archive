package app.sjshb57.patches.tieba.ads

import app.morphe.patcher.patch.patch
import app.sjshb57.patches.shared.compat.AppCompatibilities

@Suppress("unused")
val hideSearchPromotionsPatch = patch(
    name = "Hide Search Promotions",
    description = "Hides image banners and game reservation cards in search results.",
    default = true
) {
    compatibleWith(AppCompatibilities.BAIDU_TIEBA)
    category("Ads")

    dependsOn(webPromotionsPatch)

    execute {
        enableWebPromotionFilter("hideSearchPromotions")
    }
}
