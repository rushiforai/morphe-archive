package app.template.patches.eyecon.ui

import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.resourcePatch
import app.template.patches.shared.Constants.COMPATIBILITY_EYECON
import org.w3c.dom.Element

private const val STYLES = "res/values/styles.xml"
private const val BASE_DARK = "EyeconBaseDarkTheme"
private const val APP_DARK = "EyeconAppDarkTheme"
private const val IMAGE_BACKGROUND = "EyeconBaseDarkTheme.ImageAsBackground"
private const val IMAGE_BACKGROUND_TRANSPARENT = "EyeconBaseDarkTheme.ImageAsBackground.TransparentBackground"

// The page, bar and dialer backgrounds of the default dark theme (theme_id 2) and the value each has in
// the stock app. Cards, popups and inputs (bg_03, bar_bg, popup_bg, input_bg, info_block_bg) are lighter
// greys on purpose and stay as they are.
private val DARK_BACKGROUNDS = mapOf(
    "bg_00" to "#060f1b",
    "b00" to "#060f1b",
    "bg_05" to "#060f1b",
    "b02" to "#07111e",
    "activitys_bg" to "@color/darker_060F1B",
    "bg_01" to "#19232f",
    "bg_04" to "#19232f",
    "dialer_bg" to "#19232f",
)

private const val APP_DARK_TRANSPARENT = "EyeconAppDarkTheme.TransparentBackground"
private const val DARK_GREEN_TRANSPARENT = "EyeconDarkGreenTheme.TransparentBackground"

// The styles that inherit from the default dark theme and must not turn black. The wallpaper themes and
// the transparent variant of Dark green build on it and set only some of these backgrounds themselves;
// the rest are given their stock values back there. Everything below them inherits those values.
// EyeconAppDarkTheme.TransparentBackground is the transparent variant of the default dark theme and does
// turn black. The value is whether the style keeps the transparent activity background it inherits from
// EyeconAppDarkTheme.TransparentBackground (the plain wallpaper theme has no such override).
private val RESTORED_STYLES = mapOf(
    IMAGE_BACKGROUND to false,
    IMAGE_BACKGROUND_TRANSPARENT to true,
    DARK_GREEN_TRANSPARENT to true,
)

/** The parent of a style: its parent attribute, or the part of its name before the last dot when there is none. */
private fun Element.parentName(): String? =
    if (hasAttribute("parent")) getAttribute("parent").removePrefix("@style/").ifEmpty { null }
    else getAttribute("name").substringBeforeLast('.', "").ifEmpty { null }

private fun Element.styleItems(): Map<String, Element> {
    val items = getElementsByTagName("item")
    return (0 until items.length).map { items.item(it) as Element }.associateBy { it.getAttribute("name") }
}

private fun Element.addItem(name: String, value: String) {
    appendChild(ownerDocument.createElement("item").apply {
        setAttribute("name", name)
        textContent = value
    })
}

@Suppress("unused")
val amoledBlackPatch = resourcePatch(
    name = "AMOLED black",
    description = "Makes the dark theme pure black on OLED screens.",
    default = false,
) {
    compatibleWith(COMPATIBILITY_EYECON)

    execute {
        decode(STYLES)
        document(STYLES).use { doc ->
            val all = doc.getElementsByTagName("style")
            val styles = (0 until all.length).map { all.item(it) as Element }
                .groupBy { it.getAttribute("name") }
            fun style(name: String) = styles[name]?.singleOrNull()
                ?: throw PatchException("$STYLES: style $name not found exactly once")

            // The stock values must still be there, so a theme rework fails the patch.
            val base = style(BASE_DARK).styleItems()
            for ((name, stock) in DARK_BACKGROUNDS) {
                val value = base[name]?.textContent?.trim()
                if (value != stock) throw PatchException("$STYLES: $BASE_DARK $name is $value, expected $stock")
            }
            if (base["theme_id"]?.textContent?.trim() != "2") throw PatchException("$STYLES: $BASE_DARK is not theme 2")

            // The styles that inherit from the default dark theme must be exactly the expected ones, so a
            // new theme built on it fails the patch instead of silently turning black.
            val childrenOf = styles.values.flatMap { it }.groupBy { it.parentName() }
                .mapValues { (_, list) -> list.map { it.getAttribute("name") }.toSet() }
            val appDarkChildren = childrenOf[APP_DARK].orEmpty()
            val transparentChildren = childrenOf[APP_DARK_TRANSPARENT].orEmpty()
            if (appDarkChildren != setOf(APP_DARK_TRANSPARENT, IMAGE_BACKGROUND)) {
                throw PatchException("$STYLES: $APP_DARK has the children $appDarkChildren")
            }
            if (transparentChildren != setOf(IMAGE_BACKGROUND_TRANSPARENT, DARK_GREEN_TRANSPARENT)) {
                throw PatchException("$STYLES: $APP_DARK_TRANSPARENT has the children $transparentChildren")
            }

            // EyeconAppDarkTheme (the default dark theme) is an empty style on top of the base theme.
            val appDark = style(APP_DARK)
            if (appDark.styleItems().isNotEmpty()) throw PatchException("$STYLES: $APP_DARK is not empty any more")
            DARK_BACKGROUNDS.keys.forEach { appDark.addItem(it, "#000000") }

            // Give the restored styles (and so everything below them) the stock values back, except for
            // what they set themselves.
            for ((name, keepsTransparentActivity) in RESTORED_STYLES) {
                val restored = style(name)
                val own = restored.styleItems().keys
                for ((attribute, stock) in DARK_BACKGROUNDS) {
                    if (attribute in own) continue
                    if (keepsTransparentActivity && attribute == "activitys_bg") continue
                    restored.addItem(attribute, stock)
                }
            }
        }
    }
}
