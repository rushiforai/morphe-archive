package io.github.jordanwoodson.extension.shared;

import android.content.Context;
import android.content.res.Resources;

/** The system's screen brightness, for the players' brightness swipes, which start from it. */
public final class ScreenBrightness {
    /** The top of the brightness setting's range on this device, 0 until read. */
    private static volatile int maximum;

    private ScreenBrightness() {
    }

    /**
     * The system's brightness setting as a share of its range, 0 to 1 (0.5 when it can't be read). The setting
     * runs to 255 on stock Android, but some manufacturers' builds use a larger range (1023, 2047, 4095); read as
     * a share of 255 there, a swipe would start far above 1, jump to full brightness and never go down.
     */
    public static float system(Context context) {
        int value;
        try {
            value = android.provider.Settings.System.getInt(context.getContentResolver(),
                    android.provider.Settings.System.SCREEN_BRIGHTNESS);
        } catch (android.provider.Settings.SettingNotFoundException | RuntimeException e) {
            return 0.5f;
        }
        return Math.max(0f, Math.min(1f, value / (float) maximum()));
    }

    private static int maximum() {
        int known = maximum;
        if (known == 0) {
            known = 255;
            try {
                Resources system = Resources.getSystem();
                int id = system.getIdentifier("config_screenBrightnessSettingMaximum", "integer", "android");
                if (id != 0) known = Math.max(255, system.getInteger(id));
            } catch (RuntimeException e) {
                // Stock Android's range.
            }
            maximum = known;
        }
        return known;
    }
}
