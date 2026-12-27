package cv.nguoiquanli.nqlpatches.patches.soundcloud

import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.resourcePatch
import app.morphe.patcher.patch.Option
import app.morphe.patcher.patch.booleanOption
import app.morphe.patcher.patch.ResourcePatchContext
import org.w3c.dom.Element

private lateinit var vietnamese: Option<Boolean>
private lateinit var japanese: Option<Boolean>
private lateinit var russian: Option<Boolean>

internal fun selectedLanguages() = buildList {
    if (vietnamese.value == true) add("vi")
    if (russian.value == true) add("ru")
    if (japanese.value == true) add("ja")
    if (isEmpty()) throw PatchException("Select at least one language in Add Extra languages")
}

@Suppress("unused")
val extraLanguagesPatch = resourcePatch(
    name = "Add Extra languages",
    description = "Adds selected UI languages and translates known server labels without changing track or user names.",
    default = true,
) {
    compatibleWith(soundcloud)
    category(INTERFACE)
    vietnamese = booleanOption(key = "vi", title = "Tiếng Việt", default = true, description = "Vietnamese")
    japanese = booleanOption(key = "ja", title = "日本語", default = false, description = "Japanese")
    russian = booleanOption(key = "ru", title = "Русский", default = false, description = "Russian")
    dependsOn(serverLabels, morpheSettingsResourcePatch)
    execute {
        for (language in selectedLanguages()) addLanguage(language)
    }
}

private fun ResourcePatchContext.addLanguage(language: String) {
    val localesConfigPath = "res/xml/locales_config.xml"
    if (get(localesConfigPath).isFile) {
        document(localesConfigPath).use { document ->
            val locales = document.getElementsByTagName("locale")
            var hasVi = false
            for (i in 0 until locales.length) {
                val el = locales.item(i) as? Element ?: continue
                if (el.getAttribute("android:name") == language) {
                    hasVi = true
                    break
                }
            }
            if (!hasVi) {
                val newLocale = document.createElement("locale")
                newLocale.setAttribute("android:name", language)
                document.documentElement.appendChild(newLocale)
            }
        }
    }

    for ((file, tag) in listOf("strings" to "string", "plurals" to "plurals", "arrays" to "string-array")) {
        if (language != "vi" && file == "arrays") continue
        val path = "res/values/$file.xml"
        if (!get(path).isFile) continue
        val allowed = document(path).use { doc ->
            doc.entries(tag).filterValues { it.getAttribute("translatable") != "false" }
        }
        val stream = object {}.javaClass.getResourceAsStream("/soundcloud/$file-$language.xml")
            ?: throw PatchException("Missing $language resource $file")
        stream.use { input ->
            document(input).use { source ->
                val localized = "res/values-$language/$file.xml"
                ensureLocaleFile(localized)
                document(localized).use { dst ->
                    val existing = dst.entries(tag)
                    for ((key, value) in source.entries(tag)) {
                        val base = allowed[key] ?: continue
                        if (key in existing || !compatibleValue(tag, base, value)) continue
                        dst.documentElement.appendChild(dst.importNode(value, true))
                    }
                }
            }
        }
    }
}

private fun org.w3c.dom.Document.entries(tag: String): Map<String, Element> {
    val nodes = getElementsByTagName(tag)
    return (0 until nodes.length).map { nodes.item(it) as Element }.associateBy { it.getAttribute("name") }
}

private val format = Regex("""%(?:[0-9]+[$])?[-#+ 0,(]*[0-9]*(?:[.][0-9]+)?[a-zA-Z]""")
internal fun compatibleValue(tag: String, base: Element, translated: Element): Boolean {
    fun tokens(value: String) = format.findAll(value.replace("%%", "")).map { it.value }.toList()
    if (tag == "string") return tokens(base.textContent) == tokens(translated.textContent)
    val original = base.getElementsByTagName("item")
    val items = translated.getElementsByTagName("item")
    if (tag == "string-array") return original.length == items.length &&
        (0 until items.length).all { tokens(original.item(it).textContent) == tokens(items.item(it).textContent) }
    val byQuantity = (0 until original.length).map { original.item(it) as Element }
        .associateBy { it.getAttribute("quantity") }
    return (0 until items.length).all {
        val value = items.item(it) as Element
        val match = byQuantity[value.getAttribute("quantity")] ?: byQuantity["other"]
        match != null && tokens(match.textContent) == tokens(value.textContent)
    }
}

private fun ResourcePatchContext.ensureLocaleFile(path: String) {
    val file = get(path)
    if (!file.exists()) {
        file.parentFile.mkdirs()
        file.writeText("<resources/>")
    }
}

internal fun ResourcePatchContext.addLocalizedLabel(language: String, key: String, title: String) {
    val path = "res/values-$language/strings.xml"
    ensureLocaleFile(path)
    document(path).use { doc ->
        if (key !in doc.entries("string")) {
            val item = doc.createElement("string")
            item.setAttribute("name", key)
            item.textContent = title
            doc.documentElement.appendChild(item)
        }
    }
}
