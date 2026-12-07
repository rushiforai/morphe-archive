// patches/src/main/kotlin/app/zaxor/patches/soundcloud/ui/MaterialYouThemePatch.kt
// Kotlin / Morphe Patcher 2.7 (JVM 11, Android API 26) / Android 12+ Material You Monet dynamic accent theme
// Derived from V4n1X/morphe-patches (GPL-3.0).

package app.zaxor.patches.soundcloud.ui

import app.morphe.patcher.patch.document
import app.morphe.patcher.patch.patch
import app.morphe.patcher.patch.resourceFile
import app.zaxor.patches.soundcloud.settings.soundCloudSettingsMenuPatch
import app.zaxor.patches.soundcloud.shared.SoundCloudConstants.CATEGORY_INTERFACE
import app.zaxor.patches.soundcloud.shared.SoundCloudConstants.COMPATIBILITY_SOUNDCLOUD
import app.zaxor.patches.soundcloud.shared.SoundCloudFeatureId
import app.zaxor.patches.soundcloud.shared.findElementByAttr
import app.zaxor.patches.soundcloud.shared.markSoundCloudFeatureApplied

@Suppress("unused")
val materialYouThemePatch = patch(
    name = "Material You dynamic theme",
    description = "Applies Android 12+ Material You dynamic wallpaper Monet accent colors to SoundCloud buttons, links, and waveform scrubber.",
    default = false,
) {
    compatibleWith(COMPATIBILITY_SOUNDCLOUD)
    category(CATEGORY_INTERFACE)
    dependsOn(soundCloudSettingsMenuPatch)

    execute {
        markSoundCloudFeatureApplied(SoundCloudFeatureId.MATERIAL_YOU_THEME)

        val v31ColorsPath = "res/values-v31/colors.xml"
        val v31File = resourceFile(v31ColorsPath)
        if (!v31File.isFile) {
            v31File.parentFile?.mkdirs()
            v31File.writeText("<?xml version=\"1.0\" encoding=\"utf-8\"?>\n<resources>\n</resources>\n")
        }

        document(v31ColorsPath).use { doc ->
            val root = doc.documentElement
            val colors = doc.getElementsByTagName("color")
            val monetColors = mapOf(
                "shared_colors_special_action" to "@android:color/system_accent1_500",
                "progressBelow" to "@android:color/system_accent1_200",
                "dark_mode_link" to "@android:color/system_accent1_400",
                "light_mode_link" to "@android:color/system_accent1_600",
            )
            monetColors.forEach { (name, value) ->
                val existing = colors.findElementByAttr("name", name)
                if (existing != null) {
                    existing.textContent = value
                } else {
                    val elem = doc.createElement("color")
                    elem.setAttribute("name", name)
                    elem.textContent = value
                    root.appendChild(elem)
                }
            }
        }

        document("res/values/colors.xml").use { doc ->
            doc.getElementsByTagName("color").findElementByAttr("name", "soundcloud_orange")?.textContent =
                "@color/shared_colors_special_action"
        }

        if (resourceFile("res/values/styles.xml").isFile) {
            document("res/values/styles.xml").use { doc ->
                val items = doc.getElementsByTagName("item")
                items.findElementByAttr("name", "progressAbove")?.textContent = "@color/shared_colors_special_action"
                items.findElementByAttr("name", "progressBelow")?.textContent = "@color/progressBelow"
            }
        }
    }
}
