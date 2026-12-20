package dev.jason.gboardpatches.extension.websearch;

import android.content.Context;
import android.content.SharedPreferences;
import android.util.Log;
import dev.jason.gboardpatches.extension.settings.GboardPatchesSettings;

final class GboardFloatingWebSearchSettingsStore {
    private static final String TAG = "GboardPatches";
    private GboardFloatingWebSearchSettingsStore() {}
    static SharedPreferences preferences(Context context) { return GboardPatchesSettings.preferences(context); }
    static boolean writeEnabled(Context ctx, boolean on) { return write(ctx, e -> e.putBoolean(GboardFloatingWebSearchSettings.PREF_KEY_ENABLED, on)); }

    static boolean writeStartPageMode(Context ctx, String mode) {
        return GboardFloatingWebSearchSettings.isStartPageMode(mode) && write(ctx, e -> e.putString(GboardFloatingWebSearchSettings.PREF_KEY_START_PAGE_MODE, mode));
    }

    static boolean writeCustomStartPage(Context ctx, String rawUrl) {
        String url = rawUrl == null ? "" : rawUrl.trim();
        return GboardFloatingWebSearchSettings.isAllowedHttpsUrl(url) && write(ctx, e -> e
                .putString(GboardFloatingWebSearchSettings.PREF_KEY_CUSTOM_START_PAGE_URL, url)
                .putString(GboardFloatingWebSearchSettings.PREF_KEY_START_PAGE_MODE, GboardFloatingWebSearchSettings.START_PAGE_CUSTOM));
    }

    static boolean writeInitialHeightPercent(Context ctx, int pct) {
        return GboardFloatingWebSearchSettings.isAllowedHeightPercent(pct)
                && write(ctx, e -> e.putInt(GboardFloatingWebSearchSettings.PREF_KEY_INITIAL_HEIGHT_PERCENT, pct));
    }

    static boolean writeBrowserProvider(Context ctx, String pkg) {
        return GboardFloatingWebSearchSettings.isBrowserProviderValue(pkg)
                && write(ctx, e -> e.putString(GboardFloatingWebSearchSettings.PREF_KEY_BROWSER_PROVIDER, pkg));
    }

    private static boolean write(Context ctx, EditorMutation m) {
        if (ctx == null || m == null) return false;
        try {
            SharedPreferences.Editor ed = preferences(ctx).edit();
            m.apply(ed);
            return ed.commit();
        } catch (Throwable f) {
            try { Log.w(TAG, "Unable to write Floating Web Search setting", f); } catch (Throwable ignored) {}
            return false;
        }
    }

    private interface EditorMutation { void apply(SharedPreferences.Editor editor); }
}
