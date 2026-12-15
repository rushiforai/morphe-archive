package app.template.extension.truecaller.glass;

import android.content.Context;
import android.content.res.Configuration;
import android.util.TypedValue;

/** dp conversion and night mode for the glass bar (stands in for the upstream Dimensions and NightMode). */
final class GlassUnits {
    private GlassUnits() {
    }

    static int dp(Context context, float value) {
        return Math.round(dpExact(context, value));
    }

    static float dpExact(Context context, float value) {
        return TypedValue.applyDimension(TypedValue.COMPLEX_UNIT_DIP, value,
                context.getResources().getDisplayMetrics());
    }

    static boolean isNight(Context context) {
        return (context.getResources().getConfiguration().uiMode & Configuration.UI_MODE_NIGHT_MASK)
                == Configuration.UI_MODE_NIGHT_YES;
    }
}
