// patches/src/main/kotlin/io/github/ryuuseiakira/locket/patches/locket/updates/BypassForcedUpdatesPatch.kt
// Kotlin / Morphe Patcher (JVM 11, Android API 26) / Locket Widget Bypass forced updates patch

package io.github.ryuuseiakira.locket.patches.locket.updates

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

private val appUpdateStartUpdateFingerprint = Fingerprint(
    definingClass = "Lcom/locket/Locket/AppUpdateModule;",
    name = "startUpdate",
    parameters = listOf("I"),
    returnType = "V",
)

@Suppress("unused")
val bypassForcedUpdatesPatch = patch(
    name = "Bypass forced updates",
    description = "Prevents forced update dialogs, Google Play in-app update flows, and automatic review prompts. [Toggle in Settings: Live (native Play update flow)]",
    default = true,
) {
    compatibleWith(COMPATIBILITY_LOCKET)
    category(CATEGORY_FEED_PRIVACY)

    dependsOn(spoofSignaturePatch, locketSettingsMenuPatch)

    execute {
        markFeatureAppliedInMainApplication(PatchFeatureId.BYPASS_UPDATES)

        queueBundleMutations(
            "Bypass forced updates",
            HermesMutation.GeneratorEarlyReturn(
                functionName = "?anon_0_",
                requiredStrings = listOf(
                    "forceUpgradeVersionPattern",
                    "recommendUpgradeVersionPattern",
                ),
                returnOpcode = HbcOpcodes.OP_LOAD_CONST_UNDEFINED,
            ),
            HermesMutation.GeneratorEarlyReturn(
                functionName = "?anon_0_",
                requiredStrings = listOf(
                    "currentUser",
                    "getNumSentLockets",
                ),
                returnOpcode = HbcOpcodes.OP_LOAD_CONST_FALSE,
            ),
            HermesMutation.GeneratorEarlyReturn(
                functionName = "?anon_0_",
                requiredStrings = listOf(
                    "logPromptedForStoreReview",
                    "requestReview",
                ),
                returnOpcode = HbcOpcodes.OP_LOAD_CONST_UNDEFINED,
            ),
        )

        appUpdateStartUpdateFingerprint.method.guardVoidEarly(PatchFeatureId.BYPASS_UPDATES)
    }
}
