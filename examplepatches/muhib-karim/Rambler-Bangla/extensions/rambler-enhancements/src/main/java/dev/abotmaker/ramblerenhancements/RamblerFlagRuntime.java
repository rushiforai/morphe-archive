package dev.abotmaker.ramblerenhancements;

import android.app.Application;
import android.content.Context;
import android.content.SharedPreferences;
import android.hardware.display.DisplayManager;
import android.os.SystemClock;
import android.util.Log;

import java.io.ByteArrayOutputStream;
import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.lang.reflect.Modifier;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Objects;
import java.util.WeakHashMap;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.concurrent.atomic.AtomicLong;

/**
 * Conflict-free runtime flag controller invoked from Gboard's internal flag resolution method
 * ({@code oki.x()} in 18.5.4) so that GboardWu's {@code oki.g()} hook remains completely untouched.
 *
 * <p>Only flags belonging to patches selected at Morphe patch time
 * ({@link RamblerDynamicConfig}{@code .FEATURE_*}) are modified. Live user toggles
 * (Append-only dictation, Cursor-aware editing, App context) immediately recompute and notify
 * cached flag instances without needing a Gboard restart.</p>
 */
public final class RamblerFlagRuntime {
    private static final String TAG = "RamblerEnhancements";

    // Core Rambler+ / Agentic Dictation enablement flags (ensures ModuleManager always loads
    // AgenticDictationExtension and Voice typing -> Rambler+ activates immediately)
    public static final String ENABLE_AGENTIC_DICTATION_FLAG = "enable_agentic_dictation";
    public static final String CONFIG_AGENTIC_DICTATION_FLAG = "config_agentic_dictation";
    public static final String ENABLE_JETSON_IN_TOOLBAR_FLAG = "enable_jetson_in_toolbar";
    public static final String ENABLE_RAMBLER_AL_TOOLBAR_FLAG = "enable_rambler_al_toolbar";
    public static final String ENABLE_RAMBLER_TOOLBAR_AT_CURSOR_FLAG =
            "enable_rambler_toolbar_at_cursor_position";
    public static final String AD_ACTIVATION_TYPE_FLAG = "ad_activation_type";

    // nl-morphe-patches Rambler toolbar, revert & quick-paste extras (verified in 18.5.4)
    public static final String RAMBLER_OVERFLOW_MENU_FLAG =
            "enable_rambler_al_toolbar_overflow_menu";
    public static final String RAMBLER_PRESERVE_REWRITTEN_FLAG =
            "rambler_preserve_rewritten_text_on_revert";
    /** Upstream alias for {@link #RAMBLER_PRESERVE_REWRITTEN_FLAG}. */
    public static final String PRESERVE_REWRITTEN_TEXT_ON_REVERT_FLAG =
            RAMBLER_PRESERVE_REWRITTEN_FLAG;
    public static final String QUICK_PASTE_DIRECT_CHIP_FLAG =
            "enable_system_clipboard_direct_paste_for_quick_paste";
    public static final String EMAIL_PROVIDER_COMPLETION_FLAG =
            "enable_email_provider_completion";

    // Custom instructions
    public static final String CUSTOM_INSTRUCTION_FLAG =
            "agentic_dictation_enable_custom_instruction";
    public static final String EXPERIMENTAL_INSTRUCTIONS_PER_LOCALE_FLAG =
            "experimental_instructions_per_locale";

    // Personal dictionary & contact biasing (UserFeatureCache MUSE_STATS)
    public static final String SHOW_DICTIONARY_SETTINGS_FLAG = "show_rambler_dict_settings";
    public static final String SHOW_CLEAR_ALL_FLAG = "show_clear_all_corrected_words_settings";
    public static final String SEND_WORDS_FLAG = "enable_user_contact_biasing";
    public static final String FEATURE_CACHE_FLAG = "enable_user_feature_cache";
    public static final String USER_FEATURE_CACHE_FEATURES_FLAG =
            "enabled_user_feature_cache_features";
    public static final String INPUT_ACTIONS_PROCESSOR_PARAMS_FLAG =
            "input_actions_processor_params";
    public static final String EXPERIMENTAL_BIASING_INSTRUCTIONS_FLAG =
            "enable_experimental_instructions_for_biasing";
    public static final String EXPERIMENTAL_INSTRUCTIONS_AS_USER_PREFS_FLAG =
            "experimental_instructions_as_user_preferences";
    public static final String DUAL_STREAM_BIASING_ARBITRATION_FLAG =
            "enable_dual_stream_biasing_arbitration";
    public static final String WINDOW_PHONETIC_ARBITRATION_FLAG =
            "enable_window_phonetic_arbitration";
    /** Rambler settings layout that links the voice correction list screen (upstream parity). */
    public static final String CORRECTION_LIST_SETTING_FLAG =
            "enable_rambler_voice_correction_list_setting";
    /** Import (add words) and export menu of the voice correction list (upstream parity). */
    public static final String CORRECTION_LIST_IMPORT_EXPORT_FLAG =
            "enable_rambler_voice_correction_list_import_export";

    // Rotation grace (PixelBoard 1.4.0 — verified in 18.5.4)
    public static final String AGENTIC_DICTATION_DEACTIVATION_DELAY_MS_FLAG =
            "agentic_dictation_deactivation_delay_ms";
    private static final long ROTATION_GRACE_WINDOW_MS = 2000L;
    private static final long ROTATION_GRACE_DELAY_MS = 2500L;

    // Frequent Emojis & Emoji Kitchen Browse (verified in 18.5.4 + forward-compat 18.8+)
    public static final String FREQUENT_EMOJI_RECENT_TAB_FLAG =
            "enable_frequent_emoji_recent_Tab";
    public static final String EMOJI_KITCHEN_BROWSE_LANGUAGES_FLAG =
            "supported_languages_for_emoji_kitchen_browse";
    public static final String EMOJI_KITCHEN_BROWSE_SEARCH_LANGUAGES_FLAG =
            "supported_languages_for_emoji_kitchen_search_in_browse";
    public static final String EMOJI_KITCHEN_BROWSE_ENTRY_V2_FLAG =
            "enable_emoji_kitchen_browse_entry_point_v2";
    public static final String EMOJI_KITCHEN_BROWSE_TRANSITION_FLAG =
            "enable_transition_between_emoji_and_emoji_kitchen_browse";
    public static final String ENABLE_EMOJI_KITCHEN_BROWSE_FLAG =
            "enable_emoji_kitchen_browse";

    // Proactive Undo flags (PixelBoard 1.4.0 — all 10 verified in 18.5.4)
    public static final String UNDO_PROACTIVE_POST_CORRECTION_FLAG =
            "undo_proactive_post_correction";
    public static final String UNDO_PROACTIVE_AUTO_CORRECTION_COOPERATIVE_FLAG =
            "undo_proactive_auto_correction_cooperative";
    public static final String UNDO_ENABLE_CHUNK_FUSION_FLAG = "undo_enable_chunk_fusion";
    public static final String NGA_ENABLE_UNDO_DELETE_FLAG = "nga_enable_undo_delete";
    public static final String UNDO_STOP_DEFERRED_RANGE_NOTIFICATION_FLAG =
            "undo_stop_deferred_range_notification";
    public static final String UNDO_STOP_PK_HANDLING_FLAG = "undo_stop_pk_handling";
    public static final String UNDO_PROMOTION_BANNER_THRESHOLD_FLAG =
            "undo_promotion_banner_threshold";
    public static final String UNDO_MAX_CHUNK_FLAG = "undo_max_chunk";
    public static final String UNDO_TRUNCATE_SUFFIX_LEN_FLAG = "undo_truncate_suffix_len";
    public static final String UNDO_SUPPRESS_APP_PATTERN_FLAG = "undo_suppress_app_pattern";

    // Inline Spell Checker Chips flags (PixelBoard 1.4.0 — all 3 verified in 18.5.4)
    public static final String ENABLE_SPELLCHECKER_CHIPS_UI_FLAG =
            "enable_spellchecker_chips_ui";
    public static final String ENABLE_SPELLCHECKER_CHIPS_UI_V2_FLAG =
            "enable_spellchecker_chips_ui_v2";
    public static final String ENABLE_SPELLCHECKER_CHIPS_ADD_TO_DICT_FLAG =
            "enable_spellchecker_chips_ui_add_to_dictionary";

    // Google Sans Flex typography flags (PixelBoard 1.4.0 — verified in 18.5.4)
    public static final String GOOGLE_SANS_FLEX_FLAG = "google_sans_flex";
    public static final String PLATFORM_GOOGLE_SANS_FLEX_FLAG = "platform_google_sans_flex";

    // Bluetooth earbuds low-latency mic routing flag (verified in 18.5.4)
    public static final String ENABLE_USE_BLUETOOTH_SETTING_FLAG =
            "enable_use_bluetooth_setting";

    private static final int WIRE_VARINT = 0;
    private static final int WIRE_FIXED64 = 1;
    private static final int WIRE_LENGTH = 2;
    private static final int WIRE_FIXED32 = 5;
    private static final int MUSE_STATS_FEATURE_FIELD = 23;
    private static final int MUSE_STATS_CONFIG_FIELD = 8;
    private static final int MUSE_STATS_MIN_OCCURRENCE_FIELD = 5;
    private static final int MUSE_STATS_LEARNED_BUDGET_FIELD = 11;
    private static final int MUSE_STATS_WORD_LIMIT_FIELD = 17;
    private static final int DEFAULT_MUSE_MIN_OCCURRENCE = 1;
    private static final int DEFAULT_MUSE_LEARNED_BUDGET = 100;
    private static final int DEFAULT_MUSE_WORD_LIMIT = 500;

    // Cursor-aware & append-only editing
    public static final String CURSOR_AWARENESS_FLAG = "jetson_enable_cursor_awareness";
    public static final String SELECTED_TEXT_ONLY_FLAG =
            "jetson_send_only_selected_text_if_present";
    public static final String RESELECT_AFTER_EDIT_FLAG = "jetson_reselect_after_edit";
    public static final String POSITION_CURSOR_AFTER_LAST_DIFF_FLAG =
            "jetson_position_cursor_after_last_diff";
    public static final String SURROUNDING_TEXT_LIMIT_FLAG =
            "jetson_surrounding_text_length_limit";

    // App context
    public static final String APP_CONTEXT_FLAG = "agentic_dictation_enable_app_info_context";

    // Reliability & session duration (v1.2.0 Productivity Tools)
    public static final String AUTO_PARALLEL_RETRY_FLAG =
            "agentic_dictation_enable_auto_parallel_retry";
    public static final String PCM_AUDIO_CACHING_FLAG =
            "enable_pcm_audio_caching_for_offline_fallback";
    public static final String DEFER_ERROR_PROPAGATION_FLAG =
            "jetson_defer_error_propagation_on_network_failure";
    public static final String MAX_SESSION_DURATION_FLAG =
            "jetson_max_session_duration_seconds";
    public static final String TIMEOUT_WARNING_FLAG = "jetson_timeout_warning_seconds";

    // Native Voice Toolbar & Direct-to-Dictation flags (Voice Orb v37.3.0)
    public static final String CONFIG_GLOBAL_DIRECT_TO_DICTATION_FLAG =
            "config_global_direct_to_dictation";
    public static final String SHOW_DIRECT_TO_DICTATION_ACCESS_POINT_FLAG =
            "show_direct_to_dictation_access_point";
    public static final String ENABLE_VOICE_WIDGET_FLAG = "enable_voice_widget";
    public static final String ENABLE_ACTION_KEY_ON_VOICE_TOOLBAR_FLAG =
            "enable_action_key_on_voice_toolbar";
    public static final String GRADIENT_ANIMATION_ON_COLLAPSE_BUTTON_FLAG =
            "gradient_animation_on_collapse_button";
    public static final String AUTO_COLLAPSE_KEYBOARD_ON_MIC_FLAG =
            "auto_collapse_keyboard_on_first_mic_tap";
    public static final String ENABLE_GLOBAL_DIRECT_TO_VOICE_TOOLBAR_FLAG =
            "enable_global_direct_to_voice_toolbar";

    private static final int MAX_FLAG_HANDLES_CACHE = 64;

    private static final Object FLAG_CACHE_LOCK = new Object();
    private static final WeakHashMap<Object, String> LIVE_TOGGLE_FLAGS =
            new WeakHashMap<Object, String>();
    private static final ConcurrentHashMap<Class<?>, FlagHandles> HANDLES_CACHE =
            new ConcurrentHashMap<Class<?>, FlagHandles>();
    private static final AtomicLong HANDLE_RESOLUTION_COUNT = new AtomicLong(0L);
    private static final AtomicBoolean CONTEXT_HYDRATED = new AtomicBoolean(false);
    private static final AtomicBoolean GBOARD_LISTENER_ATTACHED = new AtomicBoolean(false);
    private static final AtomicBoolean PREF_LISTENER_ATTACHED = new AtomicBoolean(false);
    private static final AtomicBoolean RAMBLER_PREF_LISTENER_ATTACHED = new AtomicBoolean(false);
    private static final AtomicBoolean GBOARD_BACKING_LISTENER_ATTACHED = new AtomicBoolean(false);
    private static final AtomicBoolean DISPLAY_LISTENER_ATTACHED = new AtomicBoolean(false);
    private static final ThreadLocal<Boolean> ATTACHING_LISTENERS = new ThreadLocal<Boolean>();
    private static final ThreadLocal<Boolean> SYNCING_NATIVE_OVERRIDE = new ThreadLocal<Boolean>();
    private static final ThreadLocal<Boolean> SUPPRESS_PREF_LISTENER_REFRESH =
            new ThreadLocal<Boolean>();
    private static volatile long lastDisplayChangeElapsedMs = 0L;
    private static volatile DisplayManager.DisplayListener retainedDisplayListener;

    private static volatile Context applicationContext;
    private static volatile String activePackageName;
    private static volatile SharedPreferences registeredDefaultPrefs;
    private static volatile SharedPreferences registeredRamblerPrefs;
    private static volatile SharedPreferences registeredGboardBackingPrefs;
    private static volatile SharedPreferences.OnSharedPreferenceChangeListener livePrefListener;
    private static volatile SharedPreferences.OnSharedPreferenceChangeListener ramblerPrefListener;
    private static volatile SharedPreferences.OnSharedPreferenceChangeListener gboardBackingPrefListener;

    // Listener-invalidated volatile caches for matched runtime toggles/hidden flags.
    private static final AtomicLong CACHE_GENERATION = new AtomicLong(0L);
    private static volatile Boolean cachedUseDictionaryWords;
    private static volatile Boolean cachedAppendOnly;
    private static volatile Boolean cachedCursorEditing;
    private static volatile Boolean cachedReselectAfterEdit;
    private static volatile Boolean cachedSmartCursorAfterEdit;
    private static volatile Boolean cachedPreserveTranscriptOnUndo;
    private static volatile Boolean cachedAppContext;
    private static volatile Boolean cachedAutoParallelRetry;
    private static volatile Integer cachedMaxSessionSeconds;
    private static volatile Boolean cachedNativeVoiceToolbar;
    private static volatile Boolean cachedAutoCollapseOnMic;
    private static volatile Boolean cachedDirectToVoiceToolbar;
    private static volatile Boolean cachedStrictBiasingGuard;
    private static volatile Boolean cachedDualStreamArbitration;
    private static volatile String cachedPerLocaleInstructions;
    private static volatile Boolean cachedUnlimitedUndo;
    private static volatile Boolean cachedProactiveUndo;
    private static volatile Boolean cachedFrequentEmojis;
    private static volatile Boolean cachedEmojiKitchenBrowse;
    private static volatile Boolean cachedUnlimitedTranslate;
    private static volatile Boolean cachedSpellCheckerChips;
    private static volatile Boolean cachedGoogleSansFlex;
    private static final ConcurrentHashMap<String, Boolean> CACHED_HIDDEN_FLAGS =
            new ConcurrentHashMap<String, Boolean>();

    private static volatile Boolean useDictionaryWordsOverrideForTesting;
    private static volatile Boolean appendOnlyOverrideForTesting;
    private static volatile Boolean cursorEditingOverrideForTesting;
    private static volatile Boolean reselectAfterEditOverrideForTesting;
    private static volatile Boolean smartCursorAfterEditOverrideForTesting;
    private static volatile Boolean preserveTranscriptOnUndoOverrideForTesting;
    private static volatile Boolean appContextOverrideForTesting;
    private static volatile Boolean autoParallelRetryOverrideForTesting;
    private static volatile Integer maxSessionSecondsOverrideForTesting;
    private static volatile Boolean nativeVoiceToolbarOverrideForTesting;
    private static volatile Boolean autoCollapseOnMicOverrideForTesting;
    private static volatile Boolean directToVoiceToolbarOverrideForTesting;
    private static volatile Boolean strictBiasingGuardOverrideForTesting;
    private static volatile Boolean dualStreamArbitrationOverrideForTesting;
    private static volatile String perLocaleInstructionsOverrideForTesting;
    private static volatile Boolean unlimitedUndoOverrideForTesting;
    private static volatile Boolean proactiveUndoOverrideForTesting;
    private static volatile Boolean frequentEmojisOverrideForTesting;
    private static volatile Boolean emojiKitchenBrowseOverrideForTesting;
    private static volatile Boolean unlimitedTranslateOverrideForTesting;
    private static volatile Boolean spellCheckerChipsOverrideForTesting;
    private static volatile Boolean googleSansFlexOverrideForTesting;

    private RamblerFlagRuntime() {
    }

    public static void seedApplicationContext(Context context) {
        if (context == null) {
            return;
        }
        Context resolved = context;
        try {
            Context app = context.getApplicationContext();
            if (app != null) {
                resolved = app;
            }
        } catch (Throwable ignored) {
            // Keep caller context as fallback.
        }
        Context previous = applicationContext;
        applicationContext = resolved;
        if (previous != resolved) {
            invalidateToggleCache();
        }
        attachDefaultPrefsListenerIfNeeded(resolved);
    }

    /**
     * Seeds the application context and performs a flag refresh once a real Context or Gboard's
     * live Preferences store becomes available (so saved toggles like Append-only and App context
     * take effect immediately even if flags were first computed during early static init).
     */
    public static void seedAndRefreshIfNeeded(Context context) {
        if (context == null) {
            return;
        }
        boolean hadGboardListener = GBOARD_LISTENER_ATTACHED.get();
        seedApplicationContext(context);
        boolean newlyHydrated = CONTEXT_HYDRATED.compareAndSet(false, true);
        boolean newlyAttachedGboard = !hadGboardListener && GBOARD_LISTENER_ATTACHED.get();
        if (newlyHydrated || newlyAttachedGboard) {
            RamblerHiddenFlagOverrideRuntime.applyAtStartupIfNeeded(resolveContext());
            refreshLiveFlags();
        }
    }

    private static void attachDefaultPrefsListenerIfNeeded(Context context) {
        if (context == null || Boolean.TRUE.equals(ATTACHING_LISTENERS.get())) {
            return;
        }
        ATTACHING_LISTENERS.set(Boolean.TRUE);
        try {
            if (!GBOARD_LISTENER_ATTACHED.get()) {
                try {
                    if (RamblerEnhancementsSettings.registerGboardToggleListener(
                            context, () -> {
                                invalidateToggleCache();
                                if (!Boolean.TRUE.equals(SUPPRESS_PREF_LISTENER_REFRESH.get())) {
                                    refreshLiveFlags();
                                }
                            })) {
                        GBOARD_LISTENER_ATTACHED.set(true);
                    }
                } catch (Throwable ignored) {
                    // Retry once Gboard's Preferences singleton is ready.
                }
            }
            if (!DISPLAY_LISTENER_ATTACHED.get()) {
                try {
                    DisplayManager dm = (DisplayManager) context.getSystemService(Context.DISPLAY_SERVICE);
                    if (dm != null && DISPLAY_LISTENER_ATTACHED.compareAndSet(false, true)) {
                        DisplayManager.DisplayListener listener = new DisplayManager.DisplayListener() {
                            @Override
                            public void onDisplayAdded(int displayId) {
                            }

                            @Override
                            public void onDisplayRemoved(int displayId) {
                            }

                            @Override
                            public void onDisplayChanged(int displayId) {
                                lastDisplayChangeElapsedMs = SystemClock.elapsedRealtime();
                            }
                        };
                        retainedDisplayListener = listener;
                        dm.registerDisplayListener(listener, null);
                    }
                } catch (Throwable ignored) {
                    // Rotation grace is best-effort and never blocks startup.
                }
            }
            try {
                SharedPreferences defaultPrefs =
                        RamblerEnhancementsSettings.defaultPreferencesOrNull(context);
                if (defaultPrefs != null && defaultPrefs != registeredDefaultPrefs) {
                    synchronized (FLAG_CACHE_LOCK) {
                        if (defaultPrefs != registeredDefaultPrefs) {
                            unregisterListenerSafely(registeredDefaultPrefs, livePrefListener);
                            SharedPreferences.OnSharedPreferenceChangeListener listener =
                                    (prefs, key) -> {
                                        invalidateToggleCache();
                                        if (RamblerEnhancementsSettings.isLiveToggleKey(key)
                                                && !Boolean.TRUE.equals(
                                                        SUPPRESS_PREF_LISTENER_REFRESH.get())) {
                                            refreshLiveFlags();
                                        }
                                    };
                            livePrefListener = listener;
                            registeredDefaultPrefs = defaultPrefs;
                            defaultPrefs.registerOnSharedPreferenceChangeListener(listener);
                            PREF_LISTENER_ATTACHED.set(true);
                            invalidateToggleCache();
                        }
                    }
                }
            } catch (Throwable ignored) {
                // Best-effort live listener for fallback default SharedPreferences.
            }
            try {
                SharedPreferences ramblerPrefs =
                        RamblerEnhancementsSettings.preferencesOrNull(context);
                if (ramblerPrefs != null && ramblerPrefs != registeredRamblerPrefs) {
                    synchronized (FLAG_CACHE_LOCK) {
                        if (ramblerPrefs != registeredRamblerPrefs) {
                            unregisterListenerSafely(registeredRamblerPrefs, ramblerPrefListener);
                            SharedPreferences.OnSharedPreferenceChangeListener listener =
                                    (prefs, key) -> invalidateToggleCache();
                            ramblerPrefListener = listener;
                            registeredRamblerPrefs = ramblerPrefs;
                            ramblerPrefs.registerOnSharedPreferenceChangeListener(listener);
                            RAMBLER_PREF_LISTENER_ATTACHED.set(true);
                            invalidateToggleCache();
                        }
                    }
                }
            } catch (Throwable ignored) {
                // Best-effort live listener for Rambler enhancements SharedPreferences.
            }
            try {
                SharedPreferences gboardBacking =
                        RamblerEnhancementsSettings.gboardBackingPreferencesOrNull(context);
                if (gboardBacking != null
                        && gboardBacking != registeredDefaultPrefs
                        && gboardBacking != registeredRamblerPrefs
                        && gboardBacking != registeredGboardBackingPrefs) {
                    synchronized (FLAG_CACHE_LOCK) {
                        if (gboardBacking != registeredGboardBackingPrefs) {
                            unregisterListenerSafely(
                                    registeredGboardBackingPrefs, gboardBackingPrefListener);
                            SharedPreferences.OnSharedPreferenceChangeListener listener =
                                    (prefs, key) -> invalidateToggleCache();
                            gboardBackingPrefListener = listener;
                            registeredGboardBackingPrefs = gboardBacking;
                            gboardBacking.registerOnSharedPreferenceChangeListener(listener);
                            GBOARD_BACKING_LISTENER_ATTACHED.set(true);
                            invalidateToggleCache();
                        }
                    }
                }
            } catch (Throwable ignored) {
                // Best-effort live listener for Gboard backing SharedPreferences.
            }
        } finally {
            ATTACHING_LISTENERS.remove();
        }
    }

    private static void unregisterListenerSafely(
            SharedPreferences prefs,
            SharedPreferences.OnSharedPreferenceChangeListener listener) {
        if (prefs == null || listener == null) {
            return;
        }
        try {
            prefs.unregisterOnSharedPreferenceChangeListener(listener);
        } catch (Throwable ignored) {
            // Never disrupt Gboard or test teardown.
        }
    }

    static void invalidateToggleCache() {
        CACHE_GENERATION.incrementAndGet();
        cachedUseDictionaryWords = null;
        cachedAppendOnly = null;
        cachedCursorEditing = null;
        cachedReselectAfterEdit = null;
        cachedSmartCursorAfterEdit = null;
        cachedPreserveTranscriptOnUndo = null;
        cachedAppContext = null;
        cachedAutoParallelRetry = null;
        cachedMaxSessionSeconds = null;
        cachedNativeVoiceToolbar = null;
        cachedAutoCollapseOnMic = null;
        cachedDirectToVoiceToolbar = null;
        cachedStrictBiasingGuard = null;
        cachedDualStreamArbitration = null;
        cachedPerLocaleInstructions = null;
        cachedUnlimitedUndo = null;
        cachedProactiveUndo = null;
        cachedFrequentEmojis = null;
        cachedEmojiKitchenBrowse = null;
        cachedUnlimitedTranslate = null;
        cachedSpellCheckerChips = null;
        cachedGoogleSansFlex = null;
        CACHED_HIDDEN_FLAGS.clear();
    }

    private static boolean canUseToggleCache(Context ctx) {
        return ctx != null
                && PREF_LISTENER_ATTACHED.get()
                && RAMBLER_PREF_LISTENER_ATTACHED.get();
    }

    static int cachedHandleCountForTesting() {
        return HANDLES_CACHE.size();
    }

    static long handleResolutionCountForTesting() {
        return HANDLE_RESOLUTION_COUNT.get();
    }

    static void setUseDictionaryWordsOverrideForTesting(Boolean enabled) {
        useDictionaryWordsOverrideForTesting = enabled;
    }

    static void setAppendOnlyOverrideForTesting(Boolean enabled) {
        appendOnlyOverrideForTesting = enabled;
    }

    static void setCursorEditingOverrideForTesting(Boolean enabled) {
        cursorEditingOverrideForTesting = enabled;
    }

    static void setReselectAfterEditOverrideForTesting(Boolean enabled) {
        reselectAfterEditOverrideForTesting = enabled;
    }

    static void setSmartCursorAfterEditOverrideForTesting(Boolean enabled) {
        smartCursorAfterEditOverrideForTesting = enabled;
    }

    static void setPreserveTranscriptOnUndoOverrideForTesting(Boolean enabled) {
        preserveTranscriptOnUndoOverrideForTesting = enabled;
    }

    static void setAppContextOverrideForTesting(Boolean enabled) {
        appContextOverrideForTesting = enabled;
    }

    static void setAutoParallelRetryOverrideForTesting(Boolean enabled) {
        autoParallelRetryOverrideForTesting = enabled;
    }

    static void setMaxSessionSecondsOverrideForTesting(Integer seconds) {
        maxSessionSecondsOverrideForTesting = seconds;
    }

    static void setNativeVoiceToolbarOverrideForTesting(Boolean enabled) {
        nativeVoiceToolbarOverrideForTesting = enabled;
    }

    static void setAutoCollapseOnMicOverrideForTesting(Boolean enabled) {
        autoCollapseOnMicOverrideForTesting = enabled;
    }

    static void setDirectToVoiceToolbarOverrideForTesting(Boolean enabled) {
        directToVoiceToolbarOverrideForTesting = enabled;
    }

    static void setStrictBiasingGuardOverrideForTesting(Boolean enabled) {
        strictBiasingGuardOverrideForTesting = enabled;
    }

    static void setDualStreamArbitrationOverrideForTesting(Boolean enabled) {
        dualStreamArbitrationOverrideForTesting = enabled;
    }

    static void setPerLocaleInstructionsOverrideForTesting(String wireValue) {
        perLocaleInstructionsOverrideForTesting = wireValue;
    }

    static void setUnlimitedUndoOverrideForTesting(Boolean enabled) {
        unlimitedUndoOverrideForTesting = enabled;
    }

    static void setProactiveUndoOverrideForTesting(Boolean enabled) {
        proactiveUndoOverrideForTesting = enabled;
    }

    static void setFrequentEmojisOverrideForTesting(Boolean enabled) {
        frequentEmojisOverrideForTesting = enabled;
    }

    static void setEmojiKitchenBrowseOverrideForTesting(Boolean enabled) {
        emojiKitchenBrowseOverrideForTesting = enabled;
    }

    static void setUnlimitedTranslateOverrideForTesting(Boolean enabled) {
        unlimitedTranslateOverrideForTesting = enabled;
    }

    static void setSpellCheckerChipsOverrideForTesting(Boolean enabled) {
        spellCheckerChipsOverrideForTesting = enabled;
    }

    static void setGoogleSansFlexOverrideForTesting(Boolean enabled) {
        googleSansFlexOverrideForTesting = enabled;
    }

    static void setLastDisplayChangeElapsedMsForTesting(long elapsedMs) {
        lastDisplayChangeElapsedMs = elapsedMs;
    }

    public static void resetForTesting() {
        clearForTesting();
    }

    static void clearForTesting() {
        useDictionaryWordsOverrideForTesting = null;
        appendOnlyOverrideForTesting = null;
        cursorEditingOverrideForTesting = null;
        reselectAfterEditOverrideForTesting = null;
        smartCursorAfterEditOverrideForTesting = null;
        preserveTranscriptOnUndoOverrideForTesting = null;
        appContextOverrideForTesting = null;
        autoParallelRetryOverrideForTesting = null;
        maxSessionSecondsOverrideForTesting = null;
        nativeVoiceToolbarOverrideForTesting = null;
        autoCollapseOnMicOverrideForTesting = null;
        directToVoiceToolbarOverrideForTesting = null;
        strictBiasingGuardOverrideForTesting = null;
        dualStreamArbitrationOverrideForTesting = null;
        perLocaleInstructionsOverrideForTesting = null;
        unlimitedUndoOverrideForTesting = null;
        proactiveUndoOverrideForTesting = null;
        frequentEmojisOverrideForTesting = null;
        emojiKitchenBrowseOverrideForTesting = null;
        unlimitedTranslateOverrideForTesting = null;
        spellCheckerChipsOverrideForTesting = null;
        googleSansFlexOverrideForTesting = null;
        lastDisplayChangeElapsedMs = 0L;
        SYNCING_NATIVE_OVERRIDE.remove();
        SUPPRESS_PREF_LISTENER_REFRESH.remove();
        activePackageName = null;
        applicationContext = null;
        synchronized (FLAG_CACHE_LOCK) {
            unregisterListenerSafely(registeredDefaultPrefs, livePrefListener);
            unregisterListenerSafely(registeredRamblerPrefs, ramblerPrefListener);
            unregisterListenerSafely(registeredGboardBackingPrefs, gboardBackingPrefListener);
            registeredDefaultPrefs = null;
            registeredRamblerPrefs = null;
            registeredGboardBackingPrefs = null;
            livePrefListener = null;
            ramblerPrefListener = null;
            gboardBackingPrefListener = null;
            LIVE_TOGGLE_FLAGS.clear();
        }
        HANDLES_CACHE.clear();
        HANDLE_RESOLUTION_COUNT.set(0L);
        invalidateToggleCache();
        CONTEXT_HYDRATED.set(false);
        GBOARD_LISTENER_ATTACHED.set(false);
        PREF_LISTENER_ATTACHED.set(false);
        RAMBLER_PREF_LISTENER_ATTACHED.set(false);
        GBOARD_BACKING_LISTENER_ATTACHED.set(false);
        DISPLAY_LISTENER_ATTACHED.set(false);
        retainedDisplayListener = null;
        RamblerEnhancementsSettings.clearGboardBridgeForTesting();
    }

    public static String getActivePackageName() {
        return activePackageName;
    }

    /**
     * Updates the foreground app package name and immediately refreshes cached live flags so
     * per-app Append-only and App context overrides take effect before Rambler reads surrounding
     * text or constructs the session Bundle.
     */
    public static void onActivePackageChanged(Context context, String packageName) {
        if (context != null) {
            seedApplicationContext(context);
        }
        String normalized = packageName == null ? "" : packageName.trim();
        String previous = activePackageName == null ? "" : activePackageName;
        activePackageName = normalized.isEmpty() ? null : normalized;
        if (!normalized.equals(previous)) {
            invalidateToggleCache();
            refreshLiveFlags();
        }
    }

    public static boolean isUseDictionaryWordsEnabled() {
        if (!RamblerDynamicConfig.FEATURE_PERSONAL_DICTIONARY
                && !RamblerDynamicConfig.FEATURE_CONTACT_NAMES) {
            return false;
        }
        Boolean override = useDictionaryWordsOverrideForTesting;
        if (override != null) {
            return override.booleanValue();
        }
        Boolean cached = cachedUseDictionaryWords;
        if (cached != null) {
            return cached.booleanValue();
        }
        long gen = CACHE_GENERATION.get();
        Context ctx = resolveContext();
        boolean value = RamblerEnhancementsSettings.readUseDictionaryWords(ctx);
        if (canUseToggleCache(ctx) && CACHE_GENERATION.get() == gen) {
            cachedUseDictionaryWords = Boolean.valueOf(value);
        }
        return value;
    }

    public static boolean isAppendOnlyEnabled() {
        if (!RamblerDynamicConfig.FEATURE_CURSOR_EDITING) {
            return false;
        }
        Boolean override = appendOnlyOverrideForTesting;
        if (override != null) {
            return override.booleanValue();
        }
        Boolean cached = cachedAppendOnly;
        if (cached != null) {
            return cached.booleanValue();
        }
        long gen = CACHE_GENERATION.get();
        Context ctx = resolveContext();
        String pkg = activePackageName;
        boolean value;
        if (ctx != null && pkg != null && !pkg.isEmpty()) {
            RamblerCustomInstructionRules.BehaviorOverrides appOverrides =
                    RamblerCustomInstructionRules.resolveBehaviorOverrides(ctx, pkg);
            if (appOverrides.appendOnly == RamblerCustomInstructionRules.OVERRIDE_ON) {
                value = true;
            } else if (appOverrides.appendOnly == RamblerCustomInstructionRules.OVERRIDE_OFF) {
                value = false;
            } else {
                value = RamblerEnhancementsSettings.readAppendOnly(ctx);
            }
        } else {
            value = RamblerEnhancementsSettings.readAppendOnly(ctx);
        }
        if (canUseToggleCache(ctx) && CACHE_GENERATION.get() == gen) {
            cachedAppendOnly = Boolean.valueOf(value);
        }
        return value;
    }

    public static boolean isCursorEditingEnabled() {
        if (!RamblerDynamicConfig.FEATURE_CURSOR_EDITING) {
            return false;
        }
        Boolean override = cursorEditingOverrideForTesting;
        if (override != null) {
            return override.booleanValue();
        }
        Boolean cached = cachedCursorEditing;
        if (cached != null) {
            return cached.booleanValue();
        }
        long gen = CACHE_GENERATION.get();
        Context ctx = resolveContext();
        boolean value = RamblerEnhancementsSettings.readCursorEditingEnabled(ctx);
        if (canUseToggleCache(ctx) && CACHE_GENERATION.get() == gen) {
            cachedCursorEditing = Boolean.valueOf(value);
        }
        return value;
    }

    public static boolean isReselectAfterEditEnabled() {
        if (!RamblerDynamicConfig.FEATURE_CURSOR_EDITING) {
            return false;
        }
        Boolean override = reselectAfterEditOverrideForTesting;
        if (override != null) {
            return override.booleanValue();
        }
        Boolean cached = cachedReselectAfterEdit;
        if (cached != null) {
            return cached.booleanValue();
        }
        long gen = CACHE_GENERATION.get();
        Context ctx = resolveContext();
        boolean value = RamblerEnhancementsSettings.readReselectAfterEditEnabled(ctx);
        if (canUseToggleCache(ctx) && CACHE_GENERATION.get() == gen) {
            cachedReselectAfterEdit = Boolean.valueOf(value);
        }
        return value;
    }

    public static boolean isSmartCursorAfterEditEnabled() {
        if (!RamblerDynamicConfig.FEATURE_CURSOR_EDITING) {
            return false;
        }
        Boolean override = smartCursorAfterEditOverrideForTesting;
        if (override != null) {
            return override.booleanValue();
        }
        Boolean cached = cachedSmartCursorAfterEdit;
        if (cached != null) {
            return cached.booleanValue();
        }
        long gen = CACHE_GENERATION.get();
        Context ctx = resolveContext();
        boolean value = RamblerEnhancementsSettings.readSmartCursorAfterEditEnabled(ctx);
        if (canUseToggleCache(ctx) && CACHE_GENERATION.get() == gen) {
            cachedSmartCursorAfterEdit = Boolean.valueOf(value);
        }
        return value;
    }

    public static boolean isPreserveTranscriptOnUndoEnabled() {
        if (!RamblerDynamicConfig.FEATURE_PRODUCTIVITY_TOOLS
                && !RamblerDynamicConfig.FEATURE_CURSOR_EDITING
                && !RamblerDynamicConfig.FEATURE_RAMBLER_EXTRAS
                && !RamblerDynamicConfig.FEATURE_HIDDEN_FLAGS) {
            return false;
        }
        Boolean override = preserveTranscriptOnUndoOverrideForTesting;
        if (override != null) {
            return override.booleanValue();
        }
        Boolean cached = cachedPreserveTranscriptOnUndo;
        if (cached != null) {
            return cached.booleanValue();
        }
        long gen = CACHE_GENERATION.get();
        Context ctx = resolveContext();
        boolean value = RamblerEnhancementsSettings.readPreserveTranscriptOnUndoEnabled(ctx);
        if (canUseToggleCache(ctx) && CACHE_GENERATION.get() == gen) {
            cachedPreserveTranscriptOnUndo = Boolean.valueOf(value);
        }
        return value;
    }

    public static boolean isAppContextEnabled() {
        if (!RamblerDynamicConfig.FEATURE_APP_CONTEXT) {
            return false;
        }
        Boolean override = appContextOverrideForTesting;
        if (override != null) {
            return override.booleanValue();
        }
        Boolean cached = cachedAppContext;
        if (cached != null) {
            return cached.booleanValue();
        }
        long gen = CACHE_GENERATION.get();
        Context ctx = resolveContext();
        String pkg = activePackageName;
        boolean value;
        if (ctx != null && pkg != null && !pkg.isEmpty()) {
            RamblerCustomInstructionRules.BehaviorOverrides appOverrides =
                    RamblerCustomInstructionRules.resolveBehaviorOverrides(ctx, pkg);
            if (appOverrides.appContext == RamblerCustomInstructionRules.OVERRIDE_ON) {
                value = true;
            } else if (appOverrides.appContext == RamblerCustomInstructionRules.OVERRIDE_OFF) {
                value = false;
            } else {
                value = RamblerEnhancementsSettings.readAppContextEnabled(ctx);
            }
        } else {
            value = RamblerEnhancementsSettings.readAppContextEnabled(ctx);
        }
        if (canUseToggleCache(ctx) && CACHE_GENERATION.get() == gen) {
            cachedAppContext = Boolean.valueOf(value);
        }
        return value;
    }

    public static boolean isAutoParallelRetryEnabled() {
        if (!RamblerDynamicConfig.FEATURE_PRODUCTIVITY_TOOLS) {
            return false;
        }
        Boolean override = autoParallelRetryOverrideForTesting;
        if (override != null) {
            return override.booleanValue();
        }
        Boolean cached = cachedAutoParallelRetry;
        if (cached != null) {
            return cached.booleanValue();
        }
        long gen = CACHE_GENERATION.get();
        Context ctx = resolveContext();
        boolean value = RamblerEnhancementsSettings.readAutoParallelRetryEnabled(ctx);
        if (canUseToggleCache(ctx) && CACHE_GENERATION.get() == gen) {
            cachedAutoParallelRetry = Boolean.valueOf(value);
        }
        return value;
    }

    public static int getMaxSessionDurationSeconds() {
        if (!RamblerDynamicConfig.FEATURE_PRODUCTIVITY_TOOLS) {
            return 0;
        }
        Integer override = maxSessionSecondsOverrideForTesting;
        if (override != null) {
            return RamblerEnhancementsSettings.normalizeMaxSessionSeconds(override.intValue());
        }
        Integer cached = cachedMaxSessionSeconds;
        if (cached != null) {
            return cached.intValue();
        }
        long gen = CACHE_GENERATION.get();
        Context ctx = resolveContext();
        int value = RamblerEnhancementsSettings.readMaxSessionSeconds(ctx);
        if (canUseToggleCache(ctx) && CACHE_GENERATION.get() == gen) {
            cachedMaxSessionSeconds = Integer.valueOf(value);
        }
        return value;
    }

    public static boolean isNativeVoiceToolbarEnabled() {
        Boolean override = nativeVoiceToolbarOverrideForTesting;
        if (override != null) {
            return override.booleanValue();
        }
        Boolean cached = cachedNativeVoiceToolbar;
        if (cached != null) {
            return cached.booleanValue();
        }
        long gen = CACHE_GENERATION.get();
        Context ctx = resolveContext();
        boolean value = RamblerEnhancementsSettings.readNativeVoiceToolbarEnabled(ctx);
        if (canUseToggleCache(ctx) && CACHE_GENERATION.get() == gen) {
            cachedNativeVoiceToolbar = Boolean.valueOf(value);
        }
        return value;
    }

    public static boolean isAutoCollapseOnMicEnabled() {
        Boolean override = autoCollapseOnMicOverrideForTesting;
        if (override != null) {
            return isNativeVoiceToolbarEnabled() && override.booleanValue();
        }
        if (!isNativeVoiceToolbarEnabled()) {
            return false;
        }
        Boolean cached = cachedAutoCollapseOnMic;
        if (cached != null) {
            return cached.booleanValue();
        }
        long gen = CACHE_GENERATION.get();
        Context ctx = resolveContext();
        boolean value = RamblerEnhancementsSettings.readAutoCollapseOnMic(ctx);
        if (canUseToggleCache(ctx) && CACHE_GENERATION.get() == gen) {
            cachedAutoCollapseOnMic = Boolean.valueOf(value);
        }
        return value;
    }

    public static boolean isDirectToVoiceToolbarEnabled() {
        Boolean override = directToVoiceToolbarOverrideForTesting;
        if (override != null) {
            return isNativeVoiceToolbarEnabled() && override.booleanValue();
        }
        if (!isNativeVoiceToolbarEnabled()) {
            return false;
        }
        Boolean cached = cachedDirectToVoiceToolbar;
        if (cached != null) {
            return cached.booleanValue();
        }
        long gen = CACHE_GENERATION.get();
        Context ctx = resolveContext();
        boolean value = RamblerEnhancementsSettings.readDirectToVoiceToolbar(ctx);
        if (canUseToggleCache(ctx) && CACHE_GENERATION.get() == gen) {
            cachedDirectToVoiceToolbar = Boolean.valueOf(value);
        }
        return value;
    }

    public static boolean isStrictBiasingGuardEnabled() {
        if ((!RamblerDynamicConfig.FEATURE_PERSONAL_DICTIONARY
                && !RamblerDynamicConfig.FEATURE_CONTACT_NAMES)
                || !isUseDictionaryWordsEnabled()) {
            return false;
        }
        Boolean override = strictBiasingGuardOverrideForTesting;
        if (override != null) {
            return override.booleanValue();
        }
        Boolean cached = cachedStrictBiasingGuard;
        if (cached != null) {
            return cached.booleanValue();
        }
        long gen = CACHE_GENERATION.get();
        Context ctx = resolveContext();
        boolean value = RamblerEnhancementsSettings.readStrictBiasingGuardEnabled(ctx);
        if (canUseToggleCache(ctx) && CACHE_GENERATION.get() == gen) {
            cachedStrictBiasingGuard = Boolean.valueOf(value);
        }
        return value;
    }

    public static boolean isDualStreamArbitrationEnabled() {
        if ((!RamblerDynamicConfig.FEATURE_PERSONAL_DICTIONARY
                && !RamblerDynamicConfig.FEATURE_CONTACT_NAMES)
                || !isUseDictionaryWordsEnabled()) {
            return false;
        }
        Boolean override = dualStreamArbitrationOverrideForTesting;
        if (override != null) {
            return override.booleanValue();
        }
        Boolean cached = cachedDualStreamArbitration;
        if (cached != null) {
            return cached.booleanValue();
        }
        long gen = CACHE_GENERATION.get();
        Context ctx = resolveContext();
        boolean value = RamblerEnhancementsSettings.readDualStreamArbitrationEnabled(ctx);
        if (canUseToggleCache(ctx) && CACHE_GENERATION.get() == gen) {
            cachedDualStreamArbitration = Boolean.valueOf(value);
        }
        return value;
    }

    public static String getPerLocaleInstructionsWireValue() {
        if (!RamblerDynamicConfig.FEATURE_CUSTOM_INSTRUCTIONS) {
            return "";
        }
        String override = perLocaleInstructionsOverrideForTesting;
        if (override != null) {
            return override;
        }
        String cached = cachedPerLocaleInstructions;
        if (cached != null) {
            return cached;
        }
        long gen = CACHE_GENERATION.get();
        Context ctx = resolveContext();
        String value = RamblerCustomInstructionRules.buildExperimentalInstructionsPerLocale(ctx);
        if (canUseToggleCache(ctx) && CACHE_GENERATION.get() == gen) {
            cachedPerLocaleInstructions = value;
        }
        return value;
    }

    public static boolean isUnlimitedUndoEnabled() {
        if (!RamblerDynamicConfig.FEATURE_UNLIMITED_UNDO) {
            return false;
        }
        Boolean override = unlimitedUndoOverrideForTesting;
        if (override != null) {
            return override.booleanValue();
        }
        Boolean cached = cachedUnlimitedUndo;
        if (cached != null) {
            return cached.booleanValue();
        }
        long gen = CACHE_GENERATION.get();
        Context ctx = resolveContext();
        boolean value = RamblerEnhancementsSettings.readUnlimitedUndoEnabled(ctx);
        if (canUseToggleCache(ctx) && CACHE_GENERATION.get() == gen) {
            cachedUnlimitedUndo = Boolean.valueOf(value);
        }
        return value;
    }

    public static boolean isProactiveUndoEnabled() {
        if (!RamblerDynamicConfig.FEATURE_UNLIMITED_UNDO
                && !RamblerDynamicConfig.FEATURE_ROW_SWIPE_UNDO) {
            return false;
        }
        Boolean override = proactiveUndoOverrideForTesting;
        if (override != null) {
            return override.booleanValue();
        }
        Boolean cached = cachedProactiveUndo;
        if (cached != null) {
            return cached.booleanValue();
        }
        long gen = CACHE_GENERATION.get();
        Context ctx = resolveContext();
        boolean value = RamblerEnhancementsSettings.readProactiveUndoEnabled(ctx);
        if (canUseToggleCache(ctx) && CACHE_GENERATION.get() == gen) {
            cachedProactiveUndo = Boolean.valueOf(value);
        }
        return value;
    }

    public static boolean isFrequentEmojisEnabled() {
        Boolean override = frequentEmojisOverrideForTesting;
        if (override != null) {
            return override.booleanValue();
        }
        Boolean cached = cachedFrequentEmojis;
        if (cached != null) {
            return cached.booleanValue();
        }
        long gen = CACHE_GENERATION.get();
        Context ctx = resolveContext();
        boolean value = RamblerEnhancementsSettings.readFrequentEmojisEnabled(ctx);
        if (canUseToggleCache(ctx) && CACHE_GENERATION.get() == gen) {
            cachedFrequentEmojis = Boolean.valueOf(value);
        }
        return value;
    }

    public static boolean isEmojiKitchenBrowseEnabled() {
        Boolean override = emojiKitchenBrowseOverrideForTesting;
        if (override != null) {
            return override.booleanValue();
        }
        Boolean cached = cachedEmojiKitchenBrowse;
        if (cached != null) {
            return cached.booleanValue();
        }
        long gen = CACHE_GENERATION.get();
        Context ctx = resolveContext();
        boolean value = RamblerEnhancementsSettings.readEmojiKitchenBrowseEnabled(ctx);
        if (canUseToggleCache(ctx) && CACHE_GENERATION.get() == gen) {
            cachedEmojiKitchenBrowse = Boolean.valueOf(value);
        }
        return value;
    }

    public static boolean isUnlimitedTranslateEnabled() {
        if (!RamblerDynamicConfig.FEATURE_UNLIMITED_TRANSLATE) {
            return false;
        }
        Boolean override = unlimitedTranslateOverrideForTesting;
        if (override != null) {
            return override.booleanValue();
        }
        Boolean cached = cachedUnlimitedTranslate;
        if (cached != null) {
            return cached.booleanValue();
        }
        long gen = CACHE_GENERATION.get();
        Context ctx = resolveContext();
        boolean value = RamblerEnhancementsSettings.readUnlimitedTranslateEnabled(ctx);
        if (canUseToggleCache(ctx) && CACHE_GENERATION.get() == gen) {
            cachedUnlimitedTranslate = Boolean.valueOf(value);
        }
        return value;
    }

    public static boolean isSpellCheckerChipsEnabled() {
        if (!RamblerDynamicConfig.FEATURE_SPELL_CHECKER_CHIPS) {
            return false;
        }
        Boolean override = spellCheckerChipsOverrideForTesting;
        if (override != null) {
            return override.booleanValue();
        }
        Boolean cached = cachedSpellCheckerChips;
        if (cached != null) {
            return cached.booleanValue();
        }
        long gen = CACHE_GENERATION.get();
        Context ctx = resolveContext();
        boolean value = RamblerEnhancementsSettings.readSpellCheckerChipsEnabled(ctx);
        if (canUseToggleCache(ctx) && CACHE_GENERATION.get() == gen) {
            cachedSpellCheckerChips = Boolean.valueOf(value);
        }
        return value;
    }

    public static boolean isGoogleSansFlexEnabled() {
        Boolean override = googleSansFlexOverrideForTesting;
        if (override != null) {
            return override.booleanValue();
        }
        Boolean cached = cachedGoogleSansFlex;
        if (cached != null) {
            return cached.booleanValue();
        }
        long gen = CACHE_GENERATION.get();
        Context ctx = resolveContext();
        boolean value = RamblerEnhancementsSettings.readGoogleSansFlexEnabled(ctx);
        if (canUseToggleCache(ctx) && CACHE_GENERATION.get() == gen) {
            cachedGoogleSansFlex = Boolean.valueOf(value);
        }
        return value;
    }

    private static boolean isInRotationGraceWindow() {
        long changedAt = lastDisplayChangeElapsedMs;
        if (changedAt <= 0L) {
            return false;
        }
        long delta = SystemClock.elapsedRealtime() - changedAt;
        return delta >= 0L && delta <= ROTATION_GRACE_WINDOW_MS;
    }

    private static boolean readCachedHiddenFlag(String flagName, boolean defaultValue) {
        Boolean cached = CACHED_HIDDEN_FLAGS.get(flagName);
        if (cached != null) {
            return cached.booleanValue();
        }
        long gen = CACHE_GENERATION.get();
        Context ctx = resolveContext();
        boolean value = RamblerHiddenFlagOverrideRuntime.isEnabled(ctx, flagName, defaultValue);
        if (canUseToggleCache(ctx) && CACHE_GENERATION.get() == gen) {
            CACHED_HIDDEN_FLAGS.put(flagName, Boolean.valueOf(value));
        }
        return value;
    }

    /**
     * Hook called inside Gboard's internal flag recompute method ({@code oki.x()}) right after
     * layer resolution and before equality comparison / snapshot assignment.
     */
    public static Object applyResolvedFlag(Object flagInstance, Object rawValue) {
        if (flagInstance == null || rawValue == null) {
            return rawValue;
        }
        try {
            String flagName = readFlagName(flagInstance);
            if (flagName == null) {
                return rawValue;
            }
            return applyFlagByName(flagInstance, flagName, rawValue);
        } catch (Throwable throwable) {
            logWarningSafely("Flag override failed", throwable);
            return rawValue;
        }
    }

    static Object applyFlagByName(Object flagInstance, String flagName, Object rawValue) {
        if (flagName == null || rawValue == null) {
            return rawValue;
        }
        switch (flagName) {
            case ENABLE_AGENTIC_DICTATION_FLAG:
            case CONFIG_AGENTIC_DICTATION_FLAG:
            case ENABLE_RAMBLER_AL_TOOLBAR_FLAG:
            case ENABLE_RAMBLER_TOOLBAR_AT_CURSOR_FLAG:
                return (RamblerDynamicConfig.FEATURE_BANGLA_LITE_SCRIPT
                        || RamblerDynamicConfig.FEATURE_BANGLA_PHONETIC
                        || RamblerDynamicConfig.FEATURE_CUSTOM_INSTRUCTIONS
                        || RamblerDynamicConfig.FEATURE_PRODUCTIVITY_TOOLS
                        || RamblerDynamicConfig.FEATURE_RAMBLER_EXTRAS
                        || RamblerDynamicConfig.FEATURE_VOICE_ORB)
                        ? enableBoolean(rawValue)
                        : rawValue;

            case ENABLE_JETSON_IN_TOOLBAR_FLAG:
                if (!RamblerDynamicConfig.FEATURE_BANGLA_LITE_SCRIPT
                        && !RamblerDynamicConfig.FEATURE_BANGLA_PHONETIC
                        && !RamblerDynamicConfig.FEATURE_CUSTOM_INSTRUCTIONS
                        && !RamblerDynamicConfig.FEATURE_PRODUCTIVITY_TOOLS
                        && !RamblerDynamicConfig.FEATURE_RAMBLER_EXTRAS
                        && !RamblerDynamicConfig.FEATURE_HIDDEN_FLAGS
                        && !RamblerDynamicConfig.FEATURE_VOICE_ORB) {
                    return rawValue;
                }
                rememberLiveFlag(flagInstance, flagName);
                if (rawValue instanceof Boolean) {
                    return Boolean.valueOf(readCachedHiddenFlag(flagName, true));
                }
                return rawValue;

            case AD_ACTIVATION_TYPE_FLAG:
                if (rawValue instanceof Long
                        && (RamblerDynamicConfig.FEATURE_BANGLA_LITE_SCRIPT
                                || RamblerDynamicConfig.FEATURE_BANGLA_PHONETIC
                                || RamblerDynamicConfig.FEATURE_CUSTOM_INSTRUCTIONS
                                || RamblerDynamicConfig.FEATURE_PRODUCTIVITY_TOOLS
                                || RamblerDynamicConfig.FEATURE_RAMBLER_EXTRAS
                                || RamblerDynamicConfig.FEATURE_VOICE_ORB)) {
                    return Long.valueOf(2L);
                }
                return rawValue;

            case CONFIG_GLOBAL_DIRECT_TO_DICTATION_FLAG:
            case SHOW_DIRECT_TO_DICTATION_ACCESS_POINT_FLAG:
            case ENABLE_VOICE_WIDGET_FLAG:
            case ENABLE_ACTION_KEY_ON_VOICE_TOOLBAR_FLAG:
            case GRADIENT_ANIMATION_ON_COLLAPSE_BUTTON_FLAG:
                if (!RamblerDynamicConfig.FEATURE_VOICE_ORB
                        && !RamblerDynamicConfig.FEATURE_PRODUCTIVITY_TOOLS
                        && !RamblerDynamicConfig.FEATURE_HIDDEN_FLAGS) {
                    return rawValue;
                }
                rememberLiveFlag(flagInstance, flagName);
                if (rawValue instanceof Boolean) {
                    return Boolean.valueOf(isNativeVoiceToolbarEnabled());
                }
                return rawValue;

            case AUTO_COLLAPSE_KEYBOARD_ON_MIC_FLAG:
                if (!RamblerDynamicConfig.FEATURE_VOICE_ORB
                        && !RamblerDynamicConfig.FEATURE_PRODUCTIVITY_TOOLS
                        && !RamblerDynamicConfig.FEATURE_HIDDEN_FLAGS) {
                    return rawValue;
                }
                rememberLiveFlag(flagInstance, flagName);
                if (rawValue instanceof Boolean) {
                    return Boolean.valueOf(isAutoCollapseOnMicEnabled());
                }
                return rawValue;

            case ENABLE_GLOBAL_DIRECT_TO_VOICE_TOOLBAR_FLAG:
                if (!RamblerDynamicConfig.FEATURE_VOICE_ORB
                        && !RamblerDynamicConfig.FEATURE_PRODUCTIVITY_TOOLS
                        && !RamblerDynamicConfig.FEATURE_HIDDEN_FLAGS) {
                    return rawValue;
                }
                rememberLiveFlag(flagInstance, flagName);
                if (rawValue instanceof Boolean) {
                    return Boolean.valueOf(isDirectToVoiceToolbarEnabled());
                }
                return rawValue;

            case RAMBLER_OVERFLOW_MENU_FLAG:
            case QUICK_PASTE_DIRECT_CHIP_FLAG:
                if (!RamblerDynamicConfig.FEATURE_RAMBLER_EXTRAS
                        && !RamblerDynamicConfig.FEATURE_HIDDEN_FLAGS) {
                    return rawValue;
                }
                rememberLiveFlag(flagInstance, flagName);
                if (rawValue instanceof Boolean) {
                    return Boolean.valueOf(readCachedHiddenFlag(flagName, true));
                }
                return rawValue;

            case RAMBLER_PRESERVE_REWRITTEN_FLAG:
                if (!RamblerDynamicConfig.FEATURE_PRODUCTIVITY_TOOLS
                        && !RamblerDynamicConfig.FEATURE_CURSOR_EDITING
                        && !RamblerDynamicConfig.FEATURE_RAMBLER_EXTRAS
                        && !RamblerDynamicConfig.FEATURE_HIDDEN_FLAGS) {
                    return rawValue;
                }
                rememberLiveFlag(flagInstance, flagName);
                if (rawValue instanceof Boolean) {
                    return Boolean.valueOf(isPreserveTranscriptOnUndoEnabled());
                }
                return rawValue;

            case EMAIL_PROVIDER_COMPLETION_FLAG:
                if (!RamblerDynamicConfig.FEATURE_HIDDEN_FLAGS) {
                    return rawValue;
                }
                rememberLiveFlag(flagInstance, flagName);
                if (rawValue instanceof Boolean) {
                    // Default OFF so Gboard's fixed canned email provider strip does not override
                    // our personalized @mention strip; opt-in via Hidden Flags Override if wanted.
                    return Boolean.valueOf(readCachedHiddenFlag(flagName, false));
                }
                return rawValue;

            case CUSTOM_INSTRUCTION_FLAG:
                return (RamblerDynamicConfig.FEATURE_CUSTOM_INSTRUCTIONS
                        || RamblerDynamicConfig.FEATURE_BANGLA_PHONETIC)
                        ? enableBoolean(rawValue)
                        : rawValue;

            case EXPERIMENTAL_INSTRUCTIONS_PER_LOCALE_FLAG:
                if (!RamblerDynamicConfig.FEATURE_CUSTOM_INSTRUCTIONS) {
                    return rawValue;
                }
                rememberLiveFlag(flagInstance, flagName);
                if (rawValue instanceof String) {
                    String wire = getPerLocaleInstructionsWireValue();
                    return wire.isEmpty() ? rawValue : wire;
                }
                return rawValue;

            case SHOW_DICTIONARY_SETTINGS_FLAG:
            case SHOW_CLEAR_ALL_FLAG:
            case FEATURE_CACHE_FLAG:
                return (RamblerDynamicConfig.FEATURE_PERSONAL_DICTIONARY
                        || RamblerDynamicConfig.FEATURE_CONTACT_NAMES)
                        ? enableBoolean(rawValue)
                        : rawValue;

            case CORRECTION_LIST_SETTING_FLAG:
            case CORRECTION_LIST_IMPORT_EXPORT_FLAG:
                return RamblerDynamicConfig.FEATURE_PERSONAL_DICTIONARY
                        ? enableBoolean(rawValue)
                        : rawValue;

            case USER_FEATURE_CACHE_FEATURES_FLAG:
                if (!RamblerDynamicConfig.FEATURE_PERSONAL_DICTIONARY
                        && !RamblerDynamicConfig.FEATURE_CONTACT_NAMES) {
                    return rawValue;
                }
                return rawValue instanceof byte[] ? withMuseStatsFeature((byte[]) rawValue) : rawValue;

            case INPUT_ACTIONS_PROCESSOR_PARAMS_FLAG:
                if (!RamblerDynamicConfig.FEATURE_PERSONAL_DICTIONARY
                        && !RamblerDynamicConfig.FEATURE_CONTACT_NAMES) {
                    return rawValue;
                }
                return rawValue instanceof byte[]
                        ? withMuseStatsWordLimit((byte[]) rawValue)
                        : rawValue;

            case SEND_WORDS_FLAG:
                if (!RamblerDynamicConfig.FEATURE_PERSONAL_DICTIONARY
                        && !RamblerDynamicConfig.FEATURE_CONTACT_NAMES) {
                    return rawValue;
                }
                rememberLiveFlag(flagInstance, flagName);
                if (rawValue instanceof Boolean) {
                    Boolean adopted = maybeAdoptNativeBiasingOverride(flagInstance);
                    if (adopted != null) {
                        return adopted;
                    }
                    return Boolean.valueOf(isUseDictionaryWordsEnabled());
                }
                return rawValue;

            case EXPERIMENTAL_BIASING_INSTRUCTIONS_FLAG:
            case EXPERIMENTAL_INSTRUCTIONS_AS_USER_PREFS_FLAG:
                if (!RamblerDynamicConfig.FEATURE_PERSONAL_DICTIONARY
                        && !RamblerDynamicConfig.FEATURE_CONTACT_NAMES) {
                    return rawValue;
                }
                rememberLiveFlag(flagInstance, flagName);
                if (rawValue instanceof Boolean) {
                    return Boolean.valueOf(isStrictBiasingGuardEnabled());
                }
                return rawValue;

            case DUAL_STREAM_BIASING_ARBITRATION_FLAG:
            case WINDOW_PHONETIC_ARBITRATION_FLAG:
                if (!RamblerDynamicConfig.FEATURE_PERSONAL_DICTIONARY
                        && !RamblerDynamicConfig.FEATURE_CONTACT_NAMES) {
                    return rawValue;
                }
                rememberLiveFlag(flagInstance, flagName);
                if (rawValue instanceof Boolean) {
                    return Boolean.valueOf(isDualStreamArbitrationEnabled());
                }
                return rawValue;

            case AGENTIC_DICTATION_DEACTIVATION_DELAY_MS_FLAG:
                if (rawValue instanceof Long && isInRotationGraceWindow()) {
                    long current = ((Long) rawValue).longValue();
                    if (current < ROTATION_GRACE_DELAY_MS) {
                        return Long.valueOf(ROTATION_GRACE_DELAY_MS);
                    }
                }
                return rawValue;

            case FREQUENT_EMOJI_RECENT_TAB_FLAG:
                rememberLiveFlag(flagInstance, flagName);
                if (rawValue instanceof Boolean) {
                    return Boolean.valueOf(isFrequentEmojisEnabled());
                }
                return rawValue;

            case EMOJI_KITCHEN_BROWSE_LANGUAGES_FLAG:
            case EMOJI_KITCHEN_BROWSE_SEARCH_LANGUAGES_FLAG:
                rememberLiveFlag(flagInstance, flagName);
                if (rawValue instanceof String && isEmojiKitchenBrowseEnabled()) {
                    return "*";
                }
                return rawValue;

            case EMOJI_KITCHEN_BROWSE_ENTRY_V2_FLAG:
            case EMOJI_KITCHEN_BROWSE_TRANSITION_FLAG:
            case ENABLE_EMOJI_KITCHEN_BROWSE_FLAG:
                rememberLiveFlag(flagInstance, flagName);
                if (rawValue instanceof Boolean && isEmojiKitchenBrowseEnabled()) {
                    return Boolean.TRUE;
                }
                return rawValue;

            case UNDO_PROACTIVE_POST_CORRECTION_FLAG:
            case UNDO_PROACTIVE_AUTO_CORRECTION_COOPERATIVE_FLAG:
            case UNDO_ENABLE_CHUNK_FUSION_FLAG:
            case NGA_ENABLE_UNDO_DELETE_FLAG:
                if (!RamblerDynamicConfig.FEATURE_UNLIMITED_UNDO
                        && !RamblerDynamicConfig.FEATURE_ROW_SWIPE_UNDO) {
                    return rawValue;
                }
                rememberLiveFlag(flagInstance, flagName);
                if (rawValue instanceof Boolean && isProactiveUndoEnabled()) {
                    return Boolean.TRUE;
                }
                return rawValue;

            case UNDO_STOP_DEFERRED_RANGE_NOTIFICATION_FLAG:
            case UNDO_STOP_PK_HANDLING_FLAG:
                if (!RamblerDynamicConfig.FEATURE_UNLIMITED_UNDO
                        && !RamblerDynamicConfig.FEATURE_ROW_SWIPE_UNDO) {
                    return rawValue;
                }
                rememberLiveFlag(flagInstance, flagName);
                if (rawValue instanceof Boolean && isProactiveUndoEnabled()) {
                    return Boolean.FALSE;
                }
                return rawValue;

            case UNDO_PROMOTION_BANNER_THRESHOLD_FLAG:
                if (!RamblerDynamicConfig.FEATURE_UNLIMITED_UNDO
                        && !RamblerDynamicConfig.FEATURE_ROW_SWIPE_UNDO) {
                    return rawValue;
                }
                rememberLiveFlag(flagInstance, flagName);
                if (rawValue instanceof Long && isProactiveUndoEnabled()) {
                    return Long.valueOf(1L);
                }
                return rawValue;

            case UNDO_MAX_CHUNK_FLAG:
                if (!RamblerDynamicConfig.FEATURE_UNLIMITED_UNDO
                        && !RamblerDynamicConfig.FEATURE_ROW_SWIPE_UNDO) {
                    return rawValue;
                }
                rememberLiveFlag(flagInstance, flagName);
                if (rawValue instanceof Long && (isUnlimitedUndoEnabled() || isProactiveUndoEnabled())) {
                    return Long.valueOf(1_000_000L);
                }
                return rawValue;

            case UNDO_TRUNCATE_SUFFIX_LEN_FLAG:
                if (!RamblerDynamicConfig.FEATURE_UNLIMITED_UNDO
                        && !RamblerDynamicConfig.FEATURE_ROW_SWIPE_UNDO) {
                    return rawValue;
                }
                rememberLiveFlag(flagInstance, flagName);
                if (rawValue instanceof Long && isProactiveUndoEnabled()) {
                    return Long.valueOf(64L);
                }
                return rawValue;

            case UNDO_SUPPRESS_APP_PATTERN_FLAG:
                if (!RamblerDynamicConfig.FEATURE_UNLIMITED_UNDO
                        && !RamblerDynamicConfig.FEATURE_ROW_SWIPE_UNDO) {
                    return rawValue;
                }
                rememberLiveFlag(flagInstance, flagName);
                if (rawValue instanceof String && isProactiveUndoEnabled()) {
                    return "";
                }
                return rawValue;

            case ENABLE_SPELLCHECKER_CHIPS_UI_FLAG:
            case ENABLE_SPELLCHECKER_CHIPS_UI_V2_FLAG:
            case ENABLE_SPELLCHECKER_CHIPS_ADD_TO_DICT_FLAG:
                if (!RamblerDynamicConfig.FEATURE_SPELL_CHECKER_CHIPS) {
                    return rawValue;
                }
                rememberLiveFlag(flagInstance, flagName);
                if (rawValue instanceof Boolean) {
                    return Boolean.valueOf(isSpellCheckerChipsEnabled());
                }
                return rawValue;

            case GOOGLE_SANS_FLEX_FLAG:
            case PLATFORM_GOOGLE_SANS_FLEX_FLAG:
                rememberLiveFlag(flagInstance, flagName);
                if (rawValue instanceof Boolean && isGoogleSansFlexEnabled()) {
                    return Boolean.TRUE;
                }
                return rawValue;

            case ENABLE_USE_BLUETOOTH_SETTING_FLAG:
                rememberLiveFlag(flagInstance, flagName);
                if (rawValue instanceof Boolean
                        && RamblerBluetoothAudioRuntime.isEarbudsFastMode(resolveContext())) {
                    return Boolean.TRUE;
                }
                return rawValue;

            case SURROUNDING_TEXT_LIMIT_FLAG:
                if (!RamblerDynamicConfig.FEATURE_CURSOR_EDITING) {
                    return rawValue;
                }
                rememberLiveFlag(flagInstance, flagName);
                if (rawValue instanceof Long && isAppendOnlyEnabled()) {
                    return Long.valueOf(0L);
                }
                return rawValue;

            case CURSOR_AWARENESS_FLAG:
                if (!RamblerDynamicConfig.FEATURE_CURSOR_EDITING) {
                    return rawValue;
                }
                rememberLiveFlag(flagInstance, flagName);
                return isCursorEditingEnabled() ? enableBoolean(rawValue) : rawValue;

            case SELECTED_TEXT_ONLY_FLAG:
                if (!RamblerDynamicConfig.FEATURE_CURSOR_EDITING) {
                    return rawValue;
                }
                rememberLiveFlag(flagInstance, flagName);
                return (isCursorEditingEnabled() || isAppendOnlyEnabled())
                        ? enableBoolean(rawValue)
                        : rawValue;

            case RESELECT_AFTER_EDIT_FLAG:
                if (!RamblerDynamicConfig.FEATURE_CURSOR_EDITING) {
                    return rawValue;
                }
                rememberLiveFlag(flagInstance, flagName);
                if (rawValue instanceof Boolean) {
                    return Boolean.valueOf(
                            isReselectAfterEditEnabled()
                                    && (isCursorEditingEnabled() || isAppendOnlyEnabled()));
                }
                return rawValue;

            case POSITION_CURSOR_AFTER_LAST_DIFF_FLAG:
                if (!RamblerDynamicConfig.FEATURE_CURSOR_EDITING) {
                    return rawValue;
                }
                rememberLiveFlag(flagInstance, flagName);
                if (rawValue instanceof Boolean) {
                    return Boolean.valueOf(
                            isSmartCursorAfterEditEnabled()
                                    && (isCursorEditingEnabled() || isAppendOnlyEnabled()));
                }
                return rawValue;

            case APP_CONTEXT_FLAG:
                if (!RamblerDynamicConfig.FEATURE_APP_CONTEXT) {
                    return rawValue;
                }
                rememberLiveFlag(flagInstance, flagName);
                return isAppContextEnabled() ? enableBoolean(rawValue) : rawValue;

            case AUTO_PARALLEL_RETRY_FLAG:
            case PCM_AUDIO_CACHING_FLAG:
            case DEFER_ERROR_PROPAGATION_FLAG:
                if (!RamblerDynamicConfig.FEATURE_PRODUCTIVITY_TOOLS) {
                    return rawValue;
                }
                rememberLiveFlag(flagInstance, flagName);
                return isAutoParallelRetryEnabled() ? enableBoolean(rawValue) : rawValue;

            case MAX_SESSION_DURATION_FLAG:
                if (!RamblerDynamicConfig.FEATURE_PRODUCTIVITY_TOOLS) {
                    return rawValue;
                }
                rememberLiveFlag(flagInstance, flagName);
                if (rawValue instanceof Long) {
                    int maxSeconds = getMaxSessionDurationSeconds();
                    if (maxSeconds > 0) {
                        return Long.valueOf((long) maxSeconds);
                    }
                }
                return rawValue;

            case TIMEOUT_WARNING_FLAG:
                if (!RamblerDynamicConfig.FEATURE_PRODUCTIVITY_TOOLS) {
                    return rawValue;
                }
                rememberLiveFlag(flagInstance, flagName);
                if (rawValue instanceof Long) {
                    int maxSeconds = getMaxSessionDurationSeconds();
                    if (maxSeconds > 0 && maxSeconds < 30) {
                        return Long.valueOf(Math.max(5L, maxSeconds / 4L));
                    }
                }
                return rawValue;

            default:
                return rawValue;
        }
    }

    static void runWithoutPrefListenerRefresh(Runnable action) {
        if (action == null) {
            return;
        }
        Boolean previous = SUPPRESS_PREF_LISTENER_REFRESH.get();
        SUPPRESS_PREF_LISTENER_REFRESH.set(Boolean.TRUE);
        try {
            action.run();
        } finally {
            if (previous == null) {
                SUPPRESS_PREF_LISTENER_REFRESH.remove();
            } else {
                SUPPRESS_PREF_LISTENER_REFRESH.set(previous);
            }
        }
    }

    static void runWhileSyncingNativeOverride(Runnable action) {
        if (action == null) {
            return;
        }
        Boolean previous = SYNCING_NATIVE_OVERRIDE.get();
        SYNCING_NATIVE_OVERRIDE.set(Boolean.TRUE);
        try {
            action.run();
        } finally {
            if (previous == null) {
                SYNCING_NATIVE_OVERRIDE.remove();
            } else {
                SYNCING_NATIVE_OVERRIDE.set(previous);
            }
        }
    }

    /**
     * Synchronizes Rambler Enhancements' "Use dictionary words" toggle to Gboard's native
     * {@code OverrideFlagPreference} ({@code OVERRIDE} layer for {@code enable_user_contact_biasing})
     * so Gboard's native "Remember corrected words" switch stays aligned in both directions.
     */
    static boolean syncSendWordsNativeOverride(Context context, boolean enabled) {
        if (context == null || useDictionaryWordsOverrideForTesting != null) {
            return false;
        }
        final boolean[] synced = new boolean[1];
        runWhileSyncingNativeOverride(() -> {
            synced[0] = RamblerHiddenFlagOverrideRuntime.applyOverride(SEND_WORDS_FLAG, enabled);
        });
        return synced[0];
    }

    private static Boolean maybeAdoptNativeBiasingOverride(Object flagInstance) {
        if (flagInstance == null
                || useDictionaryWordsOverrideForTesting != null
                || Boolean.TRUE.equals(SYNCING_NATIVE_OVERRIDE.get())) {
            return null;
        }
        Boolean nativeOverride = readNativeOverrideBoolean(flagInstance);
        if (nativeOverride == null) {
            return null;
        }
        Context ctx = resolveContext();
        String lastSynced = RamblerEnhancementsSettings.readLastNativeBiasingOverride(ctx);
        String nativeText = nativeOverride.toString();
        if (!nativeText.equals(lastSynced)) {
            if (ctx != null) {
                RamblerEnhancementsSettings.syncUseDictionaryWordsFromNativeOverride(
                        ctx, nativeOverride.booleanValue());
            }
            invalidateToggleCache();
            return nativeOverride;
        }
        return null;
    }

    static Boolean readNativeOverrideBoolean(Object flagInstance) {
        if (flagInstance == null) {
            return null;
        }
        try {
            FlagHandles handles = resolveHandles(flagInstance.getClass());
            if (handles == null
                    || handles.layersArrayField == null
                    || handles.overrideLayerIndex < 0) {
                return null;
            }
            Object rawLayers = handles.layersArrayField.get(flagInstance);
            if (!(rawLayers instanceof Object[] layers)) {
                return null;
            }
            int idx = handles.overrideLayerIndex;
            if (idx >= layers.length) {
                return null;
            }
            if (handles.ignoredLayersField != null) {
                Object rawIgnored = handles.ignoredLayersField.get(flagInstance);
                if (rawIgnored instanceof boolean[] ignored
                        && idx < ignored.length
                        && ignored[idx]) {
                    return null;
                }
            }
            Object value = layers[idx];
            return value instanceof Boolean ? (Boolean) value : null;
        } catch (Throwable ignored) {
            return null;
        }
    }

    static byte[] withMuseStatsFeature(byte[] features) {
        if (features == null || features.length == 0) {
            return features;
        }
        int offset = 0;
        while (offset < features.length) {
            ProtoWireField entry = ProtoWireField.read(features, offset);
            if (entry == null || entry.number != 1 || entry.wireType != WIRE_LENGTH) {
                return features;
            }
            ProtoWireField feature = ProtoWireField.read(features, entry.valueStart);
            if (feature == null || feature.end > entry.end) {
                return features;
            }
            if (feature.number == MUSE_STATS_FEATURE_FIELD) {
                return features;
            }
            offset = entry.end;
        }
        byte[] featureMsg = protoLengthField(MUSE_STATS_FEATURE_FIELD, new byte[0]);
        return concatBytes(features, protoLengthField(1, featureMsg));
    }

    static byte[] withMuseStatsWordLimit(byte[] params) {
        if (params == null) {
            return null;
        }
        boolean hasConfig = false;
        int offset = 0;
        while (offset < params.length) {
            ProtoWireField field = ProtoWireField.read(params, offset);
            if (field == null) {
                return params;
            }
            if (field.number == MUSE_STATS_CONFIG_FIELD) {
                if (field.wireType != WIRE_LENGTH) {
                    return params;
                }
                hasConfig = true;
                Integer limit = readLastVarintField(
                        params, field.valueStart, field.end, MUSE_STATS_WORD_LIMIT_FIELD);
                if (limit == null || limit.intValue() > 0) {
                    return params;
                }
            }
            offset = field.end;
        }
        ByteArrayOutputStream config = new ByteArrayOutputStream();
        if (!hasConfig) {
            writeProtoVarintField(
                    config, MUSE_STATS_MIN_OCCURRENCE_FIELD, DEFAULT_MUSE_MIN_OCCURRENCE);
            writeProtoVarintField(
                    config, MUSE_STATS_LEARNED_BUDGET_FIELD, DEFAULT_MUSE_LEARNED_BUDGET);
        }
        writeProtoVarintField(config, MUSE_STATS_WORD_LIMIT_FIELD, DEFAULT_MUSE_WORD_LIMIT);
        return concatBytes(params, protoLengthField(MUSE_STATS_CONFIG_FIELD, config.toByteArray()));
    }

    private static Integer readLastVarintField(byte[] bytes, int start, int end, int fieldNumber) {
        int value = 0;
        int offset = start;
        while (offset < end) {
            ProtoWireField field = ProtoWireField.read(bytes, offset);
            if (field == null || field.end > end) {
                return null;
            }
            if (field.number == fieldNumber) {
                if (field.wireType != WIRE_VARINT) {
                    return null;
                }
                value = field.varint;
            }
            offset = field.end;
        }
        return Integer.valueOf(value);
    }

    private static byte[] protoLengthField(int number, byte[] value) {
        ByteArrayOutputStream out = new ByteArrayOutputStream();
        writeProtoVarint(out, (number << 3) | WIRE_LENGTH);
        writeProtoVarint(out, value.length);
        out.write(value, 0, value.length);
        return out.toByteArray();
    }

    private static void writeProtoVarintField(ByteArrayOutputStream out, int number, int value) {
        writeProtoVarint(out, (number << 3) | WIRE_VARINT);
        writeProtoVarint(out, value);
    }

    private static void writeProtoVarint(ByteArrayOutputStream out, int value) {
        while ((value & ~0x7f) != 0) {
            out.write((value & 0x7f) | 0x80);
            value >>>= 7;
        }
        out.write(value);
    }

    private static byte[] concatBytes(byte[] first, byte[] second) {
        byte[] result = Arrays.copyOf(first, first.length + second.length);
        System.arraycopy(second, 0, result, first.length, second.length);
        return result;
    }

    private static Object findEnumConstantByName(Class<?> enumClass, String targetName) {
        Object[] constants = enumClass != null ? enumClass.getEnumConstants() : null;
        if (constants == null) {
            return null;
        }
        for (Object constant : constants) {
            if (constant instanceof Enum<?> e && targetName.equals(e.name())) {
                return constant;
            }
        }
        return null;
    }

    private static final class ProtoWireField {
        final int number;
        final int wireType;
        final int valueStart;
        final int end;
        final int varint;

        private ProtoWireField(int number, int wireType, int valueStart, int end, int varint) {
            this.number = number;
            this.wireType = wireType;
            this.valueStart = valueStart;
            this.end = end;
            this.varint = varint;
        }

        static ProtoWireField read(byte[] bytes, int offset) {
            long[] tag = readVarint(bytes, offset);
            if (tag == null || tag[0] > Integer.MAX_VALUE || (tag[0] >>> 3) == 0) {
                return null;
            }
            int number = (int) (tag[0] >>> 3);
            int wireType = (int) (tag[0] & 7);
            int position = (int) tag[1];
            switch (wireType) {
                case WIRE_VARINT: {
                    long[] value = readVarint(bytes, position);
                    return value == null
                            ? null
                            : new ProtoWireField(
                                    number, wireType, position, (int) value[1], (int) value[0]);
                }
                case WIRE_FIXED64:
                    return position + 8 > bytes.length
                            ? null
                            : new ProtoWireField(number, wireType, position, position + 8, 0);
                case WIRE_FIXED32:
                    return position + 4 > bytes.length
                            ? null
                            : new ProtoWireField(number, wireType, position, position + 4, 0);
                case WIRE_LENGTH: {
                    long[] length = readVarint(bytes, position);
                    if (length == null || length[0] > bytes.length) {
                        return null;
                    }
                    int start = (int) length[1];
                    long end = start + length[0];
                    return end > bytes.length
                            ? null
                            : new ProtoWireField(number, wireType, start, (int) end, 0);
                }
                default:
                    return null;
            }
        }

        private static long[] readVarint(byte[] bytes, int offset) {
            long value = 0;
            for (int shift = 0; shift < 64 && offset < bytes.length; shift += 7) {
                int b = bytes[offset++] & 0xff;
                value |= (long) (b & 0x7f) << shift;
                if ((b & 0x80) == 0) {
                    return new long[]{value, offset};
                }
            }
            return null;
        }
    }

    /**
     * Recomputes all cached live-toggleable Gboard flag instances and fires Gboard's internal
     * flag-change listeners when a value changed.
     */
    public static void refreshLiveFlags() {
        invalidateToggleCache();
        Context ctx = applicationContext;
        if (ctx != null) {
            attachDefaultPrefsListenerIfNeeded(ctx);
        }
        List<Object> flags;
        synchronized (FLAG_CACHE_LOCK) {
            if (LIVE_TOGGLE_FLAGS.isEmpty()) {
                return;
            }
            flags = new ArrayList<Object>(LIVE_TOGGLE_FLAGS.keySet());
        }
        for (Object flag : flags) {
            if (flag == null) {
                continue;
            }
            try {
                FlagHandles handles = resolveHandles(flag.getClass());
                if (handles == null || handles.recomputeMethod == null) {
                    continue;
                }
                boolean changed;
                synchronized (flag) {
                    Object res = handles.recomputeMethod.invoke(flag);
                    changed = Boolean.TRUE.equals(res);
                }
                if (changed && handles.notifyMethod != null) {
                    handles.notifyMethod.invoke(flag);
                }
            } catch (Throwable throwable) {
                logWarningSafely("Live flag refresh failed", throwable);
            }
        }
    }

    /**
     * Preserves clean word/sentence spacing when Rambler inserts text in append-only mode
     * (where the server received 0 characters of surrounding text).
     */
    public static CharSequence adjustAppendSpacing(
            CharSequence before, CharSequence after, CharSequence text) {
        if (text == null || text.length() == 0) {
            return text;
        }
        boolean prependSpace = false;
        if (before != null && before.length() > 0) {
            char prev = before.charAt(before.length() - 1);
            char first = text.charAt(0);
            if (!Character.isWhitespace(prev)
                    && !isOpeningDelimiter(prev)
                    && !Character.isWhitespace(first)
                    && !isClosingOrAttachingPunctuation(first)
                    && !(isCjk(prev) && isCjk(first))) {
                prependSpace = true;
            }
        }
        boolean appendSpace = false;
        if (after != null && after.length() > 0) {
            char last = text.charAt(text.length() - 1);
            char next = after.charAt(0);
            if (!Character.isWhitespace(last)
                    && !isOpeningDelimiter(last)
                    && !Character.isWhitespace(next)
                    && !isClosingOrAttachingPunctuation(next)
                    && !(isCjk(last) && isCjk(next))) {
                appendSpace = true;
            }
        }
        if (!prependSpace && !appendSpace) {
            return text;
        }
        StringBuilder builder = new StringBuilder(
                text.length() + (prependSpace ? 1 : 0) + (appendSpace ? 1 : 0));
        if (prependSpace) {
            builder.append(' ');
        }
        builder.append(text);
        if (appendSpace) {
            builder.append(' ');
        }
        return builder.toString();
    }

    private static void rememberLiveFlag(Object flagInstance, String flagName) {
        if (flagInstance == null) {
            return;
        }
        synchronized (FLAG_CACHE_LOCK) {
            LIVE_TOGGLE_FLAGS.put(flagInstance, flagName);
        }
        if (!PREF_LISTENER_ATTACHED.get() || !RAMBLER_PREF_LISTENER_ATTACHED.get()) {
            attachDefaultPrefsListenerIfNeeded(resolveContext());
        }
    }

    private static String readFlagName(Object flagInstance) throws Exception {
        FlagHandles handles = resolveHandles(flagInstance.getClass());
        if (handles == null || handles.nameField == null) {
            return null;
        }
        Object value = handles.nameField.get(flagInstance);
        return value instanceof String text ? text : null;
    }

    private static FlagHandles resolveHandles(Class<?> flagClass) {
        if (flagClass == null) {
            return null;
        }
        String nameCfg = RamblerDynamicConfig.FLAG_NAME_FIELD;
        String recomputeCfg = RamblerDynamicConfig.FLAG_RECOMPUTE_METHOD;
        String notifyCfg = RamblerDynamicConfig.FLAG_NOTIFY_METHOD;
        FlagHandles existing = HANDLES_CACHE.get(flagClass);
        if (existing != null && existing.matchesConfig(nameCfg, recomputeCfg, notifyCfg)) {
            return existing;
        }
        HANDLE_RESOLUTION_COUNT.incrementAndGet();
        FlagHandles created = FlagHandles.forClass(flagClass, nameCfg, recomputeCfg, notifyCfg);
        if (HANDLES_CACHE.size() < MAX_FLAG_HANDLES_CACHE || HANDLES_CACHE.containsKey(flagClass)) {
            HANDLES_CACHE.put(flagClass, created);
        }
        return created;
    }

    private static Object enableBoolean(Object originalResult) {
        return originalResult instanceof Boolean ? Boolean.TRUE : originalResult;
    }

    private static boolean isOpeningDelimiter(char ch) {
        return ch == '(' || ch == '[' || ch == '{' || ch == '<' || ch == '/'
                || ch == '\u201C' || ch == '\u2018' || ch == '\uFF08'
                || ch == '\u300C' || ch == '\u300E' || ch == '\u3010' || ch == '\u300A';
    }

    private static boolean isClosingOrAttachingPunctuation(char ch) {
        return ch == '.' || ch == ',' || ch == '!' || ch == '?' || ch == ';' || ch == ':'
                || ch == ')' || ch == ']' || ch == '}' || ch == '>' || ch == '\'' || ch == '"'
                || ch == '%' || ch == '\u201D' || ch == '\u2019' || ch == '\u2026'
                || ch == '\u3002' || ch == '\uFF0C' || ch == '\uFF01' || ch == '\uFF1F'
                || ch == '\uFF1B' || ch == '\uFF1A' || ch == '\u3001' || ch == '\uFF09'
                || ch == '\u300D' || ch == '\u300F' || ch == '\u3011' || ch == '\u300B';
    }

    private static boolean isCjk(char ch) {
        Character.UnicodeBlock block = Character.UnicodeBlock.of(ch);
        return block == Character.UnicodeBlock.CJK_UNIFIED_IDEOGRAPHS
                || block == Character.UnicodeBlock.CJK_UNIFIED_IDEOGRAPHS_EXTENSION_A
                || block == Character.UnicodeBlock.CJK_COMPATIBILITY_IDEOGRAPHS
                || block == Character.UnicodeBlock.HIRAGANA
                || block == Character.UnicodeBlock.KATAKANA
                || block == Character.UnicodeBlock.CJK_SYMBOLS_AND_PUNCTUATION
                || block == Character.UnicodeBlock.HALFWIDTH_AND_FULLWIDTH_FORMS;
    }

    static Context resolveContext() {
        Context cached = applicationContext;
        if (cached != null) {
            if (!PREF_LISTENER_ATTACHED.get() || !RAMBLER_PREF_LISTENER_ATTACHED.get()) {
                attachDefaultPrefsListenerIfNeeded(cached);
            }
            return cached;
        }
        Context resolved = reflectedApplicationContext(
                "android.app.ActivityThread", "currentApplication");
        if (resolved == null) {
            resolved = reflectedApplicationContext(
                    "android.app.AppGlobals", "getInitialApplication");
        }
        if (resolved != null) {
            applicationContext = resolved;
            attachDefaultPrefsListenerIfNeeded(resolved);
        }
        return resolved;
    }

    private static Context reflectedApplicationContext(String className, String methodName) {
        try {
            Class<?> owner = Class.forName(className);
            Method method = owner.getMethod(methodName);
            Object value = method.invoke(null);
            if (!(value instanceof Application)) {
                return null;
            }
            Context context = (Context) value;
            Context app = context.getApplicationContext();
            return app != null ? app : context;
        } catch (Throwable ignored) {
            return null;
        }
    }

    private static void logWarningSafely(String message, Throwable throwable) {
        try {
            Log.w(TAG, message, throwable);
        } catch (Throwable ignored) {
            // Hooks must never throw into Gboard.
        }
    }

    private static final class FlagHandles {
        final Class<?> flagClass;
        final String nameFieldConfig;
        final String recomputeMethodConfig;
        final String notifyMethodConfig;
        final Field nameField;
        final Method recomputeMethod;
        final Method notifyMethod;
        final Field layersArrayField;
        final Field ignoredLayersField;
        final int overrideLayerIndex;

        private FlagHandles(
                Class<?> flagClass,
                String nameFieldConfig,
                String recomputeMethodConfig,
                String notifyMethodConfig,
                Field nameField,
                Method recomputeMethod,
                Method notifyMethod,
                Field layersArrayField,
                Field ignoredLayersField,
                int overrideLayerIndex) {
            this.flagClass = flagClass;
            this.nameFieldConfig = nameFieldConfig;
            this.recomputeMethodConfig = recomputeMethodConfig;
            this.notifyMethodConfig = notifyMethodConfig;
            this.nameField = nameField;
            this.recomputeMethod = recomputeMethod;
            this.notifyMethod = notifyMethod;
            this.layersArrayField = layersArrayField;
            this.ignoredLayersField = ignoredLayersField;
            this.overrideLayerIndex = overrideLayerIndex;
        }

        boolean matchesConfig(String nameCfg, String recomputeCfg, String notifyCfg) {
            return (this.nameFieldConfig == nameCfg || Objects.equals(this.nameFieldConfig, nameCfg))
                    && (this.recomputeMethodConfig == recomputeCfg
                            || Objects.equals(this.recomputeMethodConfig, recomputeCfg))
                    && (this.notifyMethodConfig == notifyCfg
                            || Objects.equals(this.notifyMethodConfig, notifyCfg));
        }

        static FlagHandles forClass(
                Class<?> cls,
                String nameCfg,
                String recomputeCfg,
                String notifyCfg) {
            Field nameField = null;
            if (nameCfg != null && !nameCfg.isEmpty()) {
                for (Class<?> c = cls; c != null && c != Object.class; c = c.getSuperclass()) {
                    try {
                        Field f = c.getDeclaredField(nameCfg);
                        if (f.getType() == String.class) {
                            f.setAccessible(true);
                            nameField = f;
                            break;
                        }
                    } catch (Throwable ignored) {
                        // Walk superclass chain or fall back to String-field scan.
                    }
                }
            }
            if (nameField == null) {
                for (Class<?> c = cls; c != null && c != Object.class && nameField == null;
                        c = c.getSuperclass()) {
                    for (Field candidate : c.getDeclaredFields()) {
                        if (candidate.getType() == String.class) {
                            candidate.setAccessible(true);
                            nameField = candidate;
                            break;
                        }
                    }
                }
            }

            Field layersArrayField = null;
            Field ignoredLayersField = null;
            int overrideLayerIndex = -1;
            for (Class<?> c = cls; c != null && c != Object.class; c = c.getSuperclass()) {
                for (Field candidate : c.getDeclaredFields()) {
                    int mods = candidate.getModifiers();
                    Class<?> type = candidate.getType();
                    if (!Modifier.isStatic(mods)) {
                        if (layersArrayField == null && type == Object[].class) {
                            candidate.setAccessible(true);
                            layersArrayField = candidate;
                        } else if (ignoredLayersField == null && type == boolean[].class) {
                            candidate.setAccessible(true);
                            ignoredLayersField = candidate;
                        }
                    } else if (overrideLayerIndex < 0
                            && type.isArray()
                            && type.getComponentType() != null
                            && type.getComponentType().isEnum()) {
                        overrideLayerIndex = resolveOverrideSlotIndex(type.getComponentType());
                    }
                }
            }

            Method recompute = findNoArgMethod(cls, recomputeCfg, boolean.class);
            Method notify = findNoArgMethod(cls, notifyCfg, void.class);
            return new FlagHandles(
                    cls,
                    nameCfg,
                    recomputeCfg,
                    notifyCfg,
                    nameField,
                    recompute,
                    notify,
                    layersArrayField,
                    ignoredLayersField,
                    overrideLayerIndex);
        }

        private static int resolveOverrideSlotIndex(Class<?> enumClass) {
            Object override = findEnumConstantByName(enumClass, "OVERRIDE");
            if (override == null) {
                return -1;
            }
            for (Field field : enumClass.getDeclaredFields()) {
                if (!Modifier.isStatic(field.getModifiers())
                        && !field.isSynthetic()
                        && field.getType() == int.class) {
                    try {
                        field.setAccessible(true);
                        int value = field.getInt(override);
                        if (value >= 0) {
                            return value;
                        }
                    } catch (Throwable ignored) {
                        // Try next field or fall back to ordinal.
                    }
                }
            }
            return ((Enum<?>) override).ordinal();
        }

        private static Method findNoArgMethod(
                Class<?> cls, String name, Class<?> expectedReturn) {
            if (name == null || name.isEmpty()) {
                return null;
            }
            for (Class<?> c = cls; c != null && c != Object.class; c = c.getSuperclass()) {
                try {
                    Method method = c.getDeclaredMethod(name);
                    if (method.getReturnType() != expectedReturn) {
                        return null;
                    }
                    method.setAccessible(true);
                    return method;
                } catch (Throwable ignored) {
                    // Continue searching superclass chain.
                }
            }
            return null;
        }
    }
}
