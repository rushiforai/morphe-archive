package hdgenie.patches.homedepot

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.mutableClassDefByOrNull
import app.morphe.patcher.patch.patch
import hdgenie.patches.homedepot.Constants.HOME_DEPOT

private const val PRESENTABLE = "Lcom/adobe/marketing/mobile/services/ui/common/AEPPresentable;"

/**
 * The full-screen promotions (Cyber Deals and the like) are in-app messages of the Adobe SDK the
 * app carries. Every one is put on screen by AEPPresentable.show(), which here returns at once, so
 * the message is never shown.
 */
@Suppress("unused")
val blockPromoPopupsPatch = patch(
    name = "Block promo popups",
    description = "Stops the full-screen promotion popups (Cyber Deals and similar) from appearing.",
) {
    compatibleWith(HOME_DEPOT)

    execute {
        val show = mutableClassDefByOrNull(PRESENTABLE)?.methods
            ?.singleOrNull { it.name == "show" && it.parameterTypes.isEmpty() }
            ?: throw PatchException("AEPPresentable.show() was not found")

        show.addInstructions(0, "return-void")
    }
}
