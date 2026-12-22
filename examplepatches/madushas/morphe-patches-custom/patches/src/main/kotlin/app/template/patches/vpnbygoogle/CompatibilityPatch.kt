package app.template.patches.vpnbygoogle

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.patch.patch
import app.template.patches.shared.Constants.WILDLIFE_COMPATIBILITY
import app.template.patches.shared.conditionalUseHookObject
import app.template.patches.shared.conditionalReturnTrue
import app.template.patches.shared.conditionalReturnTrueFromHookWithTwoObjects
import app.template.patches.shared.enablePhaseAiStatus
import app.template.patches.shared.patchLog
import app.template.patches.shared.requireExactlyOneMatch

private fun Fingerprint.requireUniqueMethod(what: String) =
    requireExactlyOneMatch(matchAllOrNull(), what).method

private const val WILDLIFE_HOOKS = "Lapp/template/extension/phaseai/wildlife/WildlifeHooks;"
private const val WILDLIFE_STATUS = "Lapp/template/extension/phaseai/wildlife/WildlifeSettingsStatus;"

internal val wildlifePixelFlagQuery = Fingerprint(
    definingClass = "Letr;",
    name = "r",
    returnType = "Ljpo;",
    parameters = emptyList(),
)

internal val wildlifeMobileNetworkFlag = Fingerprint(
    definingClass = "Letr;",
    name = "ap",
    returnType = "Z",
    parameters = emptyList(),
)

internal val wildlifeWiderIpPref = Fingerprint(
    definingClass = "Letw;",
    name = "M",
    returnType = "Z",
    parameters = emptyList(),
)

internal val wildlifeSettingsPreferenceClick = Fingerprint(
    definingClass = "Lcom/google/android/apps/privacy/wildlife/settings/settingsui/MainSettingFragment;",
    name = "a",
    returnType = "Z",
    parameters = listOf("Landroidx/preference/Preference;"),
)

internal val wildlifeAdvancedVpnAlwaysOnBundle = Fingerprint(
    definingClass = "Lesr;",
    name = "b",
    returnType = "Landroid/os/Bundle;",
    parameters = emptyList(),
)

internal val wildlifeAdvancedVpnQueryFuture = Fingerprint(
    definingClass = "Lesr;",
    name = "c",
    returnType = "Ljpo;",
    parameters = emptyList(),
)

/**
 * Non-Google / non-Pixel compatibility for VPN by Google:
 * - forces the Phenotype Pixel VPN device flag query (`Letr;->r`) to a resolved true task;
 * - allows VPN on mobile networks (`Letr;->ap` returns true so the carrier-config gate is
 *   skipped and the onboarding mobile-network switch is shown);
 * - optionally requests the wider country IP region via the app's persisted preference;
 * - replaces missing Pixel Settings lockdown/app-bypass intents with AOSP VPN settings and
 *   gives the missing AdvancedVpnContentProvider calls a safe Bundle fallback.
 *
 * Server account eligibility, Play Integrity attestation and PPN provisioning remain
 * server-validated and are not bypassed by this patch.
 */
@Suppress("unused")
val wildlifeCompatibilityPatch = patch(
    name = "Non-Google device compatibility",
    description = "Makes VPN by Google cooperate on non-Pixel/non-Google devices: forces the " +
        "Pixel VPN device flag query true, allows VPN on mobile networks instead of the " +
        "carrier-config default, adds an optional country-level wider IP region request, " +
        "uses AOSP system VPN settings when the Pixel Settings activities are missing, and " +
        "safely handles the missing Google AdvancedVpnContentProvider calls. Google account " +
        "eligibility, Play Integrity and VPN provisioning remain server-validated.",
    default = true,
) {
    category("Compatibility")
    compatibleWith(WILDLIFE_COMPATIBILITY)
    extendWith("extensions/extension.mpe")

    execute {
        enablePhaseAiStatus(WILDLIFE_STATUS, "compatibility")

        wildlifePixelFlagQuery
            .requireUniqueMethod("VPN Pixel device flag query Letr;->r()Ljpo;")
            .conditionalUseHookObject(WILDLIFE_HOOKS, "pixelVpnDeviceTask", "Ljpo;")
        wildlifeMobileNetworkFlag
            .requireUniqueMethod("VPN carrier-config bypass flag Letr;->ap()Z")
            .conditionalReturnTrue(WILDLIFE_HOOKS, "mobileNetworkAllowed")
        wildlifeWiderIpPref
            .requireUniqueMethod("VPN wider IP region preference Letw;->M()Z")
            .conditionalReturnTrue(WILDLIFE_HOOKS, "widerIpEnabled")
        wildlifeSettingsPreferenceClick
            .requireUniqueMethod("VPN Settings preference handler MainSettingFragment;->a(Preference;)Z")
            .conditionalReturnTrueFromHookWithTwoObjects(WILDLIFE_HOOKS, "openSystemVpnSettingsFallback")
        wildlifeAdvancedVpnAlwaysOnBundle
            .requireUniqueMethod("VPN advanced always-on Bundle call Lesr;->b()Landroid/os/Bundle;")
            .conditionalUseHookObject(WILDLIFE_HOOKS, "advancedVpnAlwaysOnFallback", "Landroid/os/Bundle;")
        wildlifeAdvancedVpnQueryFuture
            .requireUniqueMethod("VPN advanced always-on query future Lesr;->c()Ljpo;")
            .conditionalUseHookObject(WILDLIFE_HOOKS, "advancedVpnQueryFallbackTask", "Ljpo;")

        patchLog("VPN by Google non-Pixel compatibility hooks installed")
    }
}
