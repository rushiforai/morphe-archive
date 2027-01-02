/*
 * Copyright (C) 2026 lavinhoque33
 * Licensed under the GNU General Public License v3.0.
 * Written by lavinhoque33, 2026-12-04.
 * Modified by lavinhoque33, 2026-12-05.
 * Modified by lavinhoque33, 2026-12-11.
 * Modified by lavin33, 2026-12-04.
 */

package app.morphe.patches.youtube.utils.settings

import app.morphe.patcher.patch.resourcePatch
import app.morphe.patches.shared.misc.settings.DOWNLOADS_SCREEN
import app.morphe.patches.shared.misc.settings.KEY_ATTRIBUTE
import app.morphe.patches.shared.misc.settings.PRIVACY_SCREEN
import app.morphe.patches.shared.misc.settings.SETTINGS_SCREEN_PREFIX
import app.morphe.patches.shared.misc.settings.SETTINGS_SECTIONS_DESCRIPTION
import app.morphe.patches.shared.misc.settings.SETTINGS_SECTIONS_NAME
import app.morphe.patches.shared.misc.settings.SettingsSections
import app.morphe.patches.shared.misc.settings.TITLE_ATTRIBUTE
import app.morphe.patches.shared.misc.settings.YOUTUBE_SETTINGS_ENTRY_KEY
import app.morphe.patches.shared.misc.settings.YOUTUBE_SETTINGS_SECTION_KEY
import app.morphe.patches.shared.misc.settings.copySettingsSectionsResources
import app.morphe.patches.shared.misc.settings.movePreferencesTo
import app.morphe.patches.shared.misc.settings.preferenceChild
import app.morphe.patches.shared.misc.settings.preferenceChildren
import app.morphe.patches.youtube.utils.compatibility.Constants.COMPATIBILITY_YOUTUBE
import app.morphe.util.Utils.printWarn
import org.w3c.dom.Element

@Suppress("unused")
val settingsSectionsPatch = resourcePatch(SETTINGS_SECTIONS_NAME, SETTINGS_SECTIONS_DESCRIPTION) {
    compatibleWith(COMPATIBILITY_YOUTUBE)
    dependsOn(settingsPatch)

    execute {
        copySettingsSectionsResources()
        ResourceUtils.useSettingsSections = true
    }
}

private const val COMMENTS = "${SETTINGS_SCREEN_PREFIX}comments"
private const val CAPTIONS = "morphe_captions_screen"
private const val APPEARANCE = "morphe_preference_screen_theme_settings"
private const val NAVIGATION = "${SETTINGS_SCREEN_PREFIX}navigation_bar"
private const val BACKUP = "${SETTINGS_SCREEN_PREFIX}import_export"
private const val LIQUID_GLASS = "morphe_liquid_glass_screen"

/**
 * Each surface is unlocked by the same patch marker as its ordinary glass control. The minimal player also
 * needs the layout supplied by the navigation patch, even if the bar itself stays frosted.
 */
internal fun pruneLiquidGlassSettings(root: Element) {
    val general = root.preferenceChild(SETTINGS_SCREEN_PREFIX + "general") ?: return
    val glass = general.preferenceChild(LIQUID_GLASS) ?: return
    if (glass.preferenceChild("morphe_liquid_glass_navigation_bar") == null) {
        glass.preferenceChild("morphe_liquid_glass_miniplayer")?.let { glass.removeChild(it) }
    }
    val hasSurface = glass.preferenceChildren().any {
        it.tagName.endsWith("SwitchPreference") && it.getAttribute(KEY_ATTRIBUTE) != "morphe_liquid_glass"
    }
    if (!hasSurface) general.removeChild(glass)
}

internal fun arrangeYouTubeSettings(root: Element) {
    val sections = SettingsSections(root)
    val general = root.preferenceChild(SETTINGS_SCREEN_PREFIX + "general")
    val player = root.preferenceChild(SETTINGS_SCREEN_PREFIX + "player")
    val misc = root.preferenceChild(SETTINGS_SCREEN_PREFIX + "misc")

    val comments = sections.promote(player, COMMENTS)
        ?: sections.screen(COMMENTS, "revanced_preference_screen_comments_title")
    general?.movePreferencesTo(comments, "revanced_copy_comments")

    val captions = sections.promote(player, CAPTIONS) ?: sections.screen(CAPTIONS, "morphe_captions_screen_title")
    general?.movePreferencesTo(
        captions,
        "morphe_preferred_caption_language", "revanced_auto_captions_style", "morphe_shorts_auto_captions_style",
        "revanced_disable_auto_captions", "morphe_auto_translate_additional_languages",
    )
    player?.movePreferencesTo(captions, "revanced_sanitize_video_subtitle", "morphe_transcript_screen")

    val hooks = general?.preferenceChild(SETTINGS_SCREEN_PREFIX + "hook_buttons")
    val downloads = sections.screen(DOWNLOADS_SCREEN, "revanced_settings_screen_downloads")
    hooks?.movePreferencesTo(
        downloads,
        "revanced_override_playlist_download_button", "revanced_external_downloader_package_name_playlist",
        "revanced_override_video_download_button", "revanced_external_downloader_package_name_video",
        "morphe_external_downloader_quick_menu", "revanced_override_video_download_button_queue_manager",
        "revanced_in_app_downloader", "revanced_replace_downloads_page", "revanced_open_offline_library",
        "revanced_offline_use_youtube_player", "${SETTINGS_SCREEN_PREFIX}offline_download_options",
        "revanced_show_offline_library_button",
    )

    val appearance = sections.promote(general, APPEARANCE)
        ?: sections.screen(APPEARANCE, "revanced_settings_screen_appearance")
    appearance.setAttribute(TITLE_ATTRIBUTE, "@string/revanced_settings_screen_appearance")
    general?.movePreferencesTo(
        appearance,
        LIQUID_GLASS, "morphe_top_bar_glass_screen", "morphe_refresh_indicator_glass",
        "morphe_glass_menus_screen", "revanced_enable_gradient_loading_screen",
        "revanced_hide_visual_spacer",
        "${SETTINGS_SCREEN_PREFIX}snack_bar", "revanced_settings_disable_bold_icons", "revanced_font_source",
        "revanced_custom_font_file", "revanced_custom_font_reset", "morphe_force_animations",
        "morphe_animate_search_cursor",
        "revanced_hide_status_bar", "morphe_fix_status_bar_layout",
        "revanced_fix_hype_button_icon", "revanced_change_form_factor",
    )

    val navigation = sections.promote(general, NAVIGATION)
        ?: sections.screen(NAVIGATION, "revanced_settings_screen_navigation")
    navigation.setAttribute(TITLE_ATTRIBUTE, "@string/revanced_settings_screen_navigation")
    general?.movePreferencesTo(
        navigation,
        "morphe_preference_screen_explore_menu", "${SETTINGS_SCREEN_PREFIX}toolbar",
        "revanced_change_start_page", "revanced_change_start_page_type",
    )
    misc?.movePreferencesTo(navigation, "revanced_back_button_always_exits_feed")

    // Change share sheet is an experimental flag: it stays in Advanced, under the Experimental flags title.
    val privacy = sections.screen(PRIVACY_SCREEN, "revanced_settings_screen_privacy_links")
    misc?.movePreferencesTo(
        privacy,
        "${SETTINGS_SCREEN_PREFIX}watch_history", "revanced_bypass_url_redirects", "revanced_open_links_externally",
        "morphe_sanitize_sharing_links", "morphe_replace_links_with_shortener",
    )

    val backup = sections.promote(misc, BACKUP) ?: sections.screen(BACKUP, "revanced_settings_screen_backup")
    backup.setAttribute(TITLE_ATTRIBUTE, "@string/revanced_settings_screen_backup")
    root.movePreferencesTo(backup, "${SETTINGS_SCREEN_PREFIX}about", prepend = true)
    misc?.movePreferencesTo(
        backup,
        "revanced_language", "revanced_translations", "morphe_settings_new_indicator_days",
        "morphe_settings_new_indicator_clear", "morphe_settings_new_indicator_shortcut",
        "revanced_patches_update_notice", "revanced_patches_update_check", "revanced_default_app_settings",
        prepend = true,
    )
    misc?.preferenceChildren()?.firstOrNull {
        it.getAttribute(TITLE_ATTRIBUTE) == "@string/revanced_search_settings_category_title"
    }?.let { backup.insertBefore(it, backup.firstChild) }
    appearance.movePreferencesTo(backup, "morphe_settings_name", prepend = true)
    misc?.setAttribute(TITLE_ATTRIBUTE, "@string/revanced_settings_screen_advanced")

    val gestures = root.preferenceChild(SETTINGS_SCREEN_PREFIX + "swipe_controls")
    gestures?.setAttribute(TITLE_ATTRIBUTE, "@string/revanced_settings_screen_gestures")
    gestures?.let { player?.movePreferencesTo(it, "morphe_hold_gesture_screen") }

    sections.group("content", "${SETTINGS_SCREEN_PREFIX}ads", "${SETTINGS_SCREEN_PREFIX}feed",
        "${SETTINGS_SCREEN_PREFIX}shorts", COMMENTS, DOWNLOADS_SCREEN)
    sections.group("playback", "${SETTINGS_SCREEN_PREFIX}player", "${SETTINGS_SCREEN_PREFIX}video",
        "${SETTINGS_SCREEN_PREFIX}swipe_controls", CAPTIONS)
    sections.group("integrations", "${SETTINGS_SCREEN_PREFIX}sb", "${SETTINGS_SCREEN_PREFIX}alt_thumbnails",
        "${SETTINGS_SCREEN_PREFIX}ryd", "${SETTINGS_SCREEN_PREFIX}return_youtube_username",
        "${SETTINGS_SCREEN_PREFIX}gemini", "${SETTINGS_SCREEN_PREFIX}vot")
    sections.group("app", "${SETTINGS_SCREEN_PREFIX}general", APPEARANCE, NAVIGATION, PRIVACY_SCREEN)
    sections.group("miscellaneous", BACKUP, "${SETTINGS_SCREEN_PREFIX}misc")
    sections.finish()
}

private const val LAYOUT_ATTRIBUTE = "android:layout"

/**
 * Puts the RVX entry of YouTube's Cairo settings under a heading that carries the RVX name.
 *
 * The heading takes the layout of the stock category titles. YouTube 21.45 and newer inflate their own category
 * class (`SettingsSectionHeaderCategory`) instead of `PreferenceCategory`, so a category is any element named so.
 */
internal fun addRvxEntryHeading(root: Element) {
    val entry = root.preferenceChild(YOUTUBE_SETTINGS_ENTRY_KEY) ?: return
    val layout = root.preferenceChildren()
        .firstOrNull { it.tagName.endsWith("Category") && it.hasAttribute(LAYOUT_ATTRIBUTE) }
        ?.getAttribute(LAYOUT_ATTRIBUTE)
    if (layout.isNullOrEmpty()) {
        printWarn("Settings sections: Cairo has no category layout; keeping the native RVX entry unchanged.")
        return
    }

    val heading = root.ownerDocument.createElement("PreferenceCategory").apply {
        setAttribute(KEY_ATTRIBUTE, YOUTUBE_SETTINGS_SECTION_KEY)
        setAttribute(TITLE_ATTRIBUTE, "@string/revanced_settings_title")
        setAttribute(LAYOUT_ATTRIBUTE, layout)
        setAttribute("android:persistent", "false")
        setAttribute("app:iconSpaceReserved", "false")
    }
    root.insertBefore(heading, entry)
    heading.appendChild(entry)
    entry.setAttribute(TITLE_ATTRIBUTE, "@string/settings")
    entry.setAttribute("android:persistent", "false")
}
