// patches/src/main/kotlin/app/zaxor/patches/capcut/audio/CapCutAudioPlaybackPatches.kt
// Kotlin / Morphe Patcher 2.7 (JVM 11, Android API 26) / 5 Original Audio, Playback & Monitoring Patches

package app.zaxor.patches.capcut.audio

import app.morphe.patcher.patch.patch
import app.zaxor.patches.capcut.settings.capcutSettingsMenuPatch
import app.zaxor.patches.capcut.shared.CapCutConstants.CATEGORY_AUDIO
import app.zaxor.patches.capcut.shared.CapCutConstants.COMPATIBILITY_CAPCUT
import app.zaxor.patches.capcut.shared.CapCutConstants.EXTENSION_FILE
import app.zaxor.patches.capcut.shared.CapCutFeatureId
import app.zaxor.patches.capcut.shared.markCapCutFeatureApplied

@Suppress("unused")
val capcutHeadphoneDisconnectAutoPausePatch = patch(
    name = "Headphone disconnect auto-pause",
    description = "Listens to ACTION_AUDIO_BECOMING_NOISY (API 33+ RECEIVER_NOT_EXPORTED) and pauses playback immediately if headphones unplug.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_CAPCUT)
    category(CATEGORY_AUDIO)
    dependsOn(capcutSettingsMenuPatch)
    extendWith(EXTENSION_FILE)
    execute { markCapCutFeatureApplied(CapCutFeatureId.HEADPHONE_DISCONNECT_AUTOPAUSE) }
}

@Suppress("unused")
val capcutEarHealthVolumeGuardPatch = patch(
    name = "Studio ear-health volume safety guard",
    description = "Clamps headphone STREAM_MUSIC volume to a safe studio threshold (configurable 40-95%, default 75%) when entering Editor/Preview.",
    default = false,
) {
    compatibleWith(COMPATIBILITY_CAPCUT)
    category(CATEGORY_AUDIO)
    dependsOn(capcutSettingsMenuPatch)
    extendWith(EXTENSION_FILE)
    execute { markCapCutFeatureApplied(CapCutFeatureId.EAR_HEALTH_VOLUME_GUARD) }
}

@Suppress("unused")
val capcutPreviewLoudnessMonitorPatch = patch(
    name = "Audio preview loudness monitor",
    description = "Applies session-local Android LoudnessEnhancer (0 to +900 mB) for monitoring quiet speech without modifying exported audio gain.",
    default = false,
) {
    compatibleWith(COMPATIBILITY_CAPCUT)
    category(CATEGORY_AUDIO)
    dependsOn(capcutSettingsMenuPatch)
    extendWith(EXTENSION_FILE)
    execute { markCapCutFeatureApplied(CapCutFeatureId.PREVIEW_LOUDNESS_MONITOR) }
}

@Suppress("unused")
val capcutBluetoothA2dpLatencyBadgePatch = patch(
    name = "Bluetooth A2DP latency awareness badge",
    description = "Detects active Bluetooth A2DP headphones when entering Editor and alerts about ~100-250ms audio sync latency.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_CAPCUT)
    category(CATEGORY_AUDIO)
    dependsOn(capcutSettingsMenuPatch)
    extendWith(EXTENSION_FILE)
    execute { markCapCutFeatureApplied(CapCutFeatureId.BLUETOOTH_A2DP_LATENCY_BADGE) }
}

@Suppress("unused")
val capcutBackgroundPreviewAutoPausePatch = patch(
    name = "Auto-pause preview on app background",
    description = "Dispatches clean media pause and releases loudness boost when switching away from CapCut.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_CAPCUT)
    category(CATEGORY_AUDIO)
    dependsOn(capcutSettingsMenuPatch)
    extendWith(EXTENSION_FILE)
    execute { markCapCutFeatureApplied(CapCutFeatureId.BACKGROUND_PREVIEW_AUTOPAUSE) }
}
