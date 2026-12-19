package app.euthopiar.patches.diaro

import app.euthopiar.patches.whatsapp.Argb
import app.euthopiar.patches.whatsapp.folderVersion
import app.euthopiar.patches.whatsapp.materialYouFolder
import app.euthopiar.patches.whatsapp.systemColor
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.ApkFileType
import app.morphe.patcher.patch.AppTarget
import app.morphe.patcher.patch.Compatibility
import app.morphe.patcher.patch.booleanOption
import app.morphe.patcher.patch.classDefForEach
import app.morphe.patcher.patch.listDecodableFiles
import app.morphe.patcher.patch.mutableClassDefBy
import app.morphe.patcher.patch.patch
import app.morphe.patcher.patch.resourceFile
import app.morphe.patcher.patch.resourceXml
import app.morphe.patcher.xml.XmlElement
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.iface.Method
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.reference.StringReference

internal val COMPATIBILITY_DIARO = Compatibility(
    name = "Diaro",
    packageName = "com.pixelcrater.Diaro",
    apkFileType = ApkFileType.APK,
    appIconColor = 0x2196F3,
    targets = listOf(
        AppTarget(version = "4.30.1"),
        AppTarget(version = null, isExperimental = true),
    ),
)

private const val EXTENSION_CLASS = "Lapp/euthopiar/extension/diaro/DiaroColors;"

// Le impostazioni di Diaro dove è salvato il colore dell'interfaccia e quello di accento.
private const val UI_COLOR_KEY = "diaro.ui_color"
private const val ACCENT_COLOR_KEY = "diaro.ui_accent_color"

private fun Method.strings() = implementation?.instructions
    ?.mapNotNull { ((it as? ReferenceInstruction)?.reference as? StringReference)?.string }
    .orEmpty()

/** Metodo statico senza parametri che restituisce il colore salvato con questa chiave. */
private fun Method.isColorGetter(key: String) =
    accessFlags and AccessFlags.STATIC.value != 0 &&
        parameterTypes.isEmpty() &&
        returnType == "Ljava/lang/String;" &&
        key in strings()

// Attributi con un colore scritto direttamente nei file grafici (selettori, forme, ...).
private val COLOR_ATTRIBUTES = setOf(
    "android:color", "android:startColor", "android:centerColor", "android:endColor", "android:tint",
)

// Solo file "semplici": le icone e le illustrazioni (vector) restano com'erano.
private val RECOLORED_ROOTS = setOf("selector", "shape", "layer-list", "ripple", "inset")

private fun escape(value: String) = value
    .replace("&", "&amp;").replace("<", "&lt;").replace(">", "&gt;").replace("\"", "&quot;")

/** Il file come testo XML, con i colori accesi cambiati in quelli Material You. */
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
val diaroColorsPatch = patch(
    name = "Material You colors",
    description = "Diaro usa i colori del tuo sfondo (Material You, Android 12+) per l'interfaccia e l'accento, " +
        "al posto di quelli scelti nelle impostazioni. Funziona anche con l'installazione montata (root).",
    default = true,
) {
    compatibleWith(COMPATIBILITY_DIARO)

    val tintBackgrounds by booleanOption(
        key = "tintBackgrounds",
        default = true,
        title = "Colora anche sfondi e testi",
        description = "Anche bianco, nero e grigi prendono la tinta del tuo tema (come per WhatsApp). " +
            "Spegnilo per cambiare solo i colori dell'interfaccia.",
    )

    extendWith("extensions/extension.mpe")

    execute {
        // 1. Colore dell'interfaccia e di accento: Diaro li legge dalle sue impostazioni.
        var uiGetter: Pair<String, String>? = null
        var accentGetter: Pair<String, String>? = null
        classDefForEach { classDef ->
            classDef.methods.forEach { method ->
                if (uiGetter == null && method.isColorGetter(UI_COLOR_KEY)) {
                    uiGetter = classDef.type to method.name
                }
                if (accentGetter == null && method.isColorGetter(ACCENT_COLOR_KEY)) {
                    accentGetter = classDef.type to method.name
                }
            }
        }

        listOf(uiGetter to "uiColor", accentGetter to "accentColor").forEach { (getter, extension) ->
            val (type, name) = getter
                ?: throw IllegalStateException("Colori di Diaro non trovati in questa versione.")
            val method = mutableClassDefBy(type).methods.first {
                it.name == name && it.parameterTypes.isEmpty() && it.returnType == "Ljava/lang/String;"
            }
            // Con Android 12+ restituisce il colore Material You, altrimenti quello scelto in Diaro.
            method.addInstructions(
                0,
                """
                invoke-static {}, $EXTENSION_CLASS->$extension()Ljava/lang/String;
                move-result-object t0
                if-eqz t0, :sf_original
                return-object t0
                :sf_original
                nop
                """,
            )
        }

        // 2. I colori accesi nei file dei colori (blu di Diaro, ecc.) diventano quelli del tema.
        val withNeutrals = tintBackgrounds == true
        val colorFiles = listDecodableFiles("res/values*/colors.xml")
            .sortedWith(compareBy({ "night" in it }, { folderVersion(it.split("/")[1]) }))
        val targets = LinkedHashMap<String, LinkedHashMap<String, String>>()

        colorFiles.forEach { path ->
            val folder = path.split("/")[1]
            val target = targets.getOrPut(materialYouFolder(folder)) { LinkedHashMap() }
            resourceXml(path).use { colors ->
                colors.root.children("color").forEach { element ->
                    val colorName = element.attribute("name") ?: return@forEach
                    val color = Argb.parse(element.text.trim()) ?: return@forEach
                    target[colorName] = when {
                        color.isBrandGreen || color.isOtherColor -> systemColor("accent1", color)
                        withNeutrals && color.isNeutral -> systemColor("neutral2", color, noPureWhiteOrBlack = true)
                        else -> return@forEach
                    }
                }
            }
        }

        targets.forEach { (folder, colors) ->
            if (colors.isEmpty()) return@forEach
            resourceXml("res/$folder/colors.xml", copy = false).use { xml ->
                colors.forEach { (colorName, value) ->
                    xml.root.appendChild("color") {
                        setAttribute("name", colorName)
                        text = value
                    }
                }
            }
        }

        // 3. I colori scritti direttamente nei file grafici (es. le icone della barra in basso):
        //    copia per Android 12+ (cartella -v31) con i colori Material You. Sotto Android 12 resta l'originale.
        val existing = listDecodableFiles("res/**").toSet()
        val graphicFiles = listDecodableFiles("res/color*/*.xml") + listDecodableFiles("res/drawable/*.xml") +
            listDecodableFiles("res/drawable-night/*.xml")
        graphicFiles.forEach { path ->
            val parts = path.split("/")
            val folder = parts[1]
            if (Regex("-v\\d+$").containsMatchIn(folder)) return@forEach
            val target = "res/$folder-v31/${parts[2]}"
            if (target in existing) return@forEach

            val text = runCatching {
                resourceXml(path).use { xml ->
                    if (xml.root.tag !in RECOLORED_ROOTS) return@use null
                    val changed = BooleanArray(1)
                    val out = StringBuilder("<?xml version=\"1.0\" encoding=\"utf-8\"?>\n")
                    xml.root.toXml({ color ->
                        when {
                            color.isBrandGreen || color.isOtherColor -> systemColor("accent1", color)
                            withNeutrals && color.isNeutral ->
                                systemColor("neutral2", color, noPureWhiteOrBlack = true)
                            else -> null
                        }
                    }, out, true, changed)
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
