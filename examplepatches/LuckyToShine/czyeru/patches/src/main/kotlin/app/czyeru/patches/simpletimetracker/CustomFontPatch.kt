package app.czyeru.patches.simpletimetracker

import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.filePathOption
import app.morphe.patcher.patch.resourcePatch
import app.czyeru.patches.shared.Constants.COMPATIBILITY_SIMPLE_TIME_TRACKER
import org.w3c.dom.Element
import java.io.File

/** TrueType (00 01 00 00, "true") and OpenType CFF ("OTTO") signatures. */
private val FONT_MAGICS = listOf(
    byteArrayOf(0, 1, 0, 0),
    "true".toByteArray(),
    "OTTO".toByteArray(),
)

private const val FONT_RESOURCE = "@font/custom_font"

@Suppress("unused")
val customFontPatch = resourcePatch(
    name = "Custom font",
    description = "Replaces the app font with your own .ttf or .otf file.",
    default = false
) {
    compatibleWith(COMPATIBILITY_SIMPLE_TIME_TRACKER)

    val fontPath by filePathOption(
        key = "fontPath",
        default = null,
        title = "Font file",
        description = "A .ttf or .otf font. It is stored inside the app.",
        required = true,
        allowedExtensions = listOf("ttf", "otf"),
    )

    execute {
        val source = File(fontPath ?: throw PatchException("Choose a font file."))
        if (!source.isFile) throw PatchException("Font file not found: $source")
        val magic = source.inputStream().use { it.readNBytes(4) }
        if (FONT_MAGICS.none { it.contentEquals(magic) }) {
            throw PatchException("$source is not a TrueType or OpenType font.")
        }

        val target = get("res/font/custom_font.${source.extension.lowercase()}")
        target.parentFile.mkdirs()
        source.copyTo(target, overwrite = true)

        // The app has no font resources, and the resource encoder cannot invent an id for a new type,
        // so register res/font under the next free type id.
        document("res/values/public.xml").use { document ->
            val resources = document.documentElement
            val publics = resources.getElementsByTagName("public")
            val ids = (0 until publics.length).map { (publics.item(it) as Element).getAttribute("id") }
            val maxType = ids.mapNotNull { it.removePrefix("0x").toLongOrNull(16) }
                .filter { it > 0xFFFF }
                .maxOfOrNull { (it shr 16) and 0xFF }
                ?: throw PatchException("No resource ids found in res/values/public.xml.")
            if (maxType >= 0xFF) throw PatchException("No free resource type id for fonts.")
            resources.appendChild(document.createElement("public").apply {
                setAttribute("id", "0x7f%02x0000".format(maxType + 1))
                setAttribute("type", "font")
                setAttribute("name", "custom_font")
            })
        }

        // A theme-level fontFamily is the default for every TextView and Button that does not set its own.
        // Both the framework and AppCompat attributes are set because AppCompat widgets read app:fontFamily.
        var themes = 0
        document("res/values/styles.xml").use { document ->
            val styles = document.getElementsByTagName("style")
            for (i in 0 until styles.length) {
                val style = styles.item(i) as Element
                if (!style.getAttribute("name").startsWith("AppTheme")) continue
                themes++

                val items = style.getElementsByTagName("item")
                val existing = (0 until items.length).map { items.item(it) as Element }
                for (name in listOf("android:fontFamily", "fontFamily")) {
                    val item = existing.firstOrNull { it.getAttribute("name") == name }
                        ?: document.createElement("item").also {
                            it.setAttribute("name", name)
                            style.appendChild(it)
                        }
                    item.textContent = FONT_RESOURCE
                }
            }
        }
        if (themes == 0) throw PatchException("No AppTheme styles found in res/values/styles.xml.")
    }
}
