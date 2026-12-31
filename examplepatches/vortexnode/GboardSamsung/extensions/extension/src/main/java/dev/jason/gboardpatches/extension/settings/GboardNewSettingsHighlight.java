package dev.jason.gboardpatches.extension.settings;

import android.content.Context;

import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

import dev.jason.gboardpatches.extension.R;

/**
 * Tracks newly added or updated settings so a teal dot appears next to highlighted items and
 * their parent groups until the user explicitly taps "Mark all settings as viewed" or the
 * configured highlight window (0..10 days, default 7) expires.
 */
public final class GboardNewSettingsHighlight {
    static final long MILLIS_PER_DAY = 24L * 60L * 60L * 1000L;

    public static final String ITEM_HIGHLIGHT_NEW_SETTINGS = "highlight_new_settings_v416";
    public static final String ITEM_DISABLE_VOICE_BEEP = "disable_voice_beep_v417";
    public static final String ITEM_CLIPBOARD_CLEAR_ALL = "clipboard_clear_all_v417";
    public static final String ITEM_AMOLED_BLACK = "amoled_black_v425";
    public static final String ITEM_DISABLE_ENTER_ONE_HANDED = "disable_enter_one_handed_v417";
    public static final String ITEM_CLIPBOARD_BACKSPACE = "clipboard_backspace_v418";
    public static final String ITEM_BUY_ME_A_COFFEE = "buy_me_a_coffee_v418";
    public static final String ITEM_WHATSAPP_ENTER_KEY = "whatsapp_enter_key_v419";
    public static final String ITEM_SMOOTH_SUGGESTIONS = "smooth_suggestions_v419";
    public static final String ITEM_TEXT_SHORTCUTS = "text_shortcuts_v419";
    public static final String ITEM_STRIP_SPACE_BEFORE_PUNCT = "strip_space_before_punct_v420";
    public static final String ITEM_KEY_EFFECTS = "key_effects_v420";
    public static final String ITEM_CUSTOM_SOUNDS = "custom_sounds_v420";
    public static final String ITEM_TYPING_STATS = "typing_stats_v421";
    public static final String ITEM_AUTOFILL_TOOLBAR = "autofill_toolbar_v422";
    public static final String ITEM_GITHUB_BADGE = "github_badge_v422";
    public static final String ITEM_TELEGRAM_BADGE = "telegram_badge_v422";
    public static final String ITEM_DISABLE_GIFS_STICKERS = "disable_gifs_stickers_v424";
    public static final String ITEM_SECOND_TOOLBAR = "second_toolbar_v424";
    public static final String ITEM_SPACEBAR_LOGO = "spacebar_logo_v424";
    public static final String ITEM_OCR_SCAN_TEXT = "ocr_scan_text_v424";
    public static final String ITEM_AI_WRITING_TOOLS = "ai_writing_tools_v424";
    public static final String ITEM_RAMBLER_AUTO_STOP = "rambler_auto_stop_v424";
    public static final String ITEM_TEXT_SHORTCUTS_FIX = "text_shortcuts_fix_v424";
    public static final String ITEM_FROSTED_GLASS_FIX = "frosted_glass_fix_v424";

    // v4.25.0 new & updated settings (all highlighted with teal dot)
    public static final String ITEM_LIQUID_GLASS = "liquid_glass_v425";
    public static final String ITEM_TRANSLATE_GLOW = "translate_glow_v425";
    public static final String ITEM_AI_WRITING_TOOLS_V425 = "ai_writing_tools_v425";
    public static final String ITEM_CURSOR_MAGNIFIER_V425 = "cursor_magnifier_v425";
    public static final String ITEM_SHIFT_CASE_V425 = "shift_case_v425";
    public static final String ITEM_CIRCLE_TO_SEARCH_ENTER = "circle_to_search_enter_v425";
    public static final String ITEM_HIDE_LONG_PRESS_ACCENTS = "hide_long_press_accents_v425";
    public static final String ITEM_TOP_ROW_NUMBER_HINTS = "top_row_number_hints_v425";
    public static final String ITEM_SPACEBAR_GESTURES_V425 = "spacebar_gestures_v425";
    public static final String ITEM_FROSTED_GLASS_V425 = "frosted_glass_v425";

    // v4.26.0 new, updated & fixed settings (all highlighted with teal dot)
    public static final String ITEM_ABOUT_V426 = "about_sbrowserx_v426";
    public static final String ITEM_WHATS_NEW_V426 = "whats_new_sbrowserx_v426";
    public static final String ITEM_HISTORY_V426 = "history_sbrowserx_v426";
    public static final String ITEM_LIQUID_GLASS_V426 = "liquid_glass_keys_cafe_v426";
    public static final String ITEM_KEY_EFFECTS_V426 = "key_effects_liquid_glass_v426";
    public static final String ITEM_FAST_ACCESS_BAR_V426 = "fast_access_bar_v426";
    public static final String ITEM_CURSOR_MAGNIFIER_V426 = "cursor_magnifier_near_v426";
    public static final String ITEM_CUSTOM_SOUNDS_V426 = "custom_sounds_hold_delete_v426";
    public static final String ITEM_FROSTED_GLASS_V426 = "frosted_glass_chip_fix_v426";
    public static final String ITEM_TOP_ROW_NUMBER_HINTS_V426 = "top_row_centering_fix_v426";

    // v4.27.0 new, updated, fixed & moved settings (all highlighted with teal dot)
    public static final String ITEM_DIAGNOSTICS_LOG_V427 = "diagnostics_log_v427";
    public static final String ITEM_AMOLED_BLACK_V427 = "amoled_black_keys_cafe_v427";
    public static final String ITEM_LIQUID_GLASS_V427 = "liquid_glass_v427";
    public static final String ITEM_FROSTED_GLASS_V427 = "frosted_glass_v427";
    public static final String ITEM_KEYPRESS_HAPTICS_V427 = "keypress_haptics_v427";
    public static final String ITEM_CUSTOM_SOUNDS_V427 = "custom_sounds_v427";
    public static final String ITEM_SHIFT_CASE_V427 = "shift_case_v427";
    public static final String ITEM_SECOND_TOOLBAR_V427 = "second_toolbar_v427";
    public static final String ITEM_CUSTOM_THEME_V427 = "custom_theme_v427";
    public static final String ITEM_TOP_ROW_NUMBER_HINTS_V427 = "top_row_number_hints_v427";
    public static final String ITEM_TOOLBAR_ROUND_CHIPS_V427 = "toolbar_round_chips_v427";
    public static final String ITEM_ABOUT_V427 = "about_v427";
    public static final String ITEM_WHATS_NEW_V427 = "whats_new_v427";
    public static final String ITEM_HISTORY_V427 = "history_v427";

    // v4.28.0 new, updated, fixed & moved settings (all highlighted with teal dot)
    public static final String ITEM_SYMBOL_FOOTER_V428 = "symbol_footer_v428";
    public static final String ITEM_LANGUAGE_SPACEBAR_V428 = "language_spacebar_v428";
    public static final String ITEM_BACKUP_RESTORE_V428 = "backup_restore_v428";
    public static final String ITEM_CLIPBOARD_V428 = "clipboard_v428";
    public static final String ITEM_AMOLED_BLACK_V428 = "amoled_black_v428";
    public static final String ITEM_KEY_EFFECTS_V428 = "key_effects_v428";
    public static final String ITEM_TEXT_SHORTCUTS_V428 = "text_shortcuts_v428";
    public static final String ITEM_SECOND_TOOLBAR_V428 = "second_toolbar_v428";
    public static final String ITEM_SPLIT_KEYBOARD_V428 = "split_keyboard_v428";
    public static final String ITEM_ABOUT_V428 = "about_v428";
    public static final String ITEM_WHATS_NEW_V428 = "whats_new_v428";
    public static final String ITEM_HISTORY_V428 = "history_v428";

    public static final class Item {
        public final String id;
        public final String featureClassName;
        public final String introducedVersion;
        public final int rowTitleResId;

        public Item(String id, String featureClassName, String introducedVersion, int rowTitleResId) {
            this.id = id;
            this.featureClassName = featureClassName;
            this.introducedVersion = introducedVersion;
            this.rowTitleResId = rowTitleResId;
        }
    }

    private static final List<Item> ITEMS = Collections.unmodifiableList(List.of(
            new Item(
                    ITEM_HIGHLIGHT_NEW_SETTINGS,
                    GboardMoreSettingsGroupFeature.class.getName(),
                    "4.16.0",
                    R.string.gboard_patches_highlight_new_settings_title),
            new Item(
                    ITEM_DISABLE_VOICE_BEEP,
                    "dev.jason.gboardpatches.extension.advancedvoice.GboardAdvancedVoiceSettingsFeature",
                    "4.17.0",
                    R.string.gboard_patches_advanced_voice_disable_beep_title),
            new Item(
                    ITEM_CLIPBOARD_CLEAR_ALL,
                    "dev.jason.gboardpatches.extension.clipboard.GboardClipboardSettingsFeature",
                    "4.17.0",
                    R.string.gboard_patches_clipboard_clear_all_button_title),
            new Item(
                    ITEM_AMOLED_BLACK,
                    "dev.jason.gboardpatches.extension.frostedglass.GboardAmoledBlackSettingsFeature",
                    "4.25.0",
                    0),
            new Item(
                    ITEM_DISABLE_ENTER_ONE_HANDED,
                    "dev.jason.gboardpatches.extension.longpressquickactions.GboardDisableEnterOneHandedSettingsFeature",
                    "4.17.0",
                    0),
            new Item(
                    ITEM_CLIPBOARD_BACKSPACE,
                    "dev.jason.gboardpatches.extension.clipboard.GboardClipboardSettingsFeature",
                    "4.18.0",
                    R.string.gboard_patches_clipboard_backspace_button_title),
            new Item(
                    ITEM_BUY_ME_A_COFFEE,
                    GboardSupportCoffeeFeature.class.getName(),
                    "4.18.0",
                    0),
            new Item(
                    ITEM_WHATSAPP_ENTER_KEY,
                    "dev.jason.gboardpatches.extension.longpressquickactions.GboardWhatsAppEnterSettingsFeature",
                    "4.19.0",
                    0),
            new Item(
                    ITEM_SMOOTH_SUGGESTIONS,
                    "dev.jason.gboardpatches.extension.toolbarroundchips.GboardSmoothSuggestionsSettingsFeature",
                    "4.19.0",
                    0),
            new Item(
                    ITEM_TEXT_SHORTCUTS,
                    "dev.jason.gboardpatches.extension.textshortcuts.GboardTextShortcutsSettingsFeature",
                    "4.19.0",
                    R.string.gboard_text_shortcuts_enable_title),
            new Item(
                    ITEM_STRIP_SPACE_BEFORE_PUNCT,
                    "dev.jason.gboardpatches.extension.longpressquickactions.GboardPunctuationSpaceSettingsFeature",
                    "4.20.0",
                    0),
            new Item(
                    ITEM_KEY_EFFECTS,
                    "dev.jason.gboardpatches.extension.keyeffects.GboardKeyEffectsSettingsFeature",
                    "4.20.0",
                    0),
            new Item(
                    ITEM_CUSTOM_SOUNDS,
                    "dev.jason.gboardpatches.extension.keyeffects.GboardCustomSoundsSettingsFeature",
                    "4.20.0",
                    0),
            new Item(
                    ITEM_TYPING_STATS,
                    "dev.jason.gboardpatches.extension.typingstats.GboardTypingStatsSettingsFeature",
                    "4.21.0",
                    0),
            new Item(
                    ITEM_AUTOFILL_TOOLBAR,
                    "dev.jason.gboardpatches.extension.autofill.GboardAutofillSettingsFeature",
                    "4.22.0",
                    0),
            new Item(
                    ITEM_GITHUB_BADGE,
                    "",
                    "4.22.0",
                    0),
            new Item(
                    ITEM_TELEGRAM_BADGE,
                    "",
                    "4.22.0",
                    0),
            new Item(
                    ITEM_DISABLE_GIFS_STICKERS,
                    "dev.jason.gboardpatches.extension.symbolfooter.GboardSymbolFooterOrderSettingsFeature",
                    "4.24.0",
                    0),
            new Item(
                    ITEM_SECOND_TOOLBAR,
                    "dev.jason.gboardpatches.extension.secondtoolbar.GboardSecondToolbarSettingsFeature",
                    "4.24.0",
                    0),
            new Item(
                    ITEM_SPACEBAR_LOGO,
                    "dev.jason.gboardpatches.extension.spacebarlogo.GboardSpacebarLogoSettingsFeature",
                    "4.24.0",
                    0),
            new Item(
                    ITEM_OCR_SCAN_TEXT,
                    "dev.jason.gboardpatches.extension.ocr.GboardOcrSettingsFeature",
                    "4.24.0",
                    0),
            new Item(
                    ITEM_AI_WRITING_TOOLS,
                    "dev.jason.gboardpatches.extension.writingtools.GboardAiWritingToolsSettingsFeature",
                    "4.24.0",
                    0),
            new Item(
                    ITEM_RAMBLER_AUTO_STOP,
                    "dev.jason.gboardpatches.extension.advancedvoice.GboardAdvancedVoiceSettingsFeature",
                    "4.24.0",
                    R.string.gboard_patches_advanced_voice_rambler_auto_stop_title),
            new Item(
                    ITEM_TEXT_SHORTCUTS_FIX,
                    "dev.jason.gboardpatches.extension.textshortcuts.GboardTextShortcutsSettingsFeature",
                    "4.24.0",
                    0),
            new Item(
                    ITEM_FROSTED_GLASS_FIX,
                    "dev.jason.gboardpatches.extension.frostedglass.GboardFrostedGlassSettingsFeature",
                    "4.24.0",
                    0),
            // v4.25.0 entries
            new Item(
                    ITEM_LIQUID_GLASS,
                    "dev.jason.gboardpatches.extension.liquidglass.GboardLiquidGlassSettingsFeature",
                    "4.25.0",
                    0),
            new Item(
                    ITEM_TRANSLATE_GLOW,
                    "dev.jason.gboardpatches.extension.liquidglass.GboardTranslateGlowSettingsFeature",
                    "4.25.0",
                    0),
            new Item(
                    ITEM_AI_WRITING_TOOLS_V425,
                    "dev.jason.gboardpatches.extension.writingtools.GboardAiWritingToolsSettingsFeature",
                    "4.25.0",
                    0),
            new Item(
                    ITEM_CURSOR_MAGNIFIER_V425,
                    "dev.jason.gboardpatches.extension.cursormagnifier.GboardCursorMagnifierSettingsFeature",
                    "4.25.0",
                    0),
            new Item(
                    ITEM_SHIFT_CASE_V425,
                    "dev.jason.gboardpatches.extension.shiftcase.GboardShiftCaseSettingsFeature",
                    "4.25.0",
                    0),
            new Item(
                    ITEM_CIRCLE_TO_SEARCH_ENTER,
                    "dev.jason.gboardpatches.extension.longpressquickactions.GboardCircleToSearchEnterSettingsFeature",
                    "4.25.0",
                    0),
            new Item(
                    ITEM_HIDE_LONG_PRESS_ACCENTS,
                    "dev.jason.gboardpatches.extension.hidelongpressaccents.GboardHideLongPressAccentsSettingsFeature",
                    "4.25.0",
                    0),
            new Item(
                    ITEM_TOP_ROW_NUMBER_HINTS,
                    "dev.jason.gboardpatches.extension.toprownumberhints.GboardTopRowNumberHintsSettingsFeature",
                    "4.25.0",
                    0),
            new Item(
                    ITEM_SPACEBAR_GESTURES_V425,
                    "dev.jason.gboardpatches.extension.spacebargesture.GboardLanguageSettingsFeature",
                    "4.25.0",
                    0),
            new Item(
                    ITEM_FROSTED_GLASS_V425,
                    "dev.jason.gboardpatches.extension.frostedglass.GboardFrostedGlassSettingsFeature",
                    "4.25.0",
                    0),
            new Item(
                    ITEM_ABOUT_V426,
                    "",
                    "4.26.0",
                    0),
            new Item(
                    ITEM_WHATS_NEW_V426,
                    "",
                    "4.26.0",
                    0),
            new Item(
                    ITEM_HISTORY_V426,
                    "",
                    "4.26.0",
                    0),
            new Item(
                    ITEM_LIQUID_GLASS_V426,
                    "dev.jason.gboardpatches.extension.liquidglass.GboardLiquidGlassSettingsFeature",
                    "4.26.0",
                    0),
            new Item(
                    ITEM_KEY_EFFECTS_V426,
                    "dev.jason.gboardpatches.extension.keyeffects.GboardKeyEffectsSettingsFeature",
                    "4.26.0",
                    0),
            new Item(
                    ITEM_FAST_ACCESS_BAR_V426,
                    "dev.jason.gboardpatches.extension.fastaccessbar.GboardFastAccessBarSettingsFeature",
                    "4.26.0",
                    0),
            new Item(
                    ITEM_CURSOR_MAGNIFIER_V426,
                    "dev.jason.gboardpatches.extension.cursormagnifier.GboardCursorMagnifierSettingsFeature",
                    "4.26.0",
                    0),
            new Item(
                    ITEM_CUSTOM_SOUNDS_V426,
                    "dev.jason.gboardpatches.extension.keyeffects.GboardCustomSoundsSettingsFeature",
                    "4.26.0",
                    0),
            new Item(
                    ITEM_FROSTED_GLASS_V426,
                    "dev.jason.gboardpatches.extension.frostedglass.GboardFrostedGlassSettingsFeature",
                    "4.26.0",
                    0),
            new Item(
                    ITEM_TOP_ROW_NUMBER_HINTS_V426,
                    "dev.jason.gboardpatches.extension.toprownumberhints.GboardTopRowNumberHintsSettingsFeature",
                    "4.26.0",
                    0),
            // v4.27.0 entries
            new Item(
                    ITEM_DIAGNOSTICS_LOG_V427,
                    "dev.jason.gboardpatches.extension.diagnostics.GboardDiagnosticsLogSettingsFeature",
                    "4.27.0",
                    0),
            new Item(
                    ITEM_AMOLED_BLACK_V427,
                    "dev.jason.gboardpatches.extension.frostedglass.GboardAmoledBlackSettingsFeature",
                    "4.27.0",
                    0),
            new Item(
                    ITEM_LIQUID_GLASS_V427,
                    "dev.jason.gboardpatches.extension.liquidglass.GboardLiquidGlassSettingsFeature",
                    "4.27.0",
                    0),
            new Item(
                    ITEM_FROSTED_GLASS_V427,
                    "dev.jason.gboardpatches.extension.frostedglass.GboardFrostedGlassSettingsFeature",
                    "4.27.0",
                    0),
            new Item(
                    ITEM_KEYPRESS_HAPTICS_V427,
                    "dev.jason.gboardpatches.extension.keypresshaptics.GboardKeypressHapticsSettingsFeature",
                    "4.27.0",
                    0),
            new Item(
                    ITEM_CUSTOM_SOUNDS_V427,
                    "dev.jason.gboardpatches.extension.keyeffects.GboardCustomSoundsSettingsFeature",
                    "4.27.0",
                    0),
            new Item(
                    ITEM_SHIFT_CASE_V427,
                    "dev.jason.gboardpatches.extension.shiftcase.GboardShiftCaseSettingsFeature",
                    "4.27.0",
                    0),
            new Item(
                    ITEM_SECOND_TOOLBAR_V427,
                    "dev.jason.gboardpatches.extension.secondtoolbar.GboardSecondToolbarSettingsFeature",
                    "4.27.0",
                    0),
            new Item(
                    ITEM_CUSTOM_THEME_V427,
                    "dev.jason.gboardpatches.extension.customtheme.GboardCustomThemeSettingsFeature",
                    "4.27.0",
                    0),
            new Item(
                    ITEM_TOP_ROW_NUMBER_HINTS_V427,
                    "dev.jason.gboardpatches.extension.toprownumberhints.GboardTopRowNumberHintsSettingsFeature",
                    "4.27.0",
                    0),
            new Item(
                    ITEM_TOOLBAR_ROUND_CHIPS_V427,
                    "dev.jason.gboardpatches.extension.toolbarroundchips.GboardToolbarRoundChipsSettingsFeature",
                    "4.27.0",
                    0),
            new Item(
                    ITEM_ABOUT_V427,
                    "",
                    "4.27.0",
                    0),
            new Item(
                    ITEM_WHATS_NEW_V427,
                    "",
                    "4.27.0",
                    0),
            new Item(
                    ITEM_HISTORY_V427,
                    "",
                    "4.27.0",
                    0),
            // v4.28.0 entries
            new Item(
                    ITEM_SYMBOL_FOOTER_V428,
                    "dev.jason.gboardpatches.extension.symbolfooter.GboardSymbolFooterOrderSettingsFeature",
                    "4.28.0",
                    0),
            new Item(
                    ITEM_LANGUAGE_SPACEBAR_V428,
                    "dev.jason.gboardpatches.extension.spacebargesture.GboardLanguageSettingsFeature",
                    "4.28.0",
                    0),
            new Item(
                    ITEM_BACKUP_RESTORE_V428,
                    "dev.jason.gboardpatches.extension.backuprestore.GboardBackupRestoreSettingsFeature",
                    "4.28.0",
                    0),
            new Item(
                    ITEM_CLIPBOARD_V428,
                    "dev.jason.gboardpatches.extension.clipboard.settings.GboardClipboardSettingsFeature",
                    "4.28.0",
                    0),
            new Item(
                    ITEM_AMOLED_BLACK_V428,
                    "dev.jason.gboardpatches.extension.frostedglass.GboardAmoledBlackSettingsFeature",
                    "4.28.0",
                    0),
            new Item(
                    ITEM_KEY_EFFECTS_V428,
                    "dev.jason.gboardpatches.extension.keyeffects.GboardKeyEffectsSettingsFeature",
                    "4.28.0",
                    0),
            new Item(
                    ITEM_TEXT_SHORTCUTS_V428,
                    "dev.jason.gboardpatches.extension.textshortcuts.GboardTextShortcutsSettingsFeature",
                    "4.28.0",
                    0),
            new Item(
                    ITEM_SECOND_TOOLBAR_V428,
                    "dev.jason.gboardpatches.extension.secondtoolbar.GboardSecondToolbarSettingsFeature",
                    "4.28.0",
                    0),
            new Item(
                    ITEM_SPLIT_KEYBOARD_V428,
                    "dev.jason.gboardpatches.extension.splitkeyboard.GboardSplitKeyboardSettingsFeature",
                    "4.28.0",
                    0),
            new Item(
                    ITEM_ABOUT_V428,
                    "",
                    "4.28.0",
                    0),
            new Item(
                    ITEM_WHATS_NEW_V428,
                    "",
                    "4.28.0",
                    0),
            new Item(
                    ITEM_HISTORY_V428,
                    "",
                    "4.28.0",
                    0)
    ));

    private GboardNewSettingsHighlight() {
    }

    public static List<Item> getRegisteredItems() {
        return ITEMS;
    }

    public static void ensureVersionFirstSeenRecorded(Context context) {
        ensureVersionFirstSeenRecorded(context, System.currentTimeMillis());
    }

    static void ensureVersionFirstSeenRecorded(Context context, long nowMs) {
        if (context == null || ITEMS.isEmpty()) {
            return;
        }
        Map<String, Long> timestamps =
                parseVersionTimestamps(GboardPatchesSettings.getNewSettingsVersionTimestampsRaw(context));
        boolean changed = false;
        for (Item item : ITEMS) {
            if (!timestamps.containsKey(item.introducedVersion)) {
                timestamps.put(item.introducedVersion, nowMs);
                changed = true;
            }
        }
        if (changed) {
            GboardPatchesSettings.setNewSettingsVersionTimestampsRaw(
                    context, formatVersionTimestamps(timestamps));
        }
    }

    public static boolean hasAnyHighlightedItem(Context context) {
        return hasAnyHighlightedItem(context, System.currentTimeMillis());
    }

    static boolean hasAnyHighlightedItem(Context context, long nowMs) {
        if (context == null) {
            return false;
        }
        int days = GboardPatchesSettings.getHighlightNewSettingsDays(context);
        if (days <= 0) {
            return false;
        }
        Set<String> seenIds = parseSeenIds(GboardPatchesSettings.getNewSettingsSeenIdsRaw(context));
        Map<String, Long> timestamps =
                parseVersionTimestamps(GboardPatchesSettings.getNewSettingsVersionTimestampsRaw(context));
        for (Item item : ITEMS) {
            if (isItemHighlightedInternal(item, days, seenIds, timestamps, nowMs)) {
                return true;
            }
        }
        return false;
    }

    public static boolean isItemHighlighted(Context context, String itemId) {
        return isItemHighlighted(context, itemId, System.currentTimeMillis());
    }

    static boolean isItemHighlighted(Context context, String itemId, long nowMs) {
        if (context == null || itemId == null || itemId.isEmpty()) {
            return false;
        }
        int days = GboardPatchesSettings.getHighlightNewSettingsDays(context);
        if (days <= 0) {
            return false;
        }
        Set<String> seenIds = parseSeenIds(GboardPatchesSettings.getNewSettingsSeenIdsRaw(context));
        Map<String, Long> timestamps =
                parseVersionTimestamps(GboardPatchesSettings.getNewSettingsVersionTimestampsRaw(context));
        for (Item item : ITEMS) {
            if (itemId.equals(item.id)) {
                return isItemHighlightedInternal(item, days, seenIds, timestamps, nowMs);
            }
        }
        return false;
    }

    public static boolean isFeatureHighlighted(
            Context context, GboardPatchesSettingsContract.Feature feature) {
        return isFeatureHighlighted(context, feature, System.currentTimeMillis());
    }

    static boolean isFeatureHighlighted(
            Context context, GboardPatchesSettingsContract.Feature feature, long nowMs) {
        if (context == null || feature == null) {
            return false;
        }
        int days = GboardPatchesSettings.getHighlightNewSettingsDays(context);
        if (days <= 0) {
            return false;
        }
        Set<String> seenIds = parseSeenIds(GboardPatchesSettings.getNewSettingsSeenIdsRaw(context));
        Map<String, Long> timestamps =
                parseVersionTimestamps(GboardPatchesSettings.getNewSettingsVersionTimestampsRaw(context));
        return isFeatureHighlightedRecursive(feature, days, seenIds, timestamps, nowMs);
    }

    private static boolean isFeatureHighlightedRecursive(
            GboardPatchesSettingsContract.Feature feature,
            int days,
            Set<String> seenIds,
            Map<String, Long> timestamps,
            long nowMs) {
        String className = feature.getClass().getName();
        for (Item item : ITEMS) {
            if (className.equals(item.featureClassName)
                    && isItemHighlightedInternal(item, days, seenIds, timestamps, nowMs)) {
                return true;
            }
        }
        List<GboardPatchesSettingsContract.Feature> children = feature.getNavigationChildren();
        if (children != null) {
            for (GboardPatchesSettingsContract.Feature child : children) {
                if (child != null
                        && isFeatureHighlightedRecursive(child, days, seenIds, timestamps, nowMs)) {
                    return true;
                }
            }
        }
        return false;
    }

    /**
     * Kept as a no-op by design: teal dots now clear only when the configured highlight window
     * expires or when the user explicitly taps "Mark all settings as viewed".
     */
    public static void markItemViewed(Context context, String itemId) {
        // Intentional no-op.
    }

    /**
     * Kept as a no-op by design: opening a feature page no longer dismisses its teal dot.
     */
    public static void markFeatureViewed(
            Context context, GboardPatchesSettingsContract.Feature feature) {
        // Intentional no-op.
    }

    public static void markAllViewed(Context context) {
        if (context == null) {
            return;
        }
        Set<String> seenIds = parseSeenIds(GboardPatchesSettings.getNewSettingsSeenIdsRaw(context));
        boolean changed = false;
        for (Item item : ITEMS) {
            if (seenIds.add(item.id)) {
                changed = true;
            }
        }
        if (changed) {
            GboardPatchesSettings.setNewSettingsSeenIdsRaw(context, formatSeenIds(seenIds));
        }
    }

    static boolean isItemHighlightedInternal(
            Item item,
            int highlightDays,
            Set<String> seenIds,
            Map<String, Long> versionFirstSeenMs,
            long nowMs) {
        if (item == null || highlightDays <= 0) {
            return false;
        }
        if (seenIds != null && seenIds.contains(item.id)) {
            return false;
        }
        if (versionFirstSeenMs == null || !versionFirstSeenMs.containsKey(item.introducedVersion)) {
            return true;
        }
        long firstSeen = versionFirstSeenMs.get(item.introducedVersion);
        long windowMs = (long) highlightDays * MILLIS_PER_DAY;
        return nowMs < firstSeen || (nowMs - firstSeen) < windowMs;
    }

    static Set<String> parseSeenIds(String raw) {
        Set<String> result = new LinkedHashSet<>();
        if (raw == null || raw.isEmpty()) {
            return result;
        }
        String[] parts = raw.split(",");
        for (String part : parts) {
            String trimmed = part.trim();
            if (!trimmed.isEmpty()) {
                result.add(trimmed);
            }
        }
        return result;
    }

    static String formatSeenIds(Set<String> ids) {
        if (ids == null || ids.isEmpty()) {
            return "";
        }
        StringBuilder sb = new StringBuilder();
        for (String id : ids) {
            if (id == null || id.isEmpty()) {
                continue;
            }
            if (sb.length() > 0) {
                sb.append(',');
            }
            sb.append(id);
        }
        return sb.toString();
    }

    static Map<String, Long> parseVersionTimestamps(String raw) {
        Map<String, Long> result = new LinkedHashMap<>();
        if (raw == null || raw.isEmpty()) {
            return result;
        }
        String[] entries = raw.split(";");
        for (String entry : entries) {
            int eq = entry.indexOf('=');
            if (eq <= 0 || eq >= entry.length() - 1) {
                continue;
            }
            String version = entry.substring(0, eq).trim();
            String tsText = entry.substring(eq + 1).trim();
            if (version.isEmpty()) {
                continue;
            }
            try {
                result.put(version, Long.parseLong(tsText));
            } catch (NumberFormatException ignored) {
                // Ignore malformed stored timestamps.
            }
        }
        return result;
    }

    static String formatVersionTimestamps(Map<String, Long> timestamps) {
        if (timestamps == null || timestamps.isEmpty()) {
            return "";
        }
        StringBuilder sb = new StringBuilder();
        for (Map.Entry<String, Long> entry : timestamps.entrySet()) {
            if (entry.getKey() == null || entry.getValue() == null) {
                continue;
            }
            if (sb.length() > 0) {
                sb.append(';');
            }
            sb.append(entry.getKey()).append('=').append(entry.getValue());
        }
        return sb.toString();
    }
}
