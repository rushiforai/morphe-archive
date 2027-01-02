package farm911tech.morphe.patches.com.lmr.lfm

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.fieldAccess
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.string
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction

private const val MAIN_ACTIVITY = "Lcom/lmr/lfm/MainActivity;"
private const val PREMIUM_STATE = "Lcom/lmr/lfm/TamilMetropolitanNorthcentralPromotedRecent;"
private const val SIGNATURE_CHECK = "Lcom/lmr/lfm/BnfRayaAtkinsBuku;"

/**
 * Unlock Premium for LMR - Copyleft Music (com.lmr.lfm 6.8.8, versionCode 688).
 *
 * Premium system in 6.8.8 (verified against the stock APK):
 *  - TamilMetropolitanNorthcentralPromotedRecent is the premium state
 *    holder (SharedPreferences keys "is_premium", "is_premium_from_play",
 *    "is_premium_last_confirmed"). a() = cached premium still valid,
 *    f() = Play premium valid, h() = cached overall verdict,
 *    s() = redeem premium flag; z(Z,String) = set redeem premium.
 *  - MainActivity.P8(Z,String) is the renderPremium path: it stores its
 *    boolean argument into the MainActivity.n0 premium field (checked
 *    directly by the ad-init code) and picks the premium UI branch.
 *  - BnfRayaAtkinsBuku.c(Context) is the signing-certificate check
 *    (also feed into the app's tamper-signal collection).
 *
 * Forces the premium getters to true, forces the setter/render
 * arguments to true, seeds the cached premium field in the state
 * holder constructor, and passes the signature check.
 */
@Suppress("unused")
val unlockPremiumPatch = bytecodePatch(
    name = "Unlock Premium",
    description = "Unlocks LMR premium permanently: ad-free playback, no premium " +
        "prompts and no active subscription requirement. The signing-certificate " +
        "check is also passed so the app does not fall back into limited mode " +
        "after patching. Tested on 6.8.8 (688).",
    default = true,
) {
    compatibleWith(LmrCompatibility.LMR)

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

        fun forceFirstBooleanArgumentTrue(
            definingClass: String,
            name: String,
            parameters: List<String>,
        ): Boolean {
            return try {
                val fingerprint = Fingerprint(
                    definingClass = definingClass,
                    name = name,
                    returnType = "V",
                    parameters = parameters,
                )
                val method = fingerprint.method ?: return false
                method.addInstructions(0, "const/4 p1, 0x1")
                true
            } catch (_: Exception) {
                false
            }
        }

        var hits = 0

        // Premium state getters.
        if (forceTrue(PREMIUM_STATE, "a", emptyList())) hits++
        if (forceTrue(PREMIUM_STATE, "f", emptyList())) hits++
        if (forceTrue(PREMIUM_STATE, "h", emptyList())) hits++
        if (forceTrue(PREMIUM_STATE, "s", emptyList())) hits++

        // Premium setter: always store redeem premium as true.
        if (forceFirstBooleanArgumentTrue(PREMIUM_STATE, "z", listOf("Z", "Ljava/lang/String;"))) hits++

        // Render path: always render as premium (also sets MainActivity.n0).
        // Bound to the renderPremium log string so a renamed overload with
        // the same signature cannot be hit by accident.
        try {
            val fingerprint = Fingerprint(
                definingClass = MAIN_ACTIVITY,
                name = "P8",
                returnType = "V",
                parameters = listOf("Z", "Ljava/lang/String;"),
                filters = listOf(string("MainActivity: renderPremium=")),
            )
            val method = fingerprint.method
            if (method != null) {
                method.addInstructions(0, "const/4 p1, 0x1")
                hits++
            }
        } catch (_: Exception) {
        }

        // Cached premium field seeding in the state holder constructor:
        // store 1 into the "is_premium" cached field instead of the
        // SharedPreferences result.
        try {
            val fingerprint = Fingerprint(
                definingClass = PREMIUM_STATE,
                name = "<init>",
                returnType = "V",
                parameters = listOf("Landroid/content/Context;"),
                filters = listOf(
                    fieldAccess(
                        opcode = Opcode.IPUT_BOOLEAN,
                        definingClass = PREMIUM_STATE,
                        name = "l",
                        type = "Z",
                    ),
                ),
            )
            val match = fingerprint.instructionMatches.firstOrNull()
            val method = fingerprint.method
            if (match != null && method != null) {
                val register = match.getInstruction<OneRegisterInstruction>().registerA
                method.addInstructions(match.index, "const/4 v$register, 0x1")
                hits++
            }
        } catch (_: Exception) {
        }

        // Signing-certificate check.
        if (forceTrue(SIGNATURE_CHECK, "c", listOf("Landroid/content/Context;"))) hits++

        if (hits == 0) {
            throw PatchException(
                "LMR: could not find any premium gate " +
                    "(TamilMetropolitan a/f/h/s/z, MainActivity P8, BnfRaya c)."
            )
        }
    }
}
