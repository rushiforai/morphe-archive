// patches/src/main/kotlin/app/zaxor/patches/soundcloud/playback/TrackBookmarksPatch.kt
// Kotlin / Morphe Patcher 2.7 (JVM 11, Android API 26) / Multi-timestamp DJ mix & podcast bookmarks

package app.zaxor.patches.soundcloud.playback

import app.morphe.patcher.patch.patch
import app.zaxor.patches.soundcloud.settings.soundCloudSettingsMenuPatch
import app.zaxor.patches.soundcloud.shared.SoundCloudConstants.CATEGORY_PLAYBACK
import app.zaxor.patches.soundcloud.shared.SoundCloudConstants.COMPATIBILITY_SOUNDCLOUD
import app.zaxor.patches.soundcloud.shared.SoundCloudFeatureId
import app.zaxor.patches.soundcloud.shared.ensureExoPlayerPlayHooked
import app.zaxor.patches.soundcloud.shared.ensurePlayerPageBindHooked
import app.zaxor.patches.soundcloud.shared.ensureProgressChangedHooked
import app.zaxor.patches.soundcloud.shared.markSoundCloudFeatureApplied

@Suppress("unused")
val trackBookmarksPatch = patch(
    name = "Track & DJ mix bookmarks",
    description = "Save up to 64 labeled timestamp checkpoints inside DJ mixes, live sets, and podcasts locally on-device and jump straight back in 1 tap from the X0R Quick Studio pill.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_SOUNDCLOUD)
    category(CATEGORY_PLAYBACK)
    dependsOn(soundCloudSettingsMenuPatch)

    execute {
        markSoundCloudFeatureApplied(SoundCloudFeatureId.TRACK_BOOKMARKS)
        ensureExoPlayerPlayHooked()
        ensureProgressChangedHooked()
        ensurePlayerPageBindHooked()
    }
}
