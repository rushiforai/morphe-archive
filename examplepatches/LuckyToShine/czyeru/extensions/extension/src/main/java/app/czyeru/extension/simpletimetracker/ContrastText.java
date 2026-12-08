package app.czyeru.extension.simpletimetracker;

import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import java.util.Map;
import java.util.WeakHashMap;

/**
 * Picks black text on activity cards that are too bright for the app's white text.
 * Views are only touched on the main thread, so plain WeakHashMaps are enough.
 */
@SuppressWarnings("unused")
public final class ContrastText {
    /** White text drops below 3:1 contrast (WCAG large-text minimum) above this relative luminance. */
    static final double LIGHT_LUMINANCE = 0.3;

    private static final Map<View, Boolean> LIGHT_CARDS = new WeakHashMap<>();
    private static final Map<View, Integer> ICON_COLORS = new WeakHashMap<>();
    private static final Map<TextView, Integer> TEXT_COLORS = new WeakHashMap<>();

    private ContrastText() {
    }

    static boolean isLight(int color) {
        double luminance = 0.2126 * linear(color >> 16) + 0.7152 * linear(color >> 8) + 0.0722 * linear(color);
        return luminance > LIGHT_LUMINANCE;
    }

    private static double linear(int channel) {
        double c = (channel & 0xFF) / 255.0;
        return c <= 0.03928 ? c / 12.92 : Math.pow((c + 0.055) / 1.055, 2.4);
    }

    /** Black with the original alpha, so secondary text keeps its transparency. */
    private static int black(int color) {
        return color & 0xFF000000;
    }

    public static void setCardColor(View card, int color) {
        LIGHT_CARDS.put(card, isLight(color));
    }

    public static int iconColor(View card, int color) {
        ICON_COLORS.put(card, color);
        return Boolean.TRUE.equals(LIGHT_CARDS.get(card)) ? black(color) : color;
    }

    public static int originalIconColor(View card, int current) {
        Integer color = ICON_COLORS.get(card);
        return color != null ? color : current;
    }

    public static void tintTexts(View card, int color) {
        tint(card, isLight(color));
    }

    private static void tint(View view, boolean light) {
        if (view instanceof TextView) {
            TextView text = (TextView) view;
            Integer original = TEXT_COLORS.get(text);
            if (original == null) {
                original = text.getCurrentTextColor();
                TEXT_COLORS.put(text, original);
            }
            text.setTextColor(light ? black(original) : original);
        } else if (view instanceof ViewGroup) {
            ViewGroup group = (ViewGroup) view;
            for (int i = 0; i < group.getChildCount(); i++) {
                tint(group.getChildAt(i), light);
            }
        }
    }
}
