// patches/src/main/kotlin/app/zaxor/patches/soundcloud/system/EarHealthGuardPatch.kt
// Kotlin / Morphe Patcher 2.7 (JVM 11, Android API 26) / Ear Health & Safe Listening Exposure Guard

package app.zaxor.patches.soundcloud.system

import app.morphe.patcher.patch.patch
import app.zaxor.patches.soundcloud.settings.soundCloudSettingsMenuPatch
import app.zaxor.patches.soundcloud.shared.SoundCloudConstants.CATEGORY_SYSTEM
import app.zaxor.patches.soundcloud.shared.SoundCloudConstants.COMPATIBILITY_SOUNDCLOUD
import app.zaxor.patches.soundcloud.shared.SoundCloudFeatureId
import app.zaxor.patches.soundcloud.shared.ensureExoPlayerStateHooked
import app.zaxor.patches.soundcloud.shared.ensureProgressChangedHooked
import app.zaxor.patches.soundcloud.shared.markSoundCloudFeatureApplied

@Suppress("unused")
val earHealthGuardPatch = patch(
    name = "Ear Health & Safe Listening Guard",
    description = "Tracks continuous high-volume (>= 80%) headphone and Bluetooth listening exposure, alerts after your configured safe limit (15-120 min), and optionally lowers volume gently by -15%.",
    default = false,
) {
    compatibleWith(COMPATIBILITY_SOUNDCLOUD)
    category(CATEGORY_SYSTEM)
    dependsOn(soundCloudSettingsMenuPatch)

    execute {
        markSoundCloudFeatureApplied(SoundCloudFeatureId.EAR_HEALTH_GUARD)
        ensureExoPlayerStateHooked()
        ensureProgressChangedHooked()
    }
}
