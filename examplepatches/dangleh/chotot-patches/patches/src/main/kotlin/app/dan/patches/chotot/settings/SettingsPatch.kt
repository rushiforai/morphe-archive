package app.dan.patches.chotot.settings

import app.dan.patches.chotot.shared.Constants.COMPATIBILITY_CHOTOT
import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.patch.resourcePatch
import org.w3c.dom.Element

const val EXTENSION_PACKAGE = "Lapp/dan/extension"
const val SETTINGS_CLASS = "$EXTENSION_PACKAGE/PatchSettings;"
private const val SETTINGS_ACTIVITY = "app.dan.extension.PatchSettingsActivity"

object ChototAppOnCreateFingerprint : Fingerprint(
    definingClass = "Lcom/chotot/vn/ChototApp;",
    name = "onCreate",
    returnType = "V",
    parameters = listOf(),
)

private val settingsResourcePatch = resourcePatch {
    execute {
        // 1. Strings for the launcher shortcut.
        document("res/values/strings.xml").use { document ->
            val resources = document.documentElement
            listOf(
                "dan_patch_settings_short" to "Cài đặt patch",
                "dan_patch_settings_long" to "Cài đặt patch (quảng cáo, hiệu năng, giao diện tối)",
            ).forEach { (name, value) ->
                resources.appendChild(document.createElement("string").apply {
                    setAttribute("name", name)
                    textContent = value
                })
            }
        }

        // 2. Register the settings activity.
        document("AndroidManifest.xml").use { document ->
            val application = document.getElementsByTagName("application").item(0) as Element
            application.appendChild(document.createElement("activity").apply {
                setAttribute("android:name", SETTINGS_ACTIVITY)
                setAttribute("android:label", "@string/dan_patch_settings_short")
                setAttribute("android:theme", "@android:style/Theme.DeviceDefault.Light.DarkActionBar")
                setAttribute("android:exported", "true")
            })
        }

        // 3. Add a launcher shortcut (long-press the app icon) next to the existing one.
        document("res/xml/shortcuts.xml").use { document ->
            val shortcuts = document.documentElement
            val existing = document.getElementsByTagName("shortcut").item(0) as Element?
            val shortcut = document.createElement("shortcut").apply {
                setAttribute("android:shortcutId", "dan_patch_settings")
                setAttribute("android:enabled", "true")
                setAttribute("android:shortcutShortLabel", "@string/dan_patch_settings_short")
                setAttribute("android:shortcutLongLabel", "@string/dan_patch_settings_long")
                existing?.getAttribute("android:icon")?.takeIf { it.isNotEmpty() }?.let {
                    setAttribute("android:icon", it)
                }
            }
            shortcut.appendChild(document.createElement("intent").apply {
                setAttribute("android:action", "android.intent.action.VIEW")
                setAttribute("android:targetPackage", "com.chotot.vn")
                setAttribute("android:targetClass", SETTINGS_ACTIVITY)
            })
            shortcuts.appendChild(shortcut)
        }
    }
}

/**
 * Internal patch shared by all runtime-toggleable patches: merges the extension,
 * initializes PatchSettings in Application.onCreate and adds the settings screen.
 */
val settingsPatch = bytecodePatch {
    compatibleWith(COMPATIBILITY_CHOTOT)
    dependsOn(settingsResourcePatch)
    extendWith("extensions/extension.mpe")

    execute {
        ChototAppOnCreateFingerprint.method.addInstructions(
            0,
            // onCreate has 18 registers, so p0 is v17: non-range invoke only addresses v0-v15.
            "invoke-static/range {p0 .. p0}, $SETTINGS_CLASS->init(Landroid/app/Application;)V"
        )
    }
}
