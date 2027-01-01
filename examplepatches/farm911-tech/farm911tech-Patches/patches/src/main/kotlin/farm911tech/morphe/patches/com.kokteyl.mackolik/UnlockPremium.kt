package farm911tech.morphe.patches.com.kokteyl.mackolik

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.bytecodePatch

/**
 * Unlock Premium (PRO) for Mackolik (com.kokteyl.mackolik 8.5.9, versionCode 8590).
 *
 * App code lives in com.perform.livescores (Perform white-label platform).
 * PRO is the monthly ad-free subscription (strings: pro_version,
 * purchase_pro_*, "Mackolik Reklamsız aboneliği").
 *
 * Verified gates in 8.5.9:
 *  - Lcom/microsoft/clarity/wr/b;->i()Z and ->S0()Z are the central
 *    "ads blocked / is PRO" gates behind the wr/g (dataManager) interface
 *    (i(): 136 call sites in 80 files; S0(): 46 in 22 files). They return
 *    true when prefs_ads_blocked ("prefs_ads_blocked") is set, when the
 *    language is ads-free, or while Ads_Last_blocked_Date is in window.
 *  - AppPreferencesHelper.R()Z reads "pro_account_control_ignore"; when true
 *    the startup pro-check (clarity/OF/C.l) is skipped entirely.
 *  - AppPreferencesHelper.Z()Z reads "pro_account_last_payment_verify_status".
 *  - The per-sport *Headers classes (Football/Basket/Tennis/VolleyBall/
 *    Rugby/Handball/NFL) carry an isPro Boolean from server config;
 *    h() and r() are both getters for it. home/B checks
 *    S0() && FootballHeaders.r() == Boolean.TRUE for PRO UI.
 *
 * Server-side purchase verification is not forged: no fake
 * ProAccountPaymentInfo is injected, so no dummy receipt is sent.
 */
@Suppress("unused")
val unlockPremiumPatch = bytecodePatch(
    name = "Unlock Premium",
    description = "Unlocks Mackolik PRO by forcing the ads-blocked/PRO gates " +
        "(wr/b i/S0), the pro-account prefs (R/Z) and the per-sport " +
        "isPro header getters to true. Tested on 8.5.9 (8590).",
    default = true,
) {
    compatibleWith(MackolikCompatibility.MACKOLIK)

    execute {
        val returnTrue = """
            const/4 v0, 0x1
            return v0
        """
        val returnTrueObject = """
            sget-object v0, Ljava/lang/Boolean;->TRUE:Ljava/lang/Boolean;
            return-object v0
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

        fun forceTrueObject(
            definingClass: String,
            name: String,
        ): Boolean {
            return try {
                val fingerprint = Fingerprint(
                    definingClass = definingClass,
                    name = name,
                    returnType = "Ljava/lang/Boolean;",
                    parameters = emptyList(),
                )
                val method = fingerprint.method ?: return false
                method.addInstructions(0, returnTrueObject)
                true
            } catch (_: Exception) {
                false
            }
        }

        var hits = 0

        // Central PRO / ads-blocked gates behind the wr/g interface.
        if (forceTrue("Lcom/microsoft/clarity/wr/b;", "i", emptyList())) hits++
        if (forceTrue("Lcom/microsoft/clarity/wr/b;", "S0", emptyList())) hits++

        // Pro-account preferences: skip startup pro control, last verify = ok.
        if (
            forceTrue(
                "Lcom/perform/livescores/preferences/AppPreferencesHelper;",
                "R",
                emptyList(),
            )
        ) hits++
        if (
            forceTrue(
                "Lcom/perform/livescores/preferences/AppPreferencesHelper;",
                "Z",
                emptyList(),
            )
        ) hits++

        // Per-sport isPro header getters (h() and r() both read isPro).
        val headersClasses = listOf(
            "Lcom/perform/livescores/domain/capabilities/config/FootballHeaders;",
            "Lcom/perform/livescores/domain/capabilities/config/BasketHeaders;",
            "Lcom/perform/livescores/domain/capabilities/config/TennisHeaders;",
            "Lcom/perform/livescores/domain/capabilities/config/VolleyBallHeaders;",
            "Lcom/perform/livescores/domain/capabilities/config/RugbyHeaders;",
            "Lcom/perform/livescores/domain/capabilities/config/HandballHeaders;",
            "Lcom/perform/livescores/domain/capabilities/config/NFLHeaders;",
        )
        for (headersClass in headersClasses) {
            if (forceTrueObject(headersClass, "h")) hits++
            if (forceTrueObject(headersClass, "r")) hits++
        }

        if (hits == 0) {
            throw PatchException(
                "Mackolik: could not find any PRO gate " +
                    "(wr/b i/S0, AppPreferencesHelper R/Z, *Headers h/r)."
            )
        }
    }
}
