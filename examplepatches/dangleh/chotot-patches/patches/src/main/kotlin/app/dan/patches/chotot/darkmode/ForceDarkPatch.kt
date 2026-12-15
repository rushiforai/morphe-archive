package app.dan.patches.chotot.darkmode

import app.dan.patches.chotot.settings.settingsPatch
import app.dan.patches.chotot.shared.Constants.COMPATIBILITY_CHOTOT
import app.morphe.patcher.patch.resourcePatch
import org.w3c.dom.Element

/**
 * Cho Tot has no dark theme (values-night is empty, all themes extend Theme.AppCompat.Light).
 * This enables Android 10+ "Force Dark" on every theme used by an activity. Force Dark only
 * kicks in when the activity configuration is night, which PatchSettings controls through
 * AppCompat night mode (Off / Follow system / Always), so it can be switched at runtime.
 */
@Suppress("unused")
val forceDarkPatch = resourcePatch(
    name = "Dark mode",
    description = "Adds a dark mode using Android Force Dark. Choose Off / Follow system / Always " +
        "in the 'Cài đặt patch' shortcut.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_CHOTOT)
    dependsOn(settingsPatch)

    execute {
        // Collect every theme referenced by <application> and <activity>.
        val themes = mutableSetOf<String>()
        document("AndroidManifest.xml").use { document ->
            listOf("application", "activity", "activity-alias").forEach { tag ->
                val nodes = document.getElementsByTagName(tag)
                for (i in 0 until nodes.length) {
                    val theme = (nodes.item(i) as Element).getAttribute("android:theme")
                    if (theme.startsWith("@style/")) themes += theme.removePrefix("@style/")
                }
            }
        }

        document("res/values/styles.xml").use { document ->
            val styles = document.getElementsByTagName("style")
            for (i in 0 until styles.length) {
                val style = styles.item(i) as Element
                if (style.getAttribute("name") !in themes) continue

                val items = style.getElementsByTagName("item")
                var exists = false
                for (j in 0 until items.length) {
                    val item = items.item(j) as Element
                    if (item.getAttribute("name") == "android:forceDarkAllowed") {
                        item.textContent = "true"
                        exists = true
                    }
                }
                if (!exists) {
                    style.appendChild(document.createElement("item").apply {
                        setAttribute("name", "android:forceDarkAllowed")
                        textContent = "true"
                    })
                }
            }
        }
    }
}
