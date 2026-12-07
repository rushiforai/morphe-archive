/*
 * Copyright 2026 KazeXor Patches contributors (Threads X0R)
 * Licensed under GPL-3.0.
 */
package app.zaxor.extension.threads.system;

import android.content.Context;
import android.content.res.Configuration;

import app.zaxor.extension.threads.settings.FamilyNames;
import app.zaxor.extension.threads.settings.Settings;
import app.zaxor.extension.threads.settings.SettingsStatus;
import app.zaxor.extension.threads.shared.Utils;
import app.zaxor.extension.threads.shared.diagnostics.HookStatus;

/** Applies an independent UI font scale factor (80%-135%) inside Threads via attachBaseContext. */
public final class FontScaleController {
    private FontScaleController() {
    }

    public static Context wrapContext(Context base) {
        if (base == null) return null;
        try {
            if (!SettingsStatus.customUiFontScale()) return base;
            HookStatus.invoked(FamilyNames.CUSTOM_UI_FONT_SCALE);
            if (!Utils.settingsReady() || !Settings.CUSTOM_UI_FONT_SCALE.get()) return base;
            float scale = parseScale(ThreadsX0rSettings.UI_FONT_SCALE.get());
            if (Math.abs(scale - 1.0f) < 0.005f) return base;
            Configuration config = new Configuration(base.getResources().getConfiguration());
            config.fontScale = scale;
            HookStatus.counted(FamilyNames.CUSTOM_UI_FONT_SCALE, "activity contexts scaled");
            return base.createConfigurationContext(config);
        } catch (Throwable t) {
            HookStatus.threw(FamilyNames.CUSTOM_UI_FONT_SCALE, "attachBaseContext", t);
            return base;
        }
    }

    public static float parseScale(String percent) {
        if (percent == null || percent.isEmpty()) return 1.0f;
        try {
            int pct = Integer.parseInt(percent.trim());
            if (pct < 70) pct = 70;
            if (pct > 150) pct = 150;
            return pct / 100.0f;
        } catch (NumberFormatException ignored) {
            return 1.0f;
        }
    }
}
