package app.template.extension.truecaller.glass;

import android.content.Context;
import android.content.res.Configuration;
import android.os.Build;
import android.util.TypedValue;

/** dp conversion and night mode for the glass bar (stands in for the upstream Dimensions and NightMode). */
final class GlassUnits {
    /** JVM unit tests only: the Android version they run as when set (the JVM itself reports 0). */
    static int testSdk;

    private GlassUnits() {
    }

    static int dp(Context context, float value) {
        return Math.round(dpExact(context, value));
    }

    static float dpExact(Context context, float value) {
        return TypedValue.applyDimension(TypedValue.COMPLEX_UNIT_DIP, value,
                context.getResources().getDisplayMetrics());
    }

    /** Whether the bar is drawn solid because this Android has no blur (GlassConfig.drawsSolid). */
    static boolean drawsSolid() {
        return GlassConfig.drawsSolid(testSdk != 0 ? testSdk : Build.VERSION.SDK_INT);
    }

    static boolean isNight(Context context) {
        return (context.getResources().getConfiguration().uiMode & Configuration.UI_MODE_NIGHT_MASK)
                == Configuration.UI_MODE_NIGHT_YES;
    }
}
