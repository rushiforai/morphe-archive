package patches.soundcloud

import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.resourcePatch
import org.w3c.dom.Element

@Suppress("unused")
val japaneseLanguagePatch = resourcePatch(
    name = "Japanese language",
    description = "Adds support for Japanese UI resources and known server-provided interface labels, preserves content titles, and enables Japanese in app locale selection.",
    default = false,
) {
    compatibleWith(soundcloud)
    category(LANG)
    dependsOn(originalInput, japaneseUiLabelsPatch)

    execute {
        val localesConfigPath = "res/xml/locales_config.xml"
        if (get(localesConfigPath).isFile) {
            document(localesConfigPath).use { document ->
                val locales = document.getElementsByTagName("locale")
                var hasJa = false
                for (i in 0 until locales.length) {
                    val el = locales.item(i) as? Element ?: continue
                    if (el.getAttribute("android:name") == "ja") {
                        hasJa = true
                        break
                    }
                }
                if (!hasJa) {
                    val newLocale = document.createElement("locale")
                    newLocale.setAttribute("android:name", "ja")
                    document.documentElement.appendChild(newLocale)
                }
            }
        }

        fun filterToDefinedResources(basePath: String, localizedPath: String, tagName: String) {
            if (!get(basePath).isFile) return
            val defined = buildSet {
                document(basePath).use { doc ->
                    val nodes = doc.getElementsByTagName(tagName)
                    for (i in 0 until nodes.length) {
                        val el = nodes.item(i) as? Element ?: continue
                        add(el.getAttribute("name"))
                    }
                }
            }
            document(localizedPath).use { doc ->
                val nodes = doc.getElementsByTagName(tagName)
                val toRemove = mutableListOf<Element>()
                for (i in 0 until nodes.length) {
                    val el = nodes.item(i) as? Element ?: continue
                    val name = el.getAttribute("name")
                    if (name !in defined && !name.startsWith("morphe_")) toRemove += el
                }
                for (el in toRemove) el.parentNode?.removeChild(el)
            }
        }

        val stringsStream = object {}.javaClass.getResourceAsStream("/soundcloud/strings-ja.xml")
            ?: throw PatchException("Japanese strings resource not found in patch bundle (/soundcloud/strings-ja.xml)")
        val stringsXml = stringsStream.bufferedReader().use { it.readText() }
        val stringsFile = get("res/values-ja/strings.xml", false)
        stringsFile.parentFile.mkdirs()
        stringsFile.writeText(stringsXml)
        filterToDefinedResources("res/values/strings.xml", "res/values-ja/strings.xml", "string")

        object {}.javaClass.getResourceAsStream("/soundcloud/plurals-ja.xml")?.use { pluralsStream ->
            val pluralsXml = pluralsStream.bufferedReader().use { it.readText() }
            val pluralsFile = get("res/values-ja/plurals.xml", false)
            pluralsFile.parentFile.mkdirs()
            pluralsFile.writeText(pluralsXml)
            filterToDefinedResources("res/values/plurals.xml", "res/values-ja/plurals.xml", "plurals")
        }
    }
}