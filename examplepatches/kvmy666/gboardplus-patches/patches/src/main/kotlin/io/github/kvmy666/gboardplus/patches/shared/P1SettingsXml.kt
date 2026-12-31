package io.github.kvmy666.gboardplus.patches.shared

import org.w3c.dom.Document
import org.w3c.dom.Element

/**
 * The Activity a full install declares in the manifest.
 *
 * Mount mode (and Morphe root installs) keep the original parsed manifest, so this component does
 * not exist there. The settings entry therefore targets [GBP_SETTINGS_HOST_ACTIVITY_CLASS], an
 * Activity the original manifest already declares; [GBP_SETTINGS_ACTIVITY_CLASS] stays for full
 * installs, where the manifest addition is visible.
 */
const val GBP_SETTINGS_ACTIVITY_CLASS =
    "io.github.kvmy666.gboardplus.extension.settings.GbpSettingsActivity"

/** The original-manifest, mount-safe settings Activity the entry opens. */
const val GBP_SETTINGS_HOST_ACTIVITY_CLASS =
    "com.google.android.apps.inputmethod.latin.preference.SettingsActivity"

/** The explicit action the host Activity checks before adding the Gboard+ overlay. */
const val GBP_SETTINGS_ACTION = "io.github.kvmy666.gboardplus.action.OPEN_SETTINGS"

/**
 * The Gboard+ settings entry mark, shipped by the icon patch.
 *
 * This is a monochrome 24dp vector (`gbp_ic_entry.xml`) rather than the launcher PNG, so the host
 * tints it like Gboard's own header icons. The launcher still carries the PNG.
 */
const val GBP_SETTINGS_ICON = "@drawable/gbp_ic_entry"

/** A platform DayNight theme, so the Activity follows the system light/dark setting. */
const val GBP_SETTINGS_ACTIVITY_THEME = "@android:style/Theme.DeviceDefault.DayNight"

/** The stable key the entry is found by, which also makes the patch idempotent. */
const val GBP_SETTINGS_KEY = "gboardplus_settings"

/** Gboard's package: the manifest package and the explicit intent target package. */
const val GBP_SETTINGS_TARGET_PACKAGE = "com.google.android.inputmethod.latin"

/** The visible title of the settings entry. */
const val GBP_SETTINGS_TITLE = "Gboard+"

private const val ANDROID_NS = "http://schemas.android.com/apk/res/android"
private const val APPLICATION_TAG = "application"
private const val ACTIVITY_TAG = "activity"
private const val INTENT_TAG = "intent"
private const val HEADER_PREFERENCE_TAG =
    "com.google.android.libraries.inputmethod.settings.widget.HeaderPreference"

/** The [addHeaderPreference] mode for `res/xml/settings.xml`, which groups entries in categories. */
const val SETTINGS_MODE_CATEGORY = "settings"

/** The [addHeaderPreference] mode for `res/xml/settings_legacy.xml`, which is a flat list. */
const val SETTINGS_MODE_LEGACY = "settings_legacy"

/**
 * Adds the settings Activity as a child of `<application>`.
 *
 * Returns false without touching the manifest when an Activity with this name already exists.
 * Throws when the manifest has no `<application>` or belongs to a different package, so a wrong
 * target fails the patch closed instead of writing into another app's manifest.
 */
fun addActivity(document: Document, activityClass: String, packageName: String): Boolean {
    val manifest = document.documentElement
    val declaredPackage = manifest.getAttribute("package")
    require(declaredPackage.isBlank() || declaredPackage == packageName) {
        "AndroidManifest package '$declaredPackage' does not match '$packageName'"
    }

    val application = manifest.childElements(APPLICATION_TAG).firstOrNull()
        ?: throw IllegalStateException("AndroidManifest.xml has no <application> element")

    if (application.childElements(ACTIVITY_TAG).any {
            it.androidAttribute("name") == activityClass
        }
    ) {
        return false
    }

    application.appendChild(
        document.createElement(ACTIVITY_TAG).apply {
            setAndroidAttribute("name", activityClass)
            setAndroidAttribute("exported", "false")
            setAndroidAttribute("theme", GBP_SETTINGS_ACTIVITY_THEME)
        }
    )
    return true
}

/**
 * Inserts the Gboard+ HeaderPreference as the FIRST element child of a decoded settings document.
 *
 * The entry goes at the very top above every stock section, so it goes before the
 * root's first element child in both the category layout ([SETTINGS_MODE_CATEGORY]) and the flat
 * legacy layout ([SETTINGS_MODE_LEGACY]); only an empty root falls back to `appendChild`.
 *
 * The entry carries the Gboard+ settings icon and an explicit intent to
 * [GBP_SETTINGS_HOST_ACTIVITY_CLASS] with [GBP_SETTINGS_ACTION], the original-manifest host that
 * also exists in mount mode.
 *
 * Returns false without touching the document when an element already carries [GBP_SETTINGS_KEY].
 */
fun addHeaderPreference(document: Document, mode: String): Boolean {
    require(mode == SETTINGS_MODE_CATEGORY || mode == SETTINGS_MODE_LEGACY) {
        "Unknown settings mode '$mode'"
    }

    val root = document.documentElement
    if (findByKey(root) != null) return false

    val header = document.createElement(HEADER_PREFERENCE_TAG).apply {
        setAndroidAttribute("persistent", "false")
        setAndroidAttribute("title", GBP_SETTINGS_TITLE)
        setAndroidAttribute("key", GBP_SETTINGS_KEY)
        setAndroidAttribute("selectable", "true")
        setAndroidAttribute("icon", GBP_SETTINGS_ICON)
        appendChild(
            document.createElement(INTENT_TAG).apply {
                setAndroidAttribute("action", GBP_SETTINGS_ACTION)
                setAndroidAttribute("targetPackage", GBP_SETTINGS_TARGET_PACKAGE)
                setAndroidAttribute("targetClass", GBP_SETTINGS_HOST_ACTIVITY_CLASS)
            }
        )
    }

    val first = root.childElements().firstOrNull()
    if (first != null) {
        root.insertBefore(header, first)
    } else {
        root.appendChild(header)
    }
    return true
}

private fun findByKey(element: Element): Element? {
    if (element.androidAttribute("key") == GBP_SETTINGS_KEY) return element
    for (child in element.childElements()) {
        val found = findByKey(child)
        if (found != null) return found
    }
    return null
}

private fun Element.childElements(tagName: String? = null): List<Element> {
    val elements = mutableListOf<Element>()
    val nodes = childNodes
    for (index in 0 until nodes.length) {
        val element = nodes.item(index) as? Element ?: continue
        if (tagName == null || element.tagName == tagName) elements += element
    }
    return elements
}

private fun Element.androidAttribute(localName: String): String? {
    val namespaced = getAttributeNS(ANDROID_NS, localName)
    if (namespaced.isNotBlank()) return namespaced
    return getAttribute("android:$localName").takeIf { it.isNotBlank() }
}

private fun Element.setAndroidAttribute(localName: String, value: String) {
    setAttributeNS(ANDROID_NS, "android:$localName", value)
}
