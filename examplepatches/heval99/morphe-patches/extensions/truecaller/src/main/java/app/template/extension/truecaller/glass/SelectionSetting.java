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
 * extensions/shared/src/main/java/app/hxreborn/extension/shared/glass/SelectionSetting.java:
 * package renamed, saved in the Navigation bar page's preferences file, defaults from GlassConfig,
 * icons and translated strings removed. 2026-12-18: Show selection added (#252).
 */
package app.template.extension.truecaller.glass;

import android.content.Context;
import android.content.SharedPreferences;

/** The Selection switches of the Navigation bar page. */
enum SelectionSetting {

    SHOW("show_selection", "Show selection",
            "Draws the pill behind the selected tab. Off, the tab's colour marks it and the pill shows only while you press or swipe",
            GlassConfig.SHOW_SELECTION),

    LENS("glass_lens", "Glass lens", "Grows the selection into a magnifying lens while you press or switch tabs",
            GlassConfig.GLASS_LENS),

    SWIPE("swipe_between_tabs", "Swipe between tabs", "Lets you drag the selection across the tabs to switch",
            GlassConfig.SWIPE_BETWEEN_TABS),

    SWITCH_WHILE_DRAGGING("switch_while_dragging", "Switch tabs while dragging",
            "Opens each tab as you drag over it, before you lift your finger. Some apps may feel jumpy",
            GlassConfig.SWITCH_WHILE_DRAGGING, SWIPE),

    HAPTICS("haptic_feedback", "Haptic feedback", "Ticks when a swipe crosses a tab", GlassConfig.HAPTIC_FEEDBACK);

    private static final String LENS_UNSUPPORTED_DESCRIPTION = "Requires Android 13 or later";

    private static final String REQUIREMENT_PREFIX = "Requires ";

    private final String keySuffix;

    private final String title;

    private final String description;

    private final boolean defaultEnabled;

    private final SelectionSetting requiredSetting;

    SelectionSetting(String keySuffix, String title, String description, boolean defaultEnabled) {
        this(keySuffix, title, description, defaultEnabled, null);
    }

    SelectionSetting(String keySuffix, String title, String description, boolean defaultEnabled,
            SelectionSetting requiredSetting) {
        this.keySuffix = keySuffix;
        this.title = title;
        this.description = description;
        this.defaultEnabled = defaultEnabled;
        this.requiredSetting = requiredSetting;
    }

    String key() {
        return FloatingBarSetting.KEY_PREFIX + this.keySuffix;
    }

    String title() {
        return this.title;
    }

    String description() {
        return isSupported() ? this.description : LENS_UNSUPPORTED_DESCRIPTION;
    }

    /** "Requires Swipe between tabs" for a setting that needs another one, else null. */
    String requirement() {
        return (this.requiredSetting != null) ? REQUIREMENT_PREFIX + this.requiredSetting.title : null;
    }

    SelectionSetting requiredSetting() {
        return this.requiredSetting;
    }

    boolean isEnabledByDefault() {
        return this.defaultEnabled;
    }

    boolean isSupported() {
        return this != LENS || GlassShaders.isSupported();
    }

    boolean isEnabled(Context context) {
        final SharedPreferences preferences = FloatingBarSetting.preferences(context);
        if (preferences == null) {
            return this.defaultEnabled;
        }
        try {
            return preferences.getBoolean(key(), this.defaultEnabled);
        } catch (ClassCastException wrongType) {
            return this.defaultEnabled;
        }
    }

    /** Whether the bar uses it: supported, on, and the setting it needs is active too. */
    boolean isActive(Context context) {
        if (this.requiredSetting != null && !this.requiredSetting.isActive(context)) {
            return false;
        }
        return isSupported() && isEnabled(context);
    }

    void setEnabled(Context context, boolean enabled) {
        final SharedPreferences preferences = FloatingBarSetting.preferences(context);
        if (preferences != null) {
            preferences.edit().putBoolean(key(), enabled).commit(); // committed: "Restart now" exits the process right away
        }
    }

}
