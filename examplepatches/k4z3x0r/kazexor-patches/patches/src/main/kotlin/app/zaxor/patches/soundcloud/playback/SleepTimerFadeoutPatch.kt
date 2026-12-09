// patches/src/main/kotlin/app/zaxor/patches/soundcloud/playback/SleepTimerFadeoutPatch.kt
// Kotlin / Morphe Patcher 2.7 (JVM 11, Android API 26) / Sleep timer smooth cosine fade-out (Wave V)

package app.zaxor.patches.soundcloud.playback

import app.morphe.patcher.patch.patch
import app.zaxor.patches.soundcloud.settings.soundCloudSettingsMenuPatch
import app.zaxor.patches.soundcloud.shared.SoundCloudConstants.CATEGORY_PLAYBACK
import app.zaxor.patches.soundcloud.shared.SoundCloudConstants.COMPATIBILITY_SOUNDCLOUD
import app.zaxor.patches.soundcloud.shared.SoundCloudFeatureId
import app.zaxor.patches.soundcloud.shared.ensureSoundCloudLifecycleHooked
import app.zaxor.patches.soundcloud.shared.markSoundCloudFeatureApplied

@Suppress("unused")
val sleepTimerFadeoutPatch = patch(
    name = "Sleep timer smooth cosine fade-out",
    description = "Applies a raised-cosine smooth audio attenuation envelope at the tail of sleep timer countdowns so playback ends gently without abrupt cutoffs.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_SOUNDCLOUD)
    category(CATEGORY_PLAYBACK)
    dependsOn(soundCloudSettingsMenuPatch)

    execute {
        markSoundCloudFeatureApplied(SoundCloudFeatureId.SC_SLEEP_TIMER_FADEOUT)
        ensureSoundCloudLifecycleHooked()
    }
}
