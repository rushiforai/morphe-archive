package dev.abotmaker.ramblerenhancements;

import static dev.abotmaker.ramblerenhancements.RamblerEnhancementsSettings.*;

import android.app.Application;
import android.content.Context;
import android.content.SharedPreferences;
import android.hardware.display.DisplayManager;
import android.os.SystemClock;
import java.io.ByteArrayOutputStream;
import java.lang.reflect.*;
import java.util.*;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.*;

/** Conflict-free runtime flag controller invoked from Gboard's internal flag recompute hook ({@code oki.x()}). */
public final class RamblerFlagRuntime {
    public static final String ENABLE_AGENTIC_DICTATION_FLAG = "enable_agentic_dictation";
    public static final String CONFIG_AGENTIC_DICTATION_FLAG = "config_agentic_dictation";
    public static final String ENABLE_JETSON_IN_TOOLBAR_FLAG = "enable_jetson_in_toolbar";
    public static final String ENABLE_RAMBLER_AL_TOOLBAR_FLAG = "enable_rambler_al_toolbar";
    public static final String ENABLE_RAMBLER_TOOLBAR_AT_CURSOR_FLAG = "enable_rambler_toolbar_at_cursor_position";
    public static final String AD_ACTIVATION_TYPE_FLAG = "ad_activation_type";
    public static final String RAMBLER_OVERFLOW_MENU_FLAG = "enable_rambler_al_toolbar_overflow_menu";
    public static final String RAMBLER_PRESERVE_REWRITTEN_FLAG = "rambler_preserve_rewritten_text_on_revert";
    public static final String PRESERVE_REWRITTEN_TEXT_ON_REVERT_FLAG = RAMBLER_PRESERVE_REWRITTEN_FLAG;
    public static final String QUICK_PASTE_DIRECT_CHIP_FLAG = "enable_system_clipboard_direct_paste_for_quick_paste";
    public static final String EMAIL_PROVIDER_COMPLETION_FLAG = "enable_email_provider_completion";
    public static final String CUSTOM_INSTRUCTION_FLAG = "agentic_dictation_enable_custom_instruction";
    public static final String EXPERIMENTAL_INSTRUCTIONS_PER_LOCALE_FLAG = "experimental_instructions_per_locale";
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
    public static final String AGENTIC_DICTATION_DEACTIVATION_DELAY_MS_FLAG = "agentic_dictation_deactivation_delay_ms";
    public static final String FREQUENT_EMOJI_RECENT_TAB_FLAG = "enable_frequent_emoji_recent_Tab";
    public static final String EMOJI_KITCHEN_BROWSE_LANGUAGES_FLAG = "supported_languages_for_emoji_kitchen_browse";
    public static final String EMOJI_KITCHEN_BROWSE_SEARCH_LANGUAGES_FLAG = "supported_languages_for_emoji_kitchen_search_in_browse";
    public static final String EMOJI_KITCHEN_BROWSE_ENTRY_V2_FLAG = "enable_emoji_kitchen_browse_entry_point_v2";
    public static final String EMOJI_KITCHEN_BROWSE_TRANSITION_FLAG = "enable_transition_between_emoji_and_emoji_kitchen_browse";
    public static final String ENABLE_EMOJI_KITCHEN_BROWSE_FLAG = "enable_emoji_kitchen_browse";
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
    public static final String ENABLE_SPELLCHECKER_CHIPS_UI_FLAG = "enable_spellchecker_chips_ui";
    public static final String ENABLE_SPELLCHECKER_CHIPS_UI_V2_FLAG = "enable_spellchecker_chips_ui_v2";
    public static final String ENABLE_SPELLCHECKER_CHIPS_ADD_TO_DICT_FLAG = "enable_spellchecker_chips_ui_add_to_dictionary";
    public static final String GOOGLE_SANS_FLEX_FLAG = "google_sans_flex";
    public static final String PLATFORM_GOOGLE_SANS_FLEX_FLAG = "platform_google_sans_flex";
    public static final String ENABLE_USE_BLUETOOTH_SETTING_FLAG = "enable_use_bluetooth_setting";
    public static final String CURSOR_AWARENESS_FLAG = "jetson_enable_cursor_awareness";
    public static final String SELECTED_TEXT_ONLY_FLAG = "jetson_send_only_selected_text_if_present";
    public static final String RESELECT_AFTER_EDIT_FLAG = "jetson_reselect_after_edit";
    public static final String POSITION_CURSOR_AFTER_LAST_DIFF_FLAG = "jetson_position_cursor_after_last_diff";
    public static final String SURROUNDING_TEXT_LIMIT_FLAG = "jetson_surrounding_text_length_limit";
    public static final String APP_CONTEXT_FLAG = "agentic_dictation_enable_app_info_context";
    public static final String AUTO_PARALLEL_RETRY_FLAG = "agentic_dictation_enable_auto_parallel_retry";
    public static final String PCM_AUDIO_CACHING_FLAG = "enable_pcm_audio_caching_for_offline_fallback";
    public static final String DEFER_ERROR_PROPAGATION_FLAG = "jetson_defer_error_propagation_on_network_failure";
    public static final String MAX_SESSION_DURATION_FLAG = "jetson_max_session_duration_seconds";
    public static final String TIMEOUT_WARNING_FLAG = "jetson_timeout_warning_seconds";
    public static final String CONFIG_GLOBAL_DIRECT_TO_DICTATION_FLAG = "config_global_direct_to_dictation";
    public static final String SHOW_DIRECT_TO_DICTATION_ACCESS_POINT_FLAG = "show_direct_to_dictation_access_point";
    public static final String ENABLE_VOICE_WIDGET_FLAG = "enable_voice_widget";
    public static final String ENABLE_ACTION_KEY_ON_VOICE_TOOLBAR_FLAG = "enable_action_key_on_voice_toolbar";
    public static final String GRADIENT_ANIMATION_ON_COLLAPSE_BUTTON_FLAG = "gradient_animation_on_collapse_button";
    public static final String AUTO_COLLAPSE_KEYBOARD_ON_MIC_FLAG = "auto_collapse_keyboard_on_first_mic_tap";
    public static final String ENABLE_GLOBAL_DIRECT_TO_VOICE_TOOLBAR_FLAG = "enable_global_direct_to_voice_toolbar";
    public static final String S3_LANGID_LANGUAGES_LIST_FLAG = "s3_langid_languages_list";
    public static final String UNIFIED_IME_TIMEOUT_FLAG = "unified_ime_timeout";

    private static final long ROTATION_GRACE_WINDOW_MS = 2000L, ROTATION_GRACE_DELAY_MS = 2500L;
    private static final int WIRE_VARINT = 0, WIRE_FIXED64 = 1, WIRE_LENGTH = 2, WIRE_FIXED32 = 5, MAX_HANDLES_CACHE = 64;
    private static final int MUSE_FEATURE_F = 23, MUSE_CFG_F = 8, MUSE_MIN_OCC_F = 5, MUSE_BUDGET_F = 11, MUSE_WORD_LIMIT_F = 17;
    private static final String OPENING_DELIMS = "([{</\u201C\u2018\uFF08\u300C\u300E\u3010\u300A",
            CLOSING_PUNCT = ".,!?;:)]}>'\"%\u201D\u2019\u2026\u3002\uFF0C\uFF01\uFF1F\uFF1B\uFF1A\u3001\uFF09\u300D\u300F\u3011\u300B";

    private static final Object FLAG_CACHE_LOCK = new Object();
    private static final WeakHashMap<Object, String> LIVE_TOGGLE_FLAGS = new WeakHashMap<>();
    private static final ConcurrentHashMap<Class<?>, FlagHandles> HANDLES_CACHE = new ConcurrentHashMap<>();
    private static final ConcurrentHashMap<String, Boolean> CACHED_HIDDEN_FLAGS = new ConcurrentHashMap<>();
    private static final AtomicLong HANDLE_RESOLUTION_COUNT = new AtomicLong(0L), CACHE_GENERATION = new AtomicLong(0L);
    private static final AtomicBoolean CONTEXT_HYDRATED = new AtomicBoolean(false),
            GBOARD_LISTENER_ATTACHED = new AtomicBoolean(false), DISPLAY_LISTENER_ATTACHED = new AtomicBoolean(false);
    private static final PrefSlot DEFAULT_PREFS_SLOT = new PrefSlot(), RAMBLER_PREFS_SLOT = new PrefSlot(), GBOARD_BACKING_SLOT = new PrefSlot();
    private static final ThreadLocal<Boolean> ATTACHING_LISTENERS = new ThreadLocal<>(),
            SYNCING_NATIVE_OVERRIDE = new ThreadLocal<>(), SUPPRESS_PREF_LISTENER_REFRESH = new ThreadLocal<>();
    private static volatile long lastDisplayChangeElapsedMs = 0L;
    private static volatile DisplayManager.DisplayListener retainedDisplayListener;
    private static volatile Context applicationContext;
    private static volatile String activePackageName;

    private static final List<CachedToggle<?>> ALL_TOGGLES = new ArrayList<>();
    private static final CachedToggle<Boolean> T_USE_DICT = new CachedToggle<>(), T_APPEND_ONLY = new CachedToggle<>(),
            T_CURSOR_EDIT = new CachedToggle<>(), T_RESELECT = new CachedToggle<>(), T_SMART_CURSOR = new CachedToggle<>(),
            T_PRESERVE_UNDO = new CachedToggle<>(), T_APP_CONTEXT = new CachedToggle<>(), T_AUTO_RETRY = new CachedToggle<>(),
            T_VOICE_TOOLBAR = new CachedToggle<>(), T_AUTO_COLLAPSE = new CachedToggle<>(), T_DIRECT_TOOLBAR = new CachedToggle<>(),
            T_STRICT_BIASING = new CachedToggle<>(), T_DUAL_STREAM = new CachedToggle<>(), T_UNLIMITED_UNDO = new CachedToggle<>(),
            T_PROACTIVE_UNDO = new CachedToggle<>(), T_FREQUENT_EMOJIS = new CachedToggle<>(), T_EMOJI_KITCHEN = new CachedToggle<>(),
            T_UNLIMITED_TRANSLATE = new CachedToggle<>(), T_SPELL_CHIPS = new CachedToggle<>(), T_GOOGLE_SANS = new CachedToggle<>();
    private static final CachedToggle<Integer> T_MAX_SESSION = new CachedToggle<>();
    private static final CachedToggle<String> T_PER_LOCALE = new CachedToggle<>();

    private interface ContextReader<T> { T read(Context ctx); }

    private static final class CachedToggle<T> {
        volatile T cached, override;
        CachedToggle() { ALL_TOGGLES.add(this); }
        T read(ContextReader<T> reader) {
            T ov = override;
            if (ov != null) return ov;
            T hit = cached;
            if (hit != null) return hit;
            long gen = CACHE_GENERATION.get();
            Context ctx = resolveContext();
            T val = reader.read(ctx);
            if (canUseToggleCache(ctx) && CACHE_GENERATION.get() == gen) cached = val;
            return val;
        }
    }

    private static final class PrefSlot {
        final AtomicBoolean attached = new AtomicBoolean(false);
        volatile SharedPreferences prefs;
        volatile SharedPreferences.OnSharedPreferenceChangeListener listener;

        void attach(SharedPreferences target, boolean checkLiveKey) {
            try {
                if (target == null || target == prefs) return;
                synchronized (FLAG_CACHE_LOCK) {
                    if (target == prefs) return;
                    if (prefs != null && listener != null) try { prefs.unregisterOnSharedPreferenceChangeListener(listener); } catch (Throwable ignored) {}
                    listener = (p, k) -> {
                        invalidateToggleCache();
                        if (checkLiveKey && isLiveToggleKey(k) && !Boolean.TRUE.equals(SUPPRESS_PREF_LISTENER_REFRESH.get())) refreshLiveFlags();
                    };
                    prefs = target;
                    target.registerOnSharedPreferenceChangeListener(listener);
                    attached.set(true);
                    invalidateToggleCache();
                }
            } catch (Throwable ignored) {}
        }

        void clearLocked() {
            if (prefs != null && listener != null) try { prefs.unregisterOnSharedPreferenceChangeListener(listener); } catch (Throwable ignored) {}
            prefs = null; listener = null;
        }
    }

    private RamblerFlagRuntime() {}

    public static void seedApplicationContext(Context context) {
        if (context == null) return;
        Context resolved = context;
        try { Context app = context.getApplicationContext(); if (app != null) resolved = app; } catch (Throwable ignored) {}
        Context prev = applicationContext;
        applicationContext = resolved;
        if (prev != resolved) invalidateToggleCache();
        attachDefaultPrefsListenerIfNeeded(resolved);
    }

    public static void seedAndRefreshIfNeeded(Context context) {
        if (context == null) return;
        boolean had = GBOARD_LISTENER_ATTACHED.get();
        seedApplicationContext(context);
        if (CONTEXT_HYDRATED.compareAndSet(false, true) || (!had && GBOARD_LISTENER_ATTACHED.get())) {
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
                    if (registerGboardToggleListener(context, () -> {
                        invalidateToggleCache();
                        if (!Boolean.TRUE.equals(SUPPRESS_PREF_LISTENER_REFRESH.get())) refreshLiveFlags();
                    })) GBOARD_LISTENER_ATTACHED.set(true);
                } catch (Throwable ignored) {}
            }
            if (!DISPLAY_LISTENER_ATTACHED.get()) {
                try {
                    DisplayManager dm = (DisplayManager) context.getSystemService(Context.DISPLAY_SERVICE);
                    if (dm != null && DISPLAY_LISTENER_ATTACHED.compareAndSet(false, true)) {
                        DisplayManager.DisplayListener dl = new DisplayManager.DisplayListener() {
                            @Override public void onDisplayAdded(int id) {}
                            @Override public void onDisplayRemoved(int id) {}
                            @Override public void onDisplayChanged(int id) { lastDisplayChangeElapsedMs = SystemClock.elapsedRealtime(); }
                        };
                        retainedDisplayListener = dl;
                        dm.registerDisplayListener(dl, null);
                    }
                } catch (Throwable ignored) {}
            }
            DEFAULT_PREFS_SLOT.attach(defaultPreferencesOrNull(context), true);
            RAMBLER_PREFS_SLOT.attach(preferencesOrNull(context), false);
            try {
                SharedPreferences backing = gboardBackingPreferencesOrNull(context);
                if (backing != null && backing != DEFAULT_PREFS_SLOT.prefs && backing != RAMBLER_PREFS_SLOT.prefs) {
                    GBOARD_BACKING_SLOT.attach(backing, false);
                }
            } catch (Throwable ignored) {}
        } finally {
            ATTACHING_LISTENERS.remove();
        }
    }

    static void invalidateToggleCache() {
        CACHE_GENERATION.incrementAndGet();
        for (CachedToggle<?> t : ALL_TOGGLES) t.cached = null;
        CACHED_HIDDEN_FLAGS.clear();
    }

    private static boolean canUseToggleCache(Context ctx) {
        return ctx != null && DEFAULT_PREFS_SLOT.attached.get() && RAMBLER_PREFS_SLOT.attached.get();
    }

    static int cachedHandleCountForTesting() { return HANDLES_CACHE.size(); }
    static long handleResolutionCountForTesting() { return HANDLE_RESOLUTION_COUNT.get(); }
    static void setUseDictionaryWordsOverrideForTesting(Boolean v) { T_USE_DICT.override = v; }
    static void setAppendOnlyOverrideForTesting(Boolean v) { T_APPEND_ONLY.override = v; }
    static void setCursorEditingOverrideForTesting(Boolean v) { T_CURSOR_EDIT.override = v; }
    static void setReselectAfterEditOverrideForTesting(Boolean v) { T_RESELECT.override = v; }
    static void setSmartCursorAfterEditOverrideForTesting(Boolean v) { T_SMART_CURSOR.override = v; }
    static void setPreserveTranscriptOnUndoOverrideForTesting(Boolean v) { T_PRESERVE_UNDO.override = v; }
    static void setAppContextOverrideForTesting(Boolean v) { T_APP_CONTEXT.override = v; }
    static void setAutoParallelRetryOverrideForTesting(Boolean v) { T_AUTO_RETRY.override = v; }
    static void setMaxSessionSecondsOverrideForTesting(Integer v) { T_MAX_SESSION.override = v; }
    static void setNativeVoiceToolbarOverrideForTesting(Boolean v) { T_VOICE_TOOLBAR.override = v; }
    static void setAutoCollapseOnMicOverrideForTesting(Boolean v) { T_AUTO_COLLAPSE.override = v; }
    static void setDirectToVoiceToolbarOverrideForTesting(Boolean v) { T_DIRECT_TOOLBAR.override = v; }
    static void setStrictBiasingGuardOverrideForTesting(Boolean v) { T_STRICT_BIASING.override = v; }
    static void setDualStreamArbitrationOverrideForTesting(Boolean v) { T_DUAL_STREAM.override = v; }
    static void setPerLocaleInstructionsOverrideForTesting(String v) { T_PER_LOCALE.override = v; }
    static void setUnlimitedUndoOverrideForTesting(Boolean v) { T_UNLIMITED_UNDO.override = v; }
    static void setProactiveUndoOverrideForTesting(Boolean v) { T_PROACTIVE_UNDO.override = v; }
    static void setFrequentEmojisOverrideForTesting(Boolean v) { T_FREQUENT_EMOJIS.override = v; }
    static void setEmojiKitchenBrowseOverrideForTesting(Boolean v) { T_EMOJI_KITCHEN.override = v; }
    static void setUnlimitedTranslateOverrideForTesting(Boolean v) { T_UNLIMITED_TRANSLATE.override = v; }
    static void setSpellCheckerChipsOverrideForTesting(Boolean v) { T_SPELL_CHIPS.override = v; }
    static void setGoogleSansFlexOverrideForTesting(Boolean v) { T_GOOGLE_SANS.override = v; }
    static void setLastDisplayChangeElapsedMsForTesting(long ms) { lastDisplayChangeElapsedMs = ms; }
    public static void resetForTesting() { clearForTesting(); }

    static void clearForTesting() {
        for (CachedToggle<?> t : ALL_TOGGLES) t.override = null;
        lastDisplayChangeElapsedMs = 0L;
        SYNCING_NATIVE_OVERRIDE.remove();
        SUPPRESS_PREF_LISTENER_REFRESH.remove();
        activePackageName = null; applicationContext = null;
        synchronized (FLAG_CACHE_LOCK) {
            DEFAULT_PREFS_SLOT.clearLocked(); RAMBLER_PREFS_SLOT.clearLocked(); GBOARD_BACKING_SLOT.clearLocked();
            LIVE_TOGGLE_FLAGS.clear();
        }
        HANDLES_CACHE.clear(); HANDLE_RESOLUTION_COUNT.set(0L);
        invalidateToggleCache();
        CONTEXT_HYDRATED.set(false); GBOARD_LISTENER_ATTACHED.set(false);
        DEFAULT_PREFS_SLOT.attached.set(false); RAMBLER_PREFS_SLOT.attached.set(false); GBOARD_BACKING_SLOT.attached.set(false);
        DISPLAY_LISTENER_ATTACHED.set(false); retainedDisplayListener = null;
        clearGboardBridgeForTesting();
        RamblerPrefCache.resetAllForTesting();
        RamblerReflect.clearCache();
    }

    public static String getActivePackageName() { return activePackageName; }

    public static void onActivePackageChanged(Context context, String packageName) {
        if (context != null) seedApplicationContext(context);
        String norm = trimOrEmpty(packageName), prev = activePackageName == null ? "" : activePackageName;
        activePackageName = norm.isEmpty() ? null : norm;
        if (!norm.equals(prev)) { invalidateToggleCache(); refreshLiveFlags(); }
    }

    private static boolean readBool(CachedToggle<Boolean> t, ContextReader<Boolean> r) { return Boolean.TRUE.equals(t.read(r)); }

    private static boolean readWithAppOverride(Context ctx, boolean appendOnly) {
        String pkg = activePackageName;
        if (ctx != null && !isBlank(pkg)) {
            RamblerCustomInstructionRules.BehaviorOverrides ov = RamblerCustomInstructionRules.resolveBehaviorOverrides(ctx, pkg);
            int mode = appendOnly ? ov.appendOnly : ov.appContext;
            if (mode != RamblerCustomInstructionRules.OVERRIDE_INHERIT) return mode == RamblerCustomInstructionRules.OVERRIDE_ON;
        }
        return appendOnly ? readAppendOnly(ctx) : readAppContextEnabled(ctx);
    }

    private static boolean hasCoreRamblerFeature() {
        return RamblerDynamicConfig.FEATURE_BANGLA_LITE_SCRIPT || RamblerDynamicConfig.FEATURE_BANGLA_PHONETIC
                || RamblerDynamicConfig.FEATURE_CUSTOM_INSTRUCTIONS || RamblerDynamicConfig.FEATURE_PRODUCTIVITY_TOOLS
                || RamblerDynamicConfig.FEATURE_RAMBLER_EXTRAS || RamblerDynamicConfig.FEATURE_VOICE_ORB;
    }
    private static boolean hasVoiceOrbFeature() { return RamblerDynamicConfig.FEATURE_VOICE_ORB || RamblerDynamicConfig.FEATURE_PRODUCTIVITY_TOOLS || RamblerDynamicConfig.FEATURE_HIDDEN_FLAGS; }
    private static boolean hasBiasingFeature() { return RamblerDynamicConfig.FEATURE_PERSONAL_DICTIONARY || RamblerDynamicConfig.FEATURE_CONTACT_NAMES; }
    private static boolean hasUndoFeature() { return RamblerDynamicConfig.FEATURE_UNLIMITED_UNDO || RamblerDynamicConfig.FEATURE_ROW_SWIPE_UNDO; }
    private static boolean hasPreserveUndoFeature() {
        return RamblerDynamicConfig.FEATURE_PRODUCTIVITY_TOOLS || RamblerDynamicConfig.FEATURE_CURSOR_EDITING
                || RamblerDynamicConfig.FEATURE_RAMBLER_EXTRAS || RamblerDynamicConfig.FEATURE_HIDDEN_FLAGS;
    }

    public static boolean isUseDictionaryWordsEnabled() { return hasBiasingFeature() && readBool(T_USE_DICT, RamblerEnhancementsSettings::readUseDictionaryWords); }
    public static boolean isAppendOnlyEnabled() { return RamblerDynamicConfig.FEATURE_CURSOR_EDITING && readBool(T_APPEND_ONLY, c -> readWithAppOverride(c, true)); }
    public static boolean isCursorEditingEnabled() { return RamblerDynamicConfig.FEATURE_CURSOR_EDITING && readBool(T_CURSOR_EDIT, RamblerEnhancementsSettings::readCursorEditingEnabled); }
    public static boolean isReselectAfterEditEnabled() { return RamblerDynamicConfig.FEATURE_CURSOR_EDITING && readBool(T_RESELECT, RamblerEnhancementsSettings::readReselectAfterEditEnabled); }
    public static boolean isSmartCursorAfterEditEnabled() { return RamblerDynamicConfig.FEATURE_CURSOR_EDITING && readBool(T_SMART_CURSOR, RamblerEnhancementsSettings::readSmartCursorAfterEditEnabled); }
    public static boolean isPreserveTranscriptOnUndoEnabled() { return hasPreserveUndoFeature() && readBool(T_PRESERVE_UNDO, RamblerEnhancementsSettings::readPreserveTranscriptOnUndoEnabled); }
    public static boolean isAppContextEnabled() { return RamblerDynamicConfig.FEATURE_APP_CONTEXT && readBool(T_APP_CONTEXT, c -> readWithAppOverride(c, false)); }
    public static boolean isAutoParallelRetryEnabled() { return RamblerDynamicConfig.FEATURE_PRODUCTIVITY_TOOLS && readBool(T_AUTO_RETRY, RamblerEnhancementsSettings::readAutoParallelRetryEnabled); }
    public static int getMaxSessionDurationSeconds() {
        if (!RamblerDynamicConfig.FEATURE_PRODUCTIVITY_TOOLS) return 0;
        if (T_MAX_SESSION.override != null) return normalizeMaxSessionSeconds(T_MAX_SESSION.override);
        Integer v = T_MAX_SESSION.read(RamblerEnhancementsSettings::readMaxSessionSeconds);
        return v != null ? v : 0;
    }
    public static boolean isNativeVoiceToolbarEnabled() { return readBool(T_VOICE_TOOLBAR, RamblerEnhancementsSettings::readNativeVoiceToolbarEnabled); }
    public static boolean isAutoCollapseOnMicEnabled() { return isNativeVoiceToolbarEnabled() && readBool(T_AUTO_COLLAPSE, RamblerEnhancementsSettings::readAutoCollapseOnMic); }
    public static boolean isDirectToVoiceToolbarEnabled() { return isNativeVoiceToolbarEnabled() && readBool(T_DIRECT_TOOLBAR, RamblerEnhancementsSettings::readDirectToVoiceToolbar); }
    public static boolean isStrictBiasingGuardEnabled() { return hasBiasingFeature() && isUseDictionaryWordsEnabled() && readBool(T_STRICT_BIASING, RamblerEnhancementsSettings::readStrictBiasingGuardEnabled); }
    public static boolean isDualStreamArbitrationEnabled() { return hasBiasingFeature() && isUseDictionaryWordsEnabled() && readBool(T_DUAL_STREAM, RamblerEnhancementsSettings::readDualStreamArbitrationEnabled); }
    public static String getPerLocaleInstructionsWireValue() { return RamblerDynamicConfig.FEATURE_CUSTOM_INSTRUCTIONS ? T_PER_LOCALE.read(RamblerCustomInstructionRules::buildExperimentalInstructionsPerLocale) : ""; }
    public static boolean isUnlimitedUndoEnabled() { return RamblerDynamicConfig.FEATURE_UNLIMITED_UNDO && readBool(T_UNLIMITED_UNDO, RamblerEnhancementsSettings::readUnlimitedUndoEnabled); }
    public static boolean isProactiveUndoEnabled() { return hasUndoFeature() && readBool(T_PROACTIVE_UNDO, RamblerEnhancementsSettings::readProactiveUndoEnabled); }
    public static boolean isFrequentEmojisEnabled() { return readBool(T_FREQUENT_EMOJIS, RamblerEnhancementsSettings::readFrequentEmojisEnabled); }
    public static boolean isEmojiKitchenBrowseEnabled() { return readBool(T_EMOJI_KITCHEN, RamblerEnhancementsSettings::readEmojiKitchenBrowseEnabled); }
    public static boolean isUnlimitedTranslateEnabled() { return RamblerDynamicConfig.FEATURE_UNLIMITED_TRANSLATE && readBool(T_UNLIMITED_TRANSLATE, RamblerEnhancementsSettings::readUnlimitedTranslateEnabled); }
    public static boolean isSpellCheckerChipsEnabled() { return RamblerDynamicConfig.FEATURE_SPELL_CHECKER_CHIPS && readBool(T_SPELL_CHIPS, RamblerEnhancementsSettings::readSpellCheckerChipsEnabled); }
    public static boolean isGoogleSansFlexEnabled() { return readBool(T_GOOGLE_SANS, RamblerEnhancementsSettings::readGoogleSansFlexEnabled); }

    private static boolean readCachedHiddenFlag(String flagName, boolean def) {
        Boolean cached = CACHED_HIDDEN_FLAGS.get(flagName);
        if (cached != null) return cached;
        long gen = CACHE_GENERATION.get();
        Context ctx = resolveContext();
        boolean value = RamblerHiddenFlagOverrideRuntime.isEnabled(ctx, flagName, def);
        if (canUseToggleCache(ctx) && CACHE_GENERATION.get() == gen) CACHED_HIDDEN_FLAGS.put(flagName, Boolean.valueOf(value));
        return value;
    }

    /** Hook called inside Gboard's internal flag recompute method ({@code oki.x()}). */
    public static Object applyResolvedFlag(Object flagInstance, Object rawValue) {
        if (flagInstance == null || rawValue == null) return rawValue;
        try {
            FlagHandles h = resolveHandles(flagInstance.getClass());
            String flagName = (h != null && h.nameField != null && h.nameField.get(flagInstance) instanceof String s) ? s : null;
            return flagName == null ? rawValue : applyFlagByName(flagInstance, flagName, rawValue);
        } catch (Throwable err) {
            warn("Flag override failed", err);
            return rawValue;
        }
    }

    static Object applyFlagByName(Object inst, String name, Object raw) {
        if (name == null || raw == null) return raw;
        return switch (name) {
            case ENABLE_AGENTIC_DICTATION_FLAG, CONFIG_AGENTIC_DICTATION_FLAG,
                    ENABLE_RAMBLER_AL_TOOLBAR_FLAG, ENABLE_RAMBLER_TOOLBAR_AT_CURSOR_FLAG ->
                    hasCoreRamblerFeature() && raw instanceof Boolean ? Boolean.TRUE : raw;
            case ENABLE_JETSON_IN_TOOLBAR_FLAG -> liveBool(inst, name, raw, hasCoreRamblerFeature() || RamblerDynamicConfig.FEATURE_HIDDEN_FLAGS, readCachedHiddenFlag(name, true));
            case AD_ACTIVATION_TYPE_FLAG -> raw instanceof Long && hasCoreRamblerFeature() ? Long.valueOf(2L) : raw;
            case CONFIG_GLOBAL_DIRECT_TO_DICTATION_FLAG, SHOW_DIRECT_TO_DICTATION_ACCESS_POINT_FLAG,
                    ENABLE_VOICE_WIDGET_FLAG, ENABLE_ACTION_KEY_ON_VOICE_TOOLBAR_FLAG, GRADIENT_ANIMATION_ON_COLLAPSE_BUTTON_FLAG ->
                    liveBool(inst, name, raw, hasVoiceOrbFeature(), isNativeVoiceToolbarEnabled());
            case AUTO_COLLAPSE_KEYBOARD_ON_MIC_FLAG -> liveBool(inst, name, raw, hasVoiceOrbFeature(), isAutoCollapseOnMicEnabled());
            case ENABLE_GLOBAL_DIRECT_TO_VOICE_TOOLBAR_FLAG -> liveBool(inst, name, raw, hasVoiceOrbFeature(), isDirectToVoiceToolbarEnabled());
            case RAMBLER_OVERFLOW_MENU_FLAG, QUICK_PASTE_DIRECT_CHIP_FLAG ->
                    liveBool(inst, name, raw, RamblerDynamicConfig.FEATURE_RAMBLER_EXTRAS || RamblerDynamicConfig.FEATURE_HIDDEN_FLAGS, readCachedHiddenFlag(name, true));
            case RAMBLER_PRESERVE_REWRITTEN_FLAG -> liveBool(inst, name, raw, hasPreserveUndoFeature(), isPreserveTranscriptOnUndoEnabled());
            case EMAIL_PROVIDER_COMPLETION_FLAG -> liveBool(inst, name, raw, RamblerDynamicConfig.FEATURE_HIDDEN_FLAGS, readCachedHiddenFlag(name, false));
            case CUSTOM_INSTRUCTION_FLAG ->
                    (RamblerDynamicConfig.FEATURE_CUSTOM_INSTRUCTIONS || RamblerDynamicConfig.FEATURE_BANGLA_PHONETIC) && raw instanceof Boolean ? Boolean.TRUE : raw;
            case EXPERIMENTAL_INSTRUCTIONS_PER_LOCALE_FLAG -> {
                if (!RamblerDynamicConfig.FEATURE_CUSTOM_INSTRUCTIONS) yield raw;
                rememberLiveFlag(inst, name);
                String wire = raw instanceof String ? getPerLocaleInstructionsWireValue() : "";
                yield wire.isEmpty() ? raw : wire;
            }
            case SHOW_DICTIONARY_SETTINGS_FLAG, SHOW_CLEAR_ALL_FLAG, FEATURE_CACHE_FLAG -> hasBiasingFeature() && raw instanceof Boolean ? Boolean.TRUE : raw;
            case CORRECTION_LIST_SETTING_FLAG, CORRECTION_LIST_IMPORT_EXPORT_FLAG -> RamblerDynamicConfig.FEATURE_PERSONAL_DICTIONARY && raw instanceof Boolean ? Boolean.TRUE : raw;
            case USER_FEATURE_CACHE_FEATURES_FLAG -> hasBiasingFeature() && raw instanceof byte[] b ? withMuseStatsFeature(b) : raw;
            case INPUT_ACTIONS_PROCESSOR_PARAMS_FLAG -> hasBiasingFeature() && raw instanceof byte[] b ? withMuseStatsWordLimit(b) : raw;
            case SEND_WORDS_FLAG -> {
                if (!hasBiasingFeature()) yield raw;
                rememberLiveFlag(inst, name);
                Boolean adopted = raw instanceof Boolean ? maybeAdoptNativeBiasingOverride(inst) : null;
                yield raw instanceof Boolean ? (adopted != null ? adopted : Boolean.valueOf(isUseDictionaryWordsEnabled())) : raw;
            }
            case EXPERIMENTAL_BIASING_INSTRUCTIONS_FLAG, EXPERIMENTAL_INSTRUCTIONS_AS_USER_PREFS_FLAG -> liveBool(inst, name, raw, hasBiasingFeature(), isStrictBiasingGuardEnabled());
            case DUAL_STREAM_BIASING_ARBITRATION_FLAG, WINDOW_PHONETIC_ARBITRATION_FLAG -> liveBool(inst, name, raw, hasBiasingFeature(), isDualStreamArbitrationEnabled());
            case AGENTIC_DICTATION_DEACTIVATION_DELAY_MS_FLAG -> {
                long changedAt = lastDisplayChangeElapsedMs, delta = SystemClock.elapsedRealtime() - changedAt;
                yield raw instanceof Long l && changedAt > 0L && delta >= 0L && delta <= ROTATION_GRACE_WINDOW_MS && l < ROTATION_GRACE_DELAY_MS
                        ? Long.valueOf(ROTATION_GRACE_DELAY_MS) : raw;
            }
            case FREQUENT_EMOJI_RECENT_TAB_FLAG -> liveBool(inst, name, raw, true, isFrequentEmojisEnabled());
            case EMOJI_KITCHEN_BROWSE_LANGUAGES_FLAG, EMOJI_KITCHEN_BROWSE_SEARCH_LANGUAGES_FLAG -> {
                rememberLiveFlag(inst, name);
                yield raw instanceof String && isEmojiKitchenBrowseEnabled() ? "*" : raw;
            }
            case EMOJI_KITCHEN_BROWSE_ENTRY_V2_FLAG, EMOJI_KITCHEN_BROWSE_TRANSITION_FLAG, ENABLE_EMOJI_KITCHEN_BROWSE_FLAG ->
                    liveFixed(inst, name, raw, true, isEmojiKitchenBrowseEnabled(), Boolean.TRUE);
            case UNDO_PROACTIVE_POST_CORRECTION_FLAG, UNDO_PROACTIVE_AUTO_CORRECTION_COOPERATIVE_FLAG,
                    UNDO_ENABLE_CHUNK_FUSION_FLAG, NGA_ENABLE_UNDO_DELETE_FLAG -> liveFixed(inst, name, raw, hasUndoFeature(), isProactiveUndoEnabled(), Boolean.TRUE);
            case UNDO_STOP_DEFERRED_RANGE_NOTIFICATION_FLAG, UNDO_STOP_PK_HANDLING_FLAG -> liveFixed(inst, name, raw, hasUndoFeature(), isProactiveUndoEnabled(), Boolean.FALSE);
            case UNDO_PROMOTION_BANNER_THRESHOLD_FLAG -> liveLong(inst, name, raw, hasUndoFeature(), isProactiveUndoEnabled(), 1L);
            case UNDO_MAX_CHUNK_FLAG -> liveLong(inst, name, raw, hasUndoFeature(), isUnlimitedUndoEnabled() || isProactiveUndoEnabled(), 1_000_000L);
            case UNDO_TRUNCATE_SUFFIX_LEN_FLAG -> liveLong(inst, name, raw, hasUndoFeature(), isProactiveUndoEnabled(), 64L);
            case UNDO_SUPPRESS_APP_PATTERN_FLAG -> {
                if (!hasUndoFeature()) yield raw;
                rememberLiveFlag(inst, name);
                yield raw instanceof String && isProactiveUndoEnabled() ? "" : raw;
            }
            case ENABLE_SPELLCHECKER_CHIPS_UI_FLAG, ENABLE_SPELLCHECKER_CHIPS_UI_V2_FLAG, ENABLE_SPELLCHECKER_CHIPS_ADD_TO_DICT_FLAG ->
                    liveBool(inst, name, raw, RamblerDynamicConfig.FEATURE_SPELL_CHECKER_CHIPS, isSpellCheckerChipsEnabled());
            case GOOGLE_SANS_FLEX_FLAG, PLATFORM_GOOGLE_SANS_FLEX_FLAG -> liveFixed(inst, name, raw, true, isGoogleSansFlexEnabled(), Boolean.TRUE);
            case ENABLE_USE_BLUETOOTH_SETTING_FLAG -> liveFixed(inst, name, raw, true, RamblerBluetoothAudioRuntime.isEarbudsFastMode(resolveContext()), Boolean.TRUE);
            case SURROUNDING_TEXT_LIMIT_FLAG -> liveLong(inst, name, raw, RamblerDynamicConfig.FEATURE_CURSOR_EDITING, isAppendOnlyEnabled(), 0L);
            case CURSOR_AWARENESS_FLAG -> liveFixed(inst, name, raw, RamblerDynamicConfig.FEATURE_CURSOR_EDITING, isCursorEditingEnabled(), Boolean.TRUE);
            case SELECTED_TEXT_ONLY_FLAG -> liveFixed(inst, name, raw, RamblerDynamicConfig.FEATURE_CURSOR_EDITING, isCursorEditingEnabled() || isAppendOnlyEnabled(), Boolean.TRUE);
            case RESELECT_AFTER_EDIT_FLAG -> liveBool(inst, name, raw, RamblerDynamicConfig.FEATURE_CURSOR_EDITING, isReselectAfterEditEnabled() && (isCursorEditingEnabled() || isAppendOnlyEnabled()));
            case POSITION_CURSOR_AFTER_LAST_DIFF_FLAG -> liveBool(inst, name, raw, RamblerDynamicConfig.FEATURE_CURSOR_EDITING, isSmartCursorAfterEditEnabled() && (isCursorEditingEnabled() || isAppendOnlyEnabled()));
            case APP_CONTEXT_FLAG -> liveFixed(inst, name, raw, RamblerDynamicConfig.FEATURE_APP_CONTEXT, isAppContextEnabled(), Boolean.TRUE);
            case AUTO_PARALLEL_RETRY_FLAG, PCM_AUDIO_CACHING_FLAG, DEFER_ERROR_PROPAGATION_FLAG -> liveFixed(inst, name, raw, RamblerDynamicConfig.FEATURE_PRODUCTIVITY_TOOLS, isAutoParallelRetryEnabled(), Boolean.TRUE);
            case MAX_SESSION_DURATION_FLAG, TIMEOUT_WARNING_FLAG -> {
                if (!RamblerDynamicConfig.FEATURE_PRODUCTIVITY_TOOLS) yield raw;
                rememberLiveFlag(inst, name);
                int maxSec = raw instanceof Long ? getMaxSessionDurationSeconds() : 0;
                if (MAX_SESSION_DURATION_FLAG.equals(name)) yield maxSec > 0 ? Long.valueOf(maxSec) : raw;
                yield (maxSec > 0 && maxSec < 30) ? Long.valueOf(Math.max(5L, maxSec / 4L)) : raw;
            }
            case S3_LANGID_LANGUAGES_LIST_FLAG -> {
                if (!(raw instanceof String s) || (!hasCoreRamblerFeature() && !RamblerDynamicConfig.FEATURE_BANGLA_PHONETIC)) yield raw;
                String padded = "," + s.toLowerCase(Locale.US) + ",";
                if (padded.contains(",bn,")) yield raw;
                yield s.isEmpty() ? "bn," : (s.endsWith(",") ? (s + "bn,") : (s + ",bn,"));
            }
            case UNIFIED_IME_TIMEOUT_FLAG -> {
                if (!(raw instanceof Long l) || !hasCoreRamblerFeature()) yield raw;
                yield (l > 0L && l < 12_000L) ? Long.valueOf(12_000L) : raw;
            }
            default -> raw;
        };
    }

    private static Object liveBool(Object inst, String name, Object raw, boolean gate, boolean val) {
        if (!gate) return raw;
        rememberLiveFlag(inst, name);
        return raw instanceof Boolean ? Boolean.valueOf(val) : raw;
    }
    private static Object liveFixed(Object inst, String name, Object raw, boolean gate, boolean cond, Boolean target) {
        if (!gate) return raw;
        rememberLiveFlag(inst, name);
        return raw instanceof Boolean && cond ? target : raw;
    }
    private static Object liveLong(Object inst, String name, Object raw, boolean gate, boolean cond, long target) {
        if (!gate) return raw;
        rememberLiveFlag(inst, name);
        return raw instanceof Long && cond ? Long.valueOf(target) : raw;
    }

    private static void runWithThreadFlag(ThreadLocal<Boolean> flag, Runnable action) {
        if (action == null) return;
        Boolean prev = flag.get();
        flag.set(Boolean.TRUE);
        try { action.run(); } finally { if (prev == null) flag.remove(); else flag.set(prev); }
    }

    static void runWithoutPrefListenerRefresh(Runnable action) { runWithThreadFlag(SUPPRESS_PREF_LISTENER_REFRESH, action); }
    static void runWhileSyncingNativeOverride(Runnable action) { runWithThreadFlag(SYNCING_NATIVE_OVERRIDE, action); }

    static boolean syncSendWordsNativeOverride(Context context, boolean enabled) {
        if (context == null || T_USE_DICT.override != null) return false;
        boolean[] synced = new boolean[1];
        runWhileSyncingNativeOverride(() -> synced[0] = RamblerHiddenFlagOverrideRuntime.applyOverride(SEND_WORDS_FLAG, enabled));
        return synced[0];
    }

    private static Boolean maybeAdoptNativeBiasingOverride(Object flagInstance) {
        if (flagInstance == null || T_USE_DICT.override != null || Boolean.TRUE.equals(SYNCING_NATIVE_OVERRIDE.get())) return null;
        Boolean nativeOv = readNativeOverrideBoolean(flagInstance);
        Context ctx = nativeOv == null ? null : resolveContext();
        if (nativeOv == null || nativeOv.toString().equals(readLastNativeBiasingOverride(ctx))) return null;
        if (ctx != null) syncUseDictionaryWordsFromNativeOverride(ctx, nativeOv);
        invalidateToggleCache();
        return nativeOv;
    }

    static Boolean readNativeOverrideBoolean(Object flagInstance) {
        if (flagInstance == null) return null;
        try {
            FlagHandles h = resolveHandles(flagInstance.getClass());
            if (h == null || h.layersArrayField == null || h.overrideLayerIndex < 0
                    || !(h.layersArrayField.get(flagInstance) instanceof Object[] layers) || h.overrideLayerIndex >= layers.length) return null;
            if (h.ignoredLayersField != null && h.ignoredLayersField.get(flagInstance) instanceof boolean[] ign
                    && h.overrideLayerIndex < ign.length && ign[h.overrideLayerIndex]) return null;
            return layers[h.overrideLayerIndex] instanceof Boolean b ? b : null;
        } catch (Throwable ignored) { return null; }
    }

    static byte[] withMuseStatsFeature(byte[] features) {
        if (features == null || features.length == 0) return features;
        for (int off = 0; off < features.length; ) {
            ProtoWireField entry = ProtoWireField.read(features, off);
            if (entry == null || entry.number != 1 || entry.wireType != WIRE_LENGTH) return features;
            ProtoWireField feat = ProtoWireField.read(features, entry.valueStart);
            if (feat == null || feat.end > entry.end || feat.number == MUSE_FEATURE_F) return features;
            off = entry.end;
        }
        return concatBytes(features, protoLenField(1, protoLenField(MUSE_FEATURE_F, new byte[0])));
    }

    static byte[] withMuseStatsWordLimit(byte[] params) {
        if (params == null) return null;
        boolean hasCfg = false;
        for (int off = 0; off < params.length; ) {
            ProtoWireField f = ProtoWireField.read(params, off);
            if (f == null) return params;
            if (f.number == MUSE_CFG_F) {
                if (f.wireType != WIRE_LENGTH) return params;
                hasCfg = true;
                int lim = 0;
                for (int i = f.valueStart; i < f.end; ) {
                    ProtoWireField sub = ProtoWireField.read(params, i);
                    if (sub == null || sub.end > f.end || (sub.number == MUSE_WORD_LIMIT_F && sub.wireType != WIRE_VARINT)) return params;
                    if (sub.number == MUSE_WORD_LIMIT_F) lim = sub.varint;
                    i = sub.end;
                }
                if (lim > 0) return params;
            }
            off = f.end;
        }
        ByteArrayOutputStream cfg = new ByteArrayOutputStream();
        if (!hasCfg) { writeVarintField(cfg, MUSE_MIN_OCC_F, 1); writeVarintField(cfg, MUSE_BUDGET_F, 100); }
        writeVarintField(cfg, MUSE_WORD_LIMIT_F, 500);
        return concatBytes(params, protoLenField(MUSE_CFG_F, cfg.toByteArray()));
    }

    private static byte[] protoLenField(int number, byte[] value) {
        ByteArrayOutputStream out = new ByteArrayOutputStream();
        writeVarint(out, (number << 3) | WIRE_LENGTH);
        writeVarint(out, value.length);
        out.write(value, 0, value.length);
        return out.toByteArray();
    }

    private static void writeVarintField(ByteArrayOutputStream out, int number, int val) {
        writeVarint(out, (number << 3) | WIRE_VARINT);
        writeVarint(out, val);
    }

    private static void writeVarint(ByteArrayOutputStream out, int value) {
        while ((value & ~0x7f) != 0) { out.write((value & 0x7f) | 0x80); value >>>= 7; }
        out.write(value);
    }

    private static byte[] concatBytes(byte[] a, byte[] b) {
        byte[] res = Arrays.copyOf(a, a.length + b.length);
        System.arraycopy(b, 0, res, a.length, b.length);
        return res;
    }

    private static final class ProtoWireField {
        final int number, wireType, valueStart, end, varint;
        private ProtoWireField(int n, int wt, int vs, int e, int v) { number = n; wireType = wt; valueStart = vs; end = e; varint = v; }

        static ProtoWireField read(byte[] bytes, int offset) {
            long[] tag = readVarint(bytes, offset);
            if (tag == null || tag[0] > Integer.MAX_VALUE || (tag[0] >>> 3) == 0) return null;
            int n = (int) (tag[0] >>> 3), wt = (int) (tag[0] & 7), pos = (int) tag[1];
            return switch (wt) {
                case WIRE_VARINT -> { long[] v = readVarint(bytes, pos); yield v == null ? null : new ProtoWireField(n, wt, pos, (int) v[1], (int) v[0]); }
                case WIRE_FIXED64, WIRE_FIXED32 -> { int end = pos + (wt == WIRE_FIXED64 ? 8 : 4); yield end > bytes.length ? null : new ProtoWireField(n, wt, pos, end, 0); }
                case WIRE_LENGTH -> {
                    long[] len = readVarint(bytes, pos);
                    if (len == null || len[0] > bytes.length) yield null;
                    int start = (int) len[1];
                    long end = start + len[0];
                    yield end > bytes.length ? null : new ProtoWireField(n, wt, start, (int) end, 0);
                }
                default -> null;
            };
        }

        private static long[] readVarint(byte[] bytes, int offset) {
            long v = 0;
            for (int shift = 0; shift < 64 && offset < bytes.length; shift += 7) {
                int b = bytes[offset++] & 0xff;
                v |= (long) (b & 0x7f) << shift;
                if ((b & 0x80) == 0) return new long[]{v, offset};
            }
            return null;
        }
    }

    public static void refreshLiveFlags() {
        invalidateToggleCache();
        Context ctx = applicationContext;
        if (ctx != null) attachDefaultPrefsListenerIfNeeded(ctx);
        List<Object> flags;
        synchronized (FLAG_CACHE_LOCK) { if (LIVE_TOGGLE_FLAGS.isEmpty()) return; flags = new ArrayList<>(LIVE_TOGGLE_FLAGS.keySet()); }
        for (Object flag : flags) {
            if (flag == null) continue;
            try {
                FlagHandles h = resolveHandles(flag.getClass());
                if (h == null || h.recomputeMethod == null) continue;
                boolean changed;
                synchronized (flag) { changed = Boolean.TRUE.equals(h.recomputeMethod.invoke(flag)); }
                if (changed && h.notifyMethod != null) h.notifyMethod.invoke(flag);
            } catch (Throwable err) { warn("Live flag refresh failed", err); }
        }
    }

    public static CharSequence adjustAppendSpacing(CharSequence before, CharSequence after, CharSequence text) {
        if (text == null || text.length() == 0) return text;
        boolean pre = before != null && before.length() > 0 && needsSpaceBetween(before.charAt(before.length() - 1), text.charAt(0));
        boolean post = after != null && after.length() > 0 && needsSpaceBetween(text.charAt(text.length() - 1), after.charAt(0));
        if (!pre && !post) return text;
        StringBuilder sb = new StringBuilder(text.length() + (pre ? 1 : 0) + (post ? 1 : 0));
        if (pre) sb.append(' ');
        sb.append(text);
        if (post) sb.append(' ');
        return sb.toString();
    }

    private static boolean needsSpaceBetween(char l, char r) {
        return !Character.isWhitespace(l) && OPENING_DELIMS.indexOf(l) < 0 && !Character.isWhitespace(r) && CLOSING_PUNCT.indexOf(r) < 0
                && !(isCjk(l) && isCjk(r));
    }

    private static void rememberLiveFlag(Object flagInstance, String flagName) {
        if (flagInstance == null) return;
        synchronized (FLAG_CACHE_LOCK) { LIVE_TOGGLE_FLAGS.put(flagInstance, flagName); }
        if (!DEFAULT_PREFS_SLOT.attached.get() || !RAMBLER_PREFS_SLOT.attached.get()) attachDefaultPrefsListenerIfNeeded(resolveContext());
    }

    private static FlagHandles resolveHandles(Class<?> flagClass) {
        if (flagClass == null) return null;
        String n = RamblerDynamicConfig.FLAG_NAME_FIELD, r = RamblerDynamicConfig.FLAG_RECOMPUTE_METHOD, nt = RamblerDynamicConfig.FLAG_NOTIFY_METHOD;
        FlagHandles existing = HANDLES_CACHE.get(flagClass);
        if (existing != null && Objects.equals(existing.nameCfg, n) && Objects.equals(existing.recomputeCfg, r) && Objects.equals(existing.notifyCfg, nt)) return existing;
        HANDLE_RESOLUTION_COUNT.incrementAndGet();
        FlagHandles created = new FlagHandles(flagClass, n, r, nt);
        if (HANDLES_CACHE.size() < MAX_HANDLES_CACHE || HANDLES_CACHE.containsKey(flagClass)) HANDLES_CACHE.put(flagClass, created);
        return created;
    }

    private static boolean isCjk(char ch) {
        Character.UnicodeBlock b = Character.UnicodeBlock.of(ch);
        return b == Character.UnicodeBlock.CJK_UNIFIED_IDEOGRAPHS || b == Character.UnicodeBlock.CJK_UNIFIED_IDEOGRAPHS_EXTENSION_A
                || b == Character.UnicodeBlock.CJK_COMPATIBILITY_IDEOGRAPHS || b == Character.UnicodeBlock.HIRAGANA
                || b == Character.UnicodeBlock.KATAKANA || b == Character.UnicodeBlock.CJK_SYMBOLS_AND_PUNCTUATION
                || b == Character.UnicodeBlock.HALFWIDTH_AND_FULLWIDTH_FORMS;
    }

    static Context resolveContext() {
        Context cached = applicationContext;
        if (cached != null) {
            if (!DEFAULT_PREFS_SLOT.attached.get() || !RAMBLER_PREFS_SLOT.attached.get()) attachDefaultPrefsListenerIfNeeded(cached);
            return cached;
        }
        Context resolved = reflectedApp("android.app.ActivityThread", "currentApplication");
        if (resolved == null) resolved = reflectedApp("android.app.AppGlobals", "getInitialApplication");
        if (resolved != null) { applicationContext = resolved; attachDefaultPrefsListenerIfNeeded(resolved); }
        return resolved;
    }

    private static Context reflectedApp(String clsName, String method) {
        Object val = RamblerReflect.invokeStatic(RamblerReflect.classOrNull(clsName, null), method, null);
        if (!(val instanceof Application appCtx)) return null;
        Context app = appCtx.getApplicationContext();
        return app != null ? app : appCtx;
    }

    private static final class FlagHandles {
        final String nameCfg, recomputeCfg, notifyCfg;
        final Field nameField, layersArrayField, ignoredLayersField;
        final Method recomputeMethod, notifyMethod;
        final int overrideLayerIndex;

        FlagHandles(Class<?> cls, String nameCfg, String recomputeCfg, String notifyCfg) {
            this.nameCfg = nameCfg; this.recomputeCfg = recomputeCfg; this.notifyCfg = notifyCfg;
            Field nf = RamblerReflect.findField(cls, nameCfg), layers = null, ignored = null;
            if (nf != null && nf.getType() != String.class) nf = null;
            int ovIdx = -1;
            for (Class<?> c = cls; c != null && c != Object.class; c = c.getSuperclass()) {
                for (Field f : c.getDeclaredFields()) {
                    Class<?> type = f.getType();
                    if (nf == null && type == String.class) { f.setAccessible(true); nf = f; }
                    if (!Modifier.isStatic(f.getModifiers())) {
                        if (layers == null && type == Object[].class) { f.setAccessible(true); layers = f; }
                        else if (ignored == null && type == boolean[].class) { f.setAccessible(true); ignored = f; }
                    } else if (ovIdx < 0 && type.isArray() && type.getComponentType() != null && type.getComponentType().isEnum()) {
                        ovIdx = resolveOverrideSlotIndex(type.getComponentType());
                    }
                }
            }
            nameField = nf; layersArrayField = layers; ignoredLayersField = ignored; overrideLayerIndex = ovIdx;
            Method rm = RamblerReflect.findMethod(cls, recomputeCfg), nm = RamblerReflect.findMethod(cls, notifyCfg);
            recomputeMethod = (rm != null && rm.getReturnType() == boolean.class) ? rm : null;
            notifyMethod = (nm != null && nm.getReturnType() == void.class) ? nm : null;
        }

        private static int resolveOverrideSlotIndex(Class<?> enumClass) {
            Object[] constants = enumClass.getEnumConstants();
            if (constants == null) return -1;
            for (Object c : constants) {
                if (c instanceof Enum<?> e && "OVERRIDE".equals(e.name())) {
                    for (Field f : enumClass.getDeclaredFields()) {
                        if (!Modifier.isStatic(f.getModifiers()) && !f.isSynthetic() && f.getType() == int.class) {
                            try { f.setAccessible(true); int v = f.getInt(c); if (v >= 0) return v; } catch (Throwable ignored) {}
                        }
                    }
                    return e.ordinal();
                }
            }
            return -1;
        }
    }
}
