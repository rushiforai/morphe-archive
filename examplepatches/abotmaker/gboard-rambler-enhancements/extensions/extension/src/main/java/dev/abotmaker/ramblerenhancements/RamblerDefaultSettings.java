package dev.abotmaker.ramblerenhancements;

import android.content.Context;
import android.content.SharedPreferences;

/**
 * Puts every switch and option back to its default. Everything the user made stays: words, writing
 * styles, prompts, shortcuts, the AI service, history and stats. So do the history and stats
 * switches, because a reset must not start saving text for someone who turned that off.
 */
final class RamblerDefaultSettings {
    static final String[] OPTION_KEYS = {
            RamblerEnhancementsSettings.PREF_KEY_SMART_CURSOR_AFTER_EDIT,
            RamblerEnhancementsSettings.PREF_KEY_PRESERVE_TRANSCRIPT_ON_UNDO,
            RamblerEnhancementsSettings.PREF_KEY_STRICT_BIASING_GUARD,
            RamblerEnhancementsSettings.PREF_KEY_DUAL_STREAM_ARBITRATION,
            RamblerEnhancementsSettings.PREF_KEY_LIVE_PREVIEW_ENABLED,
            RamblerEnhancementsSettings.PREF_KEY_LIVE_PREVIEW_STYLE,
            RamblerEnhancementsSettings.PREF_KEY_LIVE_PREVIEW_LANGUAGE_MODE,
            RamblerEnhancementsSettings.PREF_KEY_LIVE_PREVIEW_COMPACT,
            RamblerEnhancementsSettings.PREF_KEY_LIVE_PREVIEW_SHOW_WHILE_WAITING,
            RamblerEnhancementsSettings.PREF_KEY_LIVE_PREVIEW_ACTIVE_BADGES,
            RamblerEnhancementsSettings.PREF_KEY_PAUSE_TRANSCRIPT_PEEK,
            RamblerEnhancementsSettings.PREF_KEY_POST_ACTION_BAR_COUNTDOWN,
            RamblerEnhancementsSettings.PREF_KEY_SEARCH_TIP_DISMISSED,
            RamblerEnhancementsSettings.PREF_KEY_UI_ACCENT_COLOR,
            RamblerEnhancementsSettings.PREF_KEY_MAX_SESSION_SECONDS,
            RamblerEnhancementsSettings.PREF_KEY_STRIP_TRAILING_PERIOD,
            RamblerEnhancementsSettings.PREF_KEY_VOICE_SEND_ENABLED,
            RamblerEnhancementsSettings.PREF_KEY_VOICE_SEND_TRIGGERS,
            RamblerEnhancementsSettings.PREF_KEY_VOICE_SEARCH_ENABLED,
            RamblerEnhancementsSettings.PREF_KEY_VOICE_SEARCH_TRIGGERS,
            RamblerEnhancementsSettings.PREF_KEY_SEARCH_STRIP_TRAILING_PERIOD,
            RamblerEnhancementsSettings.PREF_KEY_AUTO_SEARCH_ON_COMMIT,
            RamblerEnhancementsSettings.PREF_KEY_AUTO_SEARCH_APPS,
            RamblerEnhancementsSettings.PREF_KEY_TYPING_BASELINE_WPM,
            RamblerEnhancementsSettings.PREF_KEY_TOOLBAR_BUTTON_ENABLED,
            RamblerEnhancementsSettings.PREF_KEY_SWAP_TOOLBAR_MIC_MENU,
            RamblerEnhancementsSettings.PREF_KEY_SPACEBAR_LONG_PRESS_RAMBLER,
            RamblerEnhancementsSettings.PREF_KEY_SPACEBAR_LONG_PRESS_MODE,
            RamblerEnhancementsSettings.PREF_KEY_SPACEBAR_GESTURES_ENABLED,
            RamblerEnhancementsSettings.PREF_KEY_PAUSE_RESUME_ENABLED,
            RamblerEnhancementsSettings.PREF_KEY_VOICE_TRANSLATE_ENABLED,
            RamblerEnhancementsSettings.PREF_KEY_VOICE_TRANSLATE_DEFAULT_LANG,
            RamblerEnhancementsSettings.PREF_KEY_BYOK_APPLY_APP_RULES,
            RamblerEnhancementsSettings.PREF_KEY_DYNAMIC_TEMPLATES_ENABLED,
            RamblerEnhancementsSettings.PREF_KEY_CUSTOM_POST_PROMPTS_ENABLED,
            RamblerEnhancementsSettings.PREF_KEY_POST_ACTION_CHIPS_ENABLED,
            RamblerEnhancementsSettings.PREF_KEY_POST_ACTION_CHIPS_MODE,
            RamblerEnhancementsSettings.PREF_KEY_POST_ACTION_CHIPS_AUTO_TIMEOUT_SEC,
            RamblerEnhancementsSettings.PREF_KEY_DICTATION_HAPTICS_ENABLED,
            RamblerEnhancementsSettings.PREF_KEY_DICTATION_SOUNDS_ENABLED,
            RamblerEnhancementsSettings.PREF_KEY_DICTATION_SOUNDS_STYLE,
            RamblerEnhancementsSettings.PREF_KEY_DICTATION_SOUNDS_VOLUME,
            RamblerEnhancementsSettings.PREF_KEY_DICTATION_SOUNDS_HEADPHONES_ONLY,
            RamblerEnhancementsSettings.PREF_KEY_MINIMIZE_KEYBOARD_BUTTON,
            RamblerEnhancementsSettings.PREF_KEY_AUTO_LEARN_FIXES,
            RamblerEnhancementsSettings.PREF_KEY_AUTO_LEARN_TOAST,
            RamblerEnhancementsSettings.PREF_KEY_WRITING_TOOLS_PROMPT_FIX,
            RamblerEnhancementsSettings.PREF_KEY_WRITING_TOOLS_SAVED_PROMPTS_BAR,
            RamblerEnhancementsSettings.PREF_KEY_AUTO_SYNC_CONTACTS,
            "pref_rambler_survive_screen_rotation",
            "pref_rambler_rescue_detached_transcript",
            RamblerWritingToolsPrompts.PREF_KEY_HIDDEN_BUILTIN_STYLES,
            RamblerWritingToolsPrompts.PREF_KEY_MAIN_PANEL_PLACEMENT,
            RamblerEnhancementsSettings.PREF_KEY_VOICE_ENGINE,
            RamblerEnhancementsSettings.PREF_KEY_LOCAL_ASR_LANGUAGE,
            RamblerEnhancementsSettings.PREF_KEY_LOCAL_ASR_LANGUAGES,
            RamblerEnhancementsSettings.PREF_KEY_LOCAL_ASR_LANGUAGE_KEYBOARD,
            RamblerEnhancementsSettings.PREF_KEY_LOCAL_ASR_SUGGEST_LANGUAGE,
            RamblerEnhancementsSettings.PREF_KEY_LOCAL_ASR_PARAGRAPHS,
            RamblerEnhancementsSettings.PREF_KEY_LOCAL_ASR_MIC_SWIPE
    };

    private RamblerDefaultSettings() {
    }

    static boolean restore(Context context) {
        SharedPreferences options = RamblerEnhancementsSettings.preferencesOrNull(context);
        SharedPreferences waveform = RamblerWaveformSettings.preferencesOrNull(context);
        if (options == null || waveform == null) {
            return false;
        }
        boolean ok = restoreGboardSwitches(context);
        SharedPreferences.Editor editor = options.edit();
        for (String key : OPTION_KEYS) {
            editor.remove(key);
        }
        ok &= editor.commit();
        ok &= waveform.edit().clear().commit();
        RamblerFlagRuntime.refreshLiveFlags();
        RamblerToolbarAccessPoint.refreshRegisteredControllers(context);
        RamblerToolbarMicSwap.refresh(context);
        return ok;
    }

    /** These are also saved by Gboard, so they are written instead of removed. */
    private static boolean restoreGboardSwitches(Context context) {
        boolean ok = true;
        if (RamblerEnhancementsSettings.readUseDictionaryWords(context)
                != RamblerEnhancementsSettings.DEFAULT_USE_DICTIONARY_WORDS) {
            ok &= RamblerEnhancementsSettings.writeUseDictionaryWords(
                    context, RamblerEnhancementsSettings.DEFAULT_USE_DICTIONARY_WORDS);
        }
        if (RamblerEnhancementsSettings.readAppendOnly(context)
                != RamblerEnhancementsSettings.DEFAULT_APPEND_ONLY) {
            ok &= RamblerEnhancementsSettings.writeAppendOnly(
                    context, RamblerEnhancementsSettings.DEFAULT_APPEND_ONLY);
        }
        if (RamblerEnhancementsSettings.readCursorEditingEnabled(context)
                != RamblerEnhancementsSettings.DEFAULT_CURSOR_EDITING_ENABLED) {
            ok &= RamblerEnhancementsSettings.writeCursorEditingEnabled(
                    context, RamblerEnhancementsSettings.DEFAULT_CURSOR_EDITING_ENABLED);
        }
        if (RamblerEnhancementsSettings.readReselectAfterEditEnabled(context)
                != RamblerEnhancementsSettings.DEFAULT_RESELECT_AFTER_EDIT) {
            ok &= RamblerEnhancementsSettings.writeReselectAfterEditEnabled(
                    context, RamblerEnhancementsSettings.DEFAULT_RESELECT_AFTER_EDIT);
        }
        if (RamblerEnhancementsSettings.readAppContextEnabled(context)
                != RamblerEnhancementsSettings.DEFAULT_APP_CONTEXT_ENABLED) {
            ok &= RamblerEnhancementsSettings.writeAppContextEnabled(
                    context, RamblerEnhancementsSettings.DEFAULT_APP_CONTEXT_ENABLED);
        }
        if (RamblerEnhancementsSettings.readAutoParallelRetryEnabled(context)
                != RamblerEnhancementsSettings.DEFAULT_AUTO_PARALLEL_RETRY) {
            ok &= RamblerEnhancementsSettings.writeAutoParallelRetryEnabled(
                    context, RamblerEnhancementsSettings.DEFAULT_AUTO_PARALLEL_RETRY);
        }
        return ok;
    }
}
