package fr.josselinonduty.snapchat.tools;

import android.content.Context;
import android.util.Log;

import java.io.File;

import fr.josselinonduty.snapchat.Prefs;

/**
 * One-time repair for dev191: earlier builds allowed a dark/AMOLED app-theme preset plus Snapchat's
 * internal appearance override to turn every surface black (including the panel, Valdi host and
 * injected profile rows). Clear those forced-dark look keys once, delete Snapchat's bootstrap theme
 * file, and let the appearance controller restore Light Yellow on the next launch.
 */
public final class LookRepair {
    private static final String TAG = "ChapChapLookRepair";
    private static final String KEY_DONE = "chapchap_look_repair_191_done";
    private static final String KEY_RESTORE_LIGHT_PENDING = "chapchap_look_repair_191_light_pending";

    private LookRepair() {}

    public static void applyIfNeeded(Context context) {
        if (context == null) return;
        try {
            if (Prefs.getBool(KEY_DONE, false)) return;
            Prefs.setInt(Prefs.APP_THEME, 0);
            Prefs.setInt(Prefs.APP_NIGHT_MODE, 0);
            Prefs.setInt(Prefs.BOOTSTRAP_APPEARANCE, 0);
            Prefs.setInt(Prefs.GLOBAL_TINT, 0);
            Prefs.setInt(Prefs.GLOBAL_FILTER, 0);
            Prefs.setInt(Prefs.WINDOW_BG, 0);
            Prefs.setInt(Prefs.WINDOW_CHROME, 0);
            Prefs.setBool(Prefs.CUSTOM_THEME_ON, false);
            Prefs.setInt(Prefs.THEME_MODE, 0); // light custom UI to match restored Snapchat look
            boolean deleted = false;
            try {
                Context app = context.getApplicationContext() != null ? context.getApplicationContext() : context;
                File f = new File(new File(app.getFilesDir(), "client-bootstrap"), "appearancestartupconfig");
                if (f.exists()) deleted = f.delete();
            } catch (Throwable ignored) {
            }
            Prefs.setBool(Prefs.BOOTSTRAP_WRITTEN, false);
            Prefs.setBool(KEY_RESTORE_LIGHT_PENDING, true);
            Prefs.setBool(KEY_DONE, true);
            Log.i(TAG, "reset forced-dark look prefs; bootstrap file removed=" + deleted
                    + "; will restore Snapchat Light Yellow appearance");
        } catch (Throwable t) {
            Log.w(TAG, "look repair failed: " + t);
        }
    }

    public static boolean isRestoreLightPending() {
        try {
            return Prefs.getBool(KEY_RESTORE_LIGHT_PENDING, false);
        } catch (Throwable t) {
            return false;
        }
    }

    public static void clearRestoreLightPending() {
        try {
            Prefs.setBool(KEY_RESTORE_LIGHT_PENDING, false);
        } catch (Throwable ignored) {
        }
    }
}
