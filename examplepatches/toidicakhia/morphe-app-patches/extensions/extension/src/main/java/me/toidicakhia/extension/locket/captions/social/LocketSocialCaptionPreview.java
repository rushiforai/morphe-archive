/*
 * Copyright (C) 2026 toidicakhia
 * SPDX-License-Identifier: GPL-3.0-or-later
 */
package me.toidicakhia.extension.locket.captions.social;

import android.app.Activity;
import android.graphics.Color;
import android.graphics.drawable.GradientDrawable;
import android.util.DisplayMetrics;
import android.view.View;
import android.view.ViewGroup;
import android.widget.LinearLayout;
import android.widget.TextView;

/** Local, Android-only gradient/text presentation; no web/native social card is implied. */
public final class LocketSocialCaptionPreview {
    private LocketSocialCaptionPreview() {}

    public static View map(Activity activity) throws Exception {
        MapLocationCaption.Value value = MapLocationCaption.create(LocketSocialCaptionSettings.mapSpec());
        if (value == null) throw new IllegalArgumentException("Enter a valid Map URL or latitude/longitude");
        return view(activity, value.text(), "MAPLink / custom local caption",
                new int[] {Color.rgb(19, 104, 206), Color.rgb(29, 42, 56)});
    }

    public static View instagram(Activity activity) throws Exception {
        InstagramCaption.Value value = InstagramCaption.create(LocketSocialCaptionSettings.instagramSpec());
        if (value == null) throw new IllegalArgumentException("Username: 1–30 letters, digits, dots or underscores; ID: 128 chars max");
        return view(activity, value.text(), "Instagram-branded / custom local caption",
                new int[] {Color.rgb(131, 58, 180), Color.rgb(253, 29, 29), Color.rgb(252, 176, 69)});
    }

    private static View view(Activity activity, String text, String disclosure, int[] colors) {
        LinearLayout column = new LinearLayout(activity);
        column.setOrientation(LinearLayout.VERTICAL);
        textLabel(column, disclosure).setPadding(0, 0, 0, dp(activity, 12));
        TextView content = textLabel(column, text);
        GradientDrawable gradient = new GradientDrawable(GradientDrawable.Orientation.LEFT_RIGHT, colors);
        gradient.setGradientType(GradientDrawable.LINEAR_GRADIENT);
        gradient.setCornerRadius(dp(activity, 18));
        content.setBackground(gradient);
        content.setTextSize(21);
        content.setLineSpacing(0, 1.12f);
        content.setPadding(dp(activity, 18), dp(activity, 22), dp(activity, 18), dp(activity, 22));
        content.setLayoutParams(new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));
        return column;
    }

    private static TextView textLabel(LinearLayout column, String text) {
        TextView label = new TextView(column.getContext());
        label.setText(text);
        label.setTextColor(Color.WHITE);
        label.setSingleLine(false);
        column.addView(label);
        return label;
    }

    private static int dp(Activity activity, float value) {
        DisplayMetrics metrics = activity.getResources().getDisplayMetrics();
        return Math.round(value * metrics.density);
    }
}
