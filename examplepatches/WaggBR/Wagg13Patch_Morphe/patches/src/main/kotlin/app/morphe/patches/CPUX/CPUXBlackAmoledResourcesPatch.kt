package app.morphe.patches.cpux

import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.resourcePatch
import org.w3c.dom.Element

// ============================================================================
// VERSÃO SUPORTADA: 4.1.8 (versionCode 418).
//
// Recursos do tema "Black AMOLED" (patch oculto, puxado por dependsOn):
//  - res/values*/arrays.xml: 4ª opção "Black AMOLED" / valor "b" em todos os
//    arrays theme_entries / theme_values (inclui os splits de idioma mesclados,
//    como values-pt e values-pt-rBR; sem isso a lista em português mostra só 3).
//  - res/values-night/styles.xml: estilo Theme.CPUX_new.BlackAmoled derivado de
//    Theme.CPUX_new.NoActionBar com superfícies pretas para telas XML (Settings,
//    diálogos, bottom sheets). A extensão aplica este estilo via setTheme quando
//    pref_theme == "b"; o tema "Dark" original não é alterado.
// ============================================================================

private const val BLACK_THEME_LABEL = "Black AMOLED"
private const val BLACK_THEME_VALUE = "b"
private const val BLACK_STYLE = "Theme.CPUX_new.BlackAmoled"

private val BLACK_STYLE_ITEMS = linkedMapOf(
    "android:colorBackground" to "#FF000000",
    "android:windowBackground" to "#FF000000",
    "android:statusBarColor" to "#FF000000",
    "android:navigationBarColor" to "#FF000000",
    "backgroundColor" to "#FF000000",
    "colorSurface" to "#FF000000",
    "colorSurfaceVariant" to "#FF0A0A0B",
    "colorSurfaceInverse" to "#FF0E0E10",
    "colorPrimaryContainer" to "#FF0A0A0B",
    "colorSecondaryContainer" to "#FF0A0A0B",
    "colorTertiaryContainer" to "#FF0A0A0B",
    "colorOutline" to "#FF2A2A2C",
)

@Suppress("unused")
internal val cpuXBlackAmoledResourcesPatch = resourcePatch {
    compatibleWith(CPUXCompatibility.CPUX)

    execute {
        // Morphe 2.9.0: decodificar antes de listar res/.
        decode("res/**")
        val valuesDirs = get("res").listFiles { file ->
            file.isDirectory && file.name.startsWith("values") && file.resolve("arrays.xml").isFile
        }.orEmpty()

        var entriesPatched = 0
        for (dir in valuesDirs) {
            document("res/${dir.name}/arrays.xml").use { doc ->
                fun appendOption(arrayName: String, value: String): Boolean {
                    val array = doc.getElementsByTagName("string-array").let { arrays ->
                        (0 until arrays.length).mapNotNull { arrays.item(it) as? Element }
                            .singleOrNull { it.getAttribute("name") == arrayName }
                    } ?: return false

                    val items = (0 until array.childNodes.length)
                        .mapNotNull { array.childNodes.item(it) as? Element }
                        .filter { it.tagName == "item" }
                    val texts = items.map { it.textContent.trim() }
                    if (texts.size == 4 && texts.last() == value) return true
                    if (texts.size != 3) {
                        throw PatchException("CPU X: ${dir.name}/$arrayName tem ${texts.size} itens, esperado 3")
                    }
                    array.appendChild(doc.createElement("item").apply { textContent = value })
                    return true
                }

                if (appendOption("theme_entries", BLACK_THEME_LABEL)) entriesPatched++
                appendOption("theme_values", BLACK_THEME_VALUE)
            }
        }
        if (entriesPatched == 0) {
            throw PatchException("CPU X: nenhum theme_entries encontrado em res/values*/arrays.xml")
        }

        document("res/values-night/styles.xml").use { doc ->
            val existing = doc.getElementsByTagName("style").let { styles ->
                (0 until styles.length).mapNotNull { styles.item(it) as? Element }
                    .singleOrNull { it.getAttribute("name") == BLACK_STYLE }
            }
            if (existing != null) return@use

            val style = doc.createElement("style").apply {
                setAttribute("name", BLACK_STYLE)
                setAttribute("parent", "@style/Theme.CPUX_new.NoActionBar")
            }
            for ((name, color) in BLACK_STYLE_ITEMS) {
                style.appendChild(doc.createElement("item").apply {
                    setAttribute("name", name)
                    textContent = color
                })
            }
            doc.documentElement.appendChild(style)
        }
    }
}
