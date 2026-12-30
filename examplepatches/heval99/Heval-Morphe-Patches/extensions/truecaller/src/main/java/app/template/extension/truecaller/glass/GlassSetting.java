/*
 * Copyright (C) 2026 hxreborn
 * SPDX-License-Identifier: GPL-3.0-only
 *
 * This program is free software: you can redistribute it and/or modify
 * it under the terms of the GNU General Public License as published by
 * the Free Software Foundation, version 3.
 *
 * This program is distributed in the hope that it will be useful,
 * but WITHOUT ANY WARRANTY; without even the implied warranty of
 * MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE. See the
 * GNU General Public License for more details.
 *
 * You should have received a copy of the GNU General Public License
 * along with this program. If not, see <https://www.gnu.org/licenses/>.
 *
 * Additional term under GPLv3 Section 7(b): When conveying this material
 * or modified versions, preserve this notice and credit hxreborn for this
 * material in any Appropriate Legal Notices displayed by works containing it.
 */
/*
 * Modified for Heval's Morphe Patches on 2026-12-17 from hxreborn/morphe-patches (commit 51cd782),
 * extensions/shared/src/main/java/app/hxreborn/extension/shared/glass/GlassSetting.java:
 * package renamed; defaults tied to GlassConfig (blur 7 dp, opacity 59% = tint alpha 150, the bar
 * as it shipped); blurStrengthDp and tintAlpha moved here from the per-app FloatingNavigationBar;
 * icons and translated strings removed.
 * 2026-12-18: Refraction, Shine and Grain sliders; no blur with the Tinted style.
 * 2026-12-25: the opacity starts at 100% where the bar is drawn solid (GlassUnits.drawsSolid, #278).
 */
package app.template.extension.truecaller.glass;

import android.content.Context;
import android.content.SharedPreferences;

/** The Glass sliders of the Navigation bar page: blur, opacity, refraction, shine and grain. */
enum GlassSetting implements SliderSetting {

    BLUR_RADIUS("blur_radius", "Blur radius", "Sets how strongly the page behind the bar blurs",
            GlassConfig.BLUR_STRENGTH_DP, 25),

    OPACITY("surface_tint", "Bar opacity", "Sets how solid the bar is. Lower values show more of the page",
            GlassConfig.TINT_OPACITY_PERCENT, 100),

    REFRACTION("refraction", "Refraction", "Sets how much the edge of the glass bends the page behind it",
            GlassConfig.REFRACTION_PERCENT, 200),

    SHINE("shine", "Shine", "Adds a soft light along the top and the edge of the bar", GlassConfig.SHINE_PERCENT, 100),

    GRAIN("grain", "Grain", "Adds a fine grain to the glass", GlassConfig.GRAIN_PERCENT, 100);

    private static final String BLUR_UNSUPPORTED_DESCRIPTION = "Requires Android 12 or later";

    private static final String REFRACTION_UNSUPPORTED_DESCRIPTION = "Requires Android 13 or later";

    /** Shown while the Tinted style turns the blur (and so the refraction) off. */
    static final String FROSTED_REQUIREMENT = "Requires the Frosted style";

    private static final int OPAQUE_ALPHA = 255;

    private final String keySuffix;

    private final String title;

    private final String description;

    private final int defaultValue;

    private final int max;

    GlassSetting(String keySuffix, String title, String description, int defaultValue, int max) {
        this.keySuffix = keySuffix;
        this.title = title;
        this.description = description;
        this.defaultValue = defaultValue;
        this.max = max;
    }

    /** Blur radius of the page behind the bar, in dp; 0 is no blur (always with the Tinted style). */
    static int blurStrengthDp(Context context) {
        return GlassChoice.isFrosted(context) ? BLUR_RADIUS.read(context) : 0;
    }

    /** Edge refraction relative to the shipped strength (1 = as shipped, 0 = none). */
    static float refraction(Context context) {
        return GlassConfig.fraction(REFRACTION.read(context));
    }

    /** True for the sliders that only work on frosted glass (they need the blurred page). */
    boolean needsFrosted() {
        return this == BLUR_RADIUS || this == REFRACTION;
    }

    /** Alpha (0-255) of the stock bar colour drawn over the blur. */
    static int tintAlpha(Context context) {
        return tintAlpha(OPACITY.read(context));
    }

    static int tintAlpha(int opacityPercent) {
        return Math.round(opacityPercent * OPAQUE_ALPHA / (float) OPACITY.max());
    }

    @Override
    public String key() {
        return FloatingBarSetting.KEY_PREFIX + this.keySuffix;
    }

    @Override
    public String title() {
        return this.title;
    }

    @Override
    public String description() {
        if (isSupported()) {
            return this.description;
        }
        return (this == REFRACTION) ? REFRACTION_UNSUPPORTED_DESCRIPTION : BLUR_UNSUPPORTED_DESCRIPTION;
    }

    @Override
    public int max() {
        return this.max;
    }

    @Override
    public int defaultValue() {
        // Without blur a see-through bar shows the sharp page behind the tabs, so it starts opaque.
        return (this == OPACITY && GlassUnits.drawsSolid()) ? this.max : this.defaultValue;
    }

    @Override
    public int read(Context context) {
        final SharedPreferences preferences = FloatingBarSetting.preferences(context);
        if (preferences == null) {
            return defaultValue();
        }
        try {
            return Math.max(0, Math.min(this.max, preferences.getInt(key(), defaultValue())));
        } catch (ClassCastException wrongType) {
            return defaultValue();
        }
    }

    @Override
    public void write(Context context, int value) {
        final SharedPreferences preferences = FloatingBarSetting.preferences(context);
        if (preferences != null) {
            final int clamped = Math.max(0, Math.min(this.max, value));
            // The default is not stored: it is another one on a phone that draws the bar solid, and that phone may
            // get an Android with blur later.
            final SharedPreferences.Editor editor = preferences.edit();
            (clamped == defaultValue() ? editor.remove(key()) : editor.putInt(key(), clamped)).commit(); // committed: "Restart now" exits the process right away
        }
    }

    @Override
    public String label(int value) {
        switch (this) {
            case BLUR_RADIUS:
                return (value == 0) ? "Off" : value + " / " + this.max;
            case OPACITY:
            case REFRACTION:
                return value + "%";
            case SHINE:
            case GRAIN:
                return (value == 0) ? "Off" : value + "%";
            default:
                throw new IllegalStateException("Unknown glass setting " + this);
        }
    }

    @Override
    public boolean isSupported() {
        switch (this) {
            case BLUR_RADIUS:
                return GlassBackdrop.isSupported();
            case REFRACTION:
                return GlassShaders.isSupported();
            default:
                return true;
        }
    }

}
