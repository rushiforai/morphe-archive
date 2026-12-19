package app.template.extension.runna;

import java.util.Locale;

/**
 * Colour arithmetic for the appearance screen: hex parsing, HSV conversion for
 * the picker wheel and WCAG contrast for on-accent text.
 *
 * <p>Pure logic on purpose — no Android, so it is unit tested off-device.</p>
 */
public final class RunnaColourMath {
    /** Runna's stock accent, used as the "restore" shortcut in the picker. */
    public static final int STOCK_ACCENT = 0xFF35CCB6;

    private RunnaColourMath() {
    }

    /** Sentinel for "not a colour"; white is 0xFFFFFFFF, so -1 cannot be used. */
    public static final int INVALID = Integer.MIN_VALUE;

    /** Parses "#RRGGBB" (with or without the hash) to 0xAARRGGBB; INVALID when invalid. */
    public static int parseHex(String value) {
        String hex = value == null ? "" : value.trim();
        if (hex.startsWith("#")) hex = hex.substring(1);
        if (hex.length() != 6) return INVALID;
        for (int i = 0; i < hex.length(); i++) {
            char c = hex.charAt(i);
            boolean digit = c >= '0' && c <= '9';
            boolean lower = c >= 'a' && c <= 'f';
            boolean upper = c >= 'A' && c <= 'F';
            if (!digit && !lower && !upper) return INVALID;
        }
        return 0xFF000000 | Integer.parseInt(hex, 16);
    }

    /** Formats a colour as "#RRGGBB" (alpha dropped). */
    public static String toHex(int colour) {
        return String.format(Locale.US, "#%06X", colour & 0x00FFFFFF);
    }

    /** True when the value is a colour the picker can accept. */
    public static boolean isHex(String value) {
        return parseHex(value) != INVALID;
    }

    /** Hue, saturation and value in the 0..1 range the wheel draws from. */
    public static float[] hsv(int colour) {
        int red = (colour >> 16) & 0xFF;
        int green = (colour >> 8) & 0xFF;
        int blue = colour & 0xFF;
        int max = Math.max(red, Math.max(green, blue));
        int min = Math.min(red, Math.min(green, blue));
        float value = max / 255f;
        float saturation = max == 0 ? 0f : (float) (max - min) / max;
        float hue;
        if (max == min) {
            hue = 0f;
        } else {
            float delta = (float) (max - min);
            if (max == red) {
                hue = (green - blue) / delta;
            } else if (max == green) {
                hue = 2f + (blue - red) / delta;
            } else {
                hue = 4f + (red - green) / delta;
            }
            hue /= 6f;
            if (hue < 0f) hue += 1f;
        }
        return new float[] {hue, saturation, value};
    }

    /** Builds a colour from HSV components (alpha is forced opaque). */
    public static int argb(float hue, float saturation, float value) {
        float h = clamp01(hue);
        float s = clamp01(saturation);
        float v = clamp01(value);
        float red;
        float green;
        float blue;
        if (s == 0f) {
            red = green = blue = v;
        } else {
            float sector = (h - (float) Math.floor(h)) * 6f;
            int index = (int) sector;
            float fraction = sector - index;
            float p = v * (1f - s);
            float q = v * (1f - s * fraction);
            float t = v * (1f - s * (1f - fraction));
            switch (index % 6) {
                case 0:
                    red = v; green = t; blue = p;
                    break;
                case 1:
                    red = q; green = v; blue = p;
                    break;
                case 2:
                    red = p; green = v; blue = t;
                    break;
                case 3:
                    red = p; green = q; blue = v;
                    break;
                case 4:
                    red = t; green = p; blue = v;
                    break;
                default:
                    red = v; green = p; blue = q;
                    break;
            }
        }
        return 0xFF000000
                | (Math.round(red * 255f) << 16)
                | (Math.round(green * 255f) << 8)
                | Math.round(blue * 255f);
    }

    /** The text colour with the better WCAG contrast on top of this background. */
    public static int onColourFor(int colour) {
        return contrast(colour, 0xFFFFFFFF) >= contrast(colour, 0xFF10131A)
                ? 0xFFFFFFFF
                : 0xFF10131A;
    }

    public static double contrast(int first, int second) {
        double a = luminance(first);
        double b = luminance(second);
        double lighter = Math.max(a, b);
        double darker = Math.min(a, b);
        return (lighter + 0.05) / (darker + 0.05);
    }

    public static double luminance(int colour) {
        return channel((colour >> 16) & 0xFF) * 0.2126
                + channel((colour >> 8) & 0xFF) * 0.7152
                + channel(colour & 0xFF) * 0.0722;
    }

    private static double channel(int value) {
        double c = value / 255.0;
        return c <= 0.03928 ? c / 12.92 : Math.pow((c + 0.055) / 1.055, 2.4);
    }

    private static float clamp01(float value) {
        return value < 0f ? 0f : Math.min(value, 1f);
    }
}