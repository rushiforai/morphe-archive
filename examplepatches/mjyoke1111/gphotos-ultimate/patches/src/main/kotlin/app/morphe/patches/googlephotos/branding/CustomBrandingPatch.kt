package app.morphe.patches.googlephotos.branding

import app.morphe.patcher.patch.*
import app.morphe.patches.shared.compat.AppCompatibilities
import app.morphe.util.ResourceGroup
import app.morphe.util.copyResources
import org.w3c.dom.Element
import java.util.Locale

private const val BRANDING_DIR = "app/morphe/patches/googlephotos/branding"
private val densities = listOf("mdpi", "hdpi", "xhdpi", "xxhdpi", "xxxhdpi")
private val mipmapAssets = arrayOf("adaptiveproduct_photos_2025_foreground_color_108.png", "product_logo_photos_2025_launcher_color_48.png", "product_logo_photos_2025_round_launcher_color_48.png")
private val drawableAssets = arrayOf("product_logo_photos_color_144.png", "product_logo_photos_2025_color_144.png", "product_logo_photos_2025_color_36.png", "product_logo_photos_color_48.png", "product_logo_photos_color_24.png", "product_logo_photos_color_192.png")
private val lottiePetalColors = mapOf(
    "Red" to doubleArrayOf(108 / 255.0, 72 / 255.0, 178 / 255.0),
    "Yellow" to doubleArrayOf(27 / 255.0, 121 / 255.0, 99 / 255.0),
    "Green" to doubleArrayOf(116 / 255.0, 117 / 255.0, 178 / 255.0),
    "Blue" to doubleArrayOf(95 / 255.0, 130 / 255.0, 162 / 255.0),
)

@Suppress("unused")
val customBrandingPatch = resourcePatch(
    name = "Custom branding",
    description = "Customizes the Google Photos app name, and optionally replaces launcher icon and in-app logos with custom branding (violet / teal / indigo / slate pinwheel, hand-drawn style).",
    default = false,
) {
    compatibleWith(AppCompatibilities.GOOGLE_PHOTOS)

    val appNameOption = stringOption(
        key = "app-name",
        default = "Morphe Google Photos",
        title = "Application name",
        description = "The application name displayed on the launcher and system.",
        required = false,
    )
    val changeIconOption = booleanOption(
        key = "change-icon",
        default = true,
        title = "Change launcher icon & branding",
        description = "Replaces the launcher icon, in-app logos, and collapsing pinwheel animation with custom Morphe branding. Turn off to keep the stock Google Photos icons.",
    )

    execute {
        val appName = appNameOption.value?.takeIf { it.isNotBlank() } ?: appNameOption.default
        if (appName != null) {
            decode("res/values/strings*.xml", "res/values-*/strings*.xml")
            val targets = setOf("photos_launchericon_label", "photos_theme_google_photos")
            val resDir = get("res")
            if (resDir.isDirectory) {
                resDir.walkTopDown()
                    .onEnter { d -> d == resDir || d.name.startsWith("values", ignoreCase = true) }
                    .filter { f -> f.isFile && f.name.startsWith("strings", ignoreCase = true) && f.extension.equals("xml", ignoreCase = true) }
                    .forEach { file ->
                        if (targets.none { it in file.readText() }) return@forEach
                        document("res/${file.relativeTo(resDir).invariantSeparatorsPath}").use { doc ->
                            val strings = doc.getElementsByTagName("string")
                            for (i in 0 until strings.length) {
                                val el = strings.item(i) as? Element ?: continue
                                if (el.getAttribute("name") in targets) el.textContent = appName
                            }
                        }
                    }
            }
        }

        if (changeIconOption.value != false) {
            densities.forEach { d ->
                copyResources(BRANDING_DIR, ResourceGroup("mipmap-$d", *mipmapAssets))
                copyResources(BRANDING_DIR, ResourceGroup("drawable-$d", *drawableAssets))
            }
            copyResources(BRANDING_DIR, ResourceGroup("drawable", "photos_launchericon_release_monochrome.xml"))

            val lottie = get("res/raw/photos_lumos_pinwheel_rotate_to_disappear.json")
            if (lottie.exists()) {
                var text = lottie.readText()
                val gradient = Regex("\"g\":\\{\"p\":(\\d+),\"k\":\\{\"a\":0,\"k\":\\[([^\\]]*)\\]")
                lottiePetalColors.forEach { (petal, rgb) ->
                    val layerIdx = text.indexOf("\"nm\":\"$petal\"")
                    val match = if (layerIdx >= 0) gradient.find(text, layerIdx) else null
                    if (match != null) {
                        val count = match.groupValues[1].toInt()
                        val stops = match.groupValues[2].split(",").map { it.trim() }.toMutableList()
                        for (c in 0 until count) {
                            stops[c * 4 + 1] = "%.4f".format(Locale.US, rgb[0])
                            stops[c * 4 + 2] = "%.4f".format(Locale.US, rgb[1])
                            stops[c * 4 + 3] = "%.4f".format(Locale.US, rgb[2])
                        }
                        text = text.replaceRange(match.range, "\"g\":{\"p\":$count,\"k\":{\"a\":0,\"k\":[${stops.joinToString(",")}]")
                    }
                }
                lottie.writeText(text)
            }
        }
    }
}
