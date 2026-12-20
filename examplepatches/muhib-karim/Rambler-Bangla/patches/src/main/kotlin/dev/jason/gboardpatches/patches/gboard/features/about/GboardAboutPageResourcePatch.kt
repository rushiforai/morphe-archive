package dev.jason.gboardpatches.patches.gboard.features.about

import app.morphe.patcher.patch.*
import dev.jason.gboardpatches.patches.gboard.shared.*
import dev.jason.gboardpatches.patches.shared.Constants.COMPATIBILITY_GBOARD
import dev.jason.gboardpatches.patches.shared.Constants.GBOARD_PATCH_AUTHOR
import dev.jason.gboardpatches.patches.shared.Constants.GBOARD_PATCH_AUTHOR_URL
import dev.jason.gboardpatches.patches.shared.Constants.GBOARD_PATCH_REPOSITORY_URL
import dev.jason.gboardpatches.patches.shared.Constants.GBOARD_PATCH_SUPPORT_URL
import dev.jason.gboardpatches.patches.shared.Constants.GBOARD_PATCH_VERSION
import org.w3c.dom.*

internal const val ABOUT_XML = "res/xml/setting_about.xml"
private val ABOUT_VERSION_TITLE_REFS = mapOf("@string/APKTOOL_RENAMED_0x7f140b30" to "@string/APKTOOL_RENAMED_0x7f140b3a", "@string/string_0x7f140b30" to "@string/string_0x7f140b3a")
private const val ABOUT_PREFERENCE_CLASS = "com.google.android.libraries.inputmethod.settings.widget.ExtendedPreference"
internal const val ABOUT_APP_UPDATES_KEY = "gboard_about_app_updates"
internal const val ABOUT_BUY_ME_A_COFFEE_KEY = "gboard_about_buy_me_a_coffee"
internal const val ABOUT_RAMBLER_CATEGORY_KEY = "gboard_about_rambler_category"
internal const val ABOUT_RAMBLER_CATEGORY_TITLE = "Rambler Bangla"
private const val ABOUT_CATEGORY_CLASS = "androidx.preference.PreferenceCategory"
private const val ABOUT_AUTHOR_KEY = "gboard_about_author"
private const val ABOUT_PATCH_VERSION_KEY = "gboard_about_patch_version"
private const val ABOUT_APP_UPDATES_ACTION = "dev.abotmaker.ramblerenhancements.OPEN_SETTINGS"
internal const val ABOUT_APP_UPDATES_TARGET_CLASS = "dev.abotmaker.ramblerenhancements.RamblerEnhancementsActivity"
private const val ABOUT_APP_UPDATES_SECTION_EXTRA = "section"
private const val ABOUT_APP_UPDATES_SECTION_VALUE = "updates"

internal val gboardAboutPageResourcePatch = resourcePatch(description = "在關於頁加入 patch 資訊。") {
    compatibleWith(COMPATIBILITY_GBOARD)
    finalize {
        val (targetPackage, hasRambler) = document("AndroidManifest.xml").use { manifest ->
            manifest.documentElement.getAttribute("package").takeIf { it.isNotBlank() } to hasRamblerEnhancementsActivity(manifest)
        }
        document(ABOUT_XML).use { applyGboardAboutPagePatch(it, targetPackage, hasRambler) }
    }
}

internal fun hasRamblerEnhancementsActivity(manifestDocument: Document): Boolean =
    manifestDocument.documentElement.childElements("application").firstOrNull()
        ?.childElements("activity")?.any { it.androidAttribute("name") == ABOUT_APP_UPDATES_TARGET_CLASS } == true

internal fun applyGboardAboutPagePatch(aboutDocument: Document, targetPackage: String? = null, includeAppUpdates: Boolean = true) {
    val screen = aboutDocument.documentElement; val children = screen.childElements()
    val versionCandidates = children.filter { it.androidAttribute("key") in ABOUT_VERSION_TITLE_REFS }.toList()
    check(versionCandidates.size == 1) {
        val observed = children.joinToString { "${it.tagName}[key=${it.androidAttribute("key")},title=${it.androidAttribute("title")}]" }
        "Expected exactly one 18.5.4 version preference in $ABOUT_XML, found ${versionCandidates.size}; observed=$observed"
    }
    val versionPref = versionCandidates.single()
    check(versionPref.tagName == ABOUT_PREFERENCE_CLASS && versionPref.androidAttribute("title") == ABOUT_VERSION_TITLE_REFS.getValue(versionPref.androidAttribute("key")) &&
        versionPref.androidAttribute("persistent") == "false" && versionPref.androidAttribute("focusable") == "false" &&
        versionPref.androidAttribute("selectable") == "false" && versionPref.androidAttribute("maxLines") == "100") {
        "Unexpected 18.5.4 version preference identity or metadata in $ABOUT_XML"
    }
    val matchingCategories = screen.elementsByKey(ABOUT_RAMBLER_CATEGORY_KEY)
    val category = matchingCategories.firstOrNull { it.tagName == ABOUT_CATEGORY_CLASS } ?: aboutDocument.createElement(ABOUT_CATEGORY_CLASS)
    matchingCategories.filter { it !== category }.forEach { it.parentNode?.removeChild(it) }
    category.setAndroidAttribute("key", ABOUT_RAMBLER_CATEGORY_KEY); category.setAndroidAttribute("title", ABOUT_RAMBLER_CATEGORY_TITLE)
    if (category.parentNode !== screen || !versionPref.isSameNode(category.previousElementSibling())) screen.insertAfter(category, versionPref)
    category.appendChild(ensureAboutPreference(aboutDocument, ABOUT_PATCH_VERSION_KEY, "Patch Version", GBOARD_PATCH_VERSION, GBOARD_PATCH_REPOSITORY_URL))
    category.appendChild(ensureAboutPreference(aboutDocument, ABOUT_AUTHOR_KEY, "Author", GBOARD_PATCH_AUTHOR, GBOARD_PATCH_AUTHOR_URL))
    val supportPref = ensureAboutPreference(aboutDocument, ABOUT_BUY_ME_A_COFFEE_KEY, "Buy Me a Coffee", "Support Rambler Bangla development", GBOARD_PATCH_SUPPORT_URL)
    if (includeAppUpdates) category.appendChild(ensureAboutSectionPreference(aboutDocument, targetPackage))
    else screen.elementsByKey(ABOUT_APP_UPDATES_KEY).forEach { it.parentNode?.removeChild(it) }
    category.appendChild(supportPref)
}

private fun ensureAboutSectionPreference(document: Document, targetPackage: String?): Element =
    ensureAboutPreference(document, ABOUT_APP_UPDATES_KEY, "App updates", "Check GitHub Releases for a newer version", null).apply {
        setAndroidAttribute("selectable", "true"); setAndroidAttribute("focusable", "true")
        val intent = ensureIntent()
        intent.setAndroidAttribute("action", ABOUT_APP_UPDATES_ACTION)
        if (!targetPackage.isNullOrBlank()) intent.setAndroidAttribute("targetPackage", targetPackage) else intent.removeAndroidAttribute("targetPackage")
        intent.setAndroidAttribute("targetClass", ABOUT_APP_UPDATES_TARGET_CLASS); intent.removeAndroidAttribute("data")
        val extra = intent.childElements("extra").firstOrNull { it.androidAttribute("name") == ABOUT_APP_UPDATES_SECTION_EXTRA }
            ?: document.createElement("extra").also(intent::appendChild)
        extra.setAndroidAttribute("name", ABOUT_APP_UPDATES_SECTION_EXTRA); extra.setAndroidAttribute("value", ABOUT_APP_UPDATES_SECTION_VALUE)
    }

private fun ensureAboutPreference(document: Document, key: String, title: String, summary: String, intentUrl: String? = null): Element {
    val matches = document.documentElement.elementsByKey(key)
    val pref = matches.firstOrNull { it.tagName == ABOUT_PREFERENCE_CLASS } ?: document.createElement(ABOUT_PREFERENCE_CLASS)
    matches.filter { it !== pref }.forEach { it.parentNode?.removeChild(it) }
    val interactive = if (intentUrl != null) "true" else "false"
    pref.setAndroidAttribute("persistent", "false"); pref.setAndroidAttribute("focusable", interactive)
    pref.setAndroidAttribute("maxLines", "100"); pref.setAndroidAttribute("title", title)
    pref.setAndroidAttribute("selectable", interactive); pref.setAndroidAttribute("key", key); pref.setAndroidAttribute("summary", summary)
    if (intentUrl != null) pref.ensureIntent().apply {
        setAndroidAttribute("action", "android.intent.action.VIEW"); setAndroidAttribute("data", intentUrl)
        removeAndroidAttribute("targetPackage"); removeAndroidAttribute("targetClass"); childElements("extra").toList().forEach(::removeChild)
    }
    return pref
}

private fun Element.elementsByKey(key: String) = getElementsByTagName("*").elements().filter { it.androidAttribute("key") == key }.toList()
private fun Element.setAndroidAttribute(localName: String, value: String) = setAttributeNS(ANDROID_NS, "android:$localName", value)

private fun Element.removeAndroidAttribute(localName: String) {
    removeAttributeNS(ANDROID_NS, localName); removeAttribute("android:$localName")
    (0 until attributes.length).mapNotNull { attributes.item(it) as? Attr }
        .filter { (it.namespaceURI == ANDROID_NS && it.localName == localName) || (it.namespaceURI == null && it.nodeName == "android:$localName") }
        .forEach(::removeAttributeNode)
}

private fun Element.previousElementSibling(): Element? {
    var sibling = previousSibling; while (sibling != null && sibling !is Element) sibling = sibling.previousSibling; return sibling as? Element
}

private fun Element.androidAttribute(localName: String): String {
    getAttributeNS(ANDROID_NS, localName).takeIf(String::isNotEmpty)?.let { return it }
    for (i in 0 until attributes.length) {
        val attr = attributes.item(i)
        if ((attr.namespaceURI == ANDROID_NS && attr.localName == localName) || (attr.namespaceURI == null && attr.nodeName == "android:$localName")) return attr.nodeValue.orEmpty()
    }
    return ""
}

private fun Element.ensureIntent() = childElements("intent").firstOrNull() ?: ownerDocument.createElement("intent").also(::appendChild)
