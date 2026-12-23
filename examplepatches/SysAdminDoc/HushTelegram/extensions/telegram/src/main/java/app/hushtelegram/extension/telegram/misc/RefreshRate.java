/*
 * Copyright 2026 HushTelegram contributors
 * https://github.com/SysAdminDoc/HushTelegram
 */
package app.hushtelegram.extension.telegram.misc;

import android.app.Activity;
import android.os.Build;
import android.view.Display;
import android.view.Window;
import android.view.WindowManager;

import app.hushtelegram.extension.shared.Utils;
import app.hushtelegram.extension.shared.diagnostics.HookStatus;
import app.hushtelegram.extension.telegram.settings.FamilyNames;
import app.hushtelegram.extension.telegram.settings.PatchFamily;
import app.hushtelegram.extension.telegram.settings.Settings;

/**
 * Telegram asks every popup and, after a rotation, its main window for the screen's top refresh
 * rate. With the switch on, those asks are capped at 60 Hz, and every Telegram screen asks for the
 * screen's 60 Hz mode as it opens, since a window that asks for nothing lets the phone run at its
 * top rate. Telegram keeps its own reading of the top rate, which it also uses to rate the phone.
 */
public final class RefreshRate {
    private RefreshRate() {}

    static final float LIMIT = 60f;
    /** A mode a hair over 60, like 60.000004, still counts. */
    private static final float SLACK = 0.5f;

    /** The 60 Hz rate this screen reports, once a window found it. */
    private static volatile float chosen = LIMIT;

    /** Read where Telegram asks a window for the screen's top refresh rate. */
    public static float rate(float stock) {
        HookStatus.invoked(FamilyNames.ALLOW_CHAT_BLUR);
        try {
            if (!on()) return stock;
            float cap = chosen;
            return stock > cap ? cap : stock;
        } catch (Throwable failure) {
            HookStatus.threw(FamilyNames.ALLOW_CHAT_BLUR, "60 Hz limit", failure);
            return stock;
        }
    }

    /** Called as each Telegram screen is created, before it draws anything. */
    public static void limit(Activity activity) {
        if (activity == null) return;
        try {
            if (!PatchFamily.Capability.LIMIT_60_HZ.installed() || !on()) return;
            Window window = activity.getWindow();
            if (window != null) limitFrom(window, display(activity));
        } catch (Throwable failure) {
            HookStatus.threw(FamilyNames.ALLOW_CHAT_BLUR, "60 Hz limit", failure);
        }
    }

    @SuppressWarnings("deprecation") // getDefaultDisplay is the only way before Android 11.
    private static Display display(Activity activity) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) return activity.getDisplay();
        return activity.getWindowManager().getDefaultDisplay();
    }

    /** Asks for the screen's fastest mode at or under 60 Hz that keeps the current resolution. */
    static void limitFrom(Window window, Display display) {
        WindowManager.LayoutParams params = window.getAttributes();
        Display.Mode mode = display == null ? null : sixtyHertz(display.getMode(), display.getSupportedModes());
        if (mode != null) {
            params.preferredDisplayModeId = mode.getModeId();
            chosen = mode.getRefreshRate();
        }
        params.preferredRefreshRate = chosen;
        window.setAttributes(params);
    }

    static Display.Mode sixtyHertz(Display.Mode current, Display.Mode[] modes) {
        Display.Mode best = null;
        for (Display.Mode mode : modes) {
            if (mode.getPhysicalWidth() != current.getPhysicalWidth()
                    || mode.getPhysicalHeight() != current.getPhysicalHeight()) continue;
            float hz = mode.getRefreshRate();
            if (hz > LIMIT + SLACK) continue;
            if (best == null || hz > best.getRefreshRate()) best = mode;
        }
        return best;
    }

    private static boolean on() {
        return Utils.settingsReady() && Settings.LIMIT_60_HZ.get();
    }

    /** Puts the remembered rate back to 60 between tests. */
    static void forgetForTests() {
        chosen = LIMIT;
    }
}
