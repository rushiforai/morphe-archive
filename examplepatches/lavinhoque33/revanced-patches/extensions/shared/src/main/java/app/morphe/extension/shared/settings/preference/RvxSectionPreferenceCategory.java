/*
 * Copyright (C) 2026 lavinhoque33
 * Licensed under the GNU General Public License v3.0.
 * Written by lavinhoque33, 2026-12-04.
 */

package app.morphe.extension.shared.settings.preference;

import android.content.Context;
import android.graphics.Color;
import android.preference.Preference;
import android.preference.PreferenceCategory;
import android.preference.PreferenceGroup;
import android.preference.PreferenceScreen;
import android.util.AttributeSet;
import android.view.View;
import android.view.ViewGroup;

import app.morphe.extension.shared.utils.BaseThemeUtils;
import app.morphe.extension.shared.utils.ResourceUtils;

/** A display section on the RVX root screen. The category is not part of the settings path. */
@SuppressWarnings("deprecation")
public final class RvxSectionPreferenceCategory extends RvxChapterPreferenceCategory {
    private boolean showDivider;

    public RvxSectionPreferenceCategory(Context context, AttributeSet attrs) {
        super(context, attrs);
    }

    public static boolean isInstalled() {
        return ResourceUtils.getLayoutIdentifier("revanced_settings_section_heading") != 0;
    }

    @Override
    protected void onBindView(View view) {
        super.onBindView(view);

        View divider = ((ViewGroup) view).getChildAt(0);
        divider.setVisibility(showDivider ? View.VISIBLE : View.GONE);
        if (showDivider) {
            int foreground = BaseThemeUtils.getAppForegroundColor();
            divider.setBackgroundColor((foreground & 0x00ffffff) | (Color.alpha(foreground) / 8 << 24));
        }
    }

    /** Recheck after device-specific visibility rules have removed preferences from the XML tree. */
    static void prepareRoot(PreferenceScreen root) {
        pruneEmptyScreens(root);
        boolean first = true;
        for (int i = 0, count = root.getPreferenceCount(); i < count; i++) {
            if (root.getPreference(i) instanceof RvxSectionPreferenceCategory section) {
                section.showDivider = !first;
                first = false;
            }
        }
    }

    private static boolean pruneEmptyScreens(PreferenceGroup group) {
        boolean hasRows = false;
        for (int i = group.getPreferenceCount() - 1; i >= 0; i--) {
            Preference row = group.getPreference(i);
            if (!(row instanceof PreferenceGroup children)) {
                hasRows = true;
                continue;
            }

            if (pruneEmptyScreens(children) || row.getIntent() != null || row.getFragment() != null) {
                hasRows = true;
            } else if (row instanceof PreferenceScreen || row instanceof RvxSectionPreferenceCategory) {
                group.removePreference(row);
            } else {
                // Custom groups can bind their own content. Plain chapters without children can be titles
                // for subsequent siblings, so leave them alone but don't count them as a screen's content.
                Class<?> type = row.getClass();
                hasRows |= type != RvxChapterPreferenceCategory.class && type != PreferenceCategory.class
                        && type != NoTitlePreferenceCategory.class;
            }
        }
        return hasRows;
    }
}
