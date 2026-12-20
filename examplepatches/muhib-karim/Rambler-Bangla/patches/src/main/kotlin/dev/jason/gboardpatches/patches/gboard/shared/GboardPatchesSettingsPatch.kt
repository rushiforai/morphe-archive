package dev.jason.gboardpatches.patches.gboard.shared

import app.morphe.patcher.patch.*
import dev.jason.gboardpatches.patches.shared.Constants.COMPATIBILITY_GBOARD
import dev.jason.gboardpatches.patches.shared.Constants.GBOARD_PATCH_VERSION
import org.w3c.dom.Document

internal val gboardPatchesSettingsPatch = resourcePatch(description = "在 Gboard 設定底部加入 Patches 入口。") {
    compatibleWith(COMPATIBILITY_GBOARD)
    dependsOn(gboardPatchesExtensionCarrierPatch, gboardPatchesPreviewAssetsPatch, gboardPatchesSettingsTextAssetsPatch)
    finalize {
        document("AndroidManifest.xml").use { manifest ->
            document(GBOARD_SETTINGS_XML_PATHS[0]).use { s1 ->
                document(GBOARD_SETTINGS_XML_PATHS[1]).use { s2 -> applyGboardPatchesSettings(manifest, listOf(s1, s2)) }
            }
        }
    }
}

internal fun applyGboardPatchesSettings(manifestDocument: Document, settingsDocuments: List<Document>) {
    require(settingsDocuments.size == GBOARD_SETTINGS_XML_PATHS.size) { "Expected both Gboard settings documents" }
    val manifest = manifestDocument.documentElement
    val application = manifest.childElements("application").firstOrNull() ?: error("Could not find application element in AndroidManifest.xml")
    val packageName = manifest.getAttribute("package")
    ensureManifestComponent(manifestDocument, application, "activity", GBOARD_PATCHES_SETTINGS_ACTIVITY_CLASS).setManifestAndroidAttribute("exported", "false")
    ensureManifestComponent(manifestDocument, application, "provider", GBOARD_PATCHES_SETTINGS_PROVIDER_CLASS).apply {
        setManifestAndroidAttribute("authorities", packageName + GBOARD_PATCHES_SETTINGS_PROVIDER_AUTHORITY_SUFFIX)
        setManifestAndroidAttribute("exported", "false")
    }
    settingsDocuments.forEach { doc ->
        val root = doc.documentElement
        val entries = root.childElements().flatMap { if (it.tagName == "androidx.preference.PreferenceCategory") it.childElements() else sequenceOf(it) }.toList()
        val footer = root.childElements().firstOrNull { it.tagName == "com.android.settingslib.widget.FooterPreference" }
        val targetCat = root.childElements("androidx.preference.PreferenceCategory").lastOrNull()
        val icon = entries.firstOrNull { it.tagName == RATE_US_PREFERENCE_TAG }?.manifestAndroidAttribute("icon")
        val existing = entries.firstOrNull { it.manifestAndroidAttribute("key") == PATCHES_SETTINGS_ENTRY_KEY }
        val entry = existing?.takeIf { it.tagName == HEADER_PREFERENCE_TAG } ?: doc.createElement(HEADER_PREFERENCE_TAG).also { created ->
            when {
                existing != null -> existing.parentNode.replaceChild(created, existing)
                targetCat != null -> targetCat.appendChild(created)
                footer != null -> root.insertBefore(created, footer)
                else -> root.appendChild(created)
            }
        }
        entry.setManifestAndroidAttribute("persistent", "false")
        entry.setManifestAndroidAttribute("title", "Patches")
        entry.setManifestAndroidAttribute("selectable", "true")
        entry.setManifestAndroidAttribute("key", PATCHES_SETTINGS_ENTRY_KEY)
        entry.setManifestAndroidAttribute("summary", patchesEntrySummary())
        if (!icon.isNullOrBlank()) entry.setManifestAndroidAttribute("icon", icon)
        val intent = entry.childElements("intent").firstOrNull() ?: doc.createElement("intent").also(entry::appendChild)
        intent.setManifestAndroidAttribute("action", "android.intent.action.MAIN")
        intent.setManifestAndroidAttribute("targetPackage", packageName)
        intent.setManifestAndroidAttribute("targetClass", GBOARD_PATCHES_SETTINGS_ACTIVITY_CLASS)
        if (targetCat != null && entry.parentNode != targetCat) {
            entry.parentNode?.removeChild(entry); targetCat.appendChild(entry)
        } else if (targetCat == null && footer != null && entry.parentNode != root) {
            entry.parentNode?.removeChild(entry); root.insertBefore(entry, footer)
        }
    }
}

internal fun patchesEntrySummary(version: String = GBOARD_PATCH_VERSION): String = "Rambler Bangla v$version"
internal const val GBOARD_PATCHES_SETTINGS_ACTIVITY_CLASS = "dev.jason.gboardpatches.extension.settings.GboardPatchesSettingsActivity"
internal const val GBOARD_PATCHES_SETTINGS_PROVIDER_CLASS = "dev.jason.gboardpatches.extension.settings.GboardPatchesSettingsProvider"
internal const val GBOARD_PATCHES_SETTINGS_PROVIDER_AUTHORITY_SUFFIX = ".gboard_patches"
private const val PATCHES_SETTINGS_ENTRY_KEY = "gboard_patches_entry"
private const val HEADER_PREFERENCE_TAG = "com.google.android.libraries.inputmethod.settings.widget.HeaderPreference"
private const val RATE_US_PREFERENCE_TAG = "com.google.android.libraries.inputmethod.rateus.RateUsPreference"
internal val GBOARD_SETTINGS_XML_PATHS = listOf("res/xml/settings.xml", "res/xml/settings_legacy.xml")
