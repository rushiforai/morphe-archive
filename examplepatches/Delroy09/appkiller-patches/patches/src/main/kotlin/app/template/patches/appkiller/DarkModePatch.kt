package app.template.patches.appkiller

import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.ResourcePatchContext
import app.morphe.patcher.patch.resourcePatch
import app.morphe.patcher.patch.stringOption
import app.morphe.patcher.resource.ResourceType
import app.template.patches.shared.Constants.COMPATIBILITY_APP_KILLER
import org.w3c.dom.Document
import org.w3c.dom.Element

private const val darkRamGauge = "res/drawable/dark_ram_gauge.xml"
private const val ramGaugeProgress = "res/drawable/ram_gauge_progress.xml"

private val darkModeLayouts = listOf(
    "activity_home.xml",
    "activity_help_intro.xml",
    "activity_launcher.xml",
    "activity_close_running_apps.xml",
    "activity_app_manager.xml",
    "activity_app_info.xml",
    "activity_white_list.xml",
    "activity_result.xml",
    "mainlayout.xml",
    "adapter_app_manager.xml",
    "dialog_clean_phone.xml",
    "dialog_loading.xml",
    "dialog_permission.xml",
    "dialog_pro.xml",
    "dialog_rate_us_guide.xml",
    "view_filter_menu.xml",
    "view_help.xml",
    "view_title.xml",
    "view_admob_ad_unified1.xml",
    "view_admob_ad_unified_big.xml",
)

@Suppress("unused")
val darkModePatch = resourcePatch(
    name = "Dark mode & Material You",
    description = "Applies a dark theme with dynamic Android 12+ colors or AMOLED surfaces.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_APP_KILLER)

    val themeMode by stringOption(
        key = "themeMode",
        default = "material_you",
        values = mapOf(
            "Material You (Dynamic)" to "material_you",
            "AMOLED Dark" to "amoled",
        ),
        title = "Theme mode",
        description = "Choose wallpaper-based Material You colors or a pure black AMOLED theme.",
        required = true,
    )

    execute {
        val selectedTheme = themeMode
            ?: throw PatchException("The themeMode option must have a value.")
        if (selectedTheme != "material_you" && selectedTheme != "amoled") {
            throw PatchException("Unsupported themeMode option: $selectedTheme")
        }

        val amoled = selectedTheme == "amoled"
        val baseColors = mapOf(
            "pure_black" to "#000000",
            "dark_surface" to if (amoled) "#000000" else "#121413",
            "dark_surface_elevated" to "#121413",
            "card_surface" to "#171A18",
            "surface_border" to "#222724",
            "ram_track" to "#172B23",
            "text_primary" to "#E4E7E5",
            "text_secondary" to "#9BA39E",
            "text_black" to "#E4E7E5",
            "text_gray" to "#9BA39E",
            "white" to "#E4E7E5",
            "colorPrimary" to "#10B981",
            "colorPrimaryDark" to "#00B875",
            "colorAccent" to "#00B875",
            "material_you_accent" to "#10B981",
        )
        val android12Colors = if (amoled) {
            mapOf(
                "pure_black" to "#000000",
                "dark_surface" to "#000000",
                "dark_surface_elevated" to "#121413",
                "card_surface" to "#171A18",
                "surface_border" to "#222724",
                "ram_track" to "#172B23",
                "text_primary" to "#E4E7E5",
                "text_secondary" to "#9BA39E",
                "text_black" to "#E4E7E5",
                "text_gray" to "#9BA39E",
                "white" to "#E4E7E5",
                "colorPrimary" to "#10B981",
                "colorPrimaryDark" to "#00B875",
                "colorAccent" to "#00B875",
                "material_you_accent" to "#10B981",
            )
        } else {
            mapOf(
                "pure_black" to "#000000",
                "dark_surface" to "@android:color/system_neutral1_900",
                "dark_surface_elevated" to "@android:color/system_neutral1_800",
                "card_surface" to "@android:color/system_neutral1_800",
                "surface_border" to "@android:color/system_neutral1_600",
                "ram_track" to "#172B23",
                "text_primary" to "@android:color/system_neutral1_100",
                "text_secondary" to "@android:color/system_neutral1_300",
                "text_black" to "@android:color/system_neutral1_100",
                "text_gray" to "@android:color/system_neutral1_300",
                "white" to "@android:color/system_neutral1_100",
                "colorPrimary" to "#10B981",
                "colorPrimaryDark" to "#00B875",
                "colorAccent" to "#00B875",
                "material_you_accent" to "@android:color/system_accent1_200",
            )
        }

        updateColors("res/values/colors.xml", baseColors)
        updateColors("res/values-v31/colors.xml", android12Colors)
        updateAppTheme("res/values/styles.xml")
        updateAppTheme("res/values-v31/styles.xml")
        updateMainItemBackground()
        createRamGaugeDrawables()

        darkModeLayouts.forEach { filename ->
            document("res/layout/$filename").use { layout ->
                if (filename.startsWith("activity_")) {
                    layout.rootContentElement().apply {
                        setAttribute("android:background", "@color/dark_surface")
                        setAttribute("android:fitsSystemWindows", "true")
                    }
                }

                if (filename == "activity_launcher.xml") {
                    layout.documentElement.setAttribute("android:background", "@color/dark_surface")
                }

                if (filename == "activity_home.xml") {
                    val header = layout.findElement { element ->
                        element.tagName == "LinearLayout" &&
                            element.getAttribute("android:background") == "@color/colorPrimary" &&
                            element.getAttribute("android:layout_weight") == "1.0"
                    } ?: throw PatchException("Could not locate the RAM header in activity_home.xml.")
                    header.setAttribute("android:background", "@color/pure_black")

                    val gauge = layout.findElement { element ->
                        element.getAttribute("android:background") == "@drawable/ic_main_bg"
                    } ?: throw PatchException("Could not locate the RAM gauge in activity_home.xml.")
                    gauge.setAttribute("android:background", "@drawable/dark_ram_gauge")

                    layout.findElement { element ->
                        element.getAttribute("android:id") == "@id/rl_clean_phone" ||
                            element.getAttribute("android:id") == "@+id/rl_clean_phone"
                    }?.apply {
                        setAttribute("android:visibility", "gone")
                        setAttribute("android:layout_width", "0dp")
                        setAttribute("android:layout_height", "0dp")
                        setAttribute("android:layout_marginTop", "0dp")
                        setAttribute("android:layout_marginBottom", "0dp")
                        removeAttribute("android:onClick")
                    } ?: throw PatchException("Could not locate the Clean My Phone card in activity_home.xml.")
                }

                layout.replaceLightColors()
            }
        }
    }
}

private fun ResourcePatchContext.updateColors(path: String, colors: Map<String, String>) {
    ensureValuesFile(path)
    document(path).use { values ->
        colors.forEach { (name, value) ->
            values.upsertValue("color", name, value)
        }
    }
}

private fun ResourcePatchContext.updateAppTheme(path: String) {
    ensureValuesFile(path)
    document(path).use { values ->
        var appTheme = values.findNamedElement("style", "AppTheme")
        if (appTheme == null) {
            appTheme = values.createElement("style").apply {
                setAttribute("name", "AppTheme")
                values.documentElement.appendChild(this)
            }
        }

        appTheme.setAttribute(
            "parent",
            when {
                resourceIds.has(ResourceType.STYLE, "Theme.AppCompat") -> "@style/Theme.AppCompat"
                resourceIds.has(ResourceType.STYLE, "Theme.AppCompat.Light.DarkActionBar") ->
                    "@style/Theme.AppCompat.Light.DarkActionBar"
                else -> appTheme.getAttribute("parent").ifEmpty { "@android:style/Theme.Material.NoActionBar" }
            },
        )
        mapOf(
            "android:windowBackground" to "@color/dark_surface",
            "android:colorBackground" to "@color/dark_surface",
            "android:background" to "@color/transparent",
            "android:textColorPrimary" to "@color/text_primary",
            "android:textColorSecondary" to "@color/text_secondary",
            "android:statusBarColor" to "@color/pure_black",
            "android:navigationBarColor" to "@color/pure_black",
            "android:windowLightStatusBar" to "false",
            "android:windowLightNavigationBar" to "false",
            "colorAccent" to "@color/colorAccent",
            "colorControlNormal" to "@color/colorPrimary",
            "colorControlActivated" to "@color/material_you_accent",
            "colorPrimary" to "@color/colorPrimary",
            "colorPrimaryDark" to "@color/colorPrimaryDark",
            "windowActionBar" to "false",
            "windowNoTitle" to "true",
        ).forEach { (name, value) ->
            appTheme.upsertStyleItem(name, value)
        }
    }
}

private fun ResourcePatchContext.updateMainItemBackground() {
    document("res/drawable/bg_main_item.xml").use { background ->
        val shape = background.getElementsByTagName("shape").item(0) as? Element
            ?: throw PatchException("Could not locate the main action card shape.")
        val solid = shape.getElementsByTagName("solid").item(0) as? Element
            ?: background.createElement("solid").also { shape.insertBefore(it, shape.firstChild) }
        solid.setAttribute("android:color", "@color/card_surface")

        val stroke = shape.getElementsByTagName("stroke").item(0) as? Element
            ?: throw PatchException("Could not locate the main action card border.")
        stroke.setAttribute("android:color", "@color/surface_border")
    }
}

private fun ResourcePatchContext.createRamGaugeDrawables() {
    get(ramGaugeProgress, copy = false).writeText(
        """
        <vector xmlns:android="http://schemas.android.com/apk/res/android"
            android:width="220dp"
            android:height="220dp"
            android:viewportWidth="220"
            android:viewportHeight="220">
            <path
                android:fillColor="@android:color/transparent"
                android:pathData="M110,10 A100,100 0 1,1 10,110"
                android:strokeColor="@color/colorPrimary"
                android:strokeLineCap="round"
                android:strokeWidth="8" />
        </vector>
        """.trimIndent(),
    )
    get(darkRamGauge, copy = false).writeText(
        """
        <layer-list xmlns:android="http://schemas.android.com/apk/res/android">
            <item>
                <shape android:shape="oval">
                    <solid android:color="@color/ram_track" />
                </shape>
            </item>
            <item android:drawable="@drawable/ram_gauge_progress" />
            <item
                android:bottom="14dp"
                android:left="14dp"
                android:right="14dp"
                android:top="14dp">
                <shape android:shape="oval">
                    <solid android:color="@color/pure_black" />
                </shape>
            </item>
        </layer-list>
        """.trimIndent(),
    )
}

private fun ResourcePatchContext.ensureValuesFile(path: String) {
    if (listDecodableFiles(path).none { it == path }) {
        get(path, copy = false).writeText(
            "<?xml version=\"1.0\" encoding=\"utf-8\"?>\n<resources />",
        )
    }
}

private fun Document.upsertValue(tagName: String, name: String, value: String) {
    val item = findNamedElement(tagName, name)
        ?: createElement(tagName).apply {
            setAttribute("name", name)
            documentElement.appendChild(this)
        }
    item.textContent = value
}

private fun Document.findNamedElement(tagName: String, name: String): Element? {
    val elements = getElementsByTagName(tagName)
    for (index in 0 until elements.length) {
        val element = elements.item(index) as? Element ?: continue
        if (element.getAttribute("name") == name) return element
    }
    return null
}

private fun Document.findElement(predicate: (Element) -> Boolean): Element? {
    val elements = getElementsByTagName("*")
    for (index in 0 until elements.length) {
        val element = elements.item(index) as? Element ?: continue
        if (predicate(element)) return element
    }
    return null
}

private fun Document.rootContentElement(): Element {
    if (documentElement.hasAttribute("android:layout_width")) return documentElement
    return findElement { it.hasAttribute("android:layout_width") }
        ?: throw PatchException("Could not locate an activity layout root.")
}

private fun Element.upsertStyleItem(name: String, value: String) {
    val items = getElementsByTagName("item")
    for (index in 0 until items.length) {
        val item = items.item(index) as? Element ?: continue
        if (item.getAttribute("name") == name) {
            item.textContent = value
            return
        }
    }

    ownerDocument.createElement("item").also { item ->
        item.setAttribute("name", name)
        item.textContent = value
        appendChild(item)
    }
}

private fun Document.replaceLightColors() {
    val elements = getElementsByTagName("*")
    for (index in 0 until elements.length) {
        val element = elements.item(index) as? Element ?: continue
        val attributes = element.attributes
        for (attributeIndex in 0 until attributes.length) {
            val attribute = attributes.item(attributeIndex)
            val value = attribute.nodeValue ?: continue
            val name = attribute.nodeName

            if (value.equals("@color/text_black", ignoreCase = true) ||
                (name.contains("textColor", ignoreCase = true) && value.isDarkTextColor())
            ) {
                element.setAttribute(name, "@color/text_primary")
            } else if (value.isLightColor()) {
                element.setAttribute(name, name.darkColorForAttribute())
            }
        }
    }
}

private fun String.isLightColor(): Boolean {
    if (equals("@color/white", ignoreCase = true) ||
        equals("@android:color/white", ignoreCase = true)
    ) {
        return true
    }

    val hex = removePrefix("#")
    if (hex.length !in setOf(3, 6, 8)) return false
    val expanded = if (hex.length == 3) {
        hex.map { "$it$it" }.joinToString("")
    } else {
        hex
    }
    val parsed = expanded.toLongOrNull(16) ?: return false
    val rgb = if (expanded.length == 8) parsed and 0x00ffffff else parsed
    val red = ((rgb shr 16) and 0xff).toInt()
    val green = ((rgb shr 8) and 0xff).toInt()
    val blue = (rgb and 0xff).toInt()
    return red >= 230 && green >= 230 && blue >= 230
}

private fun String.isDarkTextColor(): Boolean =
    equals("@android:color/black", ignoreCase = true) ||
        matches(Regex("#(?:000|000000|ff000000|242424|333333)", RegexOption.IGNORE_CASE))

private fun String.darkColorForAttribute(): String = when {
    contains("textColor", ignoreCase = true) -> "@color/text_primary"
    contains("tint", ignoreCase = true) -> "@color/colorPrimary"
    equals("app:cardBackgroundColor", ignoreCase = true) -> "@color/card_surface"
    contains("background", ignoreCase = true) -> "@color/dark_surface_elevated"
    else -> "@color/dark_surface"
}
