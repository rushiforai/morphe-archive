package app.template.patches.zalo

import app.morphe.patcher.patch.resourcePatch
import app.morphe.patcher.patch.stringOption
import org.w3c.dom.Element
import java.nio.file.Files
import java.nio.file.StandardCopyOption

private val DPI_BUCKETS = listOf("mdpi", "hdpi", "xhdpi", "xxhdpi", "xxxhdpi")
private val ICON_FILES = listOf(
    "ic_launcher.png",
    "ic_launcher_round.png",
    "ic_launcher_adaptive_foreground.png",
    "ic_launcher_adaptive_background.png",
)

@Suppress("unused")
val anhpanZalozIconPatch = resourcePatch(
    name = "Zaloz",
    description = "You know, a dumb stupid social app should be dressed in something special. Replaces the app icon and renames the app.",
    default = false,
) {
    compatibleWith(zaloCompatibility)

    val appNameOption = stringOption(
        key = "appName",
        default = "ZaLoz",
        values = mapOf(
            "ZaLoz" to "ZaLoz",
            "ZaLồn" to "ZaLồn",
        ),
        title = "App name",
        description = "Custom name for the patched Zalo app.",
        required = true,
    )

    execute {
        val classLoader = object {}.javaClass.classLoader
        for (dpi in DPI_BUCKETS) {
            for (iconFile in ICON_FILES) {
                val relativePath = "res/mipmap-$dpi-v4/$iconFile"
                val resourcePath = "zalo/zaloz/$relativePath"
                val stream = classLoader.getResourceAsStream(resourcePath)
                    ?: error("Missing bundled icon resource: $resourcePath")

                val targetFile = get(relativePath)
                targetFile.parentFile?.mkdirs()
                stream.use { input ->
                    Files.copy(input, targetFile.toPath(), StandardCopyOption.REPLACE_EXISTING)
                }
            }
        }

        val selectedName = appNameOption.value ?: "ZaLoz"
        document("AndroidManifest.xml").use { document ->
            val application = document.getElementsByTagName("application").item(0) as? Element
                ?: error("Missing <application> element in AndroidManifest.xml")
            application.setAttribute("android:label", selectedName)

            val activities = application.getElementsByTagName("activity")
            for (i in 0 until activities.length) {
                val activity = activities.item(i) as? Element ?: continue
                if (activity.hasAttribute("android:label") && activity.getAttribute("android:label") == "@string/app_name") {
                    activity.setAttribute("android:label", selectedName)
                }
            }
        }
    }
}
