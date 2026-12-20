package dev.jason.gboardpatches.extension.websearch;

import android.content.Context;
import android.widget.Toast;

public final class GboardFloatingWebSearchRuntime {
    private GboardFloatingWebSearchRuntime() {}

    public static boolean isEnabled(Context ctx) {
        try { GboardFloatingWebSearchSettingsSnapshot s = readSnapshotOrNull(ctx); return s != null && s.isEnabled(); }
        catch (Throwable ignored) { return false; }
    }

    public static void open(Context ctx) {
        try { open(ctx, readSnapshotOrNull(ctx)); } catch (Throwable ignored) { showUnavailable(ctx); }
    }

    public static void open(Context ctx, GboardFloatingWebSearchSettingsSnapshot s) {
        try {
            if (ctx == null || s == null || !s.isEnabled()) { showUnavailable(ctx); return; }
            if (!GboardCustomTabsProviderResolver.hasBrowsableActivity(ctx, s.getStartPageUrl())) { showToast(ctx, "沒有可用的瀏覽器", "No available browser"); return; }
            if (!GboardFloatingWebSearchLauncher.open(ctx, s)) showUnavailable(ctx);
        } catch (Throwable ignored) { showUnavailable(ctx); }
    }

    static GboardFloatingWebSearchSettingsSnapshot readSnapshotOrNull(Context ctx) {
        try { return GboardFloatingWebSearchSettings.readSnapshotOrNull(GboardFloatingWebSearchSettingsStore.preferences(ctx)); }
        catch (Throwable ignored) { return null; }
    }

    static void showUnavailable(Context ctx) { showToast(ctx, "目前無法開啟懸浮網頁搜尋", "Unable to open Floating Web Search"); }

    private static void showToast(Context ctx, String zh, String en) {
        try {
            if (ctx != null) Toast.makeText(ctx, "zh".equalsIgnoreCase(java.util.Locale.getDefault().getLanguage()) ? zh : en, Toast.LENGTH_SHORT).show();
        } catch (Throwable ignored) {}
    }
}
