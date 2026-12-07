// patches/src/main/kotlin/app/zaxor/patches/soundcloud/ui/CuratedThemePalettePatch.kt
// Kotlin / Morphe Patcher 2.7 (JVM 11, Android API 26) / Curated dark color palettes (Catppuccin, Nord, Dracula, Tokyo Night, Midnight Ocean)
// Inspired by Allvoid/arsound ThemeCatalog (GPL-3.0).

package app.zaxor.patches.soundcloud.ui

import app.morphe.patcher.patch.document
import app.morphe.patcher.patch.patch
import app.morphe.patcher.patch.resourceFile
import app.morphe.patcher.patch.stringOption
import app.zaxor.patches.soundcloud.settings.soundCloudSettingsMenuPatch
import app.zaxor.patches.soundcloud.shared.SoundCloudConstants.CATEGORY_INTERFACE
import app.zaxor.patches.soundcloud.shared.SoundCloudConstants.COMPATIBILITY_SOUNDCLOUD
import app.zaxor.patches.soundcloud.shared.SoundCloudFeatureId
import app.zaxor.patches.soundcloud.shared.findElementByAttr
import app.zaxor.patches.soundcloud.shared.markSoundCloudFeatureApplied
import org.w3c.dom.Element

private data class DarkPalette(
    val background: String,
    val surface: String,
    val dialog: String,
    val accent: String,
    val link: String,
)

private val PALETTES = mapOf(
    "catppuccin_mocha" to DarkPalette("#1E1E2E", "#181825", "#313244", "#CBA6F7", "#89B4FA"),
    "nord" to DarkPalette("#2E3440", "#242933", "#3B4252", "#88C0D0", "#81A1C1"),
    "dracula" to DarkPalette("#282A36", "#1E1F29", "#44475A", "#BD93F9", "#FF79C6"),
    "tokyo_night" to DarkPalette("#1A1B26", "#16161E", "#24283B", "#7AA2F7", "#BB9AF7"),
    "midnight_ocean" to DarkPalette("#0B132B", "#070D1F", "#1C2541", "#5BC0BE", "#6FFFE9"),
)

private val paletteOption = stringOption(
    key = "palette",
    default = "catppuccin_mocha",
    values = mapOf(
        "Catppuccin Mocha" to "catppuccin_mocha",
        "Nord Polar" to "nord",
        "Dracula" to "dracula",
        "Tokyo Night" to "tokyo_night",
        "Midnight Ocean" to "midnight_ocean",
    ),
    title = "Dark theme palette",
    description = "Curated dark surface and accent palette applied to SoundCloud dark mode.",
    required = true,
) { it in PALETTES.keys }

@Suppress("unused")
val curatedThemePalettePatch = patch(
    name = "Curated dark theme palettes",
    description = "Applies a curated dark color scheme (Catppuccin Mocha, Nord, Dracula, Tokyo Night, or Midnight Ocean) to SoundCloud surfaces, dialogs, and accents.",
    default = false,
) {
    compatibleWith(COMPATIBILITY_SOUNDCLOUD)
    category(CATEGORY_INTERFACE)
    dependsOn(soundCloudSettingsMenuPatch)
    paletteOption()

    execute {
        markSoundCloudFeatureApplied(SoundCloudFeatureId.CURATED_THEME_PALETTE)
        val palette = PALETTES[paletteOption.value] ?: PALETTES.getValue("catppuccin_mocha")

        document("res/values/colors.xml").use { doc ->
            val colors = doc.getElementsByTagName("color")
            colors.findElementByAttr("name", "design_dark_default_color_background")?.textContent = palette.background
            colors.findElementByAttr("name", "dark_mode_surface")?.textContent = palette.surface
            colors.findElementByAttr("name", "design_dark_default_color_surface")?.textContent = palette.surface
            colors.findElementByAttr("name", "dialog_dark")?.textContent = palette.dialog
            colors.findElementByAttr("name", "soundcloud_orange")?.textContent = palette.accent
            colors.findElementByAttr("name", "shared_colors_special_action")?.textContent = palette.accent
            colors.findElementByAttr("name", "dark_mode_link")?.textContent = palette.link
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
                    solid.setAttribute("android:color", palette.surface)
                }
            }
        }
    }
}
