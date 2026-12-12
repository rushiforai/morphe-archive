/*
 * KazeXor Patches — Copyright (C) 2026 k4z3x0r (https://github.com/k4z3x0r/kazexor-patches)
 * SPDX-License-Identifier: GPL-3.0-or-later
 *
 * Subject to GPL-3.0 Section 7(b) & 7(c) additional terms in NOTICE:
 * Any redistribution, fork, or derivative work MUST preserve this notice
 * and visibly credit https://github.com/k4z3x0r/kazexor-patches.
 */
// extensions/locket/src/main/java/app/zaxor/extension/locket/LocketAccentColorEngine.java
// Java / Android API 26+ / Clean-room KazeXor WCAG-contrast palette & accent color engine

package app.zaxor.extension.locket;

import java.util.Locale;

/**
 * Clean-room KazeXor accent color & WCAG 2.1 relative-luminance contrast engine powering both
 * build-time palette substitution and live native Studio / VIP Widget Glow / HUD surfaces.
 */
@SuppressWarnings("unused")
public final class LocketAccentColorEngine {

    public static final String HEX_LOCKET_GOLD = "#FFD871";
    public static final String HEX_HOT_PINK = "#FF2D65";
    public static final String HEX_CYBER_CYAN = "#19F1FF";
    public static final String HEX_NEON_LIME = "#88FF6A";
    public static final String HEX_ROYAL_LAVENDER = "#EAAAFF";
    public static final String HEX_PURE_AMBER = "#FFB800";
    public static final String HEX_PEARL_WHITE = "#FFFFFF";
    public static final String HEX_OBSIDIAN = "#000000";
    public static final String HEX_SAKURA_BLUSH = "#FF7EB6";
    public static final String HEX_ELECTRIC_VIOLET = "#A855F7";
    public static final String HEX_MINT_AURORA = "#34D399";
    public static final String HEX_SUNSET_CORAL = "#FF6B4A";

    public static final int INK_DARK_ARGB = 0xFF121216;
    public static final int INK_LIGHT_ARGB = 0xFFFFFFFF;
    private static final int OBSIDIAN_GLOW_ARGB = 0xFF9E9EA8;

    public enum PaletteSwatch {
        LOCKET_GOLD(HEX_LOCKET_GOLD, 0xFFFFD871, "Vàng Locket", "Locket Gold", 0xFFFFD871),
        HOT_PINK(HEX_HOT_PINK, 0xFFFF2D65, "Hồng Neon", "Hot Pink", 0xFFFF2D65),
        CYBER_CYAN(HEX_CYBER_CYAN, 0xFF19F1FF, "Xanh Cyber", "Cyber Cyan", 0xFF19F1FF),
        NEON_LIME(HEX_NEON_LIME, 0xFF88FF6A, "Xanh Chanh", "Neon Lime", 0xFF88FF6A),
        ROYAL_LAVENDER(HEX_ROYAL_LAVENDER, 0xFFEAAAFF, "Tím Lavender", "Lavender", 0xFFEAAAFF),
        PURE_AMBER(HEX_PURE_AMBER, 0xFFFFB800, "Vàng Hổ Phách", "Pure Amber", 0xFFFFB800),
        PEARL_WHITE(HEX_PEARL_WHITE, 0xFFFFFFFF, "Trắng Ngọc", "Pearl White", 0xFFFFFFFF),
        OBSIDIAN(HEX_OBSIDIAN, 0xFF000000, "Đen Obsidian", "Obsidian", OBSIDIAN_GLOW_ARGB),
        SAKURA_BLUSH(HEX_SAKURA_BLUSH, 0xFFFF7EB6, "Hồng Sakura", "Sakura Blush", 0xFFFF7EB6),
        ELECTRIC_VIOLET(HEX_ELECTRIC_VIOLET, 0xFFA855F7, "Tím Điện Quang", "Electric Violet", 0xFFA855F7),
        MINT_AURORA(HEX_MINT_AURORA, 0xFF34D399, "Bạc Hà Aurora", "Mint Aurora", 0xFF34D399),
        SUNSET_CORAL(HEX_SUNSET_CORAL, 0xFFFF6B4A, "San Hô Hoàng Hôn", "Sunset Coral", 0xFFFF6B4A);

        public final String hex;
        public final int argb;
        public final String nameVi;
        public final String nameEn;
        public final int glowSafeArgb;

        PaletteSwatch(String hex, int argb, String nameVi, String nameEn, int glowSafeArgb) {
            this.hex = hex;
            this.argb = argb;
            this.nameVi = nameVi;
            this.nameEn = nameEn;
            this.glowSafeArgb = glowSafeArgb;
        }
    }

    public static final String[] PALETTE_HEX = {
            HEX_LOCKET_GOLD,
            HEX_HOT_PINK,
            HEX_CYBER_CYAN,
            HEX_NEON_LIME,
            HEX_ROYAL_LAVENDER,
            HEX_PURE_AMBER,
            HEX_PEARL_WHITE,
            HEX_OBSIDIAN,
            HEX_SAKURA_BLUSH,
            HEX_ELECTRIC_VIOLET,
            HEX_MINT_AURORA,
            HEX_SUNSET_CORAL,
    };

    private LocketAccentColorEngine() {
    }

    public static PaletteSwatch resolveSwatch(String rawHex) {
        if (rawHex != null) {
            String upper = rawHex.trim().toUpperCase(Locale.ROOT);
            for (PaletteSwatch s : PaletteSwatch.values()) {
                if (s.hex.equals(upper)) {
                    return s;
                }
            }
        }
        return PaletteSwatch.LOCKET_GOLD;
    }

    public static boolean isCustomAccentActive() {
        return !LocketPatchesSettings.isPaused()
                && LocketPatchesSettings.isApplied(LocketPatchFeature.CUSTOM_GOLD_COLOR)
                && LocketPatchesSettings.isActive(LocketPatchFeature.CUSTOM_GOLD_COLOR);
    }

    public static String getActiveHex() {
        if (!isCustomAccentActive()) {
            return HEX_LOCKET_GOLD;
        }
        return normalizeHex(LocketPatchesSettings.getOptionString(LocketPatchOption.GOLD_ACCENT_COLOR));
    }

    public static int getActiveAccentArgb() {
        String hex = getActiveHex();
        PaletteSwatch known = findSwatchOrNull(hex);
        if (known != null) {
            return known == PaletteSwatch.LOCKET_GOLD ? LocketTheme.COLOR_GOLD : known.glowSafeArgb;
        }
        int parsed = parseHexArgb(hex, LocketTheme.COLOR_GOLD);
        // Ensure ultra-dark custom accents remain legible on dark surfaces when used as glow/text.
        return relativeLuminance(parsed) < 0.04 ? blendTowardsWhite(parsed, 0.55f) : parsed;
    }

    public static int getActiveTintArgb() {
        return withAlpha(getActiveAccentArgb(), 0x26);
    }

    public static int withAlpha(int argb, int alphaByte) {
        int a = Math.max(0, Math.min(255, alphaByte));
        return (a << 24) | (argb & 0x00FFFFFF);
    }

    /** Returns normalized {@code #RRGGBB} for any valid 6-digit hex, or {@code null} if invalid. */
    public static String normalizeValidHexOrNull(String raw) {
        if (raw == null) {
            return null;
        }
        String s = raw.trim().toUpperCase(Locale.ROOT);
        if (s.startsWith("#")) {
            s = s.substring(1);
        }
        if (s.length() != 6) {
            return null;
        }
        for (int i = 0; i < 6; i++) {
            char ch = s.charAt(i);
            boolean hex = (ch >= '0' && ch <= '9') || (ch >= 'A' && ch <= 'F');
            if (!hex) {
                return null;
            }
        }
        return "#" + s;
    }

    private static PaletteSwatch findSwatchOrNull(String rawHex) {
        String clean = normalizeValidHexOrNull(rawHex);
        if (clean == null) {
            return null;
        }
        for (PaletteSwatch s : PaletteSwatch.values()) {
            if (s.hex.equals(clean)) {
                return s;
            }
        }
        return null;
    }

    public static String normalizeHex(String raw) {
        String valid = normalizeValidHexOrNull(raw);
        return valid != null ? valid : HEX_LOCKET_GOLD;
    }

    /** Pure-JVM sRGB WCAG 2.1 relative luminance in {@code [0.0, 1.0]}. */
    public static double relativeLuminance(int argb) {
        double r = linearizeChannel(((argb >>> 16) & 0xFF) / 255.0);
        double g = linearizeChannel(((argb >>> 8) & 0xFF) / 255.0);
        double b = linearizeChannel((argb & 0xFF) / 255.0);
        return 0.2126 * r + 0.7152 * g + 0.0722 * b;
    }

    /** Pure-JVM WCAG 2.1 contrast ratio in {@code [1.0, 21.0]}. */
    public static double contrastRatio(int fgArgb, int bgArgb) {
        double l1 = relativeLuminance(fgArgb);
        double l2 = relativeLuminance(bgArgb);
        double lighter = Math.max(l1, l2);
        double darker = Math.min(l1, l2);
        return (lighter + 0.05) / (darker + 0.05);
    }

    /** Picks dark or light ink maximizing WCAG readability on [surfaceArgb]. */
    public static int pickReadableOnColor(int surfaceArgb) {
        double onDark = contrastRatio(INK_DARK_ARGB, surfaceArgb);
        double onLight = contrastRatio(INK_LIGHT_ARGB, surfaceArgb);
        return onDark >= onLight ? INK_DARK_ARGB : INK_LIGHT_ARGB;
    }

    public static int parseHexArgb(String hex, int fallback) {
        if (hex == null) {
            return fallback;
        }
        String s = hex.trim();
        if (s.startsWith("#")) {
            s = s.substring(1);
        }
        if (s.length() != 6) {
            return fallback;
        }
        try {
            int rgb = Integer.parseInt(s, 16);
            return 0xFF000000 | (rgb & 0x00FFFFFF);
        } catch (NumberFormatException ignored) {
            return fallback;
        }
    }

    public static int lerpColor(int fromArgb, int toArgb, float factor) {
        float f = Math.max(0f, Math.min(1f, factor));
        int fr = (fromArgb >>> 16) & 0xFF;
        int fg = (fromArgb >>> 8) & 0xFF;
        int fb = fromArgb & 0xFF;
        int tr = (toArgb >>> 16) & 0xFF;
        int tg = (toArgb >>> 8) & 0xFF;
        int tb = toArgb & 0xFF;
        int nr = Math.round(fr + (tr - fr) * f);
        int ng = Math.round(fg + (tg - fg) * f);
        int nb = Math.round(fb + (tb - fb) * f);
        return 0xFF000000 | (nr << 16) | (ng << 8) | nb;
    }

    public static int blendTowardsWhite(int argb, float factor) {
        return lerpColor(argb, 0xFFFFFFFF, factor);
    }

    public static int blendTowardsBlack(int argb, float factor) {
        return lerpColor(argb, 0xFF000000, factor);
    }

    public static String displayName(String hex, boolean isVi) {
        PaletteSwatch swatch = findSwatchOrNull(hex);
        if (swatch != null) {
            return isVi ? swatch.nameVi : swatch.nameEn;
        }
        String clean = normalizeValidHexOrNull(hex);
        if (clean != null) {
            return isVi ? ("Tùy chọn " + clean) : ("Custom " + clean);
        }
        return isVi ? PaletteSwatch.LOCKET_GOLD.nameVi : PaletteSwatch.LOCKET_GOLD.nameEn;
    }

    private static double linearizeChannel(double srgb) {
        return srgb <= 0.03928 ? srgb / 12.92 : Math.pow((srgb + 0.055) / 1.055, 2.4);
    }
}
