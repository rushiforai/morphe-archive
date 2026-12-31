package app.mapsvoice.mapscompat;

import android.os.Build;

/** How Maps' map renderer draws its text. A class of its own: unlike Fallbacks, every Android uses it. */
public final class MapText {
    /** The place of PATH (from outlines) in the renderer's list of ways: AUTO, PATH, SHAPER. */
    private static final int FROM_OUTLINES = 1;

    private MapText() {}

    /** Called in place of asked.ordinal(): below Android 12 there is no text shaper, and one way that works. */
    public static int way(Enum<?> asked) {
        return Build.VERSION.SDK_INT >= Build.VERSION_CODES.S ? asked.ordinal() : FROM_OUTLINES;
    }
}
