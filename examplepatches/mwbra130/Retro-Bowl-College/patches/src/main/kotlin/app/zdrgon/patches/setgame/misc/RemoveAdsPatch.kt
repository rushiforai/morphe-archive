package app.zdrgon.patches.setgame.misc

import java.util.logging.Logger

import app.morphe.patcher.patch.resourcePatch
import app.zdrgon.patches.setgame.shared.Constants.COMPATIBILITY_SET

@Suppress("unused")
val removeAdsPatch = resourcePatch(
    name = "Remove ads",
    description = "Removes ads without the \$2.99 purchase: the game is set to its ads-removed state, so no banners or full-screen ads are shown. The app's over-the-air updates are turned off so an update cannot undo it.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_SET)

    dependsOn(disableExpoOtaPatch)

    execute {
        val logger = Logger.getLogger(this::class.java.name)
        applyBundleEdits(
            get("assets/index.android.bundle"),
            listOf(

                BundleSite(
                    0x6d6c9e,
                    hexBytes("49040702"),
                    hexBytes("78047804"),
                    "useRemoveAdsPurchase adsRemoved destructure",
                ),

                BundleSite(
                    0x9493ef,
                    hexBytes("49020201"),
                    hexBytes("78027802"),
                    "useUpgradeOwnership adsRemoved destructure",
                ),

                BundleSite(
                    0x6d544e,
                    hexBytes("0b01010b0001"),
                    hexBytes("78008e047800"),
                    "adsRemovedOf boolean tail",
                ),
            ),
            "Remove Ads",
            logger,
        )
    }
}
