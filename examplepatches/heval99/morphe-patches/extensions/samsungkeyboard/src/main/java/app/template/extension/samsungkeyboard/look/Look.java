// Based on bearinmindcat/morphe-patches (GPL-3.0), https://github.com/bearinmindcat/morphe-patches:
// extensions/samsungkeyboard/src/main/java/org/ungoogled/samsungkeyboard/SBoard.java.
// Modified for Heval's Morphe Patches on 2026-12-20: package renamed, only the size range part taken, other
// look settings added.

package app.template.extension.samsungkeyboard.look;

import app.template.extension.hevalcontrols.HevalSettings;

/**
 * Answers for the look and feel switches of Patch settings. Each one hands back the keyboard's own value while its switch
 * is off, while Patch settings is paused or in safe mode, and on any error, so the stock code always stays reachable.
 *
 * The ids must match the registry written by the patches (samsungkeyboard/look/LookPatches.kt).
 */
@SuppressWarnings("unused")
public final class Look {
    static final String FROSTED_GLASS = "samsungkeyboard.frosted_glass";
    static final String FASTER_BACKSPACE = "samsungkeyboard.faster_backspace";
    static final String BIGGER_SIZE_RANGE = "samsungkeyboard.bigger_size_range";
    static final String FASTER_SUGGESTIONS = "samsungkeyboard.faster_suggestions";
    static final String VOICE_WITHOUT_NAV_BUTTON = "samsungkeyboard.voice_without_nav_button";

    /** Size types whose table is a height: normal, floating and one-handed keyboards. */
    private static final int NORMAL_HEIGHT = 1;
    private static final int FLOATING_HEIGHT = 21;
    private static final int ONE_HANDED_HEIGHT = 31;

    private Look() {
    }

    static boolean on(String id) {
        try {
            return HevalSettings.isEnabled(id);
        } catch (Throwable t) {
            return false;
        }
    }

    /** [color] as opaque as it was before the glass set its opacity to 0, or null when it was not opaque ([alpha], 0-255). */
    static Integer ownColor(int color, int alpha) {
        return alpha == 0xFF ? color | 0xFF000000 : null;
    }

    /** The backspace's repeat interval in ms: halved (at least 10 ms) while Faster backspace is on. */
    public static int backspaceInterval(int interval) {
        if (!on(FASTER_BACKSPACE)) return interval;
        return Math.max(10, interval / 2);
    }

    /**
     * A size table {smallest, default, largest}: while Bigger size range is on, heights get a 20% lower and a 25% higher
     * limit; the default stays.
     */
    public static float[] sizeRange(int type, float[] range) {
        if (range == null || range.length != 3) return range;
        if (type != NORMAL_HEIGHT && type != FLOATING_HEIGHT && type != ONE_HANDED_HEIGHT) return range;
        if (!on(BIGGER_SIZE_RANGE)) return range;
        float[] wider = range.clone();
        wider[0] = range[0] * 0.8f;
        wider[2] = range[2] * 1.25f;
        return wider;
    }

    /** The phone's speed class for the suggestion bar's animation: "low" (150 ms instead of 300 ms) while the switch is on. */
    public static String suggestionSpeed(String type) {
        return on(FASTER_SUGGESTIONS) ? "low" : type;
    }

    /** Whether the navigation bar's keyboard button is on, as voice input's guide asks: always yes while the switch is on. */
    public static boolean navigationButtonOn(boolean on) {
        return on || on(VOICE_WITHOUT_NAV_BUTTON);
    }
}
