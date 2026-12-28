/*
 * Copyright (C) 2026 lavinhoque33
 * Licensed under the GNU General Public License v3.0.
 * Modified by lavin33, 2026-12-04.
 * Written by lavinhoque33, 2026-12-04.
 * Modified by lavinhoque33, 2026-12-05.
 */

package app.morphe.patches.shared.misc.settings

import app.morphe.patches.music.utils.settings.MUSIC_APPEARANCE
import app.morphe.patches.music.utils.settings.MUSIC_BACKUP
import app.morphe.patches.music.utils.settings.MUSIC_CAPTIONS
import app.morphe.patches.music.utils.settings.MUSIC_DOWNLOADS_CATEGORY
import app.morphe.patches.music.utils.settings.arrangeMusicSettings
import app.morphe.patches.youtube.utils.settings.addRvxEntryHeading
import app.morphe.patches.youtube.utils.settings.arrangeYouTubeSettings
import app.morphe.patches.youtube.utils.settings.pruneLiquidGlassSettings
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertSame
import org.junit.Assert.assertTrue
import org.junit.Test
import org.w3c.dom.Element
import javax.xml.parsers.DocumentBuilderFactory

class RvxSettingsSectionsTest {
    @Test
    fun youtubePromotesRealScreensAndPreservesControls() {
        val root = xml(
            """
            ${screen("general", """
                <PreferenceScreen android:key="morphe_preference_screen_theme_settings">
                    <Preference android:key="morphe_settings_name" />
                    <Preference android:key="morphe_dark_theme" />
                </PreferenceScreen>
                ${screen("navigation_bar", leaf("hide_navigation"))}
                ${screen("hook_buttons", leaf("revanced_open_offline_library") + leaf("other_hook"))}
                ${leaf("revanced_disable_auto_captions")}
            """)}
            ${screen("ads")}
            ${screen("feed")}
            ${screen("shorts")}
            ${screen("player", """
                ${screen("comments", """
                    <SwitchPreference android:key="hide_comments" android:dependency="comments_enabled" />
                    ${leaf("comments_enabled")}
                """)}
                <PreferenceScreen android:key="morphe_captions_screen">
                    <Preference android:key="bilingual" />
                </PreferenceScreen>
                ${leaf("other_player_setting")}
            """)}
            ${screen("video", """
                <PreferenceCategory android:title="Video quality" />
                ${leaf("default_quality")}
            """)}
            ${screen("swipe_controls")}
            ${screen("sb")}
            ${screen("alt_thumbnails")}
            ${screen("ryd")}
            ${screen("return_youtube_username")}
            ${screen("gemini")}
            ${screen("vot")}
            ${screen("misc", """
                ${screen("import_export", leaf("export"))}
                ${leaf("revanced_language")}
                ${leaf("revanced_open_links_externally")}
                ${leaf("misc_control")}
            """)}
            ${screen("about")}
            ${screen("addon")}
            """.trimIndent(),
        )
        val before = indexedRows(root)

        arrangeYouTubeSettings(root)

        val groups = root.preferenceChildren().toList()
        assertEquals(listOf("content", "playback", "integrations", "app", "miscellaneous"), sectionNames(root))
        assertEquals(
            listOf("ads", "feed", "shorts", "comments").map(::screenKey) + DOWNLOADS_SCREEN,
            directKeys(groups.first()),
        )
        assertEquals(listOf("sb", "alt_thumbnails", "ryd", "return_youtube_username", "gemini", "vot")
            .map(::screenKey), directKeys(groups[2]))
        assertEquals(screenKey("addon"), groups.last().getAttribute(KEY_ATTRIBUTE))
        assertParent(root, "hide_comments", screenKey("comments"))
        assertParent(root, "revanced_disable_auto_captions", "morphe_captions_screen")
        assertParent(root, "revanced_open_offline_library", DOWNLOADS_SCREEN)
        assertParent(root, "other_hook", screenKey("hook_buttons"))
        assertParent(root, "morphe_settings_name", screenKey("import_export"))
        assertParent(root, "revanced_language", screenKey("import_export"))
        assertParent(root, screenKey("about"), screenKey("import_export"))
        assertParent(root, "revanced_open_links_externally", PRIVACY_SCREEN)
        assertEquals("comments_enabled", indexedRows(root).getValue("hide_comments").getAttribute("android:dependency"))
        assertTrue(indexedRows(root).getValue(screenKey("video")).preferenceChildren().first().tagName
            .endsWith("RvxChapterPreferenceCategory"))
        val after = indexedRows(root)
        assertEquals(before.keys + setOf(PRIVACY_SCREEN, DOWNLOADS_SCREEN), after.keys)
        before.forEach { (key, row) -> assertSame(key, row, after.getValue(key)) }
    }

    @Test
    fun liquidGlassWithoutNavigationKeepsIndependentSurfacesButNotAnEmptyScreen() {
        val key = "morphe_liquid_glass_screen"
        val controls = "morphe_liquid_glass_player_buttons"
        val mini = "morphe_liquid_glass_miniplayer"
        fun toggle(name: String) = """<SwitchPreference android:key="$name" />"""
        fun preferences(extra: String) = xml(
            screen("general", summarized(key, leaf("morphe_liquid_glass_preview") + toggle("morphe_liquid_glass") +
                leaf("morphe_liquid_glass_tint_opacity") + toggle(mini) + extra)),
        )

        val root = preferences(toggle(controls))
        pruneLiquidGlassSettings(root)
        arrangeYouTubeSettings(root)

        assertParent(root, key, "morphe_preference_screen_theme_settings")
        assertParent(root, controls, key)
        assertFalse(indexedRows(root).containsKey(mini))

        val empty = preferences("")
        pruneLiquidGlassSettings(empty)
        assertFalse(indexedRows(empty).containsKey(key))
    }

    @Test
    fun youtubeExcludedPatchesLeaveOnlyNonemptyScreens() {
        val root = xml(
            screen("general", leaf("revanced_disable_auto_captions")) +
                screen("shorts", "<PreferenceCategory android:title=\"Empty chapter\" />") +
                screen("misc", screen("import_export", leaf("export"))),
        )

        arrangeYouTubeSettings(root)

        assertEquals(listOf("playback", "miscellaneous"), sectionNames(root))
        val rows = indexedRows(root)
        assertParent(root, "revanced_disable_auto_captions", "morphe_captions_screen")
        assertFalse(rows.containsKey(screenKey("shorts")))
        assertFalse(rows.containsKey(screenKey("general")))
        assertFalse(rows.containsKey(DOWNLOADS_SCREEN))
        assertFalse(rows.containsKey(PRIVACY_SCREEN))
    }

    @Test
    fun youtubeExperimentalFlagsStayInAdvancedUnderTheirTitle() {
        val root = xml(
            screen("misc", leaf("misc_control") + EXPERIMENTAL_TITLE + leaf("revanced_change_share_sheet")),
        )

        arrangeYouTubeSettings(root)

        assertEquals(
            listOf("misc_control", EXPERIMENTAL_TITLE_NAME, "revanced_change_share_sheet"),
            rowNames(indexedRows(root).getValue(screenKey("misc"))),
        )
        assertNull(indexedRows(root)[PRIVACY_SCREEN])
    }

    @Test
    fun youtubeTitleWithoutRowsIsNotShownAlone() {
        val emptyScreen = "<PreferenceScreen android:key=\"empty\" />"
        val root = xml(
            screen("misc", leaf("misc_control") + EXPERIMENTAL_TITLE) +
                screen("player", leaf("player_control") + EXPERIMENTAL_TITLE + emptyScreen) +
                screen("video", EXPERIMENTAL_TITLE + EXPERIMENTAL_TITLE + leaf("quality")),
        )

        arrangeYouTubeSettings(root)

        val rows = indexedRows(root)
        assertEquals(listOf("misc_control"), rowNames(rows.getValue(screenKey("misc"))))
        assertEquals(listOf("player_control"), rowNames(rows.getValue(screenKey("player"))))
        assertEquals(listOf(EXPERIMENTAL_TITLE_NAME, "quality"), rowNames(rows.getValue(screenKey("video"))))
    }

    @Test
    fun youtubeMovedFlagsKeepTheirTitleAndMovedRowsStayAboveTheFlagsOfTheirScreen() {
        val root = xml(
            screen("general", """
                <PreferenceScreen android:key="morphe_preference_screen_theme_settings">
                    ${leaf("theme_control")}
                </PreferenceScreen>
                ${screen("navigation_bar", leaf("navigation_control") + EXPERIMENTAL_TITLE + leaf("navigation_flag"))}
                ${leaf("revanced_enable_gradient_loading_screen")}
                ${leaf("revanced_change_start_page")}
                $EXPERIMENTAL_TITLE
                ${leaf("revanced_font_source")}
                ${leaf("morphe_force_animations")}
                ${leaf("revanced_disable_layout_updates")}
            """),
        )

        arrangeYouTubeSettings(root)

        val rows = indexedRows(root)
        assertEquals(
            listOf("theme_control", "revanced_enable_gradient_loading_screen", EXPERIMENTAL_TITLE_NAME,
                "revanced_font_source", "morphe_force_animations"),
            rowNames(rows.getValue("morphe_preference_screen_theme_settings")),
        )
        assertEquals(
            listOf("navigation_control", "revanced_change_start_page", EXPERIMENTAL_TITLE_NAME, "navigation_flag"),
            rowNames(rows.getValue(screenKey("navigation_bar"))),
        )
        assertEquals(
            listOf(EXPERIMENTAL_TITLE_NAME, "revanced_disable_layout_updates"),
            rowNames(rows.getValue(screenKey("general"))),
        )
    }

    @Test
    fun musicTitleWithoutRowsIsNotShownAlone() {
        val root = xml(screen("misc", leaf("advanced_control") + """<PreferenceCategory android:title="Chapter" />"""))

        arrangeMusicSettings(root)

        assertEquals(listOf("advanced_control"), rowNames(indexedRows(root).getValue(screenKey("misc"))))
    }

    @Test
    fun musicPromotesDownloadsKeepsLeafKeysAndMovesSettingsActions() {
        val root = xml(
            """
            ${screen("general", leaf("morphe_dark_theme") +
                leaf("revanced_disable_auto_captions") + leaf("other_general"))}
            ${screen("misc", """
                <PreferenceCategory android:key="$MUSIC_DOWNLOADS_CATEGORY" android:title="Downloads">
                    <SwitchPreference android:key="morphe_music_downloaded_checkmarks" />
                </PreferenceCategory>
                <Preference android:key="revanced_settings_import_export">
                    <intent android:data="revanced_settings_import_export" />
                </Preference>
                ${leaf("revanced_app_info")}
                ${leaf("revanced_watch_history_type")}
                ${leaf("advanced_control")}
            """)}
            ${screen("ads")}
            ${screen("feed")}
            ${screen("player", "<PreferenceScreen android:key=\"miniplayer\">${leaf("mini")}</PreferenceScreen>")}
            ${screen("video")}
            ${screen("lyrics")}
            ${screen("sb")}
            ${screen("ryd")}
            ${screen("return_youtube_username")}
            ${screen("scrobbling")}
            ${screen("discord_rpc")}
            ${screen("account")}
            ${screen("navigation")}
            ${screen("action_bar")}
            ${screen("flyout")}
            """.trimIndent(),
        )
        val before = indexedRows(root)

        arrangeMusicSettings(root)

        assertEquals(listOf("content", "playback", "integrations", "app", "miscellaneous"), sectionNames(root))
        val after = indexedRows(root)
        assertEquals(before.keys + setOf(PRIVACY_SCREEN, MUSIC_APPEARANCE, MUSIC_BACKUP, MUSIC_CAPTIONS), after.keys)
        assertEquals("PreferenceScreen", after.getValue(MUSIC_DOWNLOADS_CATEGORY).tagName)
        assertParent(root, "morphe_music_downloaded_checkmarks", MUSIC_DOWNLOADS_CATEGORY)
        assertParent(root, "morphe_dark_theme", MUSIC_APPEARANCE)
        assertParent(root, "revanced_disable_auto_captions", MUSIC_CAPTIONS)
        assertParent(root, "revanced_app_info", MUSIC_BACKUP)
        assertParent(root, "revanced_settings_import_export", MUSIC_BACKUP)
        assertParent(root, "revanced_watch_history_type", PRIVACY_SCREEN)
        assertParent(root, "miniplayer", screenKey("player"))
        assertEquals(
            "revanced_settings_import_export",
            after.getValue("revanced_settings_import_export").preferenceChildren().single()
                .getAttribute("android:data"),
        )
    }

    @Test
    fun musicWithoutDownloadsStillPreservesExternalDownloader() {
        val withoutDownloaders = xml(screen("misc", leaf("revanced_app_info")))
        val withExternalDownloader = xml(screen("misc", leaf("revanced_external_downloader_action")))

        arrangeMusicSettings(withoutDownloaders)
        arrangeMusicSettings(withExternalDownloader)

        assertEquals(listOf("miscellaneous"), sectionNames(withoutDownloaders))
        assertNull(indexedRows(withoutDownloaders)[DOWNLOADS_SCREEN])
        assertEquals(listOf("content"), sectionNames(withExternalDownloader))
        assertParent(withExternalDownloader, "revanced_external_downloader_action", DOWNLOADS_SCREEN)
    }

    @Test
    fun rootRowsHaveNoSummaryButNestedScreensKeepTheirs() {
        val root = xml(
            screen("general", summarized("morphe_preference_screen_theme_settings", leaf("morphe_dark_theme")) +
                summarized(screenKey("navigation_bar"), leaf("hide_navigation"))) +
                screen("player", summarized(screenKey("comments"), leaf("hide_comments")) +
                    summarized("morphe_captions_screen", leaf("bilingual")) +
                    summarized(screenKey("miniplayer"), leaf("mini"))) +
                summarized(screenKey("misc"), summarized(screenKey("import_export"), leaf("export")) +
                    leaf("misc_control")),
        )

        arrangeYouTubeSettings(root)

        val rows = indexedRows(root)
        listOf(
            screenKey("comments"), "morphe_captions_screen", "morphe_preference_screen_theme_settings",
            screenKey("navigation_bar"), screenKey("import_export"), screenKey("misc"),
        ).forEach { key -> assertFalse(key, rows.getValue(key).hasAttribute(SUMMARY_ATTRIBUTE)) }
        assertTrue(rows.getValue(screenKey("miniplayer")).hasAttribute(SUMMARY_ATTRIBUTE))
    }

    @Test
    fun youtubeEntryHeadingCopiesTheCategoryLayoutOfEveryCairoVersion() {
        listOf(
            "PreferenceCategory",
            // YouTube 21.45 and newer inflate their own category class, which is not a PreferenceCategory.
            "com.google.android.apps.youtube.app.settings.SettingsSectionHeaderCategory",
        ).forEach { categoryTag ->
            val root = xml(
                """
                <Preference android:key="$YOUTUBE_SETTINGS_ENTRY_KEY" android:title="@string/revanced_settings_title" />
                <$categoryTag android:key="account" android:layout="@layout/preference_group_title">
                    ${leaf("general")}
                </$categoryTag>
                """.trimIndent(),
            )

            addRvxEntryHeading(root)

            assertEquals(categoryTag, listOf(YOUTUBE_SETTINGS_SECTION_KEY, "account"), directKeys(root))
            val heading = root.preferenceChild(YOUTUBE_SETTINGS_SECTION_KEY)!!
            assertEquals("@layout/preference_group_title", heading.getAttribute("android:layout"))
            assertEquals("@string/revanced_settings_title", heading.getAttribute(TITLE_ATTRIBUTE))
            assertEquals(listOf(YOUTUBE_SETTINGS_ENTRY_KEY), directKeys(heading))
            assertEquals("@string/settings", heading.preferenceChildren().single().getAttribute(TITLE_ATTRIBUTE))
        }
    }

    @Test
    fun youtubeEntryWithoutACategoryLayoutStaysUnchanged() {
        val root = xml(
            """
            <Preference android:key="$YOUTUBE_SETTINGS_ENTRY_KEY" android:title="@string/revanced_settings_title" />
            <PreferenceCategory android:key="account">${leaf("general")}</PreferenceCategory>
            """.trimIndent(),
        )

        addRvxEntryHeading(root)

        assertEquals(listOf(YOUTUBE_SETTINGS_ENTRY_KEY, "account"), directKeys(root))
        assertEquals(
            "@string/revanced_settings_title",
            root.preferenceChild(YOUTUBE_SETTINGS_ENTRY_KEY)!!.getAttribute(TITLE_ATTRIBUTE),
        )
    }

    private fun xml(xml: String): Element = DocumentBuilderFactory.newInstance()
        .newDocumentBuilder().parse("<PreferenceScreen>$xml</PreferenceScreen>".byteInputStream()).documentElement

    private fun leaf(key: String) = """<Preference android:key="$key" />"""

    private fun screenKey(suffix: String) = SETTINGS_SCREEN_PREFIX + suffix

    private fun screen(suffix: String, content: String = leaf(suffix + "_control")) =
        """<PreferenceScreen android:key="${screenKey(suffix)}">$content</PreferenceScreen>"""

    private fun summarized(key: String, content: String) =
        """<PreferenceScreen android:key="$key" android:summary="@string/${key}_summary">$content</PreferenceScreen>"""

    private fun directKeys(parent: Element) =
        parent.preferenceChildren().map { it.getAttribute(KEY_ATTRIBUTE) }.toList()

    private fun rowNames(parent: Element) = parent.preferenceChildren()
        .map { it.getAttribute(KEY_ATTRIBUTE).ifEmpty { it.getAttribute(TITLE_ATTRIBUTE) } }.toList()

    private fun sectionNames(root: Element): List<String> = root.preferenceChildren()
        .filter { it.tagName.endsWith("RvxSectionPreferenceCategory") }
        .map { it.getAttribute(TITLE_ATTRIBUTE).removePrefix("@string/revanced_settings_section_") }.toList()

    private fun assertParent(root: Element, key: String, parentKey: String) {
        val child = indexedRows(root)[key]
        assertNotNull(key, child)
        assertEquals(parentKey, (child!!.parentNode as Element).getAttribute(KEY_ATTRIBUTE))
    }

    private fun indexedRows(root: Element): Map<String, Element> = buildMap {
        fun index(parent: Element) {
            for (child in parent.preferenceChildren()) {
                val key = child.getAttribute(KEY_ATTRIBUTE)
                if (key.isNotEmpty()) assertNull("Duplicate preference key: $key", put(key, child))
                index(child)
            }
        }
        index(root)
    }
}

private const val EXPERIMENTAL_TITLE_NAME = "@string/revanced_preference_category_experimental_flag"
private const val EXPERIMENTAL_TITLE = """<PreferenceCategory android:title="$EXPERIMENTAL_TITLE_NAME" />"""
