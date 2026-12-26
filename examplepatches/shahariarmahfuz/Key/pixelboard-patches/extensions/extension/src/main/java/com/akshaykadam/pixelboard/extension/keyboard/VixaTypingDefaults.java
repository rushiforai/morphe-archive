package com.akshaykadam.pixelboard.extension.keyboard;

import android.content.Context;
import android.content.SharedPreferences;
import android.os.Build;
import android.preference.PreferenceManager;

import com.akshaykadam.pixelboard.extension.clipboard.GboardClipboardHistorySettings;
import com.akshaykadam.pixelboard.extension.settings.GboardPatchesSettings;

/**
 * Applies Vixa Keyboard first-run-only typing and clipboard defaults without ever
 * overwriting preferences the user has already configured manually.
 */
public final class VixaTypingDefaults {

    private static final String PREF_APPLIED_KEY = "pref_vixa_first_run_defaults_v1";
    private static final String STOCK_NUMBER_ROW_KEY = "enable_number_row";
    private static final String STOCK_LONG_PRESS_DELAY_KEY = "key_long_press_delay";
    private static final String STOCK_CLIPBOARD_RETENTION_KEY = "clipboard_history_retention";

    public static final String DEFAULT_LONG_PRESS_DELAY_MS = "200";
    public static final String DEFAULT_CLIPBOARD_RETENTION =
            GboardClipboardHistorySettings.DURATION_NEVER;

    private static volatile boolean checkedThisProcess;

    private VixaTypingDefaults() {
    }

    public static void ensureFirstRunDefaults(Context context) {
        if (checkedThisProcess || context == null) {
            return;
        }
        synchronized (VixaTypingDefaults.class) {
            if (checkedThisProcess) {
                return;
            }
            try {
                SharedPreferences modPrefs = GboardPatchesSettings.preferences(context);
                if (modPrefs != null && modPrefs.getBoolean(PREF_APPLIED_KEY, false)) {
                    checkedThisProcess = true;
                    return;
                }
                SharedPreferences stockPrefs = resolveStockPreferences(context);
                if (stockPrefs != null) {
                    applyIfUnset(stockPrefs);
                }
                if (modPrefs != null) {
                    GboardClipboardHistorySettings.ensureDefaults(modPrefs);
                    modPrefs.edit().putBoolean(PREF_APPLIED_KEY, true).apply();
                }
                checkedThisProcess = true;
            } catch (Throwable ignored) {
                // Retry on next input view start if device-protected storage isn't unlocked yet.
            }
        }
    }

    /** Pure helper tested by unit tests: writes defaults only for keys that are unset. */
    public static void applyIfUnset(SharedPreferences stockPrefs) {
        if (stockPrefs == null) {
            return;
        }
        SharedPreferences.Editor editor = stockPrefs.edit();
        boolean changed = false;
        if (!stockPrefs.contains(STOCK_NUMBER_ROW_KEY)) {
            editor.putBoolean(STOCK_NUMBER_ROW_KEY, true);
            changed = true;
        }
        if (!stockPrefs.contains(STOCK_LONG_PRESS_DELAY_KEY)) {
            // Verified in Gboard 18.8.3 qzm.C:(Ljava/lang/String;I)I — stored as String.
            editor.putString(STOCK_LONG_PRESS_DELAY_KEY, DEFAULT_LONG_PRESS_DELAY_MS);
            changed = true;
        }
        if (!stockPrefs.contains(STOCK_CLIPBOARD_RETENTION_KEY)) {
            editor.putString(STOCK_CLIPBOARD_RETENTION_KEY, DEFAULT_CLIPBOARD_RETENTION);
            changed = true;
        }
        if (changed) {
            editor.apply();
        }
    }

    private static SharedPreferences resolveStockPreferences(Context context) {
        Context target = context;
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.N
                && !context.isDeviceProtectedStorage()) {
            try {
                Context de = context.createDeviceProtectedStorageContext();
                if (de != null) {
                    target = de;
                }
            } catch (Throwable ignored) {
            }
        }
        try {
            return PreferenceManager.getDefaultSharedPreferences(target);
        } catch (Throwable ignored) {
            return PreferenceManager.getDefaultSharedPreferences(context);
        }
    }

    static void resetForTests() {
        checkedThisProcess = false;
    }
}
