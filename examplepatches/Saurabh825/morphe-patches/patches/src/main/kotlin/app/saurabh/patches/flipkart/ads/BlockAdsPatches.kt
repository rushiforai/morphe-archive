package app.saurabh.patches.flipkart.ads

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.patch
import app.saurabh.patches.flipkart.ads.HomeAdBlockFlagFingerprint
import app.saurabh.patches.flipkart.ads.ProductAdBlockFlagFingerprint
import app.saurabh.patches.flipkart.ads.SearchAdBlockFlagFingerprint
import app.saurabh.patches.flipkart.settings.adBlockSettingsPatch
import app.saurabh.patches.shared.Constants.COMPATIBILITY_FLIPKART

// Smali for "return true". The flag methods in AdFeatures.java are static, have no parameters
// and are compiled with one local register, so v0 is free to use.
private const val RETURN_TRUE = """
    const/4 v0, 0x1
    return v0
"""

@Suppress("unused")
val blockHomeAdsPatch = patch(
    name = "Block home page ads",
    description = "Removes sponsored product cards, brand carousels and ad banners from the home page. " +
        "Can be switched on/off at runtime in the \"Ad Blocker\" screen.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_FLIPKART)
    dependsOn(adFilterHookPatch, adBlockSettingsPatch)

    execute {
        HomeAdBlockFlagFingerprint.method.addInstructions(0, RETURN_TRUE)
    }
}

@Suppress("unused")
val blockProductPageAdsPatch = patch(
    name = "Block product page ads",
    description = "Removes ad banners and sponsored \"similar products\" cards from product pages. " +
        "Can be switched on/off at runtime in the \"Ad Blocker\" screen.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_FLIPKART)
    dependsOn(adFilterHookPatch, adBlockSettingsPatch)

    execute {
        ProductAdBlockFlagFingerprint.method.addInstructions(0, RETURN_TRUE)
    }
}

@Suppress("unused")
val blockSearchAdsPatch = patch(
    name = "Block search result ads",
    description = "Removes sponsored products and video / animated ad carousels from search results. " +
        "Can be switched on/off at runtime in the \"Ad Blocker\" screen.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_FLIPKART)
    dependsOn(adFilterHookPatch, adBlockSettingsPatch)

    execute {
        SearchAdBlockFlagFingerprint.method.addInstructions(0, RETURN_TRUE)
    }
}
