package app.euthopiar.patches.friendshoulder

import app.euthopiar.patches.whatsapp.Argb
import app.euthopiar.patches.whatsapp.folderVersion
import app.euthopiar.patches.whatsapp.materialYouFolder
import app.euthopiar.patches.whatsapp.systemColor
import app.morphe.patcher.patch.ApkFileType
import app.morphe.patcher.patch.AppTarget
import app.morphe.patcher.patch.Compatibility
import app.morphe.patcher.patch.booleanOption
import app.morphe.patcher.patch.listDecodableFiles
import app.morphe.patcher.patch.patch
import app.morphe.patcher.patch.resourceFile
import app.morphe.patcher.patch.resourceXml
import app.morphe.patcher.xml.XmlElement

internal val COMPATIBILITY_FRIEND_SHOULDER = Compatibility(
    name = "Friend Shoulder",
    packageName = "com.twocatsapp.ombroamigo",
    apkFileType = ApkFileType.APKS,
    appIconColor = 0x009688,
    targets = listOf(
        AppTarget(version = "2.5.0"),
        AppTarget(version = null, isExperimental = true),
    ),
)

// Attributi con un colore scritto direttamente nei file grafici (selettori, forme, ...).
private val COLOR_ATTRIBUTES = setOf(
    "android:color", "android:startColor", "android:centerColor", "android:endColor", "android:tint",
)

// Solo file "semplici": le icone e le illustrazioni (vector) restano com'erano.
private val RECOLORED_ROOTS = setOf("selector", "shape", "layer-list", "ripple", "inset")

// Pulsanti di accesso con i colori di Google e Facebook: restano com'erano.
private val KEPT_FILE_PREFIXES = listOf("btn_facebook", "btn_google", "common_google_signin", "com_facebook")

// I temi extra dell'app (Rosa, Blu, Aurora, ...) sono stili che si chiamano così.
private const val APP_THEME_PREFIX = "OverlayTheme"
private val DEFAULT_THEMES = setOf("AppTheme", "AppTheme.NoActionBar")
private val COLOR_REF = Regex("@color/([A-Za-z0-9_.]+)")

private fun escape(value: String) = value
    .replace("&", "&amp;").replace("<", "&lt;").replace(">", "&gt;").replace("\"", "&quot;")

/** Il file come testo XML, con i colori cambiati in quelli Material You. */
private fun XmlElement.toXml(recolor: (Argb) -> String?, out: StringBuilder, root: Boolean, changed: BooleanArray) {
    out.append('<').append(tag)
    if (root) {
        out.append(" xmlns:android=\"http://schemas.android.com/apk/res/android\"")
        out.append(" xmlns:app=\"http://schemas.android.com/apk/res-auto\"")
    }
    attributeNames.filterNot { it.startsWith("xmlns") }.forEach { name ->
        var value = attribute(name) ?: return@forEach
        if (name in COLOR_ATTRIBUTES) {
            Argb.parse(value.trim())?.let(recolor)?.let {
                value = it
                changed[0] = true
            }
        }
        out.append(' ').append(name).append("=\"").append(escape(value)).append('"')
    }
    if (children.isEmpty()) {
        out.append(" />")
    } else {
        out.append('>')
        children.forEach { it.toXml(recolor, out, false, changed) }
        out.append("</").append(tag).append('>')
    }
}

@Suppress("unused")
val friendShoulderColorsPatch = patch(
    name = "Material You colors",
    description = "Friend Shoulder (Ombro Amigo) usa i colori del tuo sfondo (Material You, Android 12+) " +
        "al posto del verde acqua del tema predefinito. Gli altri temi dell'app restano sceglibili. " +
        "Funziona anche con l'installazione montata (root).",
    default = true,
) {
    compatibleWith(COMPATIBILITY_FRIEND_SHOULDER)

    val tintBackgrounds by booleanOption(
        key = "tintBackgrounds",
        default = true,
        title = "Colora tutto (anche bianco e nero)",
        description = "Anche sfondi, bolle della chat, testi, bianco e nero prendono la tinta del tuo tema. " +
            "Restano solo i rossi e gli arancioni (errori, avvisi). Disattiva per cambiare solo il verde e gli altri colori accesi.",
    )

    execute {
        val withNeutrals = tintBackgrounds != false

        fun recolor(color: Argb): String? = when {
            color.isBrandGreen -> systemColor("accent1", color)
            color.isOtherColor -> systemColor("accent2", color)
            withNeutrals && color.isNeutral -> systemColor("neutral2", color, noPureWhiteOrBlack = true)
            else -> null
        }

        // 1. I colori usati solo dai temi extra dell'app (Rosa, Blu, Aurora, ...) restano com'erano,
        //    così scegliendo un altro tema nelle impostazioni dell'app si vede ancora quello.
        val styleRefs = HashMap<String, MutableSet<String>>()
        val styleParents = HashMap<String, String>()
        listDecodableFiles("res/values*/styles.xml").forEach { path ->
            resourceXml(path).use { xml ->
                xml.root.children("style").forEach { style ->
                    val name = style.attribute("name") ?: return@forEach
                    style.attribute("parent")?.let { styleParents[name] = it.removePrefix("@style/") }
                    val refs = styleRefs.getOrPut(name) { HashSet() }
                    style.children("item").forEach { item ->
                        COLOR_REF.findAll(item.text).forEach { refs += it.groupValues[1] }
                    }
                }
            }
        }
        fun isAppTheme(style: String): Boolean {
            var current: String? = style
            repeat(10) {
                val name = current ?: return false
                if (name.startsWith(APP_THEME_PREFIX)) return true
                current = styleParents[name]
            }
            return false
        }
        val defaultColors = DEFAULT_THEMES.flatMap { styleRefs[it].orEmpty() }.toSet()
        val keptColors = styleRefs.filterKeys(::isAppTheme).values.flatten().toSet() - defaultColors

        // 2. I colori dell'app (verde acqua, sfondi, bolle della chat, ...) diventano quelli del tema.
        val colorFiles = listDecodableFiles("res/values*/colors.xml")
            .sortedWith(compareBy({ "night" in it }, { folderVersion(it.split("/")[1]) }))
        if (colorFiles.isEmpty()) throw IllegalStateException("Colori di Friend Shoulder non trovati.")
        val targets = LinkedHashMap<String, LinkedHashMap<String, String>>()

        colorFiles.forEach { path ->
            val folder = path.split("/")[1]
            val target = targets.getOrPut(materialYouFolder(folder)) { LinkedHashMap() }
            resourceXml(path).use { colors ->
                colors.root.children("color").forEach { element ->
                    val colorName = element.attribute("name") ?: return@forEach
                    if (colorName in keptColors || colorName.startsWith("colorScene")) return@forEach
                    val color = Argb.parse(element.text.trim()) ?: return@forEach
                    target[colorName] = recolor(color) ?: return@forEach
                }
            }
        }

        val existing = listDecodableFiles("res/**").toSet()
        targets.forEach { (folder, colors) ->
            if (colors.isEmpty()) return@forEach
            val path = "res/$folder/colors.xml"
            if (path !in existing) {
                // Cartella nuova (es. values-night-v31): file nuovo, solo con i colori Material You.
                resourceFile(path, false).apply {
                    parentFile.mkdirs()
                    writeText(
                        buildString {
                            append("<?xml version=\"1.0\" encoding=\"utf-8\"?>\n<resources>\n")
                            colors.forEach { (name, value) -> append("    <color name=\"$name\">$value</color>\n") }
                            append("</resources>\n")
                        },
                    )
                }
                return@forEach
            }
            // Cartella già presente (es. values-v31): sostituisce i colori già definiti, aggiunge gli altri.
            resourceXml(path).use { xml ->
                val defined = xml.root.children("color").associateBy { it.attribute("name") }
                colors.forEach { (colorName, value) ->
                    val element = defined[colorName]
                    if (element != null) {
                        element.text = value
                    } else {
                        xml.root.appendChild("color") {
                            setAttribute("name", colorName)
                            text = value
                        }
                    }
                }
            }
        }

        // 3. I colori scritti direttamente nei file grafici (pulsanti, sfumature, ...):
        //    copia per Android 12+ (cartella -v31) con i colori Material You. Sotto Android 12 resta l'originale.
        val graphicFiles = listDecodableFiles("res/color*/*.xml") + listDecodableFiles("res/drawable/*.xml") +
            listDecodableFiles("res/drawable-night/*.xml")
        graphicFiles.forEach { path ->
            val parts = path.split("/")
            val folder = parts[1]
            val file = parts[2]
            if (Regex("-v\\d+$").containsMatchIn(folder)) return@forEach
            if (KEPT_FILE_PREFIXES.any { file.startsWith(it) }) return@forEach
            val target = "res/$folder-v31/$file"
            if (target in existing) return@forEach

            val text = runCatching {
                resourceXml(path).use { xml ->
                    if (xml.root.tag !in RECOLORED_ROOTS) return@use null
                    val changed = BooleanArray(1)
                    val out = StringBuilder("<?xml version=\"1.0\" encoding=\"utf-8\"?>\n")
                    xml.root.toXml(::recolor, out, true, changed)
                    out.takeIf { changed[0] }?.toString()
                }
            }.getOrNull() ?: return@forEach

            resourceFile(target, false).apply {
                parentFile.mkdirs()
                writeText(text)
            }
        }
    }
}
