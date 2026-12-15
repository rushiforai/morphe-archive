package app.zdrgon.patches.setgame.misc

import java.util.logging.Logger

import app.morphe.patcher.patch.resourcePatch
import app.zdrgon.patches.setgame.shared.Constants.COMPATIBILITY_SET

@Suppress("unused")
val unlockAllThemesPatch = resourcePatch(
    name = "Unlock all themes",
    description = "Unlocks all themes without the \$3.99 purchase: every theme becomes available and the shop shows the theme pack as owned. The app's over-the-air updates are turned off so an update cannot undo it.",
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
                    0x61854d,
                    hexBytes("49050605"),
                    hexBytes("78057805"),
                    "useInitSkin unlockedAllThemes destructure",
                ),

                BundleSite(
                    0x949415,
                    hexBytes("49010001"),
                    hexBytes("78017801"),
                    "useUpgradeOwnership unlockedAllThemes destructure",
                ),
            ),
            "Unlock All Themes",
            logger,
        )
    }
}
