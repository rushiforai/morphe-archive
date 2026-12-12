/*
 * KazeXor Patches — Copyright (C) 2026 k4z3x0r (https://github.com/k4z3x0r/kazexor-patches)
 * SPDX-License-Identifier: GPL-3.0-or-later
 *
 * Subject to GPL-3.0 Section 7(b) & 7(c) additional terms in NOTICE:
 * Any redistribution, fork, or derivative work MUST preserve this notice
 * and visibly credit https://github.com/k4z3x0r/kazexor-patches.
 */
// patches/src/main/kotlin/app/zaxor/patches/locket/share/AutoSaveVipMomentsPatch.kt
// Kotlin / Morphe Patcher (JVM 11, Android API 26) / Automatic incoming Moment archiver for starred VIP friends

package app.zaxor.patches.locket.share

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.booleanOption
import app.morphe.patcher.patch.mutableClassDefBy
import app.morphe.patcher.patch.patch
import app.zaxor.patches.locket.network.spoofFirebaseCertPatch
import app.zaxor.patches.locket.privacy.localFriendMutePatch
import app.zaxor.patches.locket.settings.locketSettingsMenuPatch
import app.zaxor.patches.locket.shared.Constants.CATEGORY_CAMERA_MEDIA
import app.zaxor.patches.locket.shared.Constants.COMPATIBILITY_LOCKET
import app.zaxor.patches.locket.shared.PatchFeatureId
import app.zaxor.patches.locket.shared.PatchOptionId
import app.zaxor.patches.locket.shared.applyPatchDefaultInMainApplication
import app.zaxor.patches.locket.shared.markFeatureAppliedInMainApplication

/**
 * Attachment: Reuses `bulkSaveMomentsPatch` moment-index stream (`LocketBulkSaveManager.onMomentsChunkFromJs`)
 * and `localFriendMutePatch` friend directory (`LocketFriendMuteStore`).
 * Mechanism: Whenever new Moments from user-selected VIP friend UIDs are indexed, `LocketVipStore`
 * automatically archives full-resolution photos & videos to `DCIM/Locket/VIP` (deduplicated via
 * a persistent ledger so each moment is downloaded once).
 */
internal val autoSaveVipMomentsPatch = patch {
    compatibleWith(COMPATIBILITY_LOCKET)
    category(CATEGORY_CAMERA_MEDIA)

    dependsOn(
        spoofFirebaseCertPatch,
        locketSettingsMenuPatch,
        bulkSaveMomentsPatch,
        localFriendMutePatch,
    )

    val vipSubfolder by booleanOption(
        key = "vipSubfolder",
        default = true,
        title = "Save into DCIM/Locket/VIP subfolder",
        description = "Keeps VIP friends' auto-saved moments in a dedicated VIP album folder.",
        required = false,
    )

    execute {
        markFeatureAppliedInMainApplication(PatchFeatureId.AUTO_SAVE_VIP_MOMENTS)
        applyPatchDefaultInMainApplication(
            PatchOptionId.VIP_AUTO_SAVE_SUBFOLDER,
            (vipSubfolder ?: true).toString(),
        )

        // Native 2.2.3+ WidgetPushService incoming push image auto-saver.
        Fingerprint(
            definingClass = "Lcom/locket/data/firebase/WidgetPushService;",
            parameters = listOf("Ljava/util/Map;"),
            returnType = "V",
        ).methodOrNull?.let { pushMethod ->
            mutableClassDefBy(pushMethod.definingClass).methods
                .firstOrNull { it.name == pushMethod.name && it.parameterTypes == pushMethod.parameterTypes }
                ?.addInstructions(
                    0,
                    "invoke-static {p1}, Lapp/zaxor/extension/locket/LocketNetworkBypass;->onIncomingWidgetPush(Ljava/util/Map;)V",
                )
        }
    }
}
