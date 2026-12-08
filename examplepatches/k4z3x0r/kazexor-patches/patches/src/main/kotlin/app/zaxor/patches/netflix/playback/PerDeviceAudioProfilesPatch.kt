// patches/src/main/kotlin/app/zaxor/patches/netflix/playback/PerDeviceAudioProfilesPatch.kt
// Kotlin / Morphe Patcher 2.7 (JVM 11, Android API 26) / Per-device Boost dB & Cinema DSP profile switcher

package app.zaxor.patches.netflix.playback

import app.morphe.patcher.patch.patch
import app.zaxor.patches.netflix.settings.netflixSettingsMenuPatch
import app.zaxor.patches.netflix.shared.NetflixConstants.CATEGORY_PLAYBACK
import app.zaxor.patches.netflix.shared.NetflixConstants.COMPATIBILITY_NETFLIX
import app.zaxor.patches.netflix.shared.NetflixConstants.EXTENSION_FILE
import app.zaxor.patches.netflix.shared.NetflixFeatureId
import app.zaxor.patches.netflix.shared.markNetflixFeatureApplied

@Suppress("unused")
val perDeviceAudioProfilesPatch = patch(
    name = "Per-device audio profiles",
    description = "Automatically switches your saved Volume Boost (dB) and Cinema Audio DSP presets (Off / Night DRC / Dialogue / Bass) whenever audio routes change between Bluetooth, Wired/USB headphones, and Speaker. [Toggle in Settings: Live]",
    default = false,
) {
    category(CATEGORY_PLAYBACK)
    compatibleWith(COMPATIBILITY_NETFLIX)
    dependsOn(netflixSettingsMenuPatch, audioVolumeBoostPatch)
    extendWith(EXTENSION_FILE)

    execute {
        markNetflixFeatureApplied(NetflixFeatureId.PER_DEVICE_AUDIO_PROFILES)
    }
}
