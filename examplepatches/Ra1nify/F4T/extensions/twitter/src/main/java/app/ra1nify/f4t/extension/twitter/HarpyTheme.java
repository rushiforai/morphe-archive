package app.ra1nify.f4t.extension.twitter;

/**
 * Harpy theme tokens and derived colors.
 *
 * Port of harpy_theme_data / harpy_theme_colors: predefined themes, average background
 * reduction, WCAG contrast picks for foreground and action colors, and the
 * alternate/solid card derivations used by sheets, bars and dialogs.
 */
final class HarpyTheme {

    final int index;
    final String name;
    final int[] backgroundColors;
    final int primary;
    final int secondary;
    final int cardColor;
    final int statusBarColor;
    final int navBarColor;

    int background;
    int card;
    int alternateCard;
    int solidCard1;
    int solidCard2;
    int text;
    int subtext;
    int accent;
    int divider;
    int onPrimary;
    int onSecondary;
    int favorite;
    int retweet;
    int translate;
    int error;
    boolean dark;
    int fontDelta;
    boolean performanceMode;
    boolean use24Hour;
    boolean cropTweetImage;
    boolean hidePossiblySensitive;
    boolean showAbsoluteTime;
    int mediaQualityMode = 2;
    int autoplayGifsMode = 1;
    int autoplayVideosMode = 2;
    boolean showDownloadDialog = true;

    private HarpyTheme(int index, String name, int[] backgroundColors,
                       int primary, int secondary, int cardColor) {
        this(index, name, backgroundColors, primary, secondary, cardColor, 0, 0);
    }

    private HarpyTheme(int index, String name, int[] backgroundColors,
                       int primary, int secondary, int cardColor,
                       int statusBarColor, int navBarColor) {
        this.index = index;
        this.name = name;
        this.backgroundColors = (backgroundColors != null && backgroundColors.length > 0)
                ? backgroundColors : new int[]{0xFF00030F};
        this.primary = primary;
        this.secondary = secondary;
        this.cardColor = cardColor;
        this.statusBarColor = statusBarColor;
        this.navBarColor = navBarColor;
        finish();
    }

    static HarpyTheme predefined(int index) {
        switch (index) {
            case 1:
                return new HarpyTheme(1, "swan", new int[]{0xFFFFFFFF},
                        0xFF216EEE, 0xFF4B8BFD, 0x14618DE3);
            case 2:
                return new HarpyTheme(2, "harpy", new int[]{0xFF4F148B, 0xFF880E4F},
                        0xFFFF6FFE, 0xFFD570FF, 0x16FF75ED);
            case 3:
                return new HarpyTheme(3, "nord", new int[]{0xFF2E3440},
                        0xFF5E81AC, 0xFF88C0D0, 0x385E81AC);
            case 4:
                return new HarpyTheme(4, "dracula", new int[]{0xFF282A36},
                        0xFFBD93F9, 0xFFCAA9FA, 0x28BD93F9);
            case 5:
                return new HarpyTheme(5, "monokai", new int[]{0xFF101010},
                        0xFF66AA11, 0xFFFF0090, 0x283579A8);
            default:
                return new HarpyTheme(0, "crow", new int[]{0xFF00030F, 0xFF12254A},
                        0xFFF3AA2F, 0xFF4689FF, 0x161C85DF);
        }
    }

    static HarpyTheme custom(int index, String name, int[] backgroundColors,
                             int primary, int secondary, int cardColor) {
        return new HarpyTheme(index, name, backgroundColors, primary, secondary, cardColor);
    }

    static HarpyTheme custom(int index, String name, int[] backgroundColors,
                             int primary, int secondary, int cardColor,
                             int statusBarColor, int navBarColor) {
        return new HarpyTheme(index, name, backgroundColors, primary, secondary, cardColor,
                statusBarColor, navBarColor);
    }

    /** Material You dynamic theme (spec indices -2 light / -1 dark). */
    static HarpyTheme materialYou(android.content.Context context, boolean dark) {
        int index = dark ? -1 : -2;
        String name = dark ? "Material You \u00B7 dark" : "Material You \u00B7 light";
        if (context == null) {
            return predefined(dark ? 0 : 1);
        }
        try {
            android.content.res.Resources res = context.getResources();
            int bg = res.getColor(dark
                    ? android.R.color.system_neutral1_900
                    : android.R.color.system_neutral1_50, context.getTheme());
            int primary = res.getColor(dark
                    ? android.R.color.system_accent1_200
                    : android.R.color.system_accent1_600, context.getTheme());
            int secondary = res.getColor(dark
                    ? android.R.color.system_accent2_200
                    : android.R.color.system_accent2_600, context.getTheme());
            int cardBase = res.getColor(dark
                    ? android.R.color.system_neutral1_800
                    : android.R.color.system_neutral2_100, context.getTheme());
            int card = withAlpha(cardBase, 0x4D);
            return new HarpyTheme(index, name, new int[]{bg}, primary, secondary, card);
        } catch (Throwable ignored) {
            return predefined(dark ? 0 : 1);
        }
    }

    /** Theme picker order: Material You light/dark, then predefined 0..5. */
    static java.util.List<HarpyTheme> pickerThemes(android.content.Context context) {
        java.util.List<HarpyTheme> list = new java.util.ArrayList<>();
        if (context != null) {
            list.add(materialYou(context, false));
            list.add(materialYou(context, true));
        }
        for (int i = 0; i <= 5; i++) list.add(predefined(i));
        return list;
    }

    /** WCAG relative luminance, exposed for contrast text picks (vol 01/11). */
    static double luminanceOf(int color) {
        return luminance(color);
    }

    static int compositeOver(int foreground, int background) {
        float fa = alpha(foreground) / 255f;
        int r = Math.round(red(foreground) * fa + red(background) * (1f - fa));
        int g = Math.round(green(foreground) * fa + green(background) * (1f - fa));
        int b = Math.round(blue(foreground) * fa + blue(background) * (1f - fa));
        return argb(255, r, g, b);
    }

    private void finish() {
        int average = backgroundColors[0];
        double luminanceSum = 0;
        for (int color : backgroundColors) {
            average = lerpColor(average, color, 0.5f);
            luminanceSum += luminance(color);
        }
        background = average;
        double backgroundLuminance = luminanceSum / backgroundColors.length;
        dark = Math.pow(backgroundLuminance + 0.05, 2) <= 0.15;
        card = cardColor;
        accent = primary;
        text = pickContrast(backgroundLuminance, 0xFFFFFFFF, 0xFF000000);
        subtext = withAlpha(text, 0x99);
        divider = withAlpha(text, 0x33);
        onPrimary = pickContrast(luminance(primary), 0xFFFFFFFF, 0xFF000000);
        onSecondary = pickContrast(luminance(secondary), 0xFFFFFFFF, 0xFF000000);
        alternateCard = withAlpha(lerpColor(cardColor, average, 0.90f), 0xE6);
        solidCard1 = withAlpha(lerpColor(cardColor, average, 0.85f), 0xFF);
        solidCard2 = withAlpha(lerpColor(cardColor, average, 0.775f), 0xFF);
        favorite = pickContrast(backgroundLuminance, 0xFFFF4081, 0xFFF50057);
        retweet = pickContrast(backgroundLuminance, 0xFF8BC34A, 0xFF388E3C);
        translate = pickContrast(backgroundLuminance, 0xFF40C4FF, 0xFF304FFE);
        error = pickContrast(backgroundLuminance,
                0xFFD21404, 0xFFF44336, 0xFFFF5252, 0xFFFF5722);
    }

    private static int pickContrast(double againstLuminance, int... candidates) {
        int best = candidates[0];
        double bestRatio = -1;
        for (int candidate : candidates) {
            double ratio = contrastRatio(luminance(candidate), againstLuminance);
            if (ratio > bestRatio) {
                bestRatio = ratio;
                best = candidate;
            }
        }
        return best;
    }

    private static double contrastRatio(double l1, double l2) {
        double lighter = Math.max(l1, l2);
        double darker = Math.min(l1, l2);
        return (lighter + 0.05) / (darker + 0.05);
    }

    private static double luminance(int color) {
        return 0.2126 * linearize(red(color))
                + 0.7152 * linearize(green(color))
                + 0.0722 * linearize(blue(color));
    }

    private static double linearize(int channel) {
        double c = channel / 255.0;
        return c < 0.03928 ? c / 12.92 : Math.pow((c + 0.055) / 1.055, 2.4);
    }

    private static int lerpColor(int from, int to, float fraction) {
        return argb(
                lerpChannel(alpha(from), alpha(to), fraction),
                lerpChannel(red(from), red(to), fraction),
                lerpChannel(green(from), green(to), fraction),
                lerpChannel(blue(from), blue(to), fraction));
    }

    private static int lerpChannel(int from, int to, float fraction) {
        return Math.round(from + (to - from) * fraction);
    }

    static int withAlpha(int color, int alpha) {
        return (color & 0x00FFFFFF) | (alpha << 24);
    }

    private static int argb(int a, int r, int g, int b) {
        return ((a & 0xFF) << 24) | ((r & 0xFF) << 16) | ((g & 0xFF) << 8) | (b & 0xFF);
    }

    private static int alpha(int color) {
        return (color >>> 24) & 0xFF;
    }

    private static int red(int color) {
        return (color >>> 16) & 0xFF;
    }

    private static int green(int color) {
        return (color >>> 8) & 0xFF;
    }

    private static int blue(int color) {
        return color & 0xFF;
    }
}
