package dev.jason.gboardpatches.patches.gboard.features.emojibar

import app.morphe.patcher.patch.resourcePatch
import dev.jason.gboardpatches.patches.gboard.shared.*
import dev.jason.gboardpatches.patches.shared.Constants.COMPATIBILITY_GBOARD
import org.w3c.dom.*

internal const val EMOJI_SETTINGS_XML = "res/xml/setting_expression.xml"
internal const val ALL_APPS_PREFERENCE_KEY = "rambler_emoji_row_all_apps"
private const val SWITCH_PREFERENCE_TAG = "SwitchPreferenceCompat"
private const val FAST_ACCESS_FLAG_EXTRA_VALUE = "enable_fast_access_bar=true"
private const val ALL_APPS_TITLE = "Show in all apps"
private const val ALL_APPS_SUMMARY = "Show the emoji row in every app, not only Gboard's built-in app list. Takes effect the next time the keyboard opens."

internal val gboardEmojiFastAccessRowAllAppsPreferencesPatch = resourcePatch(description = "在表情設定頁加入「所有 App 都顯示表情列」開關。") {
    compatibleWith(COMPATIBILITY_GBOARD); finalize { document(EMOJI_SETTINGS_XML).use(::applyAllAppsPreference) }
}

internal fun applyAllAppsPreference(settingsDocument: Document) {
    val screen = settingsDocument.documentElement
    val flagExtras = screen.getElementsByTagName("extra").elements().filter { it.androidAttribute("value") == FAST_ACCESS_FLAG_EXTRA_VALUE }.toList()
    check(flagExtras.size == 1) { "Expected exactly one $FAST_ACCESS_FLAG_EXTRA_VALUE marker in $EMOJI_SETTINGS_XML, found ${flagExtras.size}" }
    val stockToggle = flagExtras.single().parentNode as? Element ?: error("Fast-access row flag marker in $EMOJI_SETTINGS_XML has no parent element")
    check(stockToggle.tagName == SWITCH_PREFERENCE_TAG) { "Unexpected fast-access row toggle tag ${stockToggle.tagName} in $EMOJI_SETTINGS_XML" }
    val stockKey = stockToggle.androidAttribute("key")
    check(stockKey.isNotBlank()) { "Fast-access row toggle in $EMOJI_SETTINGS_XML is missing android:key" }
    val parent = stockToggle.parentNode as? Element ?: error("Fast-access row toggle in $EMOJI_SETTINGS_XML has no parent element")
    val matching = screen.getElementsByTagName("*").elements().filter { it.androidAttribute("key") == ALL_APPS_PREFERENCE_KEY }.toList()
    val pref = matching.firstOrNull { it.tagName == SWITCH_PREFERENCE_TAG } ?: settingsDocument.createElement(SWITCH_PREFERENCE_TAG)
    matching.filter { it !== pref }.forEach { it.parentNode?.removeChild(it) }
    if (pref.parentNode !== parent || pref.previousElementSibling() !== stockToggle) parent.insertAfter(pref, stockToggle)
    pref.setAttributeNS(ANDROID_NS, "android:persistent", "true"); pref.setAttributeNS(ANDROID_NS, "android:key", ALL_APPS_PREFERENCE_KEY)
    pref.setAttributeNS(ANDROID_NS, "android:title", ALL_APPS_TITLE); pref.setAttributeNS(ANDROID_NS, "android:summary", ALL_APPS_SUMMARY)
    pref.setAttributeNS(ANDROID_NS, "android:defaultValue", "false"); pref.setAttributeNS(ANDROID_NS, "android:dependency", stockKey)
}

private fun Element.previousElementSibling(): Element? {
    var s = previousSibling; while (s != null && s !is Element) s = s.previousSibling; return s as? Element
}

private fun Element.androidAttribute(localName: String): String {
    getAttributeNS(ANDROID_NS, localName).takeIf(String::isNotEmpty)?.let { return it }
    for (i in 0 until attributes.length) {
        val attr = attributes.item(i)
        if ((attr.namespaceURI == ANDROID_NS && attr.localName == localName) || (attr.namespaceURI == null && attr.nodeName == "android:$localName")) return attr.nodeValue.orEmpty()
    }
    return ""
}
