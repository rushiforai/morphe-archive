package app.template.patches.universal

// patch: the current patch type (resourcePatch is its deprecated predecessor).
import app.morphe.patcher.patch.patch
// resourceXml: opens an XML file of the APK so it can be edited.
import app.morphe.patcher.patch.resourceXml
import app.morphe.patcher.patch.stringOption

// An activity with one of these categories is shown in the app drawer.
private val LAUNCHER_CATEGORIES = setOf(
    "android.intent.category.LAUNCHER",
    "android.intent.category.LEANBACK_LAUNCHER",
)

@Suppress("unused")
val changeAppNamePatch = patch(
    name = "Change app name",
    description = "Changes the name shown under the app icon.",
    default = false, // Universal patch: the user must switch it on.
) {
    val appName by stringOption(
        key = "appName",
        default = "",
        title = "New app name",
        description = "The name to show under the icon. Leave blank to change nothing.",
        // Blank is allowed (it means "skip"). Otherwise keep it reasonably short.
        validator = { value -> value.isNullOrBlank() || value.trim().length <= 60 },
    )

    execute {
        val newName = appName?.trim().orEmpty()
        if (newName.isEmpty()) {
            println("Change app name: No name entered, skipping")
            return@execute
        }

        resourceXml("AndroidManifest.xml").use { manifest ->
            // The name for the whole app. Written as plain text, not a @string reference,
            // so the app's resources are not touched.
            manifest.elements("application").firstOrNull()
                ?.setAttribute("android:label", newName)

            // The icon in the app drawer shows the label of the launcher activity.
            // If that activity has its own label it wins over the app label,
            // so it must change too. Other screens keep their own titles.
            (manifest.elements("activity") + manifest.elements("activity-alias"))
                .filter { it.hasAttribute("android:label") }
                .filter { activity ->
                    activity.elements("category")
                        .any { it.attribute("android:name") in LAUNCHER_CATEGORIES }
                }
                .forEach { it.setAttribute("android:label", newName) }
        }
        println("Change app name: Set name to \"$newName\"")
    }
}
