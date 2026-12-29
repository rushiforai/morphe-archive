package app.template.patches.pdb.premium

import app.morphe.patcher.patch.mutableClassDefBy
import app.morphe.patcher.patch.patch
import app.template.patches.pdb.PdbAnchors
import app.template.patches.pdb.PdbIsProUserFingerprint
import app.template.patches.pdb.PdbProStatusFingerprint
import app.template.patches.shared.Constants.PDB_COMPATIBILITY
import app.template.patches.shared.enablePhaseAiStatus
import app.template.patches.shared.returnEarly

/**
 * Forces Pdb's client-side pro flags only.
 *
 * Pdb's `isProUser()` is uniquely identified by its developer backdoor
 * preference `mockIsProUser` (verified on 2.145.0 as the single `Z` method
 * containing that literal). Its local `ProStatus` model is identified by the
 * generated `toString()` literal `ProStatus(isPro=`; all zero-argument boolean
 * getters are forced true so UI that reads the model directly agrees.
 *
 * This does NOT grant a real subscription. Server-authoritative checks
 * (premium Soul filters, coins/boosts, type unlocks, some AI limits, billing
 * receipts) still consult the account's subscription and can refuse. The
 * description and the settings screen say this explicitly.
 */
@Suppress("unused")
val pdbMockProPatch = patch(
    name = "Mock Pro (client-side)",
    description = "Forces Pdb's client-side pro predicate (isProUser -> true) and the local " +
        "ProStatus getters to true, and writes the app's mockIsProUser backdoor preference at " +
        "startup. CLIENT-SIDE ONLY: premium-badge UI and client-gated perks change, but " +
        "server-validated features (premium Soul filters, coins/boosts, type unlocks, some AI " +
        "limits) still check the real subscription and can refuse. No real subscription is granted.",
    default = true,
) {
    category("Utility")
    compatibleWith(PDB_COMPATIBILITY)
    extendWith("extensions/extension.mpe")

    execute {
        enablePhaseAiStatus("${PdbAnchors.EXTENSION_PREFIX}PdbSettingsStatus;", "proUnlock")

        val isPro = PdbIsProUserFingerprint.method
        isPro.returnEarly(true)

        val proStatus = PdbProStatusFingerprint.matchOrNull()
            ?: throw IllegalStateException(
                "Pdb ProStatus (toString literal '${PdbAnchors.PRO_STATUS_TO_STRING}') not found — re-audit",
            )
        val mutable = mutableClassDefBy(proStatus.originalClassDef.type)
        val boolGetters = mutable.methods.filter {
            it.returnType == "Z" && it.parameterTypes.isEmpty() && it.implementation != null
        }
        if (boolGetters.isEmpty()) {
            throw IllegalStateException("Pdb ProStatus has no zero-arg boolean getters — re-audit")
        }
        boolGetters.forEach { it.returnEarly(true) }
    }
}
