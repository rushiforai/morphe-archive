// patches/src/main/kotlin/app/zaxor/patches/soundcloud/playback/LocalQueueSnapshotPatch.kt
// Kotlin / Morphe Patcher 2.7 (JVM 11, Android API 26) / Local queue & track metadata JSON exporter (Wave V)

package app.zaxor.patches.soundcloud.playback

import app.morphe.patcher.patch.patch
import app.zaxor.patches.soundcloud.settings.soundCloudSettingsMenuPatch
import app.zaxor.patches.soundcloud.shared.SoundCloudConstants.CATEGORY_PLAYBACK
import app.zaxor.patches.soundcloud.shared.SoundCloudConstants.COMPATIBILITY_SOUNDCLOUD
import app.zaxor.patches.soundcloud.shared.SoundCloudFeatureId
import app.zaxor.patches.soundcloud.shared.ensureSoundCloudLifecycleHooked
import app.zaxor.patches.soundcloud.shared.markSoundCloudFeatureApplied

@Suppress("unused")
val localQueueSnapshotPatch = patch(
    name = "Local queue & track metadata JSON exporter",
    description = "Exports and restores your active playback queue and track metadata locally as structured UTF-8 JSON on-device with zero telemetry or cloud upload.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_SOUNDCLOUD)
    category(CATEGORY_PLAYBACK)
    dependsOn(soundCloudSettingsMenuPatch)

    execute {
        markSoundCloudFeatureApplied(SoundCloudFeatureId.SC_LOCAL_QUEUE_SNAPSHOT)
        ensureSoundCloudLifecycleHooked()
    }
}
