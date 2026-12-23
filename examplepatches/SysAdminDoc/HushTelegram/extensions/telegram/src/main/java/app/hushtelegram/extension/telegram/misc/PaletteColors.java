/*
 * Copyright 2026 HushTelegram contributors
 * https://github.com/SysAdminDoc/HushTelegram
 */
package app.hushtelegram.extension.telegram.misc;

import java.util.Arrays;
import java.util.HashSet;
import java.util.Set;

/**
 * Moves one theme's colors into a phone's palette, for {@link DynamicColors}. Every color keeps how
 * light it is and how see-through it is, so text stays as readable as Telegram made it. Only its
 * tint changes: grays take the palette's neutral tint, and the theme's own accent and the colors
 * close to it take the palette's accent.
 *
 * <p>Colors that mean something by being red, green or orange stay as they are, and so do the ones
 * that tell people, charts and calls apart.
 *
 * <p>The work is done in CIELAB, where a color is its lightness (0 to 100) and two numbers for its tint.
 */
final class PaletteColors {
    /** The key whose color stands for the theme's accent: Telegram's plain filled button. */
    static final String ACCENT = "featuredStickers_addButton";

    /** Below this tint a color counts as gray, and at {@link #FULL} it takes the whole accent. */
    private static final double GRAY = 10, FULL = 30;

    /** How far around the color wheel from the theme's accent a color still counts as it, in degrees. */
    private static final double NEAR = 45;

    /** The hue taken for the accent when the theme's own is gray: Telegram's blue. */
    private static final double BLUE = 265;

    /** The lightest a light theme's own message bubbles go, so they stand out from the white ones beside them. */
    private static final double BUBBLE = 92;

    /** What a light theme's white pages and bars become: as light as the palette's own page color. */
    private static final double PAGE = 98;

    /** The pages and bars that take the palette's tint when a theme has them white. */
    private static final Set<String> PAGES = new HashSet<>(Arrays.asList(
            "windowBackgroundWhite", "windowBackgroundUnchecked", "actionBarDefault", "actionBarDefaultArchived",
            "actionBarDefaultSubmenuBackground", "actionBarActionModeDefault", "avatar_backgroundActionBarBlue",
            "chats_menuBackground", "dialogBackground", "chat_messagePanelBackground", "chat_emojiPanelBackground",
            "chat_topPanelBackground", "inappPlayerBackground", "glass_targetMainTabs", "glass_targetMainTopPanel"));

    /**
     * Left to Telegram by the start of their names: avatar and name colors, chart lines, calls,
     * Premium and stories, and what Telegram draws straight over a chat's wallpaper, which it tints
     * from the wallpaper itself.
     */
    private static final String[] KEPT = {"avatar_background2", "avatar_nameInMessage", "color_", "statisticChartLine",
            "voipgroup_", "premium", "gift_", "stories_circle", "chat_service", "chat_stickerReply"};

    /** Left to Telegram by their whole names. The first two aren't colors at all. */
    private static final Set<String> KEPT_KEYS = new HashSet<>(Arrays.asList(
            "wallpaperFileOffset", "chat_wallpaper_gradient_rotation",
            "avatar_backgroundRed", "avatar_backgroundOrange", "avatar_backgroundViolet", "avatar_backgroundGreen",
            "avatar_backgroundCyan", "avatar_backgroundBlue", "avatar_backgroundPink",
            "chat_outPollCorrectAnswer", "chat_outPollWrongAnswer"));

    private final double[][] accent, neutral;
    /** The theme's own accent hue, and how much its outgoing bubbles and what's on them are darkened. */
    private final double hue, drop;

    /**
     * @param accent the palette's accent from lightest to darkest
     * @param neutral the palette's gray from lightest to darkest
     * @param themeAccent the theme's {@link #ACCENT}
     * @param bubble the theme's own message bubble
     */
    PaletteColors(int[] accent, int[] neutral, int themeAccent, int bubble) {
        this.accent = ramp(accent);
        this.neutral = ramp(neutral);
        double[] from = lab(themeAccent);
        hue = tint(from) < GRAY ? BLUE : hue(from);
        double[] own = lab(bubble);
        drop = tint(own) < 4 ? 0 : Math.max(0, own[0] - BUBBLE);
    }

    /** Whether Telegram's own color stays for this key whatever the palette is. */
    static boolean kept(String key) {
        if (key == null || KEPT_KEYS.contains(key)) return true;
        for (String start : KEPT) if (key.startsWith(start)) return true;
        return false;
    }

    /**
     * Every color of a theme in the palette, by Telegram's id, with 0 where Telegram's own stays.
     *
     * @param names Telegram's name for each id, null for an id without one
     * @param stock the theme's color for each id
     */
    int[] all(String[] names, int[] stock) {
        int[] out = new int[stock.length];
        for (int id = 0; id < stock.length; id++) {
            if (kept(names[id])) continue;
            int color = color(names[id], stock[id]);
            if (color != stock[id]) out[id] = color;
        }
        return out;
    }

    /** [color] as key [key] shows it in the palette. A see-through color stays as it is. */
    int color(String key, int color) {
        if ((color >>> 24) == 0) return color;
        double[] from = lab(color);
        double light = from[0], tint = tint(from);
        if (light < 0.5) return color;
        if (light > 99.5 && tint < 1) return PAGES.contains(key) ? mix(color, PAGE, 0) : color;

        boolean own = key.startsWith("chat_out") || key.equals("chat_messageTextOut") || key.equals("chat_messageLinkOut");
        double share = Math.max(0, Math.min(1, (tint - GRAY) / (FULL - GRAY)));
        if (own) {
            // Green in the classic theme and blue in the others: whatever it is, it's yours, so it takes the accent.
            if (tint >= 4) share = 1;
            light = Math.max(0, light - drop);
        } else if (key.startsWith("chat_wallpaper")) {
            // A colored background stays clearly colored, and a near-gray one near gray.
            share = tint < GRAY ? 0 : Math.max(0.5, share);
        } else if (tint >= GRAY && gap(hue(from), hue) > NEAR) {
            return color;
        }
        return mix(color, light, share);
    }

    /** The palette's gray at [light] with [share] of its accent, as see-through as [like]. */
    private int mix(int like, double light, double share) {
        double[] gray = at(neutral, light), full = at(accent, light);
        return (like & 0xFF000000) | rgb(light, gray[1] + (full[1] - gray[1]) * share, gray[2] + (full[2] - gray[2]) * share);
    }

    /** The palette's colors in CIELAB, lightest first. */
    private static double[][] ramp(int[] colors) {
        double[][] out = new double[colors.length][];
        for (int i = 0; i < colors.length; i++) out[i] = lab(colors[i]);
        Arrays.sort(out, (a, b) -> Double.compare(b[0], a[0]));
        return out;
    }

    /** The ramp's tint at a lightness, between the two steps around it. */
    private static double[] at(double[][] ramp, double light) {
        if (light >= ramp[0][0]) return ramp[0];
        for (int i = 1; i < ramp.length; i++) {
            double[] above = ramp[i - 1], below = ramp[i];
            if (light < below[0]) continue;
            double way = above[0] - below[0] < 1e-6 ? 0 : (light - below[0]) / (above[0] - below[0]);
            return new double[]{light, below[1] + (above[1] - below[1]) * way, below[2] + (above[2] - below[2]) * way};
        }
        return ramp[ramp.length - 1];
    }

    static double tint(double[] lab) { return Math.hypot(lab[1], lab[2]); }

    static double hue(double[] lab) {
        double degrees = Math.toDegrees(Math.atan2(lab[2], lab[1]));
        return degrees < 0 ? degrees + 360 : degrees;
    }

    /** How far apart two hues are around the wheel, 0 to 180. */
    static double gap(double a, double b) {
        double apart = Math.abs(a - b) % 360;
        return apart > 180 ? 360 - apart : apart;
    }

    /** An sRGB color in CIELAB under daylight (D65), its alpha left out. */
    static double[] lab(int color) {
        double r = linear((color >> 16) & 0xFF), g = linear((color >> 8) & 0xFF), b = linear(color & 0xFF);
        double x = curve((0.4124564 * r + 0.3575761 * g + 0.1804375 * b) / 0.95047);
        double y = curve(0.2126729 * r + 0.7151522 * g + 0.0721750 * b);
        double z = curve((0.0193339 * r + 0.1191920 * g + 0.9503041 * b) / 1.08883);
        return new double[]{116 * y - 16, 500 * (x - y), 200 * (y - z)};
    }

    /** A CIELAB color as sRGB with no alpha. A tint the screen can't show is eased back until it can, so the lightness holds. */
    private static int rgb(double light, double a, double b) {
        for (double keep = 1; ; keep -= 0.05) {
            double[] linear = linearRgb(light, a * Math.max(0, keep), b * Math.max(0, keep));
            boolean fits = true;
            for (double channel : linear) fits &= channel > -0.0005 && channel < 1.0005;
            if (fits || keep <= 0) return (channel(linear[0]) << 16) | (channel(linear[1]) << 8) | channel(linear[2]);
        }
    }

    private static double[] linearRgb(double light, double a, double b) {
        double fy = (light + 16) / 116;
        double x = 0.95047 * uncurve(fy + a / 500), y = uncurve(fy), z = 1.08883 * uncurve(fy - b / 200);
        return new double[]{
                3.2404542 * x - 1.5371385 * y - 0.4985314 * z,
                -0.9692660 * x + 1.8760108 * y + 0.0415560 * z,
                0.0556434 * x - 0.2040259 * y + 1.0572252 * z};
    }

    private static double linear(int channel) {
        double v = channel / 255.0;
        return v <= 0.04045 ? v / 12.92 : Math.pow((v + 0.055) / 1.055, 2.4);
    }

    private static int channel(double linear) {
        double v = linear <= 0.0031308 ? 12.92 * linear : 1.055 * Math.pow(linear, 1 / 2.4) - 0.055;
        return (int) Math.round(255 * Math.max(0, Math.min(1, v)));
    }

    private static double curve(double t) { return t > 216.0 / 24389 ? Math.cbrt(t) : (24389.0 / 27 * t + 16) / 116; }

    private static double uncurve(double f) {
        double cube = f * f * f;
        return cube > 216.0 / 24389 ? cube : (116 * f - 16) * 27 / 24389;
    }
}
