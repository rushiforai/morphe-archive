package org.ungoogled.ui;

import android.app.Activity;
import android.content.Context;
import android.os.Build;
import android.view.View;
import android.view.Window;
import android.view.WindowInsetsController;
import java.util.concurrent.ConcurrentHashMap;

/** Maps resource IDs populated dynamically at patch time by MapsResources.setExtensionResourceIds(), plus runtime safe fallbacks.
 *  IMPORTANT: Keep this class free of any static initializer (<clinit>) because MapsResources synthesizes <clinit> at patch time. */
@SuppressWarnings("unused")
public final class Res {
    private static final class CacheHolder {
        static final ConcurrentHashMap<String, Integer> MAP = new ConcurrentHashMap<>();
    }

    private Res() {}

    public static int id_nav_sheet;
    public static int id_header;
    public static int id_media_app_remote_control;
    public static int string_MINIMIZE_MEDIA_REMOTE_CONTROL_CONTENT_DESCRIPTION;
    public static int string_EXPAND_MEDIA_REMOTE_CONTROL_CONTENT_DESCRIPTION;
    public static int string_MEDIA_BROWSE;
    public static int plurals_REVIEW_COUNT_SHORT;

    /** Resolves a Maps resource ID dynamically by name across versions, caching the result with safe fallback. */
    public static int resolve(Context ctx, String name, String type, int fallback) {
        if (ctx == null || name == null || type == null) return fallback;
        String key = type + "/" + name;
        Integer cached = CacheHolder.MAP.get(key);
        if (cached != null) return cached != 0 ? cached : fallback;
        int found = 0;
        try {
            found = ctx.getResources().getIdentifier(name, type, ctx.getPackageName());
        } catch (Throwable ignored) {}
        CacheHolder.MAP.put(key, found);
        return found != 0 ? found : fallback;
    }

    /** Ensures status and navigation bar icons stay crisp in both Light and Dark/AMOLED themes. */
    @SuppressWarnings("deprecation")
    public static void applySystemBarAppearance(Activity activity, boolean dark) {
        if (activity == null) return;
        Window w = activity.getWindow();
        if (w == null) return;
        try {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
                WindowInsetsController c = w.getInsetsController();
                if (c != null) {
                    int mask = WindowInsetsController.APPEARANCE_LIGHT_STATUS_BARS
                            | WindowInsetsController.APPEARANCE_LIGHT_NAVIGATION_BARS;
                    c.setSystemBarsAppearance(dark ? 0 : mask, mask);
                }
            } else {
                View decor = w.getDecorView();
                int flags = decor.getSystemUiVisibility();
                if (dark) {
                    flags &= ~(View.SYSTEM_UI_FLAG_LIGHT_STATUS_BAR | View.SYSTEM_UI_FLAG_LIGHT_NAVIGATION_BAR);
                } else {
                    flags |= View.SYSTEM_UI_FLAG_LIGHT_STATUS_BAR | View.SYSTEM_UI_FLAG_LIGHT_NAVIGATION_BAR;
                }
                decor.setSystemUiVisibility(flags);
            }
        } catch (Throwable ignored) {}
    }
}
