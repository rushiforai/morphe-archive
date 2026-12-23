package app.ra1nify.f4t.extension.twitter;

import android.content.Context;

/** Central dp conversion; compact mode maps the Harpy spacing tokens down. */
final class HarpySpacing {
    static volatile boolean compact;

    private HarpySpacing() {
    }

    static int dp(Context context, float value) {
        float mapped = value;
        if (compact) {
            if (value == 16f) mapped = 12f;
            else if (value == 8f) mapped = 6f;
            else if (value == 32f) mapped = 24f;
            else if (value == 4f) mapped = 3f;
        }
        return Math.round(mapped * context.getResources().getDisplayMetrics().density);
    }
}
