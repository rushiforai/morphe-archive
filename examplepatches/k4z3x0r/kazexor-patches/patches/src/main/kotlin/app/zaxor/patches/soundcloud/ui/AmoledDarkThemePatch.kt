// patches/src/main/kotlin/app/zaxor/patches/soundcloud/ui/AmoledDarkThemePatch.kt
// Kotlin / Morphe Patcher 2.7 (JVM 11, Android API 26) / True black (#000000) AMOLED dark theme (Liquid Glass aware)
// Portions derived from Hoo-dles/morphe-patches, V4n1X/morphe-patches, and longthree1/morphe-patches (GPL-3.0).

package app.zaxor.patches.soundcloud.ui

import app.morphe.patcher.patch.document
import app.morphe.patcher.patch.patch
import app.morphe.patcher.patch.resourceFile
import app.zaxor.patches.soundcloud.settings.soundCloudSettingsMenuPatch
import app.zaxor.patches.soundcloud.shared.SoundCloudConstants.CATEGORY_INTERFACE
import app.zaxor.patches.soundcloud.shared.SoundCloudConstants.COMPATIBILITY_SOUNDCLOUD
import app.zaxor.patches.soundcloud.shared.SoundCloudConstants.RUNTIME_CLASS
import app.zaxor.patches.soundcloud.shared.SoundCloudConstants.SC_ROOT
import app.zaxor.patches.soundcloud.shared.SoundCloudFeatureId
import app.zaxor.patches.soundcloud.shared.exactMethodOrNull
import app.zaxor.patches.soundcloud.shared.findElementByAttr
import app.zaxor.patches.soundcloud.shared.insertBeforeLastReturnVoid
import app.zaxor.patches.soundcloud.shared.markSoundCloudFeatureApplied
import org.w3c.dom.Element

@Suppress("unused")
val amoledDarkThemePatch = patch(
    name = "AMOLED true black dark theme",
    description = "Turns dark theme surfaces, bottom navigation bar, and mini-player footer pure black (#000000) for OLED displays while preserving orange accents and yielding automatically to Liquid Glass.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_SOUNDCLOUD)
    category(CATEGORY_INTERFACE)
    dependsOn(soundCloudSettingsMenuPatch)

    execute {
        markSoundCloudFeatureApplied(SoundCloudFeatureId.AMOLED_DARK_THEME)

        // Hook BottomTabBarRestyle.<init> through SoundCloudRuntime so AMOLED respects runtime toggle & Liquid Glass.
        exactMethodOrNull(
            "${SC_ROOT}ui/components/navigations/BottomTabBarRestyle;",
            name = "<init>",
            parameters = listOf("Landroid/content/Context;", "Landroid/util/AttributeSet;", "I"),
        )?.insertBeforeLastReturnVoid(
            "invoke-static {p0}, $RUNTIME_CLASS->applyAmoledBottomBar(Landroid/view/View;)V",
        )

        val trueBlack = "@color/blackOT"
        document("res/values/colors.xml").use { doc ->
            val colors = doc.getElementsByTagName("color")
            listOf(
                "dark_mode_surface",
                "design_dark_default_color_background",
                "design_dark_default_color_surface",
            ).forEach { colors.findElementByAttr("name", it)?.textContent = trueBlack }

            listOf("black", "dialog_dark").forEach {
                colors.findElementByAttr("name", it)?.textContent = "#000000"
            }
        }

        listOf("bth_footer_shape", "bth_footer_shape_dark_surfaces").forEach { name ->
            val path = "res/drawable/$name.xml"
            if (!resourceFile(path).isFile) return@forEach
            document(path).use { doc ->
                val shapes = doc.getElementsByTagName("shape")
                for (i in 0 until shapes.length) {
                    val shape = shapes.item(i) as Element
                    val gradients = shape.getElementsByTagName("gradient")
                    while (gradients.length > 0) shape.removeChild(gradients.item(0))
                    val solid = shape.getElementsByTagName("solid").item(0) as? Element
                        ?: doc.createElement("solid").also { shape.appendChild(it) }
                    solid.setAttribute("android:color", trueBlack)
                }
            }
        }
    }
}
