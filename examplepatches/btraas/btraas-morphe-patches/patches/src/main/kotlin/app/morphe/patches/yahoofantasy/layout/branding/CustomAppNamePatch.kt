package app.morphe.patches.yahoofantasy.layout.branding

import app.morphe.patcher.patch.resourcePatch
import app.morphe.patcher.patch.stringOption
import app.morphe.patches.yahoofantasy.shared.Constants.COMPATIBILITY_YAHOO_FANTASY
import org.w3c.dom.Element

@Suppress("unused")
val customAppNamePatch = resourcePatch(
    name = "Custom app name",
    description = "Changes the app name shown on the home screen and in the app drawer.",
    default = false,
) {
    compatibleWith(COMPATIBILITY_YAHOO_FANTASY)

    val appNameOption = stringOption(
        key = "appName",
        default = "Yahoo Fantasy Morphe",
        title = "App name",
        description = "The name of the app.",
        required = true,
    ) { !it.isNullOrBlank() }

    execute {
        val appName = appNameOption.value!!

        document("AndroidManifest.xml").use { document ->
            val application = document.getElementsByTagName("application").item(0) as Element
            application.setAttribute("android:label", appName)

            // Launcher activities can declare their own label, which takes precedence.
            for (tag in listOf("activity", "activity-alias")) {
                val nodes = document.getElementsByTagName(tag)
                for (i in 0 until nodes.length) {
                    val node = nodes.item(i) as Element
                    val isLauncher = node.getElementsByTagName("category").let { categories ->
                        (0 until categories.length).any {
                            (categories.item(it) as Element).getAttribute("android:name") ==
                                "android.intent.category.LAUNCHER"
                        }
                    }
                    if (isLauncher && node.hasAttribute("android:label") &&
                        !node.getAttribute("android:name").startsWith("app.morphe.")
                    ) {
                        node.setAttribute("android:label", appName)
                    }
                }
            }
        }
    }
}
