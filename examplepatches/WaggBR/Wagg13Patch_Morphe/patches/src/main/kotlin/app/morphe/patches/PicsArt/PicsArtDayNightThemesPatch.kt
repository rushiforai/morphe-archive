package app.morphe.patches.picsart

import app.morphe.patcher.patch.resourcePatch
import org.w3c.dom.Element

/**
 * Picsart's activity themes (PicsartAppTheme.Light.*, PicsartAppTheme.Material.Light.*)
 * inherit from the *Light* AppCompat/MaterialComponents themes, so they never switch
 * to dark text/surfaces at night, and they hard-code white for window/background/primary.
 * Result with only "Enable dark mode": white home/profile screens and black-on-black
 * texts in Settings.
 *
 * This patch (1) points the app-defined themes at the DayNight parents that already
 * exist in the APK and (2) replaces the hard-coded white with @color/background, which
 * is #FFFFFFFF in the day and the dark background at night.
 */

// Only parents that have a DayNight counterpart inside the APK.
private val LIGHT_TO_DAYNIGHT = mapOf(
    "Theme.AppCompat.Light" to "Theme.AppCompat.DayNight",
    "Theme.AppCompat.Light.NoActionBar" to "Theme.AppCompat.DayNight.NoActionBar",
    "Theme.AppCompat.Light.Dialog.Alert" to "Theme.AppCompat.DayNight.Dialog.Alert",
    "Theme.MaterialComponents.Light" to "Theme.MaterialComponents.DayNight",
    "Theme.MaterialComponents.Light.NoActionBar" to "Theme.MaterialComponents.DayNight.NoActionBar",
    "Theme.MaterialComponents.Light.BottomSheetDialog" to "Theme.MaterialComponents.DayNight.BottomSheetDialog",
)

// Library styles (the DayNight ones themselves point at Light for the day config): never touch.
private val LIBRARY_STYLE_PREFIXES = listOf(
    "Theme.", "Base.", "Platform.", "ThemeOverlay", "Widget.", "TextAppearance", "ShapeAppearance",
)

private val HARDCODED_WHITE = setOf(
    "@color/white",
    "@color/color_white",
    "@color/lightBackgroundMain",
    "@color/light_background",
    "@color/light_canvas",
    "@color/light_gray",
    "#ffffff",
    "#ffffffff",
)
private val THEME_ITEMS_TO_FIX = setOf("android:windowBackground", "android:colorBackground", "colorPrimary")
private val THEME_BACKGROUND_ITEMS = setOf("android:windowBackground", "android:colorBackground")
private const val NIGHT_AWARE_BACKGROUND = "@color/background"

// Search text styles keep day-only text colors with no night variant (theme2 A.4.3).
private val SEARCH_TEXT_COLOR_FIXES = mapOf(
    "SearchEditTextStyle" to ("@color/black_22" to "@color/light_title"),
    "searchViewEditTextStyle" to ("@color/gray_5e" to "@color/light_typography"),
)

// Sem `name`: dependência interna de "Enable dark mode". Esconde da seleção mas mantém o
// comportamento (AGENTS.md, "Patch selection").
@Suppress("unused")
val picsartDayNightThemesPatch = resourcePatch {
    compatibleWith(COMPATIBILITY_PICSART)

    execute {
        decode("res/**")
        val resDir = get("res")

        resDir.listFiles { file -> file.isDirectory && file.name.startsWith("values") }
            ?.forEach { dir ->
                if (!dir.resolve("styles.xml").isFile) return@forEach

                document("res/${dir.name}/styles.xml").use { doc ->
                    val styles = doc.getElementsByTagName("style")
                    for (i in 0 until styles.length) {
                        val style = styles.item(i) as? Element ?: continue
                        val name = style.getAttribute("name")
                        if (LIBRARY_STYLE_PREFIXES.any { name.startsWith(it) }) continue

                        // 1) Light -> DayNight parent.
                        val parent = style.getAttribute("parent")
                        val bareParent = parent.removePrefix("@style/")
                        LIGHT_TO_DAYNIGHT[bareParent]?.let { daynight ->
                            style.setAttribute("parent", parent.replace(bareParent, daynight))
                        }

                        // 2) Search text styles: day-only textColor -> AMOLED-forced light token.
                        SEARCH_TEXT_COLOR_FIXES[name]?.let { (oldValue, newValue) ->
                            val item = style.childNodes.let { nodes ->
                                (0 until nodes.length)
                                    .mapNotNull { nodes.item(it) as? Element }
                                    .firstOrNull {
                                        it.tagName == "item" && it.getAttribute("name") == "android:textColor"
                                    }
                            }
                            check(item != null && item.textContent.trim() == oldValue) {
                                "PicsArt: $name android:textColor $oldValue not found"
                            }
                            item.textContent = newValue
                        }

                        // 3) Hard-coded white -> night-aware background, and make the
                        // app theme family declare its window background explicitly.
                        if (!name.startsWith("PicsartAppTheme")) continue
                        THEME_ITEMS_TO_FIX.forEach { itemName ->
                            val item = style.childNodes.let { nodes ->
                                (0 until nodes.length)
                                    .mapNotNull { nodes.item(it) as? Element }
                                    .firstOrNull {
                                        it.tagName == "item" && it.getAttribute("name") == itemName
                                    }
                            }
                            if (item == null) {
                                if (itemName in THEME_BACKGROUND_ITEMS) {
                                    style.appendChild(
                                        doc.createElement("item").apply {
                                            setAttribute("name", itemName)
                                            textContent = NIGHT_AWARE_BACKGROUND
                                        },
                                    )
                                }
                            } else if (item.textContent.trim().lowercase() in HARDCODED_WHITE) {
                                item.textContent = NIGHT_AWARE_BACKGROUND
                            }
                        }
                    }
                }
            }
    }
}
