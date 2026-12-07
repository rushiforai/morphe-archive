// patches/src/main/kotlin/app/zaxor/patches/soundcloud/playback/AutoSkipPreviewsPatch.kt
// Kotlin / Morphe Patcher 2.7 (JVM 11, Android API 26) / Automatically skip 30-second Go+ preview tracks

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
val autoSkipPreviewsPatch = patch(
    name = "Auto-skip 30s preview tracks",
    description = "Automatically skips 30-second snipped Go+ preview tracks in playlists and stations.",
    default = false,
) {
    compatibleWith(COMPATIBILITY_SOUNDCLOUD)
    category(CATEGORY_PLAYBACK)
    dependsOn(soundCloudSettingsMenuPatch)

    execute {
        markSoundCloudFeatureApplied(SoundCloudFeatureId.AUTO_SKIP_PREVIEWS)
        ensureExoPlayerPlayHooked()
        ensureProgressChangedHooked()
    }
}
