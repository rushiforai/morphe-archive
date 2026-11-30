package dev.filmcraft.extension.neofilm;

import android.graphics.Bitmap;
import android.graphics.ColorSpace;

final class ColorLab {
    static final int RECIPE_COUNT = 3;
    private static final int TARGET_TILE_PIXELS = 16384;

    enum Look {
        OFF("Off", 100, 0f, 0, 0, 0),
        AMBER_DUSK("Amber Dusk", 102, 0.50f, 19, 2, -13),
        RAIN_GLASS("Rain Glass", 84, 0.75f, -13, 4, 21),
        SOFT_JADE("Soft Jade", 88, -0.58f, -11, 13, -5),
        DUNE_PRINT("Dune Print", 65, -0.72f, 14, 9, -14),
        SILVER_SALT("Silver Salt", 0, 1.05f, 0, 0, 0);

        String stockId() {
            return id;
        }

        static Look fromStock(String id) {
            if (id == null || !id.startsWith("fc_")) return OFF;
            for (Look look : ALL) {
                if (look != OFF && look.stockId().equals(id)) return look;
            }
            return OFF;
        }

        private static final Look[] ALL = values();
        final String id;
        final String label;
        final int saturation;
        final float contrast;
        final int redTint;
        final int greenTint;
        final int blueTint;

        Look(String label, int saturation, float contrast, int redTint, int greenTint, int blueTint) {
            this.id = "fc_" + name().toLowerCase(java.util.Locale.ROOT);
            this.label = label;
            this.saturation = saturation;
            this.contrast = contrast;
            this.redTint = redTint;
            this.greenTint = greenTint;
            this.blueTint = blueTint;
        }
    }

    static final class Settings {
        final Look look;
        final int strength;
        final int warmth;
        final int fade;

        Settings(Look look, int strength, int warmth, int fade) {
            this.look = look;
            this.strength = clamp(strength, 0, 100);
            this.warmth = clamp(warmth, -100, 100);
            this.fade = clamp(fade, 0, 100);
        }

        String encode() {
            return look.name() + "," + strength + "," + warmth + "," + fade;
        }

        static Settings decode(String encoded) {
            if (encoded == null) {
                return null;
            }
            String[] fields = encoded.split(",", -1);
            if (fields.length != 4) {
                return null;
            }
            try {
                return new Settings(Look.valueOf(fields[0]), Integer.parseInt(fields[1]),
                    Integer.parseInt(fields[2]), Integer.parseInt(fields[3]));
            } catch (IllegalArgumentException invalid) {
                return null;
            }
        }
    }

    private ColorLab() {
    }

    static void apply(Bitmap bitmap, Settings settings) {
        if (settings.look == Look.OFF || settings.strength == 0) {
            return;
        }
        if (bitmap == null || bitmap.isRecycled() || !bitmap.isMutable()) {
            return;
        }
        int width = bitmap.getWidth();
        int height = bitmap.getHeight();
        ColorSpace colorSpace = bitmap.getColorSpace();
        // Integer pixel reads use 8-bit sRGB. Preserve high-precision buffers and small picker swatches.
        if (width < 160 || height < 160 || colorSpace == null || !colorSpace.isSrgb()
            || bitmap.getConfig() == Bitmap.Config.RGBA_F16) {
            return;
        }

        int rows = Math.min(height, Math.max(1, TARGET_TILE_PIXELS / width));
        int[] pixels = new int[width * rows];
        int[][] curves = makeCurves(settings);
        for (int top = 0; top < height; top += rows) {
            int rowCount = Math.min(rows, height - top);
            bitmap.getPixels(pixels, 0, width, 0, top, width, rowCount);
            gradePixels(pixels, width * rowCount, curves, settings.look.saturation, settings.strength);
            bitmap.setPixels(pixels, 0, width, 0, top, width, rowCount);
        }
    }

    static int swatch(Settings settings) {
        // The same neutral sample on every canister conveys the look's midtone tint.
        int[] neutral = {0xff909090};
        gradePixels(neutral, 1, makeCurves(settings), settings.look.saturation, settings.strength);
        return neutral[0];
    }

    // Standard .cube lattice order: red changes fastest, blue slowest.
    static int[] sampleCube(Settings settings, int size) {
        int[] samples = new int[size * size * size];
        for (int i = 0; i < samples.length; i++) {
            int red = Math.round((i % size) * 255f / (size - 1));
            int green = Math.round(((i / size) % size) * 255f / (size - 1));
            int blue = Math.round((i / (size * size)) * 255f / (size - 1));
            samples[i] = 0xff000000 | red << 16 | green << 8 | blue;
        }
        if (settings.look != Look.OFF && settings.strength != 0) {
            gradePixels(samples, samples.length, makeCurves(settings), settings.look.saturation, settings.strength);
        }
        return samples;
    }

    private static int[][] makeCurves(Settings settings) {
        Look look = settings.look;
        float warmth = settings.warmth * 0.22f;
        return new int[][] {
            makeCurve(look.contrast, look.redTint + warmth, settings.fade),
            makeCurve(look.contrast, look.greenTint, settings.fade),
            makeCurve(look.contrast, look.blueTint - warmth, settings.fade),
        };
    }

    private static int[] makeCurve(float contrast, float tint, int fade) {
        int[] curve = new int[256];
        for (int i = 0; i < curve.length; i++) {
            float tone = i / 255f;
            float midtone = 4f * tone * (1f - tone);
            float value = i + midtone * (contrast * (tone - 0.5f) * 72f + tint);
            value += fade * 0.32f * (1f - tone) * (1f - tone);
            curve[i] = clamp(Math.round(value), 0, 255);
        }
        return curve;
    }

    private static void gradePixels(int[] pixels, int count, int[][] curves, int saturation, int strength) {
        int[] redCurve = curves[0];
        int[] greenCurve = curves[1];
        int[] blueCurve = curves[2];
        int sourceWeight = 100 - strength;
        for (int i = 0; i < count; i++) {
            int source = pixels[i];
            int red = (source >>> 16) & 255;
            int green = (source >>> 8) & 255;
            int blue = source & 255;
            int gray = (54 * red + 183 * green + 19 * blue + 128) >>> 8;
            int adjustedRed = redCurve[saturate(red, gray, saturation)];
            int adjustedGreen = greenCurve[saturate(green, gray, saturation)];
            int adjustedBlue = blueCurve[saturate(blue, gray, saturation)];
            red = (red * sourceWeight + adjustedRed * strength + 50) / 100;
            green = (green * sourceWeight + adjustedGreen * strength + 50) / 100;
            blue = (blue * sourceWeight + adjustedBlue * strength + 50) / 100;
            pixels[i] = (source & 0xff000000) | (red << 16) | (green << 8) | blue;
        }
    }

    private static int saturate(int channel, int gray, int saturation) {
        return clamp(gray + (channel - gray) * saturation / 100, 0, 255);
    }

    private static int clamp(int value, int min, int max) {
        return Math.max(min, Math.min(max, value));
    }
}
