package dev.coloros17.gboard.patches

import app.morphe.patcher.patch.document
import app.morphe.patcher.patch.patch
import org.w3c.dom.Document
import org.w3c.dom.Element
import org.w3c.dom.Node

private const val ANDROID_NS = "http://schemas.android.com/apk/res/android"
private const val SETTINGS_ACTIVITY_CLASS =
    "dev.coloros17.gboard.extension.settings.ColorOs17SettingsActivity"
private const val SETTINGS_ENTRY_KEY = "coloros17_ui_settings_entry"
private const val SETTINGS_ENTRY_TITLE = "ColorOS 17 UI"
private const val HEADER_PREFERENCE_TAG =
    "com.google.android.libraries.inputmethod.settings.widget.HeaderPreference"
private const val RATE_US_PREFERENCE_TAG =
    "com.google.android.libraries.inputmethod.rateus.RateUsPreference"
private val SETTINGS_XML_PATHS = listOf(
    "res/xml/settings.xml",
    "res/xml/settings_legacy.xml",
)

/**
 * Registers ColorOs17SettingsActivity in AndroidManifest.xml and injects a non-colliding
 * "ColorOS 17 UI" entry in Gboard's Settings menu (works standalone AND alongside
 * jasonwu1994/Gboard-patches' "Patches" entry and "Package Rename").
 */
internal val colorOs17SettingsResourcePatch = patch(
    description = "Registers the ColorOS 17 UI Settings screen inside Gboard Settings.",
) {
    compatibleWith(ColorOs17Constants.COMPATIBILITY_GBOARD)

    execute {
        applySettingsInjection()
    }

    finalize {
        // Re-sync targetPackage in case Package Rename ran between execute and finalize.
        syncIntentTargetPackage()
    }
}

// Alias kept for callers that expect the shorter name.
val colorOs17SettingsPatch = colorOs17SettingsResourcePatch

private fun applySettingsInjection() {
    document("AndroidManifest.xml").use { manifestDoc ->
        val manifest = manifestDoc.documentElement
        val application = manifest.childElements("application").firstOrNull()
            ?: error("Missing <application> in AndroidManifest.xml")
        val packageName = manifest.getAttribute("package").ifBlank { ColorOs17Constants.GBOARD_PACKAGE_NAME }

        val existingActivity = application.childElements("activity").firstOrNull {
            it.androidAttr("name") == SETTINGS_ACTIVITY_CLASS
        }
        val activity = existingActivity ?: manifestDoc.createElement("activity").also {
            application.appendChild(it)
        }
        activity.setAndroidAttr("name", SETTINGS_ACTIVITY_CLASS)
        activity.setAndroidAttr("label", SETTINGS_ENTRY_TITLE)
        activity.setAndroidAttr("exported", "true")
        activity.setAndroidAttr("theme", "@android:style/Theme.DeviceDefault.NoActionBar")

        SETTINGS_XML_PATHS.forEach { xmlPath ->
            try {
                document(xmlPath).use { settingsDoc ->
                    injectSettingsEntry(settingsDoc, packageName)
                }
            } catch (_: Throwable) {
                // Legacy settings XML may be absent on some builds; ignore cleanly.
            }
        }
    }
}

private fun syncIntentTargetPackage() {
    val currentPkg = document("AndroidManifest.xml").use { manifestDoc ->
        manifestDoc.documentElement.getAttribute("package").ifBlank { ColorOs17Constants.GBOARD_PACKAGE_NAME }
    }
    SETTINGS_XML_PATHS.forEach { xmlPath ->
        try {
            document(xmlPath).use { settingsDoc ->
                injectSettingsEntry(settingsDoc, currentPkg)
            }
        } catch (_: Throwable) {
        }
    }
}

private fun injectSettingsEntry(doc: Document, packageName: String) {
    val root = doc.documentElement
    val allEntries = root.childElements().flatMap { parent ->
        if (parent.tagName == "androidx.preference.PreferenceCategory") {
            parent.childElements()
        } else {
            sequenceOf(parent)
        }
    }.toList()

    val footer = root.childElements().firstOrNull {
        it.tagName == "com.android.settingslib.widget.FooterPreference"
    }
    val targetCategory = root.childElements("androidx.preference.PreferenceCategory").lastOrNull()
    val iconRef = allEntries.firstOrNull { it.tagName == RATE_US_PREFERENCE_TAG }?.androidAttr("icon")

    val existing = allEntries.firstOrNull { it.androidAttr("key") == SETTINGS_ENTRY_KEY }
    val entry = existing?.takeIf { it.tagName == HEADER_PREFERENCE_TAG }
        ?: doc.createElement(HEADER_PREFERENCE_TAG).also { created ->
            when {
                existing != null -> existing.parentNode.replaceChild(created, existing)
                targetCategory != null -> targetCategory.appendChild(created)
                footer != null -> root.insertBefore(created, footer)
                else -> root.appendChild(created)
            }
        }

    entry.setAndroidAttr("persistent", "false")
    entry.setAndroidAttr("title", SETTINGS_ENTRY_TITLE)
    entry.setAndroidAttr("selectable", "true")
    entry.setAndroidAttr("key", SETTINGS_ENTRY_KEY)
    if (!iconRef.isNullOrBlank()) {
        entry.setAndroidAttr("icon", iconRef)
    }

    val intent = entry.childElements("intent").firstOrNull()
        ?: doc.createElement("intent").also { entry.appendChild(it) }
    intent.setAndroidAttr("action", "android.intent.action.MAIN")
    intent.setAndroidAttr("targetPackage", packageName)
    intent.setAndroidAttr("targetClass", SETTINGS_ACTIVITY_CLASS)
}

private fun Element.childElements(tagName: String? = null): Sequence<Element> = sequence {
    val nodes = childNodes
    for (i in 0 until nodes.length) {
        val node = nodes.item(i)
        if (node.nodeType == Node.ELEMENT_NODE && node is Element) {
            if (tagName == null || node.tagName == tagName) {
                yield(node)
            }
        }
    }
}

private fun Element.androidAttr(localName: String): String? {
    val ns = getAttributeNS(ANDROID_NS, localName)
    if (ns.isNotBlank()) return ns
    return getAttribute("android:$localName").takeIf { it.isNotBlank() }
}

private fun Element.setAndroidAttr(localName: String, value: String) {
    setAttributeNS(ANDROID_NS, "android:$localName", value)
}