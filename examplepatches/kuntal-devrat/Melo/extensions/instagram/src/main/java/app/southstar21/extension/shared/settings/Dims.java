package app.southstar21.extension.shared.settings;

import android.content.Context;

/** Density helpers: one place for how dp turns into pixels, so every screen rounds the same way. */
public final class Dims {
    private Dims() {
    }

    /** The screen's density, as it is in {@code context}. */
    public static float density(Context context) {
        return context.getResources().getDisplayMetrics().density;
    }

    /** {@code value} dp in whole pixels at {@code density}. */
    public static int dp(float density, float value) {
        return Math.round(value * density);
    }

    /** {@code value} dp in whole pixels on {@code context}'s screen. */
    public static int dp(Context context, float value) {
        return dp(density(context), value);
    }

    /** Whether the app's layout runs right to left, as in Arabic or Hebrew; known before a view is attached. */
    public static boolean isRtl(Context context) {
        if (context instanceof android.app.Activity) {
            android.view.Window window = ((android.app.Activity) context).getWindow();
            android.view.View decor = window != null ? window.peekDecorView() : null;
            if (decor != null) return isRtl(decor);
        }
        return context.getResources().getConfiguration().getLayoutDirection() == android.view.View.LAYOUT_DIRECTION_RTL;
    }

    /** Whether {@code view} is laid out right to left, as in Arabic or Hebrew. */
    public static boolean isRtl(android.view.View view) {
        return view.getLayoutDirection() == android.view.View.LAYOUT_DIRECTION_RTL;
    }

    /** A hairline in pixels: three quarters of a dp, never under one pixel. */
    public static int hairline(float density) {
        return Math.max(1, Math.round(density * 0.75f));
    }
}
