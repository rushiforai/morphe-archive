package dev.jason.gboardpatches.extension.cursortrackpad;

import android.content.SharedPreferences;
import dev.jason.gboardpatches.extension.flagsettings.GboardFlagRuntimeContext;

public final class GboardCursorTrackpadRuntime {
    private GboardCursorTrackpadRuntime() {}

    public static boolean applyBooleanPreference(String key, boolean stock) {
        return !"enable_scrub_move".equals(key) || stock ? stock : isEnabledOrStock(stock);
    }

    public static boolean applyResourceBooleanPreference(int key, boolean stock) {
        return key != 0x7f14096b || stock ? stock : isEnabledOrStock(stock);
    }

    private static boolean isEnabledOrStock(boolean stock) {
        try {
            return applyPreference(stock, GboardFlagRuntimeContext.preferencesOrNull());
        } catch (Throwable ignored) {
            return stock;
        }
    }

    static boolean applyPreference(boolean stock, SharedPreferences prefs) {
        return prefs == null ? stock : stock || GboardCursorTrackpadSettings.readEnabled(prefs);
    }

    public static Object applyOverriddenFlagValue(String flagName, Object stockResult) {
        try {
            if (!(GboardCursorTrackpadPolicy.FREE_CURSOR_FLAG.equals(flagName)
                    || GboardCursorTrackpadPolicy.FREE_CURSOR_LOCK_MODE_FLAG.equals(flagName))
                    || !Boolean.FALSE.equals(stockResult)) {
                return stockResult;
            }
            SharedPreferences prefs = GboardFlagRuntimeContext.preferencesOrNull();
            return prefs == null ? stockResult : applyOverriddenFlagValue(flagName, stockResult, prefs);
        } catch (Throwable ignored) {
            return stockResult;
        }
    }

    static Object applyOverriddenFlagValue(String flagName, Object stockResult, SharedPreferences prefs) {
        return GboardCursorTrackpadPolicy.maybeForceFlag(flagName, stockResult, GboardCursorTrackpadSettings.readEnabled(prefs));
    }
}
