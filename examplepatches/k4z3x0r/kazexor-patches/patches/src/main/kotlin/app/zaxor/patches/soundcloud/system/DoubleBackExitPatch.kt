// patches/src/main/kotlin/app/zaxor/patches/soundcloud/system/DoubleBackExitPatch.kt
// Kotlin / Morphe Patcher 2.7 (JVM 11, Android API 26) / Double-Back Exit Confirmation on MainActivity

package app.zaxor.patches.soundcloud.system

import app.morphe.patcher.patch.patch
import app.zaxor.patches.soundcloud.settings.soundCloudSettingsMenuPatch
import app.zaxor.patches.soundcloud.shared.SoundCloudConstants.CATEGORY_SYSTEM
import app.zaxor.patches.soundcloud.shared.SoundCloudConstants.COMPATIBILITY_SOUNDCLOUD
import app.zaxor.patches.soundcloud.shared.SoundCloudFeatureId
import app.zaxor.patches.soundcloud.shared.ensureMainActivityInputHooked
import app.zaxor.patches.soundcloud.shared.markSoundCloudFeatureApplied

@Suppress("unused")
val doubleBackExitPatch = patch(
    name = "Double-back to exit SoundCloud",
    description = "Prevents accidental exits by requiring two Back presses within 2 seconds on the root MainActivity while preserving in-app back navigation, Android 13+ Predictive Back, and failing closed under Biometric App Lock.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_SOUNDCLOUD)
    category(CATEGORY_SYSTEM)
    dependsOn(soundCloudSettingsMenuPatch)

    execute {
        markSoundCloudFeatureApplied(SoundCloudFeatureId.DOUBLE_BACK_EXIT)
        ensureMainActivityInputHooked()
    }
}
