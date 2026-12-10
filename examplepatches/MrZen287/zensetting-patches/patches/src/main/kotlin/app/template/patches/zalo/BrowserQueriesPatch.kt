package app.template.patches.zalo

import app.morphe.patcher.patch.resourcePatch
import org.w3c.dom.Document
import org.w3c.dom.Element

// [Antigravity 2026-12-06] Ported from kazexor-patches BrowserQueriesPatch
private const val VIEW = "android.intent.action.VIEW"
private const val BROWSABLE = "android.intent.category.BROWSABLE"
private val BROWSER_SCHEMES = listOf("https", "http")

private fun Element.childElements(tag: String) =
    (0 until childNodes.length).map { childNodes.item(it) }.filterIsInstance<Element>().filter { it.tagName == tag }

internal fun Document.manifestQueries(): Element =
    documentElement.childElements("queries").firstOrNull()
        ?: createElement("queries").also { documentElement.appendChild(it) }

internal val browserQueriesPatch = resourcePatch {
    execute {
        document("AndroidManifest.xml").use { manifest ->
            val queries = manifest.manifestQueries()
            BROWSER_SCHEMES.forEach { scheme ->
                val declared = queries.childElements("intent").any { intent ->
                    intent.childElements("action").any { it.getAttribute("android:name") == VIEW } &&
                        intent.childElements("category").any { it.getAttribute("android:name") == BROWSABLE } &&
                        intent.childElements("data").any { it.getAttribute("android:scheme") == scheme }
                }
                if (!declared) queries.appendChild(manifest.createElement("intent").apply {
                    appendChild(manifest.createElement("action").apply { setAttribute("android:name", VIEW) })
                    appendChild(manifest.createElement("category").apply { setAttribute("android:name", BROWSABLE) })
                    appendChild(manifest.createElement("data").apply { setAttribute("android:scheme", scheme) })
                })
            }
        }
    }
}
