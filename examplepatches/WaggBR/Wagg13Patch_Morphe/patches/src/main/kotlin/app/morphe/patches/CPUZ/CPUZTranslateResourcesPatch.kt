package app.morphe.patches.cpuz

import app.morphe.patcher.patch.resourcePatch
import org.w3c.dom.Element

// ============================================================================
// VERSÃO SUPORTADA: 1.60 (versionCode 60), NÃO TESTADO em aparelho.
//
// As strings do próprio CPU-Z (Settings, About, °C/°F, "Online Validation"...) só existem em
// res/values: nenhuma tem values-xx no APK original (só as de bibliotecas têm).
//
// Primeira versão deste patch criava res/values-xx/cpuz_translations.xml e o codificador do Morphe
// (ARSCLib) falhou com "Undefined entry name: about_send_dump". Esta versão segue o mesmo padrão que
// o addResourcesPatch do repo usa com sucesso:
//   - escreve DENTRO do strings.xml já existente de cada values-xx (cria só se não existir);
//   - só adiciona nomes que existem no res/values/strings.xml padrão (nunca cria nome novo em
//     idioma, que o codificador rejeita) e nunca duplica um nome já presente no arquivo do idioma.
//
// Patch separado do "Translate interface" de propósito: se algum dia o codificador de recursos
// reclamar de novo, basta desmarcar este; os rótulos (código) continuam traduzidos.
// ============================================================================

/** Android string-resource escaping (the data already carries \n sequences). */
private fun escapeAndroidString(text: String): String {
    val escaped = text
        .replace("'", "\\'")
        .replace("\"", "\\\"")
    return if (escaped.startsWith("@") || escaped.startsWith("?")) "\\$escaped" else escaped
}

private fun Element.stringNames(): Set<String> {
    val nodes = getElementsByTagName("string")
    return (0 until nodes.length).map { (nodes.item(it) as Element).getAttribute("name") }.toSet()
}

@Suppress("unused")
val cpuzTranslateResourcesPatch = resourcePatch(
    name = "Translate settings screens",
    description = "Also translates the Settings and About screens. Turn this off if patching fails; \"Translate interface\" keeps working without it.",
    default = true,
) {
    compatibleWith(CPUZCompatibility.CPUZ)

    execute {
        val defaultNames = document("res/values/strings.xml").use { doc ->
            doc.documentElement.stringNames()
        }

        val available = CPUZ_RESOURCE_STRINGS.filterKeys { it in defaultNames }
        if (available.isEmpty()) {
            throw app.morphe.patcher.patch.PatchException(
                "CPU-Z: none of the expected string names exist in res/values/strings.xml (unsupported version)",
            )
        }

        for (tag in CPUZ_LANGUAGE_TAGS) {
            val path = "res/values-${CPUZ_RESOURCE_QUALIFIERS.getValue(tag)}/strings.xml"

            val file = get(path)
            if (!file.exists()) {
                file.parentFile?.mkdirs()
                file.writeText("<?xml version=\"1.0\" encoding=\"utf-8\"?>\n<resources>\n</resources>")
            }

            document(path).use { doc ->
                val root = doc.documentElement
                val present = root.stringNames()

                for ((name, translations) in available) {
                    if (name in present) continue
                    val text = translations[tag] ?: continue

                    root.appendChild(
                        doc.createElement("string").apply {
                            setAttribute("name", name)
                            textContent = escapeAndroidString(text)
                        },
                    )
                }
            }
        }
    }
}
