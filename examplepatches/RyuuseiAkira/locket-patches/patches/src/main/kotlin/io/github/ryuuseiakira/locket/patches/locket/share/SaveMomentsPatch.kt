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
 * Mechanism: Unlocks History Share on celebrity/restricted accounts (`canShare = true`), disables
 * Rewind TikTok watermark (`tikTokWatermark = false`), and upgrades video Memory shares to export
 * raw `.mp4` video without photo watermarking.
 * Constraint: Toggleable via `Locket Patches` Settings (Restart).
 */
@Suppress("unused")
val saveMomentsPatch = patch(
    name = "Save & share any moment",
    description = "Unlocks History sharing on restricted/celebrity accounts, exports raw video Memories as MP4, and removes Rewind watermarks. [Toggle in Settings: Restart]",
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
