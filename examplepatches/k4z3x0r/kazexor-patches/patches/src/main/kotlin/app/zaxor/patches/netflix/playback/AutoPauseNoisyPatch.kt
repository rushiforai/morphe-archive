// patches/src/main/kotlin/app/zaxor/patches/netflix/playback/AutoPauseNoisyPatch.kt
// Kotlin / Morphe Patcher 2.7 (JVM 11, Android API 26) / Auto-pause playback on headphone/BT disconnect

package app.zaxor.patches.netflix.playback

import app.morphe.patcher.patch.patch
import app.zaxor.patches.netflix.settings.netflixSettingsMenuPatch
import app.zaxor.patches.netflix.shared.NetflixConstants.CATEGORY_PLAYBACK
import app.zaxor.patches.netflix.shared.NetflixConstants.COMPATIBILITY_NETFLIX
import app.zaxor.patches.netflix.shared.NetflixConstants.EXTENSION_FILE
import app.zaxor.patches.netflix.shared.NetflixFeatureId
import app.zaxor.patches.netflix.shared.markNetflixFeatureApplied

@Suppress("unused")
val autoPauseNoisyPatch = patch(
    name = "Auto-pause on headphone disconnect",
    description = "Automatically pauses active playback whenever wired headphones are unplugged or Bluetooth audio disconnects (ACTION_AUDIO_BECOMING_NOISY). [Toggle in Settings: Live]",
    default = true,
) {
    category(CATEGORY_PLAYBACK)
    compatibleWith(COMPATIBILITY_NETFLIX)
    dependsOn(netflixSettingsMenuPatch)
    extendWith(EXTENSION_FILE)

    execute {
        markNetflixFeatureApplied(NetflixFeatureId.AUTO_PAUSE_NOISY)
    }
}
