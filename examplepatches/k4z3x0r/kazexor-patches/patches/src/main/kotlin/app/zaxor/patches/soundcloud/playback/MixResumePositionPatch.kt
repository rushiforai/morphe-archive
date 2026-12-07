// patches/src/main/kotlin/app/zaxor/patches/soundcloud/playback/MixResumePositionPatch.kt
// Kotlin / Morphe Patcher 2.7 (JVM 11, Android API 26) / Auto-save & resume playback position for long DJ mixes & podcasts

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
val mixResumePositionPatch = patch(
    name = "Resume long mixes & podcasts",
    description = "Automatically saves your playback position on long DJ sets, live recordings, and podcasts (>= 15 min) locally on-device and resumes right where you left off.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_SOUNDCLOUD)
    category(CATEGORY_PLAYBACK)
    dependsOn(soundCloudSettingsMenuPatch)

    execute {
        markSoundCloudFeatureApplied(SoundCloudFeatureId.MIX_RESUME_POSITION)
        ensureExoPlayerPlayHooked()
        ensureProgressChangedHooked()
    }
}
