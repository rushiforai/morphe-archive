/*
 * Copyright 2026 Morphe.
 * Copyright (C) 2026 lavin33
 * https://github.com/MorpheApp/morphe-patches/pull/6768
 *
 * See the included NOTICE file for GPLv3 Section 7 terms that apply to this code.
 * Licensed under the GNU General Public License v3.0.
 * Modified by lavin33, 2026-12-04.
 */

package app.morphe.extension.youtube.settings.preference;

import android.annotation.SuppressLint;
import android.content.Context;
import android.preference.Preference;
import android.util.AttributeSet;
import android.view.View;
import android.view.ViewGroup;
import android.widget.LinearLayout;

import app.morphe.extension.shared.ui.CustomDialog;
import app.morphe.extension.shared.ui.Dim;
import app.morphe.extension.youtube.patches.liquidglass.LiquidGlassStudio;

/** A live sample independent of the navigation bar installed in the app. */
@SuppressWarnings({"unused", "deprecation"})
public final class LiquidGlassPreviewPreference extends Preference {
    public LiquidGlassPreviewPreference(Context context, AttributeSet attrs) {
        super(context, attrs);
        setSelectable(false);
        setPersistent(false);
    }

    @SuppressLint("MissingSuperCall")
    @Override
    protected View onCreateView(ViewGroup parent) {
        LinearLayout row = new LinearLayout(getContext());
        row.setPadding(Dim.dp16, Dim.dp8, Dim.dp16, Dim.dp8);
        LiquidGlassStudio sample = new LiquidGlassStudio(getContext());
        sample.setBackground(CustomDialog.createRoundedBackground(12, 0));
        sample.setClipToOutline(true);
        row.addView(sample, LinearLayout.LayoutParams.MATCH_PARENT, Dim.dp(188));
        return row;
    }
}
