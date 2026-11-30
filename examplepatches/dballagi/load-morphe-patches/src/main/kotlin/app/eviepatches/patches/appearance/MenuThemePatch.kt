package app.eviepatches.patches.appearance

import app.eviepatches.shared.ANDROID
import app.eviepatches.shared.evieCompatibility
import app.eviepatches.shared.evieExtensionPatch
import app.eviepatches.shared.evieSettingsPatch
import app.eviepatches.shared.EvieResources
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.replaceInstruction
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.patch.resourcePatch
import com.reandroid.apk.AndroidFrameworks
import com.reandroid.arsc.coder.ValueCoder
import com.reandroid.arsc.value.ValueType
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.FiveRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import org.w3c.dom.Document
import org.w3c.dom.Element
import java.util.Properties

private const val APPEARANCE = "Lapp/eviepatches/extension/EvieAppearance;"
private const val APP = "http://schemas.android.com/apk/res-auto"

private val palettes = mapOf(
    "Light" to mapOf(
        "loadMenuSurface" to "#e9efeb", "loadMenuBackground" to "#f5fbf7",
        "loadMenuText" to "#191c1b", "loadMenuSecondary" to "#3f4946",
        "loadMenuDivider" to "#bec9c3", "loadMenuField" to "#dde5df",
        "loadMenuPrimary" to "#006b5f", "loadMenuOnPrimary" to "#ffffff",
        "loadMenuPrimaryContainer" to "#9ef2e2", "loadMenuOnPrimaryContainer" to "#00201b",
        "loadMenuOutline" to "#6f7975",
    ),
    "Dark" to mapOf(
        "loadMenuSurface" to "#1c211f", "loadMenuBackground" to "#101513",
        "loadMenuText" to "#e1e3df", "loadMenuSecondary" to "#bfc9c5",
        "loadMenuDivider" to "#3f4945", "loadMenuField" to "#27302b",
        "loadMenuPrimary" to "#80d5c6", "loadMenuOnPrimary" to "#00382f",
        "loadMenuPrimaryContainer" to "#005047", "loadMenuOnPrimaryContainer" to "#9ef2e2",
        "loadMenuOutline" to "#89938e",
    ),
)

private val dynamicPalettes = mapOf(
    "Light" to mapOf(
        "loadMenuSurface" to "system_neutral1_50", "loadMenuBackground" to "system_neutral1_10",
        "loadMenuText" to "system_neutral1_900", "loadMenuSecondary" to "system_neutral2_700",
        "loadMenuDivider" to "system_neutral2_200", "loadMenuField" to "system_neutral2_100",
        "loadMenuPrimary" to "system_accent1_600", "loadMenuOnPrimary" to "system_accent1_0",
        "loadMenuPrimaryContainer" to "system_accent1_100", "loadMenuOnPrimaryContainer" to "system_accent1_900",
        "loadMenuOutline" to "system_neutral2_500",
    ),
    "Dark" to mapOf(
        "loadMenuSurface" to "system_neutral1_800", "loadMenuBackground" to "system_neutral1_900",
        "loadMenuText" to "system_neutral1_50", "loadMenuSecondary" to "system_neutral2_200",
        "loadMenuDivider" to "system_neutral2_700", "loadMenuField" to "system_neutral2_800",
        "loadMenuPrimary" to "system_accent1_200", "loadMenuOnPrimary" to "system_accent1_800",
        "loadMenuPrimaryContainer" to "system_accent1_700", "loadMenuOnPrimaryContainer" to "system_accent1_100",
        "loadMenuOutline" to "system_neutral2_400",
    ),
)

private fun Document.style(name: String, parent: String, items: Map<String, String>) {
    val style = createElement("style").apply {
        setAttribute("name", name)
        setAttribute("parent", parent)
    }
    items.forEach { (name, value) ->
        style.appendChild(createElement("item").apply {
            setAttribute("name", name)
            textContent = value
        })
    }
    documentElement.appendChild(style)
}

private fun adapt(element: Element, whiteText: Boolean) {
    for (index in 0 until element.attributes.length) {
        val attribute = element.attributes.item(index)
        val name = attribute.localName ?: attribute.nodeName.substringAfter(':')
        val value = attribute.nodeValue.lowercase()
        val replacement = when {
            value == "@color/settings_activity_background" -> "?attr/loadMenuBackground"
            name in setOf("background", "color") && value in setOf(
                "#fff", "#ffff", "#ffffff", "#ffffffff", "@color/white", "@android:color/white",
                "@color/popup_background_color", "@color/popup_header_background_color",
            ) -> "?attr/loadMenuSurface"
            name in setOf("textColor", "tint") && (
                value in setOf("#000", "#000000", "#ff000000", "@color/black", "@android:color/black",
                    "#181818", "#ff181818", "@color/evie_black", "@color/text_color_light_theme",
                    "@color/evie_theme_navy_blue_dark") ||
                    whiteText && value in setOf("#fff", "#ffff", "#ffffff", "#ffffffff", "@android:color/white")
                ) -> "?attr/loadMenuText"
            name == "textColor" && value in setOf("#888", "#aaa", "@color/evie_gray",
                "@color/subtext_color", "@color/slightly_darker_gray") ->
                "?attr/loadMenuSecondary"
            value == "@color/dark_list_divider" -> "?attr/loadMenuDivider"
            else -> null
        }
        if (replacement != null) attribute.nodeValue = replacement
    }
}

private val menuResourcesPatch = resourcePatch {
    execute {
        val buildInfo = Properties().apply { load(EvieResources.read("evie-build-info.properties").inputStream()) }
        document("res/values/strings.xml").use { xml ->
            xml.documentElement.appendChild(xml.createElement("string").apply {
                setAttribute("name", "load_patch_version")
                textContent = requireNotNull(buildInfo.getProperty("version"))
            })
            xml.documentElement.appendChild(xml.createElement("string").apply {
                setAttribute("name", "load_appearance_title")
                textContent = "APPEARANCE"
            })
        }
        val attributes = palettes.getValue("Light").keys
        document("res/values/attrs.xml").use { xml ->
            attributes.forEach { name ->
                xml.documentElement.appendChild(xml.createElement("attr").apply {
                    setAttribute("name", name)
                    setAttribute("format", "color")
                })
            }
        }
        for (path in listDecodableFiles("res/values*/styles.xml")) document(path).use { xml ->
            val originalStyles = xml.getElementsByTagName("style").let { nodes ->
                (0 until nodes.length).map { nodes.item(it) as Element }
            }
            for (style in originalStyles) {
                val name = style.getAttribute("name")
                if (name.startsWith("Settings") || name in setOf("LightAppTextAppearance", "LightHeaderAppTextAppearance")) {
                    val items = style.getElementsByTagName("item")
                    for (i in 0 until items.length) {
                        val item = items.item(i) as Element
                        val key = item.getAttribute("name")
                        if (key == "android:background" && item.textContent.lowercase() in
                            setOf("#fff", "#ffffff", "#ffffffff")) {
                            item.textContent = if (name == "SettingsListItemStyle") "@android:color/transparent"
                                else "@drawable/load_menu_card"
                        } else if (key == "android:textColor") {
                            item.textContent = when (name) {
                                "SettingsItemSubTextAppearance", "SettingsItemHeadingSubtextAppearance",
                                "LightHeaderAppTextAppearance" -> "?attr/loadMenuSecondary"
                                "SettingsItemTextAppearance", "SettingsItemHeadingTextAppearance",
                                "LightAppTextAppearance" -> "?attr/loadMenuText"
                                else -> when (item.textContent.lowercase()) {
                                    "#000", "#000000", "#ff000000" -> "?attr/loadMenuText"
                                    "#888", "#888888", "#ff888888", "#aaa", "#aaaaaa", "#ffaaaaaa",
                                    "@color/subtext_color" -> "?attr/loadMenuSecondary"
                                    else -> item.textContent
                                }
                            }
                        }
                        if (name == "SettingsListItemStyle" && key == "android:elevation") item.textContent = "0dp"
                        if (key == "android:textSize") {
                            when (name) {
                                "SettingsItemTextAppearance", "LightAppTextAppearance" -> item.textContent = "16sp"
                                "SettingsItemSubTextAppearance", "SettingsItemHeadingTextAppearance",
                                "SettingsItemHeadingSubtextAppearance", "LightHeaderAppTextAppearance" ->
                                    item.textContent = "14sp"
                            }
                        }
                        if (name == "SettingsButtonTextAppearance" && key == "android:textColor") {
                            item.textContent = "?attr/loadMenuOnPrimary"
                        }
                        if (key == "android:background" && name in
                            setOf("SettingsButtonStyle", "SettingsSecondaryButtonStyle")) {
                            item.textContent = if (name == "SettingsButtonStyle") "@drawable/load_menu_button"
                                else "@drawable/load_menu_outlined_button"
                        }
                    }
                }
                if (name in setOf("BaseTheme", "LightBaseTheme", "SettingsBaseTheme")) {
                    palettes.getValue("Light").forEach { (key, value) ->
                        style.appendChild(xml.createElement("item").apply {
                            setAttribute("name", key)
                            textContent = value
                        })
                    }
                }
                if (name == "SettingsSecondaryButtonStyle") {
                    style.appendChild(xml.createElement("item").apply {
                        setAttribute("name", "android:textColor")
                        textContent = "?attr/loadMenuPrimary"
                    })
                }
            }
            if (path != "res/values/styles.xml") return@use
            for ((variant, colours) in palettes) {
                xml.style("LoadPalette$variant", "", colours)
                val common = mapOf(
                    "android:fontFamily" to "sans-serif",
                    "android:textColor" to "?attr/loadMenuText",
                    "android:textColorPrimary" to "?attr/loadMenuText",
                    "android:textColorSecondary" to "?attr/loadMenuSecondary",
                    "android:colorBackground" to "?attr/loadMenuBackground",
                    "android:colorBackgroundFloating" to "?attr/loadMenuSurface",
                    "colorPrimary" to "?attr/loadMenuPrimary",
                    "colorAccent" to "?attr/loadMenuPrimary",
                    "android:colorAccent" to "?attr/loadMenuPrimary",
                    "colorControlActivated" to "?attr/loadMenuPrimary",
                    "android:colorControlActivated" to "?attr/loadMenuPrimary",
                    "colorControlNormal" to "?attr/loadMenuSecondary",
                    "android:colorControlNormal" to "?attr/loadMenuSecondary",
                    "colorButtonNormal" to "?attr/loadMenuPrimary",
                    "android:colorButtonNormal" to "?attr/loadMenuPrimary",
                    "colorControlHighlight" to if (variant == "Dark") "#29ffffff" else "#1f000000",
                    "android:colorControlHighlight" to if (variant == "Dark") "#29ffffff" else "#1f000000",
                    "android:buttonStyle" to "@style/LoadNativeButton",
                    "buttonStyle" to "@style/LoadButton",
                    "android:buttonBarButtonStyle" to "@style/LoadTextButton",
                    "buttonBarButtonStyle" to "@style/LoadTextButton",
                    "android:editTextStyle" to "@style/LoadEditText",
                    "editTextStyle" to "@style/LoadEditText",
                    "android:textAppearanceLarge" to "@style/LoadDialogTitle",
                    "thumbTint" to "@null",
                    "trackTint" to "@null",
                    "alertDialogTheme" to "@style/LoadDialog$variant",
                    "android:alertDialogTheme" to "@style/LoadNativeDialog$variant",
                    "android:windowLightStatusBar" to (variant == "Light").toString(),
                    "android:windowLightNavigationBar" to (variant == "Light").toString(),
                )
                val dialog = common + mapOf(
                    "android:windowBackground" to "@drawable/load_menu_dialog",
                    "android:backgroundDimAmount" to "0.32",
                    "android:windowMinWidthMajor" to "88%",
                    "android:windowMinWidthMinor" to "88%",
                )
                xml.style("LoadDialog$variant", if (variant == "Dark") "@style/Theme.AppCompat.Dialog.Alert"
                    else "@style/Theme.AppCompat.Light.Dialog.Alert", dialog)
                xml.style("LoadNativeDialog$variant", if (variant == "Dark") "@android:style/Theme.Material.Dialog.Alert"
                    else "@android:style/Theme.Material.Light.Dialog.Alert", dialog)
                xml.style("LoadLauncher$variant", "@style/ShortcutTheme", common + mapOf(
                    "android:windowLightStatusBar" to "false",
                    "android:windowLightNavigationBar" to "false",
                ))
                xml.style("LoadSettings$variant", "@style/SettingsTheme", common + mapOf(
                    "android:windowBackground" to "?attr/loadMenuBackground",
                    "android:windowAnimationStyle" to "@null",
                    "android:statusBarColor" to "?attr/loadMenuBackground",
                    "android:navigationBarColor" to "?attr/loadMenuBackground",
                ))
                xml.style("LoadWallpaper$variant", "@style/SettingsWallpaperTheme", common + mapOf(
                    "android:windowAnimationStyle" to "@null",
                    "android:windowBackground" to "@android:color/transparent",
                    "android:windowShowWallpaper" to "true",
                    "android:statusBarColor" to "?attr/loadMenuBackground",
                    "android:navigationBarColor" to "?attr/loadMenuBackground",
                ))
                xml.style("LoadBackup$variant", "@style/LoadNativeDialog$variant", emptyMap())
            }
            val button = mapOf(
                "android:background" to "@drawable/load_menu_button",
                "android:textColor" to "?attr/loadMenuOnPrimary",
                "android:textAllCaps" to "false",
                "android:textSize" to "14sp",
                "android:fontFamily" to "sans-serif-medium",
                "android:minHeight" to "48dp",
                "android:paddingLeft" to "24dp",
                "android:paddingRight" to "24dp",
                "android:backgroundTint" to "@null",
                "android:stateListAnimator" to "@null",
            )
            xml.style("LoadNativeButton", "@android:style/Widget.Material.Button", button)
            xml.style("LoadButton", "@style/Widget.AppCompat.Button", button + ("backgroundTint" to "@null"))
            xml.style("LoadTextButton", "@android:style/Widget.Material.Button.Borderless", button + mapOf(
                "android:textColor" to "?attr/loadMenuPrimary",
                "android:background" to "@drawable/load_menu_text_button",
                "android:paddingLeft" to "12dp", "android:paddingRight" to "12dp",
            ))
            xml.style("LoadEditText", "@android:style/Widget.Material.EditText", mapOf(
                "android:background" to "@drawable/load_menu_field",
                "android:backgroundTint" to "@null",
                "backgroundTint" to "@null",
                "android:textColor" to "?attr/loadMenuText",
                "android:textColorHint" to "?attr/loadMenuSecondary",
                "android:textSize" to "16sp",
                "android:minHeight" to "56dp",
                "android:padding" to "16dp",
            ))
            xml.style("LoadToolbarTitle", "", mapOf(
                "android:textSize" to "22sp", "android:fontFamily" to "sans-serif",
                "android:textColor" to "?attr/loadMenuText",
            ))
            xml.style("LoadDialogTitle", "", mapOf(
                "android:textSize" to "24sp", "android:fontFamily" to "sans-serif",
                "android:textColor" to "?attr/loadMenuText",
            ))
        }
        get("res/values-v31/styles.xml").apply {
            parentFile.mkdirs()
            if (!exists()) writeText("<resources/>")
        }
        document("res/values-v31/styles.xml").use { xml ->
            val framework = AndroidFrameworks.getBestMatch(31).tableBlock
            dynamicPalettes.forEach { (variant, colours) ->
                // Keep API-31 references numeric: Evie's target-28 framework does not contain their names.
                xml.style("LoadPalette$variant", "", colours.mapValues { (_, name) ->
                    val resource = requireNotNull(framework.getLocalResource(framework.pickOne(), "color", name)) {
                        "Missing Android 12 palette colour: $name"
                    }
                    ValueCoder.decodeUnknownResourceId(ValueType.REFERENCE, resource.resourceId)
                })
            }
        }
        get("res/drawable/load_menu_card.xml").parentFile.mkdirs()
        for ((name, colour, radius) in listOf(
            Triple("card", "loadMenuSurface", 16),
            Triple("dialog", "loadMenuSurface", 28),
        )) {
            get("res/drawable/load_menu_$name.xml").writeText("""
                <shape xmlns:android="$ANDROID">
                    <solid android:color="?attr/$colour"/>
                    <corners android:radius="${radius}dp"/>
                </shape>
            """.trimIndent())
        }
        for ((name, colour, stroke) in listOf(
            Triple("button", "?attr/loadMenuPrimary", ""),
            Triple("tonal_button", "?attr/loadMenuPrimaryContainer", ""),
            Triple("text_button", "@android:color/transparent", ""),
            Triple("outlined_button", "@android:color/transparent",
                """<stroke android:width="1dp" android:color="?attr/loadMenuOutline"/>"""),
            Triple("interactive_card", "@android:color/transparent", ""),
        )) {
            val radius = if (name == "interactive_card") 0 else 24
            get("res/drawable/load_menu_$name.xml").writeText("""
                <ripple xmlns:android="$ANDROID" android:color="?attr/colorControlHighlight">
                    <item><shape>
                        <solid android:color="$colour"/><corners android:radius="${radius}dp"/>$stroke
                    </shape></item>
                </ripple>
            """.trimIndent())
        }
        get("res/drawable/load_menu_field.xml").writeText("""
            <selector xmlns:android="$ANDROID">
                <item android:state_focused="true"><shape>
                    <solid android:color="?attr/loadMenuField"/><corners android:radius="12dp"/>
                    <stroke android:width="2dp" android:color="?attr/loadMenuPrimary"/>
                </shape></item>
                <item><shape>
                    <solid android:color="?attr/loadMenuField"/><corners android:radius="12dp"/>
                    <stroke android:width="1dp" android:color="?attr/loadMenuOutline"/>
                </shape></item>
            </selector>
        """.trimIndent())
        document("res/values/dimens.xml").use { xml ->
            val dimensions = xml.getElementsByTagName("dimen")
            for (i in 0 until dimensions.length) {
                val dimension = dimensions.item(i) as Element
                if (dimension.getAttribute("name") == "bg_round_rect_radius") dimension.textContent = "16dp"
            }
        }
        val menuLayout = Regex("^(settings_|popup_|change_icon|app_options|icon_picker|dialog_|fragment_popup_option)")
        val drawables = setOf("popup_bg_white_round_rect", "card_rounded_bg")
        val paths = listApkEntries("res/").filter { path ->
            path.endsWith(".xml") && (
                path.startsWith("res/layout") && menuLayout.containsMatchIn(path.substringAfterLast('/')) ||
                    path.startsWith("res/drawable") && path.substringAfterLast('/').removeSuffix(".xml") in drawables
                )
        }
        for (path in paths) {
            document(path).use { xml ->
                val file = path.substringAfterLast('/')
                if (file in setOf("app_options_item.xml", "change_icon_icon_pack_item.xml", "icon_picker_item.xml")) {
                    xml.documentElement.setAttributeNS(ANDROID, "android:background", "@drawable/load_menu_interactive_card")
                }
                if (file == "change_icon_icon_pack_item.xml") {
                    xml.documentElement.setAttributeNS(ANDROID, "android:layout_marginStart", "16dp")
                    xml.documentElement.setAttributeNS(ANDROID, "android:layout_marginEnd", "16dp")
                    xml.documentElement.setAttributeNS(ANDROID, "android:layout_marginBottom", "8dp")
                }
                if (file == "icon_picker_item.xml") {
                    xml.documentElement.setAttributeNS(ANDROID, "android:layout_margin", "4dp")
                }
                val nodes = xml.getElementsByTagName("*")
                for (i in 0 until nodes.length) {
                    val element = nodes.item(i) as Element
                    val overlayLabel = file in setOf("app_options_icon_text.xml", "change_icon_section_header.xml",
                        "change_icon_fragment.xml")
                    val wallpaperRow = file in setOf("app_options_item.xml", "change_icon_icon_pack_item.xml")
                    adapt(element, !overlayLabel && !wallpaperRow && path.contains("icon_picker"))
                    if (overlayLabel && element.hasAttributeNS(ANDROID, "textColor")) {
                        element.setAttributeNS(ANDROID, "android:textColor", "#ffffffff")
                        element.setAttributeNS(ANDROID, "android:shadowColor", "#80000000")
                        element.setAttributeNS(ANDROID, "android:shadowRadius", "2")
                        element.setAttributeNS(ANDROID, "android:shadowDy", "1")
                    }
                    if (element.tagName == "TextView") element.setAttributeNS(ANDROID, "android:fontFamily", "sans-serif")
                    if (element.tagName == "TextView" && file.startsWith("settings_")) {
                        val secondary = element.getAttribute("android:textAppearance") in setOf(
                            "@style/SettingsItemSubTextAppearance", "@style/SettingsItemHeadingSubtextAppearance")
                        element.setAttributeNS(ANDROID, "android:textColor",
                            if (secondary) "?attr/loadMenuSecondary" else "?attr/loadMenuText")
                        element.setAttributeNS(ANDROID, "android:textSize", if (secondary) "14sp" else "16sp")
                    }
                    if (file == "settings_activity_top_level_header.xml" && element.tagName == "TextView") {
                        element.setAttributeNS(ANDROID, "android:textSize", "12sp")
                        element.setAttributeNS(ANDROID, "android:textColor", "?attr/loadMenuSecondary")
                        element.setAttributeNS(ANDROID, "android:fontFamily", "sans-serif-medium")
                        element.setAttributeNS(ANDROID, "android:letterSpacing", "0.08")
                        element.setAttributeNS(ANDROID, "android:layout_marginBottom", "8dp")
                    }
                    if (path.endsWith("settings_activity_top_level_list_item.xml")) {
                        if (element.tagName == "TextView") element.setAttributeNS(ANDROID, "android:textSize", "16sp")
                    }
                    if (path.endsWith("popup_system_shortcut_icon_item.xml") && element.tagName == "ImageView") {
                        element.setAttributeNS(ANDROID, "android:tint", "?attr/loadMenuSecondary")
                    }
                    if (path.endsWith("app_options_item.xml") && element.tagName.endsWith(".SimpleDraweeView")) {
                        element.setAttributeNS(ANDROID, "android:tint", "#ffffffff")
                    }
                    if (file == "app_options_item.xml" &&
                        element.getAttributeNS(ANDROID, "id").endsWith("/list_divider")) {
                        element.setAttributeNS(ANDROID, "android:layout_height", "1dp")
                        element.setAttributeNS(ANDROID, "android:layout_marginStart", "56dp")
                        element.setAttributeNS(ANDROID, "android:background", "#40ffffff")
                    }
                    if (wallpaperRow && element.tagName == "TextView") {
                        val secondary = element.getAttributeNS(ANDROID, "id").endsWith("/text2")
                        element.setAttributeNS(ANDROID, "android:textColor", if (secondary) "#ffe2e2e8" else "#ffffffff")
                        element.setAttributeNS(ANDROID, "android:textSize", if (secondary) "14sp" else "16sp")
                        element.setAttributeNS(ANDROID, "android:shadowColor", "#80000000")
                        element.setAttributeNS(ANDROID, "android:shadowRadius", "2")
                        element.setAttributeNS(ANDROID, "android:shadowDy", "1")
                        if (secondary) {
                            element.setAttributeNS(ANDROID, "android:layout_marginTop", "4dp")
                        }
                    }
                    if (file == "popup_deep_shortcut_item.xml" && element.tagName == "TextView") {
                        element.setAttributeNS(ANDROID, "android:textSize", "14sp")
                        element.setAttributeNS(ANDROID, "android:textColor", "?attr/loadMenuText")
                    }
                    if (file == "popup_notification_item.xml" && element.tagName == "TextView") {
                        val secondary = element.getAttributeNS(ANDROID, "id").endsWith("/text")
                        element.setAttributeNS(ANDROID, "android:textSize", if (secondary) "14sp" else "16sp")
                        element.setAttributeNS(ANDROID, "android:textColor",
                            if (secondary) "?attr/loadMenuSecondary" else "?attr/loadMenuText")
                    }
                    if (path.endsWith("icon_picker_fragment.xml")) {
                        if (element.tagName == "FrameLayout") {
                            element.setAttributeNS(ANDROID, "android:layout_height", "72dp")
                        }
                        if (element.getAttributeNS(ANDROID, "id").endsWith("/search_bar")) {
                            element.setAttributeNS(ANDROID, "android:layout_height", "56dp")
                        }
                        if (element.getAttributeNS(ANDROID, "id").endsWith("/title_bar")) {
                            element.setAttributeNS(ANDROID, "android:background", "@drawable/load_menu_card")
                        }
                    }
                    if (element.getAttribute("style") == "@style/SettingsListItemStyle") {
                        element.setAttributeNS(ANDROID, "android:layout_marginStart", "0dp")
                        element.setAttributeNS(ANDROID, "android:layout_marginEnd", "0dp")
                        element.setAttributeNS(ANDROID, "android:layout_marginTop", "0dp")
                        element.setAttributeNS(ANDROID, "android:layout_marginBottom", "0dp")
                    }
                    if (element.tagName.endsWith("AppBarLayout")) {
                        element.removeAttributeNS(ANDROID, "theme")
                        element.setAttributeNS(ANDROID, "android:background", "?attr/loadMenuBackground")
                        element.setAttributeNS(ANDROID, "android:elevation", "0dp")
                        element.setAttributeNS(ANDROID, "android:stateListAnimator", "@null")
                    }
                    if (element.tagName.endsWith(".Toolbar")) {
                        element.removeAttributeNS(APP, "popupTheme")
                        element.setAttributeNS(ANDROID, "android:background", "?attr/loadMenuBackground")
                        element.setAttributeNS(ANDROID, "android:layout_height", "64dp")
                        element.setAttributeNS(APP, "app:titleTextAppearance", "@style/LoadToolbarTitle")
                        element.setAttributeNS(APP, "app:titleTextColor", "?attr/loadMenuText")
                    }
                }
            }
        }
        document("res/layout/settings_activity_list_item_divider.xml").use {
            it.documentElement.setAttributeNS(ANDROID, "android:layout_height", "1dp")
            it.documentElement.setAttributeNS(ANDROID, "android:background", "?attr/loadMenuDivider")
            it.documentElement.setAttributeNS(ANDROID, "android:alpha", "0.5")
        }
        document("res/layout/settings_activity_top_level_list_item.xml").use { xml ->
            val icons = xml.getElementsByTagName("ImageView")
            for (i in 0 until icons.length) {
                (icons.item(i) as Element).setAttributeNS(ANDROID, "android:tint", "?attr/loadMenuSecondary")
            }
        }
    }
}

@Suppress("unused")
val menuThemePatch = bytecodePatch(
    name = "Menu themes",
    description = "Adds Material 3-inspired System, Light, and Dark menus with wallpaper colours on Android 12+.",
    default = false,
) {
    category("Appearance")
    compatibleWith(evieCompatibility)
    dependsOn(evieExtensionPatch, evieSettingsPatch, menuResourcesPatch)
    execute {
        for (type in listOf("SettingsFragment", "CustomGestureSettingsFragment\$GesturesAdapter", "NotificationSettingsFragment",
            "gestures/SelectGestureActionFragment\$ActionsAdapter")) {
            for (method in mutableClassDefBy("Lcom/voxel/simplesearchlauncher/settings/$type;").methods) {
                val instructions = method.implementation?.instructions?.toList() ?: continue
                instructions.withIndex().filter {
                    it.value is ReferenceInstruction && (it.value as ReferenceInstruction).reference.toString() ==
                        "Landroidx/fragment/app/FragmentTransaction;->setCustomAnimations(IIII)Landroidx/fragment/app/FragmentTransaction;"
                }.forEach { (index, instruction) ->
                    val receiver = (instruction as FiveRegisterInstruction).registerC
                    method.replaceInstruction(index, "nop")
                    if (instructions[index + 1].opcode == Opcode.MOVE_RESULT_OBJECT) {
                        val result = (instructions[index + 1] as OneRegisterInstruction).registerA
                        method.replaceInstruction(index + 1, "move-object/from16 v$result, v$receiver")
                    }
                }
            }
        }
        for (type in listOf("com/voxel/launcher3/Launcher", "com/voxel/simplesearchlauncher/settings/SettingsActivity",
            "com/voxel/simplesearchlauncher/settings/TransparentSettingsActivity")) {
            mutableClassDefBy("L$type;").methods.single { it.name == "onCreate" }.addInstructions(
                0, "invoke-static {p0}, $APPEARANCE->prepare(Landroid/app/Activity;)V",
            )
        }
        mutableClassDefBy("Landroidx/fragment/app/FragmentActivity;").methods.single { it.name == "onResume" }
            .addInstructions(0, "invoke-static {p0}, $APPEARANCE->refresh(Landroid/app/Activity;)V")
        mutableClassDefBy("Lcom/voxel/simplesearchlauncher/settings/SettingsFragment;").methods.single {
            it.name == "onViewCreated"
        }.addInstructions(0, "invoke-static {p0, p1}, Lapp/eviepatches/extension/EvieSettings;->appearance(Ljava/lang/Object;Landroid/view/View;)V")
        mutableClassDefBy("Lcom/voxel/simplesearchlauncher/appoptions/IconPickerFragment;").methods.single {
            it.name == "onViewCreated"
        }.addInstructions(0, "invoke-static {p1}, $APPEARANCE->searchText(Landroid/view/View;)V")
        for (type in listOf("ShortcutsGroupView", "NotificationGroupView")) {
            mutableClassDefBy("Lcom/voxel/simplesearchlauncher/popup/$type;").methods.single {
                it.name == "getArrowColor"
            }.addInstructions(0, """
                invoke-static {p0}, $APPEARANCE->popupColour(Landroid/view/View;)I
                move-result v0
                return v0
            """)
        }
        mutableClassDefBy("Lcom/voxel/simplesearchlauncher/popup/NotificationGroupView;").methods.single {
            it.name == "updateHeader"
        }.addInstructions(0, "invoke-static {p0}, $APPEARANCE->notificationHeader(Landroid/view/View;)V")
    }
}
