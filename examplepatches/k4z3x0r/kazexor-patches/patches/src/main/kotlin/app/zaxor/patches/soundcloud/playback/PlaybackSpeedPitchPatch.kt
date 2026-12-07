// patches/src/main/kotlin/app/zaxor/patches/soundcloud/playback/PlaybackSpeedPitchPatch.kt
// Kotlin / Morphe Patcher 2.7 (JVM 11, Android API 26) / Playback speed (0.5x-2.0x) & pitch control
// Portions derived from Allvoid/arsound (GPL-3.0).

package app.zaxor.patches.soundcloud.playback

import app.morphe.patcher.patch.patch
import app.zaxor.patches.soundcloud.settings.soundCloudSettingsMenuPatch
import app.zaxor.patches.soundcloud.shared.SoundCloudConstants.CATEGORY_PLAYBACK
import app.zaxor.patches.soundcloud.shared.SoundCloudConstants.COMPATIBILITY_SOUNDCLOUD
import app.zaxor.patches.soundcloud.shared.SoundCloudFeatureId
import app.zaxor.patches.soundcloud.shared.ensureExoPlayerPlayHooked
import app.zaxor.patches.soundcloud.shared.ensureProgressChangedHooked
import app.zaxor.patches.soundcloud.shared.markSoundCloudFeatureApplied

@Suppress("unused")
val playbackSpeedPitchPatch = patch(
    name = "Playback speed & pitch",
    description = "Adjusts Media3 playback speed (0.5x–2.0x) with optional pitch-link (Slowed/Nightcore vs Podcast) and automatic skip for already-retimed track titles.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_SOUNDCLOUD)
    category(CATEGORY_PLAYBACK)
    dependsOn(soundCloudSettingsMenuPatch)

    execute {
        markSoundCloudFeatureApplied(SoundCloudFeatureId.PLAYBACK_SPEED_PITCH)
        ensureExoPlayerPlayHooked()
        ensureProgressChangedHooked()
    }
}
