package dev.abotmaker.ramblerenhancements;

import android.content.ComponentName;
import android.content.Context;
import android.content.SharedPreferences;
import android.content.pm.PackageManager;

import org.json.JSONArray;

import java.lang.reflect.Field;
import java.lang.reflect.InvocationHandler;
import java.lang.reflect.Method;
import java.lang.reflect.Modifier;
import java.lang.reflect.Proxy;
import java.util.Collection;
import java.util.Collections;
import java.util.HashSet;
import java.util.LinkedHashSet;
import java.util.Set;

/**
 * Direct-Boot-safe standalone SharedPreferences store for Rambler behavior toggles
 * and seeded contact history.
 *
 * <p>Live boolean toggles are synced directly with Gboard's live Preferences store
 * ({@code qvt} Proto Preference v1, backing native {@code SwitchPreferenceCompat} controls
 * injected into Gboard's "Rambler voice typing" screen) with a fallback to Android's default
 * {@code <packageName>_preferences} when {@code qvt} is unavailable (e.g. unit tests).</p>
 */
public final class RamblerEnhancementsSettings {
    private static final String TAG = "RamblerEnhancements";
    public static final String PREF_FILE = "rambler_enhancements_prefs";

    public static final String PREF_KEY_USE_DICTIONARY_WORDS =
            "pref_rambler_use_dictionary_words";
    public static final String PREF_KEY_APPEND_ONLY = "pref_rambler_append_only";
    public static final String PREF_KEY_UNLIMITED_UNDO_ENABLED =
            "pref_rambler_unlimited_undo_enabled";
    public static final String PREF_KEY_PROACTIVE_UNDO_ENABLED =
            "pref_rambler_proactive_undo_enabled";
    public static final String PREF_KEY_ROW_SWIPE_UNDO_ENABLED =
            "pref_rambler_row_swipe_undo_enabled";
    public static final String PREF_KEY_ROW_SWIPE_UNDO_MODE =
            "pref_rambler_row_swipe_undo_mode";
    public static final String PREF_KEY_ROW_SWIPE_UNDO_ROWS =
            "pref_rambler_row_swipe_undo_rows";
    public static final String PREF_KEY_CURSOR_EDITING_ENABLED =
            "pref_rambler_cursor_editing_enabled";
    public static final String PREF_KEY_RESELECT_AFTER_EDIT =
            "pref_rambler_reselect_after_edit";
    public static final String PREF_KEY_SMART_CURSOR_AFTER_EDIT =
            "pref_rambler_smart_cursor_after_edit";
    public static final String PREF_KEY_PRESERVE_TRANSCRIPT_ON_UNDO =
            "pref_rambler_preserve_transcript_on_undo";
    public static final String PREF_KEY_STRICT_BIASING_GUARD =
            "pref_rambler_strict_biasing_guard";
    public static final String PREF_KEY_DUAL_STREAM_ARBITRATION =
            "pref_rambler_dual_stream_arbitration";
    public static final String PREF_KEY_APP_CONTEXT_ENABLED =
            "pref_rambler_app_context_enabled";
    public static final String PREF_KEY_AUTO_PARALLEL_RETRY =
            "pref_rambler_auto_parallel_retry";
    public static final String PREF_KEY_LIVE_PREVIEW_ENABLED =
            "pref_rambler_live_preview_enabled";
    public static final String PREF_KEY_LIVE_PREVIEW_STYLE =
            "pref_rambler_live_preview_style";
    public static final String PREF_KEY_LIVE_PREVIEW_LANGUAGE_MODE =
            "pref_rambler_live_preview_language_mode";
    public static final String PREF_KEY_LIVE_PREVIEW_COMPACT =
            "pref_rambler_live_preview_compact";
    public static final String PREF_KEY_LIVE_PREVIEW_SHOW_WHILE_WAITING =
            "pref_rambler_live_preview_show_while_waiting";
    public static final String PREF_KEY_MAX_SESSION_SECONDS =
            "pref_rambler_max_session_seconds";
    public static final String PREF_KEY_STRIP_TRAILING_PERIOD =
            "pref_rambler_strip_trailing_period";
    public static final String PREF_KEY_VOICE_SEND_ENABLED =
            "pref_rambler_voice_send_enabled";
    public static final String PREF_KEY_VOICE_SEND_TRIGGERS =
            "pref_rambler_voice_send_triggers";
    public static final String PREF_KEY_VOICE_SEARCH_ENABLED =
            "pref_rambler_voice_search_enabled";
    public static final String PREF_KEY_VOICE_SEARCH_TRIGGERS =
            "pref_rambler_voice_search_triggers";
    public static final String PREF_KEY_SEARCH_STRIP_TRAILING_PERIOD =
            "pref_rambler_search_strip_trailing_period";
    public static final String PREF_KEY_AUTO_SEARCH_ON_COMMIT =
            "pref_rambler_auto_search_on_commit";
    public static final String PREF_KEY_AUTO_SEARCH_APPS =
            "pref_rambler_auto_search_apps_v1";
    public static final String PREF_KEY_HISTORY_ENABLED =
            "pref_rambler_history_enabled";
    public static final String PREF_KEY_STATS_ENABLED =
            "pref_rambler_stats_enabled";
    public static final String PREF_KEY_TYPING_BASELINE_WPM =
            "pref_rambler_typing_baseline_wpm";
    public static final String PREF_KEY_TOOLBAR_BUTTON_ENABLED =
            "pref_rambler_toolbar_button_enabled";
    public static final String PREF_KEY_SPACEBAR_LONG_PRESS_RAMBLER =
            "pref_rambler_spacebar_long_press_rambler";
    public static final String PREF_KEY_SPACEBAR_LONG_PRESS_MODE =
            "pref_rambler_spacebar_long_press_mode";
    public static final String PREF_KEY_SPACEBAR_GESTURES_ENABLED =
            "pref_rambler_spacebar_gestures_enabled";
    public static final String PREF_KEY_PAUSE_RESUME_ENABLED =
            "pref_rambler_pause_resume_enabled";
    public static final String PREF_KEY_VOICE_TRANSLATE_ENABLED =
            "pref_rambler_voice_translate_enabled";
    public static final String PREF_KEY_VOICE_TRANSLATE_DEFAULT_LANG =
            "pref_rambler_voice_translate_default_lang";
    public static final String PREF_KEY_BYOK_APPLY_APP_RULES =
            "pref_rambler_byok_apply_app_rules";
    public static final String PREF_KEY_DYNAMIC_TEMPLATES_ENABLED =
            "pref_rambler_dynamic_templates_enabled";
    public static final String PREF_KEY_CUSTOM_POST_PROMPTS_ENABLED =
            "pref_rambler_custom_post_prompts_enabled";
    public static final String PREF_KEY_POST_ACTION_CHIPS_ENABLED =
            "pref_rambler_post_action_chips_enabled";
    public static final String PREF_KEY_POST_ACTION_CHIPS_MODE =
            "pref_rambler_post_action_chips_mode";
    public static final String PREF_KEY_POST_ACTION_CHIPS_AUTO_TIMEOUT_SEC =
            "pref_rambler_post_action_chips_auto_timeout_sec";
    public static final String PREF_KEY_DICTATION_HAPTICS_ENABLED =
            "pref_rambler_dictation_haptics_enabled";
    public static final String PREF_KEY_DICTATION_SOUNDS_ENABLED =
            "pref_rambler_dictation_sounds_enabled";
    public static final String PREF_KEY_DICTATION_SOUNDS_STYLE =
            "pref_rambler_dictation_sounds_style";
    public static final String PREF_KEY_DICTATION_SOUNDS_VOLUME =
            "pref_rambler_dictation_sounds_volume";
    public static final String PREF_KEY_DICTATION_SOUNDS_HEADPHONES_ONLY =
            "pref_rambler_dictation_sounds_headphones_only";
    public static final String PREF_KEY_MINIMIZE_KEYBOARD_BUTTON =
            "pref_rambler_minimize_keyboard_button";
    private static final String PREF_KEY_PREFER_NATIVE_INDIC_SCRIPT =
            "pref_rambler_prefer_native_indic_script";
    public static final String PREF_KEY_SCRIPT_POLICY_MODE =
            "pref_rambler_script_policy_mode";
    public static final String SCRIPT_POLICY_AUTO = "auto";
    public static final String SCRIPT_POLICY_NATIVE = "native";
    public static final String SCRIPT_POLICY_HINGLISH = "hinglish";
    public static final String SCRIPT_POLICY_ENGLISH = "english";
    public static final String SCRIPT_POLICY_OFF = "off";
    public static final String DEFAULT_SCRIPT_POLICY_MODE = SCRIPT_POLICY_AUTO;
    public static final String PREF_KEY_HINGLISH_ZWNJ_KEY_ENABLED =
            "pref_rambler_hinglish_zwnj_key_enabled";
    public static final boolean DEFAULT_HINGLISH_ZWNJ_KEY_ENABLED = false;
    public static final String PREF_KEY_PHONETIC_ENGINE_ENABLED =
            "pref_rambler_phonetic_engine_enabled";
    public static final String PREF_KEY_PHONETIC_HINGLISH_TO_DEVANAGARI =
            "pref_rambler_phonetic_hinglish_to_devanagari";
    public static final String PREF_KEY_PHONETIC_DEVANAGARI_TO_HINGLISH =
            "pref_rambler_phonetic_devanagari_to_hinglish";
    public static final String PREF_KEY_PHONETIC_DEVANAGARI_DIGITS =
            "pref_rambler_phonetic_devanagari_digits";
    public static final boolean DEFAULT_PHONETIC_ENGINE_ENABLED = true;
    public static final String PREF_KEY_AUTO_LEARN_FIXES =
            "pref_rambler_auto_learn_fixes";
    public static final String PREF_KEY_AUTO_LEARN_TOAST =
            "pref_rambler_auto_learn_toast";
    public static final String PREF_KEY_WRITING_TOOLS_PROMPT_FIX =
            "pref_rambler_writing_tools_prompt_fix";
    public static final String PREF_KEY_WRITING_TOOLS_SAVED_PROMPTS_BAR =
            "pref_rambler_writing_tools_saved_prompts_bar";
    public static final String PREF_KEY_AUTO_SYNC_CONTACTS =
            "pref_rambler_auto_sync_contacts";
    public static final String PREF_KEY_UI_LANGUAGE = "pref_rambler_ui_language";
    public static final String UI_LANGUAGE_SYSTEM = "system";
    public static final String PREF_KEY_SEEDED_CONTACTS =
            "pref_rambler_contacts_seeded_names";
    public static final String PREF_KEY_LAST_NATIVE_BIASING_OVERRIDE =
            "pref_rambler_last_native_biasing_override";

    private static final String[] LIVE_TOGGLE_KEYS = {
            PREF_KEY_USE_DICTIONARY_WORDS,
            PREF_KEY_APPEND_ONLY,
            PREF_KEY_CURSOR_EDITING_ENABLED,
            PREF_KEY_RESELECT_AFTER_EDIT,
            PREF_KEY_APP_CONTEXT_ENABLED,
            PREF_KEY_AUTO_PARALLEL_RETRY
    };

    public static final boolean DEFAULT_USE_DICTIONARY_WORDS = true;
    public static final boolean DEFAULT_APPEND_ONLY = false;
    public static final boolean DEFAULT_UNLIMITED_UNDO_ENABLED = true;
    public static final boolean DEFAULT_PROACTIVE_UNDO_ENABLED = false;
    public static final boolean DEFAULT_ROW_SWIPE_UNDO_ENABLED = false;
    public static final String ROW_SWIPE_MODE_UNDO_REDO = "undo_redo";
    public static final String ROW_SWIPE_MODE_DELETE_WORD = "delete_word";
    public static final String DEFAULT_ROW_SWIPE_UNDO_MODE = ROW_SWIPE_MODE_UNDO_REDO;
    public static final String ROW_SWIPE_ROWS_BOTH = "both";
    public static final String ROW_SWIPE_ROWS_SECOND_ONLY = "row2";
    public static final String ROW_SWIPE_ROWS_THIRD_ONLY = "row3";
    public static final String DEFAULT_ROW_SWIPE_UNDO_ROWS = ROW_SWIPE_ROWS_BOTH;
    public static final boolean DEFAULT_CURSOR_EDITING_ENABLED = true;
    public static final boolean DEFAULT_RESELECT_AFTER_EDIT = false;
    public static final boolean DEFAULT_SMART_CURSOR_AFTER_EDIT = true;
    public static final boolean DEFAULT_PRESERVE_TRANSCRIPT_ON_UNDO = true;
    public static final boolean DEFAULT_STRICT_BIASING_GUARD = false;
    public static final boolean DEFAULT_DUAL_STREAM_ARBITRATION = false;
    public static final boolean DEFAULT_APP_CONTEXT_ENABLED = true;
    public static final boolean DEFAULT_AUTO_PARALLEL_RETRY = false;
    public static final boolean DEFAULT_LIVE_PREVIEW_ENABLED = false;
    public static final String LIVE_PREVIEW_STYLE_PILL = "pill";
    public static final String LIVE_PREVIEW_STYLE_DOCKED = "docked";
    public static final String DEFAULT_LIVE_PREVIEW_STYLE = LIVE_PREVIEW_STYLE_PILL;
    public static final String LIVE_PREVIEW_LANG_FAST = "fast";
    public static final String LIVE_PREVIEW_LANG_AUTO = "auto";
    public static final String DEFAULT_LIVE_PREVIEW_LANGUAGE_MODE = LIVE_PREVIEW_LANG_FAST;
    public static final boolean DEFAULT_LIVE_PREVIEW_COMPACT = false;
    public static final boolean DEFAULT_LIVE_PREVIEW_SHOW_WHILE_WAITING = true;
    public static final int DEFAULT_MAX_SESSION_SECONDS = 0; // 0 = Gboard stock default
    public static final int MIN_CUSTOM_SESSION_SECONDS = 30;
    public static final int MAX_CUSTOM_SESSION_SECONDS = 3600;
    public static final boolean DEFAULT_STRIP_TRAILING_PERIOD = false;
    public static final boolean DEFAULT_VOICE_SEND_ENABLED = false;
    public static final String DEFAULT_VOICE_SEND_TRIGGERS = "hit send, send it";
    public static final boolean DEFAULT_VOICE_SEARCH_ENABLED = false;
    public static final String DEFAULT_VOICE_SEARCH_TRIGGERS = "hit search, search it";
    public static final boolean DEFAULT_SEARCH_STRIP_TRAILING_PERIOD = true;
    public static final boolean DEFAULT_AUTO_SEARCH_ON_COMMIT = false;
    public static final boolean DEFAULT_HISTORY_ENABLED = true;
    public static final boolean DEFAULT_STATS_ENABLED = true;
    public static final int DEFAULT_TYPING_BASELINE_WPM = 40;
    public static final int MIN_TYPING_BASELINE_WPM = 15;
    public static final int MAX_TYPING_BASELINE_WPM = 120;
    public static final boolean DEFAULT_TOOLBAR_BUTTON_ENABLED = true;
    public static final boolean DEFAULT_SPACEBAR_LONG_PRESS_RAMBLER = true;
    public static final String SPACEBAR_MODE_HYBRID = "hybrid";
    public static final String SPACEBAR_MODE_HOLD = "hold";
    public static final String SPACEBAR_MODE_TOGGLE = "toggle";
    public static final String DEFAULT_SPACEBAR_LONG_PRESS_MODE = SPACEBAR_MODE_HYBRID;
    public static final boolean DEFAULT_SPACEBAR_GESTURES_ENABLED = true;
    public static final boolean DEFAULT_PAUSE_RESUME_ENABLED = true;
    public static final boolean DEFAULT_VOICE_TRANSLATE_ENABLED = false;
    public static final String DEFAULT_VOICE_TRANSLATE_DEFAULT_LANG = "";
    public static final boolean DEFAULT_BYOK_APPLY_APP_RULES = true;
    public static final boolean DEFAULT_DYNAMIC_TEMPLATES_ENABLED = false;
    public static final boolean DEFAULT_CUSTOM_POST_PROMPTS_ENABLED = false;
    public static final boolean DEFAULT_POST_ACTION_CHIPS_ENABLED = false;
    public static final String POST_ACTION_CHIPS_MODE_TOOLBAR = "toolbar";
    public static final String POST_ACTION_CHIPS_MODE_AUTO = "auto";
    public static final String DEFAULT_POST_ACTION_CHIPS_MODE = POST_ACTION_CHIPS_MODE_TOOLBAR;
    public static final int DEFAULT_POST_ACTION_CHIPS_AUTO_TIMEOUT_SEC = 7;
    public static final int MIN_POST_ACTION_CHIPS_AUTO_TIMEOUT_SEC = 3;
    public static final int MAX_POST_ACTION_CHIPS_AUTO_TIMEOUT_SEC = 60;
    public static final boolean DEFAULT_DICTATION_HAPTICS_ENABLED = false;
    public static final boolean DEFAULT_DICTATION_SOUNDS_ENABLED = false;
    public static final String SOUND_STYLE_SOFT = "soft";
    public static final String SOUND_STYLE_CLICK = "click";
    public static final String SOUND_STYLE_WOOD = "wood";
    public static final String SOUND_STYLE_THOCK = "thock";
    public static final String SOUND_STYLE_CLASSIC = "classic";
    public static final String DEFAULT_DICTATION_SOUNDS_STYLE = SOUND_STYLE_SOFT;
    public static final String SOUND_VOLUME_SUBTLE = "subtle";
    public static final String SOUND_VOLUME_MEDIUM = "medium";
    public static final String SOUND_VOLUME_LOUD = "loud";
    public static final String DEFAULT_DICTATION_SOUNDS_VOLUME = SOUND_VOLUME_SUBTLE;
    public static final boolean DEFAULT_DICTATION_SOUNDS_HEADPHONES_ONLY = false;
    public static final boolean DEFAULT_MINIMIZE_KEYBOARD_BUTTON = true;
    public static final boolean DEFAULT_SURVIVE_SCREEN_ROTATION = false;
    public static final boolean DEFAULT_AUTO_LEARN_FIXES = false;
    public static final boolean DEFAULT_AUTO_LEARN_TOAST = true;
    public static final boolean DEFAULT_WRITING_TOOLS_PROMPT_FIX = true;
    public static final boolean DEFAULT_WRITING_TOOLS_SAVED_PROMPTS_BAR = true;
    public static final boolean DEFAULT_AUTO_SYNC_CONTACTS = false;

    private static final ThreadLocal<Boolean> IN_GBOARD_PREFS_LOOKUP = new ThreadLocal<Boolean>();
    private static volatile GboardPrefsBridge cachedGboardBridge;
    private static volatile Object retainedGboardListener;
    private static volatile SharedPreferences.OnSharedPreferenceChangeListener retainedBackingListener;

    private RamblerEnhancementsSettings() {
    }

    static void clearGboardBridgeForTesting() {
        cachedGboardBridge = null;
        retainedGboardListener = null;
        retainedBackingListener = null;
    }

    /**
     * Returns the live {@link SharedPreferences} backing Gboard's internal {@code Preferences}
     * store ({@code qvt.e.get()} — Proto Preference v1), where native
     * {@code SwitchPreferenceCompat} controls in {@code setting_jetson_voice.xml} persist values.
     */
    public static SharedPreferences gboardBackingPreferencesOrNull(Context context) {
        if (context == null || Boolean.TRUE.equals(IN_GBOARD_PREFS_LOOKUP.get())) {
            return null;
        }
        IN_GBOARD_PREFS_LOOKUP.set(Boolean.TRUE);
        try {
            GboardPrefsBridge bridge = resolveGboardBridge(context);
            if (bridge == null) {
                return null;
            }
            Object prefsInstance = bridge.getInstance(context);
            if (prefsInstance == null) {
                return null;
            }
            return bridge.resolveBackingSharedPreferences(prefsInstance);
        } catch (Throwable ignored) {
            return null;
        } finally {
            IN_GBOARD_PREFS_LOOKUP.remove();
        }
    }

    /**
     * Registers a live listener on Gboard's internal {@code Preferences} store ({@code qvt}) so
     * flipping any native {@code SwitchPreferenceCompat} on Gboard's "Rambler voice typing" screen
     * immediately refreshes runtime flags without restarting Gboard.
     *
     * @return {@code true} if attached directly to Gboard's live {@code Preferences} store.
     */
    public static boolean registerGboardToggleListener(Context context, Runnable onToggleChanged) {
        if (context == null || onToggleChanged == null
                || Boolean.TRUE.equals(IN_GBOARD_PREFS_LOOKUP.get())) {
            return false;
        }
        IN_GBOARD_PREFS_LOOKUP.set(Boolean.TRUE);
        try {
            GboardPrefsBridge bridge = resolveGboardBridge(context);
            if (bridge == null) {
                return false;
            }
            Object prefsInstance = bridge.getInstance(context);
            if (prefsInstance == null) {
                return false;
            }
            if (bridge.registerKeyListenerMethod != null && bridge.listenerInterface != null) {
                Object proxy = Proxy.newProxyInstance(
                        bridge.listenerInterface.getClassLoader(),
                        new Class<?>[]{bridge.listenerInterface},
                        new InvocationHandler() {
                            @Override
                            public Object invoke(Object p, Method method, Object[] args) {
                                String name = method.getName();
                                if ("equals".equals(name)) {
                                    return args != null && args.length == 1 && p == args[0];
                                }
                                if ("hashCode".equals(name)) {
                                    return System.identityHashCode(p);
                                }
                                if ("toString".equals(name)) {
                                    return "RamblerGboardToggleListener";
                                }
                                onToggleChanged.run();
                                return null;
                            }
                        });
                retainedGboardListener = proxy;
                for (String key : LIVE_TOGGLE_KEYS) {
                    bridge.registerKeyListenerMethod.invoke(prefsInstance, proxy, key);
                }
                return true;
            }
            SharedPreferences backing = bridge.resolveBackingSharedPreferences(prefsInstance);
            if (backing != null) {
                SharedPreferences.OnSharedPreferenceChangeListener listener = (prefs, key) -> {
                    if (isLiveToggleKey(key)) {
                        onToggleChanged.run();
                    }
                };
                retainedBackingListener = listener;
                backing.registerOnSharedPreferenceChangeListener(listener);
                return true;
            }
            return false;
        } catch (Throwable throwable) {
            logWarningSafely("Failed to attach Gboard Preferences live toggle listener", throwable);
            return false;
        } finally {
            IN_GBOARD_PREFS_LOOKUP.remove();
        }
    }

    /** Fallback Android default SharedPreferences ({@code <packageName>_preferences}). */
    public static SharedPreferences defaultPreferencesOrNull(Context context) {
        if (context == null) {
            return null;
        }
        Context app = context.getApplicationContext();
        Context base = app != null ? app : context;
        String defaultName = base.getPackageName() + "_preferences";
        try {
            return base.getSharedPreferences(defaultName, Context.MODE_PRIVATE);
        } catch (IllegalStateException directBootLocked) {
            try {
                return base.createDeviceProtectedStorageContext()
                        .getSharedPreferences(defaultName, Context.MODE_PRIVATE);
            } catch (Throwable ignored) {
                return null;
            }
        } catch (Throwable throwable) {
            logWarningSafely("Failed to open default SharedPreferences", throwable);
            return null;
        }
    }

    public static SharedPreferences preferencesOrNull(Context context) {
        if (context == null) {
            return null;
        }
        Context app = context.getApplicationContext();
        Context base = app != null ? app : context;
        try {
            return base.getSharedPreferences(PREF_FILE, Context.MODE_PRIVATE);
        } catch (IllegalStateException directBootLocked) {
            try {
                return base.createDeviceProtectedStorageContext()
                        .getSharedPreferences(PREF_FILE, Context.MODE_PRIVATE);
            } catch (Throwable ignored) {
                return null;
            }
        } catch (Throwable throwable) {
            logWarningSafely("Failed to open Rambler enhancements preferences", throwable);
            return null;
        }
    }

    public static boolean isLiveToggleKey(String key) {
        return PREF_KEY_USE_DICTIONARY_WORDS.equals(key)
                || PREF_KEY_APPEND_ONLY.equals(key)
                || PREF_KEY_CURSOR_EDITING_ENABLED.equals(key)
                || PREF_KEY_RESELECT_AFTER_EDIT.equals(key)
                || PREF_KEY_APP_CONTEXT_ENABLED.equals(key)
                || PREF_KEY_AUTO_PARALLEL_RETRY.equals(key);
    }

    public static boolean readUseDictionaryWords(Context context) {
        return readLiveBoolean(
                context, PREF_KEY_USE_DICTIONARY_WORDS, DEFAULT_USE_DICTIONARY_WORDS);
    }

    public static boolean readAppendOnly(Context context) {
        return readLiveBoolean(context, PREF_KEY_APPEND_ONLY, DEFAULT_APPEND_ONLY);
    }

    public static boolean readUnlimitedUndoEnabled(Context context) {
        return readDedicatedBoolean(
                context, PREF_KEY_UNLIMITED_UNDO_ENABLED, DEFAULT_UNLIMITED_UNDO_ENABLED);
    }

    public static boolean readProactiveUndoEnabled(Context context) {
        return readDedicatedBoolean(
                context, PREF_KEY_PROACTIVE_UNDO_ENABLED, DEFAULT_PROACTIVE_UNDO_ENABLED);
    }

    public static boolean readRowSwipeUndoEnabled(Context context) {
        return readDedicatedBoolean(
                context, PREF_KEY_ROW_SWIPE_UNDO_ENABLED, DEFAULT_ROW_SWIPE_UNDO_ENABLED);
    }

    public static String normalizeRowSwipeUndoMode(String mode) {
        return ROW_SWIPE_MODE_DELETE_WORD.equals(mode)
                ? ROW_SWIPE_MODE_DELETE_WORD
                : ROW_SWIPE_MODE_UNDO_REDO;
    }

    public static String readRowSwipeUndoMode(Context context) {
        return normalizeRowSwipeUndoMode(
                readDedicatedString(
                        context, PREF_KEY_ROW_SWIPE_UNDO_MODE, DEFAULT_ROW_SWIPE_UNDO_MODE));
    }

    public static String normalizeRowSwipeUndoRows(String rows) {
        if (ROW_SWIPE_ROWS_SECOND_ONLY.equals(rows)) return ROW_SWIPE_ROWS_SECOND_ONLY;
        if (ROW_SWIPE_ROWS_THIRD_ONLY.equals(rows)) return ROW_SWIPE_ROWS_THIRD_ONLY;
        return ROW_SWIPE_ROWS_BOTH;
    }

    public static String readRowSwipeUndoRows(Context context) {
        return normalizeRowSwipeUndoRows(
                readDedicatedString(
                        context, PREF_KEY_ROW_SWIPE_UNDO_ROWS, DEFAULT_ROW_SWIPE_UNDO_ROWS));
    }

    public static boolean readCursorEditingEnabled(Context context) {
        return readLiveBoolean(
                context, PREF_KEY_CURSOR_EDITING_ENABLED, DEFAULT_CURSOR_EDITING_ENABLED);
    }

    public static boolean readReselectAfterEditEnabled(Context context) {
        return readLiveBoolean(
                context, PREF_KEY_RESELECT_AFTER_EDIT, DEFAULT_RESELECT_AFTER_EDIT);
    }

    public static boolean readSmartCursorAfterEditEnabled(Context context) {
        return readDedicatedBoolean(
                context, PREF_KEY_SMART_CURSOR_AFTER_EDIT, DEFAULT_SMART_CURSOR_AFTER_EDIT);
    }

    public static boolean readPreserveTranscriptOnUndoEnabled(Context context) {
        return readDedicatedBoolean(
                context,
                PREF_KEY_PRESERVE_TRANSCRIPT_ON_UNDO,
                DEFAULT_PRESERVE_TRANSCRIPT_ON_UNDO);
    }

    public static boolean readStrictBiasingGuardEnabled(Context context) {
        return readDedicatedBoolean(
                context, PREF_KEY_STRICT_BIASING_GUARD, DEFAULT_STRICT_BIASING_GUARD);
    }

    public static boolean readDualStreamArbitrationEnabled(Context context) {
        return readDedicatedBoolean(
                context, PREF_KEY_DUAL_STREAM_ARBITRATION, DEFAULT_DUAL_STREAM_ARBITRATION);
    }

    public static boolean readAppContextEnabled(Context context) {
        return readLiveBoolean(
                context, PREF_KEY_APP_CONTEXT_ENABLED, DEFAULT_APP_CONTEXT_ENABLED);
    }

    public static boolean readAutoParallelRetryEnabled(Context context) {
        return readLiveBoolean(
                context, PREF_KEY_AUTO_PARALLEL_RETRY, DEFAULT_AUTO_PARALLEL_RETRY);
    }

    public static boolean readLivePreviewEnabled(Context context) {
        return readDedicatedBoolean(
                context, PREF_KEY_LIVE_PREVIEW_ENABLED, DEFAULT_LIVE_PREVIEW_ENABLED);
    }

    public static String normalizeLivePreviewStyle(String style) {
        if (LIVE_PREVIEW_STYLE_DOCKED.equalsIgnoreCase(style)) {
            return LIVE_PREVIEW_STYLE_DOCKED;
        }
        return LIVE_PREVIEW_STYLE_PILL;
    }

    public static String readLivePreviewStyle(Context context) {
        SharedPreferences prefs = preferencesOrNull(context);
        if (prefs == null) {
            return DEFAULT_LIVE_PREVIEW_STYLE;
        }
        try {
            return normalizeLivePreviewStyle(
                    prefs.getString(PREF_KEY_LIVE_PREVIEW_STYLE, DEFAULT_LIVE_PREVIEW_STYLE));
        } catch (Throwable ignored) {
            return DEFAULT_LIVE_PREVIEW_STYLE;
        }
    }

    public static String normalizeLivePreviewLanguageMode(String mode) {
        if (LIVE_PREVIEW_LANG_AUTO.equalsIgnoreCase(mode)) {
            return LIVE_PREVIEW_LANG_AUTO;
        }
        return LIVE_PREVIEW_LANG_FAST;
    }

    public static String readLivePreviewLanguageMode(Context context) {
        SharedPreferences prefs = preferencesOrNull(context);
        if (prefs == null) {
            return DEFAULT_LIVE_PREVIEW_LANGUAGE_MODE;
        }
        try {
            return normalizeLivePreviewLanguageMode(
                    prefs.getString(
                            PREF_KEY_LIVE_PREVIEW_LANGUAGE_MODE,
                            DEFAULT_LIVE_PREVIEW_LANGUAGE_MODE));
        } catch (Throwable ignored) {
            return DEFAULT_LIVE_PREVIEW_LANGUAGE_MODE;
        }
    }

    public static boolean readLivePreviewCompact(Context context) {
        return readDedicatedBoolean(
                context, PREF_KEY_LIVE_PREVIEW_COMPACT, DEFAULT_LIVE_PREVIEW_COMPACT);
    }

    public static boolean readLivePreviewShowWhileWaiting(Context context) {
        return readDedicatedBoolean(
                context,
                PREF_KEY_LIVE_PREVIEW_SHOW_WHILE_WAITING,
                DEFAULT_LIVE_PREVIEW_SHOW_WHILE_WAITING);
    }

    public static int readMaxSessionSeconds(Context context) {
        SharedPreferences prefs = preferencesOrNull(context);
        if (prefs == null) {
            return DEFAULT_MAX_SESSION_SECONDS;
        }
        try {
            return normalizeMaxSessionSeconds(
                    prefs.getInt(PREF_KEY_MAX_SESSION_SECONDS, DEFAULT_MAX_SESSION_SECONDS));
        } catch (Throwable ignored) {
            return DEFAULT_MAX_SESSION_SECONDS;
        }
    }

    public static int normalizeMaxSessionSeconds(int seconds) {
        if (seconds <= 0) {
            return 0;
        }
        if (seconds < MIN_CUSTOM_SESSION_SECONDS) {
            return MIN_CUSTOM_SESSION_SECONDS;
        }
        return Math.min(seconds, MAX_CUSTOM_SESSION_SECONDS);
    }

    public static boolean readStripTrailingPeriod(Context context) {
        return readDedicatedBoolean(
                context, PREF_KEY_STRIP_TRAILING_PERIOD, DEFAULT_STRIP_TRAILING_PERIOD);
    }

    public static boolean readVoiceSendEnabled(Context context) {
        return readDedicatedBoolean(
                context, PREF_KEY_VOICE_SEND_ENABLED, DEFAULT_VOICE_SEND_ENABLED);
    }

    public static String readVoiceSendTriggers(Context context) {
        return readDedicatedString(
                context, PREF_KEY_VOICE_SEND_TRIGGERS, DEFAULT_VOICE_SEND_TRIGGERS);
    }

    public static boolean readVoiceSearchEnabled(Context context) {
        return readDedicatedBoolean(
                context, PREF_KEY_VOICE_SEARCH_ENABLED, DEFAULT_VOICE_SEARCH_ENABLED);
    }

    public static String readVoiceSearchTriggers(Context context) {
        return readDedicatedString(
                context, PREF_KEY_VOICE_SEARCH_TRIGGERS, DEFAULT_VOICE_SEARCH_TRIGGERS);
    }

    public static boolean readSearchStripTrailingPeriod(Context context) {
        return readDedicatedBoolean(
                context,
                PREF_KEY_SEARCH_STRIP_TRAILING_PERIOD,
                DEFAULT_SEARCH_STRIP_TRAILING_PERIOD);
    }

    public static boolean readAutoSearchOnCommitEnabled(Context context) {
        return readDedicatedBoolean(
                context, PREF_KEY_AUTO_SEARCH_ON_COMMIT, DEFAULT_AUTO_SEARCH_ON_COMMIT);
    }

    public static Set<String> readAutoSearchApps(Context context) {
        String raw = readDedicatedString(context, PREF_KEY_AUTO_SEARCH_APPS, "");
        if (raw == null || raw.trim().isEmpty()) {
            return Collections.emptySet();
        }
        try {
            JSONArray array = new JSONArray(raw);
            LinkedHashSet<String> out = new LinkedHashSet<String>();
            for (int i = 0; i < array.length(); i++) {
                String pkg = array.optString(i, "").trim();
                if (!pkg.isEmpty()) {
                    out.add(pkg);
                }
            }
            return Collections.unmodifiableSet(out);
        } catch (Throwable err) {
            logWarningSafely("Failed to parse auto-search app list", err);
            return Collections.emptySet();
        }
    }

    public static boolean isAutoSearchAppSelected(Context context, String packageName) {
        if (context == null || packageName == null) {
            return false;
        }
        String trimmed = packageName.trim();
        if (trimmed.isEmpty()) {
            return false;
        }
        return readAutoSearchApps(context).contains(trimmed);
    }

    public static boolean readHistoryEnabled(Context context) {
        return readDedicatedBoolean(
                context, PREF_KEY_HISTORY_ENABLED, DEFAULT_HISTORY_ENABLED);
    }

    public static boolean readStatsEnabled(Context context) {
        return readDedicatedBoolean(
                context, PREF_KEY_STATS_ENABLED, DEFAULT_STATS_ENABLED);
    }

    public static boolean readToolbarButtonEnabled(Context context) {
        return readDedicatedBoolean(
                context, PREF_KEY_TOOLBAR_BUTTON_ENABLED, DEFAULT_TOOLBAR_BUTTON_ENABLED);
    }

    public static boolean readSpacebarLongPressRamblerEnabled(Context context) {
        return readDedicatedBoolean(
                context,
                PREF_KEY_SPACEBAR_LONG_PRESS_RAMBLER,
                DEFAULT_SPACEBAR_LONG_PRESS_RAMBLER);
    }

    public static String normalizeSpacebarLongPressMode(String mode) {
        if (SPACEBAR_MODE_HOLD.equals(mode)) {
            return SPACEBAR_MODE_HOLD;
        }
        if (SPACEBAR_MODE_TOGGLE.equals(mode)) {
            return SPACEBAR_MODE_TOGGLE;
        }
        return SPACEBAR_MODE_HYBRID;
    }

    public static String readSpacebarLongPressMode(Context context) {
        return normalizeSpacebarLongPressMode(readDedicatedString(
                context,
                PREF_KEY_SPACEBAR_LONG_PRESS_MODE,
                DEFAULT_SPACEBAR_LONG_PRESS_MODE));
    }

    public static boolean readSpacebarGesturesEnabled(Context context) {
        return readDedicatedBoolean(
                context,
                PREF_KEY_SPACEBAR_GESTURES_ENABLED,
                DEFAULT_SPACEBAR_GESTURES_ENABLED);
    }

    public static boolean readPauseResumeEnabled(Context context) {
        return readDedicatedBoolean(
                context,
                PREF_KEY_PAUSE_RESUME_ENABLED,
                DEFAULT_PAUSE_RESUME_ENABLED);
    }

    public static boolean readVoiceTranslateEnabled(Context context) {
        return readDedicatedBoolean(
                context,
                PREF_KEY_VOICE_TRANSLATE_ENABLED,
                DEFAULT_VOICE_TRANSLATE_ENABLED);
    }

    public static String readVoiceTranslateDefaultLang(Context context) {
        String raw = readDedicatedString(
                context,
                PREF_KEY_VOICE_TRANSLATE_DEFAULT_LANG,
                DEFAULT_VOICE_TRANSLATE_DEFAULT_LANG);
        return raw == null ? "" : raw.trim();
    }

    public static boolean readByokApplyAppRulesEnabled(Context context) {
        return readDedicatedBoolean(
                context,
                PREF_KEY_BYOK_APPLY_APP_RULES,
                DEFAULT_BYOK_APPLY_APP_RULES);
    }

    public static boolean readDynamicTemplatesEnabled(Context context) {
        return readDedicatedBoolean(
                context,
                PREF_KEY_DYNAMIC_TEMPLATES_ENABLED,
                DEFAULT_DYNAMIC_TEMPLATES_ENABLED);
    }

    public static boolean readCustomPostPromptsEnabled(Context context) {
        return readDedicatedBoolean(
                context,
                PREF_KEY_CUSTOM_POST_PROMPTS_ENABLED,
                DEFAULT_CUSTOM_POST_PROMPTS_ENABLED);
    }

    public static boolean readPostActionChipsEnabled(Context context) {
        return readDedicatedBoolean(
                context,
                PREF_KEY_POST_ACTION_CHIPS_ENABLED,
                DEFAULT_POST_ACTION_CHIPS_ENABLED);
    }

    public static String normalizePostActionChipsMode(String mode) {
        if (POST_ACTION_CHIPS_MODE_AUTO.equals(mode)) {
            return POST_ACTION_CHIPS_MODE_AUTO;
        }
        return POST_ACTION_CHIPS_MODE_TOOLBAR;
    }

    public static String readPostActionChipsMode(Context context) {
        return normalizePostActionChipsMode(readDedicatedString(
                context,
                PREF_KEY_POST_ACTION_CHIPS_MODE,
                DEFAULT_POST_ACTION_CHIPS_MODE));
    }

    public static boolean isPostActionChipsAutoAfterDictation(Context context) {
        return readPostActionChipsEnabled(context)
                && POST_ACTION_CHIPS_MODE_AUTO.equals(readPostActionChipsMode(context));
    }

    public static int normalizePostActionChipsAutoTimeoutSeconds(int seconds) {
        if (seconds <= 0) {
            return DEFAULT_POST_ACTION_CHIPS_AUTO_TIMEOUT_SEC;
        }
        return Math.max(
                MIN_POST_ACTION_CHIPS_AUTO_TIMEOUT_SEC,
                Math.min(MAX_POST_ACTION_CHIPS_AUTO_TIMEOUT_SEC, seconds));
    }

    public static int readPostActionChipsAutoTimeoutSeconds(Context context) {
        SharedPreferences prefs = preferencesOrNull(context);
        if (prefs == null || !prefs.contains(PREF_KEY_POST_ACTION_CHIPS_AUTO_TIMEOUT_SEC)) {
            return DEFAULT_POST_ACTION_CHIPS_AUTO_TIMEOUT_SEC;
        }
        try {
            return normalizePostActionChipsAutoTimeoutSeconds(
                    prefs.getInt(
                            PREF_KEY_POST_ACTION_CHIPS_AUTO_TIMEOUT_SEC,
                            DEFAULT_POST_ACTION_CHIPS_AUTO_TIMEOUT_SEC));
        } catch (Throwable ignored) {
            return DEFAULT_POST_ACTION_CHIPS_AUTO_TIMEOUT_SEC;
        }
    }

    public static long readPostActionChipsAutoTimeoutMs(Context context) {
        return readPostActionChipsAutoTimeoutSeconds(context) * 1000L;
    }

    public static boolean readPreferNativeIndicScript(Context context) {
        return readDedicatedBoolean(context, PREF_KEY_PREFER_NATIVE_INDIC_SCRIPT, false);
    }

    public static String normalizeScriptPolicyMode(String raw) {
        if (raw == null) return DEFAULT_SCRIPT_POLICY_MODE;
        String value = raw.trim().toLowerCase(java.util.Locale.ROOT);
        switch (value) {
            case SCRIPT_POLICY_NATIVE:
            case SCRIPT_POLICY_HINGLISH:
            case SCRIPT_POLICY_ENGLISH:
            case SCRIPT_POLICY_OFF:
            case SCRIPT_POLICY_AUTO:
                return value;
            default:
                return DEFAULT_SCRIPT_POLICY_MODE;
        }
    }

    public static String readScriptPolicyMode(Context context) {
        String raw = readDedicatedString(
                context, PREF_KEY_SCRIPT_POLICY_MODE, DEFAULT_SCRIPT_POLICY_MODE);
        return normalizeScriptPolicyMode(raw);
    }

    public static boolean writeScriptPolicyMode(Context context, String mode) {
        return writeDedicatedString(
                context, PREF_KEY_SCRIPT_POLICY_MODE, normalizeScriptPolicyMode(mode));
    }

    public static boolean readHinglishZwnjKeyEnabled(Context context) {
        return readDedicatedBoolean(
                context,
                PREF_KEY_HINGLISH_ZWNJ_KEY_ENABLED,
                DEFAULT_HINGLISH_ZWNJ_KEY_ENABLED);
    }

    public static boolean writeHinglishZwnjKeyEnabled(Context context, boolean enabled) {
        boolean ok = writeDedicatedBoolean(
                context, PREF_KEY_HINGLISH_ZWNJ_KEY_ENABLED, enabled);
        RamblerHinglishLayoutRuntime.onPreferenceChanged(enabled);
        return ok;
    }

    public static boolean readPhoneticEngineEnabled(Context context) {
        return readDedicatedBoolean(
                context, PREF_KEY_PHONETIC_ENGINE_ENABLED, DEFAULT_PHONETIC_ENGINE_ENABLED);
    }

    public static boolean writePhoneticEngineEnabled(Context context, boolean enabled) {
        return writeDedicatedBoolean(context, PREF_KEY_PHONETIC_ENGINE_ENABLED, enabled);
    }

    public static boolean readPhoneticHinglishToDevanagari(Context context) {
        return readDedicatedBoolean(context, PREF_KEY_PHONETIC_HINGLISH_TO_DEVANAGARI, false);
    }

    public static boolean writePhoneticHinglishToDevanagari(Context context, boolean enabled) {
        return writeDedicatedBoolean(context, PREF_KEY_PHONETIC_HINGLISH_TO_DEVANAGARI, enabled);
    }

    public static boolean readPhoneticDevanagariToHinglish(Context context) {
        return readDedicatedBoolean(context, PREF_KEY_PHONETIC_DEVANAGARI_TO_HINGLISH, false);
    }

    public static boolean writePhoneticDevanagariToHinglish(Context context, boolean enabled) {
        return writeDedicatedBoolean(context, PREF_KEY_PHONETIC_DEVANAGARI_TO_HINGLISH, enabled);
    }

    public static boolean readPhoneticDevanagariDigits(Context context) {
        return readDedicatedBoolean(context, PREF_KEY_PHONETIC_DEVANAGARI_DIGITS, false);
    }

    public static boolean writePhoneticDevanagariDigits(Context context, boolean enabled) {
        return writeDedicatedBoolean(context, PREF_KEY_PHONETIC_DEVANAGARI_DIGITS, enabled);
    }

    public static boolean readDictationHapticsEnabled(Context context) {
        return readDedicatedBoolean(
                context, PREF_KEY_DICTATION_HAPTICS_ENABLED, DEFAULT_DICTATION_HAPTICS_ENABLED);
    }

    public static boolean readDictationSoundsEnabled(Context context) {
        return readDedicatedBoolean(
                context, PREF_KEY_DICTATION_SOUNDS_ENABLED, DEFAULT_DICTATION_SOUNDS_ENABLED);
    }

    public static String normalizeDictationSoundsStyle(String style) {
        if (SOUND_STYLE_CLICK.equals(style)) {
            return SOUND_STYLE_CLICK;
        }
        if (SOUND_STYLE_WOOD.equals(style)) {
            return SOUND_STYLE_WOOD;
        }
        if (SOUND_STYLE_THOCK.equals(style)) {
            return SOUND_STYLE_THOCK;
        }
        if (SOUND_STYLE_CLASSIC.equals(style)) {
            return SOUND_STYLE_CLASSIC;
        }
        return SOUND_STYLE_SOFT;
    }

    public static String readDictationSoundsStyle(Context context) {
        return normalizeDictationSoundsStyle(readDedicatedString(
                context, PREF_KEY_DICTATION_SOUNDS_STYLE, DEFAULT_DICTATION_SOUNDS_STYLE));
    }

    public static String normalizeDictationSoundsVolume(String volume) {
        if (SOUND_VOLUME_MEDIUM.equals(volume)) {
            return SOUND_VOLUME_MEDIUM;
        }
        if (SOUND_VOLUME_LOUD.equals(volume)) {
            return SOUND_VOLUME_LOUD;
        }
        return SOUND_VOLUME_SUBTLE;
    }

    public static String readDictationSoundsVolume(Context context) {
        return normalizeDictationSoundsVolume(readDedicatedString(
                context, PREF_KEY_DICTATION_SOUNDS_VOLUME, DEFAULT_DICTATION_SOUNDS_VOLUME));
    }

    public static boolean readDictationSoundsHeadphonesOnly(Context context) {
        return readDedicatedBoolean(
                context,
                PREF_KEY_DICTATION_SOUNDS_HEADPHONES_ONLY,
                DEFAULT_DICTATION_SOUNDS_HEADPHONES_ONLY);
    }

    public static boolean readMinimizeKeyboardButtonEnabled(Context context) {
        return readDedicatedBoolean(
                context,
                PREF_KEY_MINIMIZE_KEYBOARD_BUTTON,
                DEFAULT_MINIMIZE_KEYBOARD_BUTTON);
    }

    public static boolean readSurviveScreenRotation(Context context) {
        return readDedicatedBoolean(
                context, "pref_rambler_survive_screen_rotation", DEFAULT_SURVIVE_SCREEN_ROTATION);
    }

    public static boolean readRescueDetachedTranscript(Context context) {
        return readDedicatedBoolean(context, "pref_rambler_rescue_detached_transcript", false);
    }

    public static boolean readAutoLearnFixesEnabled(Context context) {
        return readDedicatedBoolean(
                context, PREF_KEY_AUTO_LEARN_FIXES, DEFAULT_AUTO_LEARN_FIXES);
    }

    public static boolean readAutoLearnToastEnabled(Context context) {
        return readDedicatedBoolean(
                context, PREF_KEY_AUTO_LEARN_TOAST, DEFAULT_AUTO_LEARN_TOAST);
    }

    public static boolean readWritingToolsPromptFixEnabled(Context context) {
        return readDedicatedBoolean(
                context, PREF_KEY_WRITING_TOOLS_PROMPT_FIX, DEFAULT_WRITING_TOOLS_PROMPT_FIX);
    }

    public static boolean readWritingToolsSavedPromptsBarEnabled(Context context) {
        return readDedicatedBoolean(
                context,
                PREF_KEY_WRITING_TOOLS_SAVED_PROMPTS_BAR,
                DEFAULT_WRITING_TOOLS_SAVED_PROMPTS_BAR);
    }

    public static int readTypingBaselineWpm(Context context) {
        SharedPreferences prefs = preferencesOrNull(context);
        if (prefs == null) {
            return DEFAULT_TYPING_BASELINE_WPM;
        }
        try {
            return clampTypingBaselineWpm(
                    prefs.getInt(PREF_KEY_TYPING_BASELINE_WPM, DEFAULT_TYPING_BASELINE_WPM));
        } catch (Throwable ignored) {
            return DEFAULT_TYPING_BASELINE_WPM;
        }
    }

    public static int clampTypingBaselineWpm(int wpm) {
        if (wpm < MIN_TYPING_BASELINE_WPM) {
            return MIN_TYPING_BASELINE_WPM;
        }
        return Math.min(wpm, MAX_TYPING_BASELINE_WPM);
    }

    public static boolean writeUseDictionaryWords(Context context, boolean enabled) {
        RamblerFlagRuntime.seedApplicationContext(context);
        final boolean[] ok = new boolean[1];
        RamblerFlagRuntime.runWithoutPrefListenerRefresh(
                () -> ok[0] = writeLiveBoolean(context, PREF_KEY_USE_DICTIONARY_WORDS, enabled));
        boolean hadNativeOverride = !readLastNativeBiasingOverride(context).isEmpty();
        if (hadNativeOverride) {
            writeLastNativeBiasingOverride(context, Boolean.toString(enabled));
        }
        boolean syncedNative = RamblerFlagRuntime.syncSendWordsNativeOverride(context, enabled);
        if (syncedNative && !hadNativeOverride) {
            writeLastNativeBiasingOverride(context, Boolean.toString(enabled));
        }
        RamblerPreferenceLauncher.syncLiveBiasingSwitchUi(enabled);
        RamblerFlagRuntime.refreshLiveFlags();
        return ok[0];
    }

    static boolean syncUseDictionaryWordsFromNativeOverride(Context context, boolean enabled) {
        // Persist the marker before writing live prefs and suppress listener re-entry so tapping
        // Gboard's native switch performs a single flag recompute instead of re-entering flag.x().
        writeLastNativeBiasingOverride(context, Boolean.toString(enabled));
        final boolean[] ok = new boolean[1];
        RamblerFlagRuntime.runWithoutPrefListenerRefresh(
                () -> ok[0] = writeLiveBoolean(context, PREF_KEY_USE_DICTIONARY_WORDS, enabled));
        return ok[0];
    }

    static String readLastNativeBiasingOverride(Context context) {
        String value = readDedicatedString(context, PREF_KEY_LAST_NATIVE_BIASING_OVERRIDE, "");
        return value == null ? "" : value.trim();
    }

    static boolean writeLastNativeBiasingOverride(Context context, String value) {
        return writeDedicatedString(
                context, PREF_KEY_LAST_NATIVE_BIASING_OVERRIDE, value == null ? "" : value.trim());
    }

    public static boolean writeAppendOnly(Context context, boolean enabled) {
        RamblerFlagRuntime.seedApplicationContext(context);
        boolean ok = writeLiveBoolean(context, PREF_KEY_APPEND_ONLY, enabled);
        RamblerFlagRuntime.refreshLiveFlags();
        return ok;
    }

    public static boolean writeUnlimitedUndoEnabled(Context context, boolean enabled) {
        RamblerFlagRuntime.seedApplicationContext(context);
        boolean ok = writeDedicatedBoolean(context, PREF_KEY_UNLIMITED_UNDO_ENABLED, enabled);
        RamblerFlagRuntime.refreshLiveFlags();
        return ok;
    }

    public static boolean writeProactiveUndoEnabled(Context context, boolean enabled) {
        RamblerFlagRuntime.seedApplicationContext(context);
        boolean ok = writeDedicatedBoolean(context, PREF_KEY_PROACTIVE_UNDO_ENABLED, enabled);
        RamblerFlagRuntime.refreshLiveFlags();
        return ok;
    }

    public static boolean writeRowSwipeUndoEnabled(Context context, boolean enabled) {
        boolean ok = writeDedicatedBoolean(context, PREF_KEY_ROW_SWIPE_UNDO_ENABLED, enabled);
        RamblerRowSwipeRuntime.invalidateSettingsCache();
        return ok;
    }

    public static boolean writeRowSwipeUndoMode(Context context, String mode) {
        boolean ok = writeDedicatedString(
                context,
                PREF_KEY_ROW_SWIPE_UNDO_MODE,
                normalizeRowSwipeUndoMode(mode));
        RamblerRowSwipeRuntime.invalidateSettingsCache();
        return ok;
    }

    public static boolean writeRowSwipeUndoRows(Context context, String rows) {
        boolean ok = writeDedicatedString(
                context,
                PREF_KEY_ROW_SWIPE_UNDO_ROWS,
                normalizeRowSwipeUndoRows(rows));
        RamblerRowSwipeRuntime.invalidateSettingsCache();
        return ok;
    }

    public static boolean writeCursorEditingEnabled(Context context, boolean enabled) {
        RamblerFlagRuntime.seedApplicationContext(context);
        boolean ok = writeLiveBoolean(context, PREF_KEY_CURSOR_EDITING_ENABLED, enabled);
        RamblerFlagRuntime.refreshLiveFlags();
        return ok;
    }

    public static boolean writeReselectAfterEditEnabled(Context context, boolean enabled) {
        RamblerFlagRuntime.seedApplicationContext(context);
        boolean ok = writeLiveBoolean(context, PREF_KEY_RESELECT_AFTER_EDIT, enabled);
        RamblerFlagRuntime.refreshLiveFlags();
        return ok;
    }

    public static boolean writeSmartCursorAfterEditEnabled(Context context, boolean enabled) {
        RamblerFlagRuntime.seedApplicationContext(context);
        boolean ok = writeDedicatedBoolean(context, PREF_KEY_SMART_CURSOR_AFTER_EDIT, enabled);
        RamblerFlagRuntime.refreshLiveFlags();
        return ok;
    }

    public static boolean writePreserveTranscriptOnUndoEnabled(Context context, boolean enabled) {
        RamblerFlagRuntime.seedApplicationContext(context);
        boolean ok = writeDedicatedBoolean(
                context, PREF_KEY_PRESERVE_TRANSCRIPT_ON_UNDO, enabled);
        RamblerFlagRuntime.refreshLiveFlags();
        return ok;
    }

    public static boolean writeStrictBiasingGuardEnabled(Context context, boolean enabled) {
        RamblerFlagRuntime.seedApplicationContext(context);
        boolean ok = writeDedicatedBoolean(context, PREF_KEY_STRICT_BIASING_GUARD, enabled);
        RamblerFlagRuntime.refreshLiveFlags();
        return ok;
    }

    public static boolean writeDualStreamArbitrationEnabled(Context context, boolean enabled) {
        RamblerFlagRuntime.seedApplicationContext(context);
        boolean ok = writeDedicatedBoolean(context, PREF_KEY_DUAL_STREAM_ARBITRATION, enabled);
        RamblerFlagRuntime.refreshLiveFlags();
        return ok;
    }

    public static boolean writeAppContextEnabled(Context context, boolean enabled) {
        RamblerFlagRuntime.seedApplicationContext(context);
        boolean ok = writeLiveBoolean(context, PREF_KEY_APP_CONTEXT_ENABLED, enabled);
        RamblerFlagRuntime.refreshLiveFlags();
        return ok;
    }

    public static boolean writeAutoParallelRetryEnabled(Context context, boolean enabled) {
        RamblerFlagRuntime.seedApplicationContext(context);
        boolean ok = writeLiveBoolean(context, PREF_KEY_AUTO_PARALLEL_RETRY, enabled);
        RamblerFlagRuntime.refreshLiveFlags();
        return ok;
    }

    public static boolean writeLivePreviewEnabled(Context context, boolean enabled) {
        RamblerFlagRuntime.seedApplicationContext(context);
        return writeDedicatedBoolean(context, PREF_KEY_LIVE_PREVIEW_ENABLED, enabled);
    }

    public static boolean writeLivePreviewStyle(Context context, String style) {
        SharedPreferences prefs = preferencesOrNull(context);
        if (prefs == null) {
            return false;
        }
        return prefs.edit()
                .putString(PREF_KEY_LIVE_PREVIEW_STYLE, normalizeLivePreviewStyle(style))
                .commit();
    }

    public static boolean writeLivePreviewLanguageMode(Context context, String mode) {
        SharedPreferences prefs = preferencesOrNull(context);
        if (prefs == null) {
            return false;
        }
        return prefs.edit()
                .putString(
                        PREF_KEY_LIVE_PREVIEW_LANGUAGE_MODE,
                        normalizeLivePreviewLanguageMode(mode))
                .commit();
    }

    public static boolean writeLivePreviewCompact(Context context, boolean compact) {
        return writeDedicatedBoolean(context, PREF_KEY_LIVE_PREVIEW_COMPACT, compact);
    }

    public static boolean writeLivePreviewShowWhileWaiting(Context context, boolean show) {
        return writeDedicatedBoolean(context, PREF_KEY_LIVE_PREVIEW_SHOW_WHILE_WAITING, show);
    }

    public static boolean writeMaxSessionSeconds(Context context, int seconds) {
        RamblerFlagRuntime.seedApplicationContext(context);
        SharedPreferences prefs = preferencesOrNull(context);
        if (prefs == null) {
            return false;
        }
        boolean ok = prefs.edit()
                .putInt(PREF_KEY_MAX_SESSION_SECONDS, normalizeMaxSessionSeconds(seconds))
                .commit();
        RamblerFlagRuntime.refreshLiveFlags();
        return ok;
    }

    public static boolean writeStripTrailingPeriod(Context context, boolean enabled) {
        return writeDedicatedBoolean(context, PREF_KEY_STRIP_TRAILING_PERIOD, enabled);
    }

    public static String readUiLanguage(Context context) {
        SharedPreferences prefs = preferencesOrNull(context);
        if (prefs == null) {
            return UI_LANGUAGE_SYSTEM;
        }
        String raw = prefs.getString(PREF_KEY_UI_LANGUAGE, UI_LANGUAGE_SYSTEM);
        if (raw == null || raw.trim().isEmpty()) {
            return UI_LANGUAGE_SYSTEM;
        }
        return raw.trim();
    }

    public static boolean writeUiLanguage(Context context, String languageTag) {
        SharedPreferences prefs = preferencesOrNull(context);
        if (prefs == null) {
            return false;
        }
        String normalized = (languageTag == null || languageTag.trim().isEmpty())
                ? UI_LANGUAGE_SYSTEM
                : languageTag.trim();
        return prefs.edit().putString(PREF_KEY_UI_LANGUAGE, normalized).commit();
    }

    public static boolean writeVoiceSendEnabled(Context context, boolean enabled) {
        return writeDedicatedBoolean(context, PREF_KEY_VOICE_SEND_ENABLED, enabled);
    }

    public static boolean writeVoiceSendTriggers(Context context, String triggers) {
        String normalized = triggers == null ? "" : triggers.trim();
        return writeDedicatedString(context, PREF_KEY_VOICE_SEND_TRIGGERS, normalized);
    }

    public static boolean writeVoiceSearchEnabled(Context context, boolean enabled) {
        return writeDedicatedBoolean(context, PREF_KEY_VOICE_SEARCH_ENABLED, enabled);
    }

    public static boolean writeVoiceSearchTriggers(Context context, String triggers) {
        String normalized = triggers == null ? "" : triggers.trim();
        return writeDedicatedString(context, PREF_KEY_VOICE_SEARCH_TRIGGERS, normalized);
    }

    public static boolean writeSearchStripTrailingPeriod(Context context, boolean enabled) {
        return writeDedicatedBoolean(context, PREF_KEY_SEARCH_STRIP_TRAILING_PERIOD, enabled);
    }

    public static boolean writeAutoSearchOnCommitEnabled(Context context, boolean enabled) {
        return writeDedicatedBoolean(context, PREF_KEY_AUTO_SEARCH_ON_COMMIT, enabled);
    }

    public static boolean writeAutoSearchApps(Context context, Collection<String> packages) {
        LinkedHashSet<String> cleaned = new LinkedHashSet<String>();
        if (packages != null) {
            for (String pkg : packages) {
                if (pkg != null && !pkg.trim().isEmpty()) {
                    cleaned.add(pkg.trim());
                }
            }
        }
        JSONArray array = new JSONArray();
        for (String pkg : cleaned) {
            array.put(pkg);
        }
        return writeDedicatedString(context, PREF_KEY_AUTO_SEARCH_APPS, array.toString());
    }

    public static boolean writeHistoryEnabled(Context context, boolean enabled) {
        return writeDedicatedBoolean(context, PREF_KEY_HISTORY_ENABLED, enabled);
    }

    public static boolean writeStatsEnabled(Context context, boolean enabled) {
        return writeDedicatedBoolean(context, PREF_KEY_STATS_ENABLED, enabled);
    }

    public static boolean writeToolbarButtonEnabled(Context context, boolean enabled) {
        return writeDedicatedBoolean(context, PREF_KEY_TOOLBAR_BUTTON_ENABLED, enabled);
    }

    public static boolean writeSpacebarLongPressRamblerEnabled(Context context, boolean enabled) {
        return writeDedicatedBoolean(context, PREF_KEY_SPACEBAR_LONG_PRESS_RAMBLER, enabled);
    }

    public static boolean writeSpacebarLongPressMode(Context context, String mode) {
        return writeDedicatedString(
                context,
                PREF_KEY_SPACEBAR_LONG_PRESS_MODE,
                normalizeSpacebarLongPressMode(mode));
    }

    public static boolean writeSpacebarGesturesEnabled(Context context, boolean enabled) {
        return writeDedicatedBoolean(context, PREF_KEY_SPACEBAR_GESTURES_ENABLED, enabled);
    }

    public static boolean writePauseResumeEnabled(Context context, boolean enabled) {
        return writeDedicatedBoolean(context, PREF_KEY_PAUSE_RESUME_ENABLED, enabled);
    }

    public static boolean writeVoiceTranslateEnabled(Context context, boolean enabled) {
        return writeDedicatedBoolean(context, PREF_KEY_VOICE_TRANSLATE_ENABLED, enabled);
    }

    public static boolean writeVoiceTranslateDefaultLang(Context context, String language) {
        return writeDedicatedString(
                context,
                PREF_KEY_VOICE_TRANSLATE_DEFAULT_LANG,
                language == null ? "" : language.trim());
    }

    public static boolean writeByokApplyAppRulesEnabled(Context context, boolean enabled) {
        return writeDedicatedBoolean(context, PREF_KEY_BYOK_APPLY_APP_RULES, enabled);
    }

    public static boolean writeDynamicTemplatesEnabled(Context context, boolean enabled) {
        return writeDedicatedBoolean(context, PREF_KEY_DYNAMIC_TEMPLATES_ENABLED, enabled);
    }

    public static boolean writeCustomPostPromptsEnabled(Context context, boolean enabled) {
        return writeDedicatedBoolean(context, PREF_KEY_CUSTOM_POST_PROMPTS_ENABLED, enabled);
    }

    public static boolean writePostActionChipsEnabled(Context context, boolean enabled) {
        return writeDedicatedBoolean(context, PREF_KEY_POST_ACTION_CHIPS_ENABLED, enabled);
    }

    public static boolean writePostActionChipsMode(Context context, String mode) {
        return writeDedicatedString(
                context,
                PREF_KEY_POST_ACTION_CHIPS_MODE,
                normalizePostActionChipsMode(mode));
    }

    public static boolean writePostActionChipsAutoTimeoutSeconds(Context context, int seconds) {
        try {
            SharedPreferences prefs = preferencesOrNull(context);
            return prefs != null
                    && prefs.edit()
                    .putInt(
                            PREF_KEY_POST_ACTION_CHIPS_AUTO_TIMEOUT_SEC,
                            normalizePostActionChipsAutoTimeoutSeconds(seconds))
                    .commit();
        } catch (Throwable err) {
            logWarningSafely("Failed to persist post-action chips timeout", err);
            return false;
        }
    }

    public static boolean writePreferNativeIndicScript(Context context, boolean enabled) {
        return writeDedicatedBoolean(context, PREF_KEY_PREFER_NATIVE_INDIC_SCRIPT, enabled);
    }

    public static boolean writeDictationHapticsEnabled(Context context, boolean enabled) {
        return writeDedicatedBoolean(context, PREF_KEY_DICTATION_HAPTICS_ENABLED, enabled);
    }

    public static boolean writeDictationSoundsEnabled(Context context, boolean enabled) {
        if (!enabled) {
            RamblerDictationSounds.release();
        }
        return writeDedicatedBoolean(context, PREF_KEY_DICTATION_SOUNDS_ENABLED, enabled);
    }

    public static boolean writeDictationSoundsStyle(Context context, String style) {
        return writeDedicatedString(
                context,
                PREF_KEY_DICTATION_SOUNDS_STYLE,
                normalizeDictationSoundsStyle(style));
    }

    public static boolean writeDictationSoundsVolume(Context context, String volume) {
        return writeDedicatedString(
                context,
                PREF_KEY_DICTATION_SOUNDS_VOLUME,
                normalizeDictationSoundsVolume(volume));
    }

    public static boolean writeDictationSoundsHeadphonesOnly(Context context, boolean enabled) {
        return writeDedicatedBoolean(
                context, PREF_KEY_DICTATION_SOUNDS_HEADPHONES_ONLY, enabled);
    }

    public static boolean writeMinimizeKeyboardButtonEnabled(Context context, boolean enabled) {
        RamblerFlagRuntime.seedApplicationContext(context);
        boolean ok = writeDedicatedBoolean(
                context, PREF_KEY_MINIMIZE_KEYBOARD_BUTTON, enabled);
        RamblerFlagRuntime.refreshLiveFlags();
        return ok;
    }

    public static boolean writeSurviveScreenRotation(Context context, boolean enabled) {
        return writeDedicatedBoolean(context, "pref_rambler_survive_screen_rotation", enabled);
    }

    public static boolean writeRescueDetachedTranscript(Context context, boolean enabled) {
        return writeDedicatedBoolean(context, "pref_rambler_rescue_detached_transcript", enabled);
    }

    public static boolean writeAutoLearnFixesEnabled(Context context, boolean enabled) {
        if (!enabled) {
            RamblerLearnedFixesTracker.finishTracking();
        }
        return writeDedicatedBoolean(context, PREF_KEY_AUTO_LEARN_FIXES, enabled);
    }

    public static boolean writeAutoLearnToastEnabled(Context context, boolean enabled) {
        return writeDedicatedBoolean(context, PREF_KEY_AUTO_LEARN_TOAST, enabled);
    }

    public static boolean writeWritingToolsPromptFixEnabled(Context context, boolean enabled) {
        RamblerFlagRuntime.seedApplicationContext(context);
        boolean ok = writeDedicatedBoolean(context, PREF_KEY_WRITING_TOOLS_PROMPT_FIX, enabled);
        RamblerFlagRuntime.refreshLiveFlags();
        return ok;
    }

    public static boolean writeWritingToolsSavedPromptsBarEnabled(
            Context context, boolean enabled) {
        return writeDedicatedBoolean(
                context, PREF_KEY_WRITING_TOOLS_SAVED_PROMPTS_BAR, enabled);
    }

    public static boolean writeTypingBaselineWpm(Context context, int wpm) {
        try {
            SharedPreferences prefs = preferencesOrNull(context);
            return prefs != null
                    && prefs.edit()
                    .putInt(PREF_KEY_TYPING_BASELINE_WPM, clampTypingBaselineWpm(wpm))
                    .commit();
        } catch (Throwable err) {
            logWarningSafely("Failed to persist typing baseline WPM", err);
            return false;
        }
    }

    private static boolean readDedicatedBoolean(Context context, String key, boolean fallback) {
        SharedPreferences prefs = preferencesOrNull(context);
        Boolean val = readBooleanOrNull(prefs, key);
        return val != null ? val.booleanValue() : fallback;
    }

    private static boolean writeDedicatedBoolean(Context context, String key, boolean value) {
        try {
            SharedPreferences prefs = preferencesOrNull(context);
            return prefs != null && prefs.edit().putBoolean(key, value).commit();
        } catch (Throwable err) {
            logWarningSafely("Failed to persist setting " + key, err);
            return false;
        }
    }

    private static String readDedicatedString(Context context, String key, String fallback) {
        SharedPreferences prefs = preferencesOrNull(context);
        if (prefs == null) {
            return fallback;
        }
        try {
            if (!prefs.contains(key)) {
                return fallback;
            }
            String value = prefs.getString(key, fallback);
            return value == null ? fallback : value;
        } catch (Throwable ignored) {
            return fallback;
        }
    }

    private static boolean writeDedicatedString(Context context, String key, String value) {
        try {
            SharedPreferences prefs = preferencesOrNull(context);
            return prefs != null && prefs.edit().putString(key, value == null ? "" : value).commit();
        } catch (Throwable err) {
            logWarningSafely("Failed to persist setting " + key, err);
            return false;
        }
    }

    public static boolean readAutoSyncContactsEnabled(Context context) {
        return readDedicatedBoolean(
                context, PREF_KEY_AUTO_SYNC_CONTACTS, DEFAULT_AUTO_SYNC_CONTACTS);
    }

    public static boolean writeAutoSyncContactsEnabled(Context context, boolean enabled) {
        return writeDedicatedBoolean(context, PREF_KEY_AUTO_SYNC_CONTACTS, enabled);
    }

    public static Set<String> readSeededContacts(Context context) {
        try {
            SharedPreferences prefs = preferencesOrNull(context);
            if (prefs == null) {
                return Collections.emptySet();
            }
            Set<String> stored = prefs.getStringSet(PREF_KEY_SEEDED_CONTACTS, null);
            return stored == null
                    ? Collections.<String>emptySet()
                    : new HashSet<String>(stored);
        } catch (Throwable throwable) {
            logWarningSafely("Failed to read seeded contact names", throwable);
            return Collections.emptySet();
        }
    }

    public static boolean writeSeededContacts(Context context, Set<String> seeded) {
        try {
            SharedPreferences prefs = preferencesOrNull(context);
            if (prefs == null) {
                return false;
            }
            return prefs.edit()
                    .putStringSet(
                            PREF_KEY_SEEDED_CONTACTS,
                            seeded == null
                                    ? Collections.<String>emptySet()
                                    : new HashSet<String>(seeded))
                    .commit();
        } catch (Throwable throwable) {
            logWarningSafely("Failed to persist seeded contact names", throwable);
            return false;
        }
    }

    public static boolean clearSeededContacts(Context context) {
        try {
            SharedPreferences prefs = preferencesOrNull(context);
            return prefs != null && prefs.edit().remove(PREF_KEY_SEEDED_CONTACTS).commit();
        } catch (Throwable throwable) {
            logWarningSafely("Failed to clear seeded contact history", throwable);
            return false;
        }
    }

    private static boolean readLiveBoolean(Context context, String key, boolean fallback) {
        // 1. Primary: Gboard's live Proto Preference v1 store (written by native switches in
        //    setting_jetson_voice.xml and RamblerEnhancementsActivity).
        SharedPreferences gboardPrefs = gboardBackingPreferencesOrNull(context);
        Boolean fromGboard = readBooleanOrNull(gboardPrefs, key);
        if (fromGboard != null) {
            return fromGboard.booleanValue();
        }
        // 2. Fallback: standard Android default SharedPreferences (<pkg>_preferences).
        SharedPreferences defaultPrefs = defaultPreferencesOrNull(context);
        Boolean fromDefault = readBooleanOrNull(defaultPrefs, key);
        if (fromDefault != null) {
            return fromDefault.booleanValue();
        }
        // 3. Fallback: values written under v1.0.0's dedicated prefs file.
        Boolean fromLegacy = readBooleanOrNull(preferencesOrNull(context), key);
        return fromLegacy != null ? fromLegacy.booleanValue() : fallback;
    }

    private static boolean writeLiveBoolean(Context context, String key, boolean enabled) {
        try {
            boolean wroteGboard = writeGboardBoolean(context, key, enabled);
            SharedPreferences defaultPrefs = defaultPreferencesOrNull(context);
            boolean wroteDefault = defaultPrefs != null
                    && defaultPrefs.edit().putBoolean(key, enabled).commit();
            SharedPreferences dedicated = preferencesOrNull(context);
            if (dedicated != null) {
                dedicated.edit().putBoolean(key, enabled).apply();
            }
            return wroteGboard || wroteDefault;
        } catch (Throwable unavailable) {
            logWarningSafely("Failed to persist Rambler toggle " + key, unavailable);
            return false;
        }
    }

    /** One of Gboard's own switches, or null while it was never set or can't be read. */
    static Boolean readGboardBooleanOrNull(Context context, String key) {
        return readBooleanOrNull(gboardBackingPreferencesOrNull(context), key);
    }

    /** Returns once the choice is on disk, because the keyboard is restarted right after. */
    static boolean writeGboardVoiceChoice(Context context, boolean rambler) {
        String key = RamblerBaseFeatures.GBOARD_VOICE_CHOICE_KEY;
        if (!writeGboardBoolean(context, key, rambler)) {
            return false;
        }
        SharedPreferences backing = gboardBackingPreferencesOrNull(context);
        return backing != null && backing.edit().putBoolean(key, rambler).commit();
    }

    private static boolean writeGboardBoolean(Context context, String key, boolean enabled) {
        if (context == null || Boolean.TRUE.equals(IN_GBOARD_PREFS_LOOKUP.get())) {
            return false;
        }
        IN_GBOARD_PREFS_LOOKUP.set(Boolean.TRUE);
        try {
            GboardPrefsBridge bridge = resolveGboardBridge(context);
            if (bridge == null) {
                return false;
            }
            Object prefsInstance = bridge.getInstance(context);
            if (prefsInstance == null) {
                return false;
            }
            if (bridge.writeBoolMethod != null) {
                bridge.writeBoolMethod.invoke(prefsInstance, key, Boolean.valueOf(enabled));
                return true;
            }
            SharedPreferences backing = bridge.resolveBackingSharedPreferences(prefsInstance);
            return backing != null && backing.edit().putBoolean(key, enabled).commit();
        } catch (Throwable ignored) {
            return false;
        } finally {
            IN_GBOARD_PREFS_LOOKUP.remove();
        }
    }

    private static Boolean readBooleanOrNull(SharedPreferences preferences, String key) {
        if (preferences == null) {
            return null;
        }
        try {
            if (preferences.contains(key)) {
                try {
                    return Boolean.valueOf(preferences.getBoolean(key, false));
                } catch (ClassCastException ignored) {
                    // Fall through to getAll() string parsing.
                }
            }
            Object raw = preferences.getAll().get(key);
            if (raw instanceof Boolean boolValue) {
                return boolValue;
            }
            if (raw instanceof String textValue) {
                if ("true".equalsIgnoreCase(textValue.trim())) {
                    return Boolean.TRUE;
                }
                if ("false".equalsIgnoreCase(textValue.trim())) {
                    return Boolean.FALSE;
                }
            }
            return null;
        } catch (Throwable unreadable) {
            return null;
        }
    }

    private static GboardPrefsBridge resolveGboardBridge(Context context) {
        String className = RamblerDynamicConfig.PREFS_CLASS;
        if (className == null || className.isEmpty()) {
            return null;
        }
        GboardPrefsBridge existing = cachedGboardBridge;
        if (existing != null && className.equals(existing.className)) {
            return existing;
        }
        ClassLoader loader = context.getClassLoader();
        if (loader == null) {
            loader = RamblerEnhancementsSettings.class.getClassLoader();
        }
        try {
            GboardPrefsBridge created = GboardPrefsBridge.load(className, loader);
            cachedGboardBridge = created;
            return created;
        } catch (Throwable ignored) {
            return null;
        }
    }

    static void warn(String message, Throwable throwable) {
        logWarningSafely(message, throwable);
    }

    private static void logWarningSafely(String message, Throwable throwable) {
        try {
            RamblerLog.w(TAG, message, throwable);
        } catch (Throwable ignored) {
            // Never propagate settings logging errors into Gboard.
        }
    }

    private static final class GboardPrefsBridge {
        final String className;
        final Class<?> prefsClass;
        final Method getInstanceMethod;
        final Field singletonField;
        final Method writeBoolMethod;
        final Method registerKeyListenerMethod;
        final Class<?> listenerInterface;
        volatile Field providerField;
        volatile Method providerGetMethod;

        private GboardPrefsBridge(
                String className,
                Class<?> prefsClass,
                Method getInstanceMethod,
                Field singletonField,
                Method writeBoolMethod,
                Method registerKeyListenerMethod,
                Class<?> listenerInterface) {
            this.className = className;
            this.prefsClass = prefsClass;
            this.getInstanceMethod = getInstanceMethod;
            this.singletonField = singletonField;
            this.writeBoolMethod = writeBoolMethod;
            this.registerKeyListenerMethod = registerKeyListenerMethod;
            this.listenerInterface = listenerInterface;
        }

        static GboardPrefsBridge load(String className, ClassLoader loader) throws Exception {
            Class<?> prefsClass = Class.forName(className, false, loader);
            Method getInstance = prefsClass.getMethod(
                    RamblerDynamicConfig.PREFS_GET_INSTANCE_METHOD, Context.class);

            Field singleton = null;
            for (Field field : prefsClass.getDeclaredFields()) {
                if (Modifier.isStatic(field.getModifiers()) && field.getType() == prefsClass) {
                    field.setAccessible(true);
                    singleton = field;
                    break;
                }
            }

            Method writeBool = null;
            Method registerKeyListener = null;
            Class<?> listenerIface = null;
            for (Method method : prefsClass.getMethods()) {
                if (Modifier.isStatic(method.getModifiers())
                        || method.getReturnType() != void.class) {
                    continue;
                }
                Class<?>[] params = method.getParameterTypes();
                if (params.length == 2
                        && params[0] == String.class
                        && params[1] == boolean.class
                        && writeBool == null) {
                    writeBool = method;
                } else if (params.length == 2
                        && params[0].isInterface()
                        && params[1] == String.class
                        && isGboardPrefListenerInterface(params[0], prefsClass)
                        && registerKeyListener == null) {
                    registerKeyListener = method;
                    listenerIface = params[0];
                }
            }

            return new GboardPrefsBridge(
                    className,
                    prefsClass,
                    getInstance,
                    singleton,
                    writeBool,
                    registerKeyListener,
                    listenerIface);
        }

        private static boolean isGboardPrefListenerInterface(Class<?> candidate, Class<?> prefsClass) {
            Method[] methods = candidate.getMethods();
            int abstractCount = 0;
            boolean matchesSignature = false;
            for (Method m : methods) {
                if (Modifier.isAbstract(m.getModifiers())) {
                    abstractCount++;
                    Class<?>[] params = m.getParameterTypes();
                    if (m.getReturnType() == void.class
                            && params.length == 2
                            && params[0] == prefsClass
                            && params[1] == String.class) {
                        matchesSignature = true;
                    }
                }
            }
            return abstractCount == 1 && matchesSignature;
        }

        Object getInstance(Context context) throws Exception {
            if (singletonField != null) {
                Object existing = singletonField.get(null);
                if (existing != null) {
                    return existing;
                }
            }
            return getInstanceMethod.invoke(null, context);
        }

        SharedPreferences resolveBackingSharedPreferences(Object prefsInstance) {
            Field cachedField = providerField;
            Method cachedGet = providerGetMethod;
            if (cachedField != null && cachedGet != null) {
                try {
                    Object provider = cachedField.get(prefsInstance);
                    if (provider != null) {
                        Object value = cachedGet.invoke(provider);
                        if (value instanceof SharedPreferences sp) {
                            return sp;
                        }
                    }
                } catch (Throwable ignored) {
                    // Fall through to re-scan.
                }
            }
            for (Field field : prefsClass.getDeclaredFields()) {
                if (Modifier.isStatic(field.getModifiers())) {
                    continue;
                }
                try {
                    field.setAccessible(true);
                    Object provider = field.get(prefsInstance);
                    if (provider == null) {
                        continue;
                    }
                    if (provider instanceof SharedPreferences sp) {
                        return sp;
                    }
                    Method getMethod = provider.getClass().getMethod("get");
                    getMethod.setAccessible(true);
                    Object value = getMethod.invoke(provider);
                    if (value instanceof SharedPreferences sp) {
                        providerField = field;
                        providerGetMethod = getMethod;
                        return sp;
                    }
                } catch (Throwable ignored) {
                    // Not the SharedPreferences supplier field.
                }
            }
            return null;
        }
    }

    public static final String PREF_KEY_AMOLED_DARK_KEYBOARD =
            "pref_rambler_amoled_dark_keyboard";
    public static final String PREF_KEY_CLIPBOARD_DRAG_REORDER =
            "pref_rambler_clipboard_drag_reorder";
    public static final String PREF_KEY_HIDE_LAUNCHER_ICON =
            "pref_rambler_hide_launcher_icon";
    public static final String PREF_KEY_AUTO_CHECK_UPDATES =
            "pref_rambler_auto_check_updates";
    public static final String PREF_KEY_LAST_UPDATE_CHECK_MS =
            "pref_rambler_last_update_check_ms";
    public static final String PREF_KEY_LATEST_SEEN_TAG =
            "pref_rambler_latest_seen_tag";
    public static final String LAUNCHER_ACTIVITY_CLASS =
            "com.google.android.libraries.inputmethod.launcher.LauncherActivity";
    public static final boolean DEFAULT_AMOLED_DARK_KEYBOARD = false;
    public static final boolean DEFAULT_CLIPBOARD_DRAG_REORDER = true;
    public static final boolean DEFAULT_HIDE_LAUNCHER_ICON = false;
    public static final boolean DEFAULT_AUTO_CHECK_UPDATES = true;

    public static boolean isAmoledDarkKeyboardEnabled() {
        return readAmoledDarkKeyboardEnabled(RamblerFlagRuntime.resolveContext());
    }

    public static boolean readAmoledDarkKeyboardEnabled(Context context) {
        return readDedicatedBoolean(
                context, PREF_KEY_AMOLED_DARK_KEYBOARD, DEFAULT_AMOLED_DARK_KEYBOARD);
    }

    public static boolean writeAmoledDarkKeyboardEnabled(Context context, boolean enabled) {
        return writeDedicatedBoolean(context, PREF_KEY_AMOLED_DARK_KEYBOARD, enabled);
    }

    public static boolean readClipboardDragReorderEnabled(Context context) {
        return readDedicatedBoolean(
                context, PREF_KEY_CLIPBOARD_DRAG_REORDER, DEFAULT_CLIPBOARD_DRAG_REORDER);
    }

    public static boolean writeClipboardDragReorderEnabled(Context context, boolean enabled) {
        return writeDedicatedBoolean(context, PREF_KEY_CLIPBOARD_DRAG_REORDER, enabled);
    }

    public static boolean readHideLauncherIcon(Context context) {
        if (context != null) {
            try {
                PackageManager pm = context.getPackageManager();
                if (pm != null) {
                    ComponentName cn = new ComponentName(context.getPackageName(), LAUNCHER_ACTIVITY_CLASS);
                    int state = pm.getComponentEnabledSetting(cn);
                    if (state == PackageManager.COMPONENT_ENABLED_STATE_DISABLED) {
                        return true;
                    }
                    if (state == PackageManager.COMPONENT_ENABLED_STATE_ENABLED) {
                        return false;
                    }
                }
            } catch (Throwable ignored) {
            }
        }
        return readDedicatedBoolean(
                context, PREF_KEY_HIDE_LAUNCHER_ICON, DEFAULT_HIDE_LAUNCHER_ICON);
    }

    public static boolean setLauncherIconHidden(Context context, boolean hide) {
        boolean saved = writeDedicatedBoolean(context, PREF_KEY_HIDE_LAUNCHER_ICON, hide);
        if (context == null) {
            return saved;
        }
        try {
            PackageManager pm = context.getPackageManager();
            if (pm != null) {
                ComponentName cn = new ComponentName(context.getPackageName(), LAUNCHER_ACTIVITY_CLASS);
                int newState = hide
                        ? PackageManager.COMPONENT_ENABLED_STATE_DISABLED
                        : PackageManager.COMPONENT_ENABLED_STATE_ENABLED;
                pm.setComponentEnabledSetting(cn, newState, PackageManager.DONT_KILL_APP);
                return true;
            }
        } catch (Throwable err) {
            logWarningSafely("Failed to update launcher icon visibility", err);
            return false;
        }
        return saved;
    }

    public static boolean readAutoCheckUpdates(Context context) {
        return readDedicatedBoolean(context, PREF_KEY_AUTO_CHECK_UPDATES, DEFAULT_AUTO_CHECK_UPDATES);
    }

    public static boolean writeAutoCheckUpdates(Context context, boolean enabled) {
        return writeDedicatedBoolean(context, PREF_KEY_AUTO_CHECK_UPDATES, enabled);
    }

    public static long readLastUpdateCheckMs(Context context) {
        SharedPreferences prefs = preferencesOrNull(context);
        if (prefs == null) {
            return 0L;
        }
        try {
            return prefs.getLong(PREF_KEY_LAST_UPDATE_CHECK_MS, 0L);
        } catch (Throwable ignored) {
            return 0L;
        }
    }

    public static String readLatestSeenTag(Context context) {
        return readDedicatedString(context, PREF_KEY_LATEST_SEEN_TAG, "");
    }

    public static boolean writeLastUpdateCheck(Context context, long timestampMs, String latestTag) {
        try {
            SharedPreferences prefs = preferencesOrNull(context);
            return prefs != null && prefs.edit()
                    .putLong(PREF_KEY_LAST_UPDATE_CHECK_MS, timestampMs)
                    .putString(PREF_KEY_LATEST_SEEN_TAG, latestTag == null ? "" : latestTag)
                    .commit();
        } catch (Throwable err) {
            logWarningSafely("Failed to save update check metadata", err);
            return false;
        }
    }

}
