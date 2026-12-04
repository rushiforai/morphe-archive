// patches/src/main/kotlin/io/github/ryuuseiakira/locket/patches/locket/ads/RemoveAdsPatch.kt
// Kotlin / Morphe Patcher (JVM 11, Android API 26) / Locket Widget Remove ads patch

package io.github.ryuuseiakira.locket.patches.locket.ads

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.patch.patch
import app.morphe.patcher.util.returnEarly
import app.morphe.patches.all.misc.fix.spoofsignature.spoofSignaturePatch
import io.github.ryuuseiakira.locket.patches.shared.Constants.COMPATIBILITY_LOCKET
import io.github.ryuuseiakira.locket.patches.shared.HermesHbc96
import io.github.ryuuseiakira.locket.patches.shared.patchLocketBundle

private val nimbusAdsInitializeFingerprint = Fingerprint(
    definingClass = "Lcom/locket/Locket/Ads/NimbusAdsModule;",
    name = "initialize",
    parameters = emptyList(),
    returnType = "V",
)

/**
 * Disables History feed ads, ad impression/reporting flags, client-side ad eligibility, and
 * native Nimbus Ad SDK startup initialization.
 *
 * Attachment: `assets/index.android.bundle` (`androidHistoryAdsEnabled`,
 * `androidHistoryAdsReportingEnabled`, `isUserEligibleForAds`) and `NimbusAdsModule.initialize`
 * in DEX.
 * Mechanism: Overrides Remote Config `Call2` getters to `false`, short-circuits
 * `isUserEligibleForAds` to `LoadConstFalse r0; Ret r0`, and returns early from
 * `NimbusAdsModule.initialize()V`.
 * Constraint: Fixed-length HBC v96 rewrites depend on unique named helper functions; native module
 * hook preserves React module registration while preventing Nimbus SDK initialization.
 */
@Suppress("unused")
val removeAdsPatch = patch(
    name = "Remove ads",
    description = "Disables history feed ads, ad reporting, client-side ad eligibility gates, and Nimbus ad SDK startup.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_LOCKET)

    dependsOn(spoofSignaturePatch)

    execute {
        patchLocketBundle(
            HermesHbc96.Mutation.RemoteConfigReturnConst(
                functionName = "androidHistoryAdsEnabled",
                getterMethodName = "getBoolean",
                configKey = "android_history_ads_enabled",
                returnOpcode = HermesHbc96.OP_LOAD_CONST_FALSE,
            ),
            HermesHbc96.Mutation.RemoteConfigReturnConst(
                functionName = "androidHistoryAdsReportingEnabled",
                getterMethodName = "getBoolean",
                configKey = "android_history_ads_reporting_enabled",
                returnOpcode = HermesHbc96.OP_LOAD_CONST_FALSE,
            ),
            HermesHbc96.Mutation.FunctionEarlyReturn(
                functionName = "isUserEligibleForAds",
                replacement = byteArrayOf(
                    HermesHbc96.OP_LOAD_CONST_FALSE,
                    0x00,
                    HermesHbc96.OP_RET,
                    0x00,
                ),
                requiredStrings = listOf("historyAdsEarliestLegalNoticeDate"),
            ),
        )

        nimbusAdsInitializeFingerprint.method.returnEarly()
    }
}
