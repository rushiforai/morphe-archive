package app.template.patches.joplin.fontswap

import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.resourcePatch
import app.template.patches.shared.chromium.RESTART_ACTIVITY
import org.w3c.dom.Document
import org.w3c.dom.Element

private const val NS = "http://schemas.android.com/apk/res/android"
private const val SETTINGS = "app.fontism.extension.joplin.JoplinFontSettingsActivity"
private const val PROVIDER = "app.fontism.extension.joplin.JoplinFontBridgeProvider"
private const val SHORTCUTS = "morphe_font_shortcuts"
private const val LABEL = "morphe_font_shortcut"

/** Font settings screen, its entries outside the app's own settings, and the startup provider. */
internal val joplinFontSettingsResourcesPatch = resourcePatch {
    execute {
        val packageName = document("AndroidManifest.xml").use { manifest ->
            val application = manifest.getElementsByTagName("application").item(0)
                ?: throw PatchException("Joplin application element not found")
            fun element(name: String, vararg attributes: Pair<String, String>, children: Element.() -> Unit = {}) =
                manifest.createElement(name).apply {
                    attributes.forEach { (key, value) -> setAttributeNS(NS, "android:$key", value) }
                    children()
                }
            application.appendChild(element("provider",
                "name" to PROVIDER,
                "authorities" to "net.cozic.joplin.morphe.font",
                "exported" to "false",
                "initOrder" to "100",
            ))
            application.appendChild(element("activity",
                "name" to SETTINGS,
                "exported" to "true",
                "label" to "Joplin font",
                "theme" to "@android:style/Theme.Material.NoActionBar",
            ) {
                // Opened by the theme patch's entry in Settings > Appearance.
                appendChild(element("intent-filter") {
                    appendChild(element("action", "name" to "android.intent.action.VIEW"))
                    appendChild(element("category", "name" to "android.intent.category.DEFAULT"))
                    appendChild(element("data", "scheme" to "joplin-font", "host" to "settings"))
                })
                // "Additional settings in the app" on Android's app info screen.
                appendChild(element("intent-filter") {
                    appendChild(element("action", "name" to "android.intent.action.APPLICATION_PREFERENCES"))
                    appendChild(element("category", "name" to "android.intent.category.DEFAULT"))
                })
            })
            application.appendChild(element("activity",
                "name" to RESTART_ACTIVITY,
                "exported" to "false",
                "theme" to "@android:style/Theme.Translucent.NoTitleBar",
                "excludeFromRecents" to "true",
                "process" to ":font_restart",
            ))
            val launcher = manifest.launcherActivity()
            if (launcher.childElements("meta-data").any { it.getAttribute("android:name") == "android.app.shortcuts" })
                throw PatchException("Joplin now ships its own app shortcuts file")
            launcher.appendChild(element("meta-data",
                "name" to "android.app.shortcuts",
                "resource" to "@xml/$SHORTCUTS",
            ))
            manifest.documentElement.getAttribute("package")
        }

        // Joplin publishes five shortcuts itself. Before Android 11 five is the limit and one
        // more would make its own call fail, so older releases get an empty list.
        get("res/xml").mkdirs()
        get("res/xml/$SHORTCUTS.xml").writeText(shortcuts(""))
        get("res/xml-v30").mkdirs()
        get("res/xml-v30/$SHORTCUTS.xml").writeText(shortcuts("""
            <shortcut
                android:shortcutId="morphe-joplin-font"
                android:enabled="true"
                android:icon="@android:drawable/ic_menu_edit"
                android:shortcutShortLabel="@string/$LABEL"
                android:shortcutLongLabel="@string/$LABEL">
                <intent
                    android:action="android.intent.action.VIEW"
                    android:targetPackage="$packageName"
                    android:targetClass="$SETTINGS" />
            </shortcut>
        """.trimIndent()))
        decode("res/values")
        document("res/values/strings.xml").use { strings ->
            strings.documentElement.appendChild(strings.createElement("string").apply {
                setAttribute("name", LABEL)
                textContent = "Font"
            })
        }
    }
}

private fun shortcuts(content: String) =
    "<?xml version=\"1.0\" encoding=\"utf-8\"?>\n<shortcuts xmlns:android=\"$NS\">\n$content\n</shortcuts>\n"

private fun Element.childElements(name: String) =
    (0 until childNodes.length).mapNotNull { childNodes.item(it) as? Element }.filter { it.tagName == name }

private fun Document.launcherActivity(): Element {
    val activities = getElementsByTagName("activity").let { nodes ->
        (0 until nodes.length).map { nodes.item(it) as Element }
    }.filter { activity ->
        activity.childElements("intent-filter").any { filter ->
            filter.childElements("category").any { it.getAttribute("android:name") == "android.intent.category.LAUNCHER" }
        }
    }
    return activities.singleOrNull() ?: throw PatchException("Expected one Joplin launcher activity, found ${activities.size}")
}
