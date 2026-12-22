package app.czyeru.patches.etar

import app.czyeru.patches.shared.Constants.COMPATIBILITY_ETAR
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.filePathOption
import app.morphe.patcher.patch.resourcePatch
import org.w3c.dom.Element
import java.io.File

/** TrueType (00 01 00 00, "true") and OpenType CFF ("OTTO") signatures. */
private val FONT_MAGICS = listOf(
    byteArrayOf(0, 1, 0, 0),
    "true".toByteArray(),
    "OTTO".toByteArray(),
)

private const val FONT_NAME = "morphe_custom_font"

/** Etar's app theme (AndroidManifest) and the base theme it extends, in every values folder that has them. */
private val THEMES = setOf("Theme.Etar", "BaseTheme")

@Suppress("unused")
val customFontPatch = resourcePatch(
    name = "Custom font",
    description = "Replaces the font of Etar's menus, lists, dialogs and event screens with your own .ttf or " +
        ".otf file. The calendar grid itself keeps the system font.",
    default = false,
) {
    compatibleWith(COMPATIBILITY_ETAR)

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

        val target = get("res/font/$FONT_NAME.${source.extension.lowercase()}")
        target.parentFile.mkdirs()
        source.copyTo(target, overwrite = true)

        // Register the font. If the app has no font type yet, it gets the next free type id, because the
        // resource encoder cannot invent one; otherwise the next free id inside the font type.
        document("res/values/public.xml").use { document ->
            val resources = document.documentElement
            val publics = resources.getElementsByTagName("public").let { nodes ->
                (0 until nodes.length).map { nodes.item(it) as Element }
            }
            fun Element.id() = getAttribute("id").removePrefix("0x").toLongOrNull(16)
            val fonts = publics.filter { it.getAttribute("type") == "font" }
            val id = if (fonts.isNotEmpty()) {
                (fonts.mapNotNull { it.id() }.maxOrNull() ?: throw PatchException("Font ids unreadable.")) + 1
            } else {
                val maxType = publics.mapNotNull { it.id() }.filter { it > 0xFFFF }
                    .maxOfOrNull { (it shr 16) and 0xFF }
                    ?: throw PatchException("No resource ids found in res/values/public.xml.")
                if (maxType >= 0xFF) throw PatchException("No free resource type id for fonts.")
                0x7f000000L or ((maxType + 1) shl 16)
            }
            resources.appendChild(document.createElement("public").apply {
                setAttribute("id", "0x%08x".format(id))
                setAttribute("type", "font")
                setAttribute("name", FONT_NAME)
            })
        }

        // A theme-level fontFamily is the default for every TextView and Button that does not set its own.
        var themes = 0
        get("res").listFiles { file -> file.isDirectory && file.name.startsWith("values") }.orEmpty()
            .filter { it.resolve("styles.xml").isFile }
            .forEach { dir ->
                document("res/${dir.name}/styles.xml").use { document ->
                    val styles = document.getElementsByTagName("style")
                    for (i in 0 until styles.length) {
                        val style = styles.item(i) as Element
                        if (style.getAttribute("name") !in THEMES) continue
                        themes++
                        val items = style.getElementsByTagName("item").let { nodes ->
                            (0 until nodes.length).map { nodes.item(it) as Element }
                        }
                        for (name in listOf("android:fontFamily", "fontFamily")) {
                            val item = items.firstOrNull { it.getAttribute("name") == name }
                                ?: document.createElement("item").also {
                                    it.setAttribute("name", name)
                                    style.appendChild(it)
                                }
                            item.textContent = "@font/$FONT_NAME"
                        }
                    }
                }
            }
        if (themes == 0) throw PatchException("Theme.Etar and BaseTheme not found in any styles.xml.")
    }
}
