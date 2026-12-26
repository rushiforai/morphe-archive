package app.noam.extension.bump;

import android.content.Intent;
import android.os.PowerManager;

/**
 * Bump reads the battery from the system's battery broadcast and passes it to friends. With "Hide my
 * battery" on, those reads say: the percent picked in Noam's Patches (100 unless changed), not charging,
 * battery saver off.
 */
public final class Battery {
    static final String KEY = "hide_battery";
    static final String PERCENT_KEY = "battery_percent";

    private Battery() {
    }

    static boolean hidden() {
        return Utils.getBoolean(KEY, false);
    }

    /** The percent friends see, or -1 when the text isn't a whole number from 0 to 100. */
    static int parse(String text) {
        try {
            int percent = Integer.parseInt(text.trim());
            return percent >= 0 && percent <= 100 ? percent : -1;
        } catch (NumberFormatException e) {
            return -1;
        }
    }

    static int percent() {
        int percent = parse(Utils.getString(PERCENT_KEY, "100"));
        return percent < 0 ? 100 : percent;
    }

    public static int intExtra(Intent intent, String name, int fallback) {
        if (Intent.ACTION_BATTERY_CHANGED.equals(intent.getAction()) && hidden()) {
            switch (name) {
                case "level":
                    return percent();
                case "scale":
                    return 100;
                case "plugged":
                    return 0;
            }
        }
        return intent.getIntExtra(name, fallback);
    }

    public static boolean powerSaveMode(PowerManager manager) {
        return !hidden() && manager.isPowerSaveMode();
    }
}
