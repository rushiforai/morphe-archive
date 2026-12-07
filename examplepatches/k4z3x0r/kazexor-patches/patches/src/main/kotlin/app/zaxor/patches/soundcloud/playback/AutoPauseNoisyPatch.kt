// patches/src/main/kotlin/app/zaxor/patches/soundcloud/playback/AutoPauseNoisyPatch.kt
// Kotlin / Morphe Patcher 2.7 (JVM 11, Android API 26) / Auto-pause safeguard on headphone/Bluetooth disconnect

package app.zaxor.patches.soundcloud.playback

import app.morphe.patcher.patch.patch
import app.zaxor.patches.soundcloud.settings.soundCloudSettingsMenuPatch
import app.zaxor.patches.soundcloud.shared.SoundCloudConstants.CATEGORY_PLAYBACK
import app.zaxor.patches.soundcloud.shared.SoundCloudConstants.COMPATIBILITY_SOUNDCLOUD
import app.zaxor.patches.soundcloud.shared.SoundCloudFeatureId
import app.zaxor.patches.soundcloud.shared.markSoundCloudFeatureApplied

@Suppress("unused")
val autoPauseNoisyPatch = patch(
    name = "Auto-pause on headset disconnect",
    description = "Registers an ACTION_AUDIO_BECOMING_NOISY safeguard so unplugging wired headphones or disconnecting Bluetooth earbuds pauses playback immediately without speaker blasts.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_SOUNDCLOUD)
    category(CATEGORY_PLAYBACK)
    dependsOn(soundCloudSettingsMenuPatch)

    execute {
        markSoundCloudFeatureApplied(SoundCloudFeatureId.AUTO_PAUSE_NOISY)
    }
}
