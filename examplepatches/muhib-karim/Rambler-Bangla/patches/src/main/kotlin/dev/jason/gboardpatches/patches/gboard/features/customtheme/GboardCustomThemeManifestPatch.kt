package dev.jason.gboardpatches.patches.gboard.features.customtheme

import app.morphe.patcher.patch.ResourcePatchContext
import app.morphe.patcher.patch.resourcePatch
import dev.jason.gboardpatches.patches.gboard.shared.childElements
import dev.jason.gboardpatches.patches.gboard.shared.ensureManifestUsesPermission
import dev.jason.gboardpatches.patches.gboard.shared.manifestAndroidAttribute
import dev.jason.gboardpatches.patches.gboard.shared.setManifestAndroidAttribute
import dev.jason.gboardpatches.patches.shared.Constants.COMPATIBILITY_GBOARD
import org.w3c.dom.Document
import org.w3c.dom.Element

internal val gboardCustomThemeManifestPatch = resourcePatch(
    description = "為 Custom Theme 按需下載加入網路權限並宣告已安裝應用程式查詢可見性。",
) {
    compatibleWith(COMPATIBILITY_GBOARD)
    finalize { ensureCustomThemeManifest() }
}

context(context: ResourcePatchContext)
private fun ensureCustomThemeManifest() = with(context) {
    document("AndroidManifest.xml").use { document ->
        val manifest = document.documentElement
        ensureManifestUsesPermission(document, manifest, "android.permission.INTERNET")
        ensureLauncherQueriesIntent(document, manifest)
    }
}

private fun ensureLauncherQueriesIntent(document: Document, manifest: Element) {
    val queries = manifest.childElements("queries").firstOrNull()
        ?: document.createElement("queries").also { created ->
            val application = manifest.childElements("application").firstOrNull()
            if (application == null) {
                manifest.appendChild(created)
            } else {
                manifest.insertBefore(created, application)
            }
        }
    val hasLauncher = queries.childElements("intent").any { intent ->
        intent.childElements("action").any {
            it.manifestAndroidAttribute("name") == ACTION_MAIN
        } && intent.childElements("category").any {
            it.manifestAndroidAttribute("name") == CATEGORY_LAUNCHER
        }
    }
    if (!hasLauncher) {
        val intent = document.createElement("intent").also(queries::appendChild)
        document.createElement("action").also(intent::appendChild)
            .setManifestAndroidAttribute("name", ACTION_MAIN)
        document.createElement("category").also(intent::appendChild)
            .setManifestAndroidAttribute("name", CATEGORY_LAUNCHER)
    }
}

private const val ACTION_MAIN = "android.intent.action.MAIN"
private const val CATEGORY_LAUNCHER = "android.intent.category.LAUNCHER"
