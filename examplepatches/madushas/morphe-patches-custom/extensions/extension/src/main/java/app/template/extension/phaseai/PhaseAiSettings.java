package app.template.extension.phaseai;

import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.Map;
import java.util.Set;

/** Typed Phase AI settings with separate saved and effective (pause-aware) values. */
public final class PhaseAiSettings {
    public static final String DEBUG_MENU = "debug_menu";
    public static final String WATERMARK = "watermark";
    public static final String PROMOTIONS = "promotions";
    public static final String ADS = "ads";
    public static final String TELEMETRY = "telemetry";
    public static final String SESSION_REPLAY = "session_replay";
    public static final String GROK_APP_OPEN_PAYWALL = "grok_app_open_paywall";
    public static final String GROK_HIDE_PREMIUM_REMINDERS = "grok_hide_premium_reminders";
    public static final String BING_TIER = "bing_tier";
    public static final String GATED_MODELS = "gated_models";
    public static final String MINIMAX_SENSORS = "minimax_sensors";
    public static final String MINIMAX_WEB_TELEMETRY = "minimax_web_telemetry";
    public static final String MINIMAX_NETWORK_LOG = "minimax_network_log";
    public static final String MINIMAX_BUNDLED_WEB_ASSETS = "minimax_bundled_web_assets";
    public static final String SHOW_SUBSCRIPTION = "show_subscription";
    public static final String ACCOUNT_SWITCHING = "account_switching";
    public static final String FIREBASE_ANALYTICS = "firebase_analytics";
    public static final String AWS_ANALYTICS = "aws_analytics";
    public static final String PUSH_NOTIFICATIONS = "push_notifications";
    public static final String KIMI_CLAW_GROUP = "kimi_claw_group";
    public static final String KIMI_PLUGINS = "kimi_plugins";
    public static final String KIMI_AUDIO_TRANSCRIPTION = "kimi_audio_transcription";
    public static final String KIMI_ASR_PROVIDER = "kimi_asr_provider";
    public static final String KIMI_DEBUG_PANEL = "kimi_debug_panel";
    public static final String KIMI_ASR_DEBUG = "kimi_asr_debug";
    public static final String DS_UPLOAD_SIZE = "ds_upload_size";
    public static final String DS_FILE_COUNT = "ds_file_count";
    public static final String DS_LATEX = "ds_latex";
    public static final String DS_PLAIN_COPY = "ds_plain_copy";
    public static final String DS_WEBVIEW_REPORT = "ds_webview_report";
    public static final String DS_ALERTS = "ds_alerts";
    public static final String DS_FILE_WITH_SEARCH = "ds_file_with_search";
    public static final String DS_PLAIN_SELECT = "ds_plain_select";
    public static final String DS_OPTIMIZE_MARKDOWN = "ds_optimize_markdown";
    public static final String DS_SSE_MANUAL_SCROLL = "ds_sse_manual_scroll";
    public static final String DS_OVERFLOW_GUARD = "ds_overflow_guard";
    public static final String DS_CONVERSATION_SEARCH = "ds_conversation_search";
    public static final String DS_UPDATE_PROMPTS = "ds_update_prompts";
    public static final String DS_EXPERT_VISION_MODELS = "ds_expert_vision_models";
    public static final String CACHE_CLEANUP = "cache_cleanup";
    public static final String CACHE_CLEANUP_DAYS = "cache_cleanup_days";
    public static final String WILDLIFE_PIXEL_FLAG = "wildlife_pixel_flag";
    public static final String WILDLIFE_MOBILE_NETWORK = "wildlife_mobile_network";
    public static final String WILDLIFE_WIDER_IP = "wildlife_wider_ip";
    public static final String WILDLIFE_FALLBACK_SETTINGS = "wildlife_fallback_settings";
    public static final String WILDLIFE_ELIGIBILITY_UI = "wildlife_eligibility_ui";
    public static final String WILDLIFE_TELEMETRY_COBALT = "wildlife_telemetry_cobalt";
    public static final String WILDLIFE_TELEMETRY_WESTWORLD = "wildlife_telemetry_westworld";
    public static final String WILDLIFE_TELEMETRY_PRIMES = "wildlife_telemetry_primes";
    public static final String WILDLIFE_TELEMETRY_ONEGOOGLE = "wildlife_telemetry_onegoogle";
    public static final String WILDLIFE_TELEMETRY_CLEARCUT = "wildlife_telemetry_clearcut";
    public static final String COPILOT_TELEMETRY_UCS = "copilot_telemetry_ucs";
    public static final String COPILOT_TELEMETRY_DIAGNOSTICS = "copilot_telemetry_diagnostics";
    public static final String COPILOT_TELEMETRY_ARIA = "copilot_telemetry_aria";
    public static final String COPILOT_TELEMETRY_APPCENTER = "copilot_telemetry_appcenter";
    public static final String COPILOT_TELEMETRY_SENTRY = "copilot_telemetry_sentry";
    public static final String COPILOT_TELEMETRY_SINGULAR = "copilot_telemetry_singular";
    public static final String COPILOT_UPDATE_PROMPTS = "copilot_update_prompts";
    public static final String COPILOT_HIDE_UPSELLS = "copilot_hide_upsells";
    public static final String COPILOT_SKIP_ONBOARDING = "copilot_skip_onboarding";
    public static final String COPILOT_GOOGLE_MICROG_SIGNIN = "copilot_google_microg_signin";
    public static final String COPILOT_DEV_SETTINGS = "copilot_dev_settings";
    public static final String DEBUG_MENU_MODE = "debug_menu_mode";
    public static final String WATERMARK_MODE = "watermark_mode";
    public static final String PROMOTIONS_MODE = "promotions_mode";
    private static final String PAUSED = "paused";

    // Single source of truth for every persisted preference type. Backup export/import,
    // the settings UI and hooks all consult these sets so a key can never be accepted by
    // one path and rejected by another.
    private static final Set<String> BOOLEAN_KEYS = new LinkedHashSet<>(java.util.Arrays.asList(
            DEBUG_MENU, WATERMARK, PROMOTIONS, TELEMETRY, SESSION_REPLAY,
            GROK_APP_OPEN_PAYWALL, GROK_HIDE_PREMIUM_REMINDERS, ADS, GATED_MODELS, MINIMAX_SENSORS,
            MINIMAX_WEB_TELEMETRY, MINIMAX_NETWORK_LOG, MINIMAX_BUNDLED_WEB_ASSETS,
            SHOW_SUBSCRIPTION, ACCOUNT_SWITCHING,
            FIREBASE_ANALYTICS, AWS_ANALYTICS, PUSH_NOTIFICATIONS,
            KIMI_CLAW_GROUP, KIMI_PLUGINS, KIMI_AUDIO_TRANSCRIPTION, KIMI_ASR_PROVIDER,
            KIMI_DEBUG_PANEL, KIMI_ASR_DEBUG,
            DS_PLAIN_COPY, DS_WEBVIEW_REPORT, DS_ALERTS, DS_FILE_WITH_SEARCH,
            DS_PLAIN_SELECT, DS_OPTIMIZE_MARKDOWN, DS_SSE_MANUAL_SCROLL,
            DS_OVERFLOW_GUARD, DS_CONVERSATION_SEARCH, DS_UPDATE_PROMPTS,
            DS_EXPERT_VISION_MODELS, CACHE_CLEANUP,
            WILDLIFE_PIXEL_FLAG, WILDLIFE_MOBILE_NETWORK, WILDLIFE_WIDER_IP,
            WILDLIFE_FALLBACK_SETTINGS, WILDLIFE_ELIGIBILITY_UI,
            WILDLIFE_TELEMETRY_COBALT, WILDLIFE_TELEMETRY_WESTWORLD,
            WILDLIFE_TELEMETRY_PRIMES, WILDLIFE_TELEMETRY_ONEGOOGLE,
            WILDLIFE_TELEMETRY_CLEARCUT,
            COPILOT_TELEMETRY_UCS, COPILOT_TELEMETRY_DIAGNOSTICS, COPILOT_TELEMETRY_ARIA,
            COPILOT_TELEMETRY_APPCENTER, COPILOT_TELEMETRY_SENTRY, COPILOT_TELEMETRY_SINGULAR,
            COPILOT_UPDATE_PROMPTS, COPILOT_DEV_SETTINGS, COPILOT_GOOGLE_MICROG_SIGNIN,
            COPILOT_SKIP_ONBOARDING, COPILOT_HIDE_UPSELLS));
    private static final Set<String> MODE_KEYS = new LinkedHashSet<>(java.util.Arrays.asList(
            DEBUG_MENU_MODE, WATERMARK_MODE, PROMOTIONS_MODE));
    private static final Set<String> INT_KEYS = new LinkedHashSet<>(java.util.Arrays.asList(
            DS_UPLOAD_SIZE, DS_FILE_COUNT));
    private static final Map<String, Set<String>> ENUM_KEYS;
    static {
        Map<String, Set<String>> enums = new LinkedHashMap<>();
        Set<String> modes = new LinkedHashSet<>(java.util.Arrays.asList("AUTO", "ON", "OFF"));
        enums.put(DEBUG_MENU_MODE, modes);
        enums.put(WATERMARK_MODE, modes);
        enums.put(PROMOTIONS_MODE, modes);
        enums.put(BING_TIER, new LinkedHashSet<>(java.util.Arrays.asList(
                "Free", "Pro", "M365Personal", "M365Premium")));
        enums.put(CACHE_CLEANUP_DAYS, new LinkedHashSet<>(java.util.Arrays.asList(
                "3 days", "7 days", "30 days")));
        ENUM_KEYS = Collections.unmodifiableMap(enums);
    }
    private static final Set<String> BACKUP_KEYS;
    static {
        Set<String> keys = new LinkedHashSet<>();
        keys.addAll(BOOLEAN_KEYS);
        keys.addAll(INT_KEYS);
        keys.addAll(ENUM_KEYS.keySet());
        BACKUP_KEYS = Collections.unmodifiableSet(keys);
    }

    static boolean isBooleanKey(String key) {
        return BOOLEAN_KEYS.contains(key);
    }

    static boolean isIntKey(String key) {
        return INT_KEYS.contains(key);
    }

    static boolean isEnumKey(String key) {
        return ENUM_KEYS.containsKey(key);
    }

    static Set<String> allowedEnumValues(String key) {
        return ENUM_KEYS.get(key);
    }

    static String defaultStringForKey(String key) {
        if (BING_TIER.equals(key)) return "Free";
        if (CACHE_CLEANUP_DAYS.equals(key)) return "7 days";
        if (MODE_KEYS.contains(key)) return "AUTO";
        return "";
    }

    static int defaultIntForKey(String key) {
        if (DS_UPLOAD_SIZE.equals(key)) return 1024;
        if (DS_FILE_COUNT.equals(key)) return 200;
        return 0;
    }

    private static volatile SettingStore store;

    private PhaseAiSettings() {
    }

    public static void init(SettingStore settingsStore) {
        store = settingsStore;
    }

    static SettingStore store() {
        SettingStore current = store;
        if (current == null) throw new IllegalStateException("Phase AI settings are not initialized");
        return current;
    }

    public static boolean savedBoolean(String key, boolean fallback) {
        return store().getBoolean(key, fallback);
    }

    /** Fail-open runtime read for the init provider before settings may be initialized. */
    static boolean safeEffectiveBoolean(String key, boolean fallback) {
        try {
            return effectiveBoolean(key, fallback);
        } catch (Throwable ignored) {
            return fallback;
        }
    }

    static String safeString(String key, String fallback) {
        try {
            return savedString(key, fallback);
        } catch (Throwable ignored) {
            return fallback;
        }
    }

    public static String savedString(String key, String fallback) {
        return store().getString(key, fallback);
    }

    public static int savedInt(String key, int fallback) {
        try {
            return Integer.parseInt(store().getString(key, String.valueOf(fallback)).trim());
        } catch (Throwable failure) {
            return fallback;
        }
    }

    public static void setInt(String key, int value) {
        setString(key, String.valueOf(value));
    }

    public static boolean effectiveBoolean(String key, boolean fallback) {
        return !isPaused() && savedBoolean(key, fallback);
    }

    public static void setBoolean(String key, boolean value) {
        store().putBoolean(key, value);
    }

    public static void setString(String key, String value) {
        store().putString(key, value);
    }

    public static void setPaused(boolean paused) {
        store().putBoolean(PAUSED, paused);
    }

    public static boolean isPaused() {
        return store().getBoolean(PAUSED, false);
    }

    public static void reset() {
        store().clear();
    }

    static Set<String> allowedBackupKeys() {
        return BACKUP_KEYS;
    }

    /** Only user feature values are exported; pause and crash state are deliberately excluded. */
    public static Map<String, Object> exportValues() {
        Map<String, Object> values = new LinkedHashMap<>();
        SettingStore current = store();
        Set<String> present = current.keys();
        for (String key : BACKUP_KEYS) {
            if (!present.contains(key)) continue;
            if (isBooleanKey(key)) {
                values.put(key, current.getBoolean(key, false));
            } else if (isIntKey(key)) {
                values.put(key, savedInt(key, defaultIntForKey(key)));
            } else {
                values.put(key, current.getString(key, defaultStringForKey(key)));
            }
        }
        return values;
    }

    /** Applies one transaction and restores the previous snapshot if the store fails. */
    public static void importValues(String json) throws PhaseAiBackup.BackupException {
        Map<String, Object> values = PhaseAiBackup.importJson(json);
        Map<String, Boolean> booleans = new LinkedHashMap<>();
        Map<String, String> strings = new LinkedHashMap<>();
        for (Map.Entry<String, Object> entry : values.entrySet()) {
            Object value = entry.getValue();
            if (value instanceof Boolean) {
                booleans.put(entry.getKey(), (Boolean) value);
            } else if (value instanceof Number) {
                strings.put(entry.getKey(), String.valueOf(((Number) value).intValue()));
            } else {
                strings.put(entry.getKey(), (String) value);
            }
        }

        SettingStore current = store();
        synchronized (current) {
            Set<String> present = current.keys();
            Map<String, Boolean> oldBooleans = new LinkedHashMap<>();
            Map<String, String> oldStrings = new LinkedHashMap<>();
            for (String key : values.keySet()) {
                if (!present.contains(key)) continue;
                if (booleans.containsKey(key)) oldBooleans.put(key, current.getBoolean(key, false));
                else oldStrings.put(key, current.getString(key, "AUTO"));
            }
            try {
                current.putAll(booleans, strings);
            } catch (RuntimeException failure) {
                try {
                    for (String key : values.keySet()) {
                        if (!present.contains(key)) current.remove(key);
                    }
                    current.putAll(oldBooleans, oldStrings);
                } catch (RuntimeException rollbackFailure) {
                    failure.addSuppressed(rollbackFailure);
                }
                throw new PhaseAiBackup.BackupException("Settings store failed; import rolled back", failure);
            }
        }
    }
}
