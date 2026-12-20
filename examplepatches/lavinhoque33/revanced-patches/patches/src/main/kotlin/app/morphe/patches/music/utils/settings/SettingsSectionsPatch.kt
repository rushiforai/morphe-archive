/*
 * Copyright (C) 2026 lavinhoque33
 * Licensed under the GNU General Public License v3.0.
 * Written by lavinhoque33, 2026-12-04.
 */

package app.morphe.patches.music.utils.settings

import app.morphe.patcher.patch.resourcePatch
import app.morphe.patches.music.utils.compatibility.Constants.COMPATIBILITY_YOUTUBE_MUSIC
import app.morphe.patches.shared.misc.settings.DOWNLOADS_SCREEN
import app.morphe.patches.shared.misc.settings.PRIVACY_SCREEN
import app.morphe.patches.shared.misc.settings.SETTINGS_SCREEN_PREFIX
import app.morphe.patches.shared.misc.settings.SETTINGS_SECTIONS_DESCRIPTION
import app.morphe.patches.shared.misc.settings.SETTINGS_SECTIONS_NAME
import app.morphe.patches.shared.misc.settings.SettingsSections
import app.morphe.patches.shared.misc.settings.TITLE_ATTRIBUTE
import app.morphe.patches.shared.misc.settings.copySettingsSectionsResources
import app.morphe.patches.shared.misc.settings.movePreferencesTo
import app.morphe.patches.shared.misc.settings.preferenceChild
import org.w3c.dom.Element

@Suppress("unused")
val settingsSectionsPatch = resourcePatch(SETTINGS_SECTIONS_NAME, SETTINGS_SECTIONS_DESCRIPTION) {
    compatibleWith(COMPATIBILITY_YOUTUBE_MUSIC)
    dependsOn(settingsPatch)

    execute {
        copySettingsSectionsResources()
        ResourceUtils.useSettingsSections = true
    }
}

internal const val MUSIC_CAPTIONS = "revanced_settings_screen_captions"
internal const val MUSIC_APPEARANCE = "revanced_settings_screen_appearance"
internal const val MUSIC_BACKUP = "revanced_settings_screen_backup"
internal const val MUSIC_DOWNLOADS_CATEGORY = "morphe_music_downloads_category"

internal fun arrangeMusicSettings(root: Element) {
    val sections = SettingsSections(root)
    val general = root.preferenceChild(SETTINGS_SCREEN_PREFIX + "general")
    val misc = root.preferenceChild(SETTINGS_SCREEN_PREFIX + "misc")

    val downloads = sections.promote(misc, MUSIC_DOWNLOADS_CATEGORY)?.let {
        root.ownerDocument.renameNode(it, null, "PreferenceScreen") as Element
    } ?: sections.screen(DOWNLOADS_SCREEN, "revanced_settings_screen_downloads")
    // External downloader settings can also be present without the Downloads patch.
    misc?.movePreferencesTo(
        downloads,
        "revanced_external_downloader_action", "revanced_external_downloader_package_name",
        "revanced_external_downloader_flyout_menu",
    )

    val captions = sections.screen(MUSIC_CAPTIONS, "revanced_settings_screen_captions")
    general?.movePreferencesTo(captions, "revanced_disable_auto_captions")

    val player = sections.screen(SETTINGS_SCREEN_PREFIX + "player", "revanced_preference_screen_player_title")
    general?.movePreferencesTo(player, "morphe_force_original_audio")
    misc?.movePreferencesTo(
        player,
        "revanced_disable_music_video_in_album", "revanced_disable_music_video_in_album_redirect_type",
        "morphe_music_play_album_songs",
    )

    val appearance = sections.screen(MUSIC_APPEARANCE, "revanced_settings_screen_appearance")
    general?.movePreferencesTo(
        appearance,
        "morphe_custom_branding_name", "morphe_custom_branding_icon", "morphe_custom_branding_splash_icon",
        "morphe_custom_branding_splash_animation_size", "morphe_custom_branding_use_as_system_splash",
        "morphe_custom_branding_apply_to_rvx_settings", "morphe_dark_theme", "morphe_dark_theme_custom_color",
        "morphe_notification_dot_color", "morphe_glass_menus_screen", "revanced_disable_cairo_splash_animation",
    )

    val navigation = sections.screen(SETTINGS_SCREEN_PREFIX + "navigation", "revanced_settings_screen_navigation")
    navigation.setAttribute(TITLE_ATTRIBUTE, "@string/revanced_settings_screen_navigation")
    general?.movePreferencesTo(navigation, "revanced_change_start_page")

    val privacy = sections.screen(PRIVACY_SCREEN, "revanced_settings_screen_privacy_links")
    misc?.movePreferencesTo(
        privacy,
        "revanced_watch_history_type", "morphe_sanitize_sharing_links", "morphe_replace_music_with_youtube",
        "revanced_change_share_sheet",
    )

    val backup = sections.screen(MUSIC_BACKUP, "revanced_settings_screen_backup")
    general?.movePreferencesTo(backup, "morphe_settings_name", "revanced_settings_shortcut")
    misc?.movePreferencesTo(
        backup,
        "revanced_settings_import_export", "morphe_settings_new_indicator_days",
        "morphe_settings_new_indicator_clear",
        "revanced_settings_show_slider_summaries",
        "revanced_translations", "revanced_patches_update_notice", "revanced_patches_update_check",
        "revanced_default_app_settings", "revanced_app_info",
    )
    misc?.setAttribute(TITLE_ATTRIBUTE, "@string/revanced_settings_screen_advanced")

    sections.group("content", "${SETTINGS_SCREEN_PREFIX}ads", "${SETTINGS_SCREEN_PREFIX}feed",
        MUSIC_DOWNLOADS_CATEGORY, DOWNLOADS_SCREEN)
    sections.group("playback", "${SETTINGS_SCREEN_PREFIX}player", "${SETTINGS_SCREEN_PREFIX}video",
        "${SETTINGS_SCREEN_PREFIX}lyrics", MUSIC_CAPTIONS)
    sections.group("integrations", "${SETTINGS_SCREEN_PREFIX}sb", "${SETTINGS_SCREEN_PREFIX}ryd",
        "${SETTINGS_SCREEN_PREFIX}return_youtube_username", "${SETTINGS_SCREEN_PREFIX}scrobbling",
        "${SETTINGS_SCREEN_PREFIX}discord_rpc")
    sections.group("app", "${SETTINGS_SCREEN_PREFIX}general", MUSIC_APPEARANCE, "${SETTINGS_SCREEN_PREFIX}account",
        "${SETTINGS_SCREEN_PREFIX}navigation", "${SETTINGS_SCREEN_PREFIX}action_bar",
        "${SETTINGS_SCREEN_PREFIX}flyout", PRIVACY_SCREEN)
    sections.group("miscellaneous", MUSIC_BACKUP, "${SETTINGS_SCREEN_PREFIX}misc")
    sections.finish()
}
