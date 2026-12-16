package dev.vtsal.blinkitlit.extension;

import android.app.Activity;
import android.app.Application;
import android.os.Build;
import android.view.Display;
import android.view.Window;
import android.view.WindowManager;

public final class RefreshPreference {
    private static boolean installed;
    private RefreshPreference() {}
    public static void install(Application app) {
        if (installed || Build.VERSION.SDK_INT < 23) return;
        installed = true;
        app.registerActivityLifecycleCallbacks(new ResumeCallback() {
            @Override public void onActivityResumed(Activity a) {
                try {
                    if (a.getWindow() != null) {
                        a.getWindow().getDecorView().post(() -> apply(a));
                    }
                } catch (RuntimeException ignored) {}
            }
        });
    }
    public static boolean isEnabled(Activity a) {
        return a.getSharedPreferences("blinkit_community_settings", 0).getBoolean("prefer_high_refresh", true);
    }
    public static void setEnabled(Activity a, boolean enabled) {
        a.getSharedPreferences("blinkit_community_settings", 0).edit().putBoolean("prefer_high_refresh", enabled).apply();
        apply(a);
    }
    private static void apply(Activity a) {
        try {
            if (a.isFinishing() || a.isDestroyed()) return;
            Window w = a.getWindow();
            Display display = a.getWindowManager().getDefaultDisplay();
            if (w == null || display == null) return;
            if (!isEnabled(a)) {
                WindowManager.LayoutParams params = w.getAttributes();
                if (params.preferredDisplayModeId != 0 || params.preferredRefreshRate != 0f) {
                    params.preferredDisplayModeId = 0;
                    params.preferredRefreshRate = 0f;
                    w.setAttributes(params);
                }
                return;
            }
            Display.Mode current = display.getMode();
            Display.Mode best = null;
            for (Display.Mode mode : display.getSupportedModes()) {
                if (mode.getPhysicalWidth() != current.getPhysicalWidth() ||
                    mode.getPhysicalHeight() != current.getPhysicalHeight()) continue;
                float rate = mode.getRefreshRate();
                if (rate > 120.5f || rate <= 60.5f) continue;
                if (best == null || rate > best.getRefreshRate()) best = mode;
            }
            if (best == null) return;
            WindowManager.LayoutParams params = w.getAttributes();
            if (params.preferredDisplayModeId == best.getModeId() &&
                params.preferredRefreshRate == best.getRefreshRate()) return;
            params.preferredDisplayModeId = best.getModeId();
            params.preferredRefreshRate = best.getRefreshRate();
            w.setAttributes(params);
        } catch (RuntimeException ignored) {
            // A vendor may reject the preference; preserve ordinary display behavior.
        }
    }
}
