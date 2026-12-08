// patches/src/main/kotlin/app/zaxor/patches/soundcloud/playback/TrashBinPatch.kt
// Kotlin / Morphe Patcher 2.7 (JVM 11, Android API 26) / Local Track & Artist auto-skipper with loop breaker

package app.zaxor.patches.soundcloud.playback

import app.morphe.patcher.patch.patch
import app.zaxor.patches.soundcloud.settings.soundCloudSettingsMenuPatch
import app.zaxor.patches.soundcloud.shared.SoundCloudConstants.CATEGORY_PLAYBACK
import app.zaxor.patches.soundcloud.shared.SoundCloudConstants.COMPATIBILITY_SOUNDCLOUD
import app.zaxor.patches.soundcloud.shared.SoundCloudFeatureId
import app.zaxor.patches.soundcloud.shared.ensureExoPlayerPlayHooked
import app.zaxor.patches.soundcloud.shared.ensurePlayerPageBindHooked
import app.zaxor.patches.soundcloud.shared.markSoundCloudFeatureApplied

@Suppress("unused")
val trashBinPatch = patch(
    name = "Trash Bin (Auto-skip tracks & artists)",
    description = "Local track and artist blocklist that automatically skips unwanted tracks with a 5-skip loop breaker, 1-tap Skip & Trash from Quick Studio, and portable JSON backup.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_SOUNDCLOUD)
    category(CATEGORY_PLAYBACK)
    dependsOn(soundCloudSettingsMenuPatch)

    execute {
        markSoundCloudFeatureApplied(SoundCloudFeatureId.TRASH_BIN)
        ensureExoPlayerPlayHooked()
        ensurePlayerPageBindHooked()
    }
}
