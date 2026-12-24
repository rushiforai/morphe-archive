package io.github.slyakotdev.patches.codewords.pro

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.methodCall
import app.morphe.patcher.string

/**
 * The app's central pack-ownership check in 4.12 (`Lqx;->c(Ljava/lang/String;)Z`).
 *
 * It returns true when the "unlock_all_packs" product or the given pack SKU
 * (`level_1`, `level_2_ext3`, ...) is recorded as purchased in the billing
 * helper (`Lpg0;->K(Ljava/lang/String;)Z`, a SharedPreferences-backed flag).
 * Every purchase gate goes through this method: the puzzle list builder
 * (`Lit0;->Y()`), the "next pack" footer (`Lk61;->Y()`), the store list
 * (`Lcm1;->Y()`) and the store discount banner (`Lx12;->c(...)`). Forcing it
 * to return true therefore unlocks every pack without touching billing or
 * storage. `unlock_all_packs` is the product ID of the in-app purchase that
 * unlocks all packs at once; the two `Lpg0;->K` calls (for that product and
 * for the pack SKU) pin the method if the obfuscated names change.
 */
/**
 * The "remove all ads" purchase check in 4.12 (`Luu;->j()Z`).
 *
 * This is a junk-drawer class, but the method is unique: it asks the billing
 * helper (`Lpg0;->K`) whether the `remove_all_ads` product is recorded as
 * purchased. The ad manager's own gate (`Le5;->i()Z`, "has purchased no ads")
 * is this check OR'd with "any purchase recorded", and it is consulted before
 * showing banners (`Le5;->t(...)`), interstitials (`Le5;->c()` /
 * `Le5;->d(...)`) and app-open ads, and before loading interstitials
 * (`Le5;->m(...)`). Forcing this method to return true therefore puts the app
 * in exactly the state of a user who bought "Remove Ads", without touching
 * billing or storage.
 */
object RemoveAllAdsPurchasedFingerprint : Fingerprint(
    definingClass = "Luu;",
    name = "j",
    isStatic = true,
    parameters = listOf(),
    returnType = "Z",
    filters = listOf(
        string("remove_all_ads"),
        methodCall(definingClass = "Lpg0;", name = "K"),
    ),
)

object PackOwnershipCheckFingerprint : Fingerprint(
    definingClass = "Lqx;",
    name = "c",
    isStatic = true,
    parameters = listOf("Ljava/lang/String;"),
    returnType = "Z",
    filters = listOf(
        string("unlock_all_packs"),
        methodCall(definingClass = "Lpg0;", name = "K"),
    ),
)
