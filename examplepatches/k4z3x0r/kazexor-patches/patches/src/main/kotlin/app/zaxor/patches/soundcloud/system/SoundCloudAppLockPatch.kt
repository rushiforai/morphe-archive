// patches/src/main/kotlin/app/zaxor/patches/soundcloud/system/SoundCloudAppLockPatch.kt
// Kotlin / Morphe Patcher 2.7 (JVM 11, Android API 26) / Non-root Biometric & Device PIN App Lock for SoundCloud

package app.zaxor.patches.soundcloud.system

import app.morphe.patcher.patch.patch
import app.zaxor.patches.soundcloud.settings.soundCloudSettingsMenuPatch
import app.zaxor.patches.soundcloud.shared.SoundCloudConstants.CATEGORY_SYSTEM
import app.zaxor.patches.soundcloud.shared.SoundCloudConstants.COMPATIBILITY_SOUNDCLOUD
import app.zaxor.patches.soundcloud.shared.SoundCloudFeatureId
import app.zaxor.patches.soundcloud.shared.ensureSoundCloudLifecycleHooked
import app.zaxor.patches.soundcloud.shared.markSoundCloudFeatureApplied

@Suppress("unused")
val soundCloudAppLockPatch = patch(
    name = "Biometric & PIN app lock",
    description = "Protects SoundCloud behind Android BiometricPrompt (fingerprint, face, or device PIN) with configurable lock timeout and automatic pass-through if no device lock is configured (100% non-root).",
    default = false,
) {
    compatibleWith(COMPATIBILITY_SOUNDCLOUD)
    category(CATEGORY_SYSTEM)
    dependsOn(soundCloudSettingsMenuPatch)

    execute {
        markSoundCloudFeatureApplied(SoundCloudFeatureId.APP_LOCK)
        ensureSoundCloudLifecycleHooked()
    }
}
