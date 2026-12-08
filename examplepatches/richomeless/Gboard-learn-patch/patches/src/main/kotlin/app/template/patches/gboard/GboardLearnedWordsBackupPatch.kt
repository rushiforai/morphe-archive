package app.template.patches.gboard

import app.morphe.patcher.patch.resourcePatch
import org.w3c.dom.Document
import org.w3c.dom.Element

private const val ACTIVITY_CLASS = "app.template.extension.learnwords.LearnedWordsBackupActivity"
private const val LIST_ACTIVITY_CLASS = "app.template.extension.learnwords.LearnedWordsListActivity"
private const val ENTRY_KEY = "learned_words_backup_entry"
private const val ENTRY_TITLE = "Learned words"

// The "Patches" entry that jasonwu1994/Gboard-patches puts at the bottom of Gboard's settings.
private const val PATCHES_ENTRY_KEY = "gboard_patches_entry"

private const val ANDROID_NS = "http://schemas.android.com/apk/res/android"
private const val HEADER_PREFERENCE_TAG =
    "com.google.android.libraries.inputmethod.settings.widget.HeaderPreference"
private const val RATE_US_PREFERENCE_TAG =
    "com.google.android.libraries.inputmethod.rateus.RateUsPreference"
private const val CATEGORY_TAG = "androidx.preference.PreferenceCategory"
private const val FOOTER_TAG = "com.android.settingslib.widget.FooterPreference"

/** The new and the legacy Gboard settings home page. */
private val SETTINGS_XML_PATHS = listOf("res/xml/settings.xml", "res/xml/settings_legacy.xml")

/**
 * Optional add-on of "Learn typed words": adds a "Learned words" entry to Gboard's settings (next to
 * the "Patches" entry) that opens a screen to export the learned words to a file and import them
 * back. It is a separate patch so people who do not want it can leave it unselected in Morphe.
 *
 * Only resources are edited (a manifest activity and one settings entry), so nothing here depends
 * on Gboard's obfuscated code. The entry opens the activity with an explicit intent (target package
 * and class), exactly like the \"Patches\" entry does: Gboard's settings page does not resolve a
 * plain action-only intent and shows \"No application found to handle the action\".
 */
@Suppress("unused")
val learnedWordsBackupPatch = resourcePatch(
    name = "Learned words backup",
    description = "Adds a \"Learned words\" entry to Gboard settings to export the words learned by " +
        "\"Learn typed words\" to a file and import them back (merged, nothing is lost).",
    default = false
) {
    compatibleWith(COMPATIBILITY_GBOARD)

    dependsOn(learnTypedWordsPatch)

    finalize {
        var packageName = ""
        document("AndroidManifest.xml").use {
            packageName = it.documentElement.getAttribute("package")
            addBackupActivity(it)
        }
        check(packageName.isNotBlank()) { "Could not read the package name from AndroidManifest.xml" }

        var edited = 0
        for (path in SETTINGS_XML_PATHS) {
            try {
                document(path).use { addSettingsEntry(it, packageName) }
                edited++
            } catch (ignored: Exception) {
                // This Gboard build has no such settings file: the other one is enough.
            }
        }
        check(edited > 0) { "Could not find Gboard's settings XML to add the Learned words entry" }
    }
}

private fun addBackupActivity(document: Document) {
    val application = document.documentElement.elementChildren("application").firstOrNull()
        ?: error("Could not find the application element in AndroidManifest.xml")

    // The backup screen, and the plain list of learned words that it opens.
    for (className in listOf(ACTIVITY_CLASS, LIST_ACTIVITY_CLASS)) {
        val activity = application.elementChildren("activity").firstOrNull {
            it.androidAttribute("name") == className
        } ?: document.createElement("activity").also(application::appendChild)

        activity.setAttributeNS(ANDROID_NS, "android:name", className)
        // Only Gboard's own settings / the backup screen open them, through explicit intents.
        activity.setAttributeNS(ANDROID_NS, "android:exported", "false")
    }
}

private fun addSettingsEntry(document: Document, packageName: String) {
    val root = document.documentElement
    val everything = root.elementChildren().flatMap { child ->
        if (child.tagName == CATEGORY_TAG) child.elementChildren() else listOf(child)
    }

    val patchesEntry = everything.firstOrNull { it.androidAttribute("key") == PATCHES_ENTRY_KEY }
    val iconValue = (patchesEntry ?: everything.firstOrNull { it.tagName == RATE_US_PREFERENCE_TAG })
        ?.androidAttribute("icon")

    val entry = everything.firstOrNull { it.androidAttribute("key") == ENTRY_KEY }
        ?.takeIf { it.tagName == HEADER_PREFERENCE_TAG }
        ?: document.createElement(HEADER_PREFERENCE_TAG)
    entry.parentNode?.removeChild(entry)

    entry.setAttributeNS(ANDROID_NS, "android:persistent", "false")
    entry.setAttributeNS(ANDROID_NS, "android:title", ENTRY_TITLE)
    entry.setAttributeNS(ANDROID_NS, "android:selectable", "true")
    entry.setAttributeNS(ANDROID_NS, "android:key", ENTRY_KEY)
    if (!iconValue.isNullOrBlank()) {
        entry.setAttributeNS(ANDROID_NS, "android:icon", iconValue)
    }

    val intent = entry.elementChildren("intent").firstOrNull()
        ?: document.createElement("intent").also(entry::appendChild)
    intent.setAttributeNS(ANDROID_NS, "android:action", "android.intent.action.MAIN")
    intent.setAttributeNS(ANDROID_NS, "android:targetPackage", packageName)
    intent.setAttributeNS(ANDROID_NS, "android:targetClass", ACTIVITY_CLASS)

    // Right below "Patches" when it is already there, otherwise at the end of the last list.
    val patchesParent = patchesEntry?.parentNode
    val lastCategory = root.elementChildren().lastOrNull { it.tagName == CATEGORY_TAG }
    val footer = root.elementChildren().firstOrNull { it.tagName == FOOTER_TAG }
    when {
        patchesEntry != null && patchesParent != null ->
            patchesParent.insertBefore(entry, patchesEntry.nextSibling)
        lastCategory != null -> lastCategory.appendChild(entry)
        footer != null -> root.insertBefore(entry, footer)
        else -> root.appendChild(entry)
    }
}

private fun Element.androidAttribute(localName: String): String? {
    val namespaced = getAttributeNS(ANDROID_NS, localName)
    if (namespaced.isNotBlank()) {
        return namespaced
    }
    return getAttribute("android:$localName").takeIf { it.isNotBlank() }
}

private fun Element.elementChildren(tagName: String? = null): List<Element> {
    val result = ArrayList<Element>()
    for (i in 0 until childNodes.length) {
        val node = childNodes.item(i)
        if (node is Element && (tagName == null || node.tagName == tagName)) {
            result.add(node)
        }
    }
    return result
}
