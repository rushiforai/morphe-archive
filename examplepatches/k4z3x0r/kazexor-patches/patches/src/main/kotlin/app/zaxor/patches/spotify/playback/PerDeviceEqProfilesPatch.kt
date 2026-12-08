// patches/src/main/kotlin/app/zaxor/patches/spotify/playback/PerDeviceEqProfilesPatch.kt
// Kotlin / Morphe Patcher 2.7 (JVM 11, Android API 26) / Automatic Per-Device Audio Studio EQ Profiles via AudioDeviceCallback

package app.zaxor.patches.spotify.playback

import app.morphe.patcher.patch.bytecodePatch
import app.zaxor.patches.spotify.settings.spotifySettingsMenuPatch
import app.zaxor.patches.spotify.shared.SpotifyConstants.CATEGORY_PLAYBACK
import app.zaxor.patches.spotify.shared.SpotifyConstants.COMPATIBILITY_SPOTIFY
import app.zaxor.patches.spotify.shared.SpotifyConstants.EXTENSION_FILE
import app.zaxor.patches.spotify.shared.SpotifyFeatureId
import app.zaxor.patches.spotify.shared.ensureAudioSessionHooked
import app.zaxor.patches.spotify.shared.markSpotifyFeatureApplied

@Suppress("unused")
val perDeviceEqProfilesPatch = bytecodePatch(
    name = "Per-device Audio Studio EQ profiles",
    description = "Automatically saves and switches Audio Studio EQ preset, Bass Boost, and Loudness independently for Phone Speaker, Wired Headset, Bluetooth Audio, USB DAC, and Car/HDMI outputs using standard Android AudioDeviceCallback (API 26+, live toggleable).",
    default = true,
) {
    compatibleWith(COMPATIBILITY_SPOTIFY)
    category(CATEGORY_PLAYBACK)
    dependsOn(spotifySettingsMenuPatch, audioStudioDspPatch)
    extendWith(EXTENSION_FILE)

    execute {
        markSpotifyFeatureApplied(SpotifyFeatureId.PER_DEVICE_EQ_PROFILES)
        ensureAudioSessionHooked()
    }
}
