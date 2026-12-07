package app.morphe.patches.mfp.layout.branding

import app.morphe.patcher.patch.resourcePatch
import app.morphe.patcher.patch.stringOption
import app.morphe.patches.mfp.shared.Constants.COMPATIBILITY_MFP
import org.w3c.dom.Element

@Suppress("unused")
val customAppNamePatch = resourcePatch(
    name = "Custom app name",
    description = "Changes the app name shown on the home screen and in the app drawer.",
    default = false
) {
    compatibleWith(COMPATIBILITY_MFP)

    val appNameOption = stringOption(
        key = "appName",
        default = "MFP Morphe",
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
            val activities = document.getElementsByTagName("activity")
            for (i in 0 until activities.length) {
                val activity = activities.item(i) as Element
                val isLauncher = activity.getElementsByTagName("category").let { categories ->
                    (0 until categories.length).any {
                        (categories.item(it) as Element).getAttribute("android:name") ==
                            "android.intent.category.LAUNCHER"
                    }
                }
                if (isLauncher && activity.hasAttribute("android:label") &&
                    !activity.getAttribute("android:name").startsWith("app.morphe.")
                ) {
                    activity.setAttribute("android:label", appName)
                }
            }
        }

        // The launcher activity label is a string resource.
        document("res/values/strings.xml").use { document ->
            val strings = document.getElementsByTagName("string")
            for (i in 0 until strings.length) {
                val string = strings.item(i) as Element
                if (string.getAttribute("name") == "app_name_for_launcher") {
                    string.textContent = appName
                }
            }
        }
    }
}
