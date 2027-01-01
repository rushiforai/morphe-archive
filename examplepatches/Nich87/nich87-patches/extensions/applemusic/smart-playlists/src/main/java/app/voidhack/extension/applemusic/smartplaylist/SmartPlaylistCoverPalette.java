package app.voidhack.extension.applemusic.smartplaylist;

import java.util.Arrays;
import java.util.Comparator;
import java.util.List;
import java.util.Locale;
import java.util.regex.Pattern;

/** Color rules shared by the cover gallery, renderer and backup validation. */
final class SmartPlaylistCoverPalette {
    static final int[] EXPRESSION_ORDER = {9, 1, 2, 3, 4, 5, 6, 7, 8};
    static final List<String> DEFAULT_COLORS = List.of("#F5F5F5", "#FF33BF", "#FA233B", "#990006");
    private static final Pattern HEX = Pattern.compile("#[0-9A-Fa-f]{6}");

    static final class Preset {
        final String id;
        final String labelKey;
        final List<String> colors;

        private Preset(String id, List<String> colors) {
            this.id = id;
            this.labelKey = "smart_cover_palette_" + id;
            this.colors = colors;
        }
    }

    static final List<Preset> PRESETS = List.of(
            new Preset("apple", DEFAULT_COLORS),
            new Preset("ocean", List.of("#DCEEFF", "#38B6FF", "#0A84FF", "#002F6C")),
            new Preset("emerald", List.of("#DCFCE7", "#34D399", "#10B981", "#064E3B")),
            new Preset("sunset", List.of("#FFF1D6", "#FF9F0A", "#FF5E3A", "#7C1D0B")),
            new Preset("violet", List.of("#F3E8FF", "#BF5AF2", "#7C3AED", "#2E1065")),
            new Preset("gold", List.of("#FEF9C3", "#FACC15", "#D97706", "#5C2D05")),
            new Preset("rose", List.of("#FFE4EC", "#FF6B9D", "#E11D48", "#5B0A23")),
            new Preset("mono", List.of("#EDEDED", "#BABABA", "#3B3B3B", "#121212")));

    private SmartPlaylistCoverPalette() {}

    static boolean isValidExpression(int id) {
        return id >= 1 && id <= 9;
    }

    static boolean usesDarkText(int expression) {
        return expression == 1 || expression == 3 || expression == 5 || expression == 7;
    }

    static boolean isValidHexColor(String hex) {
        return hex != null && HEX.matcher(hex).matches();
    }

    static String normalizeHex(String hex) {
        if (!isValidHexColor(hex)) throw new IllegalArgumentException("Expected #RRGGBB");
        return hex.toUpperCase(Locale.ROOT);
    }

    // Apple stores RGB without the prefix. The cover recipe uses color4 for the page.
    static String expressionAccent(List<String> colors) {
        return normalizeHex(colors.get(3)).substring(1).toLowerCase(Locale.ROOT);
    }

    static String extractAccentFromPixels(int[] argb, int width, int height) {
        if (argb == null || width <= 0 || height <= 0 || (long) width * height > argb.length) return null;
        // Keep unrelated tile colors separate. A small highlight shouldn't outweigh a whole tile.
        Swatch average = new Swatch();
        Swatch[] bins = new Swatch[24 * 3 * 3];
        for (int i = 0; i < width * height; i++) {
            int pixel = argb[i];
            if ((pixel >>> 24) < 128) continue;
            int r = pixel >> 16 & 255, g = pixel >> 8 & 255, b = pixel & 255;
            average.add(r, g, b, 0);
            int max = Math.max(r, Math.max(g, b)), min = Math.min(r, Math.min(g, b));
            int chroma = max - min, lightness = (max + min) / 2;
            if (chroma < 24 || lightness < 24 || lightness > 231) continue;
            int hue = ((new Hsv(pixel).h + 7) / 15) % 24;
            int bin = hue * 9 + chroma / 86 * 3 + lightness / 86;
            if (bins[bin] == null) bins[bin] = new Swatch();
            bins[bin].add(r, g, b, chroma + 128 - Math.abs(128 - lightness));
        }
        if (average.count == 0) return null;
        Swatch best = average;
        for (Swatch bin : bins) {
            if (bin != null && bin.count * 100 >= average.count && bin.score > best.score) best = bin;
        }
        return best.hex();
    }

    private static final class Swatch {
        int count, red, green, blue, score;

        void add(int r, int g, int b, int weight) {
            count++;
            red += r;
            green += g;
            blue += b;
            score += weight;
        }

        String hex() {
            return String.format(Locale.ROOT, "%02x%02x%02x", red / count, green / count, blue / count);
        }
    }

    static int parseArgb(String hex) {
        if (!isValidHexColor(hex)) throw new IllegalArgumentException("Expected #RRGGBB");
        return 0xff000000 | Integer.parseInt(hex.substring(1), 16);
    }

    static int[] parseArgb(List<String> hexColors) {
        if (hexColors == null || hexColors.size() != 4) throw new IllegalArgumentException("Expected four colors");
        int[] colors = new int[4];
        for (int i = 0; i < colors.length; i++) colors[i] = parseArgb(hexColors.get(i));
        return colors;
    }

    static List<String> fromArtworkColors(Integer bgColor, int[] joeColors) {
        if (bgColor == null || joeColors == null || joeColors.length < 3) return DEFAULT_COLORS;
        Hsv[] colors = {new Hsv(bgColor), new Hsv(joeColors[0]), new Hsv(joeColors[1]), new Hsv(joeColors[2])};
        for (Hsv color : colors) {
            if (!color.chromatic()) continue;
            // One chromatic swatch activates the curve for all four. Keep input order for ties.
            Arrays.sort(colors, Comparator.comparingDouble((Hsv hsv) -> hsv.v).reversed());
            return List.of(hex(colors[0].h, .35f, .95f), hex(colors[1].h, .75f, 1f),
                    hex(colors[2].h, 1f, .70f), hex(colors[3].h, 1f, .25f));
        }
        return List.of(hex(0, 0, .93f), hex(0, 0, .73f), hex(0, 0, .23f), hex(0, 0, .07f));
    }

    private static final class Hsv {
        final int h;
        final float s;
        final float v;

        Hsv(int rgb) {
            int r = (rgb >> 16) & 255, g = (rgb >> 8) & 255, b = rgb & 255;
            int max = Math.max(r, Math.max(g, b));
            float delta = max - Math.min(r, Math.min(g, b));
            v = max / 255f;
            s = max == 0 ? 0 : delta / max;
            float sector;
            if (delta == 0) sector = 0;
            else if (max == r) sector = (g - b) / delta;
            else if (max == g) sector = 2 + (b - r) / delta;
            else sector = 4 + (r - g) / delta;
            h = Math.round(sector * 60 + (sector < 0 ? 360 : 0)) % 360;
        }

        boolean chromatic() {
            return s > .03f && (s > .1f || (v > .25f && v < .75f)) && v > .06f;
        }
    }

    private static String hex(int hue, float saturation, float value) {
        float sector = hue / 60f;
        float fraction = sector - (int) sector;
        int high = Math.round(value * 255);
        int low = Math.round(value * (1 - saturation) * 255);
        int rising = Math.round(value * (1 - saturation * (1 - fraction)) * 255);
        int falling = Math.round(value * (1 - saturation * fraction) * 255);
        switch ((int) sector) {
            case 0: return rgb(high, rising, low);
            case 1: return rgb(falling, high, low);
            case 2: return rgb(low, high, rising);
            case 3: return rgb(low, falling, high);
            case 4: return rgb(rising, low, high);
            default: return rgb(high, low, falling);
        }
    }

    private static String rgb(int r, int g, int b) {
        return String.format(Locale.ROOT, "#%02X%02X%02X", r, g, b);
    }
}
