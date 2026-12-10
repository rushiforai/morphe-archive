/*
 * KazeXor Patches — Copyright (C) 2026 k4z3x0r (https://github.com/k4z3x0r/kazexor-patches)
 * SPDX-License-Identifier: GPL-3.0-or-later
 *
 * Subject to GPL-3.0 Section 7(b) & 7(c) additional terms in NOTICE:
 * Any redistribution, fork, or derivative work MUST preserve this notice
 * and visibly credit https://github.com/k4z3x0r/kazexor-patches.
 */
// patches/src/main/kotlin/app/zaxor/patches/locket/ui/CopyTextPatch.kt
// Kotlin / Morphe Patcher (JVM 11, Android API 26) / Locket Widget Long-press copy captions & group moment text patch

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
 * Attachment: `BasicCaptionOverlayWrapperForSentOverlayItem` (sent History moment captions ONLY)
 * and `getBodyText` inside `assets/index.android.bundle` (HBC v96), bridged natively via
 * `LocketBridgeDispatcher`.
 * Mechanism: Attaches passive `onTouchStart` / `onTouchEnd` / `onTouchCancel` observers onto the
 * outer sent-caption `<View>` (never attaching `onLongPress` to `DynamicAnimatedText` or camera
 * caption picker pills, so decoration taps remain instant 0ms!) and extends `getBodyText` so
 * Locket's built-in group message Copy action also copies group moment captions.
 * Constraint: Composes cleanly with `UnlimitedCaptionsPatch` on `BasicCaptionOverlayWrapperForSentOverlayItem`.
 */
@Suppress("unused")
val copyTextPatch = patch(
    name = "Long-press copy captions",
    description = "Long-press any moment caption to copy it to your clipboard, and enables copying captions on Group Chat moments from the chat menu. [Toggle in Settings: Live]",
    default = true,
) {
    compatibleWith(COMPATIBILITY_LOCKET)
    category(CATEGORY_FEED_PRIVACY)

    dependsOn(spoofFirebaseCertPatch, locketSettingsMenuPatch)

    execute {
        markFeatureAppliedInMainApplication(PatchFeatureId.COPY_TEXT)

        queueBundleMutations(
            "Long-press copy captions",
            HermesMutation.CopyText(configKey = "getBodyText"),
        )
    }
}
