package app.fxaccent;

import app.fxaccent.mcu.dynamiccolor.ColorSpec.SpecVersion;
import app.fxaccent.mcu.dynamiccolor.DynamicColor;
import app.fxaccent.mcu.dynamiccolor.DynamicScheme;
import app.fxaccent.mcu.dynamiccolor.MaterialDynamicColors;
import app.fxaccent.mcu.hct.Hct;
import app.fxaccent.mcu.palettes.TonalPalette;
import app.fxaccent.mcu.scheme.SchemeExpressive;
import app.fxaccent.mcu.scheme.SchemeFruitSalad;
import app.fxaccent.mcu.scheme.SchemeMonochrome;
import app.fxaccent.mcu.scheme.SchemeNeutral;
import app.fxaccent.mcu.scheme.SchemeRainbow;
import app.fxaccent.mcu.scheme.SchemeTonalSpot;
import app.fxaccent.mcu.scheme.SchemeVibrant;

/**
 * The system colors (`android.R.color.system_*`) of a palette that the system does not show: the ones
 * Android would generate for a seed color and a style, computed with Material Color Utilities like the
 * system does (the color spec of Android 16+ there, the one of Android 12-15 below).
 *
 * <p>Checked against the colors of Android 17 for every style: the tonal palettes and the Material
 * colors are the same, except the error palette.
 */
public final class Palette {
    /** Styles, by the names of the system setting (theme_customization_overlay_packages). */
    public static final String TONAL_SPOT = "TONAL_SPOT";
    public static final String SPRITZ = "SPRITZ";
    public static final String VIBRANT = "VIBRANT";
    public static final String EXPRESSIVE = "EXPRESSIVE";
    public static final String RAINBOW = "RAINBOW";
    public static final String FRUIT_SALAD = "FRUIT_SALAD";
    public static final String MONOCHROMATIC = "MONOCHROMATIC";

    /** The id of the first system color of [NAMES]. All are android.R.color: 0x0106xxxx. */
    public static final int FIRST_ID = 0x0106001c;

    /** The names of the system colors without "system_", by id from [FIRST_ID] (public-final.xml). */
    static final String[] NAMES = {
        "notification_accent_color", "neutral1_0", "neutral1_10", "neutral1_50",
        "neutral1_100", "neutral1_200", "neutral1_300", "neutral1_400",
        "neutral1_500", "neutral1_600", "neutral1_700", "neutral1_800",
        "neutral1_900", "neutral1_1000", "neutral2_0", "neutral2_10",
        "neutral2_50", "neutral2_100", "neutral2_200", "neutral2_300",
        "neutral2_400", "neutral2_500", "neutral2_600", "neutral2_700",
        "neutral2_800", "neutral2_900", "neutral2_1000", "accent1_0",
        "accent1_10", "accent1_50", "accent1_100", "accent1_200",
        "accent1_300", "accent1_400", "accent1_500", "accent1_600",
        "accent1_700", "accent1_800", "accent1_900", "accent1_1000",
        "accent2_0", "accent2_10", "accent2_50", "accent2_100",
        "accent2_200", "accent2_300", "accent2_400", "accent2_500",
        "accent2_600", "accent2_700", "accent2_800", "accent2_900",
        "accent2_1000", "accent3_0", "accent3_10", "accent3_50",
        "accent3_100", "accent3_200", "accent3_300", "accent3_400",
        "accent3_500", "accent3_600", "accent3_700", "accent3_800",
        "accent3_900", "accent3_1000", "primary_container_light", "on_primary_container_light",
        "primary_light", "on_primary_light", "secondary_container_light", "on_secondary_container_light",
        "secondary_light", "on_secondary_light", "tertiary_container_light", "on_tertiary_container_light",
        "tertiary_light", "on_tertiary_light", "background_light", "on_background_light",
        "surface_light", "on_surface_light", "surface_container_low_light", "surface_container_lowest_light",
        "surface_container_light", "surface_container_high_light", "surface_container_highest_light", "surface_bright_light",
        "surface_dim_light", "surface_variant_light", "on_surface_variant_light", "outline_light",
        "error_light", "on_error_light", "error_container_light", "on_error_container_light",
        "control_activated_light", "control_normal_light", "control_highlight_light", "text_primary_inverse_light",
        "text_secondary_and_tertiary_inverse_light", "text_primary_inverse_disable_only_light", "text_secondary_and_tertiary_inverse_disabled_light", "text_hint_inverse_light",
        "palette_key_color_primary_light", "palette_key_color_secondary_light", "palette_key_color_tertiary_light", "palette_key_color_neutral_light",
        "palette_key_color_neutral_variant_light", "primary_container_dark", "on_primary_container_dark", "primary_dark",
        "on_primary_dark", "secondary_container_dark", "on_secondary_container_dark", "secondary_dark",
        "on_secondary_dark", "tertiary_container_dark", "on_tertiary_container_dark", "tertiary_dark",
        "on_tertiary_dark", "background_dark", "on_background_dark", "surface_dark",
        "on_surface_dark", "surface_container_low_dark", "surface_container_lowest_dark", "surface_container_dark",
        "surface_container_high_dark", "surface_container_highest_dark", "surface_bright_dark", "surface_dim_dark",
        "surface_variant_dark", "on_surface_variant_dark", "outline_dark", "error_dark",
        "on_error_dark", "error_container_dark", "on_error_container_dark", "control_activated_dark",
        "control_normal_dark", "control_highlight_dark", "text_primary_inverse_dark", "text_secondary_and_tertiary_inverse_dark",
        "text_primary_inverse_disable_only_dark", "text_secondary_and_tertiary_inverse_disabled_dark", "text_hint_inverse_dark", "palette_key_color_primary_dark",
        "palette_key_color_secondary_dark", "palette_key_color_tertiary_dark", "palette_key_color_neutral_dark", "palette_key_color_neutral_variant_dark",
        "primary_fixed", "primary_fixed_dim", "on_primary_fixed", "on_primary_fixed_variant",
        "secondary_fixed", "secondary_fixed_dim", "on_secondary_fixed", "on_secondary_fixed_variant",
        "tertiary_fixed", "tertiary_fixed_dim", "on_tertiary_fixed", "on_tertiary_fixed_variant",
        "outline_variant_light", "outline_variant_dark", "surface_disabled", "on_surface_disabled",
        "outline_disabled", "error_0", "error_10", "error_50",
        "error_100", "error_200", "error_300", "error_400",
        "error_500", "error_600", "error_700", "error_800",
        "error_900", "error_1000",
    };

    public static final int COUNT = NAMES.length;

    private static final int[] SUFFIXES = {0, 10, 50, 100, 200, 300, 400, 500, 600, 700, 800, 900, 1000};
    private static final int[] TONES = {100, 99, 95, 90, 80, 70, 60, 50, 40, 30, 20, 10, 0};

    private Palette() {}

    public static boolean isStyle(String style) {
        return TONAL_SPOT.equals(style) || SPRITZ.equals(style) || VIBRANT.equals(style)
                || EXPRESSIVE.equals(style) || RAINBOW.equals(style) || FRUIT_SALAD.equals(style)
                || MONOCHROMATIC.equals(style);
    }

    public static DynamicScheme scheme(int seed, String style, boolean dark, int sdk) {
        SpecVersion spec = sdk >= 36 ? SpecVersion.SPEC_2025 : SpecVersion.SPEC_2021;
        Hct source = Hct.fromInt(seed | 0xFF000000);
        DynamicScheme.Platform phone = DynamicScheme.Platform.PHONE;
        if (SPRITZ.equals(style)) return new SchemeNeutral(source, dark, 0, spec, phone);
        if (VIBRANT.equals(style)) return new SchemeVibrant(source, dark, 0, spec, phone);
        if (EXPRESSIVE.equals(style)) return new SchemeExpressive(source, dark, 0, spec, phone);
        if (RAINBOW.equals(style)) return new SchemeRainbow(source, dark, 0, spec, phone);
        if (FRUIT_SALAD.equals(style)) return new SchemeFruitSalad(source, dark, 0, spec, phone);
        if (MONOCHROMATIC.equals(style)) return new SchemeMonochrome(source, dark, 0, spec, phone);
        return new SchemeTonalSpot(source, dark, 0, spec, phone);
    }

    /**
     * The system colors of a palette in the light or the dark theme, by id from [FIRST_ID]: 0 for the
     * colors not computed (the system ones are used then). Like the system: the colors named `_light` and
     * `_dark` are the ones of that theme, the others (tonal palettes, fixed colors) the ones of `dark`.
     */
    public static int[] colors(int seed, String style, boolean dark, int sdk) {
        DynamicScheme light = scheme(seed, style, false, sdk);
        DynamicScheme night = scheme(seed, style, true, sdk);
        DynamicScheme current = dark ? night : light;
        MaterialDynamicColors roles = new MaterialDynamicColors();
        int[] colors = new int[COUNT];
        for (int i = 0; i < COUNT; i++) {
            String name = NAMES[i];
            if (name == null) continue;
            try {
                colors[i] = sdk < 36 ? legacy(name, style, light, current) : 0;
                if (colors[i] == 0) colors[i] = color(name, light, night, current, roles);
            } catch (RuntimeException e) {
                colors[i] = 0;
            }
        }
        return colors;
    }

    /**
     * The few colors Android 12-15 makes otherwise than Material Color Utilities do with the spec of 2021
     * (checked against Android 14): shade 500 is tone 49.6, the light outline tone 49, and the light
     * colors on the containers tone 10. 0 for the others.
     */
    private static int legacy(String name, String style, DynamicScheme light, DynamicScheme current) {
        if (name.endsWith("_500")) {
            TonalPalette palette = paletteOf(name, current);
            return palette == null ? 0 : Hct.from(palette.getHue(), palette.getChroma(), 49.6).toInt();
        }
        if (name.equals("outline_light")) return tone(light.neutralVariantPalette, 49.0);
        if (MONOCHROMATIC.equals(style)) return 0;
        switch (name) {
            case "on_primary_container_light": return tone(light.primaryPalette, 10.0);
            case "on_secondary_container_light": return tone(light.secondaryPalette, 10.0);
            case "on_tertiary_container_light": return tone(light.tertiaryPalette, 10.0);
            case "on_error_container_light": return tone(light.errorPalette, 10.0);
            default: return 0;
        }
    }

    private static int tone(TonalPalette palette, double tone) {
        return Hct.from(palette.getHue(), palette.getChroma(), tone).toInt();
    }

    private static int color(
            String name, DynamicScheme light, DynamicScheme night, DynamicScheme current, MaterialDynamicColors roles) {
        TonalPalette palette = paletteOf(name, current);
        if (palette != null) {
            int suffix = Integer.parseInt(name.substring(name.lastIndexOf('_') + 1));
            for (int i = 0; i < SUFFIXES.length; i++) if (SUFFIXES[i] == suffix) return palette.tone(TONES[i]);
            return 0;
        }
        DynamicScheme scheme = current;
        String role = name;
        if (role.endsWith("_light")) {
            scheme = light;
            role = role.substring(0, role.length() - 6);
        } else if (role.endsWith("_dark")) {
            scheme = night;
            role = role.substring(0, role.length() - 5);
        }
        DynamicColor color = role(role, roles);
        return color == null ? 0 : color.getArgb(scheme);
    }

    private static TonalPalette paletteOf(String name, DynamicScheme scheme) {
        int underscore = name.lastIndexOf('_');
        if (underscore < 0 || !Character.isDigit(name.charAt(underscore + 1))) return null;
        switch (name.substring(0, underscore)) {
            case "accent1": return scheme.primaryPalette;
            case "accent2": return scheme.secondaryPalette;
            case "accent3": return scheme.tertiaryPalette;
            case "neutral1": return scheme.neutralPalette;
            case "neutral2": return scheme.neutralVariantPalette;
            case "error": return scheme.errorPalette;
            default: return null;
        }
    }

    private static DynamicColor role(String role, MaterialDynamicColors c) {
        switch (role) {
            case "palette_key_color_primary": return c.primaryPaletteKeyColor();
            case "palette_key_color_secondary": return c.secondaryPaletteKeyColor();
            case "palette_key_color_tertiary": return c.tertiaryPaletteKeyColor();
            case "palette_key_color_neutral": return c.neutralPaletteKeyColor();
            case "palette_key_color_neutral_variant": return c.neutralVariantPaletteKeyColor();
            case "background": return c.background();
            case "on_background": return c.onBackground();
            case "surface": return c.surface();
            case "surface_dim": return c.surfaceDim();
            case "surface_bright": return c.surfaceBright();
            case "surface_container_lowest": return c.surfaceContainerLowest();
            case "surface_container_low": return c.surfaceContainerLow();
            case "surface_container": return c.surfaceContainer();
            case "surface_container_high": return c.surfaceContainerHigh();
            case "surface_container_highest": return c.surfaceContainerHighest();
            case "on_surface": return c.onSurface();
            case "surface_variant": return c.surfaceVariant();
            case "on_surface_variant": return c.onSurfaceVariant();
            case "outline": return c.outline();
            case "outline_variant": return c.outlineVariant();
            case "primary": return c.primary();
            case "on_primary": return c.onPrimary();
            case "primary_container": return c.primaryContainer();
            case "on_primary_container": return c.onPrimaryContainer();
            case "primary_fixed": return c.primaryFixed();
            case "primary_fixed_dim": return c.primaryFixedDim();
            case "on_primary_fixed": return c.onPrimaryFixed();
            case "on_primary_fixed_variant": return c.onPrimaryFixedVariant();
            case "secondary": return c.secondary();
            case "on_secondary": return c.onSecondary();
            case "secondary_container": return c.secondaryContainer();
            case "on_secondary_container": return c.onSecondaryContainer();
            case "secondary_fixed": return c.secondaryFixed();
            case "secondary_fixed_dim": return c.secondaryFixedDim();
            case "on_secondary_fixed": return c.onSecondaryFixed();
            case "on_secondary_fixed_variant": return c.onSecondaryFixedVariant();
            case "tertiary": return c.tertiary();
            case "on_tertiary": return c.onTertiary();
            case "tertiary_container": return c.tertiaryContainer();
            case "on_tertiary_container": return c.onTertiaryContainer();
            case "tertiary_fixed": return c.tertiaryFixed();
            case "tertiary_fixed_dim": return c.tertiaryFixedDim();
            case "on_tertiary_fixed": return c.onTertiaryFixed();
            case "on_tertiary_fixed_variant": return c.onTertiaryFixedVariant();
            case "error": return c.error();
            case "on_error": return c.onError();
            case "error_container": return c.errorContainer();
            case "on_error_container": return c.onErrorContainer();
            case "control_activated": return c.controlActivated();
            case "control_normal": return c.controlNormal();
            case "control_highlight": return c.controlHighlight();
            case "text_primary_inverse": return c.textPrimaryInverse();
            case "text_secondary_and_tertiary_inverse": return c.textSecondaryAndTertiaryInverse();
            case "text_primary_inverse_disable_only": return c.textPrimaryInverseDisableOnly();
            case "text_secondary_and_tertiary_inverse_disabled": return c.textSecondaryAndTertiaryInverseDisabled();
            case "text_hint_inverse": return c.textHintInverse();
            default: return null;
        }
    }
}
