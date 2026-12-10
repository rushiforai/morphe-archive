/*
 * KazeXor Patches — Copyright (C) 2026 k4z3x0r (https://github.com/k4z3x0r/kazexor-patches)
 * SPDX-License-Identifier: GPL-3.0-or-later
 *
 * Subject to GPL-3.0 Section 7(b) & 7(c) additional terms in NOTICE:
 * Any redistribution, fork, or derivative work MUST preserve this notice
 * and visibly credit https://github.com/k4z3x0r/kazexor-patches.
 */
// patches/src/main/kotlin/app/zaxor/patches/locket/camera/VideoPlaybackControlPatch.kt
// Kotlin / Morphe Patcher (JVM 11, Android API 26) / Locket Widget Video autoplay & data saver patch

package app.zaxor.patches.locket.camera

import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.booleanOption
import app.morphe.patcher.patch.patch
import app.morphe.patcher.patch.stringOption
import app.zaxor.patches.locket.network.spoofFirebaseCertPatch
import app.zaxor.patches.locket.settings.locketSettingsMenuPatch
import app.zaxor.patches.locket.shared.Constants.CATEGORY_CAMERA_MEDIA
import app.zaxor.patches.locket.shared.Constants.COMPATIBILITY_LOCKET
import app.zaxor.patches.locket.shared.PatchFeatureId
import app.zaxor.patches.locket.shared.PatchOptionId
import app.zaxor.patches.locket.shared.applyPatchDefaultInMainApplication
import app.zaxor.patches.locket.shared.hermes.HermesMutation
import app.zaxor.patches.locket.shared.markFeatureAppliedInMainApplication
import app.zaxor.patches.locket.shared.queueBundleMutations

internal val VALID_VIDEO_AUTOPLAY_MODES = setOf("always", "wifi_only", "off")

/**
 * Attachment:
 * - HBC (`VideoMoment` `fn#33298`, `_cacheVideoAsync` `fn#33304`, touch handlers `fn#33297` & `fn#33312`,
 *   `useCatchUpPrefetch` `fn#50729`, and `MainNavigator` `CommandChannel` `fn#36102` inside
 *   `assets/index.android.bundle`, HBC v96).
 * - Extension (`LocketNetworkMonitor` + `LocketPatchesRuntime`): publishes initial metered network
 *   state on `RNFBConfigModule["cellular"]` and pushes live connectivity transitions via `CommandChannel`.
 * Mechanism: Gates both imperative `VideoMoment` playback and `.mp4` `cacheVideoAsync` downloads
 * (plus Catch Up video prefetching) when autoplay is `"off"` or `"wifi_only"` on a metered network,
 * wires `<Video muted={...}>`, and attaches passive slop-checked tap-to-play / tap-to-unmute handlers
 * on full-screen video cards without stealing swipes or grid cell taps.
 * Constraint: Reads `RNFBConfigModule` (`videoPlaybackEnabled`, `autoPlay`, `VOLUME_MUTED`, `cellular`)
 * on mount (`Restart` to apply setting changes); live Wi-Fi/cellular switches update `globalThis.cellular`.
 */
@Suppress("unused")
val videoPlaybackControlPatch = patch(
    name = "Video autoplay & data saver",
    description = "Controls video moment autoplay (Always, Wi-Fi / unmetered only, or Tap to play), gates cellular video prefetching until tapped, and optionally starts videos muted with tap-to-unmute. [Toggle in Settings: Restart]",
    default = true,
) {
    compatibleWith(COMPATIBILITY_LOCKET)
    category(CATEGORY_CAMERA_MEDIA)

    dependsOn(spoofFirebaseCertPatch, locketSettingsMenuPatch)

    val autoplayMode by stringOption(
        key = "autoplayMode",
        default = "always",
        values = mapOf(
            "Always autoplay (Stock)" to "always",
            "Wi-Fi / unmetered only" to "wifi_only",
            "Tap to play (Off)" to "off",
        ),
        title = "Video autoplay",
        description = "When video moments download and play automatically.",
        required = true,
    ) { value -> value in VALID_VIDEO_AUTOPLAY_MODES }

    val startMuted by booleanOption(
        key = "startMuted",
        default = false,
        title = "Start videos muted",
        description = "Mute video moments initially until you tap the video to toggle audio.",
        required = false,
    )

    execute {
        val resolvedMode = autoplayMode ?: "always"
        if (resolvedMode !in VALID_VIDEO_AUTOPLAY_MODES) {
            throw PatchException(
                "autoplayMode must be one of $VALID_VIDEO_AUTOPLAY_MODES (got '$resolvedMode').",
            )
        }
        val resolvedMuted = startMuted ?: false

        markFeatureAppliedInMainApplication(PatchFeatureId.VIDEO_PLAYBACK_CONTROL)
        applyPatchDefaultInMainApplication(PatchOptionId.VIDEO_AUTOPLAY_MODE, resolvedMode)
        applyPatchDefaultInMainApplication(PatchOptionId.VIDEO_START_MUTED, resolvedMuted.toString())

        queueBundleMutations(
            "Video autoplay & data saver",
            HermesMutation.CommandChannel,
            HermesMutation.VideoPlaybackControl(
                configKey = "videoPlaybackEnabled",
                autoplayModeValueKey = "autoPlay",
                startMutedValueKey = "VOLUME_MUTED",
                cellularValueKey = "cellular",
            ),
        )
    }
}
