// patches/src/main/kotlin/io/github/ryuuseiakira/locket/patches/locket/ads/RemoveAdsPatch.kt
// Kotlin / Morphe Patcher (JVM 11, Android API 26) / Locket Widget Remove ads patch

package io.github.ryuuseiakira.locket.patches.locket.ads

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.patch.patch
import app.morphe.patches.all.misc.fix.spoofsignature.spoofSignaturePatch
import io.github.ryuuseiakira.locket.patches.locket.settings.locketSettingsMenuPatch
import io.github.ryuuseiakira.locket.patches.shared.Constants.CATEGORY_FEED_PRIVACY
import io.github.ryuuseiakira.locket.patches.shared.Constants.COMPATIBILITY_LOCKET
import io.github.ryuuseiakira.locket.patches.shared.PatchFeatureId
import io.github.ryuuseiakira.locket.patches.shared.guardVoidEarly
import io.github.ryuuseiakira.locket.patches.shared.hermes.HbcOpcodes
import io.github.ryuuseiakira.locket.patches.shared.hermes.HermesMutation
import io.github.ryuuseiakira.locket.patches.shared.markFeatureAppliedInMainApplication
import io.github.ryuuseiakira.locket.patches.shared.queueBundleMutations

private val nimbusAdsInitializeFingerprint = Fingerprint(
    definingClass = "Lcom/locket/Locket/Ads/NimbusAdsModule;",
    name = "initialize",
    parameters = emptyList(),
    returnType = "V",
)

@Suppress("unused")
val removeAdsPatch = patch(
    name = "Remove ads",
    description = "Disables history feed ads, ad reporting, client-side ad eligibility gates, and Nimbus ad SDK startup. [Toggle in Settings: Restart]",
    default = true,
) {
    compatibleWith(COMPATIBILITY_LOCKET)
    category(CATEGORY_FEED_PRIVACY)

    dependsOn(spoofSignaturePatch, locketSettingsMenuPatch)

    execute {
        markFeatureAppliedInMainApplication(PatchFeatureId.REMOVE_ADS)

        queueBundleMutations(
            "Remove ads",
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

        nimbusAdsInitializeFingerprint.method.guardVoidEarly(PatchFeatureId.REMOVE_ADS)
    }
}
