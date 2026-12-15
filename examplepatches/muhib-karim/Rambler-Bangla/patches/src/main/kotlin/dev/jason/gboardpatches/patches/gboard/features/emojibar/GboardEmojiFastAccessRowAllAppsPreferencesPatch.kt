package dev.jason.gboardpatches.patches.gboard.features.emojibar

import app.morphe.patcher.patch.ResourcePatchContext
import app.morphe.patcher.patch.resourcePatch
import dev.jason.gboardpatches.patches.gboard.shared.ANDROID_NS
import dev.jason.gboardpatches.patches.gboard.shared.insertAfter
import dev.jason.gboardpatches.patches.shared.Constants.COMPATIBILITY_GBOARD
import org.w3c.dom.Document
import org.w3c.dom.Element
import org.w3c.dom.NodeList

internal const val EMOJI_SETTINGS_XML = "res/xml/setting_expression.xml"
internal const val ALL_APPS_PREFERENCE_KEY = "rambler_emoji_row_all_apps"
private const val SWITCH_PREFERENCE_TAG = "SwitchPreferenceCompat"
private const val FAST_ACCESS_FLAG_EXTRA_VALUE = "enable_fast_access_bar=true"
private const val ALL_APPS_TITLE = "Show in all apps"
private const val ALL_APPS_SUMMARY =
    "Show the emoji row in every app, not only Gboard's built-in app list. " +
        "Takes effect the next time the keyboard opens."

internal val gboardEmojiFastAccessRowAllAppsPreferencesPatch = resourcePatch(
    description = "在表情設定頁加入「所有 App 都顯示表情列」開關。",
) {
    compatibleWith(COMPATIBILITY_GBOARD)

    finalize {
        applyAllAppsPreferencePatch()
    }
}

context(context: ResourcePatchContext)
private fun applyAllAppsPreferencePatch() {
    val settingsDocument = context.document(EMOJI_SETTINGS_XML)
    try {
        applyAllAppsPreference(settingsDocument)
    } finally {
        settingsDocument.close()
    }
}

internal fun applyAllAppsPreference(settingsDocument: Document) {
    val screen = settingsDocument.documentElement
    val stockToggle = findStockFastAccessToggle(screen)
    val stockKey = stockToggle.androidAttribute("key")
    check(stockKey.isNotBlank()) {
        "Fast-access row toggle in $EMOJI_SETTINGS_XML is missing android:key"
    }
    val preferenceParent = stockToggle.parentNode as? Element
        ?: error("Fast-access row toggle in $EMOJI_SETTINGS_XML has no parent element")
    val matchingNodes = screen.allElements().filter { preference ->
        preference.androidAttribute("key") == ALL_APPS_PREFERENCE_KEY
    }.toList()

    val switchPreference = matchingNodes.firstOrNull { it.tagName == SWITCH_PREFERENCE_TAG }
        ?: settingsDocument.createElement(SWITCH_PREFERENCE_TAG)

    matchingNodes.forEach { node ->
        if (node !== switchPreference) {
            node.parentNode?.removeChild(node)
        }
    }

    if (switchPreference.parentNode !== preferenceParent ||
        switchPreference.previousElementSibling() !== stockToggle
    ) {
        preferenceParent.insertAfter(switchPreference, stockToggle)
    }

    configureAllAppsSwitch(switchPreference, stockKey)
}

private fun configureAllAppsSwitch(switchPreference: Element, dependencyKey: String) {
    switchPreference.setAndroidAttribute("persistent", "true")
    switchPreference.setAndroidAttribute("key", ALL_APPS_PREFERENCE_KEY)
    switchPreference.setAndroidAttribute("title", ALL_APPS_TITLE)
    switchPreference.setAndroidAttribute("summary", ALL_APPS_SUMMARY)
    switchPreference.setAndroidAttribute("defaultValue", "false")
    switchPreference.setAndroidAttribute("dependency", dependencyKey)
}

private fun findStockFastAccessToggle(screen: Element): Element {
    val flagExtras = screen.getElementsByTagName("extra").elements().filter { extra ->
        extra.androidAttribute("value") == FAST_ACCESS_FLAG_EXTRA_VALUE
    }.toList()
    check(flagExtras.size == 1) {
        "Expected exactly one $FAST_ACCESS_FLAG_EXTRA_VALUE marker in $EMOJI_SETTINGS_XML, " +
            "found ${flagExtras.size}"
    }
    val toggle = flagExtras.single().parentNode as? Element
        ?: error("Fast-access row flag marker in $EMOJI_SETTINGS_XML has no parent element")
    check(toggle.tagName == SWITCH_PREFERENCE_TAG) {
        "Unexpected fast-access row toggle tag ${toggle.tagName} in $EMOJI_SETTINGS_XML"
    }
    return toggle
}

private fun Element.allElements(): Sequence<Element> = getElementsByTagName("*").elements()

private fun NodeList.elements(): Sequence<Element> =
    (0 until length).asSequence().mapNotNull { item(it) as? Element }

private fun Element.setAndroidAttribute(localName: String, value: String) {
    setAttributeNS(ANDROID_NS, "android:$localName", value)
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
