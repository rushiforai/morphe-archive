package app.template.patches.lwpplus.premium

import app.morphe.patcher.patch.bytecodePatch
import app.template.patches.lwpplus.shared.AD_STATE_DONATED
import app.template.patches.lwpplus.shared.PURCHASE_STATE_NOT_DONATED_YET
import app.template.patches.lwpplus.shared.PurchaseStateEnumFingerprint
import app.template.patches.lwpplus.shared.adFreeStatePatch
import app.template.patches.lwpplus.shared.aliasEnumConstants
import app.template.patches.shared.Constants.COMPATIBILITY_LWPPLUS

// LWP+'s only purchase is "no ads" (a one-time product and a subscription, verified locally by the
// app's billing code). That code collapses the products into one app-wide purchase state (Loading /
// NotDonatedYet / Donated) that the ad decision and the Block Store backup of the purchase read.
@Suppress("unused")
val enablePremiumPatch = bytecodePatch(
    name = "Enable Premium",
    description = "Unlocks the ad-free purchase.",
) {
    compatibleWith(COMPATIBILITY_LWPPLUS)

    // 1. The ad state always reads Donated (AdFreeState.kt). Needed on its own: on a patched build the
    // app turns a Donated purchase state into the ad-free state only after its own signing-certificate
    // check, which fails, and that check is not forced (it also gates extra crash data).
    dependsOn(adFreeStatePatch)

    execute {
        // 2. The purchase state reads Donated where the billing code would store NotDonatedYet. Field
        // cross references (3.83): the NotDonatedYet field is read only by the two places that store
        // it into the purchase LiveData (the billing result and the Block Store restore, each a
        // compare-then-set), so every "not bought" result is stored as the Donated instance. The
        // ad decision then takes its "bought" branch (no ad SDK start) and the restore code treats the
        // user as a buyer. The per-product purchase rows on the purchase screen still show Play's
        // real answer.
        PurchaseStateEnumFingerprint.method.aliasEnumConstants(
            target = AD_STATE_DONATED,
            aliases = listOf(PURCHASE_STATE_NOT_DONATED_YET),
        )
    }
}
