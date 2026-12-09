// patches/src/main/kotlin/io/github/ryuuseiakira/locket/patches/locket/ui/CopyTextPatch.kt
// Kotlin / Morphe Patcher (JVM 11, Android API 26) / Locket Widget Long-press copy captions & group moment text patch

package io.github.ryuuseiakira.locket.patches.locket.ui

import app.morphe.patcher.patch.patch
import app.morphe.patches.all.misc.fix.spoofsignature.spoofSignaturePatch
import io.github.ryuuseiakira.locket.patches.locket.settings.locketSettingsMenuPatch
import io.github.ryuuseiakira.locket.patches.shared.Constants.CATEGORY_CAPTIONS
import io.github.ryuuseiakira.locket.patches.shared.Constants.COMPATIBILITY_LOCKET
import io.github.ryuuseiakira.locket.patches.shared.PatchFeatureId
import io.github.ryuuseiakira.locket.patches.shared.hermes.HermesMutation
import io.github.ryuuseiakira.locket.patches.shared.markFeatureAppliedInMainApplication
import io.github.ryuuseiakira.locket.patches.shared.queueBundleMutations

/**
 * Attachment: 4 HBC v96 sites inside `assets/index.android.bundle` (`OverlayItem`, `Caption`,
 * `DynamicAnimatedText`, and `getBodyText`), bridged natively via `LocketBridgeDispatcher`.
 * Mechanism:
 * 1. Marks interactive caption pills (`OverlayItem` in Captions picker sheet, `NowPlayingButton`,
 *    and Post-Capture carousel) with pre-existing flag `toBeShowedOnCaptionsSheet: true`, forwarded
 *    by `Caption` into `DynamicAnimatedText` so `<Text>` skips `onLongPress` and short taps on
 *    caption text bubble cleanly to the wrapping `<HapticPressable>`.
 * 2. On sent moment captions (`BasicCaptionOverlayWrapperForSentOverlayItem` in History/Chat),
 *    attaches `onLongPress` via `VolumeKeyModule.addListener.apply.bind(..., ["locket:copy:" + text])`
 *    (gated live by `LocketPatchesSettings.isActive("copy_text")`) and extends `getBodyText` so
 *    Locket's built-in group message Copy action also copies group moment captions.
 * Constraint: Zero new HBC strings, zero overlap with `UnlimitedCaptionsPatch`
 * (`BasicCaptionOverlayWrapperForSentOverlayItem`), and preserves `OverlayItem`/`DynamicAnimatedText`
 * `frameSize` for stack-top `Construct`/`CallBuiltin` safety.
 */
@Suppress("unused")
val copyTextPatch = patch(
    name = "Long-press copy captions",
    description = "Long-press any moment caption to copy it to your clipboard, and enables copying captions on Group Chat moments from the chat menu. [Toggle in Settings: Live]",
    default = true,
) {
    compatibleWith(COMPATIBILITY_LOCKET)
    category(CATEGORY_CAPTIONS)

    dependsOn(spoofSignaturePatch, locketSettingsMenuPatch)

    execute {
        markFeatureAppliedInMainApplication(PatchFeatureId.COPY_TEXT)

        queueBundleMutations(
            "Long-press copy captions",
            HermesMutation.CopyText(configKey = "getBodyText"),
        )
    }
}
