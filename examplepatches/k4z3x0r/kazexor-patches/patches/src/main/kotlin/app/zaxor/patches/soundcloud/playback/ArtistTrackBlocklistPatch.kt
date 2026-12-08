// patches/src/main/kotlin/app/zaxor/patches/soundcloud/playback/ArtistTrackBlocklistPatch.kt
// Kotlin / Morphe Patcher 2.7 (JVM 11, Android API 26) / Local Song & Artist Blocklist (Auto-Skip with Loop Guard)

package app.zaxor.patches.soundcloud.playback

import app.morphe.patcher.patch.patch
import app.zaxor.patches.soundcloud.settings.soundCloudSettingsMenuPatch
import app.zaxor.patches.soundcloud.shared.SoundCloudConstants.CATEGORY_PLAYBACK
import app.zaxor.patches.soundcloud.shared.SoundCloudConstants.COMPATIBILITY_SOUNDCLOUD
import app.zaxor.patches.soundcloud.shared.SoundCloudFeatureId
import app.zaxor.patches.soundcloud.shared.ensureExoPlayerPlayHooked
import app.zaxor.patches.soundcloud.shared.ensureMediaMetadataHooked
import app.zaxor.patches.soundcloud.shared.markSoundCloudFeatureApplied

@Suppress("unused")
val artistTrackBlocklistPatch = patch(
    name = "Song & Artist Blocklist (Auto-Skip)",
    description = "Maintains an on-device blocklist of disliked songs and artists that are automatically skipped when played, protected by a 5-skip infinite-loop guard and portable JSON backup.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_SOUNDCLOUD)
    category(CATEGORY_PLAYBACK)
    dependsOn(soundCloudSettingsMenuPatch)

    execute {
        markSoundCloudFeatureApplied(SoundCloudFeatureId.ARTIST_TRACK_BLOCKLIST)
        ensureExoPlayerPlayHooked()
        ensureMediaMetadataHooked()
    }
}
