package app.tweakbox.extension.reddit;

import android.util.Log;
import android.view.View;

/**
 * Keeps a profile's About tab from staying on its placeholders. When the tab is opened again Reddit can build its new
 * views before it lets go of the old ones, and letting go then also forgets the new ones, so its data goes nowhere.
 */
public final class AboutTab {
    private AboutTab() {}

    /** The page let go of {@code released}. Returns the views it should still hold, or null when those were its own. */
    public static Object released(Object screen, View released) {
        try {
            Object held = views(screen);
            return held == null || root(held) == released ? null : held;
        } catch (RuntimeException | LinkageError failed) {
            Log.w("TweakboxRecover", "About page unavailable", failed);
            return null;
        }
    }

    /** The views the page holds now. Replaced by the patch. */
    private static Object views(Object screen) { return null; }

    /** The outermost of those views. Replaced by the patch. */
    private static View root(Object views) { return null; }
}
