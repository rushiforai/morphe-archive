// patches/src/main/kotlin/app/zaxor/patches/soundcloud/playback/SmoothCrossfadePatch.kt
// Kotlin / Morphe Patcher 2.7 (JVM 11, Android API 26) / Smooth fade-out & fade-in track transitions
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
val smoothCrossfadePatch = patch(
    name = "Smooth track crossfade",
    description = "Gently fades volume down at the end of a track and fades smoothly back in as the next track starts (configurable 2–8s, off by default in Settings).",
    default = true,
) {
    compatibleWith(COMPATIBILITY_SOUNDCLOUD)
    category(CATEGORY_PLAYBACK)
    dependsOn(soundCloudSettingsMenuPatch)

    execute {
        markSoundCloudFeatureApplied(SoundCloudFeatureId.SMOOTH_CROSSFADE)
        ensureExoPlayerPlayHooked()
        ensureProgressChangedHooked()
    }
}
