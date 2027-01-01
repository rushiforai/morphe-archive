package app.laftel.extension.shared;

import android.app.Activity;
import android.graphics.Color;
import android.widget.EditText;

import app.laftel.extension.settings.PatchSettings;

/**
 * Colors of the patch windows that float over the app's own pages while the user types (the comment
 * tools, the Title clipboard): bright in Laftel's light theme, dark in its dark theme. What lies on a
 * video (the full screen chat, the bookmark button) stays dark.
 */
public final class WindowTheme {

    private WindowTheme() {
    }

    /**
     * Whether the page with this input is dark. The app gives all of its comment and post inputs the
     * theme's text color (themedColor.foreground1), and a page that is dark in the light theme too would
     * tell it here; the activity's theme is for an input without a clear color.
     */
    public static boolean isDark(EditText input, Activity activity) {
        int color = input.getCurrentTextColor();
        if (Color.alpha(color) > 0x80) return isBright(color);
        return activity == null || PatchSettings.isDarkTheme(activity);
    }

    /** Whether a color is nearer to white than to black. */
    public static boolean isBright(int color) {
        return 0.299 * Color.red(color) + 0.587 * Color.green(color) + 0.114 * Color.blue(color) > 127.5;
    }

    public static int panel(boolean dark) {
        return dark ? 0xF2202020 : 0xF7FFFFFF;
    }

    /** The line around a window: a bright one is hard to tell from the page without it. */
    public static int border(boolean dark) {
        return dark ? 0x33FFFFFF : 0x33000000;
    }

    public static int divider(boolean dark) {
        return dark ? 0x1FFFFFFF : 0x1A000000;
    }

    public static int text(boolean dark) {
        return dark ? 0xFFFFFFFF : 0xFF121212;
    }

    /** The name in a window's bar. */
    public static int title(boolean dark) {
        return dark ? 0xB3FFFFFF : 0xB3121212;
    }

    /** Hints and counts. */
    public static int hint(boolean dark) {
        return dark ? 0xFFABABAB : 0xFF6B6B6B;
    }

    /** The bar's buttons. */
    public static int icon(boolean dark) {
        return dark ? 0xCCFFFFFF : 0xCC121212;
    }

    /** The ✕ of a row and other marks that stay in the background. */
    public static int faint(boolean dark) {
        return dark ? 0x99FFFFFF : 0x99121212;
    }

    /** A chip or button that is not the chosen one; its text is {@link #text}. */
    public static int chip(boolean dark) {
        return dark ? 0xFF454545 : 0xFFEBEBEB;
    }

    public static int ripple(boolean dark) {
        return dark ? 0x40FFFFFF : 0x1F000000;
    }
}
