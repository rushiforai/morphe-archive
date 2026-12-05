/*
 * Copyright 2026 Morphe. Settings typography by MarcaDian (Morphe PR #5751).
 * Copyright (C) 2026 lavinhoque33
 * Licensed under the GNU General Public License v3.0.
 * Written by lavinhoque33, 2026-12-04.
 * See the included NOTICE file for GPLv3 Section 7 terms that apply to Morphe contributions.
 */

package app.morphe.extension.shared.settings.preference;

import android.content.Context;
import android.graphics.Typeface;
import android.os.Build;
import android.preference.PreferenceCategory;
import android.text.TextUtils;
import android.util.AttributeSet;
import android.view.View;
import android.widget.TextView;

import app.morphe.extension.shared.utils.BaseThemeUtils;

/** A chapter title in the grouped settings, preserving the row layout and any custom children. */
@SuppressWarnings("deprecation")
public class RvxChapterPreferenceCategory extends PreferenceCategory {
    private final boolean styled = RvxSectionPreferenceCategory.isInstalled();

    public RvxChapterPreferenceCategory(Context context, AttributeSet attrs) {
        super(context, attrs);
    }

    public RvxChapterPreferenceCategory(Context context, AttributeSet attrs, int defStyleAttr) {
        super(context, attrs, defStyleAttr);
    }

    public RvxChapterPreferenceCategory(Context context, AttributeSet attrs, int defStyleAttr, int defStyleRes) {
        super(context, attrs, defStyleAttr, defStyleRes);
    }

    public RvxChapterPreferenceCategory(Context context) {
        super(context);
    }

    @Override
    protected void onBindView(View view) {
        super.onBindView(view);
        if (!styled || TextUtils.isEmpty(getTitle())) return;

        TextView title = view.findViewById(android.R.id.title);
        if (title != null) styleTitle(title, BaseThemeUtils.getAppForegroundColor());
    }

    static void styleTitle(TextView title, int foregroundColor) {
        title.setTextSize(18);
        title.setTypeface(title.getTypeface(), Typeface.BOLD);
        title.setAllCaps(false);
        title.setTextColor(foregroundColor);
        if (Build.VERSION.SDK_INT >= 28) title.setAccessibilityHeading(true);
    }
}
