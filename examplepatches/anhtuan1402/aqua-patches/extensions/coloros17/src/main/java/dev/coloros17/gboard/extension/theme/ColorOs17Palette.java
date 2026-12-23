package dev.coloros17.gboard.extension.theme;

import android.content.Context;
import android.content.res.Configuration;
import android.graphics.Color;

/**
 * Resolved ColorOS 17 keyboard color and contour tokens for the active Dark/Light theme
 * and user configuration.
 */
public final class ColorOs17Palette {
    public final boolean dark;
    public final int tier;
    public final int panelFill;
    public final int letterKeyFill;
    public final int modifierKeyFill;
    public final int modifierActivatedFill;
    public final int spaceKeyFill;
    public final int circlePillFill;
    public final int chipFill;
    public final int popupFill;
    public final int enterAccent;
    public final int enterForeground;
    public final int primaryText;
    public final int secondaryText;
    public final float panelContourLineAlpha;
    public final float panelInnerGlowAlpha;
    public final float keyContourLineAlpha;
    public final float keyInnerGlowAlpha;
    public final float circleContourLineAlpha;
    public final float circleInnerGlowAlpha;
    public final float actionContourLineAlpha;
    public final int keyShadowColor;
    public final int configVersion;

    private ColorOs17Palette(
            boolean dark,
            int tier,
            int panelFill,
            int letterKeyFill,
            int modifierKeyFill,
            int modifierActivatedFill,
            int spaceKeyFill,
            int circlePillFill,
            int chipFill,
            int popupFill,
            int enterAccent,
            int enterForeground,
            int primaryText,
            int secondaryText,
            float panelContourLineAlpha,
            float panelInnerGlowAlpha,
            float keyContourLineAlpha,
            float keyInnerGlowAlpha,
            float circleContourLineAlpha,
            float circleInnerGlowAlpha,
            float actionContourLineAlpha,
            int keyShadowColor,
            int configVersion) {
        this.dark = dark;
        this.tier = tier;
        this.panelFill = panelFill;
        this.letterKeyFill = letterKeyFill;
        this.modifierKeyFill = modifierKeyFill;
        this.modifierActivatedFill = modifierActivatedFill;
        this.spaceKeyFill = spaceKeyFill;
        this.circlePillFill = circlePillFill;
        this.chipFill = chipFill;
        this.popupFill = popupFill;
        this.enterAccent = enterAccent;
        this.enterForeground = enterForeground;
        this.primaryText = primaryText;
        this.secondaryText = secondaryText;
        this.panelContourLineAlpha = panelContourLineAlpha;
        this.panelInnerGlowAlpha = panelInnerGlowAlpha;
        this.keyContourLineAlpha = keyContourLineAlpha;
        this.keyInnerGlowAlpha = keyInnerGlowAlpha;
        this.circleContourLineAlpha = circleContourLineAlpha;
        this.circleInnerGlowAlpha = circleInnerGlowAlpha;
        this.actionContourLineAlpha = actionContourLineAlpha;
        this.keyShadowColor = keyShadowColor;
        this.configVersion = configVersion;
    }

    public static boolean resolveDarkMode(Context context, ColorOs17Prefs.Config cfg) {
        if (cfg.themeMode == ColorOs17Prefs.THEME_DARK) return true;
        if (cfg.themeMode == ColorOs17Prefs.THEME_LIGHT) return false;
        if (context == null) return true;
        try {
            int uiMode = context.getResources().getConfiguration().uiMode
                    & Configuration.UI_MODE_NIGHT_MASK;
            return uiMode == Configuration.UI_MODE_NIGHT_YES;
        } catch (Throwable ignored) {
            return true;
        }
    }

    public static int resolveEnterAccent(Context context, ColorOs17Prefs.Config cfg, boolean dark) {
        switch (cfg.enterAccentMode) {
            case ColorOs17Prefs.ACCENT_COUI_BLUE:
                return dark ? HctColorUtil.COUI_BLUE_DARK : HctColorUtil.COUI_BLUE_LIGHT;
            case ColorOs17Prefs.ACCENT_ROSE_PINK:
                return HctColorUtil.ROSE_PINK;
            case ColorOs17Prefs.ACCENT_EMERALD:
                return HctColorUtil.EMERALD;
            case ColorOs17Prefs.ACCENT_AMBER:
                return HctColorUtil.AMBER;
            case ColorOs17Prefs.ACCENT_CUSTOM:
                return cfg.enterCustomColor | 0xFF000000;
            case ColorOs17Prefs.ACCENT_MONET:
            default: {
                int raw = HctColorUtil.readSystemMonetAccent(context, dark);
                return cfg.enterMonetBoost ? HctColorUtil.enhanceColorOsAccent(raw, dark) : raw;
            }
        }
    }

    public static ColorOs17Palette resolve(Context context, ColorOs17Prefs.Config cfg) {
        boolean dark = resolveDarkMode(context, cfg);
        int tier = cfg.effectiveTier(context);
        boolean solid = tier == ColorOs17Prefs.TIER_SOLID;
        float contourScale = cfg.contourScale();

        int enterAccent = resolveEnterAccent(context, cfg, dark);
        boolean enterMatchesKeys = cfg.enterAccentMode == ColorOs17Prefs.ACCENT_MATCH_KEYS;
        int enterFg = enterMatchesKeys
                ? (dark ? 0xF2FFFFFF : 0xE6000000)
                : HctColorUtil.contrastForeground(enterAccent);

        if (dark) {
            // Smoked dark obsidian frosted glass: deeper base opacity keeps keys and labels
            // crisp and legible even over a pure white underlying screen while preserving blur.
            int panelAlpha = solid ? 255
                    : (cfg.panelOpacity >= 0 ? percentToAlpha(cfg.panelOpacity) : 216);
            int letterAlpha = solid ? 255
                    : (cfg.keyOpacity >= 0 ? percentToAlpha(cfg.keyOpacity) : 28);
            int modAlpha = solid ? 255 : Math.max(14, Math.round(letterAlpha * 0.64f));
            int spaceAlpha = solid ? 255 : Math.max(20, Math.round(letterAlpha * 0.90f));
            int pillAlpha = solid ? 255 : Math.max(16, Math.round(letterAlpha * 0.78f));

            int panelFill = Color.argb(panelAlpha, 0x0C, 0x0D, 0x10);
            int letterFill = solid ? 0xFF28282C : Color.argb(letterAlpha, 0xFF, 0xFF, 0xFF);
            int modFill = solid ? 0xFF202126 : Color.argb(modAlpha, 0xE8, 0xEC, 0xF4);
            int modActiveFill = solid ? 0xFF34343A : Color.argb(Math.min(64, letterAlpha + 18), 0xF5, 0xF6, 0xFA);
            int spaceFill = solid ? 0xFF27272B : Color.argb(spaceAlpha, 0xFF, 0xFF, 0xFF);
            int pillFill = solid ? 0xFF232327 : Color.argb(pillAlpha, 0xFF, 0xFF, 0xFF);
            int chipFill = solid ? 0xFF232327 : Color.argb(Math.max(16, Math.round(letterAlpha * 0.74f)), 0xF5, 0xF6, 0xFA);
            int popupFill = solid ? 0xFF2E2E34 : 0xF0222328;

            return new ColorOs17Palette(
                    true,
                    tier,
                    panelFill,
                    letterFill,
                    modFill,
                    modActiveFill,
                    spaceFill,
                    pillFill,
                    chipFill,
                    popupFill,
                    enterAccent,
                    enterFg,
                    0xF5FFFFFF,
                    0xBAFFFFFF,
                    (solid ? 0.12f : 0.22f) * contourScale,
                    (solid ? 0.02f : 0.032f) * contourScale,
                    (solid ? 0.075f : 0.105f) * contourScale,
                    (solid ? 0.025f : 0.048f) * contourScale,
                    (solid ? 0.085f : 0.105f) * contourScale,
                    (solid ? 0.03f : 0.048f) * contourScale,
                    (solid ? 0.08f : 0.145f) * contourScale,
                    0x2A000000,
                    cfg.version
            );
        } else {
            // Light frosted glass tokens: cooler, deeper tray tint so white keys and panel
            // stay crisp and legible even over a pure white underlying screen.
            int panelAlpha = solid ? 255
                    : (cfg.panelOpacity >= 0 ? percentToAlpha(cfg.panelOpacity) : 216);
            int letterAlpha = solid ? 255
                    : (cfg.keyOpacity >= 0 ? percentToAlpha(cfg.keyOpacity) : 244);
            int modAlpha = solid ? 255 : Math.max(140, Math.round(letterAlpha * 0.84f));
            int spaceAlpha = solid ? 255 : Math.min(248, letterAlpha + 4);
            int pillAlpha = solid ? 255 : Math.max(200, Math.round(letterAlpha * 0.96f));

            int panelFill = Color.argb(panelAlpha, 0xD2, 0xD7, 0xE2);
            int letterFill = Color.argb(letterAlpha, 0xFF, 0xFF, 0xFF);
            int modFill = solid ? 0xFFC5CCD8 : Color.argb(modAlpha, 0xBE, 0xC6, 0xD4);
            int modActiveFill = solid ? 0xFFFFFFFF : Color.argb(248, 0xFF, 0xFF, 0xFF);
            int spaceFill = Color.argb(spaceAlpha, 0xFF, 0xFF, 0xFF);
            int pillFill = Color.argb(pillAlpha, 0xFF, 0xFF, 0xFF);
            int chipFill = Color.argb(Math.max(180, Math.round(letterAlpha * 0.92f)), 0xFF, 0xFF, 0xFF);
            int popupFill = solid ? 0xFFFFFFFF : 0xF5FFFFFF;

            return new ColorOs17Palette(
                    false,
                    tier,
                    panelFill,
                    letterFill,
                    modFill,
                    modActiveFill,
                    spaceFill,
                    pillFill,
                    chipFill,
                    popupFill,
                    enterAccent,
                    enterFg,
                    0xE6000000,
                    0x8A000000,
                    (solid ? 0.25f : 0.62f) * contourScale,
                    (solid ? 0.04f : 0.14f) * contourScale,
                    (solid ? 0.30f : 0.65f) * contourScale,
                    (solid ? 0.04f : 0.12f) * contourScale,
                    (solid ? 0.34f : 0.70f) * contourScale,
                    (solid ? 0.04f : 0.13f) * contourScale,
                    (solid ? 0.16f : 0.28f) * contourScale,
                    0,
                    cfg.version
            );
        }
    }

    private static int percentToAlpha(int percent) {
        return Math.max(0, Math.min(255, Math.round(percent * 255f / 100f)));
    }
}
