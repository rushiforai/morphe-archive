package app.v4n1x.patches.abrp.premium

import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.resourcePatch
import app.v4n1x.patches.abrp.shared.Constants.ABRP_8_0_3
import app.v4n1x.patches.abrp.shared.Constants.ABRP_8_0_3_VERSION_CODE
import app.v4n1x.patches.abrp.shared.Constants.COMPATIBILITY_ABRP
import app.v4n1x.patches.abrp.shared.HERMES_BUNDLE_PATH
import app.v4n1x.patches.abrp.shared.hexToByteArray
import app.v4n1x.patches.abrp.shared.loadTrue
import app.v4n1x.patches.abrp.shared.patchHermesBundle
import app.v4n1x.patches.abrp.shared.replaceExactlyOne
import app.v4n1x.patches.abrp.shared.returnTrue
import app.v4n1x.patches.abrp.updates.disableExpoOtaPatch

/**
 * The selector result function of `isPremiumUserSelector` in ABRP 8.0.3. It first
 * returns false when `isPremiumDisabled` is set, then true for the Android Automotive
 * template build, and otherwise checks whether the account roles include "premium" or
 * "admin". Replacing the function body with `return true` unlocks every paywall and
 * PremiumGate that reads this selector without turning the phone build into the
 * Automotive template build (which changes location and telemetry permission handling).
 */
private val selectorResults = mapOf(
    ABRP_8_0_3 to (
        "890202b15d023402003b020202440202006e45020201449cb144028906019400160106009302b1110144" +
            "050602989004898b6e02050604b11d02160106009303b1110144050602989004fc946e03050604100203" +
            "d2060200960276029500760096007600"
        ).hexToByteArray(),
)

// Little-endian string ID operand for the GetById instructions that read isPremiumUser
// (string ID 62611) from the request-options objects in these functions.
private val premiumUserOperands = mapOf(
    ABRP_8_0_3 to "93f4",
)

private val premiumReads = mapOf(
    "constructChargingOptions" to "450b0400",
    "constructWeatherOptions" to "45050300",
    "ConnectLiveData" to "4513111a",
)

private fun ByteArray.patchPremium(version: String) {
    val selector = selectorResults[version] ?: throw PatchException("Unsupported ABRP version: $version")
    val stringOperand = premiumUserOperands.getValue(version)

    replaceExactlyOne(selector, returnTrue(selector.size), "isPremiumUserSelector result function")

    for ((function, instruction) in premiumReads) {
        val pattern = (instruction + stringOperand).hexToByteArray()
        val replacement = loadTrue(pattern[1], pattern.size)
        replaceExactlyOne(pattern, replacement, "$function isPremiumUser read")
    }
}

internal fun patchPremiumBundle(input: ByteArray, version: String): ByteArray =
    patchHermesBundle(input) { patchPremium(version) }

/**
 * ABRP decides Premium in its JavaScript bundle. `isPremiumUserSelector` is a reselect
 * selector whose result function checks the account roles and whether the app runs as the
 * Automotive template build; every paywall, `PremiumGate` and `MissingPremium` screen reads
 * that selector. Several charging/weather/live-data request builders also read an
 * `isPremiumUser` property directly, so those reads are forced to true as well.
 *
 * The bundle is Hermes bytecode v99. The patch edits the function bodies in place and keeps
 * every bytecode size, leaving the function header table untouched, then refreshes the
 * SHA-1 footer. Because it edits assets/index.android.bundle, it depends on disabling
 * expo-updates so downloaded OTA bundles do not replace the patched one.
 */
@Suppress("unused")
val unlockPremiumPatch = resourcePatch(
    name = "Unlock Premium",
    description = "Forces ABRP's isPremiumUserSelector result and the isPremiumUser option reads to true " +
        "in the embedded Hermes bundle, unlocking local Premium features and removing paywalls. " +
        "Server-authorized per-account data (live telemetry, traffic, weather) stays subject to ABRP's servers.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_ABRP)
    dependsOn(disableExpoOtaPatch)

    execute {
        check(packageMetadata.packageName == "com.iternio.abrpapp" &&
            packageMetadata.versionName == ABRP_8_0_3 &&
            packageMetadata.versionCode == ABRP_8_0_3_VERSION_CODE) {
            "This patch requires the original ABRP $ABRP_8_0_3 APKM (com.iternio.abrpapp, version code $ABRP_8_0_3_VERSION_CODE)."
        }
        val bundle = get(HERMES_BUNDLE_PATH)
        check(bundle.isFile) { "ABRP Hermes bundle not found: $HERMES_BUNDLE_PATH" }
        bundle.writeBytes(patchPremiumBundle(bundle.readBytes(), packageMetadata.versionName))
    }
}
