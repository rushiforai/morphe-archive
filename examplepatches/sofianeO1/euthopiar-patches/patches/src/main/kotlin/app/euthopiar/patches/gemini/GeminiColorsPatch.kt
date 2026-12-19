package app.euthopiar.patches.gemini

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
import app.morphe.patcher.patch.resourceXml
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.iface.Method
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.reference.FieldReference
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import com.android.tools.smali.dexlib2.iface.reference.StringReference

// Gemini disegna la chat dentro l'app Google: la patch va applicata all'app Google.
internal val COMPATIBILITY_GOOGLE = Compatibility(
    name = "Google",
    packageName = "com.google.android.googlequicksearchbox",
    apkFileType = ApkFileType.APK,
    appIconColor = 0x4285F4,
    targets = listOf(
        AppTarget(version = "17.80.14.sa.arm64"),
        AppTarget(version = null, isExperimental = true),
    ),
)

// Colori delle parti di Gemini fatte con le vecchie viste (barra di scrittura, luce dietro la chat, ...).
private val GEMINI_COLOR_PREFIXES = listOf("assistant_", "og_consent_color_gemini")

private const val EXTENSION_CLASS = "Lapp/euthopiar/extension/gemini/GeminiColors;"

private fun Method.isStatic() = accessFlags and AccessFlags.STATIC.value != 0

private fun Method.strings() = implementation?.instructions
    ?.mapNotNull { ((it as? ReferenceInstruction)?.reference as? StringReference)?.string }
    .orEmpty()

private fun Method.params() = parameterTypes.map(CharSequence::toString)

/** Color.toString() di Compose: "Color(r, g, b, a, spazio colore)". */
private fun Method.isColorToString() =
    isStatic() && params() == listOf("J") && returnType == "Ljava/lang/String;" &&
        strings().any { it.startsWith("Color(") }

/** Color.convert(colore, spazio colore): la funzione da cui passa ogni colore prima di essere disegnato. */
private fun Method.isColorConvert() =
    isStatic() && returnType == "J" && params().let { it.size == 2 && it[0] == "J" && it[1].startsWith("L") }

private fun Method.references() = implementation?.instructions
    ?.mapNotNull { (it as? ReferenceInstruction)?.reference }
    .orEmpty()

/**
 * Il colore Compose trasformato per il pennello di Android (Paint.setColor(long), Android 10+):
 * da qui passano sfondi, forme e sfumature. Riconosciuta perché controlla la versione di Android
 * e usa Color.convert.
 */
private fun Method.isPaintColor(converts: List<Pair<String, String>>): Boolean {
    if (!isStatic() || returnType != "J" || params() != listOf("J")) return false
    val refs = references()
    return refs.any { it is FieldReference && it.definingClass == "Landroid/os/Build\$VERSION;" && it.name == "SDK_INT" } &&
        refs.any { ref -> ref is MethodReference && converts.any { it.first == ref.definingClass && it.second == ref.name } }
}

/** Le classi dei colori del tema di Gemini ("Lumi"), create da una mappa nome -> colore. */
private fun <T : Method> lumiConstructor(methods: Iterable<T>): T? {
    val isLumi = methods.any { m -> m.name == "toString" && m.strings().any { it.startsWith("LumiSysColor") } }
    if (!isLumi) return null
    return methods.singleOrNull { it.name == "<init>" && it.params() == listOf("Ljava/util/Map;") }
}

@Suppress("unused")
val geminiColorsPatch = patch(
    name = "Material You colors",
    description = "Gemini (e le altre schermate dell'app Google fatte in Compose) usa i colori del tuo sfondo " +
        "(Material You, Android 12+) al posto del blu. Funziona anche con l'installazione montata (root).",
    default = true,
) {
    compatibleWith(COMPATIBILITY_GOOGLE)

    val tintBackgrounds by booleanOption(
        key = "tintBackgrounds",
        default = true,
        title = "Colora tutto (anche bianco e nero)",
        description = "Anche sfondi, barre, testi, bianco e nero prendono la tinta del tuo tema. " +
            "Restano solo i rossi e gli arancioni (errori, avvisi). Disattiva per cambiare solo il blu e gli altri colori accesi.",
    )

    extendWith("extensions/extension.mpe")

    execute {
        // Cerca la classe Color di Compose (riconosciuta dal suo toString) e la sua funzione di conversione.
        // L'app può contenere più copie di Compose: le aggancia tutte.
        val converts = mutableListOf<Pair<String, String>>()
        classDefForEach { classDef ->
            if (classDef.methods.none { it.isColorToString() }) return@classDefForEach
            val candidates = classDef.methods.filter { it.isColorConvert() }
            if (candidates.size == 1) converts += classDef.type to candidates.single().name
        }

        if (converts.isEmpty()) {
            throw IllegalStateException("Colori di Compose non trovati in questa versione dell'app Google.")
        }

        val withNeutrals = tintBackgrounds != false
        val extension = if (withNeutrals) "colorAll" else "colorAccents"
        val paintExtension = if (withNeutrals) "paintAll" else "paintAccents"

        // I colori del tema di Gemini: anche le animazioni (la luce dietro la chat) li usano.
        val lumiClasses = mutableListOf<String>()
        classDefForEach { classDef ->
            if (lumiConstructor(classDef.methods) != null) lumiClasses += classDef.type
        }
        if (lumiClasses.isEmpty()) {
            throw IllegalStateException("Colori del tema di Gemini non trovati in questa versione dell'app Google.")
        }
        val lumiExtension = if (withNeutrals) "lumiAll" else "lumiAccents"

        // Sfondi, forme e sfumature non passano da Color.convert ma dal colore per il pennello.
        val paints = mutableListOf<Pair<String, String>>()
        classDefForEach { classDef ->
            classDef.methods.filter { it.isPaintColor(converts) }.forEach { paints += classDef.type to it.name }
        }
        if (paints.isEmpty()) {
            throw IllegalStateException("Colori degli sfondi di Compose non trovati in questa versione dell'app Google.")
        }

        converts.forEach { (type, name) ->
            val method = mutableClassDefBy(type).methods.first { it.name == name && it.isColorConvert() }

            // p0-p1: il colore (long), p2: lo spazio colore di destinazione.
            // Se il colore sta per essere disegnato in sRGB, prima prende la tinta Material You.
            method.addInstructions(
                0,
                """
                invoke-static { p0, p1, p2 }, $EXTENSION_CLASS->$extension(JLjava/lang/Object;)J
                move-result-wide p0
                """,
            )
        }

        lumiClasses.forEach { type ->
            val constructor = lumiConstructor(mutableClassDefBy(type).methods)!!

            // p1: la mappa nome -> colore, cambiata prima che la classe la salvi.
            constructor.addInstructions(
                0,
                """
                invoke-static { p1 }, $EXTENSION_CLASS->$lumiExtension(Ljava/util/Map;)Ljava/util/Map;
                move-result-object p1
                """,
            )
        }

        paints.forEach { (type, name) ->
            val method = mutableClassDefBy(type).methods.first { it.name == name && it.isPaintColor(converts) }

            // p0-p1: il colore (long) che sta per finire sul pennello.
            method.addInstructions(
                0,
                """
                invoke-static { p0, p1 }, $EXTENSION_CLASS->$paintExtension(J)J
                move-result-wide p0
                """,
            )
        }

        // Le parti fatte con le vecchie viste prendono i colori dai file dei colori dell'app:
        // i colori di Gemini e dell'Assistente diventano quelli Material You.
        val colorFiles = listDecodableFiles("res/values*/colors.xml")
            .sortedWith(compareBy({ "night" in it }, { folderVersion(it.split("/")[1]) }))
        val targets = LinkedHashMap<String, LinkedHashMap<String, String>>()

        colorFiles.forEach { path ->
            val folder = path.split("/")[1]
            val target = targets.getOrPut(materialYouFolder(folder)) { LinkedHashMap() }
            resourceXml(path).use { colors ->
                colors.root.children("color").forEach { element ->
                    val colorName = element.attribute("name") ?: return@forEach
                    if (GEMINI_COLOR_PREFIXES.none { colorName.startsWith(it) }) return@forEach
                    val color = Argb.parse(element.text.trim()) ?: return@forEach
                    // Solo i colori pieni: un colore di sistema non porterebbe con sé la trasparenza.
                    if (color.a != 255) return@forEach
                    val neutral = color.chroma < 0.06
                    target[colorName] = when {
                        neutral && withNeutrals -> systemColor("neutral2", color, noPureWhiteOrBlack = true)
                        neutral -> return@forEach
                        color.isWarning -> return@forEach
                        else -> systemColor("accent1", color)
                    }
                }
            }
        }

        targets.forEach { (folder, colors) ->
            if (colors.isEmpty()) return@forEach
            // copy = false: aggiunge o sostituisce i colori senza toccare gli altri.
            resourceXml("res/$folder/colors.xml", copy = false).use { xml ->
                colors.forEach { (colorName, value) ->
                    xml.root.appendChild("color") {
                        setAttribute("name", colorName)
                        text = value
                    }
                }
            }
        }
    }
}
