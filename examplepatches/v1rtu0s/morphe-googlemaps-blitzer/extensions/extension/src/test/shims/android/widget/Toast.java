package android.widget;

import android.content.Context;

/**
 * Non-throwing Toast JVM shim recording last displayed toast text.
 */
public class Toast {
    public static final int LENGTH_SHORT = 0;
    public static final int LENGTH_LONG = 1;

    private static volatile String lastText = "";
    private final String text;

    private Toast(String text) {
        this.text = text != null ? text : "";
    }

    public static Toast makeText(Context context, CharSequence text, int duration) {
        return new Toast(text != null ? text.toString() : "");
    }

    public void show() {
        lastText = text;
    }

    public static String getTestLastText() {
        return lastText;
    }

    public static void resetTestStats() {
        lastText = "";
    }
}
