package app.jofslash.extension.youtubekids;

import android.view.View;
import android.view.ViewParent;
import android.widget.TextView;

import java.util.Locale;

/**
 * Used by the Hide categories patch. The home screen's categories (Explore, Music, Shows, ...) are
 * chips; a chip whose name is in the patch's options is hidden.
 */
@SuppressWarnings("unused")
public final class Chips {
    private static String[] names;

    private Chips() {
    }

    /** The names from the patch's options. The patch replaces this method's string. */
    public static String option() {
        return "";
    }

    /** Called when a chip got its name, with the chip's text. */
    public static void bind(TextView text) {
        try {
            if (text == null) return;
            if (names == null) names = Hide.words(option());
            ViewParent parent = text.getParent();
            if (!(parent instanceof View)) return;
            CharSequence value = text.getText();
            String name = value == null ? "" : value.toString().trim().toLowerCase(Locale.ROOT);
            boolean hide = false;
            for (String hidden : names) {
                if (hidden.equals(name)) {
                    hide = true;
                    break;
                }
            }
            Hide.set((View) parent, hide);
        } catch (Throwable ignored) {
            // Leave the chip.
        }
    }
}
