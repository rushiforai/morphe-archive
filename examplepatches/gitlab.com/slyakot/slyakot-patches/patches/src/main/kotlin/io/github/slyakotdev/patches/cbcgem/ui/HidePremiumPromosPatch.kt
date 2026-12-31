package io.github.slyakotdev.patches.cbcgem.ui

import app.morphe.patcher.extensions.InstructionExtensions.replaceInstruction
import app.morphe.patcher.patch.patch
import io.github.slyakotdev.patches.cbcgem.shared.Constants.COMPATIBILITY_CBCGEM
import io.github.slyakotdev.patches.cbcgem.shared.Constants.COMPATIBILITY_CBCGEM_TV
import io.github.slyakotdev.patches.cbcgem.shared.RETURN_FALSE
import io.github.slyakotdev.patches.cbcgem.shared.RETURN_NULL
import io.github.slyakotdev.patches.cbcgem.shared.appCodePatch
import io.github.slyakotdev.patches.cbcgem.shared.indexOfCall
import io.github.slyakotdev.patches.cbcgem.shared.isFrom
import io.github.slyakotdev.patches.cbcgem.shared.methodFrom
import io.github.slyakotdev.patches.cbcgem.shared.args
import io.github.slyakotdev.patches.cbcgem.shared.prepend
import io.github.slyakotdev.patches.cbcgem.shared.registerAt
import io.github.slyakotdev.patches.cbcgem.shared.takes

@Suppress("unused")
val hidePremiumPromosPatch = patch(
    name = "Hide Premium promotions",
    description = "Hides CBC Gem's promo banners and the Premium buttons in home screen rows and the " +
        "carousel. Premium programmes keep their Premium label, and you can still subscribe from My Gem.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_CBCGEM, COMPATIBILITY_CBCGEM_TV)
    dependsOn(appCodePatch)

    execute {
        // Whether a promo banner is shown to this account tier.
        methodFrom("PromoBannerTierExtensions.kt", "the promo banner check") { returnType == "Z" }
            .prepend(RETURN_FALSE)
        // The "Try Premium" button in a row's header; null means no button.
        methodFrom("LineupUIState.kt", "the row's Premium button") {
            returnType.isFrom("LineupCta.kt") && args.isEmpty()
        }.prepend(RETURN_NULL)
        // Only Premium buttons ask this flag; the page itself stays tappable.
        methodFrom("OttCarouselBindingAdapters.kt", "the carousel button") {
            args.firstOrNull() == "Landroid/widget/Button;" && args.lastOrNull() == "Ljava/lang/Boolean;"
        }.apply {
            val result = indexOfCall("the Premium flag") { returnType == "Z" && takes("Ljava/lang/Boolean;") } + 1
            replaceInstruction(result, "const/4 v${registerAt(result)}, 0x0")
        }
    }
}
