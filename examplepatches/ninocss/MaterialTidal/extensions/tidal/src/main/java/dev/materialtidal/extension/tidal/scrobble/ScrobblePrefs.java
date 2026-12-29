package dev.materialtidal.extension.tidal.scrobble;

import android.content.Context;
import android.content.SharedPreferences;

import java.util.HashMap;
import java.util.Map;

/**
 * Isolated credential and runtime-status store for Last.fm &amp; ListenBrainz scrobbling.
 * Never persists the user's Last.fm password — only the exchanged session key ({@code sk}).
 *
 * <p>Uses an in-memory map fallback when {@code Context} is absent so pure-JVM tests can exercise
 * scrobbler logic without Android stubs.
 */
@SuppressWarnings("unused")
public final class ScrobblePrefs {

    private static final String PREFS_NAME = "materialtidal_scrobble_auth";

    private static final String K_LFM_API_KEY = "lfm_api_key";
    private static final String K_LFM_API_SECRET = "lfm_api_secret";
    private static final String K_LFM_SESSION_KEY = "lfm_session_key";
    private static final String K_LFM_USERNAME = "lfm_username";

    private static final String K_LB_TOKEN = "lb_token";
    private static final String K_LB_USERNAME = "lb_username";

    private static final String K_LAST_STATUS = "last_status";
    private static final String K_LAST_SCROBBLE = "last_scrobble";
    private static final String K_TOTAL_SCROBBLED = "total_scrobbled";

    private static volatile Object prefsRef;
    private static volatile boolean initialized;
    private static final Map<String, Object> MEM = new HashMap<>();

    private ScrobblePrefs() {
    }

    public static void init(Object contextObj) {
        if (contextObj == null) {
            return;
        }
        synchronized (ScrobblePrefs.class) {
            if (initialized && prefsRef != null) {
                return;
            }
            Store.loadFromContext(contextObj);
            initialized = true;
        }
    }

    public static void ensureInitialized(Object contextObj) {
        if (!initialized && contextObj != null) {
            init(contextObj);
        }
    }

    public static String getLastFmApiKey() {
        return getString(K_LFM_API_KEY, "");
    }

    public static String getLastFmApiSecret() {
        return getString(K_LFM_API_SECRET, "");
    }

    public static String getLastFmSessionKey() {
        return getString(K_LFM_SESSION_KEY, "");
    }

    public static String getLastFmUsername() {
        return getString(K_LFM_USERNAME, "");
    }

    public static boolean isLastFmSignedIn() {
        return !getLastFmApiKey().isEmpty()
                && !getLastFmApiSecret().isEmpty()
                && !getLastFmSessionKey().isEmpty();
    }

    public static void saveLastFmSession(String apiKey, String apiSecret, String sessionKey, String username) {
        putString(K_LFM_API_KEY, safe(apiKey));
        putString(K_LFM_API_SECRET, safe(apiSecret));
        putString(K_LFM_SESSION_KEY, safe(sessionKey));
        putString(K_LFM_USERNAME, safe(username));
    }

    public static void clearLastFmSession() {
        putString(K_LFM_SESSION_KEY, "");
        putString(K_LFM_USERNAME, "");
    }

    public static String getListenBrainzToken() {
        return getString(K_LB_TOKEN, "");
    }

    public static String getListenBrainzUsername() {
        return getString(K_LB_USERNAME, "");
    }

    public static boolean isListenBrainzConfigured() {
        return !getListenBrainzToken().isEmpty();
    }

    public static void saveListenBrainzAuth(String token, String username) {
        putString(K_LB_TOKEN, safe(token));
        putString(K_LB_USERNAME, safe(username));
    }

    public static void clearListenBrainzAuth() {
        putString(K_LB_TOKEN, "");
        putString(K_LB_USERNAME, "");
    }

    public static String getLastStatusText() {
        return getString(K_LAST_STATUS, "");
    }

    public static void setLastStatusText(String status) {
        putString(K_LAST_STATUS, safe(status));
    }

    public static String getLastScrobbleSummary() {
        return getString(K_LAST_SCROBBLE, "");
    }

    public static void setLastScrobbleSummary(String summary) {
        putString(K_LAST_SCROBBLE, safe(summary));
    }

    public static int getTotalScrobbledCount() {
        return getInt(K_TOTAL_SCROBBLED, 0);
    }

    public static void incrementTotalScrobbled(int delta) {
        if (delta <= 0) {
            return;
        }
        synchronized (ScrobblePrefs.class) {
            int next = getTotalScrobbledCount() + delta;
            putInt(K_TOTAL_SCROBBLED, next);
        }
    }

    public static void resetInMemoryForTest() {
        synchronized (ScrobblePrefs.class) {
            MEM.clear();
            prefsRef = null;
            initialized = false;
        }
    }

    private static String safe(String s) {
        return s == null ? "" : s.trim();
    }

    private static String getString(String key, String fallback) {
        synchronized (ScrobblePrefs.class) {
            Object sp = prefsRef;
            if (sp != null) {
                return Store.getString(sp, key, fallback);
            }
            Object v = MEM.get(key);
            return v instanceof String ? (String) v : fallback;
        }
    }

    private static void putString(String key, String value) {
        synchronized (ScrobblePrefs.class) {
            MEM.put(key, value);
            Object sp = prefsRef;
            if (sp != null) {
                Store.putString(sp, key, value);
            }
        }
    }

    private static int getInt(String key, int fallback) {
        synchronized (ScrobblePrefs.class) {
            Object sp = prefsRef;
            if (sp != null) {
                return Store.getInt(sp, key, fallback);
            }
            Object v = MEM.get(key);
            return v instanceof Integer ? ((Integer) v).intValue() : fallback;
        }
    }

    private static void putInt(String key, int value) {
        synchronized (ScrobblePrefs.class) {
            MEM.put(key, value);
            Object sp = prefsRef;
            if (sp != null) {
                Store.putInt(sp, key, value);
            }
        }
    }

    private static final class Store {
        static void loadFromContext(Object contextObj) {
            if (!(contextObj instanceof Context)) {
                return;
            }
            Context ctx = (Context) contextObj;
            Context app = ctx.getApplicationContext();
            if (app != null) {
                ctx = app;
            }
            prefsRef = ctx.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE);
        }

        static String getString(Object spObj, String key, String fallback) {
            try {
                String v = ((SharedPreferences) spObj).getString(key, fallback);
                return v != null ? v : fallback;
            } catch (Throwable t) {
                return fallback;
            }
        }

        static void putString(Object spObj, String key, String value) {
            try {
                ((SharedPreferences) spObj).edit().putString(key, value).apply();
            } catch (Throwable ignored) {
            }
        }

        static int getInt(Object spObj, String key, int fallback) {
            try {
                return ((SharedPreferences) spObj).getInt(key, fallback);
            } catch (Throwable t) {
                return fallback;
            }
        }

        static void putInt(Object spObj, String key, int value) {
            try {
                ((SharedPreferences) spObj).edit().putInt(key, value).apply();
            } catch (Throwable ignored) {
            }
        }
    }
}
