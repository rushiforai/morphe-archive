package app.schweizerle.extension.beeper.settings;

import android.graphics.Color;

import app.schweizerle.extension.beeper.RowGlass;
import app.schweizerle.extension.beeper.SchemeColors;

/** Colours of the studio. They come from Beeper's own theme; without one from the SchweizerleLab brand. */
final class Palette {
    private static final int BRAND_NIGHT = 0xFF9CE3D7, BRAND_DAY = 0xFF0A6A5F;
    private static final int GROUND_NIGHT = 0xFF101518, GROUND_DAY = 0xFFF2F6F7;

    static boolean dark = true;
    static int BACKGROUND, CARD;
    /** Sunken track of sliders, choices and switches. */
    static int FIELD;
    /** The raised thumb of a choice. */
    static int RAISED;
    /** Filled secondary button. */
    static int BUTTON;
    /** Level inside a slider, at rest and under the finger, and the mark of its default. */
    static int FILL, FILL_PRESSED, NOTCH;
    static int HAIRLINE;
    static int INK, MUTED, ACCENT, ON_ACCENT;
    static int LIVE, LAMP_OFF, TRACK_ON, SHADOW;

    static {
        use(true);
    }

    private Palette() {
    }

    static void use(boolean night) {
        dark = night;
        boolean known = SchemeColors.isKnown() && SchemeColors.isDark() == night && SchemeColors.primaryColor() != 0;
        int ground = known ? SchemeColors.baseColor() | 0xFF000000 : night ? GROUND_NIGHT : GROUND_DAY;
        ACCENT = known ? readable(SchemeColors.primaryColor(), night) : night ? BRAND_NIGHT : BRAND_DAY;
        INK = night ? 0xFFF1F3F5 : 0xFF141D21;
        BACKGROUND = RowGlass.blend(ground, night ? 0xFF000000 : INK, night ? .30f : .035f);
        CARD = RowGlass.blend(ground, INK, night ? .035f : 0f);
        FIELD = RowGlass.blend(CARD, INK, night ? .06f : .065f);
        RAISED = night ? RowGlass.blend(CARD, INK, .17f) : 0xFFFFFFFF;
        BUTTON = RowGlass.blend(CARD, ACCENT, night ? .20f : .16f);
        FILL = RowGlass.blend(FIELD, ACCENT, night ? .26f : .22f);
        FILL_PRESSED = RowGlass.blend(FIELD, ACCENT, night ? .38f : .34f);
        NOTCH = RowGlass.blend(FIELD, INK, .42f);
        HAIRLINE = night ? 0x1FFFFFFF : 0x1F16202E;
        MUTED = RowGlass.blend(INK, CARD, night ? .32f : .34f);
        ON_ACCENT = night ? RowGlass.blend(0xFF000000, ACCENT, .12f) : 0xFFFFFFFF;
        LIVE = ACCENT;
        LAMP_OFF = RowGlass.blend(CARD, INK, night ? .30f : .45f);
        TRACK_ON = RowGlass.blend(FIELD, ACCENT, night ? .30f : .35f);
        SHADOW = night ? 0x66000000 : 0x33101A2A;
    }

    /** The theme's accent, light or deep enough for small text on the studio's ground. */
    private static int readable(int accent, boolean night) {
        float[] hsv = new float[3];
        Color.colorToHSV(accent, hsv);
        hsv[1] = night ? Math.min(.55f, hsv[1]) : hsv[1];
        hsv[2] = night ? Math.max(.88f, hsv[2]) : Math.min(.48f, hsv[2]);
        return Color.HSVToColor(hsv);
    }
}
