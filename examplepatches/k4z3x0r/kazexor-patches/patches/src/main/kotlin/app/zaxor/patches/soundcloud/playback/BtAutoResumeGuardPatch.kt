// patches/src/main/kotlin/app/zaxor/patches/soundcloud/playback/BtAutoResumeGuardPatch.kt
// Kotlin / Morphe Patcher 2.7 (JVM 11, Android API 26) / Bluetooth reconnect auto-play suppression guard (Wave V)

package app.zaxor.patches.soundcloud.playback

import app.morphe.patcher.patch.patch
import app.zaxor.patches.soundcloud.settings.soundCloudSettingsMenuPatch
import app.zaxor.patches.soundcloud.shared.SoundCloudConstants.CATEGORY_PLAYBACK
import app.zaxor.patches.soundcloud.shared.SoundCloudConstants.COMPATIBILITY_SOUNDCLOUD
import app.zaxor.patches.soundcloud.shared.SoundCloudFeatureId
import app.zaxor.patches.soundcloud.shared.ensureSoundCloudLifecycleHooked
import app.zaxor.patches.soundcloud.shared.markSoundCloudFeatureApplied

@Suppress("unused")
val btAutoResumeGuardPatch = patch(
    name = "Bluetooth reconnect auto-play suppression guard",
    description = "Monitors Android AudioDeviceCallback for Bluetooth A2DP/BLE reconnects and suppresses unwanted car-stereo or earbud auto-resume blasts when music was paused.",
    default = false,
) {
    compatibleWith(COMPATIBILITY_SOUNDCLOUD)
    category(CATEGORY_PLAYBACK)
    dependsOn(soundCloudSettingsMenuPatch)

    execute {
        markSoundCloudFeatureApplied(SoundCloudFeatureId.SC_BT_AUTO_RESUME_GUARD)
        ensureSoundCloudLifecycleHooked()
    }
}
