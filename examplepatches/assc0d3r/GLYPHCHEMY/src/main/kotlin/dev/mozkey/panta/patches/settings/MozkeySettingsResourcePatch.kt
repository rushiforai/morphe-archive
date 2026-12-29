package dev.mozkey.panta.patches.settings

import dev.jason.gboardpatches.patches.gboard.shared.ANDROID_NS
import dev.jason.gboardpatches.patches.gboard.shared.GBOARD_PATCHES_SETTINGS_ACTIVITY_CLASS
import dev.jason.gboardpatches.patches.gboard.shared.GBOARD_SETTINGS_XML_PATHS
import dev.jason.gboardpatches.patches.gboard.shared.childElements
import dev.jason.gboardpatches.patches.gboard.shared.setManifestAndroidAttribute
import dev.jason.gboardpatches.patches.shared.Constants.COMPATIBILITY_GBOARD
import app.morphe.patcher.patch.ResourcePatchContext
import app.morphe.patcher.patch.resourcePatch
import org.w3c.dom.Document
import org.w3c.dom.Element

internal const val MOZKEY_SETTINGS_ACTIVITY_CLASS = "dev.mozkey.bridge.SettingsActivity"
internal const val MOZKEY_SETTINGS_ENTRY_KEY = "mozkey_settings"
private const val MOZKEY_SETTINGS_TITLE = "日本語入力"
private const val HEADER_PREFERENCE_TAG =
    "com.google.android.libraries.inputmethod.settings.widget.HeaderPreference"
private const val ICON_RESOURCE_PATH = "panta/drawable/mozkey_settings_icon.xml"

internal val mozkeySettingsResourcePatch = resourcePatch(
    description = "Register dev.mozkey.bridge.SettingsActivity and add Mozkey Settings entry.",
) {
    compatibleWith(COMPATIBILITY_GBOARD)

    finalize {
        installSettingsIcon()
        document("AndroidManifest.xml").use { manifestDocument ->
            document(GBOARD_SETTINGS_XML_PATHS[0]).use { settingsDocument ->
                document(GBOARD_SETTINGS_XML_PATHS[1]).use { legacySettingsDocument ->
                    applyMozkeySettings(
                        manifestDocument = manifestDocument,
                        settingsDocuments = listOf(settingsDocument, legacySettingsDocument),
                    )
                }
            }
        }
    }
}

context(context: ResourcePatchContext)
private fun installSettingsIcon() = with(context) {
    val iconStream = object {}.javaClass.classLoader.getResourceAsStream(ICON_RESOURCE_PATH)
        ?: error("Missing bundled settings icon resource: $ICON_RESOURCE_PATH")
    val target = get("res/drawable/mozkey_settings_icon.xml", false)
    target.parentFile?.mkdirs()
    iconStream.use { input ->
        target.outputStream().use { output ->
            input.copyTo(output)
        }
    }
}

internal fun applyMozkeySettings(
    manifestDocument: Document,
    settingsDocuments: List<Document>,
) {
    val manifest = manifestDocument.documentElement
    val application = manifest.childElements("application").firstOrNull()
        ?: error("Could not find <application> in AndroidManifest.xml")
    val packageName = manifest.getAttribute("package")
        .takeIf { it.isNotBlank() }
        ?: error("AndroidManifest.xml is missing package attribute")

    val existingActivity = application.childElements("activity").firstOrNull {
        it.getAttributeNS(ANDROID_NS, "name") == MOZKEY_SETTINGS_ACTIVITY_CLASS ||
            it.getAttribute("android:name") == MOZKEY_SETTINGS_ACTIVITY_CLASS
    }
    val activity = existingActivity ?: manifestDocument.createElement("activity").also {
        application.appendChild(it)
    }
    activity.setManifestAndroidAttribute("name", MOZKEY_SETTINGS_ACTIVITY_CLASS)
    activity.setManifestAndroidAttribute("exported", "false")
    activity.setManifestAndroidAttribute("label", MOZKEY_SETTINGS_TITLE)

    settingsDocuments.forEach { doc ->
        insertMozkeySettingsEntry(doc, packageName)
    }
}

private fun insertMozkeySettingsEntry(doc: Document, packageName: String) {
    val root = doc.documentElement
    val allEntries = root.childElements().flatMap { parent ->
        if (parent.tagName == "androidx.preference.PreferenceCategory") {
            parent.childElements()
        } else {
            sequenceOf(parent)
        }
    }.toList()

    val existing = allEntries.firstOrNull { entry ->
        entry.getAttributeNS(ANDROID_NS, "key") == MOZKEY_SETTINGS_ENTRY_KEY ||
            entry.getAttribute("android:key") == MOZKEY_SETTINGS_ENTRY_KEY
    }
    val entry = existing ?: doc.createElement(HEADER_PREFERENCE_TAG)

    entry.setManifestAndroidAttribute("persistent", "false")
    entry.setManifestAndroidAttribute("title", MOZKEY_SETTINGS_TITLE)
    entry.setManifestAndroidAttribute("selectable", "true")
    entry.setManifestAndroidAttribute("key", MOZKEY_SETTINGS_ENTRY_KEY)
    entry.setManifestAndroidAttribute("icon", "@drawable/mozkey_settings_icon")

    val intent = entry.childElements("intent").firstOrNull()
        ?: doc.createElement("intent").also { entry.appendChild(it) }
    intent.setManifestAndroidAttribute("action", "android.intent.action.MAIN")
    intent.setManifestAndroidAttribute("targetPackage", packageName)
    intent.setManifestAndroidAttribute("targetClass", MOZKEY_SETTINGS_ACTIVITY_CLASS)

    // Place right after PixelBoard's Advanced Settings entry if present, otherwise in the last category.
    val advancedEntry = allEntries.firstOrNull { candidate ->
        candidate.childElements("intent").any { child ->
            val cls = child.getAttributeNS(ANDROID_NS, "targetClass").ifBlank {
                child.getAttribute("android:targetClass")
            }
            cls == GBOARD_PATCHES_SETTINGS_ACTIVITY_CLASS || cls.endsWith("GboardPatchesSettingsActivity")
        }
    }

    if (advancedEntry != null && advancedEntry.parentNode != null) {
        val parent = advancedEntry.parentNode
        if (entry.parentNode != parent || advancedEntry.nextSibling != entry) {
            parent.insertBefore(entry, advancedEntry.nextSibling)
        }
        return
    }

    val targetCategory = root.childElements("androidx.preference.PreferenceCategory").lastOrNull()
    val footerPreference = root.childElements().firstOrNull {
        it.tagName == "com.android.settingslib.widget.FooterPreference"
    }
    val parent = targetCategory ?: root
    if (entry.parentNode != parent) {
        parent.insertBefore(entry, if (targetCategory == null) footerPreference else null)
    }
}
