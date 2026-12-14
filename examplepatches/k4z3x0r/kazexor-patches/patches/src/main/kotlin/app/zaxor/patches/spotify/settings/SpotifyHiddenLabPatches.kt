/*
 * KazeXor Patches — Copyright (C) 2026 k4z3x0r (https://github.com/k4z3x0r/kazexor-patches)
 * SPDX-License-Identifier: GPL-3.0-or-later
 *
 * Subject to GPL-3.0 Section 7(b) & 7(c) additional terms in NOTICE:
 * Any redistribution, fork, or derivative work MUST preserve this notice
 * and visibly credit https://github.com/k4z3x0r/kazexor-patches.
 */
// patches/src/main/kotlin/app/zaxor/patches/spotify/settings/SpotifyHiddenLabPatches.kt
// Kotlin / Morphe Patcher 2.7 / 4 Cohesive Hidden Lab Suites (13 independent Aurora Hub toggles, 115+ DEX-verified flags)

package app.zaxor.patches.spotify.settings

import app.morphe.patcher.patch.patch
import app.zaxor.patches.spotify.shared.SpotifyConstants.CATEGORY_SETTINGS
import app.zaxor.patches.spotify.shared.SpotifyConstants.COMPATIBILITY_SPOTIFY
import app.zaxor.patches.spotify.shared.SpotifyConstants.EXTENSION_FILE
import app.zaxor.patches.spotify.shared.SpotifyFeatureId
import app.zaxor.patches.spotify.shared.hookRemoteConfigBooleanFlags
import app.zaxor.patches.spotify.shared.markSpotifyFeatureApplied

internal val SPOTIFY_LAB_KARAOKE_FLAGS = listOf(
    "enable_vocal_removal",
    "enable_vocal_removal_mask_v2",
)

internal val SPOTIFY_LAB_TRANSCRIPT_PIP_FLAGS = listOf(
    "enable_transcript_npv",
    "enable_transcript_translation",
    "enable_podcast_chapter_transcripts",
    "enable_pip_setting",
    "enable_video_quality_setting",
    "enable_video_selection_sheet",
)

internal val SPOTIFY_LAB_PLAYBACK_UX_FLAGS = listOf(
    "enable_speed_control_page",
    "enable_speed_control_popup_page",
    "enable_speed_shortcuts_v2",
    "enable_sleeptimer_fade_out",
    "enable_queue_peek_on_add",
    "enable_queued_badge",
    "enable_equalizer",
)

internal val SPOTIFY_LAB_DJ_CAR_FLAGS = listOf(
    "enable_dj_persona_v2",
    "enable_dj_voice_commentary_setting",
    "enable_lossless_signifiers_when_car_is_connected",
)

internal val SPOTIFY_LAB_AUTOMIX_CROSSFADE_FLAGS = listOf(
    "automix_enabled",
    "auto_mix_enabled_for_dj",
    "automix_track_order_context_menu_enabled",
    "crossfade_enabled",
    "always_use_equalizer",
    "enable_controlling_remote_device_equalizer",
)

internal val SPOTIFY_LAB_MUSIC_VIDEOS_FLAGS = listOf(
    "music_video_enabled",
    "music_videos_toggle_visible",
    "allow_showing_music_videos_setting",
    "audio_switch_button_animated_for_music_videos",
    "full_length_music_video_and_tentpole_enabled",
    "music_video_deeplink_on_free_enabled",
    "enable_music_videos_lyrics",
)

internal val SPOTIFY_LAB_LYRICS_PRO_FLAGS = listOf(
    "enable_lyrics_multilanguage",
    "enable_lyrics_fullscreen_from_anywhere",
    "enable_translated_lyrics_request_sharing",
    "lyrics_on_car_player_enabled",
    "lyrics_offline_enabled",
    "lyrics_stickers_picker_enabled",
    "enable_lyrics_sticker_creation",
    "sync_lyrics_enabled",
)

internal val SPOTIFY_LAB_JAM_SOCIAL_FLAGS = listOf(
    "enable_free_user_jam_hosting",
    "jam_listen_along_access_enabled",
    "jam_listen_along_lists_enabled",
    "jam_invites_in_car_enabled",
    "add_to_blend_enabled",
    "advanced_curation_enabled",
)

internal val SPOTIFY_LAB_DIRECT_CHAT_FLAGS = listOf(
    "chat_enabled",
    "can_send_message",
    "creator_element_group_chat",
    "npv_floating_chat_enabled",
    "tabbed_chat_header_enabled",
    "sticker_chat_preview_enabled",
    "chat_playlist_header_enabled",
    "minichat_enabled",
    "minichat_thinking_glow_enabled",
    "use_chat_playlist_generation",
    "realtime_voice_enabled",
)

internal val SPOTIFY_LAB_DJ_MIXING_FLAGS = listOf(
    "mixing_transition_enabled",
    "add_to_playlist_in_transition_edit_sheet_enabled",
    "copy_selected_speeds_and_transitions_enabled",
    "curate_transitions_in_ac",
    "share_button_in_transition_edit_sheet_enabled",
    "transition_save_to_non_mixed_enabled",
    "enable_prompted_playlist_provider_registration",
    "enable_prompt_suggestions",
    "modify_prompt_enabled",
    "mixing_shimmer_for_prompted_playlists_enabled",
)

internal val SPOTIFY_LAB_SNAKE_GESTURES_FLAGS = listOf(
    "cover_art_snake_enabled",
    "swipe_to_queue_enabled",
    "tap_to_mute_gesture_enabled",
    "enable_multitap_seek_square_cover_art",
    "enable_playlist_episode_swipe_actions",
    "use_quick_settings_grid",
    "recently_played_grid_enabled",
    "one_click_clip_creation_enabled",
)

internal val SPOTIFY_LAB_CURATOR_COMMENTS_FLAGS = listOf(
    "playlist_curator_stats_enabled",
    "enable_live_follower_count",
    "listening_party_card_enabled",
    "social_handle_enabled",
    "settings_username_social_handle_enabled",
    "show_social_radar_status_indicator",
    "enable_comments_card",
    "enable_comments_npv_widget",
    "clip_notes_enabled",
)

internal val SPOTIFY_LAB_VISUAL_ICONS_FLAGS = listOf(
    "custom_app_icons_enabled",
    "dynamic_daylist_app_icon_enabled",
    "enable_dynamic_colors",
    "customizable_widget",
    "folder_stacked_artwork_enabled",
    "home_condensed_shortcuts_enabled",
)

internal val SPOTIFY_LAB_BEAT_QUEUE_FLAGS = listOf(
    "beat_matched_repeat_enabled",
    "is_swipe_to_play_next_in_queue_enabled",
    "is_queue_peek_persistent_enabled",
    "floating_skip_ahead_button",
    "enable_reshuffle",
    "enable_remote_downloads",
)

internal val SPOTIFY_LAB_IMPORT_BLENDS_FLAGS = listOf(
    "import_music_entry_point_enabled",
    "import_progress_enabled",
    "import_notifications_enabled",
    "group_blends_enabled",
    "hide_from_blend_enabled",
    "daylist_snapshot_enabled",
    "enable_auto_create_playlist",
    "content_filter_stacking_enabled",
    "filter_reordering_enabled",
    "embedded_sort_bottom_sheet_enabled",
)

internal val SPOTIFY_LAB_SMART_GLASSES_FLAGS = listOf(
    "glasses_detection_enabled",
    "glasses_projected_experience_enabled",
    "enable_notifying_wearos_watch",
)

internal val SPOTIFY_LAB_INTERNAL_DEBUG_FLAGS = listOf(
    "enable_debug_tools",
    "enable_debug_view_overlay",
    "enable_debug_metrics",
    "show_debug_info",
    "connection_quality_report_enabled",
    "traffic_stats_enabled",
    "remote_debugging_enabled",
)

@Suppress("unused")
val spotifyPlaybackAutoMixHiddenLabSuite = patch(
    name = "Playback, Karaoke & AutoMix Hidden Lab",
    description = "Bundles 4 independent hidden audio labs (Karaoke Vocal Removal, Speed v2/Queue/Fade/EQ, AI AutoMix/Crossfade/Remote EQ, Beat-Matched Repeat & Pro Queue) — each toggleable individually inside Aurora Hub. [Off by default]",
    default = true,
) {
    category(CATEGORY_SETTINGS)
    compatibleWith(COMPATIBILITY_SPOTIFY)
    dependsOn(spotifySettingsMenuPatch)
    extendWith(EXTENSION_FILE)

    execute {
        markSpotifyFeatureApplied(SpotifyFeatureId.LAB_KARAOKE_VOCAL_REMOVAL)
        markSpotifyFeatureApplied(SpotifyFeatureId.LAB_PLAYBACK_UX_SUITE)
        markSpotifyFeatureApplied(SpotifyFeatureId.LAB_AUTOMIX_CROSSFADE)
        markSpotifyFeatureApplied(SpotifyFeatureId.LAB_BEAT_REPEAT_PRO_QUEUE)
        hookRemoteConfigBooleanFlags(SPOTIFY_LAB_KARAOKE_FLAGS, "isLabKaraokeVocalRemovalEnabled", true, 1, "zx_lab_karaoke")
        hookRemoteConfigBooleanFlags(SPOTIFY_LAB_PLAYBACK_UX_FLAGS, "isLabPlaybackUxEnabled", true, 5, "zx_lab_playux")
        hookRemoteConfigBooleanFlags(SPOTIFY_LAB_AUTOMIX_CROSSFADE_FLAGS, "isLabAutomixCrossfadeEnabled", true, 4, "zx_lab_automix")
        hookRemoteConfigBooleanFlags(SPOTIFY_LAB_BEAT_QUEUE_FLAGS, "isLabBeatRepeatProQueueEnabled", true, 4, "zx_lab_beat")
    }
}

@Suppress("unused")
val spotifyVideoLyricsHiddenLabSuite = patch(
    name = "Video, Lyrics & Transcripts Hidden Lab",
    description = "Bundles 3 independent hidden media labs (Podcast Transcripts & Video PiP, Music Videos & Full-Length Switch, Multi-Language Lyrics/Stickers/Car Player) — each toggleable individually inside Aurora Hub. [Off by default]",
    default = true,
) {
    category(CATEGORY_SETTINGS)
    compatibleWith(COMPATIBILITY_SPOTIFY)
    dependsOn(spotifySettingsMenuPatch)
    extendWith(EXTENSION_FILE)

    execute {
        markSpotifyFeatureApplied(SpotifyFeatureId.LAB_TRANSCRIPT_VIDEO_PIP)
        markSpotifyFeatureApplied(SpotifyFeatureId.LAB_MUSIC_VIDEOS_SUITE)
        markSpotifyFeatureApplied(SpotifyFeatureId.LAB_LYRICS_PRO_SUITE)
        hookRemoteConfigBooleanFlags(SPOTIFY_LAB_TRANSCRIPT_PIP_FLAGS, "isLabTranscriptAndPipEnabled", true, 4, "zx_lab_txpip")
        hookRemoteConfigBooleanFlags(SPOTIFY_LAB_MUSIC_VIDEOS_FLAGS, "isLabMusicVideosEnabled", true, 5, "zx_lab_mv")
        hookRemoteConfigBooleanFlags(SPOTIFY_LAB_LYRICS_PRO_FLAGS, "isLabLyricsProEnabled", true, 5, "zx_lab_lyricspro")
    }
}

@Suppress("unused")
val spotifySocialChatAiHiddenLabSuite = patch(
    name = "Chat, AI DJ, Jam & Social Hidden Lab",
    description = "Bundles 5 independent hidden social/AI labs (AI DJ v2 & Car Lossless, Free Jam Hosting & Listen-Along, Direct Chat & AI MiniChat, DJ Mixing & AI Playlist, Curator Stats/Listening Party/Comments) — each toggleable individually inside Aurora Hub. [Off by default]",
    default = true,
) {
    category(CATEGORY_SETTINGS)
    compatibleWith(COMPATIBILITY_SPOTIFY)
    dependsOn(spotifySettingsMenuPatch)
    extendWith(EXTENSION_FILE)

    execute {
        markSpotifyFeatureApplied(SpotifyFeatureId.LAB_DJ_CAR_SIGNIFIERS)
        markSpotifyFeatureApplied(SpotifyFeatureId.LAB_JAM_SOCIAL_SUITE)
        markSpotifyFeatureApplied(SpotifyFeatureId.LAB_DIRECT_CHAT_MINICHAT)
        markSpotifyFeatureApplied(SpotifyFeatureId.LAB_DJ_MIXING_AI_PLAYLIST)
        markSpotifyFeatureApplied(SpotifyFeatureId.LAB_SOCIAL_CURATOR_COMMENTS)
        hookRemoteConfigBooleanFlags(SPOTIFY_LAB_DJ_CAR_FLAGS, "isLabDjAndCarSignifiersEnabled", true, 2, "zx_lab_djcar")
        hookRemoteConfigBooleanFlags(SPOTIFY_LAB_JAM_SOCIAL_FLAGS, "isLabJamSocialEnabled", true, 4, "zx_lab_jam")
        hookRemoteConfigBooleanFlags(SPOTIFY_LAB_DIRECT_CHAT_FLAGS, "isLabDirectChatMinichatEnabled", true, 6, "zx_lab_chat")
        hookRemoteConfigBooleanFlags(SPOTIFY_LAB_DJ_MIXING_FLAGS, "isLabDjMixingAiPlaylistEnabled", true, 6, "zx_lab_djmix")
        hookRemoteConfigBooleanFlags(SPOTIFY_LAB_CURATOR_COMMENTS_FLAGS, "isLabSocialCuratorCommentsEnabled", true, 6, "zx_lab_curator")
    }
}

@Suppress("unused")
val spotifyVisualSnakeImportDebugHiddenLabSuite = patch(
    name = "Visual, Snake Game, Import & Debug Hidden Lab",
    description = "Bundles 5 independent hidden power labs (Cover Art Snake & Gestures, Custom Icons/Dynamic Colors/Widget, Import Music/Group Blends/Filters, Smart Glasses & WearOS, Internal Developer & Debug Tools) — each toggleable individually inside Aurora Hub. [Off by default]",
    default = true,
) {
    category(CATEGORY_SETTINGS)
    compatibleWith(COMPATIBILITY_SPOTIFY)
    dependsOn(spotifySettingsMenuPatch)
    extendWith(EXTENSION_FILE)

    execute {
        markSpotifyFeatureApplied(SpotifyFeatureId.LAB_SNAKE_POWER_GESTURES)
        markSpotifyFeatureApplied(SpotifyFeatureId.LAB_VISUAL_ICONS_COLORS)
        markSpotifyFeatureApplied(SpotifyFeatureId.LAB_IMPORT_BLENDS_FILTERS)
        markSpotifyFeatureApplied(SpotifyFeatureId.LAB_SMART_GLASSES_WEAR)
        markSpotifyFeatureApplied(SpotifyFeatureId.LAB_INTERNAL_DEBUG_SUITE)
        hookRemoteConfigBooleanFlags(SPOTIFY_LAB_SNAKE_GESTURES_FLAGS, "isLabSnakePowerGesturesEnabled", true, 5, "zx_lab_snake")
        hookRemoteConfigBooleanFlags(SPOTIFY_LAB_VISUAL_ICONS_FLAGS, "isLabVisualIconsColorsEnabled", true, 4, "zx_lab_icons")
        hookRemoteConfigBooleanFlags(SPOTIFY_LAB_IMPORT_BLENDS_FLAGS, "isLabImportBlendsFiltersEnabled", true, 6, "zx_lab_import")
        hookRemoteConfigBooleanFlags(SPOTIFY_LAB_SMART_GLASSES_FLAGS, "isLabSmartGlassesWearEnabled", true, 2, "zx_lab_glasses")
        hookRemoteConfigBooleanFlags(SPOTIFY_LAB_INTERNAL_DEBUG_FLAGS, "isLabInternalDebugSuiteEnabled", true, 4, "zx_lab_debug")
    }
}
