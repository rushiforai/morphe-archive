package app.template.patches.firefox

import app.template.patches.shared.Constants.APP_FIREFOX
import app.template.patches.shared.Constants.APP_NIGHTLY
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.instructionsOrNull
import app.morphe.patcher.patch.mutableClassDefBy
import app.morphe.patcher.patch.ApkFileType
import app.morphe.patcher.patch.AppTarget
import app.morphe.patcher.patch.Compatibility
import app.morphe.patcher.patch.document
import app.morphe.patcher.patch.listDecodableFiles
import app.morphe.patcher.patch.patch
import app.morphe.patcher.patch.resourceFile
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import org.w3c.dom.Document
import org.w3c.dom.Element

private const val MODS = "Lapp/template/extension/FirefoxMods;"
private var appPackage = "org.mozilla.firefox"
internal const val PICKER = "app.template.extension.FirefoxMods\$OptionActivity"

private val FIREFOX_UI = Compatibility(
    name = "Firefox",
    packageName = "org.mozilla.firefox",
    apkFileType = ApkFileType.APK,
    appIconColor = 0xFF7139,
    targets = listOf(
        AppTarget(version = "162.0.3", isExperimental = true),
        AppTarget(version = "161.0.1", isExperimental = true),
    ),
)

private val WALLPAPER_ICON = """<?xml version="1.0" encoding="utf-8"?>
<vector xmlns:android="http://schemas.android.com/apk/res/android"
    android:width="24dp" android:height="24dp"
    android:viewportWidth="24" android:viewportHeight="24"
    android:tint="?android:attr/textColorPrimary">
    <path android:fillColor="#FFFFFFFF"
        android:pathData="M21,19V5c0,-1.1 -0.9,-2 -2,-2H5c-1.1,0 -2,0.9 -2,2v14c0,1.1 0.9,2 2,2h14c1.1,0 2,-0.9 2,-2zM8.5,13.5l2.5,3.01L14.5,12l4.5,6H5l3.5,-4.5z" />
</vector>
"""

private val ADVANCED_ICON = """<?xml version="1.0" encoding="utf-8"?>
<vector xmlns:android="http://schemas.android.com/apk/res/android"
    android:width="24dp" android:height="24dp"
    android:viewportWidth="24" android:viewportHeight="24"
    android:tint="?android:attr/textColorPrimary">
    <path android:fillColor="#FFFFFFFF"
        android:pathData="M22.7,19l-9.1,-9.1c0.9,-2.3 0.4,-5 -1.5,-6.9c-2,-2 -5,-2.4 -7.4,-1.3L9,6L6,9L1.6,4.7C0.4,7.1 0.9,10.1 2.9,12.1c1.9,1.9 4.6,2.4 6.9,1.5l9.1,9.1c0.4,0.4 1,0.4 1.4,0l2.3,-2.3c0.5,-0.4 0.5,-1.1 0.1,-1.4z" />
</vector>
"""

private val DEVELOPER_ICON = """<?xml version="1.0" encoding="utf-8"?>
<vector xmlns:android="http://schemas.android.com/apk/res/android"
    android:width="24dp" android:height="24dp"
    android:viewportWidth="24" android:viewportHeight="24"
    android:tint="?android:attr/textColorPrimary">
    <path android:fillColor="#FFFFFFFF"
        android:pathData="M9.4,16.6L4.8,12l4.6,-4.6L8,6l-6,6l6,6zM14.6,16.6l4.6,-4.6l-4.6,-4.6L16,6l6,6l-6,6z" />
</vector>
"""

// Used in order when no matching icon is free.
private val SPARE_ICONS = listOf(
    "mozac_ic_settings_24",
    "mozac_ic_globe_24",
    "mozac_ic_lock_24",
    "mozac_ic_key_24",
    "mozac_ic_shield_24",
    "mozac_ic_star_fill_24",
    "mozac_ic_bookmark_24",
    "mozac_ic_history_24",
    "mozac_ic_clock_24",
    "mozac_ic_tab_24",
    "mozac_ic_home_24",
    "mozac_ic_search_24",
    "mozac_ic_share_24",
    "mozac_ic_download_24",
    "mozac_ic_link_24",
    "mozac_ic_image_24",
    "mozac_ic_pin_24",
    "mozac_ic_delete_24",
    "mozac_ic_notification_24",
    "mozac_ic_translate_24",
    "mozac_ic_login_24",
    "mozac_ic_credit_card_24",
    "mozac_ic_accessibility_24",
    "mozac_ic_tool_24",
    "mozac_ic_extension_24",
    "mozac_ic_information_24",
    "mozac_ic_help_24",
    "mozac_ic_warning_24",
    "mozac_ic_grid_add_24",
    "mozac_ic_folder_24",
    "mozac_ic_add_24",
    "mozac_ic_edit_24",
    "mozac_ic_sync_24",
    "mozac_ic_cloud_24",
    "mozac_ic_device_mobile_24",
    "mozac_ic_reading_list_24",
    "mozac_ic_private_mode_24",
    "mozac_ic_data_clearance_24",
    "mozac_ic_lightning_24",
    "mozac_ic_night_mode_24",
    "mozac_ic_sun_24",
    "mozac_ic_camera_24",
    "mozac_ic_microphone_24",
    "mozac_ic_qr_code_24",
    "mozac_ic_print_24",
    "mozac_ic_save_24",
    "mozac_ic_email_mask_24",
    "mozac_ic_sparkle_24",
    "mozac_ic_sliders_24",
    "mozac_ic_top_24",
    "mozac_ic_bottom_24",
    "mozac_ic_back_24",
    "mozac_ic_forward_24",
    "mozac_ic_external_link_24",
    "mozac_ic_experiments_24",
    "mozac_ic_quality_24",
    "mozac_ic_broken_lock_24",
    "mozac_ic_checkmark_24",
    "mozac_ic_play_24",
    "mozac_ic_pause_24",
    "mozac_ic_stop_24",
    "mozac_ic_zoom_in_24",
    "mozac_ic_text_size_24",
    "mozac_ic_app_menu_24",
    "mozac_ic_ellipsis_vertical_24",
    "mozac_ic_whats_new_24",
    "mozac_ic_collection_24",
    "mozac_ic_document_24",
    "mozac_ic_kebab_24",
)

private val ICONS = listOf(
    "wallpaper" to listOf("mozac_ic_image_24"),
    "sponsored" to listOf("mozac_ic_star_fill_24", "mozac_ic_star_24"),
    "frecent" to listOf("mozac_ic_history_24"),
    "frequent" to listOf("mozac_ic_history_24"),
    "shortcut" to listOf("mozac_ic_pin_24", "mozac_ic_grid_add_24"),
    "top_sites" to listOf("mozac_ic_pin_24"),
    "weather" to listOf("mozac_ic_sun_24", "mozac_ic_brightness_24"),
    "privacy" to listOf("mozac_ic_shield_24", "mozac_ic_lock_24"),
    "tracking" to listOf("mozac_ic_shield_24"),
    "bookmark" to listOf("mozac_ic_bookmark_tray_24", "mozac_ic_bookmark_24"),
    "history" to listOf("mozac_ic_history_24"),
    "recent" to listOf("mozac_ic_history_24", "mozac_ic_clock_24"),
    "continue" to listOf("mozac_ic_tab_24"),
    "tab" to listOf("mozac_ic_tab_24", "mozac_ic_tablet_24"),
    "homepage" to listOf("mozac_ic_home_24"),
    "home" to listOf("mozac_ic_home_24"),
    "search" to listOf("mozac_ic_search_24"),
    "password" to listOf("mozac_ic_login_24", "mozac_ic_lock_24"),
    "login" to listOf("mozac_ic_login_24"),
    "address" to listOf("mozac_ic_location_24"),
    "credit" to listOf("mozac_ic_credit_card_24"),
    "download" to listOf("mozac_ic_download_24"),
    "notification" to listOf("mozac_ic_notification_24"),
    "language" to listOf("mozac_ic_globe_24"),
    "translat" to listOf("mozac_ic_translate_24"),
    "theme" to listOf("mozac_ic_appearance_24", "mozac_ic_night_mode_fill_24"),
    "toolbar" to listOf("mozac_ic_tool_24", "mozac_ic_appearance_24"),
    "accessib" to listOf("mozac_ic_accessibility_24"),
    "site_perm" to listOf("mozac_ic_permission_24", "mozac_ic_settings_24"),
    "permission" to listOf("mozac_ic_settings_24"),
    "data" to listOf("mozac_ic_data_clearing_24", "mozac_ic_delete_24"),
    "delete" to listOf("mozac_ic_delete_24"),
    "clear" to listOf("mozac_ic_delete_24"),
    "private" to listOf("mozac_ic_private_mode_24"),
    "sync" to listOf("mozac_ic_sync_24"),
    "account" to listOf("mozac_ic_avatar_circle_24", "mozac_ic_account_24"),
    "https" to listOf("mozac_ic_lock_24"),
    "dns" to listOf("mozac_ic_lock_24", "mozac_ic_globe_24"),
    "cookie" to listOf("mozac_ic_cookies_24", "mozac_ic_shield_24"),
    "extension" to listOf("mozac_ic_extension_24"),
    "addon" to listOf("mozac_ic_extension_24"),
    "about" to listOf("mozac_ic_information_24"),
    "help" to listOf("mozac_ic_help_24"),
    "debug" to listOf("mozac_ic_bug_24"),
    "rate" to listOf("mozac_ic_star_24"),
    "share" to listOf("mozac_ic_share_android_24", "mozac_ic_share_24"),
    "link" to listOf("mozac_ic_link_24"),
    "camera" to listOf("mozac_ic_camera_24"),
    "microphone" to listOf("mozac_ic_microphone_24"),
    "location" to listOf("mozac_ic_location_24"),
    "autoplay" to listOf("mozac_ic_play_24"),
    "voice" to listOf("mozac_ic_microphone_24"),
    "clipboard" to listOf("mozac_ic_clipboard_24"),
    "suggest" to listOf("mozac_ic_search_24"),
    "shape" to listOf("mozac_ic_appearance_24"),
    "width" to listOf("mozac_ic_appearance_24"),
    "height" to listOf("mozac_ic_appearance_24"),
    "style" to listOf("mozac_ic_appearance_24"),
    "transparency" to listOf("mozac_ic_appearance_24"),
    "corner" to listOf("mozac_ic_appearance_24"),
    "scroll" to listOf("mozac_ic_tool_24", "mozac_ic_appearance_24"),
    "gap" to listOf("mozac_ic_appearance_24"),
)

private val DEFAULT_ICON = """<?xml version="1.0" encoding="utf-8"?>
<vector xmlns:android="http://schemas.android.com/apk/res/android"
    android:width="24dp" android:height="24dp"
    android:viewportWidth="24" android:viewportHeight="24"
    android:tint="?android:attr/textColorPrimary">
    <path android:fillColor="#FFFFFFFF"
        android:pathData="M3,17v2h6v-2H3zM3,5v2h10V5H3zM13,21v-2h8v-2h-8v-2h-2v6h2zM7,9v2H3v2h4v2h2V9H7zM21,13v-2H11v2h10zM15,9h2V7h4V5h-4V3h-2v6z" />
</vector>
"""

private object HomeActivityOnCreate : Fingerprint(
    definingClass = "Lorg/mozilla/fenix/HomeActivity;",
    name = "onCreate",
    parameters = listOf("Landroid/os/Bundle;"),
)

@Suppress("unused")
val pillAndWallpaperPatch = patch(
    name = "Floating navigation bar and custom wallpaper",
    description = "Floating navigation bar while browsing, with options inside Customize and Homepage settings. Also enables menu customization.",
    default = true,
) {
    compatibleWith(APP_FIREFOX, APP_NIGHTLY)

    extendWith("extensions/extension.mpe")

    execute {
        HomeActivityOnCreate.method.addInstructions(
            0,
            "invoke-static/range { p0 .. p0 }, $MODS->install(Landroid/app/Activity;)V",
        )

        // No descriptions on the first settings page. Its own class says which page that is.
        val settingsPage = mutableClassDefBy("Lorg/mozilla/fenix/settings/SettingsFragment;").methods
            .firstOrNull { it.name == "onViewCreated" }
            ?: throw PatchException("Main settings page not found.")
        settingsPage.addInstructions(
            0,
            "invoke-static/range { p1 .. p1 }, $MODS->mainPage(Landroid/view/View;)V",
        )

        // Radio rows with a description: title and text stacked and centered, like the
        // two-line rows of Android's settings. Rows without one look as before.
        val radioLayouts = listDecodableFiles("res/**").filter {
            it.startsWith("res/layout") && it.endsWith("/preference_widget_radiobutton.xml")
        }
        if (radioLayouts.isEmpty()) throw PatchException("Radio row layout not found.")
        radioLayouts.forEach { path ->
            document(path).use { xml ->
                val all = xml.getElementsByTagName("*")
                val views = (0 until all.length).map { all.item(it) as Element }
                fun view(id: String) = views.firstOrNull { it.getAttribute("android:id").endsWith(id) }
                    ?: throw PatchException("Radio row view not found: $id")

                xml.documentElement.apply {
                    setAttribute("android:minHeight", "56dp")
                    setAttribute("android:paddingTop", "8dp")
                    setAttribute("android:paddingBottom", "8dp")
                }
                view("id/radio_button").setAppAttribute("layout_constraintBottom_toBottomOf", "parent")
                view("id/title").apply {
                    removeAttribute("android:minHeight")
                    removeAttribute("app:layout_constraintTop_toTopOf")
                    setAppAttribute("layout_constraintTop_toTopOf", "parent")
                    setAppAttribute("layout_constraintBottom_toTopOf", "@id/widget_summary")
                    setAppAttribute("layout_constraintVertical_chainStyle", "packed")
                }
                view("id/widget_summary").apply {
                    setAttribute("android:textSize", "14sp")
                    setAttribute("android:layout_marginTop", "2dp")
                }
            }
        }

        // The default homepage background has its own colors (pink in light mode), so it did
        // not match the status bar. Give it the browser's surface color.
        val gradient = mutableClassDefBy("Lorg/mozilla/fenix/home/ui/WallpaperBackgroundKt;").methods
            .firstOrNull { it.name == "GradientWallpaper" }
            ?: throw PatchException("Homepage background not found.")
        val drawing = gradient.instructionsOrNull!!.toList()
        val colors = drawing.indices.filter {
            val call = (drawing[it] as? ReferenceInstruction)?.reference as? MethodReference
            call != null && call.returnType == "J" && call.parameterTypes.size == 2 &&
                call.parameterTypes[0].toString() == "I" &&
                drawing[it + 1].opcode == Opcode.MOVE_RESULT_WIDE
        }
        if (colors.size != 2) throw PatchException("Homepage background colors not found.")
        colors.reversed().forEach {
            val register = (drawing[it + 1] as OneRegisterInstruction).registerA
            gradient.addInstructions(
                it + 2,
                """
                    invoke-static/range { v$register .. v${register + 1} }, Lapp/template/extension/Backdrop;->gradient(J)J
                    move-result-wide v$register
                """,
            )
        }

        // Register the screen that shows the option dialogs.
        document("AndroidManifest.xml").use { manifest ->
            appPackage = manifest.documentElement.getAttribute("package")
            val activity = manifest.createElement("activity").apply {
                setAttribute("android:name", PICKER)
                setAttribute("android:exported", "false")
                setAttribute("android:theme", "@android:style/Theme.Translucent.NoTitleBar")
            }
            manifest.getElementsByTagName("application").item(0).appendChild(activity)
        }

        // Bar options, in Settings > Customize.
        document("res/xml/customization_preferences.xml").use { xml ->
            val category = xml.createElement("androidx.preference.PreferenceCategory").apply {
                setAttribute("android:title", "Navigation bar")
                setAttribute("android:key", "fxmods_cat_nav")
                setAttribute("android:layout", "@layout/preference_cat_style")
            }
            category.addRow(xml, "shape", "Shape", "Portrait and landscape layouts")
            category.addRow(xml, "width", "Width", "How wide the floating bar is")
            category.addRow(xml, "height", "Height", "Make the bar taller or shorter")
            category.addRow(xml, "bottom_gap", "Bottom gap", "Distance from the bottom of the screen")
            category.addRow(xml, "style", "Style", "Solid, tinted or inset pill")
            xml.documentElement.appendChild(category)
            val address = xml.createElement("androidx.preference.PreferenceCategory").apply {
                setAttribute("android:title", "Address bar")
                setAttribute("android:key", "fxmods_cat_address")
                setAttribute("android:layout", "@layout/preference_cat_style")
            }
            address.addRow(xml, "corners", "Address bar corner size", "Roundness of the address bar")
            address.addRow(xml, "corner_style", "Address bar design", "Default or rounded corners")
            address.addRow(xml, "scroll", "When scrolling", "Keep, hide, or keep a curved status bar")
            address.addRow(xml, "progress", "Loading bar", "Firefox default, or a thin line with adjustable thickness")
            xml.documentElement.appendChild(address)
            val pages = xml.createElement("androidx.preference.PreferenceCategory").apply {
                setAttribute("android:title", "Settings pages")
                setAttribute("android:layout", "@layout/preference_cat_style")
            }
            pages.addRow(xml, "spacing", "Spacing", "Compact, cozy, normal, comfortable or spacious")
            xml.documentElement.appendChild(pages)
        }

        // Hide Sync Debug. The row stays for Firefox's code, but takes no space.
        resourceFile("res/layout/fxmods_hidden.xml", false).writeText(
            """<View xmlns:android="http://schemas.android.com/apk/res/android" """ +
                """android:layout_width="0dp" android:layout_height="0dp" android:visibility="gone" />""",
        )
        document("res/xml/preferences.xml").use { xml ->
            val all = xml.documentElement.getElementsByTagName("*")
            (0 until all.length).map { all.item(it) as Element }
                .filter { it.getAttribute("android:key").endsWith("/pref_key_sync_debug") }
                .forEach { it.setAttribute("android:layout", "@layout/fxmods_hidden") }
        }

        // Split the long General list into smaller categories.
        document("res/xml/preferences.xml").use { xml ->
            fun find(key: String) = xml.documentElement.getElementsByTagName("*").let { all ->
                (0 until all.length).map { all.item(it) as Element }
                    .firstOrNull { it.getAttribute("android:key").endsWith("/pref_key_$key") }
            }
            val general = find("passwords")?.parentNode as? Element ?: return@use
            val after = general.nextSibling
            listOf(
                "Passwords and payments" to listOf("passwords", "email_masks", "credit_cards"),
                "Language and accessibility" to listOf("accessibility", "language", "translation"),
                "Extras" to listOf("page_summaries", "ai_controls", "import_bookmarks", "make_default_browser"),
            ).forEach { (title, keys) ->
                val group = xml.createElement("androidx.preference.PreferenceCategory")
                group.setAttribute("android:title", title)
                group.setAttribute("android:layout", "@layout/preference_cat_style")
                keys.mapNotNull { find(it) }.filter { it.parentNode === general }
                    .forEach { group.appendChild(it) }
                general.parentNode.insertBefore(group, after)
            }
        }

        // All headings start at the left edge, on every settings page.
        listDecodableFiles("res/**")
            .filter { it.startsWith("res/xml") && it.endsWith("preferences.xml") }
            .forEach { path ->
                document(path).use { xml ->
                    val all = xml.documentElement.getElementsByTagName("*")
                    (0 until all.length).map { all.item(it) as Element }
                        .filter { it.tagName.endsWith("PreferenceCategory") }
                        .forEach {
                            it.removeAttribute("android:iconSpaceReserved")
                            it.setAppAttribute("iconSpaceReserved", "false")
                        }
                }
            }

        // Every kind of heading uses the same left edge, size and colour.
        listDecodableFiles("res/**")
            .filter { it.startsWith("res/layout") }
            .filter {
                val file = it.substringAfterLast('/')
                file.startsWith("preference_cat") && file != "preference_category_empty.xml"
            }
            .forEach { path ->
                document(path).use { xml ->
                    val all = xml.getElementsByTagName("*")
                    (0 until all.length).map { all.item(it) as Element }
                        .filter { it.getAttribute("android:id").endsWith("/title") }
                        .forEach {
                            it.setAttribute("android:layout_marginStart", "16dp")
                            it.setAttribute("android:paddingStart", "0dp")
                            it.setAttribute("android:minHeight", "40dp")
                            it.setAttribute("android:textSize", "14sp")
                            it.setAttribute("android:textColor", "?android:attr/colorAccent")
                        }
                }
            }

        // Each category shows its main rows, then "More" (built into AndroidX Preference).
        document("res/xml/preferences.xml").use { xml ->
            val all = xml.documentElement.getElementsByTagName("*")
            val rows = (0 until all.length).map { all.item(it) as Element }
            fun key(row: Element) = row.getAttribute("android:key").substringAfterLast('/')
            val first = listOf(
                "pref_key_private_browsing", "pref_key_site_permissions", "pref_key_notifications",
                "pref_key_addons", "pref_key_downloads", "pref_key_rate", "pref_key_about",
            )
            val last = listOf("pref_key_install_local_addon", "pref_key_override_amo_collection")
            rows.filter { it.tagName.endsWith("PreferenceCategory") }.forEachIndexed { index, group ->
                val children = (0 until group.childNodes.length)
                    .mapNotNull { group.childNodes.item(it) as? Element }
                children.sortedBy {
                    when {
                        key(it) in first -> first.indexOf(key(it))
                        key(it) in last -> 200
                        else -> 100
                    }
                }.forEach { group.appendChild(it) }
                val keys = children.map(::key)
                if ("pref_key_account" in keys || "pref_key_customize" in keys) return@forEachIndexed
                val shown = if ("pref_key_addons" in keys || "pref_key_about" in keys) 2 else 3
                if (!group.hasAttribute("android:key")) group.setAttribute("android:key", "fxmods_group_$index")
                group.setAppAttribute("initialExpandedChildrenCount", shown.toString())
            }
        }

        // Developer tools sit behind one "Developer settings" row in About.
        document("res/xml/preferences.xml").use { xml ->
            val all = xml.documentElement.getElementsByTagName("*")
            val rows = (0 until all.length).map { all.item(it) as Element }
            val tools = listOf("debug_settings", "nimbus_experiments", "start_profiler").mapNotNull { name ->
                rows.firstOrNull { it.getAttribute("android:key").endsWith("/pref_key_$name") }
            }
            val about = tools.firstOrNull()?.parentNode as? Element ?: return@use
            val group = xml.createElement("androidx.preference.PreferenceCategory")
            group.setAttribute("android:key", "fxmods_developer")
            group.setAttribute("android:layout", "@layout/fxmods_hidden")
            group.setAppAttribute("initialExpandedChildrenCount", "0")
            tools.forEach { group.appendChild(it) }
            about.parentNode.insertBefore(group, about.nextSibling)
        }

        // The "More" row: three dots, the word More, and no list of hidden titles.
        val resources = listDecodableFiles("res/**")
        val arrows = resources.filter {
            it.startsWith("res/drawable") && it.endsWith("/ic_arrow_down_24dp.xml")
        }
        if (arrows.isEmpty()) throw PatchException("Expand button icon not found.")
        arrows.forEach {
            resourceFile(it).writeText(
                """<vector xmlns:android="http://schemas.android.com/apk/res/android" """ +
                    """android:width="24dp" android:height="24dp" android:viewportWidth="24" """ +
                    """android:viewportHeight="24" android:tint="?android:attr/textColorPrimary">""" +
                    """<path android:fillColor="#FFFFFFFF" android:pathData="M6,10a2,2 0,1 0,0.01 0z""" +
                    """M12,10a2,2 0,1 0,0.01 0zM18,10a2,2 0,1 0,0.01 0z"/></vector>""",
            )
        }
        resources.filter { it.startsWith("res/values") && it.endsWith("/strings.xml") }.forEach { path ->
            document(path).use { xml ->
                val strings = xml.getElementsByTagName("string")
                (0 until strings.length).map { strings.item(it) as Element }
                    .filter { it.getAttribute("name") == "expand_button_title" }
                    .forEach { it.textContent = "More" }
            }
        }
        resources.filter { it.startsWith("res/layout") && it.endsWith("/expand_button.xml") }.forEach { path ->
            document(path).use { xml ->
                val views = xml.getElementsByTagName("*")
                (0 until views.length).map { views.item(it) as Element }
                    .filter { it.getAttribute("android:id").endsWith("/summary") }
                    .forEach { it.setAttribute("android:layout_height", "0dp") }
            }
        }

        // Icon of the "Advanced" row (used by the extension).
        resourceFile("res/drawable/fxmods_ic_advanced.xml", false).apply {
            parentFile!!.mkdirs()
            writeText(ADVANCED_ICON)
        }

        resourceFile("res/drawable/fxmods_ic_developer.xml", false).writeText(DEVELOPER_ICON)

        // Icon of the wallpaper row.
        resourceFile("res/drawable/fxmods_ic_wallpaper.xml", false).apply {
            parentFile!!.mkdirs()
            writeText(WALLPAPER_ICON)
        }

        // Wallpaper, in Settings > Homepage.
        document("res/xml/home_preferences.xml").use { xml ->
            val root = xml.documentElement
            val built = (0 until root.getElementsByTagName("*").length)
                .map { root.getElementsByTagName("*").item(it) as Element }
                .firstOrNull { it.getAttribute("android:key").endsWith("/pref_key_show_homepage_weather_widget") }
            val menu = root.addRow(xml, "weather_pill", "Widgets", "Weather, size, shape and position")
            if (built != null) {
                built.setAttribute("android:layout", "@layout/fxmods_hidden")
                built.parentNode.insertBefore(menu, built)
            }
        }

        // An icon on every settings row that has none, so all titles line up.
        val files = listDecodableFiles("res/**")
        val drawables = files.filter { it.startsWith("res/drawable") }
            .map { it.substringAfterLast('/').substringBefore('.') }
            .toSet()
        resourceFile("res/drawable/fxmods_ic_default.xml", false).writeText(DEFAULT_ICON)

        files.filter { it.startsWith("res/xml") && it.endsWith("preferences.xml") }.forEach { path ->
            document(path).use { xml ->
                val all = xml.documentElement.getElementsByTagName("*")
                val used = mutableSetOf<String>()
                val spare = SPARE_ICONS.filter { it in drawables }
                for (i in 0 until all.length) {
                    val row = all.item(i) as Element
                    if (row.tagName.endsWith("PreferenceCategory") || row.tagName.endsWith("PreferenceScreen")) continue
                    if (!row.hasAttribute("android:title") && !row.hasAttribute("android:key")) continue
                    val name = if (row.hasAttribute("app:icon")) "app:icon" else "android:icon"
                    val own = row.getAttribute(name)
                    // Keep an icon Firefox chose, unless another row on this page already has it.
                    if (own.isNotEmpty() && used.add(own.substringAfter('/'))) continue
                    row.removeAttribute("app:iconSpaceReserved")
                    row.removeAttribute("android:iconSpaceReserved")
                    val text = (row.getAttribute("android:key") + " " + row.getAttribute("android:title")).lowercase()
                    val matches = ICONS.filter { (word, _) -> word in text }.flatMap { it.second }
                    val icon = (matches + spare).firstOrNull { it in drawables && it !in used }
                        ?: "fxmods_ic_default"
                    used.add(icon)
                    row.setAttribute(name, "@drawable/$icon")
                }
            }
        }
    }
}

/**
 * Sets an app: attribute. Firefox's built XML files only declare the "app" prefix
 * if they already use it, so declare it first or Morphe fails with "Undefined Prefix: app".
 */
internal fun Element.setAppAttribute(name: String, value: String) {
    val root = ownerDocument.documentElement
    if (!root.hasAttribute("xmlns:app")) {
        root.setAttribute("xmlns:app", "http://schemas.android.com/apk/res-auto")
    }
    setAttribute("app:$name", value)
}

/** Adds a settings row that opens one of the option dialogs. */
private fun Element.addRow(xml: Document, option: String, title: String, summary: String): Element {
    val row = xml.createElement("androidx.preference.Preference")
    row.setAttribute("android:title", title)
    row.setAttribute("android:summary", summary)
    row.setAppAttribute("iconSpaceReserved", "false")
    val intent = xml.createElement("intent")
    intent.setAttribute("android:action", option)
    intent.setAttribute("android:targetPackage", appPackage)
    intent.setAttribute("android:targetClass", PICKER)
    row.appendChild(intent)
    appendChild(row)
    return row
}
