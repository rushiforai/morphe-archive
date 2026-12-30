package app.southstar21.util

import app.morphe.patcher.patch.resourcePatch
import org.w3c.dom.Element

/**
 * Lets a theme's page on the web open the app: its button's link starts with [scheme], one per app, which
 * the extension's LinkActivity takes. It is exported, as the browser is another app to Android, and it only
 * ever shows the theme.
 */
fun themeLinksPatch(scheme: String) = resourcePatch {
    execute {
        document("AndroidManifest.xml").use { document ->
            val application = document.documentElement.getElementsByTagName("application").item(0) as Element
            val activity = document.createElement("activity").apply {
                setAttribute("android:name", "app.southstar21.extension.shared.community.LinkActivity")
                setAttribute("android:exported", "true")
                setAttribute("android:theme", "@android:style/Theme.NoDisplay")
                setAttribute("android:taskAffinity", "")
                setAttribute("android:excludeFromRecents", "true")
            }
            val filter = document.createElement("intent-filter")
            fun add(tag: String, vararg attributes: Pair<String, String>) = filter.appendChild(
                document.createElement(tag).apply {
                    attributes.forEach { (name, value) -> setAttribute("android:$name", value) }
                },
            )
            add("action", "name" to "android.intent.action.VIEW")
            add("category", "name" to "android.intent.category.DEFAULT")
            add("category", "name" to "android.intent.category.BROWSABLE")
            add("data", "scheme" to scheme, "host" to "theme")
            activity.appendChild(filter)
            application.appendChild(activity)
        }
    }
}
