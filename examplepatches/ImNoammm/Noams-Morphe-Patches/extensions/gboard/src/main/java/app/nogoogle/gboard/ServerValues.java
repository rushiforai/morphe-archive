package app.nogoogle.gboard;

import android.util.Log;

import java.util.HashMap;
import java.util.Map;

/**
 * What Google's servers send the original Gboard: how it types, and things they switch on. This Gboard never asks for
 * them, and many of the built-in values are only placeholders: an earlier word, for one, has to get 100 better before it
 * is corrected, which never happens. These are what a fresh Gboard 18.5.4 and 18.8.4 got in December 2026, nearly the
 * same for both. Left out: whatever is for Google's statistics, its servers or its voice typing.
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
            // Emojis that fit the whole sentence, after the two best words. The models are small and run on the phone; Dictionaries
            // downloads them: this one for English, German, French and Italian,
            "enable_semantic_emoji", "true",
            "enable_transformer_expression_engine", "true",
            "transformer_expression_superpacks_manifest_url",
            "https://www.gstatic.com/android/keyboard/modelpack/transformer_expression/2023102013/superpacks_manifest.json",
            "transformer_expression_superpacks_manifest_version", "2023102013",
            "transformer_expression_min_supported_version", "2022052410",
            "transformer_expression_supported_language_tags", "de,en,fr,it",
            // these two for Spanish and Portuguese,
            "enable_concept_prediction_engine", "true",
            "concept_prediction_superpacks_manifest_url",
            "https://www.gstatic.com/android/keyboard/modelpack/transformer_concept/2023011913/superpacks_manifest.json",
            "concept_prediction_superpacks_manifest_version", "2023011913",
            "concept_prediction_supported_language_tags", "en,es,pt",
            "concept_prediction_triggering_threshold", "0.57",
            "concept_prediction_sample_emoji_by_popularity", "true",
            "enable_rule_based_concept_prediction", "true",
            "enable_last_word_rule_based_concept_prediction", "true",
            "enable_suffix_rule_based_concept_prediction", "true",
            "enable_expressive_concept_triggering_engine", "true",
            "expressive_concept_triggering_superpacks_manifest_url",
            "https://www.gstatic.com/android/keyboard/modelpack/expressive_concepts_triggering/2022062400/superpacks_manifest.json",
            "expressive_concept_triggering_superpacks_manifest_version", "2022062400",
            "expressive_concept_triggering_supported_language_tags", "en,es,pt",
            // for sentences up to this long, also after a ? or !, and two emojis side by side at the end
            "semantic_emoji_max_sentence_word_num", "20",
            "expressive_concept_emoji_predictor_max_num_words", "50",
            "emoji_suggestion_punctuation_allowlist", "?,!",
            "enable_handle_emoji_for_expression_candidates", "true",
            "enable_emoji_group_candidate_ui", "true",
            "higher_ranked_emoji_candidates_at_end", "true",
            "enable_emoji_variant_mapping_for_emoji_candidates", "true",
            "ranker_additional_weight_intercept_emoji", "-0.4",
            // An undo button at the end of the suggestions after an automatic correction
            "undo_proactive_auto_correction_cooperative", "true",
            // A tap on an underlined word: its corrections are above the keys, not in Android's popup over the text
            "enable_spell_checker_extension", "true",
            "enable_spellchecker_chips_ui", "true",
            "spellchecker_max_suggestion_count", "3",
            // The emojis or symbols that are open stay so when the phone is turned
            "time_to_restore_keyboard_when_screen_rotating", "1000",
            // While a floating keyboard is dragged, a sign shows where to drop it to get the normal one back
            "enable_floating_dock_hint_v2", "true",
            // An emoticon doesn't break into two lines
            "use_non_breaking_emoticon", "true",
            // Emojis found by the search have the mark for other skin tones too
            "enable_variants_indicator_in_emoji_search_result", "true",
            "enable_variants_indicator_in_emoji_search_filter_view", "true",
            // A physical keyboard: autocorrect not only in American English, a capital letter at the start of a sentence, and a
            // sign at the cursor for Caps Lock and a new language
            "enable_pk_auto_correction_locales",
            "en-AU,en-CA,en-GB,en-US,de,es-ES,es-MX,es-US,fr,it,pl,pt-BR,pt-PT",
            "enable_auto_capitalization_on_pk", "true",
            "enable_pk_indicator", "true",
            // The toolbar for writing with a stylus, which Android 15 and up has anyway
            "enable_stylus_widget", "true",
            // Arabic with Latin letters ("abc"), and a key for symbols that is always there on Japanese QWERTY
            "layout_ar_transliteration", "true",
            "ja_qwerty_enable_always_symbol_key", "true",
            // Android's Linux terminal and a few other apps get no suggestions where they say they don't want any
            "apps_to_respect_type_text_flag_no_suggestions",
            "com.google.android.apps.searchlite,com.duolingo.devel,com.google.android.virtualization.terminal,"
                    + "com.android.virtualization.terminal",
            // Less memory for the pictures of GIFs and stickers: 0.9 times what the screen takes, not 3 times
            "glide_memory_cache_screens", "0.6",
            "glide_bitmap_pool_screens", "0.3",
            // Android 15 and up: the keyboard fills the screen's width next to a camera cutout too
            "auto_edge_to_edge_keyboard", "true",
            "edge_to_edge_app_list", "-com.android.chrome",
            // The toolbar's menu also has resize, undo, language, emoji and, in landscape, split. The servers send another
            // order; here the new ones come last, so nobody's toolbar changes.
            "access_points_order", "search;sticker;gif_search;clipboard;settings;theme_setting;one_handed;textediting;"
                    + "share;translate;floating_keyboard;keyboard_resize;undo;language_switcher;smiley;split",
            // Emoji Kitchen's own page: how it opens and searches, and its list, which EmojiKitchen downloads
            "enable_transition_between_emoji_and_emoji_kitchen_browse", "true",
            "enable_play_emoji_kitchen_mix_animation", "true",
            "emoji_kitchen_sticker_share_confirmation_app_restriction", "*",
            "supported_languages_for_emoji_kitchen_search_in_browse", "*",
            "disable_refresh_in_result_page_emoji_kitchen_browse_search", "true",
            "emoji_kitchen_search_result_ordering_strategy", "2",
            "is_emoji_kitchen_search_result_ranking_required", "true",
            "max_keyword_count_from_emoji_search_for_emoji_kitchen_search", "6",
            "max_keyword_count_from_mixed_emojis_for_emoji_kitchen_search", "300",
            "max_total_keyword_count_for_emoji_kitchen_search", "300",
            "emoji_kitchen_mdd_data_file_group",
            "0a12656d6f6a695f6b69746368656e5f6461746112df01126368747470733a2f2f7777772e677374617469632e636f6d"
                    + "2f616e64726f69642f6b6579626f6172642f6d6f64656c7061636b2f656d6f6a695f6b69746368656e2f323032363131"
                    + "313332302f6b6579776f72645f616c6c6f776c697374732e7a6c69622097452a28393032333036646566323964383664"
                    + "346566633463616565363530376635616237393965633365383a156b6579776f72645f616c6c6f776c697374732e7062"
                    + "5a040a020a00722837303136323236353662323061666639323233663236326337336262663138343661333962396137"
                    + "78008001d71b12cf01125b68747470733a2f2f7777772e677374617469632e636f6d2f616e64726f69642f6b6579626f"
                    + "6172642f6d6f64656c7061636b2f656d6f6a695f6b69746368656e2f323032363131313332302f656b5f6d617070696e"
                    + "672e7a6c69622096462a2832393233333938386634363034303565663565353662383063363465323965303065333661"
                    + "3966333a0d656b5f6d617070696e672e70625a040a020a00722830323433623731363132313164333964656261643231"
                    + "31383534363839643738373834383933333678008001e91712cd01125b68747470733a2f2f7777772e67737461746963"
                    + "2e636f6d2f616e64726f69642f6b6579626f6172642f6d6f64656c7061636b2f656d6f6a695f6b69746368656e2f3230"
                    + "32363131313332302f656b5f64625f696e666f2e7a6c696220082a283137663739616163646431346630626330363465"
                    + "31393838313735663330653538663063613534393a0d656b5f64625f696e666f2e70625a040a020a0072283161383537"
                    + "6534383137366135326561393966306436356236646661633334386463336631393037780080011012af01125e687474"
                    + "70733a2f2f7777772e677374617469632e636f6d2f616e64726f69642f6b6579626f6172642f6d6f64656c7061636b2f"
                    + "656d6f6a695f6b69746368656e2f323032363131313332302f656d6f6a695f6b69746368656e2e7a6c6962208080d506"
                    + "2a28383737626165333037323732633131663330613961326661333135373433333933623033663631633a10656d6f6a"
                    + "695f6b69746368656e2e646262040a020a0078008001f29acf011880c60a50d88290c607",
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

    /** What it sends Gboard 18.5.4 instead, which reads an older version of Emoji Kitchen's database. */
    private static final String[] VALUES_18_5 = {
            "use_replace_text_api_in_webview_apps", "",
            "use_replace_text_api_in_webview_apps_min_version", "0",
            "emoji_kitchen_mdd_data_file_group",
            "0a12656d6f6a695f6b69746368656e5f6461746112df01126368747470733a2f2f7777772e677374617469632e636f6d"
                    + "2f616e64726f69642f6b6579626f6172642f6d6f64656c7061636b2f656d6f6a695f6b69746368656e2f323032363131"
                    + "313331392f6b6579776f72645f616c6c6f776c697374732e7a6c69622097452a28393032333036646566323964383664"
                    + "346566633463616565363530376635616237393965633365383a156b6579776f72645f616c6c6f776c697374732e7062"
                    + "5a040a020a00722837303136323236353662323061666639323233663236326337336262663138343661333962396137"
                    + "78008001d71b12cf01125b68747470733a2f2f7777772e677374617469632e636f6d2f616e64726f69642f6b6579626f"
                    + "6172642f6d6f64656c7061636b2f656d6f6a695f6b69746368656e2f323032363131313331392f656b5f6d617070696e"
                    + "672e7a6c69622096462a2863323363366636333036373637366261373137376339313166663633393439353232646564"
                    + "6439333a0d656b5f6d617070696e672e70625a040a020a00722830366164363930633531366530366333663039376661"
                    + "63373334666462636330623134393636643878008001931812cd01125b68747470733a2f2f7777772e67737461746963"
                    + "2e636f6d2f616e64726f69642f6b6579626f6172642f6d6f64656c7061636b2f656d6f6a695f6b69746368656e2f3230"
                    + "32363131313331392f656b5f64625f696e666f2e7a6c696220082a286439326364333564663934623435393132363137"
                    + "66343431326335376534316135303365386139323a0d656b5f64625f696e666f2e70625a040a020a0072286637646665"
                    + "6634383739653963393466633535656232623064366461656238383164343732633266780080011012af01125e687474"
                    + "70733a2f2f7777772e677374617469632e636f6d2f616e64726f69642f6b6579626f6172642f6d6f64656c7061636b2f"
                    + "656d6f6a695f6b69746368656e2f323032363131313331392f656d6f6a695f6b69746368656e2e7a6c69622080c0d206"
                    + "2a28373339366266346266333763386266653931663737633732666531396363316237356233353236363a10656d6f6a"
                    + "695f6b69746368656e2e646262040a020a0078008001c2bbca011880c60a50d78290c607",
    };

    private static Map<String, String> byName;

    private ServerValues() {
    }

    /** The version of Emoji Kitchen's database that this Gboard reads: 2 in 18.5.4, 3 in 18.8.4. The patch puts it in. */
    private static int kitchenDatabase() {
        return 3;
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

    /** The same for a switch whose default is in Gboard's resources. */
    public static boolean of(String flag, boolean builtIn) {
        return (Boolean) of(flag, (Object) builtIn);
    }

    private static synchronized Map<String, String> byName() {
        if (byName == null) {
            byName = new HashMap<>();
            for (int i = 0; i < VALUES.length; i += 2) byName.put(VALUES[i], VALUES[i + 1]);
            if (kitchenDatabase() == 2) {
                for (int i = 0; i < VALUES_18_5.length; i += 2) byName.put(VALUES_18_5[i], VALUES_18_5[i + 1]);
            }
        }
        return byName;
    }

    private static byte[] bytes(String hex) {
        byte[] b = new byte[hex.length() / 2];
        for (int i = 0; i < b.length; i++) b[i] = (byte) Integer.parseInt(hex.substring(2 * i, 2 * i + 2), 16);
        return b;
    }
}
