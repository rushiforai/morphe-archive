// extensions/gboard/src/main/java/app/zaxor/extension/gboard/GboardFlagEngine.java
// Java / Android API 26+ / Dynamic zero-R8 Phenotype Flag Engine with strict type preservation & O(1) lookup

package app.zaxor.extension.gboard;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicLong;

@SuppressWarnings("unused")
public final class GboardFlagEngine {

    private static final AtomicLong TOTAL_INTERCEPTS = new AtomicLong(0L);
    private static final AtomicLong TOTAL_OVERRIDES = new AtomicLong(0L);
    private static final Map<String, AtomicLong> FLAG_HITS = new ConcurrentHashMap<>();

    private GboardFlagEngine() {
    }

    /**
     * Single unified intercept hook called from Gboard's Flag value getter (e.g. Lomn;->g()Ljava/lang/Object;).
     * Strictly preserves the stock value's runtime type (Boolean / Long / Double / String) so ClassCastException
     * is impossible even if Google changes a flag's schema across versions.
     */
    public static Object interceptFlag(String flagName, Object stockValue) {
        if (flagName == null || stockValue == null) {
            return stockValue;
        }
        try {
            TOTAL_INTERCEPTS.incrementAndGet();
            if (GboardSettings.isMasterPaused() || GboardLogger.isSafeModeActive()) {
                return stockValue;
            }
            Object override = computeOverride(flagName, stockValue);
            if (override != null && stockValue.getClass().isInstance(override)) {
                TOTAL_OVERRIDES.incrementAndGet();
                FLAG_HITS.computeIfAbsent(flagName, k -> new AtomicLong(0L)).incrementAndGet();
                return override;
            }
        } catch (Throwable ignored) {
        }
        return stockValue;
    }

    private static Object computeOverride(String flag, Object stockValue) {
        if (stockValue instanceof Boolean) {
            return computeBooleanOverride(flag);
        }
        if (stockValue instanceof Long) {
            return computeLongOverride(flag);
        }
        if (stockValue instanceof String) {
            return computeStringOverride(flag);
        }
        return null;
    }

    private static Boolean computeBooleanOverride(String flag) {
        switch (flag) {
            // 1. Grammar Checker & Smart Compose
            case "enable_grammar_checker":
            case "enable_inline_suggestions_on_client_side":
            case "grammar_checker_use_grammar_checker_manager":
                return GboardSettings.isFeatureActive(GboardPatchFeature.GRAMMAR_CHECKER) ? Boolean.TRUE : null;

            // 2. 2D Cursor Trackpad & Lock Mode
            case "free_cursor":
            case "free_cursor_lock_mode":
            case "free_cursor_trackpadlike":
                return GboardSettings.isFeatureActive(GboardPatchFeature.CURSOR_TRACKPAD) ? Boolean.TRUE : null;

            // 3. Dismiss Proactive Suggestions (X button)
            case "enable_close_proactive_suggestions_access_point":
                return GboardSettings.isFeatureActive(GboardPatchFeature.CLOSE_PROACTIVE_SUGGESTIONS) ? Boolean.TRUE : null;

            // 4. Quick Insert / Super Insert (opt-in)
            case "super_insert":
            case "super_insert_vk":
                return GboardSettings.isFeatureActive(GboardPatchFeature.QUICK_SUPER_INSERT) ? Boolean.TRUE : null;

            // 5. Device Intelligence & Email Completion
            case "enable_device_intelligence":
            case "enable_email_provider_completion":
                return GboardSettings.isFeatureActive(GboardPatchFeature.DEVICE_INTELLIGENCE) ? Boolean.TRUE : null;

            // 6. AI Writing Tools & Stylization (strictly opt-in; never force enable_on_device_proofread on startup!)
            case "writing_tools":
            case "writing_helper":
            case "writing_helper_on_selected_text":
            case "writing_helper_enable_text_stylization_internal":
            case "enable_writing_tools_cooperative_mode":
            case "enable_writing_tools_voice_commands":
            case "writing_tools_enable_hybrid":
            case "enable_nga_lab_modeless_smartedit":
                return GboardSettings.isFeatureActive(GboardPatchFeature.AI_WRITING_TOOLS) ? Boolean.TRUE : null;

            // 7. OCR Scan Text (opt-in)
            case "enable_ocr":
            case "config_ocr":
                return GboardSettings.isFeatureActive(GboardPatchFeature.OCR_SCAN_TEXT) ? Boolean.TRUE : null;

            // 8. Agentic Dictation & Rambler Toolbar (opt-in)
            case "enable_agentic_dictation":
            case "enable_rambler_al_toolbar":
            case "enable_rambler_toolbar_at_cursor_position":
            case "enable_rambler_al_toolbar_overflow_menu":
            case "show_rambler_dict_settings":
            case "enable_jetson_in_toolbar":
                return GboardSettings.isFeatureActive(GboardPatchFeature.RAMBLER_AGENTIC_DICTATION) ? Boolean.TRUE : null;

            // 9. Bluetooth Mic & Advanced Voice
            case "enable_use_bluetooth_setting":
            case "enable_soda_longform_experiment":
            case "enable_advanced_features_in_consolidated_sd_stack":
            case "handle_fallback_inside_sd_stack":
                return GboardSettings.isFeatureActive(GboardPatchFeature.ADVANCED_VOICE_BLUETOOTH) ? Boolean.TRUE : null;

            // 10. Redesigned Access Points Menu (Panel V2)
            case "enable_access_points_menu_redesign":
                return GboardSettings.isFeatureActive(GboardPatchFeature.ACCESS_POINTS_REDESIGN) ? Boolean.TRUE : null;

            // 11. Key Border Shapes & Pill Keys
            case "more_pill_keys":
                return GboardSettings.isFeatureActive(GboardPatchFeature.KEY_BORDER_SHAPES) ? Boolean.TRUE : null;

            // 12. Expressive Settings & UI Polish
            case "is_expressive_design_enabled":
            case "enable_accessibility_layout":
                return GboardSettings.isFeatureActive(GboardPatchFeature.EXPRESSIVE_UI_LAYOUT) ? Boolean.TRUE : null;

            // 13. Quick Paste Direct System Clipboard
            case "enable_system_clipboard_direct_paste_for_quick_paste":
                return GboardSettings.isFeatureActive(GboardPatchFeature.CLIPBOARD_QUICK_PASTE_INCOGNITO) ? Boolean.TRUE : null;

            // 14. Wave V: Disable AI Proofread & Rewrite Promo Nags
            case "enable_proofread_promo_nags":
            case "enable_writing_tools_promo_tooltip":
            case "enable_on_device_proofread_promo":
            case "show_magic_rewrite_promo":
            case "enable_proofread_onboarding_banner":
                return GboardSettings.isFeatureActive(GboardPatchFeature.DISABLE_AI_PROOFREAD_NAGS) ? Boolean.FALSE : null;

            // 15. Wave V: Compact Suggestion Strip Density
            case "enable_compact_suggestion_strip":
                return GboardSettings.isFeatureActive(GboardPatchFeature.COMPACT_SUGGESTION_STRIP) ? Boolean.TRUE : null;

            // 16. Wave V: High-Contrast Long-Press Symbol Hints
            case "enable_high_contrast_popup_hints":
                return GboardSettings.isFeatureActive(GboardPatchFeature.HIGH_CONTRAST_LONGPRESS_HINTS) ? Boolean.TRUE : null;

            // 17. Wave V: Hide Floating Sticker & Emoji Promo Badges
            case "enable_emoji_kitchen_promo_badge":
            case "enable_sticker_promo_banner":
            case "show_bitmoji_promo_chip":
            case "enable_floating_emoji_promo":
                return GboardSettings.isFeatureActive(GboardPatchFeature.HIDE_STICKER_EMOJI_PROMOS) ? Boolean.FALSE : null;

            // 18. Wave V: Block Voice-Typing Feedback Telemetry Prompts
            case "enable_voice_feedback_prompt":
            case "enable_voice_donation_banner":
            case "enable_dictation_survey_telemetry":
            case "voice_feedback_hats_enabled":
                return GboardSettings.isFeatureActive(GboardPatchFeature.BLOCK_VOICE_FEEDBACK_TELEMETRY) ? Boolean.FALSE : null;

            // 19. Wave V: Persist Landscape Split-Keyboard Preference
            case "enable_split_keyboard_landscape_persist":
                return GboardSettings.isFeatureActive(GboardPatchFeature.LANDSCAPE_SPLIT_PREF_GUARD) ? Boolean.TRUE : null;

            default:
                return null;
        }
    }

    private static Long computeLongOverride(String flag) {
        switch (flag) {
            case "config_max_access_points":
            case "config_default_access_points_num_on_bar":
                if (GboardSettings.isFeatureActive(GboardPatchFeature.CUSTOM_TOOLBAR_ITEM_COUNT)) {
                    return (long) GboardSettings.getToolbarItemCount();
                }
                return null;

            case "text_clip_item_char_limit":
                if (GboardSettings.isFeatureActive(GboardPatchFeature.CLIPBOARD_CHAR_LIMIT)) {
                    return GboardSettings.getClipboardCharLimitK() * 1000L;
                }
                return null;

            case "vibration_effect_min_sdk":
                if (GboardSettings.isFeatureActive(GboardPatchFeature.MODERN_KEYPRESS_HAPTICS)) {
                    return 26L;
                }
                return null;

            case "suggestion_strip_height_dp":
                if (GboardSettings.isFeatureActive(GboardPatchFeature.COMPACT_SUGGESTION_STRIP)) {
                    return (long) GboardWaveVHelpers.getCompactStripHeightDp();
                }
                return null;

            case "gif_cache_max_size_mb":
                if (GboardSettings.isFeatureActive(GboardPatchFeature.GIF_STICKER_CACHE_CAP)) {
                    return (long) GboardWaveVHelpers.getGifStickerCacheCapMb();
                }
                return null;

            default:
                return null;
        }
    }

    private static String computeStringOverride(String flag) {
        switch (flag) {
            case "enabled_ocr_language_tags":
                if (GboardSettings.isFeatureActive(GboardPatchFeature.OCR_SCAN_TEXT)) {
                    return "*";
                }
                return null;
            case "writing_helper_supported_language_tags":
                if (GboardSettings.isFeatureActive(GboardPatchFeature.AI_WRITING_TOOLS)) {
                    return "*";
                }
                return null;
            default:
                return null;
        }
    }

    public static long getTotalIntercepts() {
        return TOTAL_INTERCEPTS.get();
    }

    public static long getTotalOverrides() {
        return TOTAL_OVERRIDES.get();
    }

    public static Map<String, AtomicLong> getFlagHits() {
        return FLAG_HITS;
    }

    static void resetStatsForTests() {
        TOTAL_INTERCEPTS.set(0L);
        TOTAL_OVERRIDES.set(0L);
        FLAG_HITS.clear();
    }
}
