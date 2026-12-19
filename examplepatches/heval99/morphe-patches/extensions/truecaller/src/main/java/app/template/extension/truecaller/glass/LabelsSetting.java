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
 * extensions/shared/src/main/java/app/hxreborn/extension/shared/glass/LabelsSetting.java:
 * package renamed, saved in the Navigation bar page's preferences file, default from
 * GlassConfig.SHOW_LABELS, icons removed.
 * 2026-12-18: a third choice, the selected tab's label only (LabelsMode.SELECTED).
 */
package app.template.extension.truecaller.glass;

import android.content.Context;
import android.content.SharedPreferences;

/** The Labels row of the Navigation bar page: labels under every icon, the selected one only, or none. */
final class LabelsSetting {

    private static final String KEY_SUFFIX = "labels_mode";

    static final String ALWAYS = "always";

    static final String NONE = "none";

    static final String SELECTED = "selected";

    private LabelsSetting() {
    }

    static String key() {
        return FloatingBarSetting.KEY_PREFIX + KEY_SUFFIX;
    }

    /** Whether the bar keeps room for labels (on every tab or the selected one). */
    static boolean isShown(Context context) {
        return mode(context).showsLabels();
    }

    static LabelsMode mode(Context context) {
        final SharedPreferences preferences = FloatingBarSetting.preferences(context);
        if (preferences == null) {
            return LabelsMode.of(GlassConfig.SHOW_LABELS);
        }
        try {
            final String saved = preferences.getString(key(), null);
            return resolve(saved, saved == null && hidLabelsBefore(context));
        } catch (ClassCastException wrongType) {
            return LabelsMode.of(GlassConfig.SHOW_LABELS);
        }
    }

    /** The mode of a saved value; with nothing saved, the old Hide labels switch, else the default. */
    static LabelsMode resolve(String saved, boolean hidBefore) {
        final LabelsMode mode = LabelsMode.parse(saved);
        if (mode != null) {
            return mode;
        }
        return (saved == null && hidBefore) ? LabelsMode.NONE : LabelsMode.of(GlassConfig.SHOW_LABELS);
    }

    // The "Hide floating bar labels" switch of v3.5.0-dev.5/6, read until this page saves a choice.
    private static final String OLD_HIDE_LABELS = "f.truecaller.floating_navigation_bar_hide_labels";

    private static boolean hidLabelsBefore(Context context) {
        try {
            return context.getSharedPreferences("heval_controls", Context.MODE_PRIVATE)
                    .getBoolean(OLD_HIDE_LABELS, false);
        } catch (RuntimeException unreadable) {
            return false;
        }
    }

    static void setShown(Context context, boolean shown) {
        setMode(context, LabelsMode.of(shown));
    }

    static void setMode(Context context, LabelsMode mode) {
        final SharedPreferences preferences = FloatingBarSetting.preferences(context);
        if (preferences != null && mode != null) {
            preferences.edit().putString(key(), mode.saved).commit(); // committed: "Restart now" exits the process right away
        }
    }

    static void reset(Context context) {
        setShown(context, GlassConfig.SHOW_LABELS);
    }

}
