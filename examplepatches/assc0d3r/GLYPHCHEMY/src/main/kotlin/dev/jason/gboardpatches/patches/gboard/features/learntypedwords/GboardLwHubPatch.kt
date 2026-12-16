package dev.jason.gboardpatches.patches.gboard.features.learntypedwords

import app.morphe.patcher.patch.resourcePatch
import dev.jason.gboardpatches.patches.gboard.shared.childElements
import dev.jason.gboardpatches.patches.gboard.shared.gboardCompatibility18_8And18_8_3
import dev.jason.gboardpatches.patches.gboard.shared.gboardPatchesSettingsPatch
import org.w3c.dom.Document
import org.w3c.dom.Element

private const val HUB_ANDROID_NS = "http://schemas.android.com/apk/res/android"
private const val HUB_ACTIVITY = "app.template.extension.lwhub.LwPatchHubActivity"
private const val HUB_ENTRY_KEY = "lw_patch_entry"
private const val HUB_ENTRY_TITLE = "LW patch"
private const val HUB_PATCHES_ENTRY_KEY = "gboard_patches_entry"
private const val HUB_HEADER_TAG =
    "com.google.android.libraries.inputmethod.settings.widget.HeaderPreference"
private const val HUB_RATE_US_TAG =
    "com.google.android.libraries.inputmethod.rateus.RateUsPreference"
private const val HUB_CATEGORY_TAG = "androidx.preference.PreferenceCategory"
private const val HUB_FOOTER_TAG = "com.android.settingslib.widget.FooterPreference"

private val HUB_SETTINGS_XML_PATHS = listOf("res/xml/settings.xml", "res/xml/settings_legacy.xml")

/**
 * The one "LW patch" entry in Gboard's settings, shared by "Learned words backup" and "Per-app
 * keyboard language" (both depend on it, it is not selectable on its own). It opens a small hub
 * screen that lists the screens of whichever of those patches were applied, so neither adds its
 * own entry to the main settings page. The entry sits directly below "gboard_patches_entry"
 * ("Patches") when that entry is present, otherwise at the end of the last preference category.
 */
internal val gboardLwHubPatch = resourcePatch(
    description = "Shared settings hub entry for learned-words patches.",
) {
    compatibleWith(gboardCompatibility18_8And18_8_3())
    dependsOn(gboardPatchesSettingsPatch)

    finalize {
        var packageName = ""
        document("AndroidManifest.xml").use {
            packageName = it.documentElement.getAttribute("package")
            addHubActivity(it)
        }
        check(packageName.isNotBlank()) { "Could not read the package name from AndroidManifest.xml" }

        var edited = 0
        for (path in HUB_SETTINGS_XML_PATHS) {
            try {
                document(path).use { addHubEntry(it, packageName) }
                edited++
            } catch (ignored: Exception) {
                // This Gboard build has no such settings file: the other one is enough.
            }
        }
        check(edited > 0) { "Could not find Gboard's settings XML to add the LW patch entry" }
    }
}

private fun addHubActivity(document: Document) {
    val application = document.documentElement.hubChildren("application").firstOrNull()
        ?: error("Could not find the application element in AndroidManifest.xml")

    val activity = application.hubChildren("activity").firstOrNull {
        it.hubAttr("name") == HUB_ACTIVITY
    } ?: document.createElement("activity").also(application::appendChild)
    activity.setAttributeNS(HUB_ANDROID_NS, "android:name", HUB_ACTIVITY)
    activity.setAttributeNS(HUB_ANDROID_NS, "android:exported", "false")
    activity.setAttributeNS(
        HUB_ANDROID_NS, "android:theme", "@android:style/Theme.DeviceDefault.DayNight"
    )
}

private fun addHubEntry(document: Document, packageName: String) {
    val root = document.documentElement
    val everything = root.hubChildren().flatMap { child ->
        if (child.tagName == HUB_CATEGORY_TAG) child.hubChildren().toList() else listOf(child)
    }.toList()

    val patchesEntry = everything.firstOrNull { it.hubAttr("key") == HUB_PATCHES_ENTRY_KEY }
    val iconValue = (patchesEntry ?: everything.firstOrNull { it.tagName == HUB_RATE_US_TAG })
        ?.hubAttr("icon")

    val entry = everything.firstOrNull { it.hubAttr("key") == HUB_ENTRY_KEY }
        ?.takeIf { it.tagName == HUB_HEADER_TAG }
        ?: document.createElement(HUB_HEADER_TAG)
    entry.parentNode?.removeChild(entry)

    entry.setAttributeNS(HUB_ANDROID_NS, "android:persistent", "false")
    entry.setAttributeNS(HUB_ANDROID_NS, "android:title", HUB_ENTRY_TITLE)
    entry.setAttributeNS(HUB_ANDROID_NS, "android:selectable", "true")
    entry.setAttributeNS(HUB_ANDROID_NS, "android:key", HUB_ENTRY_KEY)
    if (!iconValue.isNullOrBlank()) {
        entry.setAttributeNS(HUB_ANDROID_NS, "android:icon", iconValue)
    }

    val intent = entry.hubChildren("intent").firstOrNull()
        ?: document.createElement("intent").also(entry::appendChild)
    intent.setAttributeNS(HUB_ANDROID_NS, "android:action", "android.intent.action.MAIN")
    intent.setAttributeNS(HUB_ANDROID_NS, "android:targetPackage", packageName)
    intent.setAttributeNS(HUB_ANDROID_NS, "android:targetClass", HUB_ACTIVITY)

    // Right below "Patches" when it is already there, otherwise at the end of the last list.
    val patchesParent = patchesEntry?.parentNode
    val lastCategory = root.hubChildren().lastOrNull { it.tagName == HUB_CATEGORY_TAG }
    val footer = root.hubChildren().firstOrNull { it.tagName == HUB_FOOTER_TAG }
    when {
        patchesEntry != null && patchesParent != null ->
            patchesParent.insertBefore(entry, patchesEntry.nextSibling)
        lastCategory != null -> lastCategory.appendChild(entry)
        footer != null -> root.insertBefore(entry, footer)
        else -> root.appendChild(entry)
    }
}

private fun Element.hubAttr(localName: String): String? {
    val namespaced = getAttributeNS(HUB_ANDROID_NS, localName)
    if (namespaced.isNotBlank()) {
        return namespaced
    }
    return getAttribute("android:$localName").takeIf { it.isNotBlank() }
}

private fun Element.hubChildren(tagName: String? = null): List<Element> {
    val result = ArrayList<Element>()
    for (i in 0 until childNodes.length) {
        val node = childNodes.item(i)
        if (node is Element && (tagName == null || node.tagName == tagName)) {
            result.add(node)
        }
    }
    return result
}
