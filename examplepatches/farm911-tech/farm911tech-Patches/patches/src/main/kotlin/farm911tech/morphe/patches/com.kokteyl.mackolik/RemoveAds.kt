package farm911tech.morphe.patches.com.kokteyl.mackolik

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.bytecodePatch

/**
 * Remove Ads for Mackolik (com.kokteyl.mackolik 8.5.9, versionCode 8590).
 *
 * Verified gates in 8.5.9 (dataManager = wr/g, impl = wr/b):
 *  - i()Z is the main ads-blocked gate (136 call sites): callers zero out
 *    banner heights / skip ad containers when it is true.
 *  - S0()Z is the second ads-blocked gate (46 call sites, e.g. forum/home).
 *  - A2(Ljava/lang/Boolean;)Z is the overlay-interstitial gate used by
 *    OverlayInterstitial and SonuclarOverlayInterstitial with
 *    Config.showInterstitial as the argument: when A2 returns true the
 *    interstitial load is skipped. A2 must be patched directly because
 *    its language-ads-free branch returns !showInterstitial regardless
 *    of i().
 *
 * Note: "Unlock Premium" already forces i()/S0() to true. This patch can
 * also be used on its own to block ads (including interstitials via A2)
 * without the PRO header/prefs unlock.
 */
@Suppress("unused")
val removeAdsPatch = bytecodePatch(
    name = "Remove Ads",
    description = "Disables Mackolik ads by forcing the ads-blocked gates " +
        "(wr/b i/S0) and the overlay interstitial gate (wr/b A2) to true. " +
        "Tested on 8.5.9 (8590).",
    default = true,
) {
    compatibleWith(MackolikCompatibility.MACKOLIK)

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

        if (forceTrue("Lcom/microsoft/clarity/wr/b;", "i", emptyList())) hits++
        if (forceTrue("Lcom/microsoft/clarity/wr/b;", "S0", emptyList())) hits++
        if (
            forceTrue(
                "Lcom/microsoft/clarity/wr/b;",
                "A2",
                listOf("Ljava/lang/Boolean;"),
            )
        ) hits++

        if (hits == 0) {
            throw PatchException(
                "Mackolik: could not find ads gates (wr/b i/S0/A2)."
            )
        }
    }
}
