package app.crack.patches.shop

import app.crack.patches.palace.embedPalacePlugin
import app.crack.patches.palace.palacePatch
import app.crack.patches.shared.Constants.COMPATIBILITY_CRACK
import app.morphe.patcher.patch.patch
import app.morphe.patcher.patch.stringOption

/**
 * Replaces the in-app Cracker shop with the web shop.
 *
 * Crack's application logic is JavaScript, so the feature is the Palace plugin
 * `cracker-shop-web` in `crack/plugins`. This patch embeds it and passes it the shop URL.
 */
@Suppress("unused")
val crackerShopWebPatch = patch(
    name = "Redirect Cracker shop to web",
    description = "Replaces the in-app Cracker shop with the web shop in the browser.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_CRACK)

    dependsOn(palacePatch)

    val shopUrl by stringOption(
        key = "shopUrl",
        default = "https://crack.wrtn.ai/cracker",
        title = "Shop URL",
        description = "Web page to open instead of the in-app Cracker shop.",
        required = true,
        validator = { it != null && (it.startsWith("https://") || it.startsWith("http://")) },
    )

    execute {
        embedPalacePlugin("cracker-shop-web", mapOf("shopUrl" to shopUrl!!))
    }
}
