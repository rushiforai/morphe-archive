// patches/src/main/kotlin/io/github/ryuuseiakira/locket/patches/locket/share/MomentSaveSharePatch.kt
// Kotlin / Morphe Patcher (JVM 11, Android API 26) / Consolidated Moment saving, sharing & watermarks patch
//
// Upstream inspiration & attribution (GPL-3.0):
// - k4z3x0r/kazexor-patches (LocketVipStore & LocketVipDialog automatic VIP moment archiver concept)

package io.github.ryuuseiakira.locket.patches.locket.share

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.instructions
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.booleanOption
import app.morphe.patcher.patch.mutableClassDefBy
import app.morphe.patcher.patch.patch
import app.morphe.patches.all.misc.fix.spoofsignature.spoofSignaturePatch
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import io.github.ryuuseiakira.locket.patches.locket.settings.locketSettingsMenuPatch
import io.github.ryuuseiakira.locket.patches.shared.Constants.CATEGORY_CAMERA_MEDIA
import io.github.ryuuseiakira.locket.patches.shared.Constants.COMPATIBILITY_LOCKET
import io.github.ryuuseiakira.locket.patches.shared.PatchFeatureId
import io.github.ryuuseiakira.locket.patches.shared.PatchOptionId
import io.github.ryuuseiakira.locket.patches.shared.applyPatchDefaultInMainApplication
import io.github.ryuuseiakira.locket.patches.shared.guardEmptyArrayReturnEarly
import io.github.ryuuseiakira.locket.patches.shared.hermes.HermesMutation
import io.github.ryuuseiakira.locket.patches.shared.markFeatureAppliedInMainApplication
import io.github.ryuuseiakira.locket.patches.shared.queueBundleMutations

private val imageMarkerDrawFingerprint = Fingerprint(
    returnType = "Landroid/graphics/Bitmap;",
    strings = listOf("Watermark bitmap at index "),
    custom = { _, classDef ->
        classDef.type.startsWith("Lcom/jimmydaddy/imagemarker/")
    },
)

/**
 * Consolidated moment saving, sharing, watermark removal, and bulk/VIP archiving patch.
 *
 * Combines:
 * 1. Save & share any moment (`useCurrentHistoryMoment`, Rewind video config mapper, `useShareMoment`):
 *    unlocks Save & Share on friends' or celebrity moments (`canShare = true`), exports video Moments
 *    as clean `.mp4` files instead of watermarked photos, and disables Monthly Rewind TikTok watermarks.
 * 2. Remove share watermarks (DEX `com.jimmydaddy.imagemarker` structural array getter guard):
 *    strips Locket overlay watermarks from shared History and Moment images live while preserving
 *    normal saving and scaling.
 * 3. Bulk save moments & VIP auto-save (`HistoryProvider` `fn#38679`, `FriendsProvider` sync `fn#43104`,
 *    `MainNavigator` `CommandChannel` `fn#36102` + `LocketBulkSaveManager` / `LocketVipStore`):
 *    batch-downloads loaded History photos and `.mp4` videos in full quality to `DCIM/Locket`
 *    (or `DCIM/Locket/VIP`) with original capture dates and `canonical_uid` deduplication.
 */
@Suppress("unused")
val momentSaveSharePatch = patch(
    name = "Moment saving, sharing & watermarks",
    description = "Unlocks Save & Share on friends' or celebrity moments with clean MP4 video exports and no TikTok Rewind watermarks, strips Locket overlay watermarks from shared images, and enables batch History saving plus automatic VIP friends incoming archiving to DCIM/Locket. [Toggle in Settings: Restart for save/share / Live for watermarks & bulk save]",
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
    )

    val vipSubfolder by booleanOption(
        key = "vipSubfolder",
        default = true,
        title = "Save into DCIM/Locket/VIP subfolder",
        description = "Keeps VIP friends' auto-saved moments in a dedicated VIP album folder.",
        required = false,
    )

    execute {
        markFeatureAppliedInMainApplication(PatchFeatureId.SAVE_MOMENTS)
        markFeatureAppliedInMainApplication(PatchFeatureId.REMOVE_WATERMARKS)
        markFeatureAppliedInMainApplication(PatchFeatureId.BULK_SAVE_MOMENTS)

        applyPatchDefaultInMainApplication(
            PatchOptionId.VIP_AUTO_SAVE_ENABLED,
            (vipAutoSave ?: false).toString(),
        )
        applyPatchDefaultInMainApplication(
            PatchOptionId.VIP_AUTO_SAVE_SUBFOLDER,
            (vipSubfolder ?: true).toString(),
        )

        // Strip Locket overlay watermarks from shared images structurally via ImageMarker array getter.
        val composerMethod = imageMarkerDrawFingerprint.originalMethod
        val arrayGetters = composerMethod.instructions
            .mapNotNull { (it as? ReferenceInstruction)?.reference as? MethodReference }
            .filter { ref ->
                ref.name != "<init>" &&
                    ref.parameterTypes.isEmpty() &&
                    ref.returnType.startsWith("[L")
            }
            .distinctBy { "${it.definingClass}->${it.name}${it.returnType}" }

        if (arrayGetters.size != 1) {
            throw PatchException(
                "Expected 1 watermark overlay array getter in ${composerMethod.definingClass}, found ${arrayGetters.size}.",
            )
        }

        val targetRef = arrayGetters[0]
        val targetClass = mutableClassDefBy(targetRef.definingClass)
        val targetMethod = targetClass.methods.firstOrNull { method ->
            method.name == targetRef.name &&
                method.parameterTypes.isEmpty() &&
                method.returnType == targetRef.returnType
        } ?: throw PatchException(
            "Unable to locate mutable watermark getter ${targetRef.definingClass}->${targetRef.name}()${targetRef.returnType}.",
        )

        targetMethod.guardEmptyArrayReturnEarly(PatchFeatureId.REMOVE_WATERMARKS, targetMethod.returnType)

        queueBundleMutations(
            "Moment saving, sharing & watermarks",
            HermesMutation.UnlockMomentSavingAndSharing(
                configKey = "android_history_share_config",
            ),
            HermesMutation.FriendDirectorySync,
            HermesMutation.BulkSaveMoments,
        )
    }
}
