/*
 * Copyright (C) 2026 lavinhoque33
 * Licensed under the GNU General Public License v3.0.
 * Written by lavinhoque33, 2026-12-04.
 */

package app.morphe.patches.shared.misc.settings

import app.morphe.patcher.patch.ResourcePatchContext
import app.morphe.util.ResourceGroup
import app.morphe.util.copyResources
import app.morphe.util.copyXmlNode
import org.w3c.dom.Element

internal const val SETTINGS_SECTIONS_NAME = "Settings sections"
internal const val SETTINGS_SECTIONS_DESCRIPTION =
    "Organizes RVX settings into sections, with dedicated screens and a search bar. Exclude to keep the classic layout."

internal const val SETTINGS_SCREEN_PREFIX = "revanced_preference_screen_"
internal const val PRIVACY_SCREEN = "revanced_settings_screen_privacy_links"
internal const val DOWNLOADS_SCREEN = "revanced_settings_screen_downloads"
internal const val KEY_ATTRIBUTE = "android:key"
internal const val TITLE_ATTRIBUTE = "android:title"

private const val CATEGORY_PACKAGE = "app.morphe.extension.shared.settings.preference"
private const val CHAPTER_TAG = "$CATEGORY_PACKAGE.RvxChapterPreferenceCategory"
private const val SECTION_TAG = "$CATEGORY_PACKAGE.RvxSectionPreferenceCategory"

internal fun ResourcePatchContext.copySettingsSectionsResources() {
    copyResources(
        "shared/settings/sections",
        ResourceGroup("layout", "revanced_settings_section_heading.xml"),
        ResourceGroup("drawable", "revanced_settings_section_info.xml", "revanced_settings_section_language.xml"),
    )
    copyXmlNode("shared/settings/sections", "values/strings.xml", "resources")
}

internal fun Element.preferenceChildren(): Sequence<Element> = sequence {
    for (index in 0 until childNodes.length) {
        val child = childNodes.item(index) as? Element ?: continue
        yield(child)
    }
}

internal fun Element.preferenceChild(key: String): Element? =
    preferenceChildren().firstOrNull { it.getAttribute(KEY_ATTRIBUTE) == key }

internal fun Element.movePreferencesTo(target: Element, vararg keys: String, prepend: Boolean = false) {
    val before = if (prepend) target.firstChild else null
    preferenceChildren().filter { it.getAttribute(KEY_ATTRIBUTE) in keys }.toList().forEach {
        target.insertBefore(it, before)
    }
}

/** Works on the assembled tree so settings from omitted or version-gated patches are never synthesized. */
internal class SettingsSections(private val root: Element) {
    fun screen(key: String, title: String): Element = root.preferenceChild(key)
        ?: root.ownerDocument.createElement("PreferenceScreen").apply {
            setAttribute(KEY_ATTRIBUTE, key)
            setAttribute(TITLE_ATTRIBUTE, "@string/$title")
            root.appendChild(this)
        }

    fun promote(parent: Element?, key: String): Element? =
        parent?.preferenceChild(key)?.also { root.appendChild(it) }

    fun group(section: String, vararg screenKeys: String) {
        val screens = screenKeys.mapNotNull(root::preferenceChild).filter(::hasRows)
        if (screens.isEmpty()) return

        root.ownerDocument.createElement(SECTION_TAG).apply {
            setAttribute(TITLE_ATTRIBUTE, "@string/revanced_settings_section_$section")
            setAttribute("android:layout", "@layout/revanced_settings_section_heading")
            setAttribute("android:selectable", "false")
            setAttribute("android:persistent", "false")
            root.appendChild(this)
            screens.forEach { appendChild(it) }
        }
    }

    fun finish() {
        finish(root)
        // New or third-party screens without an assigned section remain visible, after the ordered sections.
        root.preferenceChildren().filter { it.tagName != SECTION_TAG }.toList().forEach { root.appendChild(it) }
    }

    private fun finish(group: Element) {
        if (!group.hasChildNodes()) return

        // Snapshot the children: removing and renaming elements changes the live DOM collection.
        group.preferenceChildren().toList().forEach { child ->
            when {
                child.tagName == "PreferenceScreen" && !hasRows(child) -> group.removeChild(child)
                child.tagName == "PreferenceCategory" && child.hasAttribute(TITLE_ATTRIBUTE) -> {
                    val chapter = child.ownerDocument.renameNode(child, null, CHAPTER_TAG) as Element
                    finish(chapter)
                }
                else -> finish(child)
            }
        }
    }

    private fun hasRows(group: Element): Boolean =
        group.hasAttribute("android:fragment") || group.preferenceChildren().any { child ->
            when (child.tagName) {
                "PreferenceScreen", "PreferenceCategory", CHAPTER_TAG -> hasRows(child)
                "extra" -> false
                // An intent is actionable, and custom classes can populate children at runtime.
                else -> true
            }
        }
}
