package app.geniusboard.extension;

import android.content.Context;
import android.content.SharedPreferences;

public final class GeniusBoardConfig {
    private static final String PREFS_NAME = "geniusboard_prefs";
    private static final String KEY_ENABLED = "enabled";
    private static final String KEY_SHOW_AI_BADGE = "show_ai_badge";
    private static final String KEY_CONNECTION_MODE = "connection_mode";
    private static final String KEY_BACKEND_URL = "backend_url";
    private static final String KEY_PROVIDER = "provider";
    private static final String KEY_MODEL = "model";
    private static final String KEY_AUTOCORRECT_MODE = "autocorrect_mode";
    private static final String KEY_DEBOUNCE_MS = "debounce_ms";

    private static final String KEY_MAX_WORDS = "max_words";
    private static final String KEY_MEMORY_MINUTES = "memory_minutes";

    private static final String KEY_SCREEN_CONTEXT = "screen_context";
    private static final String KEY_SCREEN_FOLLOW = "screen_follow";
    private static final String KEY_SCREEN_BLOCK_LIST = "screen_block_list";

    private static final String KEY_OPENAI_ACCESS_TOKEN = "openai_access_token";
    private static final String KEY_OPENAI_REFRESH_TOKEN = "openai_refresh_token";
    private static final String KEY_OPENAI_ACCOUNT_ID = "openai_account_id";
    private static final String KEY_OPENAI_EXPIRES_AT = "openai_expires_at";

    private static final String KEY_API_KEY_PREFIX = "api_key_";

    public static final String DEFAULT_CONNECTION_MODE = "direct";
    public static final String DEFAULT_BACKEND_URL = "http://127.0.0.1:8765";
    public static final String DEFAULT_PROVIDER = "openai";
    public static final String DEFAULT_MODEL = "gpt-6-luna";
    public static final String DEFAULT_AUTOCORRECT_MODE = "auto";
    public static final int DEFAULT_DEBOUNCE_MS = 120;
    public static final int DEFAULT_MAX_WORDS = 2;
    public static final int DEFAULT_MEMORY_MINUTES = 240;

    private GeniusBoardConfig() {}

    private static SharedPreferences prefs(Context context) {
        return context.getApplicationContext().getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE);
    }

    public static boolean isEnabled(Context context) {
        return prefs(context).getBoolean(KEY_ENABLED, true);
    }

    public static void setEnabled(Context context, boolean enabled) {
        prefs(context).edit().putBoolean(KEY_ENABLED, enabled).apply();
    }

    public static boolean isShowAiBadge(Context context) {
        return prefs(context).getBoolean(KEY_SHOW_AI_BADGE, true);
    }

    public static void setShowAiBadge(Context context, boolean show) {
        prefs(context).edit().putBoolean(KEY_SHOW_AI_BADGE, show).apply();
    }

    /** Most words in one suggestion; {@link SuggestionStore#WHOLE_PHRASE} for as many as fit. */
    public static int getMaxWords(Context context) {
        return Math.max(1, prefs(context).getInt(KEY_MAX_WORDS, DEFAULT_MAX_WORDS));
    }

    public static void setMaxWords(Context context, int words) {
        prefs(context).edit().putInt(KEY_MAX_WORDS, words).apply();
    }

    /** How long earlier messages are used as context. 0 forgets them when the keyboard closes. */
    public static int getMemoryMinutes(Context context) {
        return Math.max(0, prefs(context).getInt(KEY_MEMORY_MINUTES, DEFAULT_MEMORY_MINUTES));
    }

    public static void setMemoryMinutes(Context context, int minutes) {
        prefs(context).edit().putInt(KEY_MEMORY_MINUTES, minutes).apply();
    }

    /** Off by default: shares visible text from other apps with the AI provider. */
    public static boolean isScreenContext(Context context) {
        return prefs(context).getBoolean(KEY_SCREEN_CONTEXT, false);
    }

    public static void setScreenContext(Context context, boolean on) {
        prefs(context).edit().putBoolean(KEY_SCREEN_CONTEXT, on).apply();
    }

    public static boolean isScreenFollow(Context context) {
        return prefs(context).getBoolean(KEY_SCREEN_FOLLOW, false);
    }

    public static void setScreenFollow(Context context, boolean on) {
        prefs(context).edit().putBoolean(KEY_SCREEN_FOLLOW, on).apply();
    }

    public static String getScreenBlockList(Context context) {
        return prefs(context).getString(KEY_SCREEN_BLOCK_LIST, "");
    }

    public static void setScreenBlockList(Context context, String apps) {
        prefs(context).edit().putString(KEY_SCREEN_BLOCK_LIST, apps == null ? "" : apps.trim()).apply();
    }

    public static String getConnectionMode(Context context) {
        String mode = prefs(context).getString(KEY_CONNECTION_MODE, DEFAULT_CONNECTION_MODE);
        if ("local".equalsIgnoreCase(mode)) return "local";
        return "direct";
    }

    public static void setConnectionMode(Context context, String mode) {
        String normalized = "local".equalsIgnoreCase(mode) ? "local" : "direct";
        prefs(context).edit().putString(KEY_CONNECTION_MODE, normalized).apply();
    }

    public static String getBackendUrl(Context context) {
        String url = prefs(context).getString(KEY_BACKEND_URL, DEFAULT_BACKEND_URL);
        if (url == null || url.trim().isEmpty()) {
            return DEFAULT_BACKEND_URL;
        }
        url = url.trim();
        while (url.endsWith("/")) {
            url = url.substring(0, url.length() - 1);
        }
        return url;
    }

    public static void setBackendUrl(Context context, String url) {
        prefs(context).edit().putString(KEY_BACKEND_URL, url == null ? DEFAULT_BACKEND_URL : url.trim()).apply();
    }

    public static String getProvider(Context context) {
        String p = prefs(context).getString(KEY_PROVIDER, DEFAULT_PROVIDER);
        return (p == null || p.trim().isEmpty()) ? DEFAULT_PROVIDER : p.trim().toLowerCase();
    }

    public static void setProvider(Context context, String provider) {
        prefs(context).edit().putString(KEY_PROVIDER, provider == null ? DEFAULT_PROVIDER : provider.trim().toLowerCase()).apply();
    }

    public static String getModel(Context context) {
        String m = prefs(context).getString(KEY_MODEL, DEFAULT_MODEL);
        return (m == null || m.trim().isEmpty()) ? defaultModelForProvider(getProvider(context)) : m.trim();
    }

    public static void setModel(Context context, String model) {
        prefs(context).edit().putString(KEY_MODEL, model == null ? "" : model.trim()).apply();
    }

    public static String getAutocorrectMode(Context context) {
        String mode = prefs(context).getString(KEY_AUTOCORRECT_MODE, DEFAULT_AUTOCORRECT_MODE);
        return (mode == null || mode.trim().isEmpty()) ? DEFAULT_AUTOCORRECT_MODE : mode.trim();
    }

    public static void setAutocorrectMode(Context context, String mode) {
        prefs(context).edit().putString(KEY_AUTOCORRECT_MODE, mode == null ? DEFAULT_AUTOCORRECT_MODE : mode.trim()).apply();
    }

    public static int getDebounceMs(Context context) {
        int val = prefs(context).getInt(KEY_DEBOUNCE_MS, DEFAULT_DEBOUNCE_MS);
        return Math.max(40, Math.min(val, 1500));
    }

    public static void setDebounceMs(Context context, int ms) {
        prefs(context).edit().putInt(KEY_DEBOUNCE_MS, Math.max(40, Math.min(ms, 1500))).apply();
    }

    public static String defaultModelForProvider(String provider) {
        if ("claude".equalsIgnoreCase(provider)) return "claude-haiku-4-5";
        if ("gemini".equalsIgnoreCase(provider)) return "gemini-3.5-flash-lite";
        return "gpt-6-luna";
    }

    public static String[] getPresetModels(String provider) {
        if ("gemini".equalsIgnoreCase(provider)) {
            return new String[]{"gemini-3.5-flash-lite", "gemini-3.1-flash-lite", "gemini-2.5-flash-lite"};
        }
        if ("claude".equalsIgnoreCase(provider)) {
            return new String[]{"claude-haiku-4-5", "claude-sonnet-4-6"};
        }
        return new String[]{"gpt-6-luna", "gpt-5.6-luna", "gpt-6.1-terra", "gpt-5.6-terra", "gpt-6.2-sol"};
    }

    public static void saveOpenAiOAuth(
            Context context,
            String accessToken,
            String refreshToken,
            String accountId,
            long expiresAtMs
    ) {
        prefs(context).edit()
                .putString(KEY_OPENAI_ACCESS_TOKEN, accessToken == null ? "" : accessToken)
                .putString(KEY_OPENAI_REFRESH_TOKEN, refreshToken == null ? "" : refreshToken)
                .putString(KEY_OPENAI_ACCOUNT_ID, accountId == null ? "" : accountId)
                .putLong(KEY_OPENAI_EXPIRES_AT, expiresAtMs)
                .apply();
    }

    public static String getOpenAiAccessToken(Context context) {
        return prefs(context).getString(KEY_OPENAI_ACCESS_TOKEN, "");
    }

    public static String getOpenAiRefreshToken(Context context) {
        return prefs(context).getString(KEY_OPENAI_REFRESH_TOKEN, "");
    }

    public static String getOpenAiAccountId(Context context) {
        return prefs(context).getString(KEY_OPENAI_ACCOUNT_ID, "");
    }

    public static long getOpenAiExpiresAt(Context context) {
        return prefs(context).getLong(KEY_OPENAI_EXPIRES_AT, 0L);
    }

    public static boolean isOpenAiSignedIn(Context context) {
        String access = getOpenAiAccessToken(context);
        String refresh = getOpenAiRefreshToken(context);
        return (access != null && !access.isEmpty()) || (refresh != null && !refresh.isEmpty());
    }

    public static void clearOpenAiAuth(Context context) {
        prefs(context).edit()
                .remove(KEY_OPENAI_ACCESS_TOKEN)
                .remove(KEY_OPENAI_REFRESH_TOKEN)
                .remove(KEY_OPENAI_ACCOUNT_ID)
                .remove(KEY_OPENAI_EXPIRES_AT)
                .apply();
    }

    public static String getApiKey(Context context, String provider) {
        if (provider == null || provider.trim().isEmpty()) return "";
        String val = prefs(context).getString(KEY_API_KEY_PREFIX + provider.trim().toLowerCase(), "");
        return val == null ? "" : val.trim();
    }

    public static void setApiKey(Context context, String provider, String apiKey) {
        if (provider == null || provider.trim().isEmpty()) return;
        String key = KEY_API_KEY_PREFIX + provider.trim().toLowerCase();
        String trimmed = apiKey == null ? "" : apiKey.trim();
        SharedPreferences.Editor ed = prefs(context).edit();
        if (trimmed.isEmpty()) {
            ed.remove(key);
        } else {
            ed.putString(key, trimmed);
        }
        ed.apply();
    }

    public static boolean hasDirectCredentials(Context context, String provider) {
        String p = provider == null ? DEFAULT_PROVIDER : provider.trim().toLowerCase();
        String apiKey = getApiKey(context, p);
        if (!apiKey.isEmpty()) return true;
        if ("openai".equals(p)) {
            return isOpenAiSignedIn(context);
        }
        return false;
    }
}
