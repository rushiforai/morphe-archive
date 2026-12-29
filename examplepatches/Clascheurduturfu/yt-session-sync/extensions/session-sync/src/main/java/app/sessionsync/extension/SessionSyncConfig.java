package app.sessionsync.extension;

import android.content.Context;
import android.content.SharedPreferences;
import android.os.Build;

@SuppressWarnings("unused")
public final class SessionSyncConfig {
    public static final String VERSION = "0.1.5";

    private static final String PREFS_NAME = "morphe_session_sync";
    private static final String KEY_URL = "sync_url";
    private static final String KEY_AUTH = "sync_auth";
    private static final String KEY_DEVICE = "device_name";
    private static final String KEY_IGNORE_SHORTS = "ignore_shorts";
    private static final String KEY_LOCAL_UPDATED_AT = "local_updated_at";
    private static final String KEY_LAST_PUSH_STATUS = "last_push_status";
    private static final String KEY_LAST_PULL_STATUS = "last_pull_status";

    private SessionSyncConfig() {}

    /** Replaced at patch time when the syncUrl patch option is set. */
    public static String getDefaultSyncUrl() {
        return "";
    }

    /** Replaced at patch time when the syncAuth patch option is set. */
    public static String getDefaultSyncAuth() {
        return "";
    }

    /** Replaced at patch time when the deviceName patch option is set (empty = auto Build.MODEL). */
    public static String getDefaultDeviceName() {
        return "";
    }

    private static String getAutoDeviceName() {
        String model = Build.MODEL;
        if (model != null && !model.trim().isEmpty()) {
            return model.trim();
        }
        return "android";
    }

    private static SharedPreferences prefs(Context ctx) {
        return ctx.getApplicationContext().getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE);
    }

    public static String getSyncUrl(Context ctx) {
        String stored = prefs(ctx).getString(KEY_URL, null);
        if (stored != null) return stored.trim();
        return getDefaultSyncUrl().trim();
    }

    public static void setSyncUrl(Context ctx, String url) {
        prefs(ctx).edit().putString(KEY_URL, url == null ? "" : url.trim()).apply();
    }

    public static String getRawAuth(Context ctx) {
        String stored = prefs(ctx).getString(KEY_AUTH, null);
        if (stored != null) return stored.trim();
        return getDefaultSyncAuth().trim();
    }

    public static void setRawAuth(Context ctx, String auth) {
        prefs(ctx).edit().putString(KEY_AUTH, auth == null ? "" : auth.trim()).apply();
    }

    /** Returns a ready-to-send Authorization header value (auto-adds "Bearer " for raw tokens). */
    public static String getAuthHeader(Context ctx) {
        String raw = getRawAuth(ctx);
        if (raw.isEmpty()) return "";
        if (raw.contains(" ")) return raw;
        return "Bearer " + raw;
    }

    public static String getDeviceName(Context ctx) {
        String stored = prefs(ctx).getString(KEY_DEVICE, null);
        if (stored != null && !stored.trim().isEmpty()) return stored.trim();
        String def = getDefaultDeviceName().trim();
        return def.isEmpty() ? getAutoDeviceName() : def;
    }

    public static void setDeviceName(Context ctx, String name) {
        String cleaned = name == null ? "" : name.trim();
        if (cleaned.isEmpty()) {
            prefs(ctx).edit().remove(KEY_DEVICE).apply();
        } else {
            prefs(ctx).edit().putString(KEY_DEVICE, cleaned).apply();
        }
    }

    public static boolean isIgnoreShortsEnabled(Context ctx) {
        return prefs(ctx).getBoolean(KEY_IGNORE_SHORTS, true);
    }

    public static void setIgnoreShortsEnabled(Context ctx, boolean enabled) {
        prefs(ctx).edit().putBoolean(KEY_IGNORE_SHORTS, enabled).apply();
    }

    public static boolean isConfigured(Context ctx) {
        String url = getSyncUrl(ctx);
        return url.startsWith("https://") || url.startsWith("http://");
    }

    public static long getLocalUpdatedAt(Context ctx) {
        return prefs(ctx).getLong(KEY_LOCAL_UPDATED_AT, 0L);
    }

    public static void setLocalUpdatedAt(Context ctx, long ts) {
        prefs(ctx).edit().putLong(KEY_LOCAL_UPDATED_AT, ts).apply();
    }

    public static void setLastPushStatus(Context ctx, String status) {
        prefs(ctx).edit().putString(KEY_LAST_PUSH_STATUS, status).apply();
    }

    public static String getLastPushStatus(Context ctx) {
        return prefs(ctx).getString(KEY_LAST_PUSH_STATUS, "never");
    }

    public static void setLastPullStatus(Context ctx, String status) {
        prefs(ctx).edit().putString(KEY_LAST_PULL_STATUS, status).apply();
    }

    public static String getLastPullStatus(Context ctx) {
        return prefs(ctx).getString(KEY_LAST_PULL_STATUS, "never");
    }
}
