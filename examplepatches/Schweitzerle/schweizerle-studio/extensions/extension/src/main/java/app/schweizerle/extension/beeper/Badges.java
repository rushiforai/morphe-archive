package app.schweizerle.extension.beeper;

import android.content.SharedPreferences;

/**
 * The small messenger logo at the corner of a chat's avatar. It sits on a disc in the list's
 * background color, which reads as a dark blot on the glass cards. Glass turns that disc into
 * frosted glass, Hidden leaves the logo out.
 */
@SuppressWarnings("unused")
public final class Badges {

    public static final String STYLE_GLASS = "glass";
    public static final String STYLE_ORIGINAL = "original";
    public static final String STYLE_HIDDEN = "hidden";

    /** Frosted white disc behind the logo, and the inner disc of monochrome logos. */
    public static final int GLASS_RING = 0x40FFFFFF;
    public static final int GLASS_FILL = 0x26FFFFFF;
    /** On a light theme the disc has to be brighter than the row to be seen at all. */
    private static final int DAY_RING = 0xB8FFFFFF;
    private static final int DAY_FILL = 0x80FFFFFF;

    private static String style;

    static void resetSettings() {
        style = null;
    }

    private Badges() {
    }

    /** Called first in the badge composable. True leaves the badge out. */
    public static boolean isHidden() {
        return STYLE_HIDDEN.equals(style());
    }

    /** Called with the color of the disc behind the logo. */
    public static long ring(long color) {
        return isGlass() ? SchemeColors.fromArgb(ringColor()) : color;
    }

    public static int ringColor() {
        return SchemeColors.isDark() ? GLASS_RING : DAY_RING;
    }

    /** Called with the color of the inner disc behind a monochrome logo. */
    public static long fill(long color) {
        return isGlass() ? SchemeColors.fromArgb(SchemeColors.isDark() ? GLASS_FILL : DAY_FILL) : color;
    }

    private static boolean isGlass() {
        return STYLE_GLASS.equals(style());
    }

    private static String style() {
        if (style == null) {
            SharedPreferences preferences = PatchSettings.preferences();
            if (preferences == null) {
                return STYLE_ORIGINAL;
            }
            style = preferences.getString(PatchSettings.KEY_BADGE_STYLE, PatchSettings.DEFAULT_BADGE_STYLE);
        }
        return style;
    }
}
