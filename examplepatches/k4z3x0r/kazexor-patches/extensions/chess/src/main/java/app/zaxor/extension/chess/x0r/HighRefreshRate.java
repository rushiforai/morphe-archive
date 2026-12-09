package app.zaxor.extension.chess.x0r;

import android.app.Activity;
import android.content.SharedPreferences;
import android.os.Build;
import android.view.Display;
import android.view.Window;
import android.view.WindowManager;

import app.zaxor.extension.chess.Features;
import app.zaxor.extension.chess.Utils;

/**
 * Unlocks 90Hz / 120Hz / 144Hz display refresh rates for ultra-smooth piece dragging & animations.
 */
public final class HighRefreshRate {
    public static final String PREF_TARGET_HZ = "x0r_target_hz";
    public static final int[] PRESETS = {0, 60, 90, 120, 144}; // 0 = Max hardware Hz

    private HighRefreshRate() {}

    public static boolean enabled() {
        return Features.highRefreshRatePatched() && Features.isEnabled(Features.HIGH_REFRESH_RATE);
    }

    public static int targetHz() {
        SharedPreferences p = Features.preferences();
        return p == null ? 0 : p.getInt(PREF_TARGET_HZ, 0);
    }

    public static void setTargetHz(int hz) {
        SharedPreferences p = Features.preferences();
        if (p != null) p.edit().putInt(PREF_TARGET_HZ, hz).apply();
        apply(Utils.topActivity());
    }

    public static void apply(Activity activity) {
        if (activity == null || !Features.highRefreshRatePatched()) return;
        Window window = activity.getWindow();
        if (window == null) return;
        WindowManager.LayoutParams lp = window.getAttributes();
        if (!enabled()) {
            if (lp.preferredDisplayModeId != 0 || lp.preferredRefreshRate != 0f) {
                lp.preferredDisplayModeId = 0;
                lp.preferredRefreshRate = 0f;
                window.setAttributes(lp);
            }
            return;
        }
        Display display = getDisplay(activity);
        if (display == null) return;
        Display.Mode[] modes = display.getSupportedModes();
        if (modes == null || modes.length == 0) return;

        Display.Mode current = display.getMode();
        int curW = current.getPhysicalWidth();
        int curH = current.getPhysicalHeight();
        int wanted = targetHz();

        Display.Mode best = current;
        for (Display.Mode m : modes) {
            if (m.getPhysicalWidth() != curW || m.getPhysicalHeight() != curH) continue;
            if (wanted == 0) {
                if (m.getRefreshRate() > best.getRefreshRate()) best = m;
            } else {
                float diffM = Math.abs(m.getRefreshRate() - wanted);
                float diffB = Math.abs(best.getRefreshRate() - wanted);
                if (diffM < diffB) best = m;
            }
        }
        if (lp.preferredDisplayModeId != best.getModeId() || lp.preferredRefreshRate != best.getRefreshRate()) {
            lp.preferredDisplayModeId = best.getModeId();
            lp.preferredRefreshRate = best.getRefreshRate();
            window.setAttributes(lp);
        }
    }

    @SuppressWarnings("deprecation")
    private static Display getDisplay(Activity activity) {
        if (Build.VERSION.SDK_INT >= 30) {
            try {
                Display d = Api30.getDisplay(activity);
                if (d != null) return d;
            } catch (Throwable ignored) {}
        }
        WindowManager wm = activity.getWindowManager();
        return wm == null ? null : wm.getDefaultDisplay();
    }

    private static final class Api30 {
        static Display getDisplay(Activity activity) {
            return activity.getDisplay();
        }
    }
}
