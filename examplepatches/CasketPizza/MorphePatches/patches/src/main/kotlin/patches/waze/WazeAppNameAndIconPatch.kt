package patches.waze

import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.ImageSize
import app.morphe.patcher.patch.imageOption
import app.morphe.patcher.patch.resourcePatch
import app.morphe.patcher.patch.stringOption
import patches.waze.CatalogCompatibility.COMPATIBILITY_WAZE
import org.w3c.dom.Element
import java.io.File
import java.nio.ByteBuffer

/**
 * Waze's launcher, app-switcher and Android Auto labels all point at @string/app_name_beta ("Waze Beta").
 * Every such label is repointed at a NEW string only the base module defines, so no language split can
 * shadow it. In-app copy that says "Waze" is untouched.
 */
private const val STOCK_LABEL = "@string/app_name_beta"
private const val NEW_LABEL = "@string/dewaze_app_name"
private const val DEWAZE_NAME = "De-Waze"

/** The manifest's icon reference: <application> and WazeCarAppService both use the beta icon. */
private const val STOCK_ICON = "@mipmap/launch_icon_beta"
private const val NEW_ICON = "@mipmap/dewaze_launcher"

private fun customArtwork(path: String): ByteArray {
    val file = File(path)
    if (!file.isFile || !file.canRead() || file.length() !in 45L..8_388_608L)
        throw PatchException("Choose a readable launcher PNG up to 8 MiB.")
    val bytes = file.readBytes()
    val header = ByteBuffer.wrap(bytes)
    if (header.long != 0x89504E470D0A1A0AuL.toLong() || header.int != 13 || header.int != 0x49484452 ||
        header.getInt(bytes.size - 8) != 0x49454E44)
        throw PatchException("Launcher artwork must be a complete PNG file.")
    val width = header.int
    val height = header.int
    if (width != height || width !in 1..2048)
        throw PatchException("Use a square launcher PNG up to 2048 × 2048 pixels (received $width × $height).")
    return bytes
}

/** Bundled per style under /waze/launcher/<style>/: artwork, background, foreground, adaptive icon, raster. */
private val ICON_STYLES = linkedMapOf(
    "Waze (original)" to "stock",
    "Waze logo" to "logo",
    "Default but pink not blue" to "pink",
    "Mascot over folded map" to "map",
    "Cyan mascot on black" to "black",
    "Cyan long shadow" to "shadow",
)

private val ICON_RESOURCES = listOf(
    "drawable-nodpi/dewaze_artwork.png",
    "drawable/dewaze_background.xml",
    "drawable/dewaze_foreground.xml",
    "mipmap-anydpi-v26/dewaze_launcher.xml",
    "mipmap-xxxhdpi/dewaze_launcher.png",
)

@Suppress("unused")
val wazeChangeAppNameAndIconPatch = resourcePatch(
    name = "Change app name and icon",
    description = "Set the launcher and app-switcher name. Use a bundled icon or select your own square PNG.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_WAZE)

    val appName = stringOption(
        key = "appName",
        default = DEWAZE_NAME,
        title = "App name",
        description = "Shown on the home screen and Android Auto.",
        required = true,
    )

    val launcherIcon by stringOption(
        key = "launcherIcon",
        default = "stock",
        values = ICON_STYLES,
        title = "Launcher icon",
        description = "Waze's original icon or one of five alternate designs, including pink.",
        required = true,
    ) { it in ICON_STYLES.values || it == "bold" }

    val customIcon by imageOption(
        key = "customIcon",
        title = "Custom launcher PNG",
        description = "Optional. Overrides Launcher icon. Use a square PNG with the logo centered in the middle 60%. Transparent areas show white on adaptive launchers.",
        required = false,
        allowedExtensions = listOf("png"),
        recommendedSize = ImageSize(432, 432),
    )

    execute {
        val artwork = customIcon?.takeIf { it.isNotBlank() }?.let(::customArtwork)
        val style = when {
            artwork != null -> "custom"
            launcherIcon == "bold" -> "pink" // Saved selection from before the artwork replacement.
            else -> launcherIcon!!
        }
        var relabeled = 0
        var reiconed = 0
        document("AndroidManifest.xml").use { manifest ->
            val elements = manifest.getElementsByTagName("*")
            // A compiled manifest stores the application label and icon as resource IDs
            // (@0x...), while a decoded manifest keeps @string/... names. Match both forms
            // and follow every component that shares the application's reference.
            var stockLabel: String? = null
            var stockIcon: String? = null
            for (i in 0 until elements.length) {
                val element = elements.item(i) as Element
                if (element.tagName == "application") {
                    if (stockLabel == null) stockLabel = element.getAttribute("android:label").takeIf { it.isNotEmpty() }
                    if (stockIcon == null) stockIcon = element.getAttribute("android:icon").takeIf { it.isNotEmpty() }
                }
            }
            val labels = linkedSetOf<String>()
            stockLabel?.let { labels += it }
            labels += STOCK_LABEL
            val icons = linkedSetOf<String>()
            stockIcon?.let { icons += it }
            icons += STOCK_ICON
            for (i in 0 until elements.length) {
                val element = elements.item(i) as Element
                if (element.getAttribute("android:label") in labels) {
                    element.setAttribute("android:label", NEW_LABEL)
                    relabeled++
                }
                if (style != "stock" && element.getAttribute("android:icon") in icons) {
                    element.setAttribute("android:icon", NEW_ICON)
                    reiconed++
                }
            }
        }
        if (relabeled == 0) throw PatchException("no manifest labels reference the Waze app label")
        if (style != "stock" && reiconed == 0) throw PatchException("no manifest icons reference the Waze launcher icon")

        document("res/values/strings.xml").use { strings ->
            val resources = strings.getElementsByTagName("resources").item(0) as Element
            resources.appendChild(
                strings.createElement("string").apply {
                    setAttribute("name", "dewaze_app_name")
                    textContent = appName.value!!
                },
            )
        }

        if (style == "stock") return@execute
        for (resource in ICON_RESOURCES) {
            val destination = get("res/$resource")
            destination.parentFile.mkdirs()
            if (artwork != null) {
                when {
                    resource.endsWith(".png") -> destination.writeBytes(artwork)
                    resource.endsWith("background.xml") -> destination.writeText(
                        """<shape xmlns:android="http://schemas.android.com/apk/res/android" android:shape="rectangle"><solid android:color="#FFFFFF"/></shape>""",
                    )
                    resource.endsWith("foreground.xml") -> destination.writeText(
                        """<bitmap xmlns:android="http://schemas.android.com/apk/res/android" android:src="@drawable/dewaze_artwork" android:gravity="fill" android:filter="true"/>""",
                    )
                }
                continue
            }
            val source = object {}.javaClass.getResourceAsStream("/waze/launcher/$style/$resource")
                ?: throw PatchException("missing bundled launcher icon resource: $style/$resource")
            source.use { input -> destination.outputStream().use(input::copyTo) }
        }
        // 5.27 removed the beta monochrome layer; write the adaptive icon without it
        // so the chosen icon still encodes and installs.
        get("res/mipmap-anydpi-v26/dewaze_launcher.xml").writeText(
            "<adaptive-icon xmlns:android=\"http://schemas.android.com/apk/res/android\">" +
                "<background android:drawable=\"@drawable/dewaze_background\" />" +
                "<foreground android:drawable=\"@drawable/dewaze_foreground\" />" +
            "</adaptive-icon>",
        )
    }
}
