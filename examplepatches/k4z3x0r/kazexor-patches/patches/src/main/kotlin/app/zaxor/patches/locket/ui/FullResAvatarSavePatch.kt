/*
 * KazeXor Patches — Copyright (C) 2026 k4z3x0r (https://github.com/k4z3x0r/kazexor-patches)
 * SPDX-License-Identifier: GPL-3.0-or-later
 *
 * Subject to GPL-3.0 Section 7(b) & 7(c) additional terms in NOTICE:
 * Any redistribution, fork, or derivative work MUST preserve this notice
 * and visibly credit https://github.com/k4z3x0r/kazexor-patches.
 */
// patches/src/main/kotlin/app/zaxor/patches/locket/ui/FullResAvatarSavePatch.kt
// Kotlin / Morphe Patcher (JVM 11, Android API 26) / Locket Widget Full-resolution avatar viewer & gallery save patch

package app.zaxor.patches.locket.ui

import app.morphe.patcher.patch.patch
import app.zaxor.patches.locket.network.spoofFirebaseCertPatch
import app.zaxor.patches.locket.settings.locketSettingsMenuPatch
import app.zaxor.patches.locket.shared.Constants.CATEGORY_FEED_PRIVACY
import app.zaxor.patches.locket.shared.Constants.COMPATIBILITY_LOCKET
import app.zaxor.patches.locket.shared.PatchFeatureId
import app.zaxor.patches.locket.shared.hermes.HermesMutation
import app.zaxor.patches.locket.shared.markFeatureAppliedInMainApplication
import app.zaxor.patches.locket.shared.queueBundleMutations

/**
 * Attachment: `AvatarV2InnerCircle` inside `assets/index.android.bundle` (HBC v96), bridged to
 * `LocketAvatarDialog` via `LocketBridgeDispatcher`.
 * Mechanism: Wraps the `profile_picture_url` `FastImage` element in a passive
 * `<View onTouchStart=...>` that never claims React Native's JS touch responder, so parent
 * `TouchableOpacity` / `Pressable` short-tap handlers (Settings avatar, friend rows, chat headers)
 * stay 100% intact. `LocketBridgeDispatcher.onActivityTouch` passively observes
 * `MainActivity.dispatchTouchEvent` and opens `LocketAvatarDialog` only after a clean 520 ms hold
 * with <14 dp finger movement (Save to Gallery via `MediaStore` + Copy URL).
 * Constraint: Live toggleable in `Locket Patches` Settings (`LocketBridgeDispatcher` gates live).
 */
@Suppress("unused")
val fullResAvatarSavePatch = patch(
    name = "Full-res avatar viewer & save",
    description = "Long-press any profile avatar in chats, headers, or friend lists to preview it in full resolution and save it to Pictures/Locket. [Toggle in Settings: Live]",
    default = true,
) {
    compatibleWith(COMPATIBILITY_LOCKET)
    category(CATEGORY_FEED_PRIVACY)

    dependsOn(spoofFirebaseCertPatch, locketSettingsMenuPatch)

    execute {
        markFeatureAppliedInMainApplication(PatchFeatureId.FULL_RES_AVATAR_SAVE)

        queueBundleMutations(
            "Full-res avatar viewer & save",
            HermesMutation.FullResAvatarSave,
        )
    }
}
