/*
 * Copyright (C) 2026 lavinhoque33
 *
 * This file is part of the revanced-patches project:
 * https://github.com/anddea/revanced-patches
 *
 * Licensed under the GNU General Public License v3.0.
 * Modified by lavinhoque33, 2026-11-30.
 * Written by lavinhoque33, 2026-10-30
 *
 * ------------------------------------------------------------------------
 * GPLv3 Section 7 – Additional Terms & Attribution Requirements
 * ------------------------------------------------------------------------
 *
 * This file contains substantial original work by the author(s) listed above.
 *
 * In accordance with Section 7 of the GNU General Public License v3.0,
 * the following additional terms apply to this file:
 *
 * 1. Source Credit Preservation (Section 7(b)): This specific copyright notice
 *    and the list of original authors above must be preserved in any copy
 *    or derivative work. You may add your own copyright notice below it,
 *    but you may not remove the original one.
 *
 * 2. Origin & Modification Marking (Section 7(c)): Modified versions must be
 *    clearly marked as such (e.g., by adding a "Modified by" line or a new
 *    copyright notice) and must not be misrepresented as the original work.
 *
 * 3. Version Control Attribution (Section 7(b)): Any ports or substantial
 *    modifications must retain historical authorship credit in version control
 *    systems (e.g., Git), listing original author(s) appropriately and
 *    modifiers as committers or co-authors.
 *
 * 4. User Interface Attribution (Section 7(b)): Any works containing or
 *    derived from this material must maintain a visible credit or
 *    acknowledgment to the original author(s) within the application's
 *    user interface (e.g., in an "About" or "Credits" section).
 */

package app.morphe.patches.youtube.layout.visual

import app.morphe.patcher.patch.ResourcePatchContext
import app.morphe.patches.youtube.player.icons.originalAppPlayerIconName
import app.morphe.util.*
import app.morphe.util.Utils.printInfo
import app.morphe.util.Utils.printWarn
import org.w3c.dom.Element

private const val RVX_PREFERENCES = "res/xml/revanced_prefs.xml"

/** The suffix of the YouTube style icons, such as general_key_icon_youtube. */
private const val YOUTUBE_STYLE_SUFFIX = "_youtube"

private fun Element.preferenceKey() = getAttribute("android:key").removePrefix("@string/")

/** About is informational UI, not a collection of leaf settings. Its rows retain their own icons. */
private fun Element.isIconRow() =
    tagName.endsWith("PreferenceScreen") || preferenceKey().startsWith("revanced_about_")

/**
 * Adds the icons of the YouTube style, and the rows that go with them. The app shows them when the style is selected.
 * Apply after all feature patches have populated the preference tree.
 *
 * @param runtimeIconKeys Rows that the app creates, which have an icon if every setting has one.
 */
internal fun ResourcePatchContext.addYouTubeScreenIcons(
    resourceMap: Map<String, String>,
    runtimeIconKeys: Set<String>,
) {
    val iconKeys = linkedSetOf<String>()
    document(RVX_PREFERENCES).use { document ->
        document.doRecursively { node ->
            if (node is Element && node.isIconRow() && node.preferenceKey().isNotEmpty()) {
                iconKeys.add(node.preferenceKey())
            }
        }
    }

    // Native main Settings entries retain their existing icons, including the legacy-menu runtime fix.
    iconKeys.addAll(youtubeStockIcons.keys.filter { it.endsWith("_key") })
    iconKeys.addAll(runtimeIconKeys)
    copyPreferenceIconsWithStockGlyphs(
        "youtube/visual/icons",
        resourceMap,
        youtubeStockIcons,
        iconKeys,
        YOUTUBE_STYLE_SUFFIX,
    ) {
        originalAppPlayerIconName(it)
    }

    installScreenRowLayouts()
    copyRvxSettingsMagicWand()
}

private fun ResourcePatchContext.installScreenRowLayouts() {
    val iconLayout = get("res/layout/revanced_preference_stock_icon.xml")
    val materialLayout = get("res/layout/preference_material.xml")
    if (!iconLayout.exists() || !materialLayout.exists()) {
        printWarn("YouTube icon style: the stock settings row was not found; keeping the current spacing.")
        return
    }

    iconLayout.copyTo(get("res/layout/revanced_preference_reserved_icon.xml"), overwrite = true)
    document("res/layout/revanced_preference_reserved_icon.xml").use { document ->
        document.doRecursively { node ->
            if (node is Element && node.getAttribute("android:id") == "@android:id/icon_frame") {
                // Framework Preference hides icon_frame for iconless rows. Keep this empty frame visible instead.
                node.removeAttribute("android:id")
            }
        }
    }

    materialLayout.copyTo(get("res/layout/revanced_preference_no_icon.xml"), overwrite = true)
    document("res/layout/revanced_preference_no_icon.xml").use { document ->
        document.getElementsByTagName("include").asSequence().filterIsInstance<Element>()
            .filter { it.getAttribute("layout") == "@layout/image_frame" }.toList().forEach {
                it.parentNode.removeChild(it)
            }
    }
}

/** The YouTube style has the app's magic wand for the RVX entry, where the app has one. */
private fun ResourcePatchContext.copyRvxSettingsMagicWand() {
    val entryIcon = "res/drawable/revanced_settings_key_icon$YOUTUBE_STYLE_SUFFIX.xml"
    val hasMagicWand = copyStockPreferenceIcon("magic_wand", entryIcon) { originalAppPlayerIconName(it) }

    // The glyph already has its final stock geometry, unlike the Cairo icons of the other styles.
    if (hasMagicWand) {
        get(entryIcon).copyTo(
            get("res/drawable/revanced_settings_cairo_key_icon$YOUTUBE_STYLE_SUFFIX.xml"),
            overwrite = true,
        )
    }

    printInfo("YouTube RVX entry icon: ${if (hasMagicWand) "magic wand" else "selected RVX fallback"}.")
}
