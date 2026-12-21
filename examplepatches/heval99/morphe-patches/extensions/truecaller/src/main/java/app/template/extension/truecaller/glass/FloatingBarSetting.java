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
 * extensions/shared/src/main/java/app/hxreborn/extension/shared/glass/FloatingBarSetting.java:
 * package renamed; the patch-time preference stubs replaced by one preferences file of the app
 * (heval_navigation_bar), defaults tied to GlassConfig, icons and translated strings removed.
 * 2026-12-18: the Height slider starts at 60% (for the bar without labels).
 * 2026-12-19: positions are the stored values; Width goes below 0 towards the compact bar.
 */
package app.template.extension.truecaller.glass;

import android.content.Context;
import android.content.SharedPreferences;

import java.util.Arrays;
import java.util.List;

/**
 * The size sliders and the border slider of the Navigation bar page. Values are saved in the app's
 * own preferences file {@link #PREFERENCES} (not in Patch settings) and read when the bar is
 * created, so a change applies after a restart. With nothing saved every value is the GlassConfig
 * default, which is the bar as it shipped before the page existed.
 */
enum FloatingBarSetting implements SliderSetting {

    // Height is saved as stored + offset 60 like upstream (40..100 = 100..160%); 0..39 (60..99%) was
    // added for the bar without labels, which can be lower than the app's labelled row.
    HEIGHT("height", "Height", "Sets the bar height; only with labels off can it go below the app's own bar",
            GlassConfig.HEIGHT_PERCENT - 60, 0, 100, 60),

    // Below 0 (added 2026-12-19, #279) the tabs get narrower than their natural fit, down to the
    // compact bar the search button uses; long labels then shorten. Positions are the stored values,
    // so saved presets keep their meaning.
    WIDTH("width", "Width", "Sets the bar width; below 0% the buttons get compact and long labels shorten",
            GlassConfig.WIDTH_STEP, -GlassConfig.WIDTH_NARROW_STEPS, GlassConfig.WIDTH_STEPS, 0),

    BUTTON_SPACING("spacing", "Button spacing", "Sets the space each button takes. Auto fills the width",
            GlassConfig.BUTTON_SPACING_DP, 0, 96, 0),

    BOTTOM_MARGIN("margin", "Bottom margin", "Lifts the bar above the bottom edge", GlassConfig.BOTTOM_MARGIN_DP,
            0, 48, 0),

    EDGE("edge", "Border", "Sets how visible the thin edge around the bar is", GlassConfig.EDGE_PERCENT, 0, 100, 0);

    /** The app's preferences file that holds every Navigation bar page value. */
    static final String PREFERENCES = "heval_navigation_bar";

    static final String KEY_PREFIX = "floating_navigation_bar_";

    private static final int FULL_PERCENT = 100;

    /** JVM unit tests only: used in place of the app's preferences file when set. */
    static SharedPreferences testPreferences;

    private final String suffix;

    private final String title;

    private final String description;

    private final int defaultValue;

    private final int min;

    private final int max;

    private final int offset;

    FloatingBarSetting(String suffix, String title, String description, int defaultValue, int min, int max,
            int offset) {
        this.suffix = suffix;
        this.title = title;
        this.description = description;
        this.defaultValue = defaultValue;
        this.min = min;
        this.max = max;
        this.offset = offset;
    }

    /** The page's preferences, or null when they cannot be opened (every value is then the default). */
    static SharedPreferences preferences(Context context) {
        if (testPreferences != null) {
            return testPreferences;
        }
        try {
            return context == null ? null
                    : context.getApplicationContext().getSharedPreferences(PREFERENCES, Context.MODE_PRIVATE);
        } catch (Throwable unavailable) {
            // Locked before the first unlock, or no application context yet.
            return null;
        }
    }

    @Override
    public String key() {
        return KEY_PREFIX + this.suffix;
    }

    /** The value the bar uses: percent for HEIGHT and EDGE, a -25..50 step for WIDTH, dp otherwise. */
    int value(Context context) {
        return read(context) + this.offset;
    }

    @Override
    public String title() {
        return this.title;
    }

    @Override
    public String description() {
        return this.description;
    }

    @Override
    public int max() {
        return this.max;
    }

    @Override
    public int min() {
        return this.min;
    }

    @Override
    public int defaultValue() {
        return this.defaultValue;
    }

    @Override
    public int read(Context context) {
        final SharedPreferences preferences = preferences(context);
        if (preferences == null) {
            return defaultValue();
        }
        try {
            return Math.max(this.min, Math.min(this.max, preferences.getInt(key(), this.defaultValue)));
        } catch (ClassCastException wrongType) {
            return defaultValue();
        }
    }

    @Override
    public void write(Context context, int value) {
        final SharedPreferences preferences = preferences(context);
        if (preferences != null) {
            final int clamped = Math.max(this.min, Math.min(this.max, value));
            preferences.edit().putInt(key(), clamped).commit(); // committed: "Restart now" exits the process right away
        }
    }

    @Override
    public String label(int value) {
        final int shown = value + this.offset;
        switch (this) {
            case HEIGHT:
            case EDGE:
                return shown + "%";
            case WIDTH:
                return Math.round(fractionOfRange(shown) * FULL_PERCENT) + "%";
            case BUTTON_SPACING:
                return (shown == 0) ? "Auto" : shown + " dp";
            case BOTTOM_MARGIN:
                return shown + " dp";
            default:
                throw new IllegalStateException("Unknown floating bar setting " + this);
        }
    }

    @Override
    public boolean isSupported() {
        return true;
    }

    static List<FloatingBarSetting> sizeSettings() {
        return Arrays.asList(HEIGHT, WIDTH, BUTTON_SPACING, BOTTOM_MARGIN);
    }

    /** Width label: 0..max is 0..100%, min..0 is -100..0% (towards the compact bar). */
    float fractionOfRange(int value) {
        return (value < 0) ? value / (float) -this.min : value / (float) this.max;
    }

}
