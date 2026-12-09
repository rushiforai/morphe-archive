// patches/src/main/kotlin/app/zaxor/patches/locket/camera/HighContrastCameraHudPatch.kt
// Kotlin / Morphe Patcher (JVM 11, Android API 26) / High-contrast outdoor camera HUD readability boost

package app.zaxor.patches.locket.camera

import app.morphe.patcher.patch.patch
import app.zaxor.patches.locket.network.spoofFirebaseCertPatch
import app.zaxor.patches.locket.settings.locketSettingsMenuPatch
import app.zaxor.patches.locket.shared.Constants.CATEGORY_CAMERA_MEDIA
import app.zaxor.patches.locket.shared.Constants.COMPATIBILITY_LOCKET
import app.zaxor.patches.locket.shared.PatchFeatureId
import app.zaxor.patches.locket.shared.markFeatureAppliedInMainApplication

@Suppress("unused")
val highContrastCameraHudPatch = patch(
    name = "High-contrast outdoor camera HUD",
    description = "Boosts camera HUD pill scrim opacity and WCAG AA contrast so zoom, timer, flash, and horizon overlays remain legible in direct sunlight. [Toggle in Settings: Live]",
    default = true,
) {
    compatibleWith(COMPATIBILITY_LOCKET)
    category(CATEGORY_CAMERA_MEDIA)

    dependsOn(spoofFirebaseCertPatch, locketSettingsMenuPatch)

    execute {
        markFeatureAppliedInMainApplication(PatchFeatureId.HIGH_CONTRAST_CAMERA_HUD)
    }
}
