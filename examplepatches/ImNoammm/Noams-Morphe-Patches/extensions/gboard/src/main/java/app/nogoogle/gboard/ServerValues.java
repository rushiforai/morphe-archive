package app.nogoogle.gboard;

import android.util.Log;

import java.util.HashMap;
import java.util.Map;

/**
 * What Google's servers send the original Gboard: how it types, and things they switch on. This Gboard never asks for
 * them, and many of the built-in values are only placeholders: an earlier word, for one, has to get 100 better before it
 * is corrected, which never happens. These are what a fresh Gboard 18.5.4 and 18.8.4 got in December 2026, the same for
 * both. Left out: whatever is for Google's statistics, its servers or its voice typing.
 */
@SuppressWarnings("unused")
public final class ServerValues {
    /** Flag name, value; a byte array's value is in hex. */
    private static final String[] VALUES = {
            // Swiped words: how close to its letters a swipe has to pass, and when a tap becomes a swipe
            "gesture_spatial_score_scale_decay_mode", "5",
            "gesture_spatial_score_scale_decay_base", "0.8",
            "gesture_spatial_score_scale_decay_ratio", "1.0",
            "gesture_first_key_align_score_scale", "1.5",
            "gesture_worst_align_score", "-7.0",
            "gesture_key_error_sigma", "0.7",
            "gesture_distance_threshold", "2.0",
            "gesture_start_non_char_key_allowance_zone_size_mm", "100.0",
            "min_gesture_distance_threshold", "2.0",
            "min_gesture_time_threshold", "150",
            "min_tap_gesture_interval", "300",
            "enable_settle_gesture_end_before_reset", "true",
            // Taps: how far from a key's middle a finger lands
            "tap_beam_adjustment", "3.0",
            "tap_key_error_sigma_mean", "0.23",
            "tap_key_error_sigma_var", "2.0",
            "tap_spatial_rescore_params", "48045801",
            "key_gaussian_width_multiplier", "1.1",
            "key_gaussian_height_multiplier", "0.3",
            "key_edge_distance_threshold", "0.05",
            "language_kernel_param", "0.25",
            "normalize_key_distance", "true",
            "enable_merge_dup_key_score", "true",
            "repeat_key_max_time_delta", "100",
            // A tap that lands on the key next to the one the word needs, even on the emoji or language key
            "enable_triggering_model", "true",
            "enable_tflite_triggering_model", "true",
            "enable_tflite_triggering_model_on_all_keys", "true",
            "key_correction_tflite_model_superpacks_manifest_url",
            "https://www.gstatic.com/android/keyboard/kc_triggering_model/superpacks-manifest-20240423_102657.json",
            "key_correction_tflite_model_superpacks_manifest_version", "2024052201",
            "tflite_model_feature_num", "10",
            "neural_kc_model_params", "3001",
            "kc_trigger_threshold", "0.5",
            "kc_history_sample_size", "15",
            "kc_keycenter_offset_weight", "0.7",
            "key_correction_speed_limit_millis", "2000",
            "search_radius_weight", "0.2",
            "num_of_first_key_correction_predictions", "100",
            "min_lm_score_for_first_key", "0.15",
            "max_lm_score_for_tapped_first_key", "0.005",
            "min_lm_score_for_best_key_consideration", "0.005",
            "min_lm_score_for_tapped_key_on_suggestion_bar", "0.2",
            "max_time_interval_for_tapped_key_on_suggestion_bar", "500",
            "default_lm_score_for_emoji_key", "2.0E-13",
            "default_lm_score_for_globe_key", "2.0E-13",
            "enable_emoji_mistap", "true",
            "check_time_before_populate_kc", "true",
            "populate_preemptive_next_key_predictions", "true",
            "predict_next_keys_with_sentence_piece_lm", "true",
            // An earlier word that the next ones show to be wrong ("I an going"), and swapped letters and spaces
            "post_correction_min_lm_score_improvement", "9.0",
            "post_correction_min_improvement_for_nontrivial", "2.0",
            "post_correction_language_score_threshold_offset", "-8.0",
            "post_correction_language_score_threshold_slope", "-4.0",
            "trivial_post_correction_language_score_threshold_offset", "-12.0",
            "trivial_post_correction_language_score_threshold_slope", "-4.0",
            "reject_nontrivial_postcorrections", "false",
            "ignore_post_correction_for_single_letter_word", "true",
            "add_literal_hypothesis_for_post_correction", "true",
            "postcorrect_autocorrections_score_boost", "1.0",
            "enable_space_transposition_post_correction", "true",
            // The next words
            "prediction_branching_limit", "1",
            "ignore_word_separators_for_prediction_context", "false",
            "multiword_candidate_language_tags", "en-US",
            "threshold_for_candidates_from_user_history", "-1.05",
            "threshold_for_single_word_predictions", "-0.867",
            "nwp_local_one_step_threshold", "-1.25",
            "nwp_threshold_for_two_words_predictions", "-1.6",
            "nwp_threshold_for_three_or_more_words_predictions", "-1.6",
            "nwp_threshold_for_two_words_completions", "-0.52",
            "nwp_threshold_for_three_or_more_words_completions", "-0.52",
            "nwp_hour_of_the_day_interval", "1",
            // Smart Compose, while its switch is on
            "enable_multiword_predictions_as_inline_from_crank_cifg", "true",
            "enable_multiword_suggestions_as_inline_from_crank_cifg", "true",
            "enable_inline_suggestions_with_ac_from_crank_cifg", "true",
            // Grammar check: the current models, for four languages
            "grammar_checker_manifest_uri",
            "https://www.gstatic.com/android/keyboard/spell_checker/prod/2026101600/metadata_cpu_2026101600.json",
            "grammar_checker_use_grammar_checker_manager", "true",
            "grammar_checker_min_sentence_length", "3",
            // Where the newest dictionaries, emoji words and models are, for Dictionaries in No-Google settings → Downloads
            "delight_metadata_uri", "https://www.gstatic.com/android/keyboard/dictionarypack/2026102122/metadata.json",
            "delight_latest_metadata_version", "2026111801",
            "hmm_superpacks_manifest_url",
            "https://www.gstatic.com/android/keyboard/hmmpack/2026010706/metadata_2026010706.json",
            "hmm_superpacks_manifest_version", "2026120901",
            "emoji_superpacks_manifest_url",
            "https://www.gstatic.com/android/keyboard/modelpack/emoji/20260203200248/superpacks_manifest.zip",
            "emoji_superpacks_manifest_version", "2026020320",
            "lang_id_superpacks_manifest_uri",
            "https://www.gstatic.com/android/keyboard/langid/20230119/superpacks_manifest.json",
            "lang_id_manifest_version", "20230119",
            "nwp_superpacks_manifest_uri",
            "https://www.gstatic.com/android/keyboard/next_word_predictor/prod/superpacks-manifest-20230719_210421.json",
            "nwp_manifest_version", "20240611",
            "nwp_min_supported_version", "20190717",
            // The engine itself
            "enable_neural_otf_rescoring", "true",
            "crank_engine_timeout_millis", "100",
            "crank_ranker_supported_language_tags", "de,en,es,fr,it,pt",
            "enable_crank_for_primary_locale_in_multilingual", "true",
            "populate_lm_scores_for_top_k_candidates", "5",
            "populate_sentencepiece_lm_score", "true",
            "apply_early_literal_sentence_piece_lm_predictions", "true",
            "parser_support_multiple_words_span", "true",
            "strip_left_context_trailing_whitespace_for_last_punctuation", "true",
            "force_reset_streaming_after_no_states", "true",
            "preserve_context_in_dynamic_lm_compute_history", "true",
            "keep_dynamic_lm_settings_on_reload", "true",
            // Two languages at once
            "adaptive_language_switching_cost_scale", "0.5",
            "ngram_language_switching_num_words_used", "2",
            // How much of the text around the cursor is read
            "max_chars_to_read_before_and_after_cursor", "600",
            "pruning_max_chars_to_read_before_or_after_cursor", "600",
            "pruning_num_chars_to_trigger_pruning", "1200",
            // Emojis for a word: two, and after the space too
            "enable_emoji_suggestion_from_top_candidate", "true",
            "enable_ngram_emoji_shortcuts_by_spans", "true",
            "enable_predictions_from_emoji_shortcuts", "true",
            "max_emoji_shortcut_candidates", "2",
            "retain_emoji_shortcut_candidates_on_selection", "true",
            "secondary_emoji_shortcut_candidates_score", "-25.0",
            // Autocorrect with a physical keyboard, not only in American English
            "enable_pk_auto_correction_locales",
            "en-AU,en-CA,en-GB,en-US,de,es-ES,es-MX,es-US,fr,it,pl,pt-BR,pt-PT",
            // Android 15 and up: the keyboard fills the screen's width next to a camera cutout too
            "auto_edge_to_edge_keyboard", "true",
            "edge_to_edge_app_list", "-com.android.chrome",
            // The toolbar's menu also has resize, undo, language, emoji and, in landscape, split. The servers send another
            // order; here the new ones come last, so nobody's toolbar changes.
            "access_points_order", "search;sticker;gif_search;clipboard;settings;theme_setting;one_handed;textediting;"
                    + "share;translate;floating_keyboard;keyboard_resize;undo;language_switcher;smiley;split",
            // Tablets and foldables: the settings in two panes
            "enable_settings_two_pane_display", "true",
            // A menu next to each language that moves it up or down
            "enable_language_order_menu", "true",
            // Apps where words are replaced the older way, or where the keyboard never floats by itself
            "use_replace_text_api_in_apps", "-com.google.android.apps.docs*,-com.microsoft.office*,-com.whatsapp*",
            "use_replace_text_api_in_webview_apps", "*",
            "use_replace_text_api_in_webview_apps_min_version", "755905999",
            "support_auto_float_in_landscape_in_apps", "-com.android.systemui",
            // The language key after a letter (KeyboardExtras can make it work at once)
            "globe_key_ignore_time_interval", "300",
    };

    private static Map<String, String> byName;

    private ServerValues() {
    }

    /** Patched in where Gboard creates a flag: the value it has until something else sets it. */
    public static Object of(String flag, Object builtIn) {
        String value = byName().get(flag);
        if (value == null) return builtIn;
        if (builtIn instanceof Boolean) return Boolean.valueOf(value);
        if (builtIn instanceof Long) return Long.valueOf(value);
        if (builtIn instanceof Double) return Double.valueOf(value);
        if (builtIn instanceof String) return value;
        if (builtIn instanceof byte[]) return bytes(value);
        Log.w("NoGoogleValues", flag + " has another type now");
        return builtIn;
    }

    private static synchronized Map<String, String> byName() {
        if (byName == null) {
            byName = new HashMap<>();
            for (int i = 0; i < VALUES.length; i += 2) byName.put(VALUES[i], VALUES[i + 1]);
        }
        return byName;
    }

    private static byte[] bytes(String hex) {
        byte[] b = new byte[hex.length() / 2];
        for (int i = 0; i < b.length; i++) b[i] = (byte) Integer.parseInt(hex.substring(2 * i, 2 * i + 2), 16);
        return b;
    }
}
