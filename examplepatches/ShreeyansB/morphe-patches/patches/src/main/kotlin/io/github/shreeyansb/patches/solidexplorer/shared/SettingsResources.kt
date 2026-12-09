package io.github.shreeyansb.patches.solidexplorer.shared

import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.resourceXml

/**
 * A setting added to the settings screen of the app. The values are stored in the preferences of the app.
 *
 * @param key Preference key, read by the extension.
 * @param category The title string resource of the settings category to add the setting to.
 */
internal sealed class Setting(
    val key: String,
    val title: String,
    val category: String,
)

internal class SettingSwitch(
    key: String,
    title: String,
    val summary: String,
    val defaultValue: Boolean,
    category: String,
) : Setting(key, title, category)

/**
 * A setting with one of a list of values, shown with the label of the selected value as summary.
 *
 * @param entries The values of the setting, with their labels.
 */
internal class SettingList(
    key: String,
    title: String,
    val entries: List<Pair<String, String>>,
    val defaultValue: String,
    category: String,
) : Setting(key, title, category)

/**
 * Adds settings to the settings screen of the app.
 */
internal fun addSettings(vararg settings: Setting) {
    resourceXml("res/values/strings.xml").use { strings ->
        fun addString(name: String, value: String) {
            if (strings.resourceOrNull(name) != null) return
            strings.root.appendChild("string") {
                setAttribute("name", name)
                text = value
            }
        }

        settings.forEach { setting ->
            addString("${setting.key}_title", setting.title)
            when (setting) {
                is SettingSwitch -> addString("${setting.key}_summary", setting.summary)
                is SettingList -> setting.entries.forEach { (value, label) ->
                    addString("${setting.key}_entry_$value", label)
                }
            }
        }
    }

    val lists = settings.filterIsInstance<SettingList>()
    if (lists.isNotEmpty()) {
        resourceXml("res/values/arrays.xml").use { arrays ->
            fun addArray(name: String, items: List<String>) {
                if (arrays.resourceOrNull(name) != null) return
                arrays.root.appendChild("string-array") {
                    setAttribute("name", name)
                    items.forEach { item -> appendChild("item") { text = item } }
                }
            }

            lists.forEach { list ->
                addArray("${list.key}_entries", list.entries.map { (value, _) -> "@string/${list.key}_entry_$value" })
                addArray("${list.key}_values", list.entries.map { (value, _) -> value })
            }
        }
    }

    resourceXml("res/xml/preferences_main.xml").use { preferences ->
        settings.forEach { setting ->
            if (preferences.elements().any { it.attribute("android:key") == setting.key }) {
                return@forEach
            }

            val category = preferences.elements("PreferenceCategory").firstOrNull {
                it.attribute("android:title") == "@string/${setting.category}"
            } ?: preferences.elements("PreferenceCategory").lastOrNull()
            ?: throw PatchException("Could not find a settings category to add ${setting.key} to")

            val tag = when (setting) {
                is SettingSwitch -> "SwitchPreferenceCompat"
                is SettingList -> "ListPreference"
            }
            category.appendChild(tag) {
                setAttribute("android:key", setting.key)
                setAttribute("android:title", "@string/${setting.key}_title")
                when (setting) {
                    is SettingSwitch -> {
                        setAttribute("android:summary", "@string/${setting.key}_summary")
                        setAttribute("android:defaultValue", setting.defaultValue.toString())
                    }

                    is SettingList -> {
                        // The app shows the label of the selected value for "%s", as for its own lists.
                        setAttribute("android:summary", "%s")
                        setAttribute("android:defaultValue", setting.defaultValue)
                        setAttribute("android:entries", "@array/${setting.key}_entries")
                        setAttribute("android:entryValues", "@array/${setting.key}_values")
                    }
                }
            }
        }
    }
}
