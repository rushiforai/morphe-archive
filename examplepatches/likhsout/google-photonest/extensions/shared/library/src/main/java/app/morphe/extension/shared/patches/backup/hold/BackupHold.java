package app.morphe.extension.shared.patches.backup.hold;

import android.content.Context;
import android.content.SharedPreferences;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;

import app.morphe.extension.shared.Logger;
import app.morphe.extension.shared.Utils;
import app.morphe.extension.shared.patches.network.FullSpeedNetworkManager;
import app.morphe.extension.shared.patches.toolkit.StorageScanner;

/**
 * Backup delay &amp; guards: holds back Google Photos' automatic backup for new items, or while
 * the phone is off Wi-Fi or off the charger.
 *
 * <p>Contract: all three settings default to off, and while they are off {@link #apply} returns
 * the query untouched after reading three cached preferences. Nothing here starts a service,
 * schedules an alarm or writes to the Photos database. It only adds text to the automatic backup
 * queue query that the DCIM &amp; backup folder control patch already hooks, so a single item
 * backed up by hand is not affected.
 */
public final class BackupHold {

    private static final String PREFS_NAME = "morphe_settings";
    public static final String PREF_KEY_DELAY_MINUTES = "morphe_backup_hold_delay_minutes";
    public static final String PREF_KEY_WIFI_ONLY = "morphe_backup_hold_wifi_only";
    public static final String PREF_KEY_CHARGING_ONLY = "morphe_backup_hold_charging_only";

    private static final long COLUMN_RETRY_MS = 60_000L;

    private static volatile Integer cachedDelay;
    private static volatile Boolean cachedWifiOnly, cachedChargingOnly;
    /** Verified timestamp column of local_media; empty when this Photos version has none we know. */
    private static volatile String timeColumn;
    private static volatile long lastColumnAttemptMs;

    private BackupHold() {}

    private static SharedPreferences prefs(Context context) {
        return context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE);
    }

    public static int delayMinutes(Context context) {
        Integer cached = cachedDelay;
        if (cached != null) return cached;
        if (context == null) return 0;
        int value = 0;
        try { value = BackupHoldPlanner.normalizeDelayMinutes(prefs(context).getInt(PREF_KEY_DELAY_MINUTES, 0)); } catch (Throwable ignored) {}
        cachedDelay = value;
        return value;
    }

    public static boolean isWifiOnly(Context context) {
        Boolean cached = cachedWifiOnly;
        if (cached != null) return cached;
        if (context == null) return false;
        boolean value = false;
        try { value = prefs(context).getBoolean(PREF_KEY_WIFI_ONLY, false); } catch (Throwable ignored) {}
        cachedWifiOnly = value;
        return value;
    }

    public static boolean isChargingOnly(Context context) {
        Boolean cached = cachedChargingOnly;
        if (cached != null) return cached;
        if (context == null) return false;
        boolean value = false;
        try { value = prefs(context).getBoolean(PREF_KEY_CHARGING_ONLY, false); } catch (Throwable ignored) {}
        cachedChargingOnly = value;
        return value;
    }

    public static void setDelayMinutes(Context context, int minutes) {
        int value = BackupHoldPlanner.normalizeDelayMinutes(minutes);
        cachedDelay = value;
        prefs(context).edit().putInt(PREF_KEY_DELAY_MINUTES, value).apply();
    }

    public static void setWifiOnly(Context context, boolean on) {
        cachedWifiOnly = on;
        prefs(context).edit().putBoolean(PREF_KEY_WIFI_ONLY, on).apply();
    }

    public static void setChargingOnly(Context context, boolean on) {
        cachedChargingOnly = on;
        prefs(context).edit().putBoolean(PREF_KEY_CHARGING_ONLY, on).apply();
    }

    /** Back to stock: removes all three settings. */
    public static void clearAll(Context context) {
        cachedDelay = 0;
        cachedWifiOnly = false;
        cachedChargingOnly = false;
        prefs(context).edit().remove(PREF_KEY_DELAY_MINUTES).remove(PREF_KEY_WIFI_ONLY).remove(PREF_KEY_CHARGING_ONLY).apply();
    }

    public static boolean isActive(Context context) {
        return BackupHoldPlanner.isActive(delayMinutes(context), isWifiOnly(context), isChargingOnly(context));
    }

    public static String summary(Context context) {
        return BackupHoldPlanner.summary(delayMinutes(context), isWifiOnly(context), isChargingOnly(context));
    }

    /** What blocks automatic backup at this moment, or empty. Reads state only. */
    public static String blockedReason(Context context) {
        boolean wifiOnly = isWifiOnly(context), chargingOnly = isChargingOnly(context);
        if (!wifiOnly && !chargingOnly) return "";
        return BackupHoldPlanner.blockedReason(wifiOnly, wifiOnly && FullSpeedNetworkManager.isOnWifi(context),
                chargingOnly, chargingOnly && FullSpeedNetworkManager.isCharging(context));
    }

    /**
     * Called with the finished WHERE clause of the automatic backup queue query and the name of
     * the table mapping it targets. Returns the clause unchanged when every setting is off, when
     * anything fails, or when the delay cannot be verified against this Photos version.
     */
    public static String apply(String whereClause, String tableName) {
        try {
            if (whereClause == null) return null;
            Context context = Utils.getContextOrNull();
            if (context == null || !isActive(context)) return whereClause;
            String blocked = blockedReason(context);
            if (!blocked.isEmpty()) {
                Logger.printInfo(() -> "Backup delay & guards: automatic backup held, " + blocked);
                return whereClause + BackupHoldPlanner.BLOCK_ALL;
            }
            int delay = delayMinutes(context);
            if (delay > 0 && "LOCAL_MEDIA".equals(tableName)) {
                String column = timeColumn(context);
                if (column != null && !column.isEmpty()) {
                    return whereClause + BackupHoldPlanner.delaySuffix(delay, column, System.currentTimeMillis());
                }
            }
            return whereClause;
        } catch (Throwable t) {
            return whereClause;
        }
    }

    /** True once a usable timestamp column was found; false while unknown or when there is none. */
    public static boolean isDelaySupported(Context context) {
        String column = timeColumn(context);
        return column != null && !column.isEmpty();
    }

    /**
     * The local_media timestamp column, checked once against the real database (read-only) so a
     * column this Photos version lacks is never put into the backup query. A failed check is
     * retried at most once a minute.
     */
    private static String timeColumn(Context context) {
        String known = timeColumn;
        if (known != null) return known;
        long now = System.currentTimeMillis();
        if (now - lastColumnAttemptMs < COLUMN_RETRY_MS) return null;
        lastColumnAttemptMs = now;
        try {
            StorageScanner.AccountInfo account = StorageScanner.getActiveAccount(context);
            if (account == null || account.dbPath == null) return null;
            boolean utc = false, capture = false;
            try (SQLiteDatabase db = SQLiteDatabase.openDatabase(account.dbPath, null, SQLiteDatabase.OPEN_READONLY);
                 Cursor c = db.rawQuery("PRAGMA table_info(local_media)", null)) {
                int idx = c != null ? c.getColumnIndex("name") : -1;
                if (idx < 0) return null;
                while (c.moveToNext()) {
                    String name = c.getString(idx);
                    if ("utc_timestamp".equals(name)) utc = true;
                    else if ("capture_timestamp".equals(name)) capture = true;
                }
            }
            String found = utc ? "local_media.utc_timestamp" : capture ? "local_media.capture_timestamp" : "";
            timeColumn = found;
            return found;
        } catch (Throwable t) {
            return null;
        }
    }
}
