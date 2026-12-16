package patches.soundcloud

import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.resourcePatch
import org.w3c.dom.Element

@Suppress("unused")
val vietnameseLanguagePatch = resourcePatch(
    name = "Russian language",
    description = "Adds support for Russian UI resources and known server-provided interface labels, preserves content titles, and enables russian in app locale selection.",
    default = true,
) {
    compatibleWith(soundcloud)
    category(INTERFACE)
    dependsOn(originalInput, vietnameseUiLabelsPatch, sleepTimerResourcePatch)

    execute {
        // 1. Add <locale android:name="vi" /> to res/xml/locales_config.xml
        val localesConfigPath = "res/xml/locales_config.xml"
        if (get(localesConfigPath).isFile) {
            document(localesConfigPath).use { document ->
                val locales = document.getElementsByTagName("locale")
                var hasVi = false
                for (i in 0 until locales.length) {
                    val el = locales.item(i) as? Element ?: continue
                    if (el.getAttribute("android:name") == "ru") {
                        hasVi = true
                        break
                    }
                }
                if (!hasVi) {
                    val newLocale = document.createElement("locale")
                    newLocale.setAttribute("android:name", "ru")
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

        // 2. Write res/values-vi/strings.xml
        val stringsStream = object {}.javaClass.getResourceAsStream("/soundcloud/strings-ru.xml")
            ?: throw PatchException("Vietnamese strings resource not found in patch bundle (/soundcloud/strings-ru.xml)")
        val stringsXml = stringsStream.bufferedReader().use { it.readText() }
        val stringsFile = get("res/values-ru/strings.xml", false)
        stringsFile.parentFile.mkdirs()
        stringsFile.writeText(stringsXml)
        filterToDefinedResources("res/values/strings.xml", "res/values-ru/strings.xml", "string")

        // 3. Write res/values-vi/plurals.xml
        val pluralsStream = object {}.javaClass.getResourceAsStream("/soundcloud/plurals-ru.xml")
            ?: throw PatchException("Vietnamese plurals resource not found in patch bundle (/soundcloud/plurals-ru.xml)")
        val pluralsXml = pluralsStream.bufferedReader().use { it.readText() }
        val pluralsFile = get("res/values-ru/plurals.xml", false)
        pluralsFile.parentFile.mkdirs()
        pluralsFile.writeText(pluralsXml)
        filterToDefinedResources("res/values/plurals.xml", "res/values-ru/plurals.xml", "plurals")
    }
}
