package farm911tech.morphe.patches.com.mobilexsoft.ezanvakti

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.bytecodePatch

/**
 * Unlock Premium for Ezan Vakti (com.mobilexsoft.ezanvakti 9.5.22-ps, versionCode 755).
 *
 * Verified gates in 9.5.22:
 *  - Lis/d1;->k(Landroid/content/Context;)Z reads the persisted "isabone"
 *    SharedPreferences flag (subscriber). Lis/d1;->d(...) is k() OR the
 *    ezanvaktiproplus package check.
 *  - Lks/i;->C(Landroid/content/Context;Lcom/revenuecat/purchases/CustomerInfo;)Z
 *    is the RevenueCat entitlement-active check (EntitlementInfo.s()Z).
 *  - Lks/i$k;->a()Z is the premium flag on the result object; ks/i.I(...)
 *    persists it back to the "isabone" preference.
 *  - Lcom/revenuecat/purchases/EntitlementInfo;->s()Z is RevenueCat isActive.
 *
 * Forces those gates to true so the app treats the user as subscribed.
 * Server-side (RevenueCat/App Store) validation is not forged.
 */
@Suppress("unused")
val unlockPremiumPatch = bytecodePatch(
    name = "Unlock Premium",
    description = "Unlocks Ezan Vakti premium by forcing the RevenueCat entitlement " +
        "check and the persisted subscriber (isabone) gates to true. " +
        "Tested on 9.5.22-ps (755).",
    default = true,
) {
    compatibleWith(EzanVaktiCompatibility.EZAN_VAKTI)

    execute {
        val returnTrue = """
            const/4 v0, 0x1
            return v0
        """

        fun forceTrue(
            definingClass: String,
            name: String,
            parameters: List<String>,
        ): Boolean {
            return try {
                val fingerprint = Fingerprint(
                    definingClass = definingClass,
                    name = name,
                    returnType = "Z",
                    parameters = parameters,
                )
                val method = fingerprint.method ?: return false
                method.addInstructions(0, returnTrue)
                true
            } catch (_: Exception) {
                false
            }
        }

        var hits = 0

        // Persisted subscriber flag ("isabone").
        if (forceTrue("Lis/d1;", "k", listOf("Landroid/content/Context;"))) hits++
        if (forceTrue("Lis/d1;", "d", listOf("Landroid/content/Context;"))) hits++

        // RevenueCat entitlement-active check used before persisting "isabone".
        if (
            forceTrue(
                "Lks/i;",
                "C",
                listOf(
                    "Landroid/content/Context;",
                    "Lcom/revenuecat/purchases/CustomerInfo;",
                ),
            )
        ) hits++

        // Premium flag on the RevenueCat result object (ks/i$k).
        if (forceTrue("Lks/i\$k;", "a", emptyList())) hits++

        // RevenueCat EntitlementInfo.isActive (s()Z in 9.5.22).
        if (forceTrue("Lcom/revenuecat/purchases/EntitlementInfo;", "s", emptyList())) hits++

        if (hits == 0) {
            throw PatchException(
                "Ezan Vakti: could not find any premium gate " +
                    "(Lis/d1;->k/d, Lks/i;->C, Lks/i\$k;->a, EntitlementInfo;->s)."
            )
        }
    }
}
