// patches/src/main/kotlin/app/zaxor/patches/soundcloud/playback/AbLoopPatch.kt
// Kotlin / Morphe Patcher 2.7 (JVM 11, Android API 26) / A-B segment loop control for current track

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
val abLoopPatch = patch(
    name = "A-B Loop",
    description = "Loops a chosen A-to-B segment on the current track from the Zaxor Settings panel.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_SOUNDCLOUD)
    category(CATEGORY_PLAYBACK)
    dependsOn(soundCloudSettingsMenuPatch)

    execute {
        markSoundCloudFeatureApplied(SoundCloudFeatureId.AB_LOOP)
        ensureExoPlayerPlayHooked()
        ensureProgressChangedHooked()
    }
}
