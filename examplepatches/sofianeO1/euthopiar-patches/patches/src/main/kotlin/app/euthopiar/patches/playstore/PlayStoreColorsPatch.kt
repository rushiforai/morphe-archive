package app.euthopiar.patches.playstore

import app.euthopiar.patches.whatsapp.Argb
import app.euthopiar.patches.whatsapp.folderVersion
import app.euthopiar.patches.whatsapp.materialYouFolder
import app.euthopiar.patches.whatsapp.systemColor
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.ApkFileType
import app.morphe.patcher.patch.AppTarget
import app.morphe.patcher.patch.Compatibility
import app.morphe.patcher.patch.booleanOption
import app.morphe.patcher.patch.classDefByOrNull
import app.morphe.patcher.patch.listDecodableFiles
import app.morphe.patcher.patch.mutableClassDefBy
import app.morphe.patcher.patch.patch
import app.morphe.patcher.patch.resourceXml

internal val COMPATIBILITY_PLAY_STORE = Compatibility(
    name = "Google Play Store",
    packageName = "com.android.vending",
    apkFileType = ApkFileType.APK,
    appIconColor = 0x01875F,
    // La patch tocca solo i colori, quindi non dipende dalla versione.
    targets = listOf(AppTarget(version = null, isExperimental = true)),
)

private const val EXTENSION_CLASS = "Lapp/euthopiar/extension/playstore/DynamicColors;"

// Play Store 54.9.11: i colori Material You già presenti nel Play Store (chiaro e scuro)...
private const val DYNAMIC_CLASS = "Lbsxq;"
private const val DYNAMIC_LIGHT = "ct"
private const val DYNAMIC_DARK = "cs"

// ...e le funzioni che creano i colori del tema principale (chiaro e scuro).
private const val THEME_CLASS = "Lbfpz;"
// ac/ab: tema calcolato da una tavolozza; aa/Z: tema di base del Play Store (il blu di Google).
private val THEME_LIGHT = listOf("ac", "aa")
private val THEME_DARK = listOf("ab", "Z")

@Suppress("unused")
val playStoreColorsPatch = patch(
    name = "Material You colors",
    description = "Il Play Store usa i colori del tuo sfondo (Material You, Android 12+) al posto del verde e del blu. " +
        "Funziona anche con l'installazione montata (root).",
    default = true,
) {
    compatibleWith(COMPATIBILITY_PLAY_STORE)

    val tintBackgrounds by booleanOption(
        key = "tintBackgrounds",
        default = true,
        title = "Colora tutto (anche bianco e nero)",
        description = "Anche sfondi, barre, testi, bianco e nero prendono la tinta del tuo tema. " +
            "Restano solo i rossi e gli arancioni (errori, avvisi). Disattiva per cambiare solo verde e blu.",
    )

    extendWith("extensions/extension.mpe")

    execute {
        // 1. Il tema principale (fatto in Compose) usa i colori Material You del Play Store stesso.
        val dynamic = classDefByOrNull(DYNAMIC_CLASS)
        fun dynamicMethod(name: String) = dynamic?.methods?.firstOrNull {
            it.name == name && it.parameterTypes.map(CharSequence::toString) == listOf("Landroid/content/Context;")
        }
        val dynamicLight = dynamicMethod(DYNAMIC_LIGHT)
        val dynamicDark = dynamicMethod(DYNAMIC_DARK)
        checkNotNull(dynamicLight) { "Colori Material You del Play Store non trovati: serve il Play Store 54.9.11." }
        checkNotNull(dynamicDark) { "Colori Material You del Play Store non trovati: serve il Play Store 54.9.11." }

        val theme = mutableClassDefBy(THEME_CLASS)
        val hooks = THEME_LIGHT.map { it to dynamicLight } + THEME_DARK.map { it to dynamicDark }
        hooks.forEach { (name, source) ->
            val method = theme.methods.firstOrNull {
                it.name == name && it.returnType == source.returnType &&
                    it.accessFlags and com.android.tools.smali.dexlib2.AccessFlags.STATIC.value != 0
            } ?: throw IllegalStateException("Tema del Play Store non trovato: serve il Play Store 54.9.11.")

            // Se c'è Android 12+ restituisce i colori Material You, altrimenti va avanti come prima.
            method.addInstructions(
                0,
                """
                invoke-static {}, $EXTENSION_CLASS->context()Landroid/content/Context;
                move-result-object t0
                if-eqz t0, :sf_original
                invoke-static { t0 }, $DYNAMIC_CLASS->${source.name}(Landroid/content/Context;)${source.returnType}
                move-result-object t0
                return-object t0
                :sf_original
                nop
                """,
            )
        }

        // 2. Le parti fatte con le vecchie viste prendono i colori dai file dei colori.
        val withNeutrals = tintBackgrounds != false

        // Tutti i file dei colori, dal meno al più specifico, così una cartella più specifica vince.
        val colorFiles = listDecodableFiles("res/values*/colors.xml")
            .sortedWith(compareBy({ "night" in it }, { folderVersion(it.split("/")[1]) }))

        // Cartella di destinazione -> (nome colore -> colore di sistema).
        val targets = LinkedHashMap<String, LinkedHashMap<String, String>>()

        colorFiles.forEach { path ->
            val folder = path.split("/")[1]
            val isNight = "night" in folder.split("-")
            val target = targets.getOrPut(materialYouFolder(folder)) { LinkedHashMap() }

            resourceXml(path).use { colors ->
                colors.root.children("color").forEach { element ->
                    val name = element.attribute("name") ?: return@forEach
                    val color = Argb.parse(element.text.trim()) ?: return@forEach
                    target[name] = when {
                        // Verde del Play Store (pulsante Installa, stelle, barre) e blu di Google.
                        color.isBrandGreen || color.isOtherColor -> systemColor(
                            "accent1", color,
                            noPureWhiteOrBlack = withNeutrals,
                            // Solo in tema chiaro: in tema scuro il colore resta luminoso.
                            darken = if (withNeutrals && !isNight) 10.0 else 0.0,
                        )
                        withNeutrals && color.isNeutral ->
                            systemColor("neutral2", color, noPureWhiteOrBlack = true)
                        else -> return@forEach
                    }
                }
            }
        }

        var changed = 0
        targets.forEach { (folder, colors) ->
            if (colors.isEmpty()) return@forEach
            // copy = false: aggiunge o sostituisce i colori senza toccare gli altri.
            resourceXml("res/$folder/colors.xml", copy = false).use { xml ->
                colors.forEach { (name, value) ->
                    xml.root.appendChild("color") {
                        setAttribute("name", name)
                        text = value
                    }
                }
            }
            changed += colors.size
        }

    }
}
