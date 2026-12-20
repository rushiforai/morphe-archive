/*
 * Copyright 2026 Morphe.
 * https://github.com/MorpheApp/morphe-patches/pull/6649
 * Modified for bin0culars-patches.
 *
 * See the included NOTICE file for GPLv3 Section 7 terms that apply to this code.
 */

package app.bin0culars.extension.reddit;

import android.content.Context;
import android.os.Build;

import java.util.Locale;

import app.bin0culars.extension.reddit.ThemePatch.ThemeAccent;
import app.bin0culars.extension.reddit.ThemePatch.ThemeBackground;
import app.bin0culars.extension.reddit.settings.BinocularsMods;

public enum ThemeColorPreset {
    REDDIT(new ModeColors(ThemeBackground.APP_DEFAULT, ThemeBackground.APP_DEFAULT, ThemeBackground.APP_DEFAULT),
            new ModeColors(ThemeBackground.APP_DEFAULT, ThemeBackground.APP_DEFAULT, ThemeBackground.APP_DEFAULT),
            ThemeAccent.APP_DEFAULT, null),
    AMOLED(new ModeColors(ThemeBackground.APP_DEFAULT, ThemeBackground.APP_DEFAULT, ThemeBackground.APP_DEFAULT),
            new ModeColors(ThemeBackground.PURE_BLACK, ThemeBackground.PURE_BLACK, ThemeBackground.APP_DEFAULT),
            ThemeAccent.APP_DEFAULT, null),
    WALLPAPER(new ModeColors(ThemeBackground.MATERIAL_YOU_NEUTRAL, ThemeBackground.APP_DEFAULT, ThemeBackground.MATERIAL_YOU_SECONDARY),
            new ModeColors(ThemeBackground.MATERIAL_YOU_NEUTRAL, ThemeBackground.APP_DEFAULT, ThemeBackground.MATERIAL_YOU_SECONDARY),
            ThemeAccent.MATERIAL_YOU_PRIMARY, null),
    CATPPUCCIN(new ModeColors(ThemeBackground.CATPPUCCIN, ThemeBackground.CUSTOM, ThemeBackground.APP_DEFAULT, "#DCE0E8"),
            new ModeColors(ThemeBackground.CATPPUCCIN, ThemeBackground.CUSTOM, ThemeBackground.APP_DEFAULT, "#11111B"),
            ThemeAccent.CUSTOM, "#8839EF"),
    ROSE(new ModeColors(ThemeBackground.PINK, ThemeBackground.CUSTOM, ThemeBackground.APP_DEFAULT, "#F8BBD0"),
            new ModeColors(ThemeBackground.PINK, ThemeBackground.CUSTOM, ThemeBackground.APP_DEFAULT, "#1C0E15"),
            ThemeAccent.CUSTOM, "#D81B60"),
    OCEAN(new ModeColors(ThemeBackground.BLUE, ThemeBackground.CUSTOM, ThemeBackground.APP_DEFAULT, "#C9DDFA"),
            new ModeColors(ThemeBackground.BLUE, ThemeBackground.CUSTOM, ThemeBackground.APP_DEFAULT, "#0B1420"),
            ThemeAccent.CUSTOM, "#1E66F5"),
    FOREST(new ModeColors(ThemeBackground.GREEN, ThemeBackground.CUSTOM, ThemeBackground.APP_DEFAULT, "#CDE8D4"),
            new ModeColors(ThemeBackground.GREEN, ThemeBackground.CUSTOM, ThemeBackground.APP_DEFAULT, "#0B1710"),
            ThemeAccent.CUSTOM, "#2E7D32");

    public static final class ModeColors {
        final ThemeBackground background;
        final ThemeBackground canvas;
        final ThemeBackground boxes;
        final String canvasColor;

        ModeColors(ThemeBackground background, ThemeBackground canvas, ThemeBackground boxes) {
            this(background, canvas, boxes, null);
        }

        ModeColors(ThemeBackground background, ThemeBackground canvas,
                   ThemeBackground boxes, String canvasColor) {
            this.background = background;
            this.canvas = canvas;
            this.boxes = boxes;
            this.canvasColor = canvasColor;
        }
    }

    public static final class PreviewColors {
        final int background;
        final int canvas;
        final int boxes;
        final int foreground;
        final int upvote;
        final int outline;

        PreviewColors(int background, int canvas, int boxes,
                      int foreground, int upvote, int outline) {
            this.background = background;
            this.canvas = canvas;
            this.boxes = boxes;
            this.foreground = foreground;
            this.upvote = upvote;
            this.outline = outline;
        }
    }

    final ModeColors light;
    final ModeColors dark;
    final ThemeAccent accent;
    final String accentColor;

    ThemeColorPreset(ModeColors light, ModeColors dark, ThemeAccent accent, String accentColor) {
        this.light = light;
        this.dark = dark;
        this.accent = accent;
        this.accentColor = accentColor;
    }

    public boolean isAvailable() {
        return this != WALLPAPER || Build.VERSION.SDK_INT >= Build.VERSION_CODES.S;
    }

    public String getName(Context context) {
        return BinocularsMods.getString(
                context, "bin0culars_theme_card_" + name().toLowerCase(Locale.ROOT));
    }

    public PreviewColors getPreviewColors(boolean darkMode) {
        return ThemePatch.getPreviewColors(this, darkMode);
    }

    public void apply() {
        saveBackground(ThemePatch.KEY_LIGHT, light.background);
        saveBackground(ThemePatch.KEY_LIGHT_CANVAS, light.canvas);
        if (light.canvasColor != null) {
            BinocularsMods.putStoredString(ThemePatch.KEY_LIGHT_CANVAS + "_text", light.canvasColor);
        }
        saveBackground(ThemePatch.KEY_LIGHT_SECONDARY, light.boxes);
        saveBackground(ThemePatch.KEY_DARK, dark.background);
        saveBackground(ThemePatch.KEY_DARK_CANVAS, dark.canvas);
        if (dark.canvasColor != null) {
            BinocularsMods.putStoredString(ThemePatch.KEY_DARK_CANVAS + "_text", dark.canvasColor);
        }
        saveBackground(ThemePatch.KEY_DARK_SECONDARY, dark.boxes);
        if (ThemePatch.isAccentSupported()) {
            BinocularsMods.putStoredString(
                    ThemePatch.KEY_ACCENT, accent.name().toLowerCase(Locale.ROOT));
            if (accentColor != null) {
                BinocularsMods.putStoredString(ThemePatch.KEY_ACCENT + "_text", accentColor);
            }
        }
    }

    public boolean matches() {
        return ThemePatch.getBackgroundSetting(ThemePatch.KEY_LIGHT) == light.background
                && ThemePatch.getBackgroundSetting(ThemePatch.KEY_LIGHT_CANVAS) == light.canvas
                && matchesHex(ThemePatch.KEY_LIGHT_CANVAS, light.canvasColor)
                && ThemePatch.getBackgroundSetting(ThemePatch.KEY_LIGHT_SECONDARY) == light.boxes
                && ThemePatch.getBackgroundSetting(ThemePatch.KEY_DARK) == dark.background
                && ThemePatch.getBackgroundSetting(ThemePatch.KEY_DARK_CANVAS) == dark.canvas
                && matchesHex(ThemePatch.KEY_DARK_CANVAS, dark.canvasColor)
                && ThemePatch.getBackgroundSetting(ThemePatch.KEY_DARK_SECONDARY) == dark.boxes
                && (!ThemePatch.isAccentSupported()
                || (ThemePatch.getAccent() == accent
                && matchesHex(ThemePatch.KEY_ACCENT, accentColor)));
    }

    private static void saveBackground(String key, ThemeBackground value) {
        BinocularsMods.putStoredString(key, value.name().toLowerCase(Locale.ROOT));
    }

    private static boolean matchesHex(String key, String expected) {
        return expected == null || expected.equalsIgnoreCase(BinocularsMods.getChoiceText(key));
    }
}
