package app.yair.extension.mysudo;

import android.content.Context;
import android.content.SharedPreferences;

@SuppressWarnings("unused")
public final class CrashReports {
    /** The switch in the app's Settings > Privacy. The app treats it as on until it's saved as off. */
    private static final String SWITCH = "DefaultCrashReportingRepository_CRASH_REPORTING_ENABLED_KEY";

    private CrashReports() {
    }

    /** Called at every app start, so the switch in Settings shows what really happens. */
    public static void turnOff(Context context) {
        SharedPreferences preferences = context.getSharedPreferences(
                context.getPackageName() + "_preferences", Context.MODE_PRIVATE);
        if (preferences.getBoolean(SWITCH, true)) preferences.edit().putBoolean(SWITCH, false).apply();
    }
}
