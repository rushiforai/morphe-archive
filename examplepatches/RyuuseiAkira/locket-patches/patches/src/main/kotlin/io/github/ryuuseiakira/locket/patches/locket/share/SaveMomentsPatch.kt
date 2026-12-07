// patches/src/main/kotlin/io/github/ryuuseiakira/locket/patches/locket/share/SaveMomentsPatch.kt
// Kotlin / Morphe Patcher (JVM 11, Android API 26) / Locket Widget Save & share any moment patch

package io.github.ryuuseiakira.locket.patches.locket.share

import app.morphe.patcher.patch.patch
import app.morphe.patches.all.misc.fix.spoofsignature.spoofSignaturePatch
import io.github.ryuuseiakira.locket.patches.locket.settings.locketSettingsMenuPatch
import io.github.ryuuseiakira.locket.patches.shared.Constants.CATEGORY_CAMERA_MEDIA
import io.github.ryuuseiakira.locket.patches.shared.Constants.COMPATIBILITY_LOCKET
import io.github.ryuuseiakira.locket.patches.shared.PatchFeatureId
import io.github.ryuuseiakira.locket.patches.shared.hermes.HermesMutation
import io.github.ryuuseiakira.locket.patches.shared.markFeatureAppliedInMainApplication
import io.github.ryuuseiakira.locket.patches.shared.queueBundleMutations

/**
 * Attachment: `useCurrentHistoryMoment`, Rewind video config mapper, and `useShareMoment`.
 * Mechanism: Unlocks Save & Share on friends' or celebrity moments even when sharing is restricted
 * (`canShare = true`), upgrades video Moment shares to export clean `.mp4` files instead of
 * watermarked thumbnail photos, and disables Monthly Rewind TikTok watermarks (`tikTokWatermark = false`).
 * Constraint: Toggleable via `Locket Patches` Settings (Restart).
 */
@Suppress("unused")
val saveMomentsPatch = patch(
    name = "Save & share any moment",
    description = "Unlocks Save & Share on friends' or celebrity moments even when sharing is restricted, exports video Moments as clean MP4 files instead of watermarked photos, and removes TikTok watermarks from Monthly Rewind exports. [Toggle in Settings: Restart]",
    default = true,
) {
    compatibleWith(COMPATIBILITY_LOCKET)
    category(CATEGORY_CAMERA_MEDIA)

    dependsOn(spoofSignaturePatch, locketSettingsMenuPatch)

    execute {
        markFeatureAppliedInMainApplication(PatchFeatureId.SAVE_MOMENTS)

        queueBundleMutations(
            "Save & share any moment",
            HermesMutation.UnlockMomentSavingAndSharing(
                configKey = "android_history_share_config",
            ),
        )
    }
}
