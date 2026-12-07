// patches/src/main/kotlin/app/zaxor/patches/soundcloud/playback/OutputDeviceAudioProfilePatch.kt
// Kotlin / Morphe Patcher 2.7 (JVM 11, Android API 26) / Automatic per-output-device EQ profile switching (Bluetooth/Wired/Speaker)

package app.zaxor.patches.soundcloud.playback

import app.morphe.patcher.patch.patch
import app.zaxor.patches.soundcloud.settings.soundCloudSettingsMenuPatch
import app.zaxor.patches.soundcloud.shared.SoundCloudConstants.CATEGORY_PLAYBACK
import app.zaxor.patches.soundcloud.shared.SoundCloudConstants.COMPATIBILITY_SOUNDCLOUD
import app.zaxor.patches.soundcloud.shared.SoundCloudFeatureId
import app.zaxor.patches.soundcloud.shared.ensureSoundCloudLifecycleHooked
import app.zaxor.patches.soundcloud.shared.markSoundCloudFeatureApplied

@Suppress("unused")
val outputDeviceAudioProfilePatch = patch(
    name = "Auto-switch EQ per audio output",
    description = "Detects Bluetooth, Wired/USB-C DAC, and Phone Speaker route changes via Android AudioDeviceCallback and automatically applies your preferred 10-band EQ preset per output.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_SOUNDCLOUD)
    category(CATEGORY_PLAYBACK)
    dependsOn(soundCloudSettingsMenuPatch, softwareEqualizerPatch)

    execute {
        markSoundCloudFeatureApplied(SoundCloudFeatureId.OUTPUT_DEVICE_AUDIO_PROFILE)
        ensureSoundCloudLifecycleHooked()
    }
}
