package app.template.extension.sofascore;

import android.content.Context;
import android.text.format.DateFormat;

import app.template.extension.hevalcontrols.HevalSettings;

/**
 * Runtime hook of "24-hour time": every app call to DateFormat.is24HourFormat(Context) goes through
 * here. True while the switch is on, the framework answer otherwise or on any error.
 */
@SuppressWarnings("unused")
public final class HourFormat {

    private static final String FEATURE = "sofascore.time_24_hour";

    private HourFormat() { }

    public static boolean is24HourFormat(Context context) {
        try {
            if (HevalSettings.isEnabled(FEATURE)) return true;
        } catch (Throwable failure) {
            // Stock below.
        }
        return DateFormat.is24HourFormat(context);
    }
}
