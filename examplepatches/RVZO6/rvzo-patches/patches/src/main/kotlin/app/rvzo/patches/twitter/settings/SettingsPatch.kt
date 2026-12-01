package app.rvzo.patches.twitter.settings

import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.patch
import app.morphe.patcher.patch.resourceXml
import app.rvzo.patches.twitter.shared.Constants.COMPATIBILITY_X

private const val SETTINGS_ACTIVITY = "app.rvzo.extension.settings.RvzoSettingsActivity"
private const val SHORTCUT_ID = "rvzo_settings"
private const val LABEL_RESOURCE = "rvzo_settings_label"

/**
 * Adds the "RVZO6 settings" screen. It opens from a row in X's sidebar (after Settings) and from
 * a launcher shortcut (long-press the X icon). Other patches depend on this one for their settings.
 */
val settingsPatch = patch(
    description = "Adds the RVZO6 settings screen, a sidebar row and a launcher shortcut to open it.",
) {
    compatibleWith(COMPATIBILITY_X)
    extendWith("extensions/extension.mpe")

    execute {
        addDrawerSettingsRow()

        var packageName: String? = null

        resourceXml("AndroidManifest.xml").use { manifest ->
            packageName = manifest.root.attribute("package")
            val application = manifest.root.elements("application").firstOrNull()
                ?: throw PatchException("The manifest has no application element")
            if (application.elementByAttributeOrNull("android:name", SETTINGS_ACTIVITY) == null) {
                application.appendChild("activity") {
                    setAttribute("android:name", SETTINGS_ACTIVITY)
                    // The launcher shortcut needs to start it.
                    setAttribute("android:exported", "true")
                    setAttribute("android:label", "@string/$LABEL_RESOURCE")
                    setAttribute("android:theme", "@android:style/Theme.DeviceDefault")
                }
            }
        }

        resourceXml("res/values/strings.xml").use { strings ->
            if (strings.root.elementByAttributeOrNull("name", LABEL_RESOURCE) == null) {
                strings.root.appendChild("string") {
                    setAttribute("name", LABEL_RESOURCE)
                    text = "RVZO6 settings"
                }
            }
        }

        // Static shortcut labels must be string resources. Put the shortcut first, because
        // launchers show only the first few shortcuts.
        resourceXml("res/xml/shortcuts.xml").use { shortcuts ->
            if (shortcuts.root.elementByAttributeOrNull("android:shortcutId", SHORTCUT_ID) == null) {
                shortcuts.root.insertChild(0, "shortcut") {
                    setAttribute("android:shortcutId", SHORTCUT_ID)
                    setAttribute("android:enabled", "true")
                    setAttribute("android:shortcutShortLabel", "@string/$LABEL_RESOURCE")
                    setAttribute("android:shortcutLongLabel", "@string/$LABEL_RESOURCE")
                    appendChild("intent") {
                        setAttribute("android:action", "android.intent.action.VIEW")
                        setAttribute("android:targetPackage", packageName ?: "com.twitter.android")
                        setAttribute("android:targetClass", SETTINGS_ACTIVITY)
                    }
                }
            }
        }
    }
}
