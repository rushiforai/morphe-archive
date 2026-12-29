/*
 * Copyright 2026 Hushfeed contributors
 * https://github.com/SysAdminDoc/hushfeed
 */
package app.morphe.extension.pinedrama.font;

import app.morphe.extension.pinedrama.settings.Settings;

/**
 * UI scale (Hushfeed #477, ported from inxomnyaa's pull request there).
 *
 * <p>PineDrama keeps TikTok's text size manager, which rewrites the app's display density from its
 * text size factor (X.0XM3's LIZLLL at startup, X.0XM7 on a configuration change and the activity
 * context wrapper, on 48.3.4). This scales that factor by the UI size picked in HushPine settings,
 * so layouts, icons and text all shrink together and PineDrama's own sizes keep their proportions.
 */
@SuppressWarnings("unused")
public final class UiScale {
    private UiScale() {}

    /** PineDrama's density factor, scaled by the UI size picked in HushPine settings. */
    public static float scaleDensityFactor(float factor) {
        return scale(factor, Settings.UI_SCALE_PERCENT.get());
    }

    /**
     * The factor at {@code percent} of its size. 100 leaves it alone, and so does anything outside
     * the setting's range: the setting can't hold such a value, so it isn't a size anyone picked.
     */
    static float scale(float factor, int percent) {
        if (percent >= 100 || percent < Settings.UI_SCALE_PERCENT.minimum()) return factor;
        return factor * percent / 100f;
    }
}
