// patches/src/main/kotlin/app/zaxor/patches/soundcloud/playback/SilenceSkipperPatch.kt
// Kotlin / Morphe Patcher 2.7 (JVM 11, Android API 26) / Skip extended silent gaps in Media3 audio output

package app.zaxor.patches.soundcloud.playback

import app.morphe.patcher.patch.patch
import app.zaxor.patches.soundcloud.shared.SoundCloudConstants.CATEGORY_PLAYBACK
import app.zaxor.patches.soundcloud.shared.SoundCloudConstants.COMPATIBILITY_SOUNDCLOUD
import app.zaxor.patches.soundcloud.shared.SoundCloudFeatureId
import app.zaxor.patches.soundcloud.shared.markSoundCloudFeatureApplied

@Suppress("unused")
val silenceSkipperPatch = patch(
    name = "Skip extended silence",
    description = "Trims extended silent intro and outro gaps in Media3 audio output.",
    default = false,
) {
    compatibleWith(COMPATIBILITY_SOUNDCLOUD)
    category(CATEGORY_PLAYBACK)
    dependsOn(softwareEqualizerPatch)

    execute {
        markSoundCloudFeatureApplied(SoundCloudFeatureId.SILENCE_SKIPPER)
    }
}
