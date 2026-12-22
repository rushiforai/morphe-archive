package app.template.patches.vpnbygoogle

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.patch.patch
import app.template.patches.shared.Constants.WILDLIFE_COMPATIBILITY
import app.template.patches.shared.conditionalReturnTrue
import app.template.patches.shared.enablePhaseAiStatus
import app.template.patches.shared.patchLog
import app.template.patches.shared.requireExactlyOneMatch

private fun Fingerprint.requireUniqueMethod(what: String) =
    requireExactlyOneMatch(matchAllOrNull(), what).method

private const val WILDLIFE_HOOKS = "Lapp/template/extension/phaseai/wildlife/WildlifeHooks;"
private const val WILDLIFE_STATUS = "Lapp/template/extension/phaseai/wildlife/WildlifeSettingsStatus;"

internal val wildlifeIsAllowedAccount = Fingerprint(
    definingClass = "Leqq;",
    name = "o",
    returnType = "Z",
    parameters = listOf("Leqg;"),
)

/**
 * Experimental client-UI-only override: lets the app proceed to its provisioning attempt
 * when the cached/server eligibility says the selected account is not allowed. This does
 * not unlock Google's VPN service — the Phosphor EligibleInternal RPC, Play Integrity and
 * PPN provisioning remain server-authoritative. Off by default.
 */
@Suppress("unused")
val wildlifeEligibilityUiPatch = patch(
    name = "Allow client eligibility UI bypass",
    description = "Experimental client-UI-only override for VPN by Google: lets the app attempt " +
        "provisioning even when cached/server account eligibility says the account is not " +
        "allowed. It does not unlock or guarantee the VPN service; Google account/location " +
        "eligibility, Play Integrity attestation and PPN provisioning remain server-validated. " +
        "Off by default.",
    default = false,
) {
    category("Experimental")
    compatibleWith(WILDLIFE_COMPATIBILITY)
    extendWith("extensions/extension.mpe")

    execute {
        enablePhaseAiStatus(WILDLIFE_STATUS, "eligibilityUi")
        wildlifeIsAllowedAccount
            .requireUniqueMethod("VPN account eligibility check Leqq;->o(Leqg;)Z")
            .conditionalReturnTrue(WILDLIFE_HOOKS, "eligibilityUiOverride")
        patchLog("VPN by Google client-side eligibility UI bypass installed (server checks unchanged)")
    }
}
