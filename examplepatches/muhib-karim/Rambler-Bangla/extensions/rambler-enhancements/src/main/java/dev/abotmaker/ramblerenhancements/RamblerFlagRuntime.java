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
 * ({@link RamblerDynamicConfig}{@code .FEATURE_*}) are modified. Live user toggles immediately
 * recompute and notify cached flag instances without needing a Gboard restart.</p>
 */
public final class RamblerFlagRuntime {
    private static final String TAG = "RamblerEnhancements";

    // Core Rambler+ / Agentic Dictation enablement flags
    public static final String ENABLE_AGENTIC_DICTATION_FLAG = "enable_agentic_dictation";
    public static final String CONFIG_AGENTIC_DICTATION_FLAG = "config_agentic_dictation";
    public static final String ENABLE_JETSON_IN_TOOLBAR_FLAG = "enable_jetson_in_toolbar";
    public static final String ENABLE_RAMBLER_AL_TOOLBAR_FLAG = "enable_rambler_al_toolbar";
    public static final String ENABLE_RAMBLER_TOOLBAR_AT_CURSOR_FLAG = "enable_rambler_toolbar_at_cursor_position";
    public static final String AD_ACTIVATION_TYPE_FLAG = "ad_activation_type";

    // nl-morphe-patches Rambler toolbar, revert & quick-paste extras
    public static final String RAMBLER_OVERFLOW_MENU_FLAG = "enable_rambler_al_toolbar_overflow_menu";
    public static final String RAMBLER_PRESERVE_REWRITTEN_FLAG = "rambler_preserve_rewritten_text_on_revert";
    /** Upstream alias for {@link #RAMBLER_PRESERVE_REWRITTEN_FLAG}. */
    public static final String PRESERVE_REWRITTEN_TEXT_ON_REVERT_FLAG = RAMBLER_PRESERVE_REWRITTEN_FLAG;
    public static final String QUICK_PASTE_DIRECT_CHIP_FLAG = "enable_system_clipboard_direct_paste_for_quick_paste";
    public static final String EMAIL_PROVIDER_COMPLETION_FLAG = "enable_email_provider_completion";

    // Custom instructions
    public static final String CUSTOM_INSTRUCTION_FLAG = "agentic_dictation_enable_custom_instruction";
    public static final String EXPERIMENTAL_INSTRUCTIONS_PER_LOCALE_FLAG = "experimental_instructions_per_locale";

    // Personal dictionary & contact biasing (UserFeatureCache MUSE_STATS)
    public static final String SHOW_DICTIONARY_SETTINGS_FLAG = "show_rambler_dict_settings";
    public static final String SHOW_CLEAR_ALL_FLAG = "show_clear_all_corrected_words_settings";
    public static final String SEND_WORDS_FLAG = "enable_user_contact_biasing";
    public static final String FEATURE_CACHE_FLAG = "enable_user_feature_cache";
    public static final String USER_FEATURE_CACHE_FEATURES_FLAG = "enabled_user_feature_cache_features";
    public static final String INPUT_ACTIONS_PROCESSOR_PARAMS_FLAG = "input_actions_processor_params";
    public static final String EXPERIMENTAL_BIASING_INSTRUCTIONS_FLAG = "enable_experimental_instructions_for_biasing";
    public static final String EXPERIMENTAL_INSTRUCTIONS_AS_USER_PREFS_FLAG = "experimental_instructions_as_user_preferences";
    public static final String DUAL_STREAM_BIASING_ARBITRATION_FLAG = "enable_dual_stream_biasing_arbitration";
    public static final String WINDOW_PHONETIC_ARBITRATION_FLAG = "enable_window_phonetic_arbitration";
    public static final String CORRECTION_LIST_SETTING_FLAG = "enable_rambler_voice_correction_list_setting";
    public static final String CORRECTION_LIST_IMPORT_EXPORT_FLAG = "enable_rambler_voice_correction_list_import_export";

    // Rotation grace
    public static final String AGENTIC_DICTATION_DEACTIVATION_DELAY_MS_FLAG = "agentic_dictation_deactivation_delay_ms";
    private static final long ROTATION_GRACE_WINDOW_MS = 2000L;
    private static final long ROTATION_GRACE_DELAY_MS = 2500L;

    // Frequent Emojis & Emoji Kitchen Browse
    public static final String FREQUENT_EMOJI_RECENT_TAB_FLAG = "enable_frequent_emoji_recent_Tab";
    public static final String EMOJI_KITCHEN_BROWSE_LANGUAGES_FLAG = "supported_languages_for_emoji_kitchen_browse";
    public static final String EMOJI_KITCHEN_BROWSE_SEARCH_LANGUAGES_FLAG = "supported_languages_for_emoji_kitchen_search_in_browse";
    public static final String EMOJI_KITCHEN_BROWSE_ENTRY_V2_FLAG = "enable_emoji_kitchen_browse_entry_point_v2";
    public static final String EMOJI_KITCHEN_BROWSE_TRANSITION_FLAG = "enable_transition_between_emoji_and_emoji_kitchen_browse";
    public static final String ENABLE_EMOJI_KITCHEN_BROWSE_FLAG = "enable_emoji_kitchen_browse";

    // Proactive Undo flags
    public static final String UNDO_PROACTIVE_POST_CORRECTION_FLAG = "undo_proactive_post_correction";
    public static final String UNDO_PROACTIVE_AUTO_CORRECTION_COOPERATIVE_FLAG = "undo_proactive_auto_correction_cooperative";
    public static final String UNDO_ENABLE_CHUNK_FUSION_FLAG = "undo_enable_chunk_fusion";
    public static final String NGA_ENABLE_UNDO_DELETE_FLAG = "nga_enable_undo_delete";
    public static final String UNDO_STOP_DEFERRED_RANGE_NOTIFICATION_FLAG = "undo_stop_deferred_range_notification";
    public static final String UNDO_STOP_PK_HANDLING_FLAG = "undo_stop_pk_handling";
    public static final String UNDO_PROMOTION_BANNER_THRESHOLD_FLAG = "undo_promotion_banner_threshold";
    public static final String UNDO_MAX_CHUNK_FLAG = "undo_max_chunk";
    public static final String UNDO_TRUNCATE_SUFFIX_LEN_FLAG = "undo_truncate_suffix_len";
    public static final String UNDO_SUPPRESS_APP_PATTERN_FLAG = "undo_suppress_app_pattern";

    // Inline Spell Checker Chips flags
    public static final String ENABLE_SPELLCHECKER_CHIPS_UI_FLAG = "enable_spellchecker_chips_ui";
    public static final String ENABLE_SPELLCHECKER_CHIPS_UI_V2_FLAG = "enable_spellchecker_chips_ui_v2";
    public static final String ENABLE_SPELLCHECKER_CHIPS_ADD_TO_DICT_FLAG = "enable_spellchecker_chips_ui_add_to_dictionary";

    // Google Sans Flex typography flags
    public static final String GOOGLE_SANS_FLEX_FLAG = "google_sans_flex";
    public static final String PLATFORM_GOOGLE_SANS_FLEX_FLAG = "platform_google_sans_flex";

    // Bluetooth earbuds low-latency mic routing flag
    public static final String ENABLE_USE_BLUETOOTH_SETTING_FLAG = "enable_use_bluetooth_setting";

    // Cursor-aware & append-only editing
    public static final String CURSOR_AWARENESS_FLAG = "jetson_enable_cursor_awareness";
    public static final String SELECTED_TEXT_ONLY_FLAG = "jetson_send_only_selected_text_if_present";
    public static final String RESELECT_AFTER_EDIT_FLAG = "jetson_reselect_after_edit";
    public static final String POSITION_CURSOR_AFTER_LAST_DIFF_FLAG = "jetson_position_cursor_after_last_diff";
    public static final String SURROUNDING_TEXT_LIMIT_FLAG = "jetson_surrounding_text_length_limit";

    // App context
    public static final String APP_CONTEXT_FLAG = "agentic_dictation_enable_app_info_context";

    // Reliability & session duration
    public static final String AUTO_PARALLEL_RETRY_FLAG = "agentic_dictation_enable_auto_parallel_retry";
    public static final String PCM_AUDIO_CACHING_FLAG = "enable_pcm_audio_caching_for_offline_fallback";
    public static final String DEFER_ERROR_PROPAGATION_FLAG = "jetson_defer_error_propagation_on_network_failure";
    public static final String MAX_SESSION_DURATION_FLAG = "jetson_max_session_duration_seconds";
    public static final String TIMEOUT_WARNING_FLAG = "jetson_timeout_warning_seconds";

    // Native Voice Toolbar & Direct-to-Dictation flags
    public static final String CONFIG_GLOBAL_DIRECT_TO_DICTATION_FLAG = "config_global_direct_to_dictation";
    public static final String SHOW_DIRECT_TO_DICTATION_ACCESS_POINT_FLAG = "show_direct_to_dictation_access_point";
    public static final String ENABLE_VOICE_WIDGET_FLAG = "enable_voice_widget";
    public static final String ENABLE_ACTION_KEY_ON_VOICE_TOOLBAR_FLAG = "enable_action_key_on_voice_toolbar";
    public static final String GRADIENT_ANIMATION_ON_COLLAPSE_BUTTON_FLAG = "gradient_animation_on_collapse_button";
    public static final String AUTO_COLLAPSE_KEYBOARD_ON_MIC_FLAG = "auto_collapse_keyboard_on_first_mic_tap";
    public static final String ENABLE_GLOBAL_DIRECT_TO_VOICE_TOOLBAR_FLAG = "enable_global_direct_to_voice_toolbar";

    private static final int WIRE_VARINT = 0, WIRE_FIXED64 = 1, WIRE_LENGTH = 2, WIRE_FIXED32 = 5;
    private static final int MUSE_STATS_FEATURE_FIELD = 23, MUSE_STATS_CONFIG_FIELD = 8;
    private static final int MUSE_STATS_MIN_OCCURRENCE_FIELD = 5, MUSE_STATS_LEARNED_BUDGET_FIELD = 11, MUSE_STATS_WORD_LIMIT_FIELD = 17;
    private static final int DEFAULT_MUSE_MIN_OCCURRENCE = 1, DEFAULT_MUSE_LEARNED_BUDGET = 100, DEFAULT_MUSE_WORD_LIMIT = 500;
    private static final int MAX_FLAG_HANDLES_CACHE = 64;
    private static final String OPENING_DELIMS = "([{</\u201C\u2018\uFF08\u300C\u300E\u3010\u300A";
    private static final String CLOSING_PUNCT = ".,!?;:)]}>'\"%\u201D\u2019\u2026\u3002\uFF0C\uFF01\uFF1F\uFF1B\uFF1A\u3001\uFF09\u300D\u300F\u3011\u300B";

    private static final Object FLAG_CACHE_LOCK = new Object();
    private static final WeakHashMap<Object, String> LIVE_TOGGLE_FLAGS = new WeakHashMap<>();
    private static final ConcurrentHashMap<Class<?>, FlagHandles> HANDLES_CACHE = new ConcurrentHashMap<>();
    private static final AtomicLong HANDLE_RESOLUTION_COUNT = new AtomicLong(0L);
    private static final AtomicBoolean CONTEXT_HYDRATED = new AtomicBoolean(false);
    private static final AtomicBoolean GBOARD_LISTENER_ATTACHED = new AtomicBoolean(false);
    private static final AtomicBoolean DISPLAY_LISTENER_ATTACHED = new AtomicBoolean(false);
    private static final PrefSlot DEFAULT_PREFS_SLOT = new PrefSlot();
    private static final PrefSlot RAMBLER_PREFS_SLOT = new PrefSlot();
    private static final PrefSlot GBOARD_BACKING_SLOT = new PrefSlot();
    private static final ThreadLocal<Boolean> ATTACHING_LISTENERS = new ThreadLocal<>();
    private static final ThreadLocal<Boolean> SYNCING_NATIVE_OVERRIDE = new ThreadLocal<>();
    private static final ThreadLocal<Boolean> SUPPRESS_PREF_LISTENER_REFRESH = new ThreadLocal<>();
    private static volatile long lastDisplayChangeElapsedMs = 0L;
    private static volatile DisplayManager.DisplayListener retainedDisplayListener;
    private static volatile Context applicationContext;
    private static volatile String activePackageName;

    // Listener-invalidated volatile caches + testing overrides for runtime toggles.
    private static final AtomicLong CACHE_GENERATION = new AtomicLong(0L);
    private static final List<CachedToggle<?>> ALL_TOGGLES = new ArrayList<>();
    private static final CachedToggle<Boolean> T_USE_DICT = new CachedToggle<>();
    private static final CachedToggle<Boolean> T_APPEND_ONLY = new CachedToggle<>();
    private static final CachedToggle<Boolean> T_CURSOR_EDIT = new CachedToggle<>();
    private static final CachedToggle<Boolean> T_RESELECT = new CachedToggle<>();
    private static final CachedToggle<Boolean> T_SMART_CURSOR = new CachedToggle<>();
    private static final CachedToggle<Boolean> T_PRESERVE_UNDO = new CachedToggle<>();
    private static final CachedToggle<Boolean> T_APP_CONTEXT = new CachedToggle<>();
    private static final CachedToggle<Boolean> T_AUTO_RETRY = new CachedToggle<>();
    private static final CachedToggle<Integer> T_MAX_SESSION = new CachedToggle<>();
    private static final CachedToggle<Boolean> T_VOICE_TOOLBAR = new CachedToggle<>();
    private static final CachedToggle<Boolean> T_AUTO_COLLAPSE = new CachedToggle<>();
    private static final CachedToggle<Boolean> T_DIRECT_TOOLBAR = new CachedToggle<>();
    private static final CachedToggle<Boolean> T_STRICT_BIASING = new CachedToggle<>();
    private static final CachedToggle<Boolean> T_DUAL_STREAM = new CachedToggle<>();
    private static final CachedToggle<String> T_PER_LOCALE = new CachedToggle<>();
    private static final CachedToggle<Boolean> T_UNLIMITED_UNDO = new CachedToggle<>();
    private static final CachedToggle<Boolean> T_PROACTIVE_UNDO = new CachedToggle<>();
    private static final CachedToggle<Boolean> T_FREQUENT_EMOJIS = new CachedToggle<>();
    private static final CachedToggle<Boolean> T_EMOJI_KITCHEN = new CachedToggle<>();
    private static final CachedToggle<Boolean> T_UNLIMITED_TRANSLATE = new CachedToggle<>();
    private static final CachedToggle<Boolean> T_SPELL_CHIPS = new CachedToggle<>();
    private static final CachedToggle<Boolean> T_GOOGLE_SANS = new CachedToggle<>();
    private static final ConcurrentHashMap<String, Boolean> CACHED_HIDDEN_FLAGS = new ConcurrentHashMap<>();

    private interface ContextReader<T> {
        T read(Context ctx);
    }

    private static final class CachedToggle<T> {
        volatile T cached;
        volatile T override;

        CachedToggle() {
            ALL_TOGGLES.add(this);
        }

        void setOverride(T value) {
            override = value;
        }

        void clearCache() {
            cached = null;
        }

        void clearOverride() {
            override = null;
        }

        T read(ContextReader<T> reader) {
            T ov = override;
            if (ov != null) return ov;
            T hit = cached;
            if (hit != null) return hit;
            long gen = CACHE_GENERATION.get();
            Context ctx = resolveContext();
            T value = reader.read(ctx);
            if (canUseToggleCache(ctx) && CACHE_GENERATION.get() == gen) {
                cached = value;
            }
            return value;
        }
    }

    private static final class PrefSlot {
        final AtomicBoolean attached = new AtomicBoolean(false);
        volatile SharedPreferences prefs;
        volatile SharedPreferences.OnSharedPreferenceChangeListener listener;

        void attach(SharedPreferences target, SharedPreferences.OnSharedPreferenceChangeListener next) {
            if (target == null || target == prefs) return;
            synchronized (FLAG_CACHE_LOCK) {
                if (target == prefs) return;
                unregisterListenerSafely(prefs, listener);
                listener = next;
                prefs = target;
                target.registerOnSharedPreferenceChangeListener(next);
                attached.set(true);
                invalidateToggleCache();
            }
        }

        void clearLocked() {
            unregisterListenerSafely(prefs, listener);
            prefs = null;
            listener = null;
        }
    }

    private RamblerFlagRuntime() {
    }

    public static void seedApplicationContext(Context context) {
        if (context == null) return;
        Context resolved = context;
        try {
            Context app = context.getApplicationContext();
            if (app != null) resolved = app;
        } catch (Throwable ignored) {
        }
        Context previous = applicationContext;
        applicationContext = resolved;
        if (previous != resolved) invalidateToggleCache();
        attachDefaultPrefsListenerIfNeeded(resolved);
    }

    public static void seedAndRefreshIfNeeded(Context context) {
        if (context == null) return;
        boolean hadGboardListener = GBOARD_LISTENER_ATTACHED.get();
        seedApplicationContext(context);
        if (CONTEXT_HYDRATED.compareAndSet(false, true)
                || (!hadGboardListener && GBOARD_LISTENER_ATTACHED.get())) {
            RamblerHiddenFlagOverrideRuntime.applyAtStartupIfNeeded(resolveContext());
            refreshLiveFlags();
        }
    }

    private static void attachDefaultPrefsListenerIfNeeded(Context context) {
        if (context == null || Boolean.TRUE.equals(ATTACHING_LISTENERS.get())) return;
        ATTACHING_LISTENERS.set(Boolean.TRUE);
        try {
            if (!GBOARD_LISTENER_ATTACHED.get()) {
                try {
                    if (RamblerEnhancementsSettings.registerGboardToggleListener(context, () -> {
                        invalidateToggleCache();
                        if (!Boolean.TRUE.equals(SUPPRESS_PREF_LISTENER_REFRESH.get())) {
                            refreshLiveFlags();
                        }
                    })) {
                        GBOARD_LISTENER_ATTACHED.set(true);
                    }
                } catch (Throwable ignored) {
                }
            }
            if (!DISPLAY_LISTENER_ATTACHED.get()) {
                try {
                    DisplayManager dm = (DisplayManager) context.getSystemService(Context.DISPLAY_SERVICE);
                    if (dm != null && DISPLAY_LISTENER_ATTACHED.compareAndSet(false, true)) {
                        DisplayManager.DisplayListener listener = new DisplayManager.DisplayListener() {
                            @Override public void onDisplayAdded(int displayId) {}
                            @Override public void onDisplayRemoved(int displayId) {}
                            @Override public void onDisplayChanged(int displayId) {
                                lastDisplayChangeElapsedMs = SystemClock.elapsedRealtime();
                            }
                        };
                        retainedDisplayListener = listener;
                        dm.registerDisplayListener(listener, null);
                    }
                } catch (Throwable ignored) {
                }
            }
            try {
                DEFAULT_PREFS_SLOT.attach(
                        RamblerEnhancementsSettings.defaultPreferencesOrNull(context),
                        (prefs, key) -> {
                            invalidateToggleCache();
                            if (RamblerEnhancementsSettings.isLiveToggleKey(key)
                                    && !Boolean.TRUE.equals(SUPPRESS_PREF_LISTENER_REFRESH.get())) {
                                refreshLiveFlags();
                            }
                        });
            } catch (Throwable ignored) {
            }
            try {
                RAMBLER_PREFS_SLOT.attach(
                        RamblerEnhancementsSettings.preferencesOrNull(context),
                        (prefs, key) -> invalidateToggleCache());
            } catch (Throwable ignored) {
            }
            try {
                SharedPreferences backing = RamblerEnhancementsSettings.gboardBackingPreferencesOrNull(context);
                if (backing != null && backing != DEFAULT_PREFS_SLOT.prefs && backing != RAMBLER_PREFS_SLOT.prefs) {
                    GBOARD_BACKING_SLOT.attach(backing, (prefs, key) -> invalidateToggleCache());
                }
            } catch (Throwable ignored) {
            }
        } finally {
            ATTACHING_LISTENERS.remove();
        }
    }

    private static void unregisterListenerSafely(
            SharedPreferences prefs, SharedPreferences.OnSharedPreferenceChangeListener listener) {
        if (prefs == null || listener == null) return;
        try {
            prefs.unregisterOnSharedPreferenceChangeListener(listener);
        } catch (Throwable ignored) {
        }
    }

    static void invalidateToggleCache() {
        CACHE_GENERATION.incrementAndGet();
        for (CachedToggle<?> toggle : ALL_TOGGLES) toggle.clearCache();
        CACHED_HIDDEN_FLAGS.clear();
    }

    private static boolean canUseToggleCache(Context ctx) {
        return ctx != null && DEFAULT_PREFS_SLOT.attached.get() && RAMBLER_PREFS_SLOT.attached.get();
    }

    static int cachedHandleCountForTesting() { return HANDLES_CACHE.size(); }
    static long handleResolutionCountForTesting() { return HANDLE_RESOLUTION_COUNT.get(); }
    static void setUseDictionaryWordsOverrideForTesting(Boolean v) { T_USE_DICT.setOverride(v); }
    static void setAppendOnlyOverrideForTesting(Boolean v) { T_APPEND_ONLY.setOverride(v); }
    static void setCursorEditingOverrideForTesting(Boolean v) { T_CURSOR_EDIT.setOverride(v); }
    static void setReselectAfterEditOverrideForTesting(Boolean v) { T_RESELECT.setOverride(v); }
    static void setSmartCursorAfterEditOverrideForTesting(Boolean v) { T_SMART_CURSOR.setOverride(v); }
    static void setPreserveTranscriptOnUndoOverrideForTesting(Boolean v) { T_PRESERVE_UNDO.setOverride(v); }
    static void setAppContextOverrideForTesting(Boolean v) { T_APP_CONTEXT.setOverride(v); }
    static void setAutoParallelRetryOverrideForTesting(Boolean v) { T_AUTO_RETRY.setOverride(v); }
    static void setMaxSessionSecondsOverrideForTesting(Integer v) { T_MAX_SESSION.setOverride(v); }
    static void setNativeVoiceToolbarOverrideForTesting(Boolean v) { T_VOICE_TOOLBAR.setOverride(v); }
    static void setAutoCollapseOnMicOverrideForTesting(Boolean v) { T_AUTO_COLLAPSE.setOverride(v); }
    static void setDirectToVoiceToolbarOverrideForTesting(Boolean v) { T_DIRECT_TOOLBAR.setOverride(v); }
    static void setStrictBiasingGuardOverrideForTesting(Boolean v) { T_STRICT_BIASING.setOverride(v); }
    static void setDualStreamArbitrationOverrideForTesting(Boolean v) { T_DUAL_STREAM.setOverride(v); }
    static void setPerLocaleInstructionsOverrideForTesting(String v) { T_PER_LOCALE.setOverride(v); }
    static void setUnlimitedUndoOverrideForTesting(Boolean v) { T_UNLIMITED_UNDO.setOverride(v); }
    static void setProactiveUndoOverrideForTesting(Boolean v) { T_PROACTIVE_UNDO.setOverride(v); }
    static void setFrequentEmojisOverrideForTesting(Boolean v) { T_FREQUENT_EMOJIS.setOverride(v); }
    static void setEmojiKitchenBrowseOverrideForTesting(Boolean v) { T_EMOJI_KITCHEN.setOverride(v); }
    static void setUnlimitedTranslateOverrideForTesting(Boolean v) { T_UNLIMITED_TRANSLATE.setOverride(v); }
    static void setSpellCheckerChipsOverrideForTesting(Boolean v) { T_SPELL_CHIPS.setOverride(v); }
    static void setGoogleSansFlexOverrideForTesting(Boolean v) { T_GOOGLE_SANS.setOverride(v); }
    static void setLastDisplayChangeElapsedMsForTesting(long ms) { lastDisplayChangeElapsedMs = ms; }

    public static void resetForTesting() {
        clearForTesting();
    }

    static void clearForTesting() {
        for (CachedToggle<?> toggle : ALL_TOGGLES) toggle.clearOverride();
        lastDisplayChangeElapsedMs = 0L;
        SYNCING_NATIVE_OVERRIDE.remove();
        SUPPRESS_PREF_LISTENER_REFRESH.remove();
        activePackageName = null;
        applicationContext = null;
        synchronized (FLAG_CACHE_LOCK) {
            DEFAULT_PREFS_SLOT.clearLocked();
            RAMBLER_PREFS_SLOT.clearLocked();
            GBOARD_BACKING_SLOT.clearLocked();
            LIVE_TOGGLE_FLAGS.clear();
        }
        HANDLES_CACHE.clear();
        HANDLE_RESOLUTION_COUNT.set(0L);
        invalidateToggleCache();
        CONTEXT_HYDRATED.set(false);
        GBOARD_LISTENER_ATTACHED.set(false);
        DEFAULT_PREFS_SLOT.attached.set(false);
        RAMBLER_PREFS_SLOT.attached.set(false);
        GBOARD_BACKING_SLOT.attached.set(false);
        DISPLAY_LISTENER_ATTACHED.set(false);
        retainedDisplayListener = null;
        RamblerEnhancementsSettings.clearGboardBridgeForTesting();
    }

    public static String getActivePackageName() {
        return activePackageName;
    }

    public static void onActivePackageChanged(Context context, String packageName) {
        if (context != null) seedApplicationContext(context);
        String normalized = packageName == null ? "" : packageName.trim();
        String previous = activePackageName == null ? "" : activePackageName;
        activePackageName = normalized.isEmpty() ? null : normalized;
        if (!normalized.equals(previous)) {
            invalidateToggleCache();
            refreshLiveFlags();
        }
    }

    private static boolean readBool(CachedToggle<Boolean> toggle, ContextReader<Boolean> reader) {
        return Boolean.TRUE.equals(toggle.read(reader));
    }

    private static boolean readWithAppOverride(Context ctx, boolean appendOnly) {
        String pkg = activePackageName;
        if (ctx != null && pkg != null && !pkg.isEmpty()) {
            RamblerCustomInstructionRules.BehaviorOverrides ov =
                    RamblerCustomInstructionRules.resolveBehaviorOverrides(ctx, pkg);
            int mode = appendOnly ? ov.appendOnly : ov.appContext;
            if (mode == RamblerCustomInstructionRules.OVERRIDE_ON) return true;
            if (mode == RamblerCustomInstructionRules.OVERRIDE_OFF) return false;
        }
        return appendOnly
                ? RamblerEnhancementsSettings.readAppendOnly(ctx)
                : RamblerEnhancementsSettings.readAppContextEnabled(ctx);
    }

    private static boolean hasCoreRamblerFeature() {
        return RamblerDynamicConfig.FEATURE_BANGLA_LITE_SCRIPT
                || RamblerDynamicConfig.FEATURE_BANGLA_PHONETIC
                || RamblerDynamicConfig.FEATURE_CUSTOM_INSTRUCTIONS
                || RamblerDynamicConfig.FEATURE_PRODUCTIVITY_TOOLS
                || RamblerDynamicConfig.FEATURE_RAMBLER_EXTRAS
                || RamblerDynamicConfig.FEATURE_VOICE_ORB;
    }

    private static boolean hasVoiceOrbFeature() {
        return RamblerDynamicConfig.FEATURE_VOICE_ORB
                || RamblerDynamicConfig.FEATURE_PRODUCTIVITY_TOOLS
                || RamblerDynamicConfig.FEATURE_HIDDEN_FLAGS;
    }

    private static boolean hasBiasingFeature() {
        return RamblerDynamicConfig.FEATURE_PERSONAL_DICTIONARY
                || RamblerDynamicConfig.FEATURE_CONTACT_NAMES;
    }

    private static boolean hasUndoFeature() {
        return RamblerDynamicConfig.FEATURE_UNLIMITED_UNDO
                || RamblerDynamicConfig.FEATURE_ROW_SWIPE_UNDO;
    }

    private static boolean hasPreserveUndoFeature() {
        return RamblerDynamicConfig.FEATURE_PRODUCTIVITY_TOOLS
                || RamblerDynamicConfig.FEATURE_CURSOR_EDITING
                || RamblerDynamicConfig.FEATURE_RAMBLER_EXTRAS
                || RamblerDynamicConfig.FEATURE_HIDDEN_FLAGS;
    }

    public static boolean isUseDictionaryWordsEnabled() {
        return hasBiasingFeature()
                && readBool(T_USE_DICT, RamblerEnhancementsSettings::readUseDictionaryWords);
    }

    public static boolean isAppendOnlyEnabled() {
        return RamblerDynamicConfig.FEATURE_CURSOR_EDITING
                && readBool(T_APPEND_ONLY, ctx -> readWithAppOverride(ctx, true));
    }

    public static boolean isCursorEditingEnabled() {
        return RamblerDynamicConfig.FEATURE_CURSOR_EDITING
                && readBool(T_CURSOR_EDIT, RamblerEnhancementsSettings::readCursorEditingEnabled);
    }

    public static boolean isReselectAfterEditEnabled() {
        return RamblerDynamicConfig.FEATURE_CURSOR_EDITING
                && readBool(T_RESELECT, RamblerEnhancementsSettings::readReselectAfterEditEnabled);
    }

    public static boolean isSmartCursorAfterEditEnabled() {
        return RamblerDynamicConfig.FEATURE_CURSOR_EDITING
                && readBool(T_SMART_CURSOR, RamblerEnhancementsSettings::readSmartCursorAfterEditEnabled);
    }

    public static boolean isPreserveTranscriptOnUndoEnabled() {
        return hasPreserveUndoFeature()
                && readBool(T_PRESERVE_UNDO, RamblerEnhancementsSettings::readPreserveTranscriptOnUndoEnabled);
    }

    public static boolean isAppContextEnabled() {
        return RamblerDynamicConfig.FEATURE_APP_CONTEXT
                && readBool(T_APP_CONTEXT, ctx -> readWithAppOverride(ctx, false));
    }

    public static boolean isAutoParallelRetryEnabled() {
        return RamblerDynamicConfig.FEATURE_PRODUCTIVITY_TOOLS
                && readBool(T_AUTO_RETRY, RamblerEnhancementsSettings::readAutoParallelRetryEnabled);
    }

    public static int getMaxSessionDurationSeconds() {
        if (!RamblerDynamicConfig.FEATURE_PRODUCTIVITY_TOOLS) return 0;
        Integer ov = T_MAX_SESSION.override;
        if (ov != null) return RamblerEnhancementsSettings.normalizeMaxSessionSeconds(ov);
        Integer value = T_MAX_SESSION.read(RamblerEnhancementsSettings::readMaxSessionSeconds);
        return value != null ? value : 0;
    }

    public static boolean isNativeVoiceToolbarEnabled() {
        return readBool(T_VOICE_TOOLBAR, RamblerEnhancementsSettings::readNativeVoiceToolbarEnabled);
    }

    public static boolean isAutoCollapseOnMicEnabled() {
        return isNativeVoiceToolbarEnabled()
                && readBool(T_AUTO_COLLAPSE, RamblerEnhancementsSettings::readAutoCollapseOnMic);
    }

    public static boolean isDirectToVoiceToolbarEnabled() {
        return isNativeVoiceToolbarEnabled()
                && readBool(T_DIRECT_TOOLBAR, RamblerEnhancementsSettings::readDirectToVoiceToolbar);
    }

    public static boolean isStrictBiasingGuardEnabled() {
        return hasBiasingFeature() && isUseDictionaryWordsEnabled()
                && readBool(T_STRICT_BIASING, RamblerEnhancementsSettings::readStrictBiasingGuardEnabled);
    }

    public static boolean isDualStreamArbitrationEnabled() {
        return hasBiasingFeature() && isUseDictionaryWordsEnabled()
                && readBool(T_DUAL_STREAM, RamblerEnhancementsSettings::readDualStreamArbitrationEnabled);
    }

    public static String getPerLocaleInstructionsWireValue() {
        if (!RamblerDynamicConfig.FEATURE_CUSTOM_INSTRUCTIONS) return "";
        return T_PER_LOCALE.read(RamblerCustomInstructionRules::buildExperimentalInstructionsPerLocale);
    }

    public static boolean isUnlimitedUndoEnabled() {
        return RamblerDynamicConfig.FEATURE_UNLIMITED_UNDO
                && readBool(T_UNLIMITED_UNDO, RamblerEnhancementsSettings::readUnlimitedUndoEnabled);
    }

    public static boolean isProactiveUndoEnabled() {
        return hasUndoFeature()
                && readBool(T_PROACTIVE_UNDO, RamblerEnhancementsSettings::readProactiveUndoEnabled);
    }

    public static boolean isFrequentEmojisEnabled() {
        return readBool(T_FREQUENT_EMOJIS, RamblerEnhancementsSettings::readFrequentEmojisEnabled);
    }

    public static boolean isEmojiKitchenBrowseEnabled() {
        return readBool(T_EMOJI_KITCHEN, RamblerEnhancementsSettings::readEmojiKitchenBrowseEnabled);
    }

    public static boolean isUnlimitedTranslateEnabled() {
        return RamblerDynamicConfig.FEATURE_UNLIMITED_TRANSLATE
                && readBool(T_UNLIMITED_TRANSLATE, RamblerEnhancementsSettings::readUnlimitedTranslateEnabled);
    }

    public static boolean isSpellCheckerChipsEnabled() {
        return RamblerDynamicConfig.FEATURE_SPELL_CHECKER_CHIPS
                && readBool(T_SPELL_CHIPS, RamblerEnhancementsSettings::readSpellCheckerChipsEnabled);
    }

    public static boolean isGoogleSansFlexEnabled() {
        return readBool(T_GOOGLE_SANS, RamblerEnhancementsSettings::readGoogleSansFlexEnabled);
    }

    private static boolean isInRotationGraceWindow() {
        long changedAt = lastDisplayChangeElapsedMs;
        if (changedAt <= 0L) return false;
        long delta = SystemClock.elapsedRealtime() - changedAt;
        return delta >= 0L && delta <= ROTATION_GRACE_WINDOW_MS;
    }

    private static boolean readCachedHiddenFlag(String flagName, boolean defaultValue) {
        Boolean cached = CACHED_HIDDEN_FLAGS.get(flagName);
        if (cached != null) return cached;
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
        if (flagInstance == null || rawValue == null) return rawValue;
        try {
            String flagName = readFlagName(flagInstance);
            return flagName == null ? rawValue : applyFlagByName(flagInstance, flagName, rawValue);
        } catch (Throwable throwable) {
            logWarningSafely("Flag override failed", throwable);
            return rawValue;
        }
    }

    static Object applyFlagByName(Object flagInstance, String flagName, Object rawValue) {
        if (flagName == null || rawValue == null) return rawValue;
        return switch (flagName) {
            case ENABLE_AGENTIC_DICTATION_FLAG, CONFIG_AGENTIC_DICTATION_FLAG,
                    ENABLE_RAMBLER_AL_TOOLBAR_FLAG, ENABLE_RAMBLER_TOOLBAR_AT_CURSOR_FLAG ->
                    hasCoreRamblerFeature() ? enableBoolean(rawValue) : rawValue;

            case ENABLE_JETSON_IN_TOOLBAR_FLAG -> {
                if (!hasCoreRamblerFeature() && !RamblerDynamicConfig.FEATURE_HIDDEN_FLAGS) yield rawValue;
                rememberLiveFlag(flagInstance, flagName);
                yield rawValue instanceof Boolean ? Boolean.valueOf(readCachedHiddenFlag(flagName, true)) : rawValue;
            }

            case AD_ACTIVATION_TYPE_FLAG ->
                    rawValue instanceof Long && hasCoreRamblerFeature() ? Long.valueOf(2L) : rawValue;

            case CONFIG_GLOBAL_DIRECT_TO_DICTATION_FLAG, SHOW_DIRECT_TO_DICTATION_ACCESS_POINT_FLAG,
                    ENABLE_VOICE_WIDGET_FLAG, ENABLE_ACTION_KEY_ON_VOICE_TOOLBAR_FLAG,
                    GRADIENT_ANIMATION_ON_COLLAPSE_BUTTON_FLAG -> {
                if (!hasVoiceOrbFeature()) yield rawValue;
                rememberLiveFlag(flagInstance, flagName);
                yield rawValue instanceof Boolean ? Boolean.valueOf(isNativeVoiceToolbarEnabled()) : rawValue;
            }

            case AUTO_COLLAPSE_KEYBOARD_ON_MIC_FLAG -> {
                if (!hasVoiceOrbFeature()) yield rawValue;
                rememberLiveFlag(flagInstance, flagName);
                yield rawValue instanceof Boolean ? Boolean.valueOf(isAutoCollapseOnMicEnabled()) : rawValue;
            }

            case ENABLE_GLOBAL_DIRECT_TO_VOICE_TOOLBAR_FLAG -> {
                if (!hasVoiceOrbFeature()) yield rawValue;
                rememberLiveFlag(flagInstance, flagName);
                yield rawValue instanceof Boolean ? Boolean.valueOf(isDirectToVoiceToolbarEnabled()) : rawValue;
            }

            case RAMBLER_OVERFLOW_MENU_FLAG, QUICK_PASTE_DIRECT_CHIP_FLAG -> {
                if (!RamblerDynamicConfig.FEATURE_RAMBLER_EXTRAS && !RamblerDynamicConfig.FEATURE_HIDDEN_FLAGS) yield rawValue;
                rememberLiveFlag(flagInstance, flagName);
                yield rawValue instanceof Boolean ? Boolean.valueOf(readCachedHiddenFlag(flagName, true)) : rawValue;
            }

            case RAMBLER_PRESERVE_REWRITTEN_FLAG -> {
                if (!hasPreserveUndoFeature()) yield rawValue;
                rememberLiveFlag(flagInstance, flagName);
                yield rawValue instanceof Boolean ? Boolean.valueOf(isPreserveTranscriptOnUndoEnabled()) : rawValue;
            }

            case EMAIL_PROVIDER_COMPLETION_FLAG -> {
                if (!RamblerDynamicConfig.FEATURE_HIDDEN_FLAGS) yield rawValue;
                rememberLiveFlag(flagInstance, flagName);
                yield rawValue instanceof Boolean ? Boolean.valueOf(readCachedHiddenFlag(flagName, false)) : rawValue;
            }

            case CUSTOM_INSTRUCTION_FLAG ->
                    (RamblerDynamicConfig.FEATURE_CUSTOM_INSTRUCTIONS || RamblerDynamicConfig.FEATURE_BANGLA_PHONETIC)
                            ? enableBoolean(rawValue) : rawValue;

            case EXPERIMENTAL_INSTRUCTIONS_PER_LOCALE_FLAG -> {
                if (!RamblerDynamicConfig.FEATURE_CUSTOM_INSTRUCTIONS) yield rawValue;
                rememberLiveFlag(flagInstance, flagName);
                if (rawValue instanceof String) {
                    String wire = getPerLocaleInstructionsWireValue();
                    yield wire.isEmpty() ? rawValue : wire;
                }
                yield rawValue;
            }

            case SHOW_DICTIONARY_SETTINGS_FLAG, SHOW_CLEAR_ALL_FLAG, FEATURE_CACHE_FLAG ->
                    hasBiasingFeature() ? enableBoolean(rawValue) : rawValue;

            case CORRECTION_LIST_SETTING_FLAG, CORRECTION_LIST_IMPORT_EXPORT_FLAG ->
                    RamblerDynamicConfig.FEATURE_PERSONAL_DICTIONARY ? enableBoolean(rawValue) : rawValue;

            case USER_FEATURE_CACHE_FEATURES_FLAG ->
                    hasBiasingFeature() && rawValue instanceof byte[] b ? withMuseStatsFeature(b) : rawValue;

            case INPUT_ACTIONS_PROCESSOR_PARAMS_FLAG ->
                    hasBiasingFeature() && rawValue instanceof byte[] b ? withMuseStatsWordLimit(b) : rawValue;

            case SEND_WORDS_FLAG -> {
                if (!hasBiasingFeature()) yield rawValue;
                rememberLiveFlag(flagInstance, flagName);
                if (rawValue instanceof Boolean) {
                    Boolean adopted = maybeAdoptNativeBiasingOverride(flagInstance);
                    yield adopted != null ? adopted : Boolean.valueOf(isUseDictionaryWordsEnabled());
                }
                yield rawValue;
            }

            case EXPERIMENTAL_BIASING_INSTRUCTIONS_FLAG, EXPERIMENTAL_INSTRUCTIONS_AS_USER_PREFS_FLAG -> {
                if (!hasBiasingFeature()) yield rawValue;
                rememberLiveFlag(flagInstance, flagName);
                yield rawValue instanceof Boolean ? Boolean.valueOf(isStrictBiasingGuardEnabled()) : rawValue;
            }

            case DUAL_STREAM_BIASING_ARBITRATION_FLAG, WINDOW_PHONETIC_ARBITRATION_FLAG -> {
                if (!hasBiasingFeature()) yield rawValue;
                rememberLiveFlag(flagInstance, flagName);
                yield rawValue instanceof Boolean ? Boolean.valueOf(isDualStreamArbitrationEnabled()) : rawValue;
            }

            case AGENTIC_DICTATION_DEACTIVATION_DELAY_MS_FLAG ->
                    rawValue instanceof Long l && isInRotationGraceWindow() && l < ROTATION_GRACE_DELAY_MS
                            ? Long.valueOf(ROTATION_GRACE_DELAY_MS) : rawValue;

            case FREQUENT_EMOJI_RECENT_TAB_FLAG -> {
                rememberLiveFlag(flagInstance, flagName);
                yield rawValue instanceof Boolean ? Boolean.valueOf(isFrequentEmojisEnabled()) : rawValue;
            }

            case EMOJI_KITCHEN_BROWSE_LANGUAGES_FLAG, EMOJI_KITCHEN_BROWSE_SEARCH_LANGUAGES_FLAG -> {
                rememberLiveFlag(flagInstance, flagName);
                yield rawValue instanceof String && isEmojiKitchenBrowseEnabled() ? "*" : rawValue;
            }

            case EMOJI_KITCHEN_BROWSE_ENTRY_V2_FLAG, EMOJI_KITCHEN_BROWSE_TRANSITION_FLAG,
                    ENABLE_EMOJI_KITCHEN_BROWSE_FLAG -> {
                rememberLiveFlag(flagInstance, flagName);
                yield rawValue instanceof Boolean && isEmojiKitchenBrowseEnabled() ? Boolean.TRUE : rawValue;
            }

            case UNDO_PROACTIVE_POST_CORRECTION_FLAG, UNDO_PROACTIVE_AUTO_CORRECTION_COOPERATIVE_FLAG,
                    UNDO_ENABLE_CHUNK_FUSION_FLAG, NGA_ENABLE_UNDO_DELETE_FLAG -> {
                if (!hasUndoFeature()) yield rawValue;
                rememberLiveFlag(flagInstance, flagName);
                yield rawValue instanceof Boolean && isProactiveUndoEnabled() ? Boolean.TRUE : rawValue;
            }

            case UNDO_STOP_DEFERRED_RANGE_NOTIFICATION_FLAG, UNDO_STOP_PK_HANDLING_FLAG -> {
                if (!hasUndoFeature()) yield rawValue;
                rememberLiveFlag(flagInstance, flagName);
                yield rawValue instanceof Boolean && isProactiveUndoEnabled() ? Boolean.FALSE : rawValue;
            }

            case UNDO_PROMOTION_BANNER_THRESHOLD_FLAG -> {
                if (!hasUndoFeature()) yield rawValue;
                rememberLiveFlag(flagInstance, flagName);
                yield rawValue instanceof Long && isProactiveUndoEnabled() ? Long.valueOf(1L) : rawValue;
            }

            case UNDO_MAX_CHUNK_FLAG -> {
                if (!hasUndoFeature()) yield rawValue;
                rememberLiveFlag(flagInstance, flagName);
                yield rawValue instanceof Long && (isUnlimitedUndoEnabled() || isProactiveUndoEnabled())
                        ? Long.valueOf(1_000_000L) : rawValue;
            }

            case UNDO_TRUNCATE_SUFFIX_LEN_FLAG -> {
                if (!hasUndoFeature()) yield rawValue;
                rememberLiveFlag(flagInstance, flagName);
                yield rawValue instanceof Long && isProactiveUndoEnabled() ? Long.valueOf(64L) : rawValue;
            }

            case UNDO_SUPPRESS_APP_PATTERN_FLAG -> {
                if (!hasUndoFeature()) yield rawValue;
                rememberLiveFlag(flagInstance, flagName);
                yield rawValue instanceof String && isProactiveUndoEnabled() ? "" : rawValue;
            }

            case ENABLE_SPELLCHECKER_CHIPS_UI_FLAG, ENABLE_SPELLCHECKER_CHIPS_UI_V2_FLAG,
                    ENABLE_SPELLCHECKER_CHIPS_ADD_TO_DICT_FLAG -> {
                if (!RamblerDynamicConfig.FEATURE_SPELL_CHECKER_CHIPS) yield rawValue;
                rememberLiveFlag(flagInstance, flagName);
                yield rawValue instanceof Boolean ? Boolean.valueOf(isSpellCheckerChipsEnabled()) : rawValue;
            }

            case GOOGLE_SANS_FLEX_FLAG, PLATFORM_GOOGLE_SANS_FLEX_FLAG -> {
                rememberLiveFlag(flagInstance, flagName);
                yield rawValue instanceof Boolean && isGoogleSansFlexEnabled() ? Boolean.TRUE : rawValue;
            }

            case ENABLE_USE_BLUETOOTH_SETTING_FLAG -> {
                rememberLiveFlag(flagInstance, flagName);
                yield rawValue instanceof Boolean
                        && RamblerBluetoothAudioRuntime.isEarbudsFastMode(resolveContext())
                        ? Boolean.TRUE : rawValue;
            }

            case SURROUNDING_TEXT_LIMIT_FLAG -> {
                if (!RamblerDynamicConfig.FEATURE_CURSOR_EDITING) yield rawValue;
                rememberLiveFlag(flagInstance, flagName);
                yield rawValue instanceof Long && isAppendOnlyEnabled() ? Long.valueOf(0L) : rawValue;
            }

            case CURSOR_AWARENESS_FLAG -> {
                if (!RamblerDynamicConfig.FEATURE_CURSOR_EDITING) yield rawValue;
                rememberLiveFlag(flagInstance, flagName);
                yield isCursorEditingEnabled() ? enableBoolean(rawValue) : rawValue;
            }

            case SELECTED_TEXT_ONLY_FLAG -> {
                if (!RamblerDynamicConfig.FEATURE_CURSOR_EDITING) yield rawValue;
                rememberLiveFlag(flagInstance, flagName);
                yield (isCursorEditingEnabled() || isAppendOnlyEnabled()) ? enableBoolean(rawValue) : rawValue;
            }

            case RESELECT_AFTER_EDIT_FLAG -> {
                if (!RamblerDynamicConfig.FEATURE_CURSOR_EDITING) yield rawValue;
                rememberLiveFlag(flagInstance, flagName);
                yield rawValue instanceof Boolean
                        ? Boolean.valueOf(isReselectAfterEditEnabled()
                                && (isCursorEditingEnabled() || isAppendOnlyEnabled()))
                        : rawValue;
            }

            case POSITION_CURSOR_AFTER_LAST_DIFF_FLAG -> {
                if (!RamblerDynamicConfig.FEATURE_CURSOR_EDITING) yield rawValue;
                rememberLiveFlag(flagInstance, flagName);
                yield rawValue instanceof Boolean
                        ? Boolean.valueOf(isSmartCursorAfterEditEnabled()
                                && (isCursorEditingEnabled() || isAppendOnlyEnabled()))
                        : rawValue;
            }

            case APP_CONTEXT_FLAG -> {
                if (!RamblerDynamicConfig.FEATURE_APP_CONTEXT) yield rawValue;
                rememberLiveFlag(flagInstance, flagName);
                yield isAppContextEnabled() ? enableBoolean(rawValue) : rawValue;
            }

            case AUTO_PARALLEL_RETRY_FLAG, PCM_AUDIO_CACHING_FLAG, DEFER_ERROR_PROPAGATION_FLAG -> {
                if (!RamblerDynamicConfig.FEATURE_PRODUCTIVITY_TOOLS) yield rawValue;
                rememberLiveFlag(flagInstance, flagName);
                yield isAutoParallelRetryEnabled() ? enableBoolean(rawValue) : rawValue;
            }

            case MAX_SESSION_DURATION_FLAG -> {
                if (!RamblerDynamicConfig.FEATURE_PRODUCTIVITY_TOOLS) yield rawValue;
                rememberLiveFlag(flagInstance, flagName);
                if (rawValue instanceof Long) {
                    int maxSeconds = getMaxSessionDurationSeconds();
                    if (maxSeconds > 0) yield Long.valueOf(maxSeconds);
                }
                yield rawValue;
            }

            case TIMEOUT_WARNING_FLAG -> {
                if (!RamblerDynamicConfig.FEATURE_PRODUCTIVITY_TOOLS) yield rawValue;
                rememberLiveFlag(flagInstance, flagName);
                if (rawValue instanceof Long) {
                    int maxSeconds = getMaxSessionDurationSeconds();
                    if (maxSeconds > 0 && maxSeconds < 30) yield Long.valueOf(Math.max(5L, maxSeconds / 4L));
                }
                yield rawValue;
            }

            default -> rawValue;
        };
    }

    private static void runWithThreadFlag(ThreadLocal<Boolean> flag, Runnable action) {
        if (action == null) return;
        Boolean previous = flag.get();
        flag.set(Boolean.TRUE);
        try {
            action.run();
        } finally {
            if (previous == null) flag.remove();
            else flag.set(previous);
        }
    }

    static void runWithoutPrefListenerRefresh(Runnable action) {
        runWithThreadFlag(SUPPRESS_PREF_LISTENER_REFRESH, action);
    }

    static void runWhileSyncingNativeOverride(Runnable action) {
        runWithThreadFlag(SYNCING_NATIVE_OVERRIDE, action);
    }

    static boolean syncSendWordsNativeOverride(Context context, boolean enabled) {
        if (context == null || T_USE_DICT.override != null) return false;
        final boolean[] synced = new boolean[1];
        runWhileSyncingNativeOverride(() ->
                synced[0] = RamblerHiddenFlagOverrideRuntime.applyOverride(SEND_WORDS_FLAG, enabled));
        return synced[0];
    }

    private static Boolean maybeAdoptNativeBiasingOverride(Object flagInstance) {
        if (flagInstance == null || T_USE_DICT.override != null
                || Boolean.TRUE.equals(SYNCING_NATIVE_OVERRIDE.get())) {
            return null;
        }
        Boolean nativeOverride = readNativeOverrideBoolean(flagInstance);
        if (nativeOverride == null) return null;
        Context ctx = resolveContext();
        String lastSynced = RamblerEnhancementsSettings.readLastNativeBiasingOverride(ctx);
        if (!nativeOverride.toString().equals(lastSynced)) {
            if (ctx != null) {
                RamblerEnhancementsSettings.syncUseDictionaryWordsFromNativeOverride(ctx, nativeOverride);
            }
            invalidateToggleCache();
            return nativeOverride;
        }
        return null;
    }

    static Boolean readNativeOverrideBoolean(Object flagInstance) {
        if (flagInstance == null) return null;
        try {
            FlagHandles h = resolveHandles(flagInstance.getClass());
            if (h == null || h.layersArrayField == null || h.overrideLayerIndex < 0) return null;
            if (!(h.layersArrayField.get(flagInstance) instanceof Object[] layers)) return null;
            int idx = h.overrideLayerIndex;
            if (idx >= layers.length) return null;
            if (h.ignoredLayersField != null
                    && h.ignoredLayersField.get(flagInstance) instanceof boolean[] ignored
                    && idx < ignored.length && ignored[idx]) {
                return null;
            }
            return layers[idx] instanceof Boolean b ? b : null;
        } catch (Throwable ignored) {
            return null;
        }
    }

    static byte[] withMuseStatsFeature(byte[] features) {
        if (features == null || features.length == 0) return features;
        for (int offset = 0; offset < features.length; ) {
            ProtoWireField entry = ProtoWireField.read(features, offset);
            if (entry == null || entry.number != 1 || entry.wireType != WIRE_LENGTH) return features;
            ProtoWireField feature = ProtoWireField.read(features, entry.valueStart);
            if (feature == null || feature.end > entry.end || feature.number == MUSE_STATS_FEATURE_FIELD) {
                return features;
            }
            offset = entry.end;
        }
        return concatBytes(features, protoLengthField(1, protoLengthField(MUSE_STATS_FEATURE_FIELD, new byte[0])));
    }

    static byte[] withMuseStatsWordLimit(byte[] params) {
        if (params == null) return null;
        boolean hasConfig = false;
        for (int offset = 0; offset < params.length; ) {
            ProtoWireField field = ProtoWireField.read(params, offset);
            if (field == null) return params;
            if (field.number == MUSE_STATS_CONFIG_FIELD) {
                if (field.wireType != WIRE_LENGTH) return params;
                hasConfig = true;
                Integer limit = readLastVarintField(params, field.valueStart, field.end, MUSE_STATS_WORD_LIMIT_FIELD);
                if (limit == null || limit > 0) return params;
            }
            offset = field.end;
        }
        ByteArrayOutputStream config = new ByteArrayOutputStream();
        if (!hasConfig) {
            writeProtoVarintField(config, MUSE_STATS_MIN_OCCURRENCE_FIELD, DEFAULT_MUSE_MIN_OCCURRENCE);
            writeProtoVarintField(config, MUSE_STATS_LEARNED_BUDGET_FIELD, DEFAULT_MUSE_LEARNED_BUDGET);
        }
        writeProtoVarintField(config, MUSE_STATS_WORD_LIMIT_FIELD, DEFAULT_MUSE_WORD_LIMIT);
        return concatBytes(params, protoLengthField(MUSE_STATS_CONFIG_FIELD, config.toByteArray()));
    }

    private static Integer readLastVarintField(byte[] bytes, int start, int end, int fieldNumber) {
        int value = 0;
        for (int offset = start; offset < end; ) {
            ProtoWireField field = ProtoWireField.read(bytes, offset);
            if (field == null || field.end > end) return null;
            if (field.number == fieldNumber) {
                if (field.wireType != WIRE_VARINT) return null;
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
        if (constants == null) return null;
        for (Object constant : constants) {
            if (constant instanceof Enum<?> e && targetName.equals(e.name())) return constant;
        }
        return null;
    }

    private static final class ProtoWireField {
        final int number, wireType, valueStart, end, varint;

        private ProtoWireField(int number, int wireType, int valueStart, int end, int varint) {
            this.number = number;
            this.wireType = wireType;
            this.valueStart = valueStart;
            this.end = end;
            this.varint = varint;
        }

        static ProtoWireField read(byte[] bytes, int offset) {
            long[] tag = readVarint(bytes, offset);
            if (tag == null || tag[0] > Integer.MAX_VALUE || (tag[0] >>> 3) == 0) return null;
            int number = (int) (tag[0] >>> 3), wireType = (int) (tag[0] & 7), pos = (int) tag[1];
            return switch (wireType) {
                case WIRE_VARINT -> {
                    long[] val = readVarint(bytes, pos);
                    yield val == null ? null : new ProtoWireField(number, wireType, pos, (int) val[1], (int) val[0]);
                }
                case WIRE_FIXED64 -> pos + 8 > bytes.length ? null : new ProtoWireField(number, wireType, pos, pos + 8, 0);
                case WIRE_FIXED32 -> pos + 4 > bytes.length ? null : new ProtoWireField(number, wireType, pos, pos + 4, 0);
                case WIRE_LENGTH -> {
                    long[] len = readVarint(bytes, pos);
                    if (len == null || len[0] > bytes.length) yield null;
                    int start = (int) len[1];
                    long end = start + len[0];
                    yield end > bytes.length ? null : new ProtoWireField(number, wireType, start, (int) end, 0);
                }
                default -> null;
            };
        }

        private static long[] readVarint(byte[] bytes, int offset) {
            long value = 0;
            for (int shift = 0; shift < 64 && offset < bytes.length; shift += 7) {
                int b = bytes[offset++] & 0xff;
                value |= (long) (b & 0x7f) << shift;
                if ((b & 0x80) == 0) return new long[]{value, offset};
            }
            return null;
        }
    }

    public static void refreshLiveFlags() {
        invalidateToggleCache();
        Context ctx = applicationContext;
        if (ctx != null) attachDefaultPrefsListenerIfNeeded(ctx);
        List<Object> flags;
        synchronized (FLAG_CACHE_LOCK) {
            if (LIVE_TOGGLE_FLAGS.isEmpty()) return;
            flags = new ArrayList<>(LIVE_TOGGLE_FLAGS.keySet());
        }
        for (Object flag : flags) {
            if (flag == null) continue;
            try {
                FlagHandles handles = resolveHandles(flag.getClass());
                if (handles == null || handles.recomputeMethod == null) continue;
                boolean changed;
                synchronized (flag) {
                    changed = Boolean.TRUE.equals(handles.recomputeMethod.invoke(flag));
                }
                if (changed && handles.notifyMethod != null) {
                    handles.notifyMethod.invoke(flag);
                }
            } catch (Throwable throwable) {
                logWarningSafely("Live flag refresh failed", throwable);
            }
        }
    }

    public static CharSequence adjustAppendSpacing(CharSequence before, CharSequence after, CharSequence text) {
        if (text == null || text.length() == 0) return text;
        boolean prepend = before != null && before.length() > 0
                && needsSpaceBetween(before.charAt(before.length() - 1), text.charAt(0));
        boolean append = after != null && after.length() > 0
                && needsSpaceBetween(text.charAt(text.length() - 1), after.charAt(0));
        if (!prepend && !append) return text;
        StringBuilder sb = new StringBuilder(text.length() + (prepend ? 1 : 0) + (append ? 1 : 0));
        if (prepend) sb.append(' ');
        sb.append(text);
        if (append) sb.append(' ');
        return sb.toString();
    }

    private static boolean needsSpaceBetween(char left, char right) {
        return !Character.isWhitespace(left) && OPENING_DELIMS.indexOf(left) < 0
                && !Character.isWhitespace(right) && CLOSING_PUNCT.indexOf(right) < 0
                && !(isCjk(left) && isCjk(right));
    }

    private static void rememberLiveFlag(Object flagInstance, String flagName) {
        if (flagInstance == null) return;
        synchronized (FLAG_CACHE_LOCK) {
            LIVE_TOGGLE_FLAGS.put(flagInstance, flagName);
        }
        if (!DEFAULT_PREFS_SLOT.attached.get() || !RAMBLER_PREFS_SLOT.attached.get()) {
            attachDefaultPrefsListenerIfNeeded(resolveContext());
        }
    }

    private static String readFlagName(Object flagInstance) throws Exception {
        FlagHandles handles = resolveHandles(flagInstance.getClass());
        if (handles == null || handles.nameField == null) return null;
        return handles.nameField.get(flagInstance) instanceof String text ? text : null;
    }

    private static FlagHandles resolveHandles(Class<?> flagClass) {
        if (flagClass == null) return null;
        String nameCfg = RamblerDynamicConfig.FLAG_NAME_FIELD;
        String recomputeCfg = RamblerDynamicConfig.FLAG_RECOMPUTE_METHOD;
        String notifyCfg = RamblerDynamicConfig.FLAG_NOTIFY_METHOD;
        FlagHandles existing = HANDLES_CACHE.get(flagClass);
        if (existing != null && existing.matchesConfig(nameCfg, recomputeCfg, notifyCfg)) return existing;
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
            if (!DEFAULT_PREFS_SLOT.attached.get() || !RAMBLER_PREFS_SLOT.attached.get()) {
                attachDefaultPrefsListenerIfNeeded(cached);
            }
            return cached;
        }
        Context resolved = reflectedApplicationContext("android.app.ActivityThread", "currentApplication");
        if (resolved == null) {
            resolved = reflectedApplicationContext("android.app.AppGlobals", "getInitialApplication");
        }
        if (resolved != null) {
            applicationContext = resolved;
            attachDefaultPrefsListenerIfNeeded(resolved);
        }
        return resolved;
    }

    private static Context reflectedApplicationContext(String className, String methodName) {
        try {
            Object value = Class.forName(className).getMethod(methodName).invoke(null);
            if (!(value instanceof Application appCtx)) return null;
            Context app = appCtx.getApplicationContext();
            return app != null ? app : appCtx;
        } catch (Throwable ignored) {
            return null;
        }
    }

    private static void logWarningSafely(String message, Throwable throwable) {
        try {
            Log.w(TAG, message, throwable);
        } catch (Throwable ignored) {
        }
    }

    private static final class FlagHandles {
        final Class<?> flagClass;
        final String nameFieldConfig, recomputeMethodConfig, notifyMethodConfig;
        final Field nameField, layersArrayField, ignoredLayersField;
        final Method recomputeMethod, notifyMethod;
        final int overrideLayerIndex;

        private FlagHandles(Class<?> flagClass, String nameFieldConfig, String recomputeMethodConfig,
                String notifyMethodConfig, Field nameField, Method recomputeMethod, Method notifyMethod,
                Field layersArrayField, Field ignoredLayersField, int overrideLayerIndex) {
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
            return (nameFieldConfig == nameCfg || Objects.equals(nameFieldConfig, nameCfg))
                    && (recomputeMethodConfig == recomputeCfg || Objects.equals(recomputeMethodConfig, recomputeCfg))
                    && (notifyMethodConfig == notifyCfg || Objects.equals(notifyMethodConfig, notifyCfg));
        }

        static FlagHandles forClass(Class<?> cls, String nameCfg, String recomputeCfg, String notifyCfg) {
            Field nameField = findNamedStringField(cls, nameCfg);
            Field layersArrayField = null, ignoredLayersField = null;
            int overrideLayerIndex = -1;
            for (Class<?> c = cls; c != null && c != Object.class; c = c.getSuperclass()) {
                for (Field f : c.getDeclaredFields()) {
                    Class<?> type = f.getType();
                    if (nameField == null && type == String.class) {
                        f.setAccessible(true);
                        nameField = f;
                    }
                    if (!Modifier.isStatic(f.getModifiers())) {
                        if (layersArrayField == null && type == Object[].class) {
                            f.setAccessible(true);
                            layersArrayField = f;
                        } else if (ignoredLayersField == null && type == boolean[].class) {
                            f.setAccessible(true);
                            ignoredLayersField = f;
                        }
                    } else if (overrideLayerIndex < 0 && type.isArray()
                            && type.getComponentType() != null && type.getComponentType().isEnum()) {
                        overrideLayerIndex = resolveOverrideSlotIndex(type.getComponentType());
                    }
                }
            }
            return new FlagHandles(cls, nameCfg, recomputeCfg, notifyCfg, nameField,
                    findNoArgMethod(cls, recomputeCfg, boolean.class),
                    findNoArgMethod(cls, notifyCfg, void.class),
                    layersArrayField, ignoredLayersField, overrideLayerIndex);
        }

        private static Field findNamedStringField(Class<?> cls, String nameCfg) {
            if (nameCfg == null || nameCfg.isEmpty()) return null;
            for (Class<?> c = cls; c != null && c != Object.class; c = c.getSuperclass()) {
                try {
                    Field f = c.getDeclaredField(nameCfg);
                    if (f.getType() == String.class) {
                        f.setAccessible(true);
                        return f;
                    }
                } catch (Throwable ignored) {
                }
            }
            return null;
        }

        private static int resolveOverrideSlotIndex(Class<?> enumClass) {
            Object override = findEnumConstantByName(enumClass, "OVERRIDE");
            if (override == null) return -1;
            for (Field field : enumClass.getDeclaredFields()) {
                if (!Modifier.isStatic(field.getModifiers()) && !field.isSynthetic() && field.getType() == int.class) {
                    try {
                        field.setAccessible(true);
                        int value = field.getInt(override);
                        if (value >= 0) return value;
                    } catch (Throwable ignored) {
                    }
                }
            }
            return ((Enum<?>) override).ordinal();
        }

        private static Method findNoArgMethod(Class<?> cls, String name, Class<?> expectedReturn) {
            if (name == null || name.isEmpty()) return null;
            for (Class<?> c = cls; c != null && c != Object.class; c = c.getSuperclass()) {
                try {
                    Method method = c.getDeclaredMethod(name);
                    if (method.getReturnType() != expectedReturn) return null;
                    method.setAccessible(true);
                    return method;
                } catch (Throwable ignored) {
                }
            }
            return null;
        }
    }
}
