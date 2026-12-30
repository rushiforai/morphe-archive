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

    /**
     * Turns {@code root}, already in a window of the menu's, to the menu's direction after another
     * language was picked: {@link #inMenuDirection} may have set the other one.
     */
    public static void turnToMenuDirection(android.view.View root) {
        root.setLayoutDirection(menuRtl(root.getContext()) ? android.view.View.LAYOUT_DIRECTION_RTL
                : android.view.View.LAYOUT_DIRECTION_LTR);
        root.setTextDirection(Tr.translated() && Tr.rtl() ? android.view.View.TEXT_DIRECTION_RTL
                : android.view.View.TEXT_DIRECTION_FIRST_STRONG);
    }

    /**
     * Whether the menu runs right to left: as its language does when it's translated (Arabic in an
     * English Instagram), else as the app does.
     */
    public static boolean menuRtl(Context context) {
        return Tr.translated() ? Tr.rtl() : isRtl(context);
    }

    /** {@code root}, the root of a window the menu opens, laid out in the menu's direction ({@link #menuRtl}). */
    public static <V extends android.view.View> V inMenuDirection(V root) {
        if (Tr.translated()) {
            root.setLayoutDirection(Tr.rtl() ? android.view.View.LAYOUT_DIRECTION_RTL : android.view.View.LAYOUT_DIRECTION_LTR);
            // Its sentences too: one that begins with a Latin name (Solid, navbar) would run the other way.
            if (Tr.rtl()) root.setTextDirection(android.view.View.TEXT_DIRECTION_RTL);
        }
        return root;
    }

    /**
     * {@code words} for a canvas to draw: in a menu that runs right to left they do too, also when they begin
     * with a Latin name. A canvas goes by the first letter, whatever the view's direction; the mark isn't seen.
     */
    public static String drawn(String words) {
        return Tr.translated() && Tr.rtl() ? "\u200F" + words : words;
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
