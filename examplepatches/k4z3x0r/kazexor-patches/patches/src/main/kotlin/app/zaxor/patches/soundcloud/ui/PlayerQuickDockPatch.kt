// patches/src/main/kotlin/app/zaxor/patches/soundcloud/ui/PlayerQuickDockPatch.kt
// Kotlin / Morphe Patcher 2.7 (JVM 11, Android API 26) / 1-tap in-player X0R Quick Studio Dock pill

package app.zaxor.patches.soundcloud.ui

import app.morphe.patcher.patch.patch
import app.zaxor.patches.soundcloud.settings.soundCloudSettingsMenuPatch
import app.zaxor.patches.soundcloud.shared.SoundCloudConstants.CATEGORY_INTERFACE
import app.zaxor.patches.soundcloud.shared.SoundCloudConstants.COMPATIBILITY_SOUNDCLOUD
import app.zaxor.patches.soundcloud.shared.SoundCloudFeatureId
import app.zaxor.patches.soundcloud.shared.ensureExoPlayerPlayHooked
import app.zaxor.patches.soundcloud.shared.ensurePlayerPageBindHooked
import app.zaxor.patches.soundcloud.shared.markSoundCloudFeatureApplied

@Suppress("unused")
val playerQuickDockPatch = patch(
    name = "In-player X0R Quick Studio Dock",
    description = "Adds a sleek compact X0R quick-action pill inside the full-screen player for instant 1-tap access to Speed, EQ Presets, A-B Loop, Sleep Timer, Lyrics, and Play Mode without leaving the track.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_SOUNDCLOUD)
    category(CATEGORY_INTERFACE)
    dependsOn(soundCloudSettingsMenuPatch)

    execute {
        markSoundCloudFeatureApplied(SoundCloudFeatureId.PLAYER_QUICK_DOCK)
        ensureExoPlayerPlayHooked()
        ensurePlayerPageBindHooked()
    }
}
