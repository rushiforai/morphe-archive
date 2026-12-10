// patches/src/main/kotlin/io/github/ryuuseiakira/locket/patches/locket/camera/VideoPlaybackControlPatch.kt
// Kotlin / Morphe Patcher (JVM 11, Android API 26) / Locket Widget Video autoplay & data saver patch

package io.github.ryuuseiakira.locket.patches.locket.camera

import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.booleanOption
import app.morphe.patcher.patch.patch
import app.morphe.patcher.patch.stringOption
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

internal val VALID_VIDEO_AUTOPLAY_MODES = setOf("always", "wifi_only", "off")

/**
 * Attachment:
 * - HBC (`HistoryCell` `fn#51707`, `VideoMoment` `fn#33298`, `onLoad` `fn#33308`, `_cacheVideoAsync`
 *   `fn#33304`, touch handlers `fn#33297`, `fn#33312` & speaker mute handler `fn#33307`,
 *   `RewindVideoCard` `fn#49638`, `useCatchUpPrefetch` `fn#50729`, and `MainNavigator`
 *   `CommandChannel` `fn#36102` inside `assets/index.android.bundle`, HBC v96).
 * - Extension (`LocketNetworkMonitor` + `LocketPatchesRuntime`): publishes initial metered network
 *   state on `RNFBConfigModule["cellular"]` and pushes live connectivity transitions via `CommandChannel`.
 * Mechanism: Fixes `HistoryCell` video audio bleed onto adjacent image moments (and Camera/Chat)
 * by gating `shouldVideoPlay` strictly on `index === currentMomentIndex && currentScreen === 'history'`;
 * inspects `react-native-video`'s `onLoad` `audioTracks` payload so silent videos hide the bottom-right
 * speaker mute icon; gates imperative `VideoMoment` playback and `.mp4` `cacheVideoAsync` downloads (plus
 * Catch Up video prefetching) when autoplay is `"off"` or `"wifi_only"` on a metered network; unmutes
 * full-screen video playback by default on History, Catch-Up, Lightbox, and Rewind while keeping
 * 3-column grid thumbnails (`size < 200 dp`) silent and chat video replies (`ReplyMomentMessage`) muted
 * by default; overlays a `collapsable={false}` transparent touch-catcher `<View>` above `<Video>` (so
 * Fabric `TouchTargetHelper` never descends into `PlayerView`'s `R.id.exo_content_frame`) for tap-to-play/pause;
 * renders the bottom-right speaker mute badge (`right: 16, bottom: 16`) as a sibling `<TouchableOpacity>`
 * (`onPress={fn#33307}`, `hitSlop=16`) with translucent dark styling (`rgba(0, 0, 0, 0.25)` + `rgba(255, 255, 255, 0.2)`
 * border) that toggles `mutedState` independently; and renders a matched frosted bottom-left play indicator badge
 * (`left: 16, bottom: 16`) whenever a video is paused.
 * Constraint: Reads `RNFBConfigModule` (`videoPlaybackEnabled`, `autoPlay`, `VOLUME_MUTED`, `cellular`)
 * on mount (`Restart` to apply setting changes); live Wi-Fi/cellular switches update `globalThis.cellular`.
 */
@Suppress("unused")
val videoPlaybackControlPatch = patch(
    name = "Video autoplay & data saver",
    description = "Unmutes full-screen video playback by default on History, Catch-Up, Lightbox, and Rewind with a bottom-right frosted mute toggle (right: 16, bottom: 16, auto-hidden on silent videos without audio tracks, while keeping 3-column grid thumbnails silent and chat video replies muted by default), stops History video audio from bleeding onto adjacent image moments or Camera/Chat, controls autoplay (Always, Wi-Fi / unmetered only, or Tap to play), gates cellular video prefetching until tapped, adds tap-to-play/pause toggling, and shows a bottom-left frosted paused play indicator badge (left: 16, bottom: 16) with matched translucent dark styling (rgba(0, 0, 0, 0.25) and rgba(255, 255, 255, 0.2) border). [Toggle in Settings: Restart]",
    default = true,
) {
    compatibleWith(COMPATIBILITY_LOCKET)
    category(CATEGORY_CAMERA_MEDIA)

    dependsOn(spoofSignaturePatch, locketSettingsMenuPatch)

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
        description = "Mute full-screen video moments initially until you tap the bottom-right mute icon (OFF = play with sound; chat video replies always start muted).",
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
            HermesMutation.VideoPlaybackControl(
                configKey = "videoPlaybackEnabled",
                autoplayModeValueKey = "autoPlay",
                startMutedValueKey = "VOLUME_MUTED",
                cellularValueKey = "cellular",
            ),
        )
    }
}
