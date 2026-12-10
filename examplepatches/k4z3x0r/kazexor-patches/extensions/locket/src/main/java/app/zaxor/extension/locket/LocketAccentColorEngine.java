/*
 * KazeXor Patches modifications — Copyright (C) 2026 k4z3x0r (https://github.com/k4z3x0r/kazexor-patches)
 * SPDX-License-Identifier: GPL-3.0-or-later
 *
 * Subject to GPL-3.0 Section 7(b) & 7(c) additional terms in NOTICE:
 * Any redistribution, fork, or derivative work MUST preserve this notice
 * and visibly credit https://github.com/k4z3x0r/kazexor-patches.
 */
// extensions/locket/src/main/java/app/zaxor/extension/locket/LocketAccentColorEngine.java
// Java / Android API 26+ / Curated Gold theme & live native accent color palette engine
// Clean-room palette inspired by toidicakhia/morphe-app-patches (GPL-3.0).
// Modified by https://github.com/k4z3x0r/kazexor-patches

package app.zaxor.extension.locket;

import java.util.Locale;

/**
 * Manages the active Gold / Accent palette across Locket's build-time Gold theme rewrite and live
 * native Studio / VIP Widget Glow / HUD surfaces.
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

    public static final String[] PALETTE_HEX = {
            HEX_LOCKET_GOLD,
            HEX_HOT_PINK,
            HEX_CYBER_CYAN,
            HEX_NEON_LIME,
            HEX_ROYAL_LAVENDER,
            HEX_PURE_AMBER,
            HEX_PEARL_WHITE,
            HEX_OBSIDIAN,
    };

    private LocketAccentColorEngine() {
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
        String raw = LocketPatchesSettings.getOptionString(LocketPatchOption.GOLD_ACCENT_COLOR);
        return normalizeHex(raw);
    }

    /** Returns ARGB accent color safe for native UI/glow drawing (maps Obsidian to soft graphite glow). */
    public static int getActiveAccentArgb() {
        String hex = getActiveHex();
        if (HEX_OBSIDIAN.equals(hex)) {
            return 0xFF9E9EA8; // Readable metallic slate on dark backgrounds
        }
        if (HEX_LOCKET_GOLD.equals(hex)) {
            return LocketTheme.COLOR_GOLD;
        }
        return parseHexArgb(hex, LocketTheme.COLOR_GOLD);
    }

    public static int getActiveTintArgb() {
        int argb = getActiveAccentArgb();
        return (0x26 << 24) | (argb & 0x00FFFFFF);
    }

    public static String normalizeHex(String raw) {
        if (raw == null) {
            return HEX_LOCKET_GOLD;
        }
        String clean = raw.trim().toUpperCase(Locale.US);
        for (String h : PALETTE_HEX) {
            if (h.equals(clean)) {
                return h;
            }
        }
        return HEX_LOCKET_GOLD;
    }

    /** Pure-JVM hex color parser (`#RRGGBB` -> `0xFFRRGGBB`) without needing Android Color stub. */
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

    public static int blendTowardsWhite(int argb, float factor) {
        float f = Math.max(0f, Math.min(1f, factor));
        int r = (argb >>> 16) & 0xFF;
        int g = (argb >>> 8) & 0xFF;
        int b = argb & 0xFF;
        int nr = Math.round(r + (255 - r) * f);
        int ng = Math.round(g + (255 - g) * f);
        int nb = Math.round(b + (255 - b) * f);
        return 0xFF000000 | (nr << 16) | (ng << 8) | nb;
    }

    public static int blendTowardsBlack(int argb, float factor) {
        float f = Math.max(0f, Math.min(1f, factor));
        int r = (argb >>> 16) & 0xFF;
        int g = (argb >>> 8) & 0xFF;
        int b = argb & 0xFF;
        int nr = Math.round(r * (1f - f));
        int ng = Math.round(g * (1f - f));
        int nb = Math.round(b * (1f - f));
        return 0xFF000000 | (nr << 16) | (ng << 8) | nb;
    }

    public static String displayName(String hex, boolean isVi) {
        String norm = normalizeHex(hex);
        switch (norm) {
            case HEX_HOT_PINK:
                return isVi ? "Hồng Neon" : "Hot Pink";
            case HEX_CYBER_CYAN:
                return isVi ? "Xanh Cyber" : "Cyber Cyan";
            case HEX_NEON_LIME:
                return isVi ? "Xanh Chanh" : "Neon Lime";
            case HEX_ROYAL_LAVENDER:
                return isVi ? "Tím Lavender" : "Lavender";
            case HEX_PURE_AMBER:
                return isVi ? "Vàng Hổ Phách" : "Pure Amber";
            case HEX_PEARL_WHITE:
                return isVi ? "Trắng Ngọc" : "Pearl White";
            case HEX_OBSIDIAN:
                return isVi ? "Đen Obsidian" : "Obsidian";
            case HEX_LOCKET_GOLD:
            default:
                return isVi ? "Vàng Locket" : "Locket Gold";
        }
    }
}
