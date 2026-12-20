package dev.jason.gboardpatches.extension.settings;

import android.content.Context;
import android.content.SharedPreferences;
import android.os.Build;
import android.preference.PreferenceManager;

final class GboardRestartCrashRecoveryGuard {
    static final String STOCK_CLEAN_FLAG_KEY = "crash_recovery_enable_clean_flag";
    static final String RESTORE_MARKER_KEY = "pref_restart_restore_crash_recovery_clean_flag";
    private GboardRestartCrashRecoveryGuard() { }

    static boolean prepare(Context c) {
        try { Context l = resolveLookupContext(c); return l != null && prepare(stockPreferences(l), GboardPatchesSettings.preferences(l)); }
        catch (Throwable ignored) { return false; }
    }
    static boolean prepare(SharedPreferences stock, SharedPreferences patches) {
        if (stock == null || patches == null) return false;
        try { if (!stock.getBoolean(STOCK_CLEAN_FLAG_KEY, true)) return true; } catch (Throwable ignored) { return false; }
        try { if (!patches.edit().putBoolean(RESTORE_MARKER_KEY, true).commit()) { clearMarkerBestEffort(patches); return false; } }
        catch (Throwable ignored) { clearMarkerBestEffort(patches); return false; }
        try { if (stock.edit().putBoolean(STOCK_CLEAN_FLAG_KEY, false).commit()) return true; } catch (Throwable ignored) {}
        try { if (stock.edit().putBoolean(STOCK_CLEAN_FLAG_KEY, true).commit()) clearMarkerBestEffort(patches); } catch (Throwable ignored) {}
        return false;
    }

    static boolean restoreIfPending(Context c) {
        try { Context l = resolveLookupContext(c); return l != null && restoreIfPending(stockPreferences(l), GboardPatchesSettings.preferences(l)); }
        catch (Throwable ignored) { return false; }
    }
    static boolean restoreIfPending(SharedPreferences stock, SharedPreferences patches) {
        if (stock == null || patches == null) return false;
        try {
            if (!patches.getBoolean(RESTORE_MARKER_KEY, false)) return true;
            return stock.edit().putBoolean(STOCK_CLEAN_FLAG_KEY, true).commit() && patches.edit().remove(RESTORE_MARKER_KEY).commit();
        } catch (Throwable ignored) { return false; }
    }

    private static Context resolveLookupContext(Context c) { Context app = c == null ? null : c.getApplicationContext(); return app != null ? app : c; }
    private static void clearMarkerBestEffort(SharedPreferences p) { try { p.edit().remove(RESTORE_MARKER_KEY).commit(); } catch (Throwable ignored) {} }
    private static SharedPreferences stockPreferences(Context c) {
        Context stockContext = c;
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.N && !c.isDeviceProtectedStorage()) {
            Context dp = c.createDeviceProtectedStorageContext();
            if (dp == null) throw new IllegalStateException("Device-protected context required for Gboard crash recovery settings.");
            stockContext = dp;
        }
        return PreferenceManager.getDefaultSharedPreferences(stockContext);
    }
}
