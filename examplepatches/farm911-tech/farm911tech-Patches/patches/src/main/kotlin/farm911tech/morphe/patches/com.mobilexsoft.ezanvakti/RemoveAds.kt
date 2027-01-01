package farm911tech.morphe.patches.com.mobilexsoft.ezanvakti

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.bytecodePatch

/**
 * Remove Ads for Ezan Vakti (com.mobilexsoft.ezanvakti 9.5.22-ps, versionCode 755).
 *
 * Ads gate in 9.5.22 (Lis/d1;):
 *  - g(Landroid/content/Context;)Z is the main ads-enabled gate: it returns
 *    true only when the user is not subscribed (k() false), no rewarded /
 *    AdsBlockedUntil window is active, and the remote ads check passes.
 *    Called from ~38 files (58 call sites). Forcing false disables ads.
 *  - f(Landroid/content/Context;)Z simply forwards h() (= g() && !grace) and
 *    is used by the interstitial/ad managers directly. Forced false as well.
 *
 * Note: "Unlock Premium" already makes g() return false via k() == true.
 * This patch disables ads on its own, without needing the premium unlock.
 */
@Suppress("unused")
val removeAdsPatch = bytecodePatch(
    name = "Remove Ads",
    description = "Disables Ezan Vakti ads by forcing the ads-enabled gates " +
        "(Lis/d1;->g/f) to false. Tested on 9.5.22-ps (755).",
    default = true,
) {
    compatibleWith(EzanVaktiCompatibility.EZAN_VAKTI)

    execute {
        val returnFalse = """
            const/4 v0, 0x0
            return v0
        """

        fun forceFalse(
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
                method.addInstructions(0, returnFalse)
                true
            } catch (_: Exception) {
                false
            }
        }

        var hits = 0

        if (forceFalse("Lis/d1;", "g", listOf("Landroid/content/Context;"))) hits++
        if (forceFalse("Lis/d1;", "f", listOf("Landroid/content/Context;"))) hits++

        if (hits == 0) {
            throw PatchException(
                "Ezan Vakti: could not find ads gates (Lis/d1;->g/f)."
            )
        }
    }
}
