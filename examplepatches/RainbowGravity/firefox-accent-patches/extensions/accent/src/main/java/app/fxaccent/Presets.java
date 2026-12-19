package app.fxaccent;

import android.content.Context;
import android.content.res.Resources;
import android.util.Log;
import java.util.ArrayList;
import java.util.List;

/**
 * The preset colors of the system color picker, read from the theme package of Pixel devices, the one the
 * picker of Wallpaper & style takes them from: "Device colors" (the colors of the devices,
 * `hardware_color_bundles`) and "Other colors" (`color_bundles`), each a seed color and a style. Other devices
 * get the presets of Android 17 for "Other colors" and no device colors.
 */
final class Presets {

    static final String THEME_PACKAGE = "com.google.android.apps.customization.pixel";

    /** The presets of "Other colors" in Android 17 (AOSP): seed color and style. */
    private static final int[] FALLBACK_SEEDS = {
        0x333333, 0xFFB2B5, 0xFFB868, 0xA66800, 0xE9C44A, 0xBAF293, 0x0A8758, 0x96CBFF, 0x1A73E8,
        0xCBBFFF, 0x746BC1, 0xF5ACFB, 0xFFEEB2, 0xCCEE99, 0xB1EBFF, 0xEBDCFF, 0xFFD8EB,
    };
    private static final String[] FALLBACK_STYLES = {
        Palette.MONOCHROMATIC, Palette.RAINBOW, Palette.RAINBOW, Palette.TONAL_SPOT, Palette.RAINBOW,
        Palette.RAINBOW, Palette.TONAL_SPOT, Palette.RAINBOW, Palette.TONAL_SPOT, Palette.RAINBOW,
        Palette.TONAL_SPOT, Palette.RAINBOW, Palette.FRUIT_SALAD, Palette.FRUIT_SALAD, Palette.FRUIT_SALAD,
        Palette.FRUIT_SALAD, Palette.FRUIT_SALAD,
    };

    /** The "default" bundle has no color of its own: the picker gives it the blue of Google. */
    private static final int DEFAULT_SEED = 0x1A73E8;

    static final class Preset {
        final int seed;
        final String style;

        Preset(int seed, String style) {
            this.seed = seed;
            this.style = style;
        }
    }

    final List<Preset> device = new ArrayList<>();
    final List<Preset> other = new ArrayList<>();

    private Presets() {}

    static Presets load(Context context) {
        Presets presets = new Presets();
        try {
            Resources resources = context.getPackageManager().getResourcesForApplication(THEME_PACKAGE);
            read(resources, "hardware_color_bundles", presets.device);
            read(resources, "color_bundles", presets.other);
        } catch (Exception e) {
            // Not a Pixel, or a theme package unlike the ones known: the presets of Android.
            presets.device.clear();
            presets.other.clear();
        }
        if (presets.other.isEmpty()) {
            for (int i = 0; i < FALLBACK_SEEDS.length; i++) {
                presets.other.add(new Preset(FALLBACK_SEEDS[i], FALLBACK_STYLES[i]));
            }
        }
        Log.i(FxPalette.TAG, "Presets: " + presets.device.size() + " device colors, "
                + presets.other.size() + " other colors");
        return presets;
    }

    private static void read(Resources resources, String array, List<Preset> into) {
        int arrayId = resources.getIdentifier(array, "array", THEME_PACKAGE);
        if (arrayId == 0) return;
        for (String name : resources.getStringArray(arrayId)) {
            int colorId = resources.getIdentifier("color_primary_" + name, "color", THEME_PACKAGE);
            if (colorId == 0) continue;
            int seed = resources.getColor(colorId, null) & 0xFFFFFF;
            if (name.equals("default")) seed = DEFAULT_SEED;
            int styleId = resources.getIdentifier("color_style_" + name, "string", THEME_PACKAGE);
            String style = styleId == 0 ? Palette.TONAL_SPOT : resources.getString(styleId).replace("\"", "").trim();
            if (!Palette.isStyle(style)) continue;
            into.add(new Preset(seed, style));
        }
    }

    boolean isDevice(int seed) {
        for (Preset preset : device) if (preset.seed == seed) return true;
        return false;
    }

    boolean isOther(int seed) {
        for (Preset preset : other) if (preset.seed == seed) return true;
        return false;
    }
}
