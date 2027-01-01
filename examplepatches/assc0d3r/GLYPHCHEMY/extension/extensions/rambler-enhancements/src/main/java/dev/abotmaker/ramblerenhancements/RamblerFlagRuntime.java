package dev.abotmaker.ramblerenhancements;

import android.app.Application;
import android.content.Context;
import android.content.SharedPreferences;

import java.io.ByteArrayOutputStream;
import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.lang.reflect.Modifier;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Map;
import java.util.WeakHashMap;
import java.util.concurrent.atomic.AtomicBoolean;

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

    // Custom instructions
    public static final String CUSTOM_INSTRUCTION_FLAG =
            "agentic_dictation_enable_custom_instruction";
    public static final String EXPERIMENTAL_INSTRUCTIONS_PER_LOCALE_FLAG =
            "experimental_instructions_per_locale";

    // Personal dictionary (UserFeatureCache MUSE_STATS) & biasing accuracy
    public static final String SHOW_DICTIONARY_SETTINGS_FLAG = "show_rambler_dict_settings";
    public static final String SHOW_CLEAR_ALL_FLAG = "show_clear_all_corrected_words_settings";
    public static final String SEND_WORDS_FLAG = "enable_user_contact_biasing";
    public static final String EXPERIMENTAL_BIASING_INSTRUCTIONS_FLAG =
            "enable_experimental_instructions_for_biasing";
    public static final String EXPERIMENTAL_INSTRUCTIONS_AS_USER_PREFS_FLAG =
            "experimental_instructions_as_user_preferences";
    public static final String DUAL_STREAM_BIASING_ARBITRATION_FLAG =
            "enable_dual_stream_biasing_arbitration";
    public static final String WINDOW_PHONETIC_ARBITRATION_FLAG =
            "enable_window_phonetic_arbitration";
    public static final String FEATURE_CACHE_FLAG = "enable_user_feature_cache";
    public static final String USER_FEATURE_CACHE_FEATURES_FLAG =
            "enabled_user_feature_cache_features";
    public static final String INPUT_ACTIONS_PROCESSOR_PARAMS_FLAG =
            "input_actions_processor_params";

    // Protobuf wire constants for MUSE_STATS UserFeatureCache configuration (Gboard 18.8+ standalone)
    private static final int MUSE_STATS_FEATURE_FIELD = 23;
    private static final int MUSE_STATS_CONFIG_FIELD = 8;
    private static final int MUSE_STATS_MIN_OCCURRENCE_FIELD = 8;
    private static final int MUSE_STATS_LEARNED_BUDGET_FIELD = 16;
    private static final int MUSE_STATS_WORD_LIMIT_FIELD = 17;
    private static final int DEFAULT_MUSE_MIN_OCCURRENCE = 3;
    private static final int DEFAULT_MUSE_LEARNED_BUDGET = 20;
    private static final int DEFAULT_MUSE_WORD_LIMIT = 500;
    private static final int WIRE_VARINT = 0;
    private static final int WIRE_FIXED64 = 1;
    private static final int WIRE_LENGTH = 2;
    private static final int WIRE_FIXED32 = 5;

    // Cursor-aware & append-only editing
    public static final String CURSOR_AWARENESS_FLAG = "jetson_enable_cursor_awareness";
    public static final String SELECTED_TEXT_ONLY_FLAG =
            "jetson_send_only_selected_text_if_present";
    public static final String RESELECT_AFTER_EDIT_FLAG = "jetson_reselect_after_edit";
    public static final String POSITION_CURSOR_AFTER_LAST_DIFF_FLAG =
            "jetson_position_cursor_after_last_diff";
    public static final String SURROUNDING_TEXT_LIMIT_FLAG =
            "jetson_surrounding_text_length_limit";

    // Undo / transcript revert
    public static final String PRESERVE_REWRITTEN_TEXT_ON_REVERT_FLAG =
            "rambler_preserve_rewritten_text_on_revert";

    // Unlimited undo history & proactive undo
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

    // App context
    public static final String APP_CONTEXT_FLAG = "agentic_dictation_enable_app_info_context";

    // Reliability & session duration (v1.2.0 Productivity Tools)
    public static final String AUTO_PARALLEL_RETRY_FLAG =
            "agentic_dictation_enable_auto_parallel_retry";
    public static final String PCM_AUDIO_CACHING_FLAG =
            "enable_pcm_audio_caching_for_offline_fallback";
    public static final String DEFER_ERROR_PROPAGATION_FLAG =
            "jetson_defer_error_propagation_on_network_failure";
    /** Off, Gboard throws the recording away when the user stops before the server heard speech. */
    public static final String KEEP_EARLY_STOP_FLAG = "agentic_dictation_ignore_start_of_speech";
    public static final String MAX_SESSION_DURATION_FLAG =
            "jetson_max_session_duration_seconds";
    public static final String TIMEOUT_WARNING_FLAG = "jetson_timeout_warning_seconds";
    public static final String JETSON_IN_TOOLBAR_FLAG = "enable_jetson_in_toolbar";
    public static final String LITE_SKIP_CLEANUP_THRESHOLD_FLAG =
            "jetson_lite_skip_cleanup_byte_threshold";

    // Writing Tools V2 ("AI Write")
    public static final String WRITING_TOOLS_ENABLE_V2_FLAG = "enable_writing_tools_v2";
    public static final String WRITING_TOOLS_ENABLE_V2_ON_TOOLBAR_FLAG =
            "enable_writing_tools_v2_on_toolbar";
    public static final String WRITING_TOOLS_PROMPT_TEMPLATE_VERSION_FLAG =
            "writing_tools_v2_prompt_template_version";
    public static final String WRITING_TOOLS_FALLBACK_PROMPT_TEMPLATE_VERSION_FLAG =
            "writing_tools_v2_fallback_prompt_template_version";
    public static final String WRITING_TOOLS_PROMPT_TEMPLATE_V10 = "v10";
    /** The most text that fits in "Describe your edit", where saved prompts can be loaded too. */
    static final String WRITING_TOOLS_MAX_COMMAND_LENGTH_FLAG =
            "writing_tools_v2_max_user_command_length";

    private static final Object FLAG_CACHE_LOCK = new Object();
    private static final WeakHashMap<Object, String> LIVE_TOGGLE_FLAGS =
            new WeakHashMap<Object, String>();
    private static final AtomicBoolean CONTEXT_HYDRATED = new AtomicBoolean(false);
    private static final AtomicBoolean GBOARD_LISTENER_ATTACHED = new AtomicBoolean(false);
    private static final AtomicBoolean PREF_LISTENER_ATTACHED = new AtomicBoolean(false);
    private static final ThreadLocal<Boolean> SYNCING_NATIVE_OVERRIDE =
            new ThreadLocal<Boolean>();
    private static final ThreadLocal<Boolean> SUPPRESS_PREF_LISTENER_REFRESH =
            new ThreadLocal<Boolean>();

    private static volatile Context applicationContext;
    private static volatile String activePackageName;
    private static volatile FlagHandles cachedHandles;
    private static volatile NativeOverrideWriter cachedNativeOverrideWriter;
    private static volatile SharedPreferences.OnSharedPreferenceChangeListener livePrefListener;
    private static volatile Boolean useDictionaryWordsOverrideForTesting;
    private static volatile Boolean appendOnlyOverrideForTesting;
    private static volatile Boolean cursorEditingOverrideForTesting;
    private static volatile Boolean reselectAfterEditOverrideForTesting;
    private static volatile Boolean smartCursorAfterEditOverrideForTesting;
    private static volatile Boolean preserveTranscriptOnUndoOverrideForTesting;
    private static volatile Boolean strictBiasingGuardOverrideForTesting;
    private static volatile Boolean dualStreamArbitrationOverrideForTesting;
    private static volatile String perLocaleInstructionsOverrideForTesting;
    private static volatile Boolean appContextOverrideForTesting;
    private static volatile Boolean autoParallelRetryOverrideForTesting;
    private static volatile Integer maxSessionSecondsOverrideForTesting;
    private static volatile Boolean minimizeKeyboardButtonOverrideForTesting;
    private static volatile Boolean writingToolsPromptFixOverrideForTesting;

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
        applicationContext = resolved;
        VoiceFirstRuntime.seedApplicationContext(resolved);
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
            refreshLiveFlags();
        }
    }

    private static void attachDefaultPrefsListenerIfNeeded(Context context) {
        if (context == null) {
            return;
        }
        if (!GBOARD_LISTENER_ATTACHED.get()) {
            try {
                if (RamblerEnhancementsSettings.registerGboardToggleListener(
                        context, () -> {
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
        if (PREF_LISTENER_ATTACHED.get()) {
            return;
        }
        try {
            SharedPreferences defaultPrefs =
                    RamblerEnhancementsSettings.defaultPreferencesOrNull(context);
            if (defaultPrefs == null) {
                return;
            }
            if (!PREF_LISTENER_ATTACHED.compareAndSet(false, true)) {
                return;
            }
            SharedPreferences.OnSharedPreferenceChangeListener listener = (prefs, key) -> {
                if ((RamblerEnhancementsSettings.isLiveToggleKey(key)
                        || VoiceFirstRuntime.PREF_KEY_VERBATIM_MODE.equals(key))
                        && !Boolean.TRUE.equals(SUPPRESS_PREF_LISTENER_REFRESH.get())) {
                    refreshLiveFlags();
                }
            };
            livePrefListener = listener;
            defaultPrefs.registerOnSharedPreferenceChangeListener(listener);
            try {
                Context deContext = context.isDeviceProtectedStorage()
                        ? context
                        : context.createDeviceProtectedStorageContext();
                if (deContext != null) {
                    SharedPreferences dePrefs =
                            android.preference.PreferenceManager.getDefaultSharedPreferences(deContext);
                    if (dePrefs != null && dePrefs != defaultPrefs) {
                        dePrefs.registerOnSharedPreferenceChangeListener(listener);
                    }
                }
            } catch (Throwable ignored) {
                // Best-effort live listener on Device-Protected default SharedPreferences.
            }
        } catch (Throwable ignored) {
            // Best-effort live listener for fallback default SharedPreferences.
        }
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

    static void setStrictBiasingGuardOverrideForTesting(Boolean enabled) {
        strictBiasingGuardOverrideForTesting = enabled;
    }

    static void setDualStreamArbitrationOverrideForTesting(Boolean enabled) {
        dualStreamArbitrationOverrideForTesting = enabled;
    }

    static void setPerLocaleInstructionsOverrideForTesting(String wireValue) {
        perLocaleInstructionsOverrideForTesting = wireValue;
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

    static void setMinimizeKeyboardButtonOverrideForTesting(Boolean enabled) {
        minimizeKeyboardButtonOverrideForTesting = enabled;
    }

    static void setWritingToolsPromptFixOverrideForTesting(Boolean enabled) {
        writingToolsPromptFixOverrideForTesting = enabled;
    }

    static void clearForTesting() {
        useDictionaryWordsOverrideForTesting = null;
        appendOnlyOverrideForTesting = null;
        cursorEditingOverrideForTesting = null;
        reselectAfterEditOverrideForTesting = null;
        smartCursorAfterEditOverrideForTesting = null;
        preserveTranscriptOnUndoOverrideForTesting = null;
        strictBiasingGuardOverrideForTesting = null;
        dualStreamArbitrationOverrideForTesting = null;
        perLocaleInstructionsOverrideForTesting = null;
        appContextOverrideForTesting = null;
        autoParallelRetryOverrideForTesting = null;
        maxSessionSecondsOverrideForTesting = null;
        minimizeKeyboardButtonOverrideForTesting = null;
        writingToolsPromptFixOverrideForTesting = null;
        RamblerBaseFeatures.clearForTesting();
        activePackageName = null;
        applicationContext = null;
        cachedHandles = null;
        cachedNativeOverrideWriter = null;
        livePrefListener = null;
        SYNCING_NATIVE_OVERRIDE.remove();
        SUPPRESS_PREF_LISTENER_REFRESH.remove();
        CONTEXT_HYDRATED.set(false);
        GBOARD_LISTENER_ATTACHED.set(false);
        PREF_LISTENER_ATTACHED.set(false);
        RamblerEnhancementsSettings.clearGboardBridgeForTesting();
        synchronized (FLAG_CACHE_LOCK) {
            LIVE_TOGGLE_FLAGS.clear();
        }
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
            refreshLiveFlags();
        }
    }

    public static boolean isUseDictionaryWordsEnabled() {
        if (!RamblerDynamicConfig.FEATURE_PERSONAL_DICTIONARY) {
            return false;
        }
        Boolean override = useDictionaryWordsOverrideForTesting;
        if (override != null) {
            return override.booleanValue();
        }
        return RamblerEnhancementsSettings.readUseDictionaryWords(resolveContext());
    }

    public static boolean isAppendOnlyEnabled() {
        if (!RamblerDynamicConfig.FEATURE_CURSOR_EDITING) {
            return false;
        }
        Boolean override = appendOnlyOverrideForTesting;
        if (override != null) {
            return override.booleanValue();
        }
        Context ctx = resolveContext();
        String pkg = activePackageName;
        if (ctx != null && pkg != null && !pkg.isEmpty()) {
            RamblerCustomInstructionRules.BehaviorOverrides appOverrides =
                    RamblerCustomInstructionRules.resolveBehaviorOverrides(ctx, pkg);
            if (appOverrides.appendOnly == RamblerCustomInstructionRules.OVERRIDE_ON) {
                return true;
            }
            if (appOverrides.appendOnly == RamblerCustomInstructionRules.OVERRIDE_OFF) {
                return false;
            }
        }
        return RamblerEnhancementsSettings.readAppendOnly(ctx);
    }

    public static boolean isCursorEditingEnabled() {
        if (!RamblerDynamicConfig.FEATURE_CURSOR_EDITING) {
            return false;
        }
        Boolean override = cursorEditingOverrideForTesting;
        if (override != null) {
            return override.booleanValue();
        }
        return RamblerEnhancementsSettings.readCursorEditingEnabled(resolveContext());
    }

    public static boolean isReselectAfterEditEnabled() {
        if (!RamblerDynamicConfig.FEATURE_CURSOR_EDITING) {
            return false;
        }
        Boolean override = reselectAfterEditOverrideForTesting;
        if (override != null) {
            return override.booleanValue();
        }
        return RamblerEnhancementsSettings.readReselectAfterEditEnabled(resolveContext());
    }

    public static boolean isSmartCursorAfterEditEnabled() {
        if (!RamblerDynamicConfig.FEATURE_CURSOR_EDITING) {
            return false;
        }
        Boolean override = smartCursorAfterEditOverrideForTesting;
        if (override != null) {
            return override.booleanValue();
        }
        return RamblerEnhancementsSettings.readSmartCursorAfterEditEnabled(resolveContext());
    }

    public static boolean isPreserveTranscriptOnUndoEnabled() {
        if (!RamblerDynamicConfig.FEATURE_PRODUCTIVITY_TOOLS
                && !RamblerDynamicConfig.FEATURE_CURSOR_EDITING) {
            return false;
        }
        Boolean override = preserveTranscriptOnUndoOverrideForTesting;
        if (override != null) {
            return override.booleanValue();
        }
        return RamblerEnhancementsSettings.readPreserveTranscriptOnUndoEnabled(resolveContext());
    }

    public static boolean isUnlimitedUndoEnabled() {
        if (!RamblerDynamicConfig.FEATURE_UNLIMITED_UNDO) {
            return false;
        }
        return RamblerEnhancementsSettings.readUnlimitedUndoEnabled(resolveContext());
    }

    public static boolean isProactiveUndoEnabled() {
        return hasUndoFeature()
                && RamblerEnhancementsSettings.readProactiveUndoEnabled(resolveContext());
    }

    private static boolean hasUndoFeature() {
        return RamblerDynamicConfig.FEATURE_UNLIMITED_UNDO;
    }

    public static boolean isStrictBiasingGuardEnabled() {
        if (!RamblerDynamicConfig.FEATURE_PERSONAL_DICTIONARY
                && !RamblerDynamicConfig.FEATURE_CONTACT_NAMES) {
            return false;
        }
        if (!isUseDictionaryWordsEnabled()) {
            return false;
        }
        Boolean override = strictBiasingGuardOverrideForTesting;
        if (override != null) {
            return override.booleanValue();
        }
        return RamblerEnhancementsSettings.readStrictBiasingGuardEnabled(resolveContext());
    }

    public static boolean isDualStreamArbitrationEnabled() {
        if (!RamblerDynamicConfig.FEATURE_PERSONAL_DICTIONARY
                && !RamblerDynamicConfig.FEATURE_CONTACT_NAMES) {
            return false;
        }
        if (!isUseDictionaryWordsEnabled()) {
            return false;
        }
        Boolean override = dualStreamArbitrationOverrideForTesting;
        if (override != null) {
            return override.booleanValue();
        }
        return RamblerEnhancementsSettings.readDualStreamArbitrationEnabled(resolveContext());
    }

    public static String getPerLocaleInstructionsWireValue() {
        if (!RamblerDynamicConfig.FEATURE_CUSTOM_INSTRUCTIONS) {
            return "";
        }
        String override = perLocaleInstructionsOverrideForTesting;
        if (override != null) {
            return override;
        }
        return RamblerCustomInstructionRules.buildExperimentalInstructionsPerLocale(
                resolveContext());
    }

    public static boolean isAppContextEnabled() {
        if (!RamblerDynamicConfig.FEATURE_APP_CONTEXT) {
            return false;
        }
        Boolean override = appContextOverrideForTesting;
        if (override != null) {
            return override.booleanValue();
        }
        Context ctx = resolveContext();
        String pkg = activePackageName;
        if (ctx != null && pkg != null && !pkg.isEmpty()) {
            RamblerCustomInstructionRules.BehaviorOverrides appOverrides =
                    RamblerCustomInstructionRules.resolveBehaviorOverrides(ctx, pkg);
            if (appOverrides.appContext == RamblerCustomInstructionRules.OVERRIDE_ON) {
                return true;
            }
            if (appOverrides.appContext == RamblerCustomInstructionRules.OVERRIDE_OFF) {
                return false;
            }
        }
        return RamblerEnhancementsSettings.readAppContextEnabled(ctx);
    }

    public static boolean isAutoParallelRetryEnabled() {
        if (!RamblerDynamicConfig.FEATURE_PRODUCTIVITY_TOOLS) {
            return false;
        }
        Boolean override = autoParallelRetryOverrideForTesting;
        if (override != null) {
            return override.booleanValue();
        }
        return RamblerEnhancementsSettings.readAutoParallelRetryEnabled(resolveContext());
    }

    public static int getMaxSessionDurationSeconds() {
        if (!RamblerDynamicConfig.FEATURE_PRODUCTIVITY_TOOLS) {
            return 0;
        }
        Integer override = maxSessionSecondsOverrideForTesting;
        if (override != null) {
            return RamblerEnhancementsSettings.normalizeMaxSessionSeconds(override.intValue());
        }
        return RamblerEnhancementsSettings.readMaxSessionSeconds(resolveContext());
    }

    public static boolean isMinimizeKeyboardButtonEnabled() {
        if (!RamblerDynamicConfig.FEATURE_MINIMIZE_KEYBOARD_BUTTON) {
            return false;
        }
        Boolean override = minimizeKeyboardButtonOverrideForTesting;
        if (override != null) {
            return override.booleanValue();
        }
        return RamblerEnhancementsSettings.readMinimizeKeyboardButtonEnabled(resolveContext());
    }

    public static boolean isWritingToolsPromptFixEnabled() {
        if (!RamblerDynamicConfig.FEATURE_WRITING_TOOLS) {
            return false;
        }
        Boolean override = writingToolsPromptFixOverrideForTesting;
        if (override != null) {
            return override.booleanValue();
        }
        return RamblerEnhancementsSettings.readWritingToolsPromptFixEnabled(resolveContext());
    }

    /**
     * Post-read interceptor for Gboard's {@code enable_rambler_al_toolbar} call sites. Runs after
     * {@code omh.g()} so it stays conflict-free with GboardWu's {@code oki.g()} hook while
     * letting users opt into Gboard's native downward minimize-keyboard arrow on the Rambler bar.
     */
    public static boolean overrideRamblerAlToolbar(boolean stockValue) {
        try {
            if (!RamblerDynamicConfig.FEATURE_MINIMIZE_KEYBOARD_BUTTON) {
                return stockValue;
            }
            return isMinimizeKeyboardButtonEnabled() ? false : stockValue;
        } catch (Throwable throwable) {
            return stockValue;
        }
    }

    /**
     * Post-read interceptor for Gboard's {@code enable_rambler_toolbar_at_cursor_position} call
     * site so the minimized Rambler bar docks cleanly at the bottom of the screen when enabled.
     */
    public static boolean overrideRamblerToolbarAtCursor(boolean stockValue) {
        try {
            if (!RamblerDynamicConfig.FEATURE_MINIMIZE_KEYBOARD_BUTTON) {
                return stockValue;
            }
            return isMinimizeKeyboardButtonEnabled() ? false : stockValue;
        } catch (Throwable throwable) {
            return stockValue;
        }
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
            case CUSTOM_INSTRUCTION_FLAG:
                return RamblerDynamicConfig.FEATURE_CUSTOM_INSTRUCTIONS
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

            case USER_FEATURE_CACHE_FEATURES_FLAG:
                if (!RamblerDynamicConfig.FEATURE_PERSONAL_DICTIONARY
                        && !RamblerDynamicConfig.FEATURE_CONTACT_NAMES) {
                    return rawValue;
                }
                return rawValue instanceof byte[]
                        ? withMuseStatsFeature((byte[]) rawValue)
                        : rawValue;

            case INPUT_ACTIONS_PROCESSOR_PARAMS_FLAG:
                if (!RamblerDynamicConfig.FEATURE_PERSONAL_DICTIONARY
                        && !RamblerDynamicConfig.FEATURE_CONTACT_NAMES) {
                    return rawValue;
                }
                return rawValue instanceof byte[]
                        ? withMuseStatsWordLimit((byte[]) rawValue)
                        : rawValue;

            case SEND_WORDS_FLAG:
                if (!RamblerDynamicConfig.FEATURE_PERSONAL_DICTIONARY) {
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
                    return Boolean.valueOf(isSmartCursorAfterEditEnabled());
                }
                return rawValue;

            case PRESERVE_REWRITTEN_TEXT_ON_REVERT_FLAG:
                if (!RamblerDynamicConfig.FEATURE_PRODUCTIVITY_TOOLS
                        && !RamblerDynamicConfig.FEATURE_CURSOR_EDITING) {
                    return rawValue;
                }
                rememberLiveFlag(flagInstance, flagName);
                if (rawValue instanceof Boolean) {
                    return Boolean.valueOf(isPreserveTranscriptOnUndoEnabled());
                }
                return rawValue;

            case APP_CONTEXT_FLAG:
                if (!RamblerDynamicConfig.FEATURE_APP_CONTEXT) {
                    return rawValue;
                }
                rememberLiveFlag(flagInstance, flagName);
                return isAppContextEnabled() ? enableBoolean(rawValue) : rawValue;

            case WRITING_TOOLS_ENABLE_V2_FLAG:
            case WRITING_TOOLS_ENABLE_V2_ON_TOOLBAR_FLAG:
                if (!RamblerDynamicConfig.FEATURE_WRITING_TOOLS) {
                    return rawValue;
                }
                rememberLiveFlag(flagInstance, flagName);
                if (rawValue instanceof Boolean && isWritingToolsPromptFixEnabled()) {
                    return Boolean.TRUE;
                }
                return rawValue;

            case WRITING_TOOLS_PROMPT_TEMPLATE_VERSION_FLAG:
            case WRITING_TOOLS_FALLBACK_PROMPT_TEMPLATE_VERSION_FLAG:
                if (!RamblerDynamicConfig.FEATURE_WRITING_TOOLS) {
                    return rawValue;
                }
                rememberLiveFlag(flagInstance, flagName);
                if (rawValue instanceof String && isWritingToolsPromptFixEnabled()) {
                    return WRITING_TOOLS_PROMPT_TEMPLATE_V10;
                }
                return rawValue;

            case WRITING_TOOLS_MAX_COMMAND_LENGTH_FLAG:
                return RamblerDynamicConfig.FEATURE_WRITING_TOOLS && rawValue instanceof Long limit
                        ? Long.valueOf(Math.max(
                                limit, RamblerWritingToolsPrompts.MAX_INSTRUCTION_LENGTH))
                        : rawValue;

            case AUTO_PARALLEL_RETRY_FLAG:
            case PCM_AUDIO_CACHING_FLAG:
            case DEFER_ERROR_PROPAGATION_FLAG:
                if (!RamblerDynamicConfig.FEATURE_PRODUCTIVITY_TOOLS) {
                    return rawValue;
                }
                rememberLiveFlag(flagInstance, flagName);
                return isAutoParallelRetryEnabled() ? enableBoolean(rawValue) : rawValue;

            case KEEP_EARLY_STOP_FLAG:
                return RamblerDynamicConfig.FEATURE_PRODUCTIVITY_TOOLS
                        ? enableBoolean(rawValue) : rawValue;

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

            case JETSON_IN_TOOLBAR_FLAG:
                if (!RamblerDynamicConfig.FEATURE_MINIMIZE_KEYBOARD_BUTTON) {
                    return rawValue;
                }
                rememberLiveFlag(flagInstance, flagName);
                return isMinimizeKeyboardButtonEnabled() ? enableBoolean(rawValue) : rawValue;

            case LITE_SKIP_CLEANUP_THRESHOLD_FLAG:
                if (!RamblerDynamicConfig.FEATURE_VERBATIM_MODE) {
                    return rawValue;
                }
                rememberLiveFlag(flagInstance, flagName);
                if (rawValue instanceof Long && VoiceFirstRuntime.isVerbatimModeEnabled()) {
                    return Long.valueOf(Long.MAX_VALUE);
                }
                return rawValue;

            case UNDO_PROACTIVE_POST_CORRECTION_FLAG:
            case UNDO_PROACTIVE_AUTO_CORRECTION_COOPERATIVE_FLAG:
            case UNDO_ENABLE_CHUNK_FUSION_FLAG:
            case NGA_ENABLE_UNDO_DELETE_FLAG:
                if (!hasUndoFeature()) {
                    return rawValue;
                }
                rememberLiveFlag(flagInstance, flagName);
                return isProactiveUndoEnabled() ? enableBoolean(rawValue) : rawValue;

            case UNDO_STOP_DEFERRED_RANGE_NOTIFICATION_FLAG:
            case UNDO_STOP_PK_HANDLING_FLAG:
                if (!hasUndoFeature()) {
                    return rawValue;
                }
                rememberLiveFlag(flagInstance, flagName);
                return isProactiveUndoEnabled() && rawValue instanceof Boolean
                        ? Boolean.FALSE
                        : rawValue;

            case UNDO_PROMOTION_BANNER_THRESHOLD_FLAG:
                if (!hasUndoFeature()) {
                    return rawValue;
                }
                rememberLiveFlag(flagInstance, flagName);
                return isProactiveUndoEnabled() && rawValue instanceof Long
                        ? Long.valueOf(1L)
                        : rawValue;

            case UNDO_MAX_CHUNK_FLAG:
                if (!hasUndoFeature()) {
                    return rawValue;
                }
                rememberLiveFlag(flagInstance, flagName);
                return (isUnlimitedUndoEnabled() || isProactiveUndoEnabled())
                                && rawValue instanceof Long
                        ? Long.valueOf(1_000_000L)
                        : rawValue;

            case UNDO_TRUNCATE_SUFFIX_LEN_FLAG:
                if (!hasUndoFeature()) {
                    return rawValue;
                }
                rememberLiveFlag(flagInstance, flagName);
                return isProactiveUndoEnabled() && rawValue instanceof Long
                        ? Long.valueOf(64L)
                        : rawValue;

            case UNDO_SUPPRESS_APP_PATTERN_FLAG:
                if (!hasUndoFeature()) {
                    return rawValue;
                }
                rememberLiveFlag(flagInstance, flagName);
                return isProactiveUndoEnabled() && rawValue instanceof String ? "" : rawValue;

            default:
                if (!RamblerBaseFeatures.isBaseFlag(flagName)) {
                    return rawValue;
                }
                rememberLiveFlag(flagInstance, flagName);
                return RamblerBaseFeatures.shouldUnlock(resolveContext())
                        ? RamblerBaseFeatures.unlockedValue(flagName, rawValue)
                        : rawValue;
        }
    }

    /** Called by Gboard to learn who rewrites text. Only patched in when GboardWu is not there. */
    public static int rewriteHandler(int handler) {
        try {
            return RamblerBaseFeatures.shouldUnlock(resolveContext())
                    ? RamblerBaseFeatures.rewriteHandler(handler)
                    : handler;
        } catch (Throwable unavailable) {
            return handler;
        }
    }

    /**
     * What Gboard itself gets when it reads a flag, including changes made by GboardWu. Null when
     * Gboard has not used the flag yet, or when its lookup could not be found while patching.
     */
    static Boolean readBooleanFlag(String flagName) {
        Object instance = null;
        synchronized (FLAG_CACHE_LOCK) {
            for (Map.Entry<Object, String> entry : LIVE_TOGGLE_FLAGS.entrySet()) {
                if (flagName.equals(entry.getValue())) {
                    instance = entry.getKey();
                }
            }
        }
        if (instance == null || RamblerDynamicConfig.FLAG_VALUE_METHOD.isEmpty()) {
            return null;
        }
        try {
            Method method = instance.getClass().getMethod(RamblerDynamicConfig.FLAG_VALUE_METHOD);
            method.setAccessible(true);
            return method.invoke(instance) instanceof Boolean value ? value : null;
        } catch (Throwable throwable) {
            logWarningSafely("Reading flag " + flagName + " failed", throwable);
        }
        return null;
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
        try {
            ClassLoader loader = context.getClassLoader();
            if (loader == null) {
                loader = RamblerFlagRuntime.class.getClassLoader();
            }
            NativeOverrideWriter writer = resolveNativeOverrideWriter(loader);
            if (writer == null) {
                return false;
            }
            SYNCING_NATIVE_OVERRIDE.set(Boolean.TRUE);
            try {
                writer.writeBoolean(SEND_WORDS_FLAG, enabled);
                return true;
            } finally {
                SYNCING_NATIVE_OVERRIDE.remove();
            }
        } catch (Throwable throwable) {
            logWarningSafely("Syncing native biasing override failed", throwable);
            return false;
        }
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

    /**
     * Appends {@code MUSE_STATS} (field 23) to Gboard's {@code enabled_user_feature_cache_features}
     * serialized proto when absent so standalone Gboard 18.8+ persists voice dictionary entries.
     * Idempotent when GboardWu or remote config already includes field 23; malformed payloads pass
     * through untouched.
     */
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

    /**
     * Ensures Gboard's {@code input_actions_processor_params} serialized proto carries a
     * {@code MuseStatsConfig} (field 8) with a positive {@code word_limit} (field 17 = 500) so
     * standalone Gboard 18.8+ saves voice corrections. Idempotent when already set (> 0); malformed
     * payloads pass through untouched.
     */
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

    private static NativeOverrideWriter resolveNativeOverrideWriter(ClassLoader loader) {
        NativeOverrideWriter existing = cachedNativeOverrideWriter;
        if (existing != null && existing.loader == loader) {
            return existing;
        }
        String managerName = RamblerDynamicConfig.FLAG_MANAGER_CLASS;
        String factoryName = RamblerDynamicConfig.FLAG_EDITOR_FACTORY_METHOD;
        String enumName = RamblerDynamicConfig.FLAG_LAYER_ENUM_CLASS;
        String setBoolName = RamblerDynamicConfig.FLAG_EDITOR_SET_BOOL_METHOD;
        if (managerName == null || managerName.isEmpty()
                || factoryName == null || factoryName.isEmpty()
                || enumName == null || enumName.isEmpty()
                || setBoolName == null || setBoolName.isEmpty()) {
            return null;
        }
        try {
            Class<?> managerClass = Class.forName(managerName, false, loader);
            Class<?> enumClass = Class.forName(enumName, false, loader);
            Object overrideConstant = findEnumConstantByName(enumClass, "OVERRIDE");
            if (overrideConstant == null) {
                return null;
            }
            Method factoryMethod = managerClass.getMethod(factoryName, enumClass);
            factoryMethod.setAccessible(true);
            Class<?> editorClass = factoryMethod.getReturnType();
            Method setBoolMethod = editorClass.getMethod(setBoolName, String.class, boolean.class);
            setBoolMethod.setAccessible(true);
            NativeOverrideWriter created = new NativeOverrideWriter(
                    loader, factoryMethod, overrideConstant, setBoolMethod);
            cachedNativeOverrideWriter = created;
            return created;
        } catch (Throwable ignored) {
            return null;
        }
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

    private static final class NativeOverrideWriter {
        final ClassLoader loader;
        final Method factoryMethod;
        final Object overrideConstant;
        final Method setBoolMethod;

        NativeOverrideWriter(
                ClassLoader loader,
                Method factoryMethod,
                Object overrideConstant,
                Method setBoolMethod) {
            this.loader = loader;
            this.factoryMethod = factoryMethod;
            this.overrideConstant = overrideConstant;
            this.setBoolMethod = setBoolMethod;
        }

        void writeBoolean(String flagName, boolean value) throws Exception {
            Object editor = factoryMethod.invoke(null, overrideConstant);
            if (editor != null) {
                setBoolMethod.invoke(editor, flagName, Boolean.valueOf(value));
            }
        }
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
        if (!PREF_LISTENER_ATTACHED.get()) {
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
        FlagHandles existing = cachedHandles;
        if (existing != null && existing.flagClass == flagClass) {
            return existing;
        }
        FlagHandles created = FlagHandles.forClass(flagClass);
        cachedHandles = created;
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
            RamblerLog.w(TAG, message, throwable);
        } catch (Throwable ignored) {
            // Hooks must never throw into Gboard.
        }
    }

    private static final class FlagHandles {
        final Class<?> flagClass;
        final Field nameField;
        final Method recomputeMethod;
        final Method notifyMethod;
        final Field layersArrayField;
        final Field ignoredLayersField;
        final int overrideLayerIndex;

        private FlagHandles(
                Class<?> flagClass,
                Field nameField,
                Method recomputeMethod,
                Method notifyMethod,
                Field layersArrayField,
                Field ignoredLayersField,
                int overrideLayerIndex) {
            this.flagClass = flagClass;
            this.nameField = nameField;
            this.recomputeMethod = recomputeMethod;
            this.notifyMethod = notifyMethod;
            this.layersArrayField = layersArrayField;
            this.ignoredLayersField = ignoredLayersField;
            this.overrideLayerIndex = overrideLayerIndex;
        }

        static FlagHandles forClass(Class<?> cls) {
            Field nameField = null;
            try {
                if (RamblerDynamicConfig.FLAG_NAME_FIELD != null
                        && !RamblerDynamicConfig.FLAG_NAME_FIELD.isEmpty()) {
                    Field f = cls.getDeclaredField(RamblerDynamicConfig.FLAG_NAME_FIELD);
                    if (f.getType() == String.class) {
                        f.setAccessible(true);
                        nameField = f;
                    }
                }
            } catch (Throwable ignored) {
                // Fall back to scanning for the String field.
            }
            if (nameField == null) {
                for (Field candidate : cls.getDeclaredFields()) {
                    if (candidate.getType() == String.class) {
                        candidate.setAccessible(true);
                        nameField = candidate;
                        break;
                    }
                }
            }

            Field layersArrayField = null;
            Field ignoredLayersField = null;
            int overrideLayerIndex = -1;
            for (Field candidate : cls.getDeclaredFields()) {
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

            Method recompute = findNoArgMethod(cls, RamblerDynamicConfig.FLAG_RECOMPUTE_METHOD, boolean.class);
            Method notify = findNoArgMethod(cls, RamblerDynamicConfig.FLAG_NOTIFY_METHOD, void.class);
            return new FlagHandles(
                    cls,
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
            try {
                Method method = cls.getDeclaredMethod(name);
                if (method.getReturnType() != expectedReturn) {
                    return null;
                }
                method.setAccessible(true);
                return method;
            } catch (Throwable ignored) {
                return null;
            }
        }
    }
}
