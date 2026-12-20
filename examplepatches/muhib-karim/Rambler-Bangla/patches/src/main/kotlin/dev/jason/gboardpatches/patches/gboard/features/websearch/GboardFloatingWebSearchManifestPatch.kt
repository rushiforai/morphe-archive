package dev.jason.gboardpatches.patches.gboard.features.websearch

import app.morphe.patcher.patch.resourcePatch
import dev.jason.gboardpatches.patches.gboard.shared.*
import dev.jason.gboardpatches.patches.shared.Constants.COMPATIBILITY_GBOARD
import org.w3c.dom.*

private const val CUSTOM_TABS_SERVICE_ACTION = "android.support.customtabs.action.CustomTabsService"
private const val ACTION_VIEW = "android.intent.action.VIEW"
private const val CATEGORY_BROWSABLE = "android.intent.category.BROWSABLE"
private const val HTTPS_SCHEME = "https"

internal val gboardFloatingWebSearchManifestPatch = resourcePatch(
    description = "宣告 Floating Web Search 的瀏覽器與 Custom Tabs package visibility。",
) {
    compatibleWith(COMPATIBILITY_GBOARD)
    finalize {
        document("AndroidManifest.xml").use { doc ->
            val manifest = doc.documentElement
            val queries = manifest.childElements("queries").firstOrNull() ?: doc.createElement("queries").also { created ->
                manifest.childElements("application").firstOrNull()?.let { manifest.insertBefore(created, it) }
                    ?: manifest.appendChild(created)
            }
            val serviceIntent = queries.childElements("intent").firstOrNull {
                it.childElements("action").any { a -> a.manifestAndroidAttribute("name") == CUSTOM_TABS_SERVICE_ACTION }
            } ?: doc.createElement("intent").also(queries::appendChild)
            serviceIntent.ensureNamedChild(doc, "action", CUSTOM_TABS_SERVICE_ACTION)

            val viewIntent = queries.childElements("intent").firstOrNull { c ->
                c.childElements("action").any { it.manifestAndroidAttribute("name") == ACTION_VIEW } &&
                    c.childElements("category").any { it.manifestAndroidAttribute("name") == CATEGORY_BROWSABLE } &&
                    c.childElements("data").any { it.manifestAndroidAttribute("scheme") == HTTPS_SCHEME }
            } ?: doc.createElement("intent").also(queries::appendChild)
            viewIntent.ensureNamedChild(doc, "action", ACTION_VIEW)
            viewIntent.ensureNamedChild(doc, "category", CATEGORY_BROWSABLE)
            val data = viewIntent.childElements("data").firstOrNull { it.manifestAndroidAttribute("scheme") == HTTPS_SCHEME }
                ?: doc.createElement("data").also(viewIntent::appendChild)
            data.setManifestAndroidAttribute("scheme", HTTPS_SCHEME)
        }
    }
}

private fun Element.ensureNamedChild(document: Document, tag: String, name: String) {
    val child = childElements(tag).firstOrNull { it.manifestAndroidAttribute("name") == name }
        ?: document.createElement(tag).also(::appendChild)
    child.setManifestAndroidAttribute("name", name)
}
