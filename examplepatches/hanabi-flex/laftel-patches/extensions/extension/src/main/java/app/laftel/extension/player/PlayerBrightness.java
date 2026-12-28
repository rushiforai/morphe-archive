package app.laftel.extension.player;

import android.app.Activity;
import android.content.Context;
import android.content.SharedPreferences;
import android.content.res.Resources;
import android.os.Build;
import android.provider.Settings;
import android.view.Window;
import android.view.WindowManager;

import java.lang.ref.WeakReference;

import app.laftel.extension.settings.PatchSettings;
import app.laftel.extension.shared.Utils;

/**
 * The screen brightness of the full screen player, shared by the brightness gesture
 * ({@link SwipeControls}) and the auto brightness switch ({@link AutoBrightness}).
 *
 * <p>The app may not write the system setting (no WRITE_SETTINGS), so a fixed brightness is the
 * activity window's {@code screenBrightness}; "auto" removes it and the screen follows the device
 * again. It is set only while a full screen player is on screen and not in picture-in-picture
 * ({@link LevelOverlay} decides that): the same window shows the rest of the app. Nothing in the
 * app sets this attribute.
 *
 * <p>With the auto brightness patch the state and the value are saved. Without it there is no
 * switch to go back, so a swipe's brightness lasts until full screen ends. Main thread only.
 * Evidence: docs/analysis/findings/2026-12-27-swipe-controls.md.
 */
final class PlayerBrightness {

    private static final String PREF_AUTO = "player.auto_brightness";
    private static final String PREF_PERCENT = "player.brightness";
    private static final float DEFAULT_PERCENT = 50f;

    private static boolean loaded;
    private static boolean auto = true;
    /** The fixed brightness on the slider's scale, 0..100. */
    private static float percent = DEFAULT_PERCENT;
    /** The window that has our brightness, or null. */
    private static WeakReference<Window> applied = new WeakReference<>(null);

    private PlayerBrightness() {
    }

    private static void load() {
        if (loaded) return;
        SharedPreferences prefs = PatchSettings.prefs();
        if (prefs == null) return;
        loaded = true;
        if (!AutoBrightness.isAvailable()) return;
        auto = prefs.getBoolean(PREF_AUTO, true);
        percent = clamp(prefs.getFloat(PREF_PERCENT, DEFAULT_PERCENT));
    }

    /** Whether the player follows the device's brightness. */
    static boolean isAuto() {
        load();
        return auto;
    }

    /** The brightness now, 0..100: the fixed one, or the device's. */
    static float currentPercent(Context context) {
        return isAuto() ? devicePercent(context) : percent;
    }

    /** Turns following the device on, or off at the brightness of the moment. False if not saved. */
    static boolean setAuto(Context context, boolean on) {
        if (isAuto() == on) return true;
        float value = on ? percent : devicePercent(context);
        SharedPreferences prefs = PatchSettings.prefs();
        if (prefs == null) return false;
        if (!prefs.edit().putBoolean(PREF_AUTO, on).putFloat(PREF_PERCENT, value).commit()) {
            // commit() changes the in-memory value even when the write fails; keep the old one.
            prefs.edit().putBoolean(PREF_AUTO, !on).putFloat(PREF_PERCENT, percent).apply();
            return false;
        }
        auto = on;
        percent = value;
        Utils.logInfo("Auto brightness " + (on ? "on" : "off at " + Math.round(value) + "%"));
        LevelOverlay.updateAll();
        AutoBrightness.refreshSwitches();
        return true;
    }

    /** A swipe set this brightness; it is fixed from now on. {@link #save} when the finger lifts. */
    static void swipeTo(Activity activity, float value) {
        boolean wasAuto = isAuto();
        auto = false;
        percent = clamp(value);
        apply(activity, true, false);
        if (wasAuto) AutoBrightness.refreshSwitches();
    }

    static void save() {
        SharedPreferences prefs = PatchSettings.prefs();
        if (prefs == null || !AutoBrightness.isAvailable()) return;
        prefs.edit().putBoolean(PREF_AUTO, auto).putFloat(PREF_PERCENT, percent).apply();
    }

    /**
     * Sets or removes the window's brightness.
     *
     * @param active a full screen player is on screen
     * @param ended  full screen is over (not only covered by picture-in-picture)
     */
    static void apply(Activity activity, boolean active, boolean ended) {
        if (activity == null) return;
        if (ended && !AutoBrightness.isAvailable()) auto = true;
        Window window = activity.getWindow();
        if (window == null) return;
        boolean fixed = active && !isAuto();
        if (!fixed && applied.get() != window) return; // Nothing of ours to remove.
        float wanted = fixed ? toWindow(percent) : WindowManager.LayoutParams.BRIGHTNESS_OVERRIDE_NONE;
        WindowManager.LayoutParams params = window.getAttributes();
        if (params.screenBrightness != wanted) {
            params.screenBrightness = wanted;
            window.setAttributes(params);
        }
        applied = new WeakReference<>(fixed ? window : null);
    }

    // ---- scale ----

    /**
     * The device's brightness on the slider's scale. In adaptive mode the system keeps this setting
     * at the level it chose (Android 9+). Before that it is the manual level, which says nothing
     * about the screen in adaptive mode: the last fixed value is used then.
     */
    private static float devicePercent(Context context) {
        if (Build.VERSION.SDK_INT < 28 && Settings.System.getInt(context.getContentResolver(),
                Settings.System.SCREEN_BRIGHTNESS_MODE, 0) == Settings.System.SCREEN_BRIGHTNESS_MODE_AUTOMATIC) {
            return percent;
        }
        int value = Settings.System.getInt(context.getContentResolver(), Settings.System.SCREEN_BRIGHTNESS, -1);
        if (value < 0) return DEFAULT_PERCENT;
        return fromWindow(value / (float) Math.max(value, deviceMaximum()));
    }

    /** 255, unless the device maker uses a finer scale. */
    private static int deviceMaximum() {
        try {
            Resources system = Resources.getSystem();
            int id = system.getIdentifier("config_screenBrightnessSettingMaximum", "integer", "android");
            int value = id == 0 ? 0 : system.getInteger(id);
            if (value > 0) return value;
        } catch (Resources.NotFoundException ex) {
            Utils.logDebug("Brightness: no maximum on this device");
        }
        return 255;
    }

    // Android's slider has not been linear since 9: it uses the hybrid log-gamma curve
    // (SettingsLib BrightnessUtils), so the percent here matches the system slider there.
    private static final float R = 0.5f;
    private static final float A = 0.17883277f;
    private static final float B = 0.28466892f;
    private static final float C = 0.55991073f;

    /** Never fully dark (some screens turn off at 0). */
    private static final float DARKEST = 1 / 255f;

    static float toWindow(float slider) {
        float x = clamp(slider) / 100f;
        float light = x;
        if (Build.VERSION.SDK_INT >= 28) {
            double curved = x <= R ? (x / R) * (x / R) : Math.exp((x - C) / A) + B;
            light = (float) Math.min(1, curved / 12);
        }
        return DARKEST + light * (1 - DARKEST);
    }

    static float fromWindow(float window) {
        float light = Math.max(0f, Math.min(1f, (window - DARKEST) / (1 - DARKEST)));
        if (Build.VERSION.SDK_INT < 28) return light * 100f;
        double curved = light * 12;
        double x = curved <= 1 ? Math.sqrt(curved) * R : A * Math.log(curved - B) + C;
        return clamp((float) (x * 100));
    }

    private static float clamp(float value) {
        return Math.max(0f, Math.min(100f, value));
    }
}
