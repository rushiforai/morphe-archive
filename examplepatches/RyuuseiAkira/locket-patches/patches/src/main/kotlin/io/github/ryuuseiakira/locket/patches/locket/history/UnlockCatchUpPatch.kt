// patches/src/main/kotlin/io/github/ryuuseiakira/locket/patches/locket/history/UnlockCatchUpPatch.kt
// Kotlin / Morphe Patcher (JVM 11, Android API 26) / Locket Widget Unlock Catch Up swipe deck patch

package io.github.ryuuseiakira.locket.patches.locket.history

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.patch.booleanOption
import app.morphe.patcher.patch.patch
import app.morphe.patches.all.misc.fix.spoofsignature.spoofSignaturePatch
import com.android.tools.smali.dexlib2.AccessFlags
import io.github.ryuuseiakira.locket.patches.locket.settings.locketSettingsMenuPatch
import io.github.ryuuseiakira.locket.patches.shared.Constants.CATEGORY_FEED_PRIVACY
import io.github.ryuuseiakira.locket.patches.shared.Constants.COMPATIBILITY_LOCKET
import io.github.ryuuseiakira.locket.patches.shared.PatchFeatureId
import io.github.ryuuseiakira.locket.patches.shared.PatchOptionId
import io.github.ryuuseiakira.locket.patches.shared.applyPatchDefaultInMainApplication
import io.github.ryuuseiakira.locket.patches.shared.guardBooleanReturnEarly
import io.github.ryuuseiakira.locket.patches.shared.hermes.HbcOpcodes
import io.github.ryuuseiakira.locket.patches.shared.hermes.HermesMutation
import io.github.ryuuseiakira.locket.patches.shared.markFeatureAppliedInMainApplication
import io.github.ryuuseiakira.locket.patches.shared.queueBundleMutations

/**
 * Native Firebase Remote Config helper (`Lcom/locket/Locket/G;->b()Z` in 1.247.1) that reads
 * `"android_catch_up_enabled"` for the home-screen widget PendingIntent builder (`Lyf/l;->a`),
 * widget updater (`d0;->A`), and `MainActivity` intent handler.
 */
private val nativeCatchUpEnabledFingerprint = Fingerprint(
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.STATIC),
    returnType = "Z",
    parameters = emptyList(),
    strings = listOf("android_catch_up_enabled"),
)

/**
 * Attachment: native `android_catch_up_enabled` DEX gate (`G;->b()Z`), JS `androidCatchUpEnabled` /
 * `androidCatchUpSkeletonDismissEnabled`, `AccountManagementSheet` (`Catch-Up Preview` row),
 * `requestCatchUpDebugPreview` (`isBeta` guard), and optionally `isCatchUpAlwaysOpenDebugActive`.
 * Mechanism: Enables the native widget `locket://widget?type=catchup` launch URI, enables the JS
 * Catch Up swipe deck & skeleton dismiss, exposes the `"Catch-Up Preview"` row in Settings on
 * release builds, and lets it launch without `isBeta`.
 * Constraint: Toggleable via `Locket Patches` Settings (Restart, default OFF).
 */
@Suppress("unused")
val unlockCatchUpPatch = patch(
    name = "Unlock Catch Up deck",
    description = "Enables Locket's hidden swipeable Catch Up card stack on widget taps and exposes the Catch-Up Preview row in Settings. [Toggle in Settings: Restart, default OFF]",
    default = true,
) {
    compatibleWith(COMPATIBILITY_LOCKET)
    category(CATEGORY_FEED_PRIVACY)

    dependsOn(spoofSignaturePatch, locketSettingsMenuPatch)

    val alwaysOpenFromWidget by booleanOption(
        key = "alwaysOpenFromWidget",
        default = false,
        title = "Always open Catch Up on widget tap",
        description = "Opens the Catch Up swipe deck on every home-screen widget tap, even when there are no new unread friend moments.",
        required = false,
    )

    execute {
        markFeatureAppliedInMainApplication(PatchFeatureId.UNLOCK_CATCH_UP)

        val alwaysOpen = alwaysOpenFromWidget ?: false
        applyPatchDefaultInMainApplication(PatchOptionId.CATCH_UP_ALWAYS_OPEN, alwaysOpen.toString())

        // Hook native widget/MainActivity Remote Config gate so widget taps attach locket://widget?type=catchup.
        nativeCatchUpEnabledFingerprint.method.guardBooleanReturnEarly(
            PatchFeatureId.UNLOCK_CATCH_UP,
            true,
        )

        queueBundleMutations(
            "Unlock Catch Up deck",
            HermesMutation.GuardWithRNFBConfig(
                functionName = "androidCatchUpEnabled",
                configKey = "android_catch_up_enabled",
                stubReturnOpcode = HbcOpcodes.OP_LOAD_CONST_TRUE,
            ),
            HermesMutation.GuardWithRNFBConfig(
                functionName = "androidCatchUpSkeletonDismissEnabled",
                configKey = "android_catch_up_enabled",
                stubReturnOpcode = HbcOpcodes.OP_LOAD_CONST_TRUE,
            ),
            HermesMutation.UnlockCatchUpPreview(
                configKey = "android_catch_up_enabled",
            ),
            HermesMutation.GuardWithRNFBConfig(
                functionName = "isCatchUpAlwaysOpenDebugActive",
                configKey = "android_catch_up_debug_always_open",
                stubReturnOpcode = HbcOpcodes.OP_LOAD_CONST_TRUE,
            ),
        )
    }
}
