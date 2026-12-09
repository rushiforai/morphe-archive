package app.template.extension.zalo.backup;

import android.content.Context;

import app.template.extension.zalo.buglog.NezumiLog;
import app.template.extension.zalo.buglog.Patch;
import app.template.extension.zalo.settings.NezumiPrefs;
import app.template.extension.zalo.shared.ZaloEnv;

/**
 * "Auto-backup frequency" option. The Backup frequency patch passes the interval Zalo just read to
 * {@link #dbInterval} (chat database backup check) and {@link #mediaInterval} (Drive media part of a
 * backup session), right before Zalo compares it with the time since the last backup. Both values are
 * milliseconds. With "Zalo default" the server value is returned unchanged; otherwise the shorter of
 * the server value and the chosen interval is used, so the option can only make backups more frequent.
 * Every other backup condition (backup switched on, Wi-Fi only, battery, server back-off) still applies.
 */
public final class BackupFrequency {
    private static final String TAG = "BackupFrequency";

    /** Selectable intervals in hours; 0 is "Zalo default" (no override). */
    public static final int[] CHOICES = { 0, 1, 2, 6, 12 };

    public static final int DEFAULT = 0;

    private static final long HOUR_MS = 60L * 60L * 1000L;

    /** Last server/result pair logged per hook, so the 5-minute re-check does not repeat the same line. */
    private static volatile long lastDbLogged = Long.MIN_VALUE;
    private static volatile long lastMediaLogged = Long.MIN_VALUE;

    private BackupFrequency() { }

    /** Stored choice in hours; anything that is not one of {@link #CHOICES} counts as Zalo default. */
    public static int current(Context context) {
        int hours = NezumiPrefs.integer(context, NezumiPrefs.BACKUP_FREQUENCY_HOURS, DEFAULT);
        for (int choice : CHOICES) {
            if (choice == hours) return hours;
        }
        return DEFAULT;
    }

    public static void set(Context context, int hours) {
        NezumiPrefs.of(context).edit().putInt(NezumiPrefs.BACKUP_FREQUENCY_HOURS, hours).apply();
        NezumiLog.i(Patch.BACKUP_FREQUENCY, TAG, "setting backup_frequency_hours=" + hours);
    }

    public static String label(int hours, boolean vietnamese) {
        switch (hours) {
            case 0: return vietnamese ? "Mặc định của Zalo" : "Zalo default";
            case 1: return vietnamese ? "Mỗi 1 giờ" : "Every hour";
            default: return vietnamese ? "Mỗi " + hours + " giờ" : "Every " + hours + " hours";
        }
    }

    /** Chat database backup interval (ms), from the SERVER_CONFIG_SYNC_MESSAGE_INTERVAL_ pref. */
    public static long dbInterval(long serverMs) {
        long result = clamp(serverMs);
        if (result != serverMs) {
            long key = serverMs * 31 + result;
            if (key != lastDbLogged) {
                lastDbLogged = key;
                NezumiLog.i(Patch.BACKUP_FREQUENCY, TAG, "db interval " + serverMs + " ms -> " + result + " ms");
            }
        }
        return result;
    }

    /** Drive media backup interval (ms), server auto_interval seconds already multiplied by 1000. */
    public static long mediaInterval(long serverMs) {
        long result = clamp(serverMs);
        if (result != serverMs) {
            long key = serverMs * 31 + result;
            if (key != lastMediaLogged) {
                lastMediaLogged = key;
                NezumiLog.i(Patch.BACKUP_FREQUENCY, TAG, "media interval " + serverMs + " ms -> " + result + " ms");
            }
        }
        return result;
    }

    private static long clamp(long serverMs) {
        try {
            Context context = ZaloEnv.appContext(Patch.BACKUP_FREQUENCY);
            if (context == null) return serverMs;
            int hours = current(context);
            if (hours <= 0) return serverMs;
            return Math.min(serverMs, hours * HOUR_MS);
        } catch (RuntimeException | LinkageError failure) {
            NezumiLog.swallowedOnce(Patch.BACKUP_FREQUENCY, TAG, "interval override failed, using Zalo's", failure);
            return serverMs;
        }
    }
}
