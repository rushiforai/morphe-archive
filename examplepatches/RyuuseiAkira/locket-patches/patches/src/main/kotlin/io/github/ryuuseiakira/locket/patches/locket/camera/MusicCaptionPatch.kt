// patches/src/main/kotlin/io/github/ryuuseiakira/locket/patches/locket/camera/MusicCaptionPatch.kt
// Kotlin / Morphe Patcher (JVM 11, Android API 26) / Restore Now Playing Music caption card on Android
//
// Upstream concept & attribution (GPL-3.0):
// - toidicakhia/morphe-app-patches (commit 79ee42de: Music caption android_music_caption_send_enabled unlock)

package io.github.ryuuseiakira.locket.patches.locket.camera

import app.morphe.patcher.patch.patch
import app.morphe.patches.all.misc.fix.spoofsignature.spoofSignaturePatch
import io.github.ryuuseiakira.locket.patches.locket.settings.locketSettingsMenuPatch
import io.github.ryuuseiakira.locket.patches.shared.Constants.CATEGORY_CAPTIONS
import io.github.ryuuseiakira.locket.patches.shared.Constants.COMPATIBILITY_LOCKET
import io.github.ryuuseiakira.locket.patches.shared.PatchFeatureId
import io.github.ryuuseiakira.locket.patches.shared.hermes.HbcOpcodes
import io.github.ryuuseiakira.locket.patches.shared.hermes.HermesMutation
import io.github.ryuuseiakira.locket.patches.shared.markFeatureAppliedInMainApplication
import io.github.ryuuseiakira.locket.patches.shared.queueBundleMutations

/**
 * Attachment: `androidMusicCaptionSendEnabled()` inside `assets/index.android.bundle` (HBC v96).
 * Mechanism: Wraps the Remote Config getter (`android_music_caption_send_enabled`) behind
 * `RNFBConfigModule["android_music_caption_send_enabled"]`, returning `true` when enabled so the
 * Now Playing music caption card stays available on Android.
 * Constraint: Restart required after toggling in Locket Patches Settings (default ON).
 */
@Suppress("unused")
val musicCaptionPatch = patch(
    name = "Music caption",
    description = "Brings back the iOS-gated Now Playing music caption card in the Android caption picker. [Toggle in Settings: Restart]",
    default = true,
) {
    compatibleWith(COMPATIBILITY_LOCKET)
    category(CATEGORY_CAPTIONS)

    dependsOn(spoofSignaturePatch, locketSettingsMenuPatch)

    execute {
        markFeatureAppliedInMainApplication(PatchFeatureId.MUSIC_CAPTION)

        queueBundleMutations(
            "Music caption",
            HermesMutation.GuardWithRNFBConfig(
                functionName = "androidMusicCaptionSendEnabled",
                configKey = "android_music_caption_send_enabled",
                stubReturnOpcode = HbcOpcodes.OP_LOAD_CONST_TRUE,
                requiredStrings = listOf("android_music_caption_send_enabled"),
            ),
        )
    }
}
