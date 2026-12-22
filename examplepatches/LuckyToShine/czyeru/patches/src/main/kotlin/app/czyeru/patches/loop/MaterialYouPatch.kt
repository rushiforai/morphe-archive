package app.czyeru.patches.loop

import app.czyeru.patches.shared.Constants.COMPATIBILITY_LOOP_HABIT_TRACKER
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.resourcePatch
import org.w3c.dom.Element

/**
 * Loop's themes as written in res/values/styles.xml of Loop 2.3.2 (uhabits-android), with the items this patch
 * gives wallpaper colors on Android 12+. AndroidThemeSwitcher sets AppBaseTheme, AppBaseThemeDark or
 * AppBaseThemeDark.PureBlack; PureBlack keeps its own black items, so pure black still wins over these.
 * Habit colors (the palette arrays) are the user's choice, so they stay.
 */
private val THEME_COLORS = mapOf(
    "AppBaseTheme" to mapOf(
        "colorPrimary" to "accent1_600",
        "colorPrimaryDark" to "accent1_700",
        "aboutScreenColor" to "accent1_600",
        "windowBackgroundColor" to "neutral1_50",
        "headerBackgroundColor" to "neutral2_100",
        "highlightedBackgroundColor" to "neutral2_50",
        "cardBgColor" to "neutral1_10",
        "actionModeBackground" to "accent1_700",
    ),
    "AppBaseThemeDark" to mapOf(
        "colorPrimary" to "neutral1_900",
        "aboutScreenColor" to "accent1_200",
        "windowBackgroundColor" to "neutral1_900",
        "headerBackgroundColor" to "neutral1_900",
        "highlightedBackgroundColor" to "neutral2_800",
        "cardBgColor" to "neutral1_800",
        "contrast0" to "neutral1_900",
        "contrast20" to "neutral2_800",
        "actionModeBackground" to "neutral2_800",
    ),
)

/** Habit list cards are drawn by these layer lists; the last layer is the card's face. */
private val CARD_FACES = mapOf(
    "card_light_background" to "neutral1_10",
    "card_dark_background" to "neutral1_800",
)

private const val EMPTY_VALUES = "<?xml version=\"1.0\" encoding=\"utf-8\"?>\n<resources>\n</resources>\n"

private fun Element.childElements(tag: String) = getElementsByTagName(tag).let { nodes ->
    (0 until nodes.length).map { nodes.item(it) as Element }
}

private fun Element.setItem(name: String, value: String) {
    val item = childElements("item").firstOrNull { it.getAttribute("name") == name }
        ?: ownerDocument.createElement("item").also {
            it.setAttribute("name", name)
            appendChild(it)
        }
    item.textContent = value
}

@Suppress("unused")
val materialYouPatch = resourcePatch(
    name = "Material You",
    description = "Uses your wallpaper colors on Android 12 and newer for the toolbar, backgrounds and habit " +
        "cards. Habit colors don't change, and pure black dark mode stays black. Older Android versions " +
        "keep the stock colors.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_LOOP_HABIT_TRACKER)

    execute {
        // A style in values-v31 replaces the whole style on Android 12+, so each theme is copied in full first.
        val base = mutableMapOf<String, Element>()
        document("res/values/styles.xml").use { doc ->
            doc.documentElement.childElements("style")
                .filter { it.getAttribute("name") in THEME_COLORS }
                .forEach { base[it.getAttribute("name")] = it.cloneNode(true) as Element }
        }
        if (base.size != THEME_COLORS.size) {
            throw PatchException("Expected AppBaseTheme and AppBaseThemeDark in res/values/styles.xml, found ${base.keys}.")
        }

        val v31 = "res/values-v31/styles.xml"
        if (!get(v31, false).exists()) get(v31).apply { parentFile.mkdirs(); writeText(EMPTY_VALUES) }
        document(v31).use { doc ->
            val root = doc.documentElement
            THEME_COLORS.forEach { (name, colors) ->
                root.childElements("style").filter { it.getAttribute("name") == name }.forEach { root.removeChild(it) }
                val style = doc.importNode(base.getValue(name), true) as Element
                colors.forEach { (attr, tone) -> style.setItem(attr, "@android:color/system_$tone") }
                root.appendChild(style)
            }
        }

        // The card drawables use fixed colors, so Android 12+ gets copies that read the wallpaper palette.
        CARD_FACES.forEach { (drawable, tone) ->
            val source = get("res/drawable/$drawable.xml", false)
            if (!source.exists()) throw PatchException("res/drawable/$drawable.xml not found.")
            val target = get("res/drawable-v31/$drawable.xml")
            target.parentFile.mkdirs()
            source.copyTo(target, overwrite = true)
            document("res/drawable-v31/$drawable.xml").use { doc ->
                val solids = doc.documentElement.childElements("solid")
                if (solids.isEmpty()) throw PatchException("$drawable has no solid color.")
                solids.last().setAttribute("android:color", "@android:color/system_$tone")
            }
        }
    }
}
