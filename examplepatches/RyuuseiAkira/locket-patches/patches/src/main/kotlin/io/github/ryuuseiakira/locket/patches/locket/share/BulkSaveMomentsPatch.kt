// patches/src/main/kotlin/io/github/ryuuseiakira/locket/patches/locket/share/BulkSaveMomentsPatch.kt
// Kotlin / Morphe Patcher (JVM 11, Android API 26) / Locket Widget Bulk save moments & VIP friends incoming auto-save patch
//
// Upstream inspiration & attribution (GPL-3.0):
// - k4z3x0r/kazexor-patches (LocketVipStore & LocketVipDialog automatic VIP moment archiver concept)

package io.github.ryuuseiakira.locket.patches.locket.share

import app.morphe.patcher.patch.booleanOption
import app.morphe.patcher.patch.patch
import app.morphe.patches.all.misc.fix.spoofsignature.spoofSignaturePatch
import io.github.ryuuseiakira.locket.patches.locket.settings.locketSettingsMenuPatch
import io.github.ryuuseiakira.locket.patches.shared.Constants.CATEGORY_CAMERA_MEDIA
import io.github.ryuuseiakira.locket.patches.shared.Constants.COMPATIBILITY_LOCKET
import io.github.ryuuseiakira.locket.patches.shared.PatchFeatureId
import io.github.ryuuseiakira.locket.patches.shared.PatchOptionId
import io.github.ryuuseiakira.locket.patches.shared.applyPatchDefaultInMainApplication
import io.github.ryuuseiakira.locket.patches.shared.hermes.HermesMutation
import io.github.ryuuseiakira.locket.patches.shared.markFeatureAppliedInMainApplication
import io.github.ryuuseiakira.locket.patches.shared.queueBundleMutations

/**
 * Attachment:
 * - HBC (`HistoryProvider` `fn#38679`, `FriendsProvider` sync `fn#43104`, and `MainNavigator`
 *   `CommandChannel` `fn#36102` inside `assets/index.android.bundle`, HBC v96).
 * - Extension (`LocketBulkSaveManager` + `LocketBulkSaveDialog` + `LocketVipStore` +
 *   `LocketVipDialog`): requests chunked moment metadata over `CommandChannel` (`"moments"` ->
 *   `"locket:moments:"`) and downloads full-resolution photos and `.mp4` videos to `DCIM/Locket`
 *   (or `DCIM/Locket/VIP` for starred VIP friends' incoming moments) with original capture dates
 *   and persistent `canonical_uid` deduplication.
 * Constraint: Dormant until launched from `Locket Patches -> Tools` or VIP auto-save is enabled;
 * gated live via `LocketPatchesSettings.isActive` with paired `cancelCurrentJob()` cleanup on
 * dialog cancel or teardown.
 */
@Suppress("unused")
val bulkSaveMomentsPatch = patch(
    name = "Bulk save moments",
    description = "Batch-downloads loaded History photos and videos in full quality to DCIM/Locket with original capture timestamps, friend/scope filters, duplicate skip tracking, and optional automatic VIP friends incoming archiving to DCIM/Locket/VIP. [Toggle in Settings: Live]",
    default = true,
) {
    compatibleWith(COMPATIBILITY_LOCKET)
    category(CATEGORY_CAMERA_MEDIA)

    dependsOn(spoofSignaturePatch, locketSettingsMenuPatch)

    val vipAutoSave by booleanOption(
        key = "vipAutoSave",
        default = false,
        title = "Auto-save VIP friends' incoming moments",
        description = "Automatically archive incoming photos & videos from starred VIP friends in full resolution with deduplication (star VIP friends in Tools -> Manage VIP auto-save friends).",
        required = false,
    ) { value -> value == null || value == true || value == false }

    val vipSubfolder by booleanOption(
        key = "vipSubfolder",
        default = true,
        title = "Save into DCIM/Locket/VIP subfolder",
        description = "Keeps VIP friends' auto-saved moments in a dedicated VIP album folder.",
        required = false,
    ) { value -> value == null || value == true || value == false }

    execute {
        markFeatureAppliedInMainApplication(PatchFeatureId.BULK_SAVE_MOMENTS)
        applyPatchDefaultInMainApplication(
            PatchOptionId.VIP_AUTO_SAVE_ENABLED,
            (vipAutoSave ?: false).toString(),
        )
        applyPatchDefaultInMainApplication(
            PatchOptionId.VIP_AUTO_SAVE_SUBFOLDER,
            (vipSubfolder ?: true).toString(),
        )

        queueBundleMutations(
            "Bulk save moments",
            HermesMutation.CommandChannel,
            HermesMutation.FriendDirectorySync,
            HermesMutation.BulkSaveMoments,
        )
    }
}
