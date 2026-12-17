/*
 * Copyright (C) 2026 lavinhoque33
 * Licensed under the GNU General Public License v3.0.
 * Modified by lavin33, 2026-12-04
 * Written by lavinhoque33, 2026-12-04.
 * Modified by lavinhoque33, 2026-12-05.
 */

package app.morphe.patches.shared.misc.settings

import app.morphe.patcher.patch.ResourcePatchContext
import app.morphe.util.ResourceGroup
import app.morphe.util.copyResources
import app.morphe.util.copyXmlNode
import org.w3c.dom.Element

internal const val SETTINGS_SECTIONS_NAME = "Settings sections"
internal const val SETTINGS_SECTIONS_DESCRIPTION =
    "Organizes RVX settings into sections with dedicated screens. Exclude to keep the classic layout."

internal const val SETTINGS_SCREEN_PREFIX = "revanced_preference_screen_"
internal const val PRIVACY_SCREEN = "revanced_settings_screen_privacy_links"
internal const val DOWNLOADS_SCREEN = "revanced_settings_screen_downloads"
internal const val KEY_ATTRIBUTE = "android:key"
internal const val TITLE_ATTRIBUTE = "android:title"
internal const val SUMMARY_ATTRIBUTE = "android:summary"

private const val CATEGORY_PACKAGE = "app.morphe.extension.shared.settings.preference"
private const val CHAPTER_TAG = "$CATEGORY_PACKAGE.RvxChapterPreferenceCategory"
private const val SECTION_TAG = "$CATEGORY_PACKAGE.RvxSectionPreferenceCategory"

/** The flat title above the experimental flags of a screen. */
private const val EXPERIMENTAL_FLAGS_TITLE = "@string/revanced_preference_category_experimental_flag"

internal fun ResourcePatchContext.copySettingsSectionsResources() {
    copyResources(
        "shared/settings/sections",
        ResourceGroup("layout", "revanced_settings_section_heading.xml"),
    )
    copyXmlNode("shared/settings/sections", "values/strings.xml", "resources")
}

internal fun ResourcePatchContext.copySettingsSearchShortcutResources(includeLanguage: Boolean) {
    val icons = if (includeLanguage) {
        arrayOf("revanced_settings_section_info.xml", "revanced_settings_section_language.xml")
    } else {
        arrayOf("revanced_settings_section_info.xml")
    }
    copyResources("shared/settings/sections", ResourceGroup("drawable", *icons))
}

internal fun Element.preferenceChildren(): Sequence<Element> = sequence {
    for (index in 0 until childNodes.length) {
        val child = childNodes.item(index) as? Element ?: continue
        yield(child)
    }
}

internal fun Element.preferenceChild(key: String): Element? =
    preferenceChildren().firstOrNull { it.getAttribute(KEY_ATTRIBUTE) == key }

/**
 * Moves the preferences with these keys to the end of [target], or to its start with [prepend].
 *
 * The `PreferenceCategory` rows of the RVX screens are flat titles: the rows that follow a title, up to the next
 * title, are its rows. So a moved row goes before the "Experimental flags" title of [target], not under it, unless
 * the row is an experimental flag itself. A flag keeps its "Experimental flags" title: it goes under the title of
 * [target], which gets one when it has none.
 */
internal fun Element.movePreferencesTo(target: Element, vararg keys: String, prepend: Boolean = false) {
    val rows = preferenceChildren().filter { it.getAttribute(KEY_ATTRIBUTE) in keys }.toList()
    // Read the titles before any row moves: a row's title is found among its former siblings.
    val flagsTitles = rows.associateWith { it.experimentalFlagsTitleAbove() }
    val (flags, plain) = rows.partition { flagsTitles.getValue(it) != null }

    val before = if (prepend) target.firstChild else target.experimentalFlagsTitle()
    plain.forEach { target.insertBefore(it, before) }
    flags.forEach { target.appendExperimentalFlag(it, flagsTitles.getValue(it)!!) }
}

private fun Element.isTitleRow(): Boolean =
    (tagName == "PreferenceCategory" || tagName == CHAPTER_TAG) &&
        hasAttribute(TITLE_ATTRIBUTE) && preferenceChildren().none()

private fun Element.experimentalFlagsTitle(): Element? =
    preferenceChildren().firstOrNull { it.isTitleRow() && it.getAttribute(TITLE_ATTRIBUTE) == EXPERIMENTAL_FLAGS_TITLE }

private fun Element.experimentalFlagsTitleAbove(): Element? =
    generateSequence(previousSibling) { it.previousSibling }
        .filterIsInstance<Element>()
        .firstOrNull { it.isTitleRow() }
        ?.takeIf { it.getAttribute(TITLE_ATTRIBUTE) == EXPERIMENTAL_FLAGS_TITLE }

private fun Element.nextTitleRow(): Element? =
    generateSequence(nextSibling) { it.nextSibling }.filterIsInstance<Element>().firstOrNull { it.isTitleRow() }

private fun Element.appendExperimentalFlag(flag: Element, sourceTitle: Element) {
    val title = experimentalFlagsTitle() ?: (sourceTitle.cloneNode(false) as Element).also { appendChild(it) }
    insertBefore(flag, title.nextTitleRow())
}

/** A title with no row after it, before the next title or the end of its screen, only shows the title. */
private fun Element.removeTitlesWithoutRows() {
    var lastTitle: Element? = null
    for (child in preferenceChildren().toList()) {
        if (child.tagName == "extra") continue

        if (child.isTitleRow()) {
            lastTitle?.let(::removeChild)
            lastTitle = child
        } else {
            lastTitle = null
        }
    }
    lastTitle?.let(::removeChild)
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
            screens.forEach { screen ->
                // The rows of the root screen are plain titles, whatever summary the screen has as a classic row.
                screen.removeAttribute(SUMMARY_ATTRIBUTE)
                appendChild(screen)
            }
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

        group.removeTitlesWithoutRows()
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
