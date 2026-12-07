/*
 * Copyright 2026 KazeXor Patches contributors (Threads X0R)
 * Licensed under GPL-3.0.
 */
package app.zaxor.extension.threads.theme;

import app.zaxor.extension.threads.settings.SettingsStatus;
import app.zaxor.extension.threads.shared.Utils;
import app.zaxor.extension.threads.shared.settings.StringSetting;

/** Curated dark surface palettes extending Pure Black dark mode. */
public final class ThemePalettes {
    public static final String AMOLED = "amoled";
    public static final String CATPPUCCIN = "catppuccin";
    public static final String NORD = "nord";
    public static final String TOKYO_NIGHT = "tokyo_night";
    public static final String MIDNIGHT_OCEAN = "midnight_ocean";
    public static final String DRACULA = "dracula";

    public static final StringSetting DARK_PALETTE =
            new StringSetting("zaxor_threads_dark_palette", AMOLED, true);

    private ThemePalettes() {
    }

    /** Returns ARGB 0xFFrrggbbL for the selected dark palette, defaulting to pure black #000000. */
    public static long selectedArgb() {
        if (!SettingsStatus.darkThemePalettes() || !Utils.settingsReady()) return 0xFF000000L;
        return argbForKey(DARK_PALETTE.get());
    }

    public static long argbForKey(String key) {
        if (key == null) return 0xFF000000L;
        switch (key) {
            case CATPPUCCIN: return 0xFF1E1E2EL;
            case NORD: return 0xFF2E3440L;
            case TOKYO_NIGHT: return 0xFF1A1B26L;
            case MIDNIGHT_OCEAN: return 0xFF0B1120L;
            case DRACULA: return 0xFF282A36L;
            case AMOLED:
            default: return 0xFF000000L;
        }
    }

    public static String[] keys() {
        return new String[]{AMOLED, CATPPUCCIN, NORD, TOKYO_NIGHT, MIDNIGHT_OCEAN, DRACULA};
    }

    public static String labelFor(String key) {
        if (key == null) return "AMOLED Pure Black (#000000)";
        switch (key) {
            case CATPPUCCIN: return "Catppuccin Mocha (#1E1E2E)";
            case NORD: return "Nord Polar Night (#2E3440)";
            case TOKYO_NIGHT: return "Tokyo Night (#1A1B26)";
            case MIDNIGHT_OCEAN: return "Midnight Ocean (#0B1120)";
            case DRACULA: return "Dracula (#282A36)";
            case AMOLED:
            default: return "AMOLED Pure Black (#000000)";
        }
    }
}
