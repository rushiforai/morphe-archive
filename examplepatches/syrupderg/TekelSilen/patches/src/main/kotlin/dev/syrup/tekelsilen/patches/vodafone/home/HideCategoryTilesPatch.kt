package dev.syrup.tekelsilen.patches.vodafone.home

import app.morphe.patcher.patch.patch
import dev.syrup.tekelsilen.patches.vodafone.shared.Constants.COMPATIBILITY_VODAFONE
import dev.syrup.tekelsilen.patches.vodafone.shared.extensionPatch
import dev.syrup.tekelsilen.patches.vodafone.shared.keepGone
import dev.syrup.tekelsilen.patches.vodafone.shared.offerSwitch

internal const val SUPER_APP_CATEGORIES =
    "Lcom/vodafone/selfservis/core/ui/dashboard/superAppHomeCategory/SuperAppHomeCategory;"

@Suppress("unused")
val hideCategoryTilesPatch =
    patch(
        name = "Hide category tiles",
        description = "Hides the grid with Vodafone Pay, Happy, Premium and other categories on the home screen.",
        default = true,
    ) {
        compatibleWith(COMPATIBILITY_VODAFONE)
        dependsOn(extensionPatch)

        execute {
            offerSwitch("hide_categories")
            keepGone(SUPER_APP_CATEGORIES, "hide_categories")
        }
    }
