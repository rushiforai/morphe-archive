package dev.jason.gboardpatches.patches.gboard.features.about

import app.morphe.patcher.patch.ResourcePatchContext
import app.morphe.patcher.patch.resourcePatch
import dev.jason.gboardpatches.patches.gboard.shared.ANDROID_NS
import dev.jason.gboardpatches.patches.gboard.shared.childElements
import dev.jason.gboardpatches.patches.gboard.shared.elements
import dev.jason.gboardpatches.patches.gboard.shared.insertAfter
import dev.jason.gboardpatches.patches.shared.Constants.COMPATIBILITY_GBOARD
import dev.jason.gboardpatches.patches.shared.Constants.GBOARD_PATCH_AUTHOR
import dev.jason.gboardpatches.patches.shared.Constants.GBOARD_PATCH_AUTHOR_URL
import dev.jason.gboardpatches.patches.shared.Constants.GBOARD_PATCH_REPOSITORY_URL
import dev.jason.gboardpatches.patches.shared.Constants.GBOARD_PATCH_SUPPORT_URL
import dev.jason.gboardpatches.patches.shared.Constants.GBOARD_PATCH_VERSION
import org.w3c.dom.Attr
import org.w3c.dom.Document
import org.w3c.dom.Element

internal const val ABOUT_XML = "res/xml/setting_about.xml"
private val ABOUT_VERSION_TITLE_REFS = mapOf(
    "@string/APKTOOL_RENAMED_0x7f140b30" to "@string/APKTOOL_RENAMED_0x7f140b3a",
    "@string/string_0x7f140b30" to "@string/string_0x7f140b3a",
)
private const val ABOUT_PREFERENCE_CLASS =
    "com.google.android.libraries.inputmethod.settings.widget.ExtendedPreference"
internal const val ABOUT_APP_UPDATES_KEY = "gboard_about_app_updates"
internal const val ABOUT_BUY_ME_A_COFFEE_KEY = "gboard_about_buy_me_a_coffee"
internal const val ABOUT_RAMBLER_CATEGORY_KEY = "gboard_about_rambler_category"
internal const val ABOUT_RAMBLER_CATEGORY_TITLE = "Rambler Bangla"
private const val ABOUT_CATEGORY_CLASS = "androidx.preference.PreferenceCategory"
private const val ABOUT_AUTHOR_KEY = "gboard_about_author"
private const val ABOUT_PATCH_VERSION_KEY = "gboard_about_patch_version"
private const val ABOUT_APP_UPDATES_ACTION = "dev.abotmaker.ramblerenhancements.OPEN_SETTINGS"
internal const val ABOUT_APP_UPDATES_TARGET_CLASS =
    "dev.abotmaker.ramblerenhancements.RamblerEnhancementsActivity"
private const val ABOUT_APP_UPDATES_SECTION_EXTRA = "section"
private const val ABOUT_APP_UPDATES_SECTION_VALUE = "updates"

internal val gboardAboutPageResourcePatch = resourcePatch(
    description = "在關於頁加入 patch 資訊。"
) {
    compatibleWith(COMPATIBILITY_GBOARD)

    finalize {
        applyAboutPagePatch()
    }
}
context(context: ResourcePatchContext)
private fun applyAboutPagePatch() {
    val (targetPackage, hasRamblerSettingsActivity) =
        context.document("AndroidManifest.xml").use { manifestDocument ->
            val pkg = manifestDocument.documentElement
                .getAttribute("package")
                .takeIf { it.isNotBlank() }
            pkg to hasRamblerEnhancementsActivity(manifestDocument)
        }
    val aboutDocument = context.document(ABOUT_XML)
    try {
        applyGboardAboutPagePatch(
            aboutDocument = aboutDocument,
            targetPackage = targetPackage,
            includeAppUpdates = hasRamblerSettingsActivity,
        )
    } finally {
        aboutDocument.close()
    }
}

internal fun hasRamblerEnhancementsActivity(manifestDocument: Document): Boolean {
    val application = manifestDocument.documentElement.childElements("application").firstOrNull()
        ?: return false
    return application.childElements("activity").any { activity ->
        activity.androidAttribute("name") == ABOUT_APP_UPDATES_TARGET_CLASS
    }
}

internal fun applyGboardAboutPagePatch(
    aboutDocument: Document,
    targetPackage: String? = null,
    includeAppUpdates: Boolean = true,
) {
    val screen = aboutDocument.documentElement
    val childElements = screen.childElements()
    val versionCandidates = childElements.filter { child ->
        child.androidAttribute("key") in ABOUT_VERSION_TITLE_REFS
    }.toList()
    check(versionCandidates.size == 1) {
        val observed = childElements.joinToString { child ->
            "${child.tagName}[key=${child.androidAttribute("key")}," +
                "title=${child.androidAttribute("title")}]"
        }
        "Expected exactly one 18.5.4 version preference in $ABOUT_XML, " +
            "found ${versionCandidates.size}; observed=$observed"
    }
    val versionPreference = versionCandidates.single()
    check(
        versionPreference.tagName == ABOUT_PREFERENCE_CLASS &&
            versionPreference.androidAttribute("title") ==
            ABOUT_VERSION_TITLE_REFS.getValue(versionPreference.androidAttribute("key")) &&
            versionPreference.androidAttribute("persistent") == "false" &&
            versionPreference.androidAttribute("focusable") == "false" &&
            versionPreference.androidAttribute("selectable") == "false" &&
            versionPreference.androidAttribute("maxLines") == "100",
    ) {
        "Unexpected 18.5.4 version preference identity or metadata in $ABOUT_XML"
    }

    // Group the Rambler Bangla rows under one clear section header positioned directly after
    // the stock version row, so the About page reads: stock info, then build details, author,
    // updates and support in a stable order.
    val matchingCategories = screen.getElementsByTagName("*").elements().filter { element ->
        element.androidAttribute("key") == ABOUT_RAMBLER_CATEGORY_KEY
    }.toList()
    val category = matchingCategories.firstOrNull { it.tagName == ABOUT_CATEGORY_CLASS }
        ?: aboutDocument.createElement(ABOUT_CATEGORY_CLASS)
    matchingCategories.forEach { element ->
        if (element !== category) {
            element.parentNode?.removeChild(element)
        }
    }
    category.setAndroidAttribute("key", ABOUT_RAMBLER_CATEGORY_KEY)
    category.setAndroidAttribute("title", ABOUT_RAMBLER_CATEGORY_TITLE)
    if (category.parentNode !== screen ||
        !versionPreference.isSameNode(category.previousElementSibling())
    ) {
        screen.insertAfter(category, versionPreference)
    }

    val patchVersionPreference = ensureAboutPreference(
        document = aboutDocument,
        key = ABOUT_PATCH_VERSION_KEY,
        title = "Patch Version",
        summary = GBOARD_PATCH_VERSION,
        intentUrl = GBOARD_PATCH_REPOSITORY_URL,
    )
    category.appendChild(patchVersionPreference)

    val authorPreference = ensureAboutPreference(
        document = aboutDocument,
        key = ABOUT_AUTHOR_KEY,
        title = "Author",
        summary = GBOARD_PATCH_AUTHOR,
        intentUrl = GBOARD_PATCH_AUTHOR_URL,
    )
    category.appendChild(authorPreference)

    val supportPreference = ensureAboutPreference(
        document = aboutDocument,
        key = ABOUT_BUY_ME_A_COFFEE_KEY,
        title = "Buy Me a Coffee",
        summary = "Support Rambler Bangla development",
        intentUrl = GBOARD_PATCH_SUPPORT_URL,
    )

    if (includeAppUpdates) {
        val appUpdatesPreference = ensureAboutSectionPreference(
            document = aboutDocument,
            key = ABOUT_APP_UPDATES_KEY,
            title = "App updates",
            summary = "Check GitHub Releases for a newer version",
            action = ABOUT_APP_UPDATES_ACTION,
            targetPackage = targetPackage,
            targetClass = ABOUT_APP_UPDATES_TARGET_CLASS,
            extraName = ABOUT_APP_UPDATES_SECTION_EXTRA,
            extraValue = ABOUT_APP_UPDATES_SECTION_VALUE,
        )
        category.appendChild(appUpdatesPreference)
    } else {
        screen.getElementsByTagName("*").elements()
            .filter { element -> element.androidAttribute("key") == ABOUT_APP_UPDATES_KEY }
            .toList()
            .forEach { element -> element.parentNode?.removeChild(element) }
    }
    category.appendChild(supportPreference)
}

private fun ensureAboutSectionPreference(
    document: Document,
    key: String,
    title: String,
    summary: String,
    action: String,
    targetPackage: String?,
    targetClass: String,
    extraName: String,
    extraValue: String,
): Element {
    val preference = ensureAboutPreference(
        document = document,
        key = key,
        title = title,
        summary = summary,
        intentUrl = null,
    )
    preference.setAndroidAttribute("selectable", "true")
    preference.setAndroidAttribute("focusable", "true")
    val intent = preference.ensureIntent()
    intent.setAndroidAttribute("action", action)
    if (!targetPackage.isNullOrBlank()) {
        intent.setAndroidAttribute("targetPackage", targetPackage)
    } else {
        intent.removeAndroidAttribute("targetPackage")
    }
    intent.setAndroidAttribute("targetClass", targetClass)
    intent.removeAndroidAttribute("data")
    val existingExtra = intent.childElements("extra").firstOrNull {
        it.androidAttribute("name") == extraName
    }
    val extra = existingExtra ?: document.createElement("extra").also(intent::appendChild)
    extra.setAndroidAttribute("name", extraName)
    extra.setAndroidAttribute("value", extraValue)
    return preference
}

private fun ensureAboutPreference(
    document: Document,
    key: String,
    title: String,
    summary: String,
    intentUrl: String? = null
): Element {
    val screen = document.documentElement
    val matches = screen.getElementsByTagName("*").elements().filter { child ->
        child.androidAttribute("key") == key
    }.toList()
    val preference = matches.firstOrNull { it.tagName == ABOUT_PREFERENCE_CLASS }
        ?: document.createElement(ABOUT_PREFERENCE_CLASS)
    matches.forEach { duplicate ->
        if (duplicate !== preference) {
            duplicate.parentNode?.removeChild(duplicate)
        }
    }

    preference.setAndroidAttribute("persistent", "false")
    preference.setAndroidAttribute("focusable", if (intentUrl != null) "true" else "false")
    preference.setAndroidAttribute("maxLines", "100")
    preference.setAndroidAttribute("title", title)
    preference.setAndroidAttribute("selectable", if (intentUrl != null) "true" else "false")
    preference.setAndroidAttribute("key", key)
    preference.setAndroidAttribute("summary", summary)
    if (intentUrl != null) {
        val intent = preference.ensureIntent()
        intent.setAndroidAttribute("action", "android.intent.action.VIEW")
        intent.setAndroidAttribute("data", intentUrl)
        intent.removeAndroidAttribute("targetPackage")
        intent.removeAndroidAttribute("targetClass")
        intent.childElements("extra").toList().forEach { extra ->
            intent.removeChild(extra)
        }
    }
    return preference
}

private fun Element.setAndroidAttribute(localName: String, value: String) {
    setAttributeNS(ANDROID_NS, "android:$localName", value)
}

private fun Element.removeAndroidAttribute(localName: String) {
    removeAttributeNS(ANDROID_NS, localName)
    removeAttribute("android:$localName")
    val toRemove = mutableListOf<Attr>()
    for (index in 0 until attributes.length) {
        val attribute = attributes.item(index) as? Attr ?: continue
        if ((attribute.namespaceURI == ANDROID_NS && attribute.localName == localName) ||
            (attribute.namespaceURI == null && attribute.nodeName == "android:$localName")
        ) {
            toRemove += attribute
        }
    }
    toRemove.forEach(::removeAttributeNode)
}

private fun Element.previousElementSibling(): Element? {
    var sibling = previousSibling
    while (sibling != null) {
        if (sibling is Element) return sibling
        sibling = sibling.previousSibling
    }
    return null
}

private fun Element.androidAttribute(localName: String): String {
    getAttributeNS(ANDROID_NS, localName).takeIf(String::isNotEmpty)?.let { return it }
    for (index in 0 until attributes.length) {
        val attribute = attributes.item(index)
        if ((attribute.namespaceURI == ANDROID_NS && attribute.localName == localName) ||
            (attribute.namespaceURI == null && attribute.nodeName == "android:$localName")
        ) {
            return attribute.nodeValue.orEmpty()
        }
    }
    return ""
}

private fun Element.ensureIntent(): Element {
    val existingIntent = childElements("intent").firstOrNull()
    if (existingIntent != null) {
        return existingIntent
    }

    val intent = ownerDocument.createElement("intent")
    appendChild(intent)
    return intent
}
