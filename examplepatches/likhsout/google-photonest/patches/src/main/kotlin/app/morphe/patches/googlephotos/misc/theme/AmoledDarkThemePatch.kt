package app.morphe.patches.googlephotos.misc.theme

import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.resourcePatch
import app.morphe.patches.shared.compat.AppCompatibilities
import org.w3c.dom.Document
import org.w3c.dom.Element
import java.io.File

private const val AMOLED_BLACK = "#ff000000"
private const val AMOLED_LOW = "#ff121214"
private const val AMOLED_CARD = "#ff18181b"
private const val AMOLED_HIGH = "#ff222226"
private const val AMOLED_HIGHEST = "#ff2a2a2e"

private val darkColorTiers: List<Pair<Set<String>, String>> = listOf(
    setOf("gm3_sys_color_dark_surface_container_highest", "gm3_sys_color_dark_surface_bright", "gm3_sys_color_dynamic_dark_surface_container_highest", "gm3_sys_color_dynamic_dark_surface_bright", "m3_sys_color_dark_surface_container_highest", "m3_sys_color_dark_surface_bright", "m3_sys_color_dynamic_dark_surface_container_highest", "m3_sys_color_dynamic_dark_surface_bright", "sud_glif_edit_text_bg_dark_color", "sud_system_surface_container_highest_dark", "sud_system_surface_bright_dark") to AMOLED_HIGHEST,
    setOf("background_floating_material_dark", "gm3_sys_color_dark_surface_container_high", "gm3_sys_color_dynamic_dark_surface_container_high", "m3_sys_color_dark_surface_container_high", "m3_sys_color_dynamic_dark_surface_container_high", "sud_glif_v3_dialog_background_color_dark", "sud_system_surface_container_high_dark") to AMOLED_HIGH,
    setOf("cardview_dark_background", "color_surface_elevation_plus_two_dark", "gm3_sys_color_dark_surface_container", "gm3_sys_color_dynamic_dark_surface_container", "m3_sys_color_dark_surface_container", "m3_sys_color_dynamic_dark_surface_container", "sud_system_surface_container_dark") to AMOLED_CARD,
    setOf("gm3_sys_color_dark_surface_container_low", "gm3_sys_color_dynamic_dark_surface_container_low", "m3_sys_color_dark_surface_container_low", "m3_sys_color_dynamic_dark_surface_container_low", "sud_system_surface_container_low_dark") to AMOLED_LOW,
    setOf("background_material_dark", "design_dark_default_color_background", "design_dark_default_color_surface", "gm3_legacy_sys_color_dark_background", "gm3_sys_color_dark_background", "gm3_sys_color_dark_surface", "gm3_sys_color_dark_surface_dim", "gm3_sys_color_dark_surface_container_lowest", "gm3_sys_color_dynamic_dark_background", "gm3_sys_color_dynamic_dark_surface", "gm3_sys_color_dynamic_dark_surface_dim", "gm3_sys_color_dynamic_dark_surface_container_lowest", "gm_sys_color_dark_background", "gm_sys_color_dark_surface", "google_dark_default_color_background", "google_dark_default_color_primary", "google_dark_default_color_primary_dark", "google_dark_default_color_primary_variant", "google_dark_default_color_surface", "google_dark_default_color_surface_variant", "m3_sys_color_dark_background", "m3_sys_color_dark_surface", "m3_sys_color_dark_surface_dim", "m3_sys_color_dark_surface_container_lowest", "m3_sys_color_dynamic_dark_background", "m3_sys_color_dynamic_dark_surface", "m3_sys_color_dynamic_dark_surface_dim", "m3_sys_color_dynamic_dark_surface_container_lowest", "settingslib_surface_dark", "sud_color_background_dark", "sud_glif_window_bg_dark_color", "sud_system_background_dark", "sud_system_surface_dark", "sud_system_surface_dim_dark", "sud_system_surface_container_lowest_dark") to AMOLED_BLACK,
)

private val nightColorTiers: List<Pair<Set<String>, String>> = listOf(
    setOf("colorSurfaceContainerHighest", "colorSurfaceBright", "photos_daynight_white_elevation_12dp", "settingslib_materialColorSurfaceContainerHighest") to AMOLED_HIGHEST,
    setOf("colorSurfaceContainerHigh", "colorBackgroundFloating", "photos_daynight_white_elevation_8dp", "settingslib_materialColorSurfaceContainerHigh") to AMOLED_HIGH,
    setOf("colorSurfaceContainer", "photosSurface2", "photos_daynight_white_elevation_3dp", "settingslib_materialColorSurfaceContainer", "settingslib_materialColorSurfaceVariant") to AMOLED_CARD,
    setOf("colorSurfaceContainerLow", "photos_daynight_white_elevation_1dp") to AMOLED_LOW,
    setOf("material_grey_white_1000", "photos_daynight_white", "photos_pager_background_daynight_white", "photos_photoeditor_background_daynight_white", "photos_printingskus_common_ui_education_splash_background", "photos_printingskus_editing_background", "photos_printingskus_storefront_config_contentrow_alpha50", "photos_theme_activity_background", "photos_theme_bottom_nav_background", "colorSurface", "colorSurfaceDim", "colorSurfaceContainerLowest", "sud_system_background_surface", "sud_system_surface") to AMOLED_BLACK,
)

private val neutralDarkSurfaceRgb = setOf("0e0e0e", "121212", "131313", "131314", "1b1b1b", "1e1f20", "1f1f1f", "202124", "28292c", "282a2c", "2a2a2a", "2d2e30", "303030", "303134", "333537", "343434", "353639", "37393b", "3b3b3e", "3c4043", "424242")
private val ignoredColorNameParts = listOf("accent", "alert", "border", "button", "disabled", "divider", "error", "foreground", "gradient", "hairline", "icon", "inverse", "label", "on_", "outline", "primary_container", "progress", "secondary_container", "stroke", "tertiary_container", "text", "tint", "warning", "translucent", "transparent")
private val excludedThemeKeywords = listOf("bottomsheet", "bottomdialog", "dialog", "translucent", "transparent", "expander", "floating", "sheet", "snackbar", "particle", "chipactivity")
private val intermediateBaseThemes = setOf("base.theme.photos.daynight", "base.theme.photos.deprecated", "base.theme.photos.deprecated.actionbar", "base.theme.photos.deprecated.notitle", "theme.photos.deprecated", "theme.photos.deprecated.actionbar", "theme.photos.deprecated.notitle", "base.theme.photos.dialog.daynight")
private val protectedTranslucentThemes = mapOf("Base.Theme.Photos.Expander" to "Theme.Photos.Deprecated.ActionBar", "Theme.Photos.Expander" to "Base.Theme.Photos.Expander", "NativeSharesheetChipActivityExpander" to "Theme.Photos.Expander")
private val translucentStyleItems = mapOf("android:windowBackground" to "@android:color/transparent", "android:colorBackground" to "@android:color/transparent", "android:statusBarColor" to "@android:color/transparent", "android:navigationBarColor" to "@android:color/transparent", "android:windowIsTranslucent" to "true", "android:backgroundDimEnabled" to "true")

private val amoledStyleItems = mapOf(
    "android:colorBackground" to AMOLED_BLACK, "android:navigationBarColor" to AMOLED_BLACK, "android:statusBarColor" to AMOLED_BLACK,
    "android:windowBackground" to AMOLED_BLACK, "android:windowLightNavigationBar" to "false", "android:windowLightStatusBar" to "false",
    "colorSurface" to AMOLED_BLACK, "colorSurfaceDim" to AMOLED_BLACK, "colorSurfaceContainerLowest" to AMOLED_BLACK,
    "colorSurfaceContainerLow" to AMOLED_LOW, "colorSurfaceContainer" to AMOLED_CARD, "colorSurfaceContainerHigh" to AMOLED_HIGH,
    "colorSurfaceContainerHighest" to AMOLED_HIGHEST, "colorSurfaceBright" to AMOLED_HIGHEST, "colorBackgroundFloating" to AMOLED_HIGH,
    "photosSurface2" to AMOLED_CARD,
)
private val themedTransparentStyleItems = amoledStyleItems + mapOf("android:windowIsTranslucent" to "false", "android:backgroundDimEnabled" to "false", "android:statusBarColor" to "@android:color/transparent")
private val mc3DarkSchemeItems = mapOf(
    "mc3_background" to AMOLED_BLACK, "mc3_surface" to AMOLED_BLACK, "mc3_surface_dim" to AMOLED_BLACK, "mc3_surface_container_lowest" to AMOLED_BLACK,
    "mc3_surface_container_low" to AMOLED_LOW, "mc3_surface_container" to AMOLED_CARD, "mc3_surface_container_high" to AMOLED_HIGH,
    "mc3_surface_container_highest" to AMOLED_HIGHEST, "mc3_surface_bright" to AMOLED_HIGHEST,
)
private val systemDarkValTokens = listOf("system_background_dark", "system_surface_dark", "system_surface_dim_dark", "system_neutral1_900", "system_neutral1_1000", "system_neutral2_900", "system_neutral2_1000")
private val surfaceNameHints = listOf("background", "surface", "container", "canvas", "panel", "sheet", "bar", "card", "dialog")
private val darkThemeValueHints = listOf("design_dark", "gm3_dark", "gm3_sys_color_dark", "gm_sys_color_dark", "m3_sys_color_dark", "photos_daynight_white", "system_background_dark", "system_surface_dark", "gm3_sys_color_dynamic_dark", "m3_sys_color_dynamic_dark")

@Suppress("unused")
val amoledDarkThemePatch = resourcePatch(
    name = "AMOLED dark theme",
    description = "Makes Google Photos dark surfaces true black while keeping light mode untouched.",
    default = true,
) {
    compatibleWith(AppCompatibilities.GOOGLE_PHOTOS)

    execute {
        decode("res/values-night*", "res/values/colors*.xml", "res/values/styles*.xml", "res/values/themes*.xml", "res/values-v*/colors*.xml", "res/values-v*/styles*.xml", "res/values-v*/themes*.xml")
        val resDir = get("res")
        if (!resDir.isDirectory) throw PatchException("Decoded res directory was not found.")

        var changed = 0
        val injectedNightQualifiers = mutableSetOf<String>()
        resDir.walkTopDown()
            .onEnter { dir -> dir == resDir || dir.name.startsWith("values", ignoreCase = true) }
            .filter { file ->
                file.isValuesXml() && (file.isNightValuesXml() || file.name.startsWith("color", ignoreCase = true) || file.name.startsWith("style", ignoreCase = true) || file.name.startsWith("theme", ignoreCase = true))
            }
            .forEach { file ->
                val src = file.readText()
                if (!src.contains("<color") && !src.contains("<style")) return@forEach
                val isNight = file.isNightValuesXml()
                val isStyle = file.name.startsWith("style", ignoreCase = true) || file.name.startsWith("theme", ignoreCase = true)
                document("res/${file.relativeTo(resDir).invariantSeparatorsPath}").use { doc ->
                    changed += doc.blackenAmoledColors(isNight) + doc.forceAmoledThemeItems(isNight)
                    if (isNight && isStyle && injectedNightQualifiers.add(file.parentFile?.name.orEmpty())) {
                        changed += doc.ensureProtectedTranslucentThemes()
                    }
                }
            }
        if (changed == 0) throw PatchException("No Google Photos AMOLED theme resources were patched.")
    }
}

private fun Document.blackenAmoledColors(isNight: Boolean): Int {
    var changed = 0
    val colors = getElementsByTagName("color")
    for (i in 0 until colors.length) {
        val c = colors.item(i) as? Element ?: continue
        val repl = getAmoledReplacementColor(c.getAttribute("name"), isNight, c.textContent) ?: continue
        if (c.textContent != repl) { c.textContent = repl; changed++ }
    }
    return changed
}

private fun Document.forceAmoledThemeItems(isNight: Boolean): Int {
    var changed = 0
    val styles = getElementsByTagName("style")
    for (i in 0 until styles.length) {
        val style = styles.item(i) as? Element ?: continue
        val items = when {
            style.getAttribute("name") == "mc3_dark_scheme" -> mc3DarkSchemeItems
            style.getAttribute("name").equals("Theme.Photos.ThemedTransparent", ignoreCase = true) -> if (isNight) themedTransparentStyleItems else null
            style.isAmoledTargetThemeStyle(isNight) -> amoledStyleItems
            else -> null
        } ?: continue
        items.forEach { (k, v) -> style.ensureStyleItem(this, k, v)?.let { changed++ } }
    }
    return changed
}

private fun tierColorByName(nameLower: String, includeFloating: Boolean): String = when {
    "container_highest" in nameLower || "bright" in nameLower -> AMOLED_HIGHEST
    "container_high" in nameLower || "dialog" in nameLower || (includeFloating && "floating" in nameLower) -> AMOLED_HIGH
    "container_low" in nameLower -> AMOLED_LOW
    "container" in nameLower || "card" in nameLower -> AMOLED_CARD
    else -> AMOLED_BLACK
}

private fun getAmoledReplacementColor(colorName: String, isNightFile: Boolean, value: String): String? {
    val nameLower = colorName.lowercase()
    if (ignoredColorNameParts.any(nameLower::contains)) return null
    if (!isNightFile && "dark" !in nameLower) return null
    darkColorTiers.firstOrNull { (keys, _) -> nameLower in keys }?.let { return it.second }
    if (isNightFile) nightColorTiers.firstOrNull { (keys, _) -> nameLower in keys }?.let { return it.second }

    val valLower = value.lowercase().trim()
    when {
        "system_surface_container_highest" in valLower || "system_surface_bright" in valLower -> return AMOLED_HIGHEST
        "system_surface_container_high" in valLower -> return AMOLED_HIGH
        "system_surface_container_low" in valLower -> return AMOLED_LOW
        "system_surface_container_lowest" in valLower -> return AMOLED_BLACK
        "system_surface_container" in valLower -> return AMOLED_CARD
        systemDarkValTokens.any(valLower::contains) -> return tierColorByName(nameLower, includeFloating = false)
    }
    return if (surfaceNameHints.any(nameLower::contains) && value.amoledRgb() in neutralDarkSurfaceRgb) {
        tierColorByName(nameLower, includeFloating = true)
    } else null
}

private fun Element.isAmoledTargetThemeStyle(isNightFile: Boolean): Boolean {
    val name = getAttribute("name").lowercase()
    val parent = getAttribute("parent").lowercase()
    if (("light" in name && "dark" !in name && "daynight" !in name) || ("light" in parent && "dark" !in parent && "daynight" !in parent)) return false
    if (listOf("widget.", "textappearance.", "animation.").any { name.startsWith(it) || parent.startsWith("@android:style/${it.removeSuffix(".")}") || parent.startsWith("@style/$it") }) return false
    if (listOf("themeoverlay.", "base.themeoverlay.").any { name.startsWith(it) || parent.startsWith("@style/$it") }) return false
    if (intermediateBaseThemes.any { name == it || name.startsWith("$it.") }) return false

    val isThemedTransparent = "themedtransparent" in name || "themedtransparent" in parent
    if (!isThemedTransparent && (excludedThemeKeywords.any { it in name || it in parent } || hasTranslucentOrFloatingAttribute())) return false

    return if (isNightFile) {
        listOf("dark", "daynight", "theme.photos", "base.theme.photos").any { it in name || it in parent } || hasDarkThemeItem()
    } else {
        ("dark" in name || "dark" in parent) && ("daynight" !in name && "daynight" !in parent) && hasDarkThemeItem()
    }
}

private fun Element.hasTranslucentOrFloatingAttribute(): Boolean = styleItems().any { item ->
    val n = item.getAttribute("name")
    val v = item.textContent.lowercase().trim()
    (n == "android:windowIsTranslucent" && v == "true") ||
        (n == "android:windowIsFloating" && v == "true") ||
        (n == "android:windowBackground" && ("transparent" in v || v == "@null" || v == "#00000000"))
}

private fun Element.hasDarkThemeItem(): Boolean = styleItems().any { item ->
    darkThemeValueHints.any(item.textContent.lowercase()::contains)
}

private fun Element.styleItems(): Sequence<Element> = (0 until childNodes.length).asSequence()
    .mapNotNull { childNodes.item(it) as? Element }
    .filter { it.tagName == "item" }

private fun Element.ensureStyleItem(doc: Document, name: String, value: String): Boolean? {
    styleItems().firstOrNull { it.getAttribute("name") == name }?.let { item ->
        if (item.textContent == value) return null
        item.textContent = value
        return true
    }
    appendChild(
        doc.createElement("item").apply {
            setAttribute("name", name)
            textContent = value
        },
    )
    return true
}

private fun Document.ensureProtectedTranslucentThemes(): Int {
    val resources = documentElement ?: return 0
    var changed = 0
    val styleMap = (0 until getElementsByTagName("style").length).asSequence()
        .mapNotNull { getElementsByTagName("style").item(it) as? Element }
        .associateBy { it.getAttribute("name") }
    protectedTranslucentThemes.forEach { (styleName, parentName) ->
        val style = styleMap[styleName] ?: createElement("style").apply {
            setAttribute("name", styleName)
            setAttribute("parent", "@style/$parentName")
            resources.appendChild(this)
            changed++
        }
        translucentStyleItems.forEach { (k, v) -> if (style.ensureStyleItem(this, k, v) != null) changed++ }
    }
    return changed
}

private fun String.amoledRgb(): String = trim().removePrefix("#").lowercase().let { if (it.length == 8 && it.startsWith("ff")) it.substring(2) else it }
private fun File.isValuesXml(): Boolean = isFile && extension.equals("xml", ignoreCase = true) && parentFile?.name?.let { it == "values" || it.startsWith("values-") } == true
private fun File.isNightValuesXml(): Boolean = parentFile?.name?.let { it == "values-night" || it.startsWith("values-night-") } == true
