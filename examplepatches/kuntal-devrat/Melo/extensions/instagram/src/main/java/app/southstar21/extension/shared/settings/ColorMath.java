package app.southstar21.extension.shared.settings;

import android.graphics.Color;

/** Small color and number helpers that several screens used to carry their own copy of. */
public final class ColorMath {
    private ColorMath() {
    }

    /** {@code a} to {@code b} by {@code t}. */
    public static float lerp(float a, float b, float t) {
        return a + (b - a) * t;
    }

    /** {@code a} to {@code b} by {@code t}, rounded to a whole number. */
    public static int mixInt(int a, int b, float t) {
        return Math.round(a + (b - a) * t);
    }

    /** {@code v} held between {@code min} and {@code max}. */
    public static float clamp(float v, float min, float max) {
        return Math.max(min, Math.min(max, v));
    }

    /** Each channel of the opaque colors {@code a} to {@code b} by {@code t}. */
    public static int mix(int a, int b, float t) {
        return Color.rgb(Math.round(Color.red(a) + (Color.red(b) - Color.red(a)) * t),
                Math.round(Color.green(a) + (Color.green(b) - Color.green(a)) * t),
                Math.round(Color.blue(a) + (Color.blue(b) - Color.blue(a)) * t));
    }

    /** {@code color} toward white by {@code amount}, keeping its alpha. */
    public static int lighten(int color, float amount) {
        int r = (color >> 16) & 0xFF, g = (color >> 8) & 0xFF, b = color & 0xFF;
        r += Math.round((255 - r) * amount);
        g += Math.round((255 - g) * amount);
        b += Math.round((255 - b) * amount);
        return (color & 0xFF000000) | (r << 16) | (g << 8) | b;
    }

    /** How bright {@code color} is, 0 to 1, on the encoded channel values (Rec. 709 weights). */
    public static float luminance(int color) {
        return (0.2126f * Color.red(color) + 0.7152f * Color.green(color)
                + 0.0722f * Color.blue(color)) / 255f;
    }
}
