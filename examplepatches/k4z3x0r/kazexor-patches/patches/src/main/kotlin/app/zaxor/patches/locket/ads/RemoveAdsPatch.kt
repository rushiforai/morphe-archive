/*
 * KazeXor Patches — Copyright (C) 2026 k4z3x0r (https://github.com/k4z3x0r/kazexor-patches)
 * SPDX-License-Identifier: GPL-3.0-or-later
 *
 * Subject to GPL-3.0 Section 7(b) & 7(c) additional terms in NOTICE:
 * Any redistribution, fork, or derivative work MUST preserve this notice
 * and visibly credit https://github.com/k4z3x0r/kazexor-patches.
 */
// patches/src/main/kotlin/app/zaxor/patches/locket/ads/RemoveAdsPatch.kt
// Kotlin / Morphe Patcher 2.7 (JVM 11, Android API 26) / Clean-room KazeXor LocketPolicyKernel ad removal

package app.zaxor.patches.locket.ads

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.patch.patch
import app.zaxor.patches.locket.network.spoofFirebaseCertPatch
import app.zaxor.patches.locket.settings.locketSettingsMenuPatch
import app.zaxor.patches.locket.shared.Constants.CATEGORY_FEED_PRIVACY
import app.zaxor.patches.locket.shared.Constants.COMPATIBILITY_LOCKET
import app.zaxor.patches.locket.shared.LocketPolicyKernel.bindHermesWithDexVoidGuard
import app.zaxor.patches.locket.shared.PatchFeatureId
import app.zaxor.patches.locket.shared.hermes.HbcOpcodes
import app.zaxor.patches.locket.shared.hermes.HermesMutation

private val nimbusAdsInitializeFingerprint = Fingerprint(
    definingClass = "Lcom/locket/Locket/Ads/NimbusAdsModule;",
    name = "initialize",
    parameters = emptyList(),
    returnType = "V",
)

internal val removeAdsPatch = patch {
    compatibleWith(COMPATIBILITY_LOCKET)
    category(CATEGORY_FEED_PRIVACY)

    dependsOn(spoofFirebaseCertPatch, locketSettingsMenuPatch)

    execute {
        bindHermesWithDexVoidGuard(
            featureId = PatchFeatureId.REMOVE_ADS,
            label = "Ad-free History & feed",
            fingerprint = nimbusAdsInitializeFingerprint,
            HermesMutation.GuardWithRNFBConfig(
                functionName = "androidHistoryAdsEnabled",
                configKey = "android_history_ads_enabled",
                stubReturnOpcode = HbcOpcodes.OP_LOAD_CONST_FALSE,
            ),
            HermesMutation.GuardWithRNFBConfig(
                functionName = "androidHistoryAdsReportingEnabled",
                configKey = "android_history_ads_enabled",
                stubReturnOpcode = HbcOpcodes.OP_LOAD_CONST_FALSE,
            ),
            HermesMutation.GuardWithRNFBConfig(
                functionName = "isUserEligibleForAds",
                configKey = "android_history_ads_enabled",
                stubReturnOpcode = HbcOpcodes.OP_LOAD_CONST_FALSE,
                requiredStrings = listOf("historyAdsEarliestLegalNoticeDate"),
            ),
        )
    }
}
