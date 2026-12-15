package app.zdrgon.patches.setgame.misc

import java.util.logging.Logger

import app.morphe.patcher.patch.resourcePatch
import app.zdrgon.patches.setgame.shared.Constants.COMPATIBILITY_SET

@Suppress("unused")
val unlockAllModesPatch = resourcePatch(
    name = "Unlock all modes",
    description = "Unlocks every game mode without the \$3.99 purchase: the modes list includes every single-player mode and the shop shows the modes pack as owned. The app's over-the-air updates are turned off so an update cannot undo it.",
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
                    0x66054d,
                    hexBytes("49080706"),
                    hexBytes("78087808"),
                    "useInitMyModes premiumModes destructure",
                ),

                BundleSite(
                    0x9493c9,
                    hexBytes("49030201"),
                    hexBytes("78037803"),
                    "useUpgradeOwnership premiumModes destructure",
                ),
            ),
            "Unlock All Modes",
            logger,
        )
    }
}
