// patches/src/main/kotlin/app/zaxor/patches/soundcloud/playback/FocusPomodoroTimerPatch.kt
// Kotlin / Morphe Patcher 2.7 (JVM 11, Android API 26) / Study & work Focus Pomodoro listening timer

package app.zaxor.patches.soundcloud.playback

import app.morphe.patcher.patch.patch
import app.zaxor.patches.soundcloud.settings.soundCloudSettingsMenuPatch
import app.zaxor.patches.soundcloud.shared.SoundCloudConstants.CATEGORY_PLAYBACK
import app.zaxor.patches.soundcloud.shared.SoundCloudConstants.COMPATIBILITY_SOUNDCLOUD
import app.zaxor.patches.soundcloud.shared.SoundCloudFeatureId
import app.zaxor.patches.soundcloud.shared.ensureSoundCloudLifecycleHooked
import app.zaxor.patches.soundcloud.shared.markSoundCloudFeatureApplied

@Suppress("unused")
val focusPomodoroTimerPatch = patch(
    name = "Focus Pomodoro listening timer",
    description = "Adds a study/work Focus Pomodoro timer (25/5, 50/10, 15/3) inside SoundCloud X0R that cycles focus and break blocks, pauses music on break, and tracks completed sessions offline.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_SOUNDCLOUD)
    category(CATEGORY_PLAYBACK)
    dependsOn(soundCloudSettingsMenuPatch)

    execute {
        markSoundCloudFeatureApplied(SoundCloudFeatureId.FOCUS_POMODORO_TIMER)
        ensureSoundCloudLifecycleHooked()
    }
}
