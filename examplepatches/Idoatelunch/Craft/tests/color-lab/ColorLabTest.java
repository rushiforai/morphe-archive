package dev.filmcraft.extension.neofilm;
import android.graphics.Bitmap;
import java.util.HashSet;
import java.util.Set;

public class ColorLabTest {
    private static final int INPUT = 0x807A5B39;
    private static Bitmap bitmap() {
        return new Bitmap(201, 173, INPUT, true, true, Bitmap.Config.ARGB_8888);
    }
    private static void check(boolean valid, String message) {
        if (!valid) throw new AssertionError(message);
    }
    // Render a repeated color ramp with different image dimensions and tile boundaries.
    private static Bitmap renderRamp(int width, int height, ColorLab.Settings settings) {
        Bitmap image = new Bitmap(width, height, 0, true, true, Bitmap.Config.ARGB_8888);
        for (int i = 0; i < image.pixels.length; i++) {
            int tone = i % 256;
            image.pixels[i] = 0xff000000 | (tone << 16) | ((255 - tone) << 8) | (tone / 2);
        }
        ColorLab.apply(image, settings);
        return image;
    }

    public static void main(String[] args) {
        Set<Integer> results = new HashSet<>();
        for (ColorLab.Look look : ColorLab.Look.values()) {
            Bitmap image = bitmap();
            ColorLab.Settings settings = new ColorLab.Settings(look, 100, 0, 0);
            ColorLab.apply(image, settings);
            int colored = image.pixels[0];
            if (look == ColorLab.Look.OFF) {
                check(image.writes == 0 && colored == INPUT, "Off");
                continue;
            }
            Bitmap small = renderRamp(173, 181, settings);
            Bitmap large = renderRamp(479, 443, settings);
            for (int i = 0; i < large.pixels.length; i++) {
                check(large.pixels[i] == small.pixels[i % 256], "Resolution or tile seam mismatch");
            }
            check(image.writes == 3, "Three tile writes, including the tail");
            check(image.pixels[image.pixels.length - 1] == colored, "Last row must match");
            check((colored >>> 24) == (INPUT >>> 24), "Alpha preserved");
            check(colored != INPUT && results.add(colored), "Distinct color for " + look);
            var blend = bitmap();
            ColorLab.apply(blend, new ColorLab.Settings(look, 50, 0, 0));
            for (int shift : new int[] { 0, 8, 16 }) {
                int start = (INPUT >>> shift) & 255;
                int end = (colored >>> shift) & 255;
                check(((blend.pixels[0] >>> shift) & 255) == (start + end + 1) / 2, "Strength blend");
            }
            if (look == ColorLab.Look.SILVER_SALT) {
                check((colored & 255) == ((colored >>> 16) & 255) && (colored & 255) == ((colored >>> 8) & 255), "Monochrome");
            }
        }
        Bitmap zero = bitmap();
        ColorLab.apply(zero, new ColorLab.Settings(ColorLab.Look.SOFT_JADE, 0, 100, 100));
        check(zero.writes == 0, "Zero strength");
        for (Bitmap skip : new Bitmap[] {
            new Bitmap(40, 40, INPUT, true, true, Bitmap.Config.ARGB_8888),
            new Bitmap(201, 173, INPUT, false, true, Bitmap.Config.ARGB_8888),
            new Bitmap(201, 173, INPUT, true, false, Bitmap.Config.ARGB_8888),
            new Bitmap(201, 173, INPUT, true, true, Bitmap.Config.RGBA_F16),
        }) {
            ColorLab.apply(skip, new ColorLab.Settings(ColorLab.Look.DUNE_PRINT, 100, 0, 0));
            check(skip.writes == 0, "Skipped incompatible bitmap");
        }
        var settings = ColorLab.Settings.decode("RAIN_GLASS,75,-37,22");
        check(settings != null && settings.encode().equals("RAIN_GLASS,75,-37,22"), "Recipe roundtrip");
        check(ColorLab.Settings.decode("SILVER_SALT,?,-5,0") == null, "Malformed recipe");
        check(ColorLab.Settings.decode("RAIN_GLASS,1000,-120,900").encode().equals("RAIN_GLASS,100,-100,100"), "Clamped controls");
        Bitmap matte = new Bitmap(201, 173, 0xff000000, true, true, Bitmap.Config.ARGB_8888);
        ColorLab.apply(matte, new ColorLab.Settings(ColorLab.Look.DUNE_PRINT, 100, 0, 100));
        check(matte.pixels[0] == 0xff202020, "Fade lifts black point");
        System.out.println("Color Lab render and recipe checks passed.");
    }
}
