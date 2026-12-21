package app.polishapps.patches.poczta.ads

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.bytecodePatch
import app.polishapps.patches.poczta.shared.methodIn
import app.polishapps.patches.shared.Constants.COMPATIBILITY_WP_POCZTA

/** The collector of the flow that picks the premium advert to show, or null for premium users. */
private const val PREMIUM_PROMOTION_COLLECTOR =
    "Lpl/wp/domain/feature/premium/acquisition/base/GetPremiumAcquisitionIfAllowed\$invoke\$\$inlined\$map\$1\$2;"

@Suppress("unused")
val hidePremiumPromotionsPatch = bytecodePatch(
    name = "Hide premium promotions",
    description = "Hides the banner and the panel in the message list that advertise the paid premium " +
        "mailbox. Premium can still be bought in the app.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_WP_POCZTA)

    execute {
        // emit(isPremium, continuation): answer as for a premium user, so no advert is picked. A resumed
        // call passes null and does not read the parameter again.
        methodIn(PREMIUM_PROMOTION_COLLECTOR, "emit") { method ->
            method.returnType == "Ljava/lang/Object;" && method.parameterTypes.size == 2
        }.addInstructions(0, "sget-object p1, Ljava/lang/Boolean;->TRUE:Ljava/lang/Boolean;")
    }
}
