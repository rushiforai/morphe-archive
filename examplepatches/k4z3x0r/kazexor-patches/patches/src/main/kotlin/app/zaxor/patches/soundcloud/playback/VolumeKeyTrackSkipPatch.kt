// patches/src/main/kotlin/app/zaxor/patches/soundcloud/playback/VolumeKeyTrackSkipPatch.kt
// Kotlin / Morphe Patcher 2.7 (JVM 11, Android API 26) / Long-press Volume Up/Down to skip tracks while foreground

package app.zaxor.patches.soundcloud.playback

import app.morphe.patcher.patch.patch
import app.zaxor.patches.soundcloud.settings.soundCloudSettingsMenuPatch
import app.zaxor.patches.soundcloud.shared.SoundCloudConstants.CATEGORY_PLAYBACK
import app.zaxor.patches.soundcloud.shared.SoundCloudConstants.COMPATIBILITY_SOUNDCLOUD
import app.zaxor.patches.soundcloud.shared.SoundCloudFeatureId
import app.zaxor.patches.soundcloud.shared.ensureExoPlayerPlayHooked
import app.zaxor.patches.soundcloud.shared.ensureMainActivityInputHooked
import app.zaxor.patches.soundcloud.shared.markSoundCloudFeatureApplied

@Suppress("unused")
val volumeKeyTrackSkipPatch = patch(
    name = "Long-press volume keys to skip tracks",
    description = "Long-press Volume Up for Next Track or Volume Down for Previous Track while SoundCloud is open; short taps adjust media volume normally.",
    default = false,
) {
    compatibleWith(COMPATIBILITY_SOUNDCLOUD)
    category(CATEGORY_PLAYBACK)
    dependsOn(soundCloudSettingsMenuPatch)

    execute {
        markSoundCloudFeatureApplied(SoundCloudFeatureId.VOLUME_KEY_TRACK_SKIP)
        ensureExoPlayerPlayHooked()
        ensureMainActivityInputHooked()
    }
}
