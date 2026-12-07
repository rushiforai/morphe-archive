// patches/src/main/kotlin/app/zaxor/patches/soundcloud/ui/CustomizeBottomBarPatch.kt
// Kotlin / Morphe Patcher 2.7 (JVM 11, Android API 26) / Bottom navigation tab visibility & default start tab
// Portions derived from Allvoid/arsound (GPL-3.0).

package app.zaxor.patches.soundcloud.ui

import app.morphe.patcher.patch.patch
import app.zaxor.patches.soundcloud.settings.soundCloudSettingsMenuPatch
import app.zaxor.patches.soundcloud.shared.SoundCloudConstants.CATEGORY_INTERFACE
import app.zaxor.patches.soundcloud.shared.SoundCloudConstants.COMPATIBILITY_SOUNDCLOUD
import app.zaxor.patches.soundcloud.shared.SoundCloudFeatureId
import app.zaxor.patches.soundcloud.shared.ensureNavTabsHooked
import app.zaxor.patches.soundcloud.shared.markSoundCloudFeatureApplied

@Suppress("unused")
val customizeBottomBarPatch = patch(
    name = "Customize bottom bar & start tab",
    description = "Hide optional bottom navigation tabs (Home, Feed, Search), preserve selected tab across bar rebuilds, and choose your preferred default launch tab.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_SOUNDCLOUD)
    category(CATEGORY_INTERFACE)
    dependsOn(soundCloudSettingsMenuPatch)

    execute {
        markSoundCloudFeatureApplied(SoundCloudFeatureId.CUSTOMIZE_BOTTOM_BAR)
        ensureNavTabsHooked()
    }
}
