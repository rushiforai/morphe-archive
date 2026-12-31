package dev.jason.gboardpatches.extension.backuprestore;

import android.content.Context;

import org.json.JSONArray;
import org.json.JSONObject;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.EnumMap;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Locale;
import java.util.Set;

import dev.jason.gboardpatches.extension.R;
import dev.jason.gboardpatches.extension.settings.GboardPatchesSettingsContract;
import dev.jason.gboardpatches.extension.settings.GboardSettingsText;

/**
 * Unified One UI-inspired pre-restore screen:
 * lets the user switch between Merge and Full replace, select/deselect whole modules
 * safely (never half-splitting interdependent keys), search and inspect differences,
 * and restore with a sticky bottom primary action.
 */
final class GboardPatchesRestorePreviewFeature
        implements GboardPatchesSettingsContract.Feature {
    private static final int MAX_VALUE_CHARS = 72;
    private static final Set<String> TELEMETRY_NOISE_KEYS = new HashSet<>(Arrays.asList(
            "app_start_counter",
            "clipboard_paste_times",
            "clipboard_pinned_item_daily_log",
            "clipboard_unpinned_item_threshold_time",
            "globe_key_tapped_after_prompt",
            "has_user_swiped_writing_tools_suggestions",
            "jarvis_writing_tools_used_count",
            "latest_activation_time",
            "pref_key_contacts_suggestion_notice_posted",
            "pref_key_first_periodic_ping",
            "pref_key_has_user_tapped_rate_us",
            "pref_key_latest_ime_activation_time",
            "pref_key_latest_unified_ime_activation_time",
            "pref_language_models_observation_session",
            "pref_new_settings_seen_ids",
            "pref_new_settings_version_timestamps",
            "pref_proofread_accept_kb_time",
            "pref_proofread_click_kb_time",
            "pref_proofread_trigger_kb_time",
            "pressure_max",
            "pressure_min",
            "recent_backup",
            "recent_restore",
            "scribe_partial_commit_word_num",
            "user_noticed_rounded_key",
            "pref_liquid_glass_tuned_v20",
            "pref_liquid_glass_warning_dismissed",
            "pref_shift_case_cycling_default_off_v427",
            "pref_v428_defaults_migrated",
            "pref_last_seen_whats_new_version",
            "pref_second_toolbar_catalog_json",
            "pref_auto_backup_last_attempt_at",
            "pref_auto_backup_last_error",
            "pref_auto_backup_last_success_at",
            "pref_restart_restore_crash_recovery_clean_flag",
            "pref_samsung_haptics_saved_stock_vibrate",
            "pref_custom_key_sounds_saved_stock",
            "pref_settings_homepage_force_new_guard_pending",
            "pref_settings_homepage_force_new_guard_pending_at",
            "pref_settings_homepage_force_new_guard_recovered",
            "pref_settings_homepage_force_new_trial_armed",
            "pref_settings_homepage_force_new_trial_expired",
            "pref_settings_homepage_force_new_trial_expires_at",
            "clipboard_pinned_item_char_number",
            "clipboard_pinned_item_word_number",
            "user_contacts_count"
    ));

    private static final Map<String, Integer> KEY_TITLE_RES = new HashMap<>();
    static {
        KEY_TITLE_RES.put("pref_editing_access_points_select_all_when_unselected", R.string.gboard_patches_long_press_quick_actions_select_all_title);
        KEY_TITLE_RES.put("pref_force_split_keyboard_enabled", R.string.gboard_patches_split_keyboard_toggle_title);
        KEY_TITLE_RES.put("pref_auto_split_keyboard_enabled", R.string.gboard_patches_split_keyboard_auto_title);
        KEY_TITLE_RES.put("pref_frosted_glass_enabled", R.string.gboard_patches_frosted_glass_enabled_title);
        KEY_TITLE_RES.put("pref_frosted_glass_blur_radius_px", R.string.gboard_patches_frosted_glass_radius_title);
        KEY_TITLE_RES.put("pref_frosted_glass_transparency_mode", R.string.gboard_patches_frosted_glass_transparency_title);
        KEY_TITLE_RES.put("pref_frosted_glass_key_transparency_mode", R.string.gboard_patches_frosted_glass_key_transparency_title);
        KEY_TITLE_RES.put("pref_frosted_glass_body_alpha", R.string.gboard_patches_frosted_glass_transparency_title);
        KEY_TITLE_RES.put("pref_frosted_glass_custom_opacity", R.string.gboard_patches_frosted_glass_opacity_title);
        KEY_TITLE_RES.put("pref_frosted_glass_header_alpha", R.string.gboard_patches_frosted_glass_transparency_title);
        KEY_TITLE_RES.put("pref_frosted_glass_key_custom_opacity", R.string.gboard_patches_frosted_glass_key_opacity_title);
        KEY_TITLE_RES.put("pref_frosted_glass_keytop_alpha", R.string.gboard_patches_frosted_glass_key_transparency_title);
        KEY_TITLE_RES.put("pref_frosted_glass_seamless_nav_bar", R.string.gboard_patches_frosted_glass_seamless_nav_bar_title);
        KEY_TITLE_RES.put("pref_seamless_nav_bar_enabled", R.string.gboard_patches_frosted_glass_seamless_nav_bar_title);
        KEY_TITLE_RES.put("pref_amoled_black_enabled", R.string.gboard_patches_amoled_black_title);
        KEY_TITLE_RES.put("pref_liquid_glass_enabled", R.string.gboard_patches_liquid_glass_title);
        KEY_TITLE_RES.put("pref_liquid_glass_backdrop_opacity", R.string.gboard_patches_liquid_glass_backdrop_opacity_title);
        KEY_TITLE_RES.put("pref_liquid_glass_depth", R.string.gboard_patches_liquid_glass_depth_title);
        KEY_TITLE_RES.put("pref_liquid_glass_dispersion", R.string.gboard_patches_liquid_glass_dispersion_title);
        KEY_TITLE_RES.put("pref_liquid_glass_edge_intensity", R.string.gboard_patches_liquid_glass_edge_title);
        KEY_TITLE_RES.put("pref_liquid_glass_frost", R.string.gboard_patches_liquid_glass_frost_title);
        KEY_TITLE_RES.put("pref_liquid_glass_jelly_enabled", R.string.gboard_patches_liquid_glass_jelly_title);
        KEY_TITLE_RES.put("pref_liquid_glass_lens_enabled", R.string.gboard_patches_liquid_glass_lens_title);
        KEY_TITLE_RES.put("pref_liquid_glass_popup_opacity_enabled", R.string.gboard_patches_liquid_glass_popup_opacity_enabled_title);
        KEY_TITLE_RES.put("pref_liquid_glass_popup_opacity", R.string.gboard_patches_liquid_glass_popup_opacity_title);
        KEY_TITLE_RES.put("pref_liquid_glass_press_squish", R.string.gboard_patches_liquid_glass_squish_title);
        KEY_TITLE_RES.put("pref_liquid_glass_refraction", R.string.gboard_patches_liquid_glass_refraction_title);
        KEY_TITLE_RES.put("pref_liquid_glass_release_click", R.string.gboard_patches_liquid_glass_release_click_title);
        KEY_TITLE_RES.put("pref_liquid_glass_release_click_strength", R.string.gboard_patches_liquid_glass_release_click_strength_title);
        KEY_TITLE_RES.put("pref_liquid_glass_thickness", R.string.gboard_patches_liquid_glass_thickness_title);
        KEY_TITLE_RES.put("pref_liquid_glass_tilt_light_enabled", R.string.gboard_patches_liquid_glass_tilt_title);
        KEY_TITLE_RES.put("pref_liquid_glass_tint_intensity", R.string.gboard_patches_liquid_glass_tint_title);
        KEY_TITLE_RES.put("pref_liquid_glass_translate_glow", R.string.gboard_patches_liquid_glass_translate_glow_title);
        KEY_TITLE_RES.put("pref_highlight_new_settings_days", R.string.gboard_patches_highlight_new_settings_title);
        KEY_TITLE_RES.put("pref_key_effects_enabled", R.string.gboard_patches_key_effects_enable_title);
        KEY_TITLE_RES.put("pref_key_effects_master_enabled", R.string.gboard_patches_key_effects_enable_title);
        KEY_TITLE_RES.put("pref_key_effects_mode", R.string.gboard_patches_key_effects_mode_title);
        KEY_TITLE_RES.put("pref_key_effects_palette", R.string.gboard_patches_key_effects_palette_title);
        KEY_TITLE_RES.put("pref_key_effects_intensity", R.string.gboard_patches_key_effects_intensity_title);
        KEY_TITLE_RES.put("pref_key_effects_key_color_mode", R.string.gboard_patches_key_effects_keycolor_title);
        KEY_TITLE_RES.put("pref_key_effects_key_color_palette", R.string.gboard_patches_key_effects_keycolor_title);
        KEY_TITLE_RES.put("pref_key_effects_key_motion", R.string.gboard_patches_key_effects_motion_title);
        KEY_TITLE_RES.put("pref_key_effects_key_motion_mode", R.string.gboard_patches_key_effects_motion_title);
        KEY_TITLE_RES.put("pref_key_effects_suggestion_motion", R.string.gboard_patches_key_effects_motion_suggestions_title);
        KEY_TITLE_RES.put("pref_key_effects_motion_on_suggestions", R.string.gboard_patches_key_effects_motion_suggestions_title);
        KEY_TITLE_RES.put("pref_key_effects_delete_hold_sound_enabled", R.string.gboard_patches_custom_sounds_delete_hold_sound_title);
        KEY_TITLE_RES.put("pref_key_effects_delete_hold_haptic_enabled", R.string.gboard_patches_custom_sounds_delete_hold_haptic_title);
        KEY_TITLE_RES.put("pref_custom_key_sounds_enabled", R.string.gboard_patches_custom_sounds_title);
        KEY_TITLE_RES.put("pref_custom_key_sounds_pack_name", R.string.gboard_patches_custom_sounds_pack_title);
        KEY_TITLE_RES.put("pref_custom_key_sounds_volume", R.string.gboard_patches_custom_sounds_volume_title);
        KEY_TITLE_RES.put("pref_custom_theme_enabled", R.string.gboard_patches_custom_theme_title);
        KEY_TITLE_RES.put("pref_long_press_quick_actions_enabled", R.string.gboard_patches_long_press_quick_actions_enabled_title);
        KEY_TITLE_RES.put("pref_long_press_quick_actions_globe_drag_enabled", R.string.gboard_patches_long_press_quick_actions_globe_drag_title);
        KEY_TITLE_RES.put("pref_long_press_quick_actions_all_layouts", R.string.gboard_patches_long_press_quick_actions_all_layouts_title);
        KEY_TITLE_RES.put("pref_long_press_quick_actions_disable_enter_one_handed", R.string.gboard_patches_long_press_quick_actions_disable_enter_one_handed_title);
        KEY_TITLE_RES.put("pref_long_press_quick_actions_select_all_when_unselected", R.string.gboard_patches_long_press_quick_actions_select_all_title);
        KEY_TITLE_RES.put("pref_long_press_quick_actions_whatsapp_enter_key", R.string.gboard_patches_whatsapp_enter_title);
        KEY_TITLE_RES.put("pref_long_press_quick_actions_circle_to_search_enter_key", R.string.gboard_patches_circle_to_search_enter_title);
        KEY_TITLE_RES.put("pref_rounded_keyboard_enabled", R.string.gboard_patches_rounded_keyboard_enabled_title);
        KEY_TITLE_RES.put("pref_rounded_keyboard_panel_enabled", R.string.gboard_patches_rounded_keyboard_enabled_title);
        KEY_TITLE_RES.put("pref_rounded_keyboard_mode", R.string.gboard_patches_rounded_keyboard_mode_title);
        KEY_TITLE_RES.put("pref_rounded_keyboard_panel_mode", R.string.gboard_patches_rounded_keyboard_mode_title);
        KEY_TITLE_RES.put("pref_rounded_keyboard_panel_top_radius_dp", R.string.gboard_patches_rounded_keyboard_top_radius_title);
        KEY_TITLE_RES.put("pref_rounded_keyboard_panel_bottom_radius_dp", R.string.gboard_patches_rounded_keyboard_bottom_radius_title);
        KEY_TITLE_RES.put("pref_clipboard_enabled", R.string.gboard_patches_clipboard_title);
        KEY_TITLE_RES.put("pref_clipboard_ttl_ms", R.string.gboard_patches_pref_ttl);
        KEY_TITLE_RES.put("pref_clipboard_ttl_custom_minutes", R.string.gboard_patches_custom_ttl_dialog_title);
        KEY_TITLE_RES.put("pref_clipboard_max_count", R.string.gboard_patches_pref_max_count);
        KEY_TITLE_RES.put("pref_clipboard_max_count_custom", R.string.gboard_patches_custom_max_count_dialog_title);
        KEY_TITLE_RES.put("pref_clipboard_content_max_lines", R.string.gboard_patches_pref_content_max_lines);
        KEY_TITLE_RES.put("pref_clipboard_content_max_lines_custom", R.string.gboard_patches_custom_content_max_lines_dialog_title);
        KEY_TITLE_RES.put("pref_clipboard_column_count", R.string.gboard_patches_pref_clipboard_columns);
        KEY_TITLE_RES.put("pref_clipboard_show_countdown", R.string.gboard_patches_pref_show_expiry_countdown);
        KEY_TITLE_RES.put("pref_clipboard_show_creation_time", R.string.gboard_patches_pref_show_creation_time);
        KEY_TITLE_RES.put("pref_clipboard_show_order_index", R.string.gboard_patches_pref_show_order_index);
        KEY_TITLE_RES.put("pref_clipboard_order_index_mode", R.string.gboard_patches_pref_order_index_direction);
        KEY_TITLE_RES.put("pref_clipboard_show_sensitive_content", R.string.gboard_patches_clipboard_show_sensitive_content_title);
        KEY_TITLE_RES.put("pref_clipboard_samsung_mode", R.string.gboard_patches_clipboard_samsung_mode_title);
        KEY_TITLE_RES.put("pref_clipboard_clear_all_button", R.string.gboard_patches_clipboard_clear_all_button_title);
        KEY_TITLE_RES.put("pref_clipboard_search_button", R.string.gboard_patches_clipboard_search_button_title);
        KEY_TITLE_RES.put("pref_clipboard_backspace_button", R.string.gboard_patches_clipboard_backspace_button_title);
        KEY_TITLE_RES.put("pref_clipboard_card_preview_limit_enabled", R.string.gboard_patches_clipboard_card_preview_limit_title);
        KEY_TITLE_RES.put("pref_clipboard_text_char_limit", R.string.gboard_patches_clipboard_content_limit_title);
        KEY_TITLE_RES.put("pref_language_models_enabled", R.string.language_models_title);
        KEY_TITLE_RES.put("pref_language_models_observation_enabled", R.string.language_models_observation_title);
        KEY_TITLE_RES.put("pref_language_models_delight", R.string.language_models_delight_title);
        KEY_TITLE_RES.put("pref_language_models_grammar", R.string.language_models_grammar_title);
        KEY_TITLE_RES.put("pref_language_models_hmm", R.string.language_models_hmm_title);
        KEY_TITLE_RES.put("pref_language_models_key_correction", R.string.language_models_key_correction_title);
        KEY_TITLE_RES.put("pref_language_models_lang_id", R.string.language_models_langid_title);
        KEY_TITLE_RES.put("pref_language_models_mozc", R.string.language_models_mozc_title);
        KEY_TITLE_RES.put("pref_language_models_mozc_spell", R.string.language_models_mozc_spell_title);
        KEY_TITLE_RES.put("pref_language_models_nwp", R.string.language_models_nwp_title);
        KEY_TITLE_RES.put("pref_language_models_saft", R.string.language_models_saft_title);
        KEY_TITLE_RES.put("pref_quick_insert_enabled", R.string.gboard_patches_quick_insert_title);
        KEY_TITLE_RES.put("quick_insert_enabled", R.string.gboard_patches_quick_insert_title);
        KEY_TITLE_RES.put("pref_spacebar_language_swipe_enabled", R.string.gboard_patches_spacebar_language_swipe_title);
        KEY_TITLE_RES.put("pref_spacebar_language_swipe_mode", R.string.gboard_patches_spacebar_language_swipe_title);
        KEY_TITLE_RES.put("pref_spacebar_language_chevrons_enabled", R.string.gboard_patches_spacebar_language_chevrons_title);
        KEY_TITLE_RES.put("pref_hide_language_switch_key", R.string.gboard_patches_hide_language_switch_key_title);
        KEY_TITLE_RES.put("pref_spacebar_long_press_mode", R.string.gboard_patches_spacebar_long_press_mode_title);
        KEY_TITLE_RES.put("pref_spacebar_search_app", R.string.gboard_patches_spacebar_search_app_title);
        KEY_TITLE_RES.put("pref_spacebar_hidden_search_apps", R.string.gboard_patches_spacebar_hide_search_app_title);
        KEY_TITLE_RES.put("pref_per_app_language_memory_enabled", R.string.gboard_patches_per_app_language_title);
        KEY_TITLE_RES.put("pref_per_app_language_map", R.string.gboard_patches_per_app_language_title);
        KEY_TITLE_RES.put("pref_spacebar_logo_enabled", R.string.gboard_patches_spacebar_logo_title);
        KEY_TITLE_RES.put("pref_spacebar_logo_icon", R.string.gboard_patches_spacebar_logo_icon_title);
        KEY_TITLE_RES.put("pref_spacebar_logo_color", R.string.gboard_patches_spacebar_logo_color_title);
        KEY_TITLE_RES.put("pref_spacebar_logo_color_selection", R.string.gboard_patches_spacebar_logo_color_title);
        KEY_TITLE_RES.put("pref_spacebar_logo_custom_color", R.string.gboard_patches_spacebar_logo_color_title);
        KEY_TITLE_RES.put("pref_spacebar_logo_size_dp", R.string.gboard_patches_spacebar_logo_size_title);
        KEY_TITLE_RES.put("pref_spacebar_logo_size_percent", R.string.gboard_patches_spacebar_logo_size_title);
        KEY_TITLE_RES.put("pref_second_toolbar_enabled", R.string.gboard_patches_second_toolbar_title);
        KEY_TITLE_RES.put("pref_second_toolbar_alignment", R.string.gboard_patches_second_toolbar_alignment_title);
        KEY_TITLE_RES.put("pref_second_toolbar_icon_scale_percent", R.string.gboard_patches_second_toolbar_icon_size_title);
        KEY_TITLE_RES.put("pref_second_toolbar_position", R.string.gboard_patches_second_toolbar_position_title);
        KEY_TITLE_RES.put("pref_second_toolbar_row_height_percent", R.string.gboard_patches_second_toolbar_row_height_title);
        KEY_TITLE_RES.put("pref_second_toolbar_toggle_enabled", R.string.gboard_patches_second_toolbar_toggle_ap_title);
        KEY_TITLE_RES.put("pref_second_toolbar_visible_count", R.string.gboard_patches_second_toolbar_visible_count_title);
        KEY_TITLE_RES.put("pref_second_toolbar_tokens_json", R.string.gboard_patches_second_toolbar_edit_buttons_title);
        KEY_TITLE_RES.put("pref_toolbar_round_chips_enabled", R.string.gboard_patches_toolbar_round_chips_title);
        KEY_TITLE_RES.put("pref_toolbar_round_chips_menu_grid_enabled", R.string.gboard_patches_toolbar_round_chips_menu_grid_title);
        KEY_TITLE_RES.put("pref_toolbar_round_chips_smooth_suggestions", R.string.gboard_patches_smooth_suggestions_title);
        KEY_TITLE_RES.put("pref_toolbar_round_chips_smooth_suggestions_style", R.string.gboard_patches_smooth_suggestions_title);
        KEY_TITLE_RES.put("pref_modern_keypress_haptics_enabled", R.string.gboard_patches_keypress_haptics_title);
        KEY_TITLE_RES.put("pref_samsung_haptics_profile", R.string.gboard_patches_keypress_haptics_profile_title);
        KEY_TITLE_RES.put("pref_samsung_haptics_custom_duration_ms", R.string.gboard_patches_keypress_haptics_duration_title);
        KEY_TITLE_RES.put("pref_samsung_haptics_delete_accent", R.string.gboard_patches_keypress_haptics_delete_accent_title);
        KEY_TITLE_RES.put("pref_samsung_haptics_cursor_swipe", R.string.gboard_patches_keypress_haptics_cursor_swipe_title);
        KEY_TITLE_RES.put("pref_shift_case_cycling_enabled", R.string.gboard_patches_shift_case_title);
        KEY_TITLE_RES.put("pref_shift_case_cycling_mode", R.string.gboard_patches_shift_case_title);
        KEY_TITLE_RES.put("pref_shift_case_cycling_selection_only", R.string.gboard_patches_shift_case_selection_only_title);
        KEY_TITLE_RES.put("pref_hide_long_press_accents_enabled", R.string.gboard_patches_hide_long_press_accents_title);
        KEY_TITLE_RES.put("pref_hide_top_row_number_hints_enabled", R.string.gboard_patches_top_row_number_hints_title);
        KEY_TITLE_RES.put("pref_cursor_magnifier_enabled", R.string.gboard_patches_cursor_magnifier_title);
        KEY_TITLE_RES.put("pref_cursor_magnifier_center_lock", R.string.gboard_patches_cursor_magnifier_center_title);
        KEY_TITLE_RES.put("pref_cursor_magnifier_position_mode", R.string.gboard_patches_cursor_magnifier_title);
        KEY_TITLE_RES.put("pref_swipe_down_dismiss_keyboard_enabled", R.string.gboard_patches_swipe_dismiss_title);
        KEY_TITLE_RES.put("pref_ocr_engine", R.string.gboard_patches_ocr_engine_title);
        KEY_TITLE_RES.put("pref_floating_web_search_enabled", R.string.gboard_patches_floating_web_search_title);
        KEY_TITLE_RES.put("pref_floating_web_search_browser_provider", R.string.gboard_patches_floating_web_search_browser_title);
        KEY_TITLE_RES.put("pref_floating_web_search_start_page_mode", R.string.gboard_patches_floating_web_search_start_page_title);
        KEY_TITLE_RES.put("pref_floating_web_search_custom_start_page_url", R.string.gboard_patches_floating_web_search_custom_url_title);
        KEY_TITLE_RES.put("pref_floating_web_search_initial_height_percent", R.string.gboard_patches_floating_web_search_height_title);
        KEY_TITLE_RES.put("pref_manual_incognito_feature_enabled", R.string.gboard_patches_manual_incognito_title);
        KEY_TITLE_RES.put("pref_incognito_allow_clipboard", R.string.gboard_patches_manual_incognito_clipboard_title);
        KEY_TITLE_RES.put("pref_incognito_allow_voice_typing", R.string.gboard_patches_manual_incognito_voice_title);
        KEY_TITLE_RES.put("pref_ai_writing_tools_enabled", R.string.gboard_patches_ai_writing_tools_title);
        KEY_TITLE_RES.put("pref_ai_writing_tools_all_keyboards_enabled", R.string.gboard_patches_ai_writing_tools_all_keyboards_title);
        KEY_TITLE_RES.put("pref_ai_writing_tools_backend_type", R.string.gboard_patches_ai_writing_tools_backend_type_title);
        KEY_TITLE_RES.put("pref_advanced_voice_typing_enabled", R.string.gboard_patches_advanced_voice_title);
        KEY_TITLE_RES.put("pref_advanced_voice_backend", R.string.gboard_patches_advanced_voice_backend_title);
        KEY_TITLE_RES.put("pref_advanced_voice_disable_voice_beep", R.string.gboard_patches_advanced_voice_disable_beep_title);
        KEY_TITLE_RES.put("pref_advanced_voice_zh_tw_punctuation_enabled", R.string.gboard_patches_advanced_voice_zh_tw_punctuation_title);
        KEY_TITLE_RES.put("pref_rambler_auto_stop_seconds", R.string.gboard_patches_advanced_voice_rambler_auto_stop_title);
        KEY_TITLE_RES.put("pref_use_bluetooth_microphone_override_enabled", R.string.gboard_patches_bluetooth_microphone_title);
        KEY_TITLE_RES.put("pref_access_point_count_enabled", R.string.gboard_patches_access_point_count_title);
        KEY_TITLE_RES.put("pref_access_point_count_value", R.string.gboard_patches_access_point_count_value_title);
        KEY_TITLE_RES.put("pref_close_proactive_suggestions_access_point_enabled", R.string.gboard_patches_close_proactive_suggestions_title);
        KEY_TITLE_RES.put("pref_disable_gifs_stickers_enabled", R.string.gboard_patches_disable_gifs_stickers_title);
        KEY_TITLE_RES.put("pref_symbol_footer_order", R.string.gboard_patches_symbol_footer_title);
        KEY_TITLE_RES.put("pref_settings_homepage_mode", R.string.gboard_patches_settings_homepage_mode_title);
        KEY_TITLE_RES.put("pref_diagnostics_log_enabled", R.string.gboard_patches_log_enabled_title);
        KEY_TITLE_RES.put("pref_auto_backup_schedule", R.string.gboard_patches_auto_backup_schedule_title);
        KEY_TITLE_RES.put("pref_auto_backup_tree_uri", R.string.gboard_patches_auto_backup_folder_title);
        KEY_TITLE_RES.put("pref_text_shortcuts_enabled", R.string.gboard_text_shortcuts_title);
        KEY_TITLE_RES.put("pref_text_shortcuts_entries", R.string.gboard_text_shortcuts_title);
        KEY_TITLE_RES.put("pref_text_shortcuts_mode", R.string.gboard_text_shortcuts_mode_title);
        KEY_TITLE_RES.put("pref_typing_stats_enabled", R.string.gboard_patches_typing_stats_enable_title);
        KEY_TITLE_RES.put("pref_autofill_toolbar_enabled", R.string.gboard_patches_autofill_title);
        KEY_TITLE_RES.put("access_points_showing_order", R.string.gboard_backup_key_access_points_order);
        KEY_TITLE_RES.put("enabled_ime_language_tags", R.string.gboard_backup_key_enabled_languages);
        KEY_TITLE_RES.put("enabled_input_method_entries", R.string.gboard_backup_key_enabled_layouts);
        KEY_TITLE_RES.put("enable_auto_capitalization", R.string.gboard_backup_key_auto_cap);
        KEY_TITLE_RES.put("pref_key_auto_correction", R.string.gboard_backup_key_auto_correction);
        KEY_TITLE_RES.put("enable_gesture_input", R.string.gboard_backup_key_gesture_input);
        KEY_TITLE_RES.put("pref_gesture_preview_trail", R.string.gboard_backup_key_gesture_trail);
        KEY_TITLE_RES.put("enable_vibrate_on_keypress", R.string.gboard_backup_key_vibrate_keypress);
        KEY_TITLE_RES.put("vibration_duration", R.string.gboard_backup_key_vibration_duration);
        KEY_TITLE_RES.put("sound_volume", R.string.gboard_backup_key_sound_volume);
        KEY_TITLE_RES.put("key_long_press_delay", R.string.gboard_backup_key_long_press_delay);
        KEY_TITLE_RES.put("keyboard_emoji_scale_setting", R.string.gboard_backup_key_emoji_scale);
        KEY_TITLE_RES.put("next_word_prediction", R.string.gboard_backup_key_next_word);
        KEY_TITLE_RES.put("show_suggestions", R.string.gboard_backup_key_show_suggestions);
        KEY_TITLE_RES.put("show_suggestion_strip", R.string.gboard_backup_key_show_suggestion_strip);
        KEY_TITLE_RES.put("use_system_font", R.string.gboard_backup_key_use_system_font);
        KEY_TITLE_RES.put("normal_keyboard_mode_data", R.string.gboard_backup_key_normal_mode_layout);
        KEY_TITLE_RES.put("one_handed_keyboard_mode_data", R.string.gboard_backup_key_one_handed_layout);
        KEY_TITLE_RES.put("recent_theme_spec_json_array", R.string.gboard_backup_key_recent_themes);
        KEY_TITLE_RES.put("previously_enabled_entries", R.string.gboard_backup_key_previous_layouts);
        KEY_TITLE_RES.put("enable_fast_access_bar", R.string.gboard_patches_fast_access_bar_title);
    }

    private final Context context;
    private final String json;
    private final Set<String> allModuleIds;
    private final Set<String> selectedModuleIds;
    private final Map<String, Set<String>> selectedKeysByModule = new HashMap<>();
    private final Set<String> expandedModuleIds = new HashSet<>();
    private final Map<GboardPatchesBackupManager.RestoreMode, GboardPatchesBackupManager.RestorePreview>
            previewCache = new EnumMap<>(GboardPatchesBackupManager.RestoreMode.class);
    private GboardPatchesBackupManager.RestoreMode restoreMode;
    private GboardRestorePickerView.PickerMode pickerMode;
    private GboardPatchesBackupManager.RestorePreview preview;
    private String searchQuery = "";
    private GboardRestorePickerView activePickerView;

    GboardPatchesRestorePreviewFeature(Context context, String json,
            Set<String> selectedModuleIds,
            GboardPatchesBackupManager.RestorePreview preview) {
        this(context, json, selectedModuleIds, preview,
                GboardPatchesBackupManager.RestoreMode.REPLACE);
    }

    GboardPatchesRestorePreviewFeature(Context context, String json,
            Set<String> selectedModuleIds,
            GboardPatchesBackupManager.RestorePreview preview,
            GboardPatchesBackupManager.RestoreMode restoreMode) {
        this.context = context;
        this.json = json;
        this.selectedModuleIds = new LinkedHashSet<>(selectedModuleIds);
        LinkedHashSet<String> discoveredIds = new LinkedHashSet<>();
        if (preview != null) {
            for (GboardPatchesBackupManager.ModuleChange module : preview.getModules()) {
                discoveredIds.add(module.getModuleId());
            }
        }
        discoveredIds.addAll(this.selectedModuleIds);
        this.allModuleIds = Collections.unmodifiableSet(discoveredIds);
        this.restoreMode = restoreMode == null
                ? GboardPatchesBackupManager.RestoreMode.MERGE
                : restoreMode;
        this.pickerMode = this.restoreMode == GboardPatchesBackupManager.RestoreMode.REPLACE
                ? GboardRestorePickerView.PickerMode.REPLACE
                : GboardRestorePickerView.PickerMode.MERGE;
        this.preview = preview;
        if (preview != null) {
            previewCache.put(this.restoreMode, preview);
        }
    }

    @Override
    public String getEntryTitle() {
        return text(R.string.gboard_patches_backup_restore_preview_title);
    }

    @Override
    public String getEntrySummary() {
        return null;
    }

    @Override
    public GboardPatchesSettingsContract.Screen buildScreen(
            GboardPatchesSettingsContract.FeatureHost host) {
        GboardPatchesSettingsContract.Row pickerRow =
                new GboardPatchesSettingsContract.CustomViewRow(viewHost -> {
                    GboardRestorePickerView picker = new GboardRestorePickerView(
                            viewHost.getContext(),
                            buildPickerLabels(),
                            new GboardRestorePickerView.Callbacks() {
                                @Override
                                public void onModeChanged(
                                        GboardRestorePickerView.PickerMode mode) {
                                    switchPickerMode(viewHost, mode);
                                }

                                @Override
                                public void onModuleSelectionToggled(String moduleId) {
                                    toggleModuleSelection(viewHost, moduleId);
                                }

                                @Override
                                public void onKeySelectionToggled(String moduleId, String rawKey) {
                                    toggleKeySelection(viewHost, moduleId, rawKey);
                                }

                                @Override
                                public void onSelectModules(
                                        List<String> moduleIds, boolean select) {
                                    setModulesSelected(viewHost, moduleIds, select);
                                }

                                @Override
                                public void onModuleExpandToggled(String moduleId) {
                                    toggleModuleExpanded(viewHost, moduleId);
                                }

                                @Override
                                public void onSetModulesExpanded(
                                        List<String> moduleIds, boolean expanded) {
                                    setModulesExpanded(viewHost, moduleIds, expanded);
                                }

                                @Override
                                public void onSearchQueryChanged(String query) {
                                    searchQuery = query == null ? "" : query;
                                    renderPickerAndPrimaryAction(viewHost);
                                }
                            });
                    activePickerView = picker;
                    picker.renderState(
                            pickerMode,
                            buildModuleItems(),
                            selectedModuleIds,
                            selectedKeysByModule,
                            expandedModuleIds,
                            searchQuery);
                    return picker;
                });

        List<GboardPatchesSettingsContract.Section> sections = Collections.singletonList(
                new GboardPatchesSettingsContract.Section(
                        null,
                        null,
                        GboardPatchesSettingsContract.SectionStyle.FULL_BLEED,
                        Collections.singletonList(pickerRow)));

        GboardPatchesSettingsContract.CommandRow primaryAction =
                new GboardPatchesSettingsContract.CommandRow(
                        buildPrimaryActionTitle(),
                        currentModeShortLabel(),
                        canRestoreNow(),
                        () -> restore(host));

        return new GboardPatchesSettingsContract.Screen(
                getEntryTitle(), "Gboard", getEntryTitle(), null,
                Collections.emptyList(),
                sections,
                GboardPatchesSettingsContract.RefreshPolicy.none(),
                GboardPatchesSettingsContract.PanelStyle.FLAT,
                primaryAction);
    }

    GboardPatchesBackupManager.RestoreMode getRestoreMode() {
        return restoreMode;
    }

    GboardRestorePickerView.PickerMode getPickerMode() {
        return pickerMode;
    }

    Set<String> getSelectedModuleIds() {
        return Collections.unmodifiableSet(selectedModuleIds);
    }

    List<GboardRestorePickerView.ModuleItem> buildModuleItems() {
        List<GboardRestorePickerView.ModuleItem> items = new ArrayList<>();
        if (preview == null) {
            return items;
        }
        for (GboardPatchesBackupManager.ModuleChange module : preview.getModules()) {
            List<GboardRestorePickerView.KeyItem> visibleChanges = new ArrayList<>();
            int added = 0;
            int changed = 0;
            int removed = 0;
            int unchanged = 0;
            for (GboardPatchesBackupManager.KeyChange key : module.getKeys()) {
                if (isTelemetryNoiseKey(key.getKey())) {
                    continue;
                }
                switch (key.getStatus()) {
                    case ADDED -> added++;
                    case CHANGED -> changed++;
                    case REMOVED -> removed++;
                    case UNCHANGED -> {
                        unchanged++;
                        continue;
                    }
                }
                visibleChanges.add(new GboardRestorePickerView.KeyItem(
                        key.getKey(),
                        formatKeyTitle(context, key.getKey()),
                        changeStatus(key.getStatus()),
                        changeValueDetail(key),
                        key.getStatus()));
            }
            items.add(new GboardRestorePickerView.ModuleItem(
                    module.getModuleId(),
                    GboardPatchesBackupManager.localizedModuleName(
                            context, module.getModuleId(), module.getModuleName()),
                    visibleChanges,
                    added,
                    changed,
                    removed,
                    unchanged));
        }
        return items;
    }

    boolean canRestoreNow() {
        if (pickerMode == GboardRestorePickerView.PickerMode.CUSTOM) {
            return countSelectedCustomKeys() > 0;
        }
        if (selectedModuleIds.isEmpty()) {
            return false;
        }
        for (GboardRestorePickerView.ModuleItem item : buildModuleItems()) {
            if (selectedModuleIds.contains(item.moduleId) && item.changeCount() > 0) {
                return true;
            }
        }
        return false;
    }

    private int countSelectedCustomKeys() {
        int total = 0;
        for (GboardRestorePickerView.ModuleItem item : buildModuleItems()) {
            Set<String> keys = selectedKeysByModule.get(item.moduleId);
            if (keys == null || keys.isEmpty()) {
                continue;
            }
            for (GboardRestorePickerView.KeyItem change : item.visibleChanges) {
                if (keys.contains(change.rawKey)) {
                    total++;
                }
            }
        }
        return total;
    }

    private String buildPrimaryActionTitle() {
        if (!canRestoreNow()) {
            return text(R.string.gboard_patches_backup_restore_preview_no_changes);
        }
        int count = pickerMode == GboardRestorePickerView.PickerMode.CUSTOM
                ? countSelectedCustomKeys()
                : selectedModuleIds.size();
        if (count > 0) {
            return text(R.string.gboard_patches_backup_restore_action_count, count);
        }
        return text(R.string.gboard_patches_backup_restore_preview_action);
    }

    private String currentModeShortLabel() {
        return switch (pickerMode) {
            case MERGE -> text(R.string.gboard_patches_backup_mode_merge_short);
            case REPLACE -> text(R.string.gboard_patches_backup_mode_replace_short);
            case CUSTOM -> text(R.string.gboard_patches_backup_mode_custom_short);
        };
    }

    void switchPickerMode(
            GboardPatchesSettingsContract.FeatureHost host,
            GboardRestorePickerView.PickerMode newPickerMode) {
        if (newPickerMode == null || newPickerMode == pickerMode) {
            return;
        }
        GboardPatchesBackupManager.RestoreMode targetBackendMode =
                newPickerMode == GboardRestorePickerView.PickerMode.REPLACE
                        ? GboardPatchesBackupManager.RestoreMode.REPLACE
                        : GboardPatchesBackupManager.RestoreMode.MERGE;
        if (targetBackendMode != restoreMode) {
            GboardPatchesBackupManager.RestorePreview cached = previewCache.get(targetBackendMode);
            if (cached == null) {
                try {
                    cached = GboardPatchesBackupManager.inspectRestore(
                            host.getContext(), json, allModuleIds, targetBackendMode);
                    previewCache.put(targetBackendMode, cached);
                } catch (Throwable failure) {
                    GboardPatchesSettingsContract.showMessage(
                            host, text(R.string.gboard_patches_backup_restore_failed));
                    return;
                }
            }
            restoreMode = targetBackendMode;
            preview = cached;
        }
        pickerMode = newPickerMode;
        if (pickerMode == GboardRestorePickerView.PickerMode.CUSTOM
                && selectedKeysByModule.isEmpty()) {
            initializeCustomKeySelectionFromModules();
        }
        renderPickerAndPrimaryAction(host);
    }

    private void initializeCustomKeySelectionFromModules() {
        selectedKeysByModule.clear();
        for (GboardRestorePickerView.ModuleItem item : buildModuleItems()) {
            if (!selectedModuleIds.contains(item.moduleId)) {
                continue;
            }
            Set<String> keys = new LinkedHashSet<>();
            for (GboardRestorePickerView.KeyItem change : item.visibleChanges) {
                keys.add(change.rawKey);
            }
            if (!keys.isEmpty()) {
                selectedKeysByModule.put(item.moduleId, keys);
            }
        }
    }

    void toggleModuleSelection(GboardPatchesSettingsContract.FeatureHost host, String moduleId) {
        if (moduleId == null) {
            return;
        }
        if (pickerMode == GboardRestorePickerView.PickerMode.CUSTOM) {
            Set<String> existing = selectedKeysByModule.get(moduleId);
            if (existing != null && !existing.isEmpty()) {
                selectedKeysByModule.remove(moduleId);
            } else {
                Set<String> keys = new LinkedHashSet<>();
                for (GboardRestorePickerView.ModuleItem item : buildModuleItems()) {
                    if (moduleId.equals(item.moduleId)) {
                        for (GboardRestorePickerView.KeyItem change : item.visibleChanges) {
                            keys.add(change.rawKey);
                        }
                        break;
                    }
                }
                if (!keys.isEmpty()) {
                    selectedKeysByModule.put(moduleId, keys);
                }
            }
        } else if (!selectedModuleIds.remove(moduleId)) {
            selectedModuleIds.add(moduleId);
        }
        renderPickerAndPrimaryAction(host);
    }

    void toggleKeySelection(
            GboardPatchesSettingsContract.FeatureHost host, String moduleId, String rawKey) {
        if (moduleId == null || rawKey == null) {
            return;
        }
        Set<String> keys = selectedKeysByModule.computeIfAbsent(
                moduleId, id -> new LinkedHashSet<>());
        if (!keys.remove(rawKey)) {
            keys.add(rawKey);
        }
        if (keys.isEmpty()) {
            selectedKeysByModule.remove(moduleId);
        }
        renderPickerAndPrimaryAction(host);
    }

    void setModulesSelected(
            GboardPatchesSettingsContract.FeatureHost host,
            List<String> moduleIds,
            boolean select) {
        if (moduleIds == null) {
            return;
        }
        if (pickerMode == GboardRestorePickerView.PickerMode.CUSTOM) {
            if (!select) {
                for (String moduleId : moduleIds) {
                    selectedKeysByModule.remove(moduleId);
                }
            } else {
                Set<String> targetSet = new HashSet<>(moduleIds);
                for (GboardRestorePickerView.ModuleItem item : buildModuleItems()) {
                    if (!targetSet.contains(item.moduleId)) {
                        continue;
                    }
                    Set<String> keys = new LinkedHashSet<>();
                    for (GboardRestorePickerView.KeyItem change : item.visibleChanges) {
                        keys.add(change.rawKey);
                    }
                    if (!keys.isEmpty()) {
                        selectedKeysByModule.put(item.moduleId, keys);
                    }
                }
            }
        } else if (select) {
            selectedModuleIds.addAll(moduleIds);
        } else {
            selectedModuleIds.removeAll(moduleIds);
        }
        renderPickerAndPrimaryAction(host);
    }

    private void toggleModuleExpanded(
            GboardPatchesSettingsContract.FeatureHost host, String moduleId) {
        if (moduleId == null) {
            return;
        }
        if (!expandedModuleIds.remove(moduleId)) {
            expandedModuleIds.add(moduleId);
        }
        renderPickerAndPrimaryAction(host);
    }

    private void setModulesExpanded(
            GboardPatchesSettingsContract.FeatureHost host,
            List<String> moduleIds,
            boolean expanded) {
        if (moduleIds == null) {
            return;
        }
        if (expanded) {
            expandedModuleIds.addAll(moduleIds);
        } else {
            expandedModuleIds.removeAll(moduleIds);
        }
        renderPickerAndPrimaryAction(host);
    }

    private void renderPickerAndPrimaryAction(GboardPatchesSettingsContract.FeatureHost host) {
        if (activePickerView != null) {
            activePickerView.renderState(
                    pickerMode,
                    buildModuleItems(),
                    selectedModuleIds,
                    selectedKeysByModule,
                    expandedModuleIds,
                    searchQuery);
        }
        GboardPatchesSettingsContract.updatePrimaryAction(
                host,
                buildPrimaryActionTitle(),
                currentModeShortLabel(),
                canRestoreNow());
    }

    private GboardRestorePickerView.Labels buildPickerLabels() {
        return new GboardRestorePickerView.Labels(
                text(R.string.gboard_patches_backup_mode_merge_short),
                text(R.string.gboard_patches_backup_mode_replace_short),
                text(R.string.gboard_patches_backup_mode_custom_short),
                text(R.string.gboard_patches_backup_mode_merge_desc),
                text(R.string.gboard_patches_backup_mode_replace_desc),
                text(R.string.gboard_patches_backup_mode_custom_warning),
                text(R.string.gboard_patches_backup_restore_search_hint),
                text(R.string.gboard_patches_backup_restore_select_all),
                text(R.string.gboard_patches_backup_restore_deselect_all),
                text(R.string.gboard_patches_backup_restore_select_matches),
                text(R.string.gboard_patches_backup_restore_clear_matches),
                text(R.string.gboard_patches_backup_restore_expand_all),
                text(R.string.gboard_patches_backup_restore_collapse_all),
                text(R.string.gboard_patches_backup_restore_module_up_to_date),
                text(R.string.gboard_patches_backup_restore_no_matches),
                text(R.string.gboard_patches_backup_restore_preview_no_changes),
                GboardSettingsText.get(context, R.string.gboard_patches_backup_restore_selected_modules),
                GboardSettingsText.get(context, R.string.gboard_patches_backup_restore_preview_summary),
                GboardSettingsText.get(context, R.string.gboard_patches_backup_restore_preview_module_summary));
    }

    private static boolean isTelemetryNoiseKey(String key) {
        if (key == null || key.isEmpty()) {
            return false;
        }
        return TELEMETRY_NOISE_KEYS.contains(key)
                || key.startsWith("enable_reason_")
                || key.endsWith("_migrated");
    }

    private static String formatKeyTitle(Context context, String rawKey) {
        if (rawKey != null && context != null) {
            Integer resId = KEY_TITLE_RES.get(rawKey);
            if (resId != null) {
                String localized = GboardSettingsText.get(context, resId);
                if (localized != null && !localized.isEmpty()) {
                    return localized;
                }
            }
        }
        if (rawKey == null || rawKey.isEmpty()) {
            return "";
        }
        if (rawKey.startsWith("pack_file:")) {
            return rawKey.substring("pack_file:".length());
        }
        // Keep dictionary ("ru / word"), pinned ("#1 ..."), and locale ("en-US") keys as-is.
        if (rawKey.contains(" / ") || rawKey.startsWith("#") || !rawKey.contains("_")) {
            return rawKey;
        }
        String stripped = rawKey;
        if (stripped.startsWith("pref_key_")) {
            stripped = stripped.substring("pref_key_".length());
        } else if (stripped.startsWith("pref_")) {
            stripped = stripped.substring("pref_".length());
        }
        if (stripped.isEmpty()) {
            return rawKey;
        }
        String spaced = stripped.replace('_', ' ').trim();
        if (spaced.isEmpty()) {
            return rawKey;
        }
        return Character.toUpperCase(spaced.charAt(0)) + spaced.substring(1);
    }

    private String changeValueDetail(GboardPatchesBackupManager.KeyChange key) {
        String rawKey = key.getKey();
        String current = key.getCurrentValue() == null
                ? text(R.string.gboard_patches_backup_restore_preview_absent)
                : formatValueDisplay(context, rawKey, key.getCurrentValue());
        String backup = key.getBackupValue() == null
                ? text(R.string.gboard_patches_backup_restore_preview_absent)
                : formatValueDisplay(context, rawKey, key.getBackupValue());
        return switch (key.getStatus()) {
            case ADDED -> backup;
            case REMOVED -> current;
            case CHANGED, UNCHANGED -> {
                if (current.length() <= 24 && backup.length() <= 24) {
                    yield current + " → " + backup;
                }
                yield text(R.string.gboard_patches_backup_restore_preview_current, current)
                        + "\n" + text(R.string.gboard_patches_backup_restore_preview_backup, backup);
            }
        };
    }

    private static String formatValueDisplay(Context context, String key, String raw) {
        if (raw == null) {
            return "";
        }
        String val = stripTypePrefix(raw).trim();
        if (context != null) {
            if ("true".equals(val)) {
                return GboardSettingsText.get(context, R.string.gboard_backup_value_on);
            }
            if ("false".equals(val)) {
                return GboardSettingsText.get(context, R.string.gboard_backup_value_off);
            }
            if ("custom".equals(val)) {
                return GboardSettingsText.get(context, R.string.gboard_patches_option_custom);
            }
            if ("infinite".equals(val)) {
                return GboardSettingsText.get(context, R.string.gboard_patches_option_infinite);
            }
        }
        if (key != null && key.startsWith("pack_file:")) {
            int approxBytes = Math.max(1, (val.length() * 3) / 4);
            if (approxBytes >= 1024) {
                return String.format(Locale.US, "%.1f KB", approxBytes / 1024.0);
            }
            return approxBytes + " B";
        }
        // Strip float hex representation like "0.03 (0x3cf5c28f)"
        int hexIdx = val.indexOf(" (0x");
        if (hexIdx > 0 && val.endsWith(")")) {
            val = val.substring(0, hexIdx);
        }
        // Extract readable text from pinned clipboard JSON {"t":"...","ts":...,"ty":1}
        if (val.startsWith("{") && val.endsWith("}")) {
            try {
                JSONObject obj = new JSONObject(val);
                if (obj.has("t")) {
                    String clipText = obj.optString("t", "").replace('\n', ' ').trim();
                    if (!clipText.isEmpty()) {
                        return truncate(clipText, MAX_VALUE_CHARS);
                    }
                }
            } catch (Throwable ignored) {
            }
        }
        // Summarize JSON arrays (text shortcuts, recent themes)
        if (val.startsWith("[") && val.endsWith("]")) {
            try {
                JSONArray arr = new JSONArray(val);
                if (arr.length() > 0 && arr.optJSONObject(0) != null) {
                    JSONObject first = arr.optJSONObject(0);
                    if (first.has("s") && first.has("p")) {
                        String sample = first.optString("s") + " → " + first.optString("p").trim();
                        if (arr.length() > 1) {
                            return "(" + arr.length() + ") " + truncate(sample, MAX_VALUE_CHARS - 8);
                        }
                        return truncate(sample, MAX_VALUE_CHARS);
                    }
                    return arr.length() + " items";
                }
            } catch (Throwable ignored) {
            }
        }
        return truncate(val.replace('\n', ' '), MAX_VALUE_CHARS);
    }

    private static String stripTypePrefix(String raw) {
        String[] prefixes = {
                "boolean · ", "int · ", "long · ", "float · ", "string · ", "string_set · "
        };
        for (String prefix : prefixes) {
            if (raw.startsWith(prefix)) {
                return raw.substring(prefix.length());
            }
        }
        return raw;
    }

    private static String truncate(String value, int maxLen) {
        if (value == null || value.length() <= maxLen) {
            return value == null ? "" : value;
        }
        return value.substring(0, Math.max(1, maxLen - 1)).trim() + "…";
    }

    private String changeStatus(GboardPatchesBackupManager.ChangeStatus status) {
        return switch (status) {
            case ADDED -> text(R.string.gboard_patches_backup_restore_preview_added);
            case CHANGED -> text(R.string.gboard_patches_backup_restore_preview_changed);
            case REMOVED -> text(R.string.gboard_patches_backup_restore_preview_removed);
            case UNCHANGED -> text(R.string.gboard_patches_backup_restore_preview_unchanged);
        };
    }

    private void restore(GboardPatchesSettingsContract.FeatureHost host) {
        if (!canRestoreNow()) {
            return;
        }
        try {
            GboardPatchesBackupManager.RestoreResult result;
            if (pickerMode == GboardRestorePickerView.PickerMode.CUSTOM) {
                Map<String, Set<String>> snapshot = new HashMap<>();
                for (Map.Entry<String, Set<String>> entry : selectedKeysByModule.entrySet()) {
                    if (entry.getValue() != null && !entry.getValue().isEmpty()) {
                        snapshot.put(entry.getKey(), new LinkedHashSet<>(entry.getValue()));
                    }
                }
                if (snapshot.isEmpty()) {
                    return;
                }
                result = GboardPatchesBackupManager.restoreBackup(
                        host.getContext(), json, snapshot);
            } else {
                Set<String> targetModules = new LinkedHashSet<>(selectedModuleIds);
                result = GboardPatchesBackupManager.restoreBackup(
                        host.getContext(), json, targetModules, restoreMode);
            }
            previewCache.clear();
            try {
                preview = GboardPatchesBackupManager.inspectRestore(
                        host.getContext(), json, allModuleIds, restoreMode);
                previewCache.put(restoreMode, preview);
            } catch (Throwable ignored) {
                // The restore result remains authoritative if refreshing the preview fails.
            }
            GboardPatchesSettingsContract.openFeature(host,
                    new GboardPatchesRestoreResultFeature(host.getContext(), result));
        } catch (Throwable failure) {
            GboardPatchesSettingsContract.showMessage(host,
                    text(R.string.gboard_patches_backup_restore_failed));
        }
    }

    private String text(int resourceId, Object... args) {
        String value = GboardSettingsText.get(context, resourceId);
        return args.length == 0 ? value : String.format(value, args);
    }
}
