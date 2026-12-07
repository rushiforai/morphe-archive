/*
 * Copyright 2026 KazeXor Patches contributors (Threads X0R)
 * Licensed under GPL-3.0.
 */
package app.zaxor.extension.threads.theme;

import android.content.Context;
import android.os.Build;

import app.zaxor.extension.threads.settings.Settings;
import app.zaxor.extension.threads.settings.SettingsStatus;
import app.zaxor.extension.threads.shared.Utils;
import app.zaxor.extension.threads.shared.settings.StringSetting;

/** Curated accent presets + Material You dynamic accent (API 31+) for Settings UI & Floating Tab Bar. */
public final class AccentColors {
    public static final String DEFAULT_BLUE = "blue";
    public static final String ELECTRIC_VIOLET = "violet";
    public static final String EMERALD = "emerald";
    public static final String CRIMSON_ROSE = "crimson";
    public static final String AMBER_GOLD = "amber";
    public static final String CYAN_NEON = "cyan";
    public static final String CORAL_PINK = "coral";
    public static final String MONOCHROME = "monochrome";
    public static final String DYNAMIC_MATERIAL_YOU = "dynamic";

    public static final StringSetting ACCENT_PRESET =
            new StringSetting("zaxor_threads_accent_preset", DEFAULT_BLUE, false);

    private AccentColors() {
    }

    public static boolean isActive() {
        return SettingsStatus.customAccentColor() && Utils.settingsReady() && Settings.CUSTOM_ACCENT_COLOR.get();
    }

    /** Primary accent ARGB (filled buttons, active switch, tab highlight tint). */
    public static int primaryArgb() {
        if (!isActive()) return 0xFF236BE7;
        return primaryForKey(ACCENT_PRESET.get(), Utils.getContext());
    }

    /** Lighter heading / icon ARGB guaranteed high contrast on #000000/#181818/#262626. */
    public static int headingArgb() {
        if (!isActive()) return 0xFF6AA7FF;
        return headingForKey(ACCENT_PRESET.get(), Utils.getContext());
    }

    public static int primaryForKey(String key, Context context) {
        if (key == null) return 0xFF236BE7;
        switch (key) {
            case ELECTRIC_VIOLET: return 0xFF7C4DFF;
            case EMERALD: return 0xFF1F9D55;
            case CRIMSON_ROSE: return 0xFFD93654;
            case AMBER_GOLD: return 0xFFD97706;
            case CYAN_NEON: return 0xFF0891B2;
            case CORAL_PINK: return 0xFFE11D74;
            case MONOCHROME: return 0xFF52525B;
            case DYNAMIC_MATERIAL_YOU: {
                int dyn = readSystemAccent(context, false);
                return dyn != 0 ? dyn : 0xFF236BE7;
            }
            case DEFAULT_BLUE:
            default: return 0xFF236BE7;
        }
    }

    public static int headingForKey(String key, Context context) {
        if (key == null) return 0xFF6AA7FF;
        switch (key) {
            case ELECTRIC_VIOLET: return 0xFFB388FF;
            case EMERALD: return 0xFF5CE08C;
            case CRIMSON_ROSE: return 0xFFFF758F;
            case AMBER_GOLD: return 0xFFFFB74D;
            case CYAN_NEON: return 0xFF4DD0E1;
            case CORAL_PINK: return 0xFFFF70A6;
            case MONOCHROME: return 0xFFD4D4D8;
            case DYNAMIC_MATERIAL_YOU: {
                int dyn = readSystemAccent(context, true);
                return dyn != 0 ? dyn : 0xFF6AA7FF;
            }
            case DEFAULT_BLUE:
            default: return 0xFF6AA7FF;
        }
    }

    private static int readSystemAccent(Context context, boolean lighter) {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.S || context == null) return 0;
        try {
            int resId = lighter ? android.R.color.system_accent1_200 : android.R.color.system_accent1_500;
            return context.getColor(resId);
        } catch (Throwable ignored) {
            return 0;
        }
    }

    public static String[] keys() {
        return new String[]{
                DEFAULT_BLUE, ELECTRIC_VIOLET, EMERALD, CRIMSON_ROSE,
                AMBER_GOLD, CYAN_NEON, CORAL_PINK, MONOCHROME, DYNAMIC_MATERIAL_YOU
        };
    }

    public static String labelFor(String key) {
        if (key == null) return "Threads X0R Blue";
        switch (key) {
            case ELECTRIC_VIOLET: return "Electric Violet";
            case EMERALD: return "Emerald Green";
            case CRIMSON_ROSE: return "Crimson Rose";
            case AMBER_GOLD: return "Amber Gold";
            case CYAN_NEON: return "Cyber Cyan";
            case CORAL_PINK: return "Coral Pink";
            case MONOCHROME: return "Monochrome Graphite";
            case DYNAMIC_MATERIAL_YOU: return "Dynamic (Material You)";
            case DEFAULT_BLUE:
            default: return "Threads X0R Blue";
        }
    }
}
