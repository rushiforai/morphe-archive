// patches/src/main/kotlin/app/zaxor/patches/soundcloud/system/CustomSoundCloudAppNamePatch.kt
// Kotlin / Morphe Patcher 2.7 (JVM 11, Android API 26) / Custom launcher display label for SoundCloud

package app.zaxor.patches.soundcloud.system

import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.document
import app.morphe.patcher.patch.patch
import app.morphe.patcher.patch.stringOption
import app.zaxor.patches.soundcloud.settings.soundCloudSettingsMenuPatch
import app.zaxor.patches.soundcloud.shared.SoundCloudConstants.CATEGORY_SYSTEM
import app.zaxor.patches.soundcloud.shared.SoundCloudConstants.COMPATIBILITY_SOUNDCLOUD
import app.zaxor.patches.soundcloud.shared.SoundCloudFeatureId
import app.zaxor.patches.soundcloud.shared.markSoundCloudFeatureApplied
import org.w3c.dom.Element

private val customAppNameOption = stringOption(
    key = "appName",
    default = "SoundCloud X0R",
    title = "Custom app name",
    description = "Launcher display label for SoundCloud.",
    required = true,
) { !it.isNullOrBlank() && it.length <= 40 }

@Suppress("unused")
val customSoundCloudAppNamePatch = patch(
    name = "Custom app name",
    description = "Sets a custom launcher display label for SoundCloud without modifying the package ID.",
    default = false,
) {
    compatibleWith(COMPATIBILITY_SOUNDCLOUD)
    category(CATEGORY_SYSTEM)
    dependsOn(soundCloudSettingsMenuPatch)
    customAppNameOption()

    execute {
        markSoundCloudFeatureApplied(SoundCloudFeatureId.CUSTOM_APP_NAME)
        val label = customAppNameOption.value?.trim().orEmpty()
        if (label.isEmpty()) throw PatchException("Custom app name must not be blank.")

        document("AndroidManifest.xml").use { manifest ->
            val app = manifest.getElementsByTagName("application").item(0) as? Element
                ?: throw PatchException("SoundCloud AndroidManifest.xml missing <application> element.")
            app.setAttribute("android:label", label)
        }
    }
}
