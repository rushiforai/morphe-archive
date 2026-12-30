package app.southstar21.extension.instagram.liquidglass;

import android.content.Context;
import android.os.Build;

import app.southstar21.extension.instagram.settings.ChoiceSetting;
import app.southstar21.extension.shared.settings.ColorMath;
import app.southstar21.extension.shared.settings.MaterialControls;
import app.southstar21.extension.shared.settings.SystemColors;

/**
 * The Material colors an Expressive bar uses, in light or dark: from the phone's wallpaper on
 * Android 12 and newer, or one of a few fixed palettes.
 */
public final class ExpressiveColors {
    /** Stored by index: add new ones at the end so a saved choice keeps its color. */
    static final String[] NAMES = {"Wallpaper", "Green", "Blue", "Purple", "Pink", "Orange", "Red", "Yellow",
            "Teal", "Grey", "Custom"};
    static final int[] SWATCHES = {0, SystemColors.GREEN, SystemColors.BLUE, SystemColors.PURPLE,
            SystemColors.PINK, SystemColors.ORANGE, SystemColors.RED_LIGHT, SystemColors.YELLOW, SystemColors.TEAL_LIGHT,
            0xFF8E8E93, ChoiceSetting.CUSTOM_COLOR};
    private static final int PURPLE = 3;

    final int primary, onPrimary, primaryContainer, onPrimaryContainer, secondaryContainer,
            onSecondaryContainer, surfaceContainer, surfaceContainerHigh, onSurface, onSurfaceVariant,
            tertiaryContainer, onTertiaryContainer;
    /** The glow bar's, the same in light and dark: the open tab's circle, what's on it, and its deepest color. */
    final int mark, onMark, deep;
    final boolean dark;

    /** @param glow {@link #mark}, {@link #onMark} and {@link #deep} */
    private ExpressiveColors(int[] roles, int[] glow, boolean dark) {
        mark = vivid(glow[0], 0.4f, 0.97f);
        onMark = glow[1];
        deep = vivid(glow[2], 0.66f, 0.95f);
        this.dark = dark;
        primary = roles[0];
        onPrimary = roles[1];
        primaryContainer = roles[2];
        onPrimaryContainer = roles[3];
        secondaryContainer = roles[4];
        onSecondaryContainer = roles[5];
        surfaceContainer = roles[6];
        surfaceContainerHigh = roles[7];
        onSurface = roles[8];
        onSurfaceVariant = roles[9];
        tertiaryContainer = roles.length > 10 ? roles[10] : turned(primaryContainer);
        onTertiaryContainer = roles.length > 10 ? roles[11] : turned(onPrimaryContainer);
    }

    /** {@code color} a sixth of the way round the color wheel, where Material's third color lies. */
    private static int turned(int color) {
        float[] hsv = new float[3];
        android.graphics.Color.colorToHSV(color, hsv);
        hsv[0] = (hsv[0] + 60f) % 360f;
        return android.graphics.Color.HSVToColor(hsv);
    }

    /** {@code color} at least this strong and bright. A grey one stays grey: it has no color to bring out. */
    private static int vivid(int color, float saturation, float value) {
        float[] hsv = new float[3];
        android.graphics.Color.colorToHSV(color, hsv);
        if (hsv[1] > 0.12f) hsv[1] = Math.max(hsv[1], saturation);
        hsv[2] = Math.max(hsv[2], value);
        return android.graphics.Color.HSVToColor(hsv);
    }

    /** Material's tonal spot scheme for each fixed color, dark then light, in the roles' order above. */
    private static final int[][] FIXED = {
            {0xFF9CD49F, 0xFF003914, 0xFF1D5128, 0xFFB7F1B9, 0xFF3C4D3C, 0xFFD4E8D1, 0xFF1C211C, 0xFF272B26, 0xFFE0E4DB, 0xFFC1C9BE},
            {0xFF36693E, 0xFFFFFFFF, 0xFFB7F1B9, 0xFF1D5128, 0xFFD1E5CE, 0xFF3A4B3A, 0xFFEBEFE7, 0xFFE5E9E1, 0xFF181D18, 0xFF424940},
            {0xFFADC6FF, 0xFF102F60, 0xFF2B4678, 0xFFD8E2FF, 0xFF3F4759, 0xFFDBE2F9, 0xFF1E1F25, 0xFF282A2F, 0xFFE2E2E9, 0xFFC4C6D0},
            {0xFF445E91, 0xFFFFFFFF, 0xFFD8E2FF, 0xFF2B4678, 0xFFDBE2F9, 0xFF3F4759, 0xFFEDEDF4, 0xFFE8E7EE, 0xFF1A1B20, 0xFF44474F},
            {0xFFD6BBFB, 0xFF3B255B, 0xFF523C73, 0xFFEDDCFF, 0xFF50485C, 0xFFEBDDF7, 0xFF211E24, 0xFF2C292F, 0xFFE7E0E8, 0xFFCBC4CF},
            {0xFF6A538C, 0xFFFFFFFF, 0xFFEDDCFF, 0xFF523C73, 0xFFEBDDF7, 0xFF4C4357, 0xFFF3ECF4, 0xFFEDE6EE, 0xFF1D1A20, 0xFF4A454E},
            {0xFFFFB0CF, 0xFF531D37, 0xFF6E334E, 0xFFFFD8E5, 0xFF593F49, 0xFFFED9E5, 0xFF261D20, 0xFF30282B, 0xFFEEDFE2, 0xFFD5C2C7},
            {0xFF8A4A66, 0xFFFFFFFF, 0xFFFFD8E5, 0xFF6E334E, 0xFFFBD6E2, 0xFF593F49, 0xFFFAEAEE, 0xFFF4E4E8, 0xFF21191C, 0xFF504348},
            {0xFFFFB77D, 0xFF4D2600, 0xFF6C3A07, 0xFFFFDCC3, 0xFF5D4430, 0xFFFFDCC3, 0xFF261E18, 0xFF312822, 0xFFEFE0D6, 0xFFD6C3B6},
            {0xFF88511E, 0xFFFFFFFF, 0xFFFFDCC3, 0xFF6C3A07, 0xFFFED9BE, 0xFF5A422E, 0xFFFBEBE1, 0xFFF5E5DB, 0xFF221A14, 0xFF51443B},
    };

    /** The colors chosen now. */
    static ExpressiveColors now(Context context, boolean dark) {
        ChoiceSetting setting = LiquidGlassNavBarPatch.EXPRESSIVE_COLORS;
        return of(context, setting.get(), setting.getCustomColor(), dark);
    }

    /**
     * Reads resources: keep what this returns rather than asking every frame.
     *
     * @param custom the color to make them from when {@code choice} is Custom
     */
    static ExpressiveColors of(Context context, int choice, int custom, boolean dark) {
        if (choice == 0 && Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            try {
                return new ExpressiveColors(wallpaper(context, dark), new int[]{
                        context.getColor(android.R.color.system_accent1_200),
                        context.getColor(android.R.color.system_accent1_800),
                        context.getColor(android.R.color.system_accent1_400)}, dark);
            } catch (RuntimeException ignored) {
                // A phone without the colors it should have: Material's own purple.
            }
        }
        int fixed = choice <= 0 || choice >= NAMES.length ? PURPLE : choice;
        if (fixed * 2 > FIXED.length) return from(LiquidGlassNavBarPatch.EXPRESSIVE_COLORS.isCustom(fixed) ? custom : SWATCHES[fixed], dark);
        int[] night = FIXED[(fixed - 1) * 2], day = FIXED[(fixed - 1) * 2 + 1];
        return new ExpressiveColors(dark ? night : day,
                new int[]{night[0], night[1], ColorMath.mix(night[0], day[0], 0.5f)}, dark);
    }

    /** Material's tonal spot scheme made from one color, in the roles' order above. */
    private static ExpressiveColors from(int seed, boolean dark) {
        double[] lch = Tones.lch(seed);
        double hue = lch[2];
        // A grey stays grey; anything else gets at least Material's own amount of color.
        boolean grey = lch[1] < 8;
        double main = grey ? 0 : Math.max(38, Math.min(66, lch[1])), second = grey ? 0 : 17, faint = grey ? 0 : 5, soft = grey ? 0 : 9;
        double third = hue + Math.PI / 3, thirdC = grey ? 0 : 26;
        int night = Tones.tone(80, main, hue), onNight = Tones.tone(20, main, hue), day = Tones.tone(40, main, hue);
        int[] roles = dark
                ? new int[]{night, onNight, Tones.tone(30, main, hue), Tones.tone(90, main, hue), Tones.tone(30, second, hue),
                Tones.tone(90, second, hue), Tones.tone(12, faint, hue), Tones.tone(17, faint, hue), Tones.tone(90, faint, hue),
                Tones.tone(80, soft, hue), Tones.tone(30, thirdC, third), Tones.tone(90, thirdC, third)}
                : new int[]{day, 0xFFFFFFFF, Tones.tone(90, main, hue), Tones.tone(30, main, hue), Tones.tone(90, second, hue),
                Tones.tone(30, second, hue), Tones.tone(94, faint, hue), Tones.tone(92, faint, hue), Tones.tone(10, faint, hue),
                Tones.tone(30, soft, hue), Tones.tone(90, thirdC, third), Tones.tone(30, thirdC, third)};
        return new ExpressiveColors(roles, new int[]{night, onNight, ColorMath.mix(night, day, 0.5f)}, dark);
    }

    private static int[] wallpaper(Context c, boolean dark) {
        // The phone's palettes by lightness: 0 is white, 1000 black. The containers' tones fall
        // between two of the neutral ones.
        if (dark) {
            int n10 = c.getColor(android.R.color.system_neutral1_900), n20 = c.getColor(android.R.color.system_neutral1_800);
            return new int[]{
                    c.getColor(android.R.color.system_accent1_200), c.getColor(android.R.color.system_accent1_800),
                    c.getColor(android.R.color.system_accent1_700), c.getColor(android.R.color.system_accent1_100),
                    c.getColor(android.R.color.system_accent2_700), c.getColor(android.R.color.system_accent2_100),
                    ColorMath.mix(n10, n20, 0.2f), ColorMath.mix(n10, n20, 0.7f),
                    c.getColor(android.R.color.system_neutral1_100), c.getColor(android.R.color.system_neutral2_200),
                    c.getColor(android.R.color.system_accent3_700), c.getColor(android.R.color.system_accent3_100)};
        }
        int n95 = c.getColor(android.R.color.system_neutral1_50), n90 = c.getColor(android.R.color.system_neutral1_100);
        return new int[]{
                c.getColor(android.R.color.system_accent1_600), c.getColor(android.R.color.system_accent1_0),
                c.getColor(android.R.color.system_accent1_100), c.getColor(android.R.color.system_accent1_700),
                c.getColor(android.R.color.system_accent2_100), c.getColor(android.R.color.system_accent2_700),
                ColorMath.mix(n95, n90, 0.2f), ColorMath.mix(n95, n90, 0.6f),
                c.getColor(android.R.color.system_neutral1_900), c.getColor(android.R.color.system_neutral2_700),
                c.getColor(android.R.color.system_accent3_100), c.getColor(android.R.color.system_accent3_700)};
    }

    private static MaterialControls.Colors controls;
    private static long controlsFor = -1;

    /**
     * The settings menu's switches and sliders in the bar's colors while the bar is an Expressive
     * one, else null.
     *
     * @param accent whether the menu has a color of its own (Look's), which takes the primary one's place
     */
    public static MaterialControls.Colors controls(Context context, boolean dark, boolean accent) {
        if (!LiquidGlassNavBarPatch.isIncluded() || !LiquidGlassNavBarPatch.expressiveChosen()) return null;
        ChoiceSetting setting = LiquidGlassNavBarPatch.EXPRESSIVE_COLORS;
        long key = (long) setting.getCustomColor() << 32 | setting.get() * 4L + (dark ? 2 : 0) + (accent ? 1 : 0);
        if (controls == null || key != controlsFor) {
            controls = now(context, dark).forControls(accent);
            controlsFor = key;
        }
        return controls;
    }

    MaterialControls.Colors forControls(boolean accent) {
        // The two roles the bars have no use for, by their lightness between the ones they do.
        int highest = ColorMath.mix(surfaceContainerHigh, onSurface, dark ? 0.06f : 0.03f);
        int outline = ColorMath.mix(onSurfaceVariant, surfaceContainerHigh, dark ? 0.35f : 0.3f);
        return new MaterialControls.Colors(primary, onPrimary, primaryContainer, onPrimaryContainer,
                secondaryContainer, highest, outline, onSurfaceVariant,
                dark ? ColorMath.mix(0xFF000000, surfaceContainer, 0.5f) : surfaceContainer,
                dark ? surfaceContainer : ColorMath.mix(0xFFFFFFFF, surfaceContainer, 0.25f),
                onSurface, tertiaryContainer, onTertiaryContainer, accent);
    }

    /** Reads the colors again, for a wallpaper changed since: when the menu opens. */
    public static void forgetControls() {
        controls = null;
    }

    /** The rest of the settings menu's accent to go with them, or 0 while the bar isn't Expressive. */
    public static int menuAccent(Context context, boolean dark) {
        if (!LiquidGlassNavBarPatch.isIncluded() || !LiquidGlassNavBarPatch.expressiveChosen()) return 0;
        ExpressiveColors c = now(context, dark);
        // The menu has white words on its accent, and Material's dark theme primary is too light for them.
        return dark ? ColorMath.mix(c.primary, c.primaryContainer, 0.5f) : c.primary;
    }

    /** One bar's colors: the bar itself (a tile, for the button group), what's on it, and the open tab. */
    static final class Bar {
        final int bar, off, mark, on, name, openName;
        private final boolean docked;

        private Bar(int bar, int off, int mark, int on, int name, int openName, boolean docked) {
            this.bar = bar;
            this.off = off;
            this.mark = mark;
            this.on = on;
            this.name = name;
            this.openName = openName;
            this.docked = docked;
        }

        /** An icon's color, {@code selected} of the way from a tab that isn't open to one that is. */
        int icon(float selected) {
            // Quickly, as the selection's edge passes the icon's middle: halfway between the two
            // colors it can hardly be seen on either side of that edge.
            if (!docked) selected = Math.max(0f, Math.min(1f, (selected - 0.52f) / 0.12f));
            return ColorMath.mix(off, on, selected);
        }
    }

    /** @param fill one of {@link ExpressiveLook#AUTO} and so on */
    Bar bar(int kind, int fill) {
        boolean docked = kind == ExpressiveLayout.DOCKED;
        int plain = dark && !docked ? surfaceContainerHigh : surfaceContainer;
        switch (fill) {
            case ExpressiveLook.SOFT:
                return new Bar(plain, onSurfaceVariant, secondaryContainer, onSecondaryContainer, onSurfaceVariant, onSurface, docked);
            case ExpressiveLook.TINTED:
                return new Bar(primaryContainer, onPrimaryContainer, primary, onPrimary, onPrimaryContainer, onPrimaryContainer, docked);
            case ExpressiveLook.VIVID:
                return new Bar(primary, onPrimary, primaryContainer, onPrimaryContainer, onPrimary, onPrimary, docked);
            default:
                if (docked) return bar(kind, ExpressiveLook.SOFT);
                if (kind == ExpressiveLayout.NAMED) return bar(kind, ExpressiveLook.TINTED);
                return new Bar(plain, dark ? onSurface : onSurfaceVariant, primary, onPrimary, onSurfaceVariant, onSurface, false);
        }
    }

    /** The glow bar's pill at its top and at its bottom. */
    int glowTop() {
        return dark ? surfaceContainerHigh : 0xFFFFFFFF;
    }

    int glowBottom() {
        return ColorMath.mix(glowTop(), primaryContainer, dark ? 0.5f : 0.85f);
    }

    /** An icon on the glow bar, {@code shape} of the way from its pill to the small shape. */
    int glowIcon(float on, float shape) {
        int off = dark ? onSurface : onSurfaceVariant;
        // The circle is light in both themes; the small shape is as dark as the bar.
        return ColorMath.mix(off, dark ? ColorMath.mix(onMark, onSurface, shape) : onMark,
                Math.max(0f, Math.min(1f, (on - 0.3f) / 0.2f)));
    }
}
