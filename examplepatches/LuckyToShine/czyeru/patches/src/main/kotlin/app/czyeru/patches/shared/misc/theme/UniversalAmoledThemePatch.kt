package app.czyeru.patches.shared.misc.theme

import app.czyeru.patches.tiktok.misc.theme.amoledColor
import app.morphe.patcher.patch.colorOption
import app.morphe.patcher.patch.resourcePatch
import java.io.File
import java.util.logging.Logger
import javax.xml.parsers.DocumentBuilderFactory
import org.w3c.dom.Element

@Suppress("unused")
val universalAmoledThemePatch = resourcePatch(
    name = "AMOLED dark theme (universal)",
    description = "Makes any app's dark mode backgrounds pure black, or a dark color you pick in " +
        "this patch's options. Only backgrounds that are already near black change. Light mode, " +
        "text, accents and icons don't change.",
    default = false,
) {
    category("Interface")
    val background by colorOption(
        key = "backgroundColor",
        default = "#000000",
        title = "Dark background color",
        description = "Pick a color, or type a solid color code like #000000. Black lets " +
            "OLED screens turn those pixels off completely.",
        values = mapOf("Black" to "#000000", "Mocha" to "#181825", "Dark gray" to "#121212"),
    )

    execute {
        val color = amoledColor(background)
        val logger = Logger.getLogger("UniversalAmoledTheme")
        val res = get("res")
        val valuesDirs = res.listFiles().orEmpty()
            .filter { it.isDirectory && it.name.startsWith("values") }
            .sortedBy { it.name }
        val nightDirs = valuesDirs.filter { it.name.startsWith("values-night") }

        // Color values read before anything is written, to resolve @color/ references.
        val reader = DocumentBuilderFactory.newInstance().newDocumentBuilder()
        fun colorsIn(dirs: List<File>) = buildMap {
            dirs.map { it.resolve("colors.xml") }.filter { it.isFile }.forEach { file ->
                val colors = reader.parse(file).getElementsByTagName("color")
                for (i in 0 until colors.length) {
                    val entry = colors.item(i) as Element
                    put(entry.getAttribute("name"), entry.textContent.trim())
                }
            }
        }
        val dayColors = colorsIn(valuesDirs.filter { it.name == "values" })
        val nightColors = colorsIn(nightDirs)
        fun resolve(value: String): String {
            var current = value.trim()
            repeat(5) {
                if (!current.startsWith("@color/")) return current
                val name = current.removePrefix("@color/")
                current = nightColors[name] ?: dayColors[name] ?: return current
            }
            return current
        }

        val changes = mutableListOf<String>()
        fun repaint(entry: Element, file: String) {
            val old = entry.textContent.trim()
            if (!isDarkColor(resolve(old))) return
            entry.textContent = color
            changes += "$file: ${entry.getAttribute("name")} $old -> $color"
        }

        // 1. Night colors named like a background. Names like black or gray_900 can be text, so they stay.
        nightDirs.filter { it.resolve("colors.xml").isFile }.forEach { dir ->
            val path = "res/${dir.name}/colors.xml"
            document(path).use { xml ->
                val colors = xml.getElementsByTagName("color")
                for (i in 0 until colors.length) {
                    val entry = colors.item(i) as Element
                    if (BACKGROUND_NAME.containsMatchIn(entry.getAttribute("name"))) repaint(entry, path)
                }
            }
        }

        // 2. Background and surface attributes of dark themes. Only the theme item changes, so a
        //    @color/ it points at keeps its value for light mode.
        valuesDirs.forEach { dir ->
            val night = dir in nightDirs
            listOf("themes.xml", "styles.xml").filter { dir.resolve(it).isFile }.forEach { name ->
                val path = "res/${dir.name}/$name"
                document(path).use { xml ->
                    val styles = xml.getElementsByTagName("style")
                    for (i in 0 until styles.length) {
                        val style = styles.item(i) as Element
                        if (!night && !isDarkStyle(style.getAttribute("name"), style.getAttribute("parent"))) continue
                        val items = style.getElementsByTagName("item")
                        for (j in 0 until items.length) {
                            val item = items.item(j) as Element
                            if (isBackgroundAttribute(item.getAttribute("name"))) repaint(item, path)
                        }
                    }
                }
            }
        }

        if (changes.isEmpty()) {
            logger.info("AMOLED dark theme (universal): no dark backgrounds found, nothing to change")
        } else {
            changes.forEach { logger.info(it) }
            logger.info("AMOLED dark theme (universal): ${changes.size} dark backgrounds set to $color")
        }
    }
}

private val BACKGROUND_NAME = Regex("background|surface|window|bg", RegexOption.IGNORE_CASE)

/** A style that is dark in every mode. Overlays are skipped: a light screen can use a dark one. */
private fun isDarkStyle(name: String, parent: String): Boolean {
    val both = "$name $parent"
    if ("Overlay" in both) return false
    return "Dark" in both || "Night" in both.replace("DayNight", "")
}

private fun isBackgroundAttribute(name: String): Boolean {
    val attribute = name.removePrefix("android:")
    return attribute == "colorBackground" || attribute == "windowBackground" || attribute.startsWith("colorSurface")
}

/** Opaque `#RGB`, `#RRGGBB` or `#FFRRGGBB` with luminance (299R + 587G + 114B) / 1000 under 64. */
private fun isDarkColor(value: String): Boolean {
    if (!value.startsWith("#")) return false
    val hex = value.substring(1).let {
        when (it.length) {
            3 -> it.map { c -> "$c$c" }.joinToString("")
            6 -> it
            8 -> if (it.startsWith("ff", ignoreCase = true)) it.substring(2) else return false
            else -> return false
        }
    }
    val rgb = hex.toIntOrNull(16) ?: return false
    val luminance = (299 * (rgb shr 16 and 0xFF) + 587 * (rgb shr 8 and 0xFF) + 114 * (rgb and 0xFF)) / 1000
    return luminance < 64
}
