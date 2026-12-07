// patches/src/main/kotlin/app/zaxor/patches/soundcloud/system/ShakeControlsPatch.kt
// Kotlin / Morphe Patcher 2.7 (JVM 11, Android API 26) / Accelerometer shake-to-skip or play/pause

package app.zaxor.patches.soundcloud.system

import app.morphe.patcher.patch.patch
import app.zaxor.patches.soundcloud.settings.soundCloudSettingsMenuPatch
import app.zaxor.patches.soundcloud.shared.SoundCloudConstants.CATEGORY_SYSTEM
import app.zaxor.patches.soundcloud.shared.SoundCloudConstants.COMPATIBILITY_SOUNDCLOUD
import app.zaxor.patches.soundcloud.shared.SoundCloudFeatureId
import app.zaxor.patches.soundcloud.shared.ensureExoPlayerPlayHooked
import app.zaxor.patches.soundcloud.shared.ensureSoundCloudLifecycleHooked
import app.zaxor.patches.soundcloud.shared.markSoundCloudFeatureApplied

@Suppress("unused")
val shakeControlsPatch = patch(
    name = "Shake to skip / play-pause",
    description = "Uses the accelerometer while active to skip tracks or toggle play/pause with configurable sensitivity.",
    default = false,
) {
    compatibleWith(COMPATIBILITY_SOUNDCLOUD)
    category(CATEGORY_SYSTEM)
    dependsOn(soundCloudSettingsMenuPatch)

    execute {
        markSoundCloudFeatureApplied(SoundCloudFeatureId.SHAKE_CONTROLS)
        ensureSoundCloudLifecycleHooked()
        ensureExoPlayerPlayHooked()
    }
}
