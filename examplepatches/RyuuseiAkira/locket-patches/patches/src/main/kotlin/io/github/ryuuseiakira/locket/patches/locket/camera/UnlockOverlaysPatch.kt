// patches/src/main/kotlin/io/github/ryuuseiakira/locket/patches/locket/camera/UnlockOverlaysPatch.kt
// Kotlin / Morphe Patcher (JVM 11, Android API 26) / Locket Widget Unlock all caption overlays patch

package io.github.ryuuseiakira.locket.patches.locket.camera

import app.morphe.patcher.patch.patch
import app.morphe.patches.all.misc.fix.spoofsignature.spoofSignaturePatch
import io.github.ryuuseiakira.locket.patches.locket.settings.locketSettingsMenuPatch
import io.github.ryuuseiakira.locket.patches.shared.Constants.CATEGORY_CAMERA_MEDIA
import io.github.ryuuseiakira.locket.patches.shared.Constants.COMPATIBILITY_LOCKET
import io.github.ryuuseiakira.locket.patches.shared.PatchFeatureId
import io.github.ryuuseiakira.locket.patches.shared.hermes.HbcOpcodes
import io.github.ryuuseiakira.locket.patches.shared.hermes.HermesMutation
import io.github.ryuuseiakira.locket.patches.shared.markFeatureAppliedInMainApplication
import io.github.ryuuseiakira.locket.patches.shared.queueBundleMutations

/**
 * Attachment: `androidMusicCaptionSendEnabled` and `isItemEnabled` inside `useOverlays`.
 * Mechanism: Enables Music caption sending and bypasses Remote Config allowlists and time-window
 * (`startDate`/`endDate`/`dailyStartHour`) gates while keeping client-side local component checks.
 * Constraint: Toggleable via `Locket Patches` Settings (Restart).
 */
@Suppress("unused")
val unlockOverlaysPatch = patch(
    name = "Unlock all caption overlays",
    description = "Unlocks Music, Weather, Location, Review, Streak, and all time-locked decorative camera overlays 24/7. [Toggle in Settings: Restart]",
    default = true,
) {
    compatibleWith(COMPATIBILITY_LOCKET)
    category(CATEGORY_CAMERA_MEDIA)

    dependsOn(spoofSignaturePatch, locketSettingsMenuPatch)

    execute {
        markFeatureAppliedInMainApplication(PatchFeatureId.UNLOCK_OVERLAYS)

        queueBundleMutations(
            "Unlock all caption overlays",
            HermesMutation.GuardWithRNFBConfig(
                functionName = "androidMusicCaptionSendEnabled",
                configKey = "android_overlay_items_enabled",
                stubReturnOpcode = HbcOpcodes.OP_LOAD_CONST_TRUE,
            ),
            HermesMutation.UnlockAllCaptionOverlays(
                configKey = "android_overlay_items_enabled",
            ),
        )
    }
}
