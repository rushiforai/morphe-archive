package app.jofslash.patches.steam.store

import app.jofslash.patches.steam.shared.Constants.COMPATIBILITY_STEAM
import app.jofslash.patches.steam.shared.onPageFinished
import app.jofslash.patches.steam.shared.replaceStrings
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.patch.stringOption

@Suppress("unused")
val lowestPricePatch = bytecodePatch(
    name = "Lowest price",
    description = "Shows on a game's page the lowest price it has ever had, from IsThereAnyDeal. Needs " +
            "your own free IsThereAnyDeal API key, set in the patch's options. IsThereAnyDeal gets " +
            "the id of each game you open, and nothing about your account.",
    default = false
) {
    category("Store")
    compatibleWith(COMPATIBILITY_STEAM)

    extendWith("extensions/steam.mpe")

    val apiKey by stringOption(
        key = "apiKey",
        default = "",
        title = "IsThereAnyDeal API key",
        description = "From isthereanydeal.com/apps/my. Without it the patch does nothing. The key is in the " +
                "patched app, so don't share that app.",
        required = false,
    ) { it.isNullOrEmpty() || it.matches(Regex("^[0-9a-zA-Z]+$")) }

    val country by stringOption(
        key = "country",
        default = "US",
        title = "Country",
        description = "Two-letter code of the country whose prices to show.",
        required = true,
    ) { it != null && it.matches(Regex("^[A-Z]{2}$")) }

    execute {
        val replaced = replaceStrings(
            mapOf(
                "JOFSLASH_STEAM_PRICE_KEY" to (apiKey ?: ""),
                "JOFSLASH_STEAM_PRICE_COUNTRY" to (country ?: "US"),
            )
        )
        if (replaced != 2) throw PatchException("Replaced $replaced option strings instead of 2")

        onPageFinished("lowestPrice", inClass = "GameInfo")
    }
}
