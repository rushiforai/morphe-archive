// patches/src/main/kotlin/app/zaxor/patches/soundcloud/playback/ArtworkDoubleTapSeekPatch.kt
// Kotlin / Morphe Patcher 2.7 (JVM 11, Android API 26) / Double-tap left/right on player artwork to seek +/- 10s/15s/30s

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
val artworkDoubleTapSeekPatch = patch(
    name = "Double-tap artwork to seek",
    description = "Adds smooth double-tap left/right seek gestures (+/-10s, +/-15s, or +/-30s) directly on the full-screen player artwork with a subtle translucent feedback indicator.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_SOUNDCLOUD)
    category(CATEGORY_PLAYBACK)
    dependsOn(soundCloudSettingsMenuPatch)

    execute {
        markSoundCloudFeatureApplied(SoundCloudFeatureId.ARTWORK_DOUBLE_TAP_SEEK)
        ensureExoPlayerPlayHooked()
        ensureProgressChangedHooked()
        ensurePlayerPageBindHooked()
    }
}
