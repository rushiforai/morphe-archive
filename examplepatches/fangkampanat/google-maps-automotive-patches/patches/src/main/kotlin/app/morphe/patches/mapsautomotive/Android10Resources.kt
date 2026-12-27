package app.morphe.patches.mapsautomotive

import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.ResourcePatchContext
import org.w3c.dom.Document
import org.w3c.dom.Element
import java.io.File
import java.util.logging.Logger

private const val START_SCREEN_ICON = "android:windowSplashScreenAnimatedIcon"
private const val SYSTEM_PALETTE = "@android:color/system_"
private val SYSTEM_TONE = Regex("(accent|neutral)[123]_(\\d+)")
private val DAY_AND_NIGHT = listOf("values", "values-night")
private val resourceLogger = Logger.getLogger("app.morphe.patches.mapsautomotive.Android10Resources")

/**
 * What Maps' resources lack for Android 10 and 11, since Maps is built for Android 12L. Each change applies
 * below API 31; from there Google's version stays, moved to a folder for API 31.
 * [theme] is the theme of the Maps screen.
 */
internal fun ResourcePatchContext.restoreAndroid10Resources(theme: String) {
    restoreStartScreen(theme)
    replaceSystemPalette()
}

/**
 * The logo while Maps starts. From Android 12 the system draws it from the theme's icon. Android 10 and 11 show the
 * theme's window background there, so [theme] gets the same drawing as its background.
 */
private fun ResourcePatchContext.restoreStartScreen(theme: String) {
    val name = theme.removePrefix("@style/")

    // The theme's base style has the icon, and its parent is the theme without a start screen.
    val (parent, icon) = document("res/values/styles.xml").use { styles ->
        val base = styles.style(styles.style(name).getAttribute("parent").removePrefix("@style/"))
        val icon = base.directChildren("item").singleOrNull { it.getAttribute("name") == START_SCREEN_ICON }
            ?: throw PatchException("$theme has no $START_SCREEN_ICON")
        base.getAttribute("parent") to icon.textContent
    }

    DAY_AND_NIGHT.forEach { folder ->
        document("res/$folder/styles.xml").use { styles ->
            val style = styles.style(name)
            val items = style.directChildren("item")
            android12File(folder, "styles.xml").writeResources(
                listOf("<style name=\"$name\" parent=\"${style.getAttribute("parent")}\">") +
                    items.map { "    <item name=\"${it.getAttribute("name")}\">${it.reference()}</item>" } + "</style>",
            )

            items.forEach { style.removeChild(it) }
            style.setAttribute("parent", parent)
            style.appendChild(
                styles.createElement("item").apply {
                    setAttribute("name", "android:windowBackground")
                    textContent = icon
                },
            )
        }
    }
    resourceLogger.info("$theme shows $icon as its window background below API 31")
}

/**
 * Colours from the system palette, which Android has from 12 on. Google's survey screens use them, and a missing one
 * stops the app. Below API 31 they take the same tone of Maps' own blue and grey.
 */
private fun ResourcePatchContext.replaceSystemPalette() {
    val own = document("res/values/colors.xml").use { colors ->
        colors.documentElement.directChildren("color").mapTo(mutableSetOf()) { it.getAttribute("name") }
    }
    val replaced = DAY_AND_NIGHT.map { folder ->
        document("res/$folder/colors.xml").use { colors ->
            val system = colors.documentElement.directChildren("color").filter { it.textContent.startsWith(SYSTEM_PALETTE) }
            if (system.isEmpty()) throw PatchException("res/$folder/colors.xml has no $SYSTEM_PALETTE colour")
            android12File(folder, "colors.xml").writeResources(
                system.map { "<color name=\"${it.getAttribute("name")}\">${it.reference()}</color>" },
            )

            system.forEach { color ->
                val (palette, tone) = SYSTEM_TONE.matchEntire(color.textContent.removePrefix(SYSTEM_PALETTE))?.destructured
                    ?: throw PatchException("${color.getAttribute("name")}: unknown system colour ${color.textContent}")
                val replacement = when {
                    tone.toInt() <= 10 -> "google_white"
                    palette == "accent" -> "google_blue$tone"
                    else -> "google_grey$tone"
                }
                if (replacement !in own) throw PatchException("Maps has no colour $replacement for ${color.textContent}")
                color.textContent = "@color/$replacement"
            }
            system.size
        }
    }
    resourceLogger.info("${replaced.sum()} colours of the system palette replaced below API 31")
}

private fun Document.style(name: String): Element =
    documentElement.directChildren("style").singleOrNull { it.getAttribute("name") == name }
        ?: throw PatchException("Expected one style $name")

private fun Element.reference(): String = textContent.also {
    if (!it.matches(Regex("[@?][\\w:./]+"))) throw PatchException("${getAttribute("name")} is not a reference: '$it'")
}

private fun ResourcePatchContext.android12File(folder: String, name: String): File {
    val path = "res/$folder-v31/$name"
    if (listDecodableFiles(path).isNotEmpty()) throw PatchException("$path is already present")
    return get(path, false).also { it.parentFile.mkdirs() }
}

private fun File.writeResources(lines: List<String>) = writeText(
    (listOf("""<?xml version="1.0" encoding="utf-8"?>""", "<resources>") + lines.map { "    $it" } + "</resources>\n")
        .joinToString("\n"),
)
