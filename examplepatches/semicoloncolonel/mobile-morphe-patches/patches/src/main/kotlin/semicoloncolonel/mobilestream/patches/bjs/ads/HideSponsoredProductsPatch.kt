package semicoloncolonel.mobilestream.patches.bjs.ads

import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.bytecodePatch
import semicoloncolonel.mobilestream.patches.bjs.shared.Constants
import semicoloncolonel.mobilestream.patches.shared.misc.filterJsRequests
import semicoloncolonel.mobilestream.patches.shared.misc.forEachMatchingMethod
import semicoloncolonel.mobilestream.patches.shared.misc.returnEarly

// BJ's 15.15.0 is a React Native app. Its JavaScript asks Criteo's retail
// media API (d.us.criteo.com/delivery/retailmedia) for the sponsored products
// in search, category, and product pages, and Microsoft PromoteIQ
// (bjs.ms.tagdelivery.com) for the sponsored banners. Both requests go through
// React Native's NetworkingModule, where SponsoredRequestBlocker swaps them
// for a closed local port. The app already handles that error and shows the
// page without the placements.
//
// The partner offers after checkout come from the Rokt SDK, through its
// mParticle kit. Every public Rokt.execute() ends in
// RoktInternalImplementation.execute, which now returns at once, so no offer
// is requested or shown.

private const val BLOCKER = "Lsemicoloncolonel/mobilestream/extension/bjs/ads/SponsoredRequestBlocker;"
private const val ROKT_INTERNAL = "Lcom/rokt/roktsdk/RoktInternalImplementation;"

@Suppress("unused")
val hideSponsoredProductsPatch = bytecodePatch(
    name = "Hide sponsored products",
    description = "Removes the sponsored products and banners from search, category, and product pages, " +
        "and the partner offers after checkout.",
) {
    category("Ads")
    compatibleWith(Constants.COMPATIBILITY)

    extendWith("extensions/extension.mpe")

    execute {
        filterJsRequests(BLOCKER)

        val rokt = forEachMatchingMethod(
            { it.type == ROKT_INTERNAL },
            { method ->
                method.name.startsWith("execute\$roktsdk") &&
                    method.returnType == "V" &&
                    method.parameterTypes.firstOrNull()?.toString() == "Ljava/lang/String;"
            },
        ) { it.returnEarly("return-void") }
        if (rokt == 0) throw PatchException("Rokt execute not found")
    }
}
