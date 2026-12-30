package dev.electroundead.gboardvoice.patches

import app.morphe.patcher.patch.ResourcePatchContext
import app.morphe.patcher.patch.resourcePatch
import app.morphe.patcher.resource.PublicXmlManager
import org.w3c.dom.Document

private const val SETTINGS_ENTRY_KEY = "gboard_voice_entry"
private const val SETTINGS_ENTRY_TITLE_RESOURCE = "gboard_voice_settings_entry_title"
private const val SETTINGS_ENTRY_TITLE = "Gboard ASR Patches"
private const val VALUES_STRINGS_PATH = "res/values/strings.xml"
private const val VALUES_RU_STRINGS_PATH = "res/values-ru/strings.xml"
private const val EMPTY_RESOURCES_XML = "<?xml version=\"1.0\" encoding=\"utf-8\"?>\n<resources/>\n"
private const val HEADER_PREFERENCE_TAG =
    "com.google.android.libraries.inputmethod.settings.widget.HeaderPreference"
private const val RATE_US_PREFERENCE_TAG =
    "com.google.android.libraries.inputmethod.rateus.RateUsPreference"

/**
 * Shared Settings Hub dependency used by every configurable Gboard ASR module
 * (Voice, Spacebar, YDIC, Per-app language, iOS Emoji, iOS Sounds).
 * Registers VoiceSettingsActivity in AndroidManifest.xml and inserts the Gboard settings entry.
 */
internal val voiceSettingsHubPatch = resourcePatch(
    description = "Register the shared Gboard ASR settings hub activity and Gboard settings entry.",
) {
    compatibleWith(VoiceConstants.STOCK)
    compatibleWith(VoiceConstants.PATCHED)
    finalize {
        registerSettingsHubActivity(this)
        applyVoiceSettingsEntry(this)
    }
}

internal val voiceSettingsEntryPatch = voiceSettingsHubPatch

private fun registerSettingsHubActivity(context: ResourcePatchContext) = with(context) {
    document("AndroidManifest.xml").use { document ->
        val application = document.documentElement.childElements("application").firstOrNull()
            ?: error("Could not find application element in AndroidManifest.xml")
        val settingsActivity = application.childElements("activity").firstOrNull {
            it.androidAttribute("name") == VoiceConstants.SETTINGS_ACTIVITY_CLASS
        } ?: document.createElement("activity").also { application.appendChild(it) }
        settingsActivity.setAndroidAttribute("name", VoiceConstants.SETTINGS_ACTIVITY_CLASS)
        settingsActivity.setAndroidAttribute("exported", "false")
        settingsActivity.setAndroidAttribute(
            "configChanges",
            "orientation|screenSize|smallestScreenSize|screenLayout|uiMode",
        )
    }
}

private fun applyVoiceSettingsEntry(context: ResourcePatchContext) = with(context) {
    ensureEntryTitleResources()
    val packageName = document("AndroidManifest.xml").use {
        it.documentElement.getAttribute("package")
    }
    check(packageName.isNotBlank()) { "Could not read package name from AndroidManifest.xml" }

    VoiceConstants.SETTINGS_XML_PATHS.forEach { path ->
        val f = this[path, false]
        if (f.isFile || runCatching { decode(path) }.isSuccess) {
            runCatching {
                document(path).use { doc -> insertSettingsEntry(doc, packageName) }
            }
        }
    }
}

private fun ResourcePatchContext.ensureEntryTitleResources() {
    runCatching { decode(VALUES_STRINGS_PATH) }
    runCatching { decode(VALUES_RU_STRINGS_PATH) }

    document(VALUES_STRINGS_PATH).use {
        upsertStringResource(it, SETTINGS_ENTRY_TITLE_RESOURCE, SETTINGS_ENTRY_TITLE)
    }

    val ruFile = this[VALUES_RU_STRINGS_PATH, false]
    if (!ruFile.isFile) {
        ruFile.parentFile?.mkdirs()
        ruFile.writeText(EMPTY_RESOURCES_XML, Charsets.UTF_8)
    }
    document(VALUES_RU_STRINGS_PATH).use {
        upsertStringResource(it, SETTINGS_ENTRY_TITLE_RESOURCE, SETTINGS_ENTRY_TITLE)
    }

    PublicXmlManager(this["res/values/public.xml"]).use { publicIds ->
        publicIds.createPublicId("string", SETTINGS_ENTRY_TITLE_RESOURCE)
    }
}

private fun insertSettingsEntry(document: Document, packageName: String) {
    val root = document.documentElement ?: return
    val candidateEntries = root.childElements().flatMap { parent ->
        if (parent.tagName == "androidx.preference.PreferenceCategory") parent.childElements()
        else sequenceOf(parent)
    }.toList()
    val footer = root.childElements().firstOrNull {
        it.tagName == "com.android.settingslib.widget.FooterPreference"
    }
    val targetCategory = root.childElements("androidx.preference.PreferenceCategory").lastOrNull()
    val iconValue = candidateEntries.firstOrNull { it.tagName == RATE_US_PREFERENCE_TAG }
        ?.androidAttribute("icon")
    val existing = candidateEntries.firstOrNull { it.androidAttribute("key") == SETTINGS_ENTRY_KEY }

    val entry = existing?.takeIf { it.tagName == HEADER_PREFERENCE_TAG }
        ?: document.createElement(HEADER_PREFERENCE_TAG).also { created ->
            when {
                existing != null -> existing.parentNode.replaceChild(created, existing)
                targetCategory != null -> targetCategory.appendChild(created)
                footer != null -> root.insertBefore(created, footer)
                else -> root.appendChild(created)
            }
        }

    entry.setAndroidAttribute("persistent", "false")
    entry.setAndroidAttribute("title", "@string/$SETTINGS_ENTRY_TITLE_RESOURCE")
    entry.setAndroidAttribute("selectable", "true")
    entry.setAndroidAttribute("key", SETTINGS_ENTRY_KEY)
    entry.removeAndroidAttribute("summary")
    if (!iconValue.isNullOrBlank()) entry.setAndroidAttribute("icon", iconValue)

    val intent = entry.childElements("intent").firstOrNull()
        ?: document.createElement("intent").also { entry.appendChild(it) }
    intent.setAndroidAttribute("action", "android.intent.action.MAIN")
    intent.setAndroidAttribute("targetPackage", packageName)
    intent.setAndroidAttribute("targetClass", VoiceConstants.SETTINGS_ACTIVITY_CLASS)
}
