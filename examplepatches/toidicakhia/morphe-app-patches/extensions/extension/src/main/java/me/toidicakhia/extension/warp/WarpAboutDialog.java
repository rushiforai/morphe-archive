/*
 * Copyright (C) 2026 toidicakhia
 *
 * This file is part of morphe-app-patches.
 *
 * morphe-app-patches is free software: you can redistribute it and/or modify
 * it under the terms of the GNU General Public License as published by
 * the Free Software Foundation, either version 3 of the License, or
 * (at your option) any later version.
 *
 * morphe-app-patches is distributed in the hope that it will be useful,
 * but WITHOUT ANY WARRANTY; without even the implied warranty of
 * MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE.  See the
 * GNU General Public License for more details.
 *
 * You should have received a copy of the GNU General Public License
 * along with morphe-app-patches.  If not, see <https://www.gnu.org/licenses/>.
 */
package me.toidicakhia.extension.warp;

import android.app.Activity;
import android.app.AlertDialog;
import android.content.res.ColorStateList;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.graphics.drawable.RippleDrawable;
import android.os.Build;
import android.util.Log;
import android.util.TypedValue;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;

import me.toidicakhia.extension.BuildConfig;

/**
 * Native WARP-style About dialog. Built from framework views and the host
 * activity theme so it follows 1.1.1.1's own colors, typography and dialog
 * surface instead of the Locket bottom-sheet chrome.
 */
final class WarpAboutDialog {
    private static final String TAG = "WarpAbout";
    private static final float MAX_HEIGHT_FRACTION = 0.72f;

    private WarpAboutDialog() {
    }

    static void show(Activity host) {
        if (host == null) {
            return;
        }
        if (host.isFinishing() || (Build.VERSION.SDK_INT >= 17 && host.isDestroyed())) {
            return;
        }
        try {
            build(host).show();
        } catch (Throwable t) {
            Log.w(TAG, "Unable to show About dialog", t);
        }
    }

    private static AlertDialog build(Activity host) {
        int textPrimary = resolveColor(host, android.R.attr.textColorPrimary, Color.BLACK);
        int textSecondary = resolveColor(host, android.R.attr.textColorSecondary, Color.GRAY);
        int accent = resolveColor(host, android.R.attr.colorAccent, textPrimary);

        LinearLayout body = new LinearLayout(host);
        body.setOrientation(LinearLayout.VERTICAL);
        int side = dp(host, 24);
        body.setPadding(side, dp(host, 2), side, dp(host, 4));

        addOwnerHeader(host, body, textPrimary, textSecondary, accent);
        addLinkButtons(host, body, accent);

        addSectionLabel(host, body, "CREDITS", textSecondary, dp(host, 16));
        for (WarpAboutSettings.CreditRow credit : WarpAboutSettings.getCreditRows()) {
            addCreditRow(host, body, credit, accent, textSecondary);
        }

        addDisclaimer(host, body, textPrimary, textSecondary);

        MaxHeightScrollView scroll = new MaxHeightScrollView(host);
        scroll.setVerticalScrollBarEnabled(false);
        scroll.addView(body, new ScrollView.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));

        return new AlertDialog.Builder(host)
                .setTitle("About")
                .setView(scroll)
                .setPositiveButton("Close", null)
                .create();
    }

    private static void addOwnerHeader(Activity host, LinearLayout body,
            int textPrimary, int textSecondary, int accent) {
        LinearLayout header = new LinearLayout(host);
        header.setOrientation(LinearLayout.HORIZONTAL);
        header.setGravity(Gravity.CENTER_VERTICAL);

        TextView name = createText(host, WarpAboutSettings.OWNER_NAME, 20f,
                Typeface.create("sans-serif-medium", Typeface.NORMAL), textPrimary);
        LinearLayout.LayoutParams nameLp = new LinearLayout.LayoutParams(
                0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f);
        header.addView(name, nameLp);

        TextView role = createText(host, WarpAboutSettings.OWNER_ROLE, 10f,
                Typeface.DEFAULT_BOLD, accent);
        role.setLetterSpacing(0.08f);
        role.setGravity(Gravity.CENTER);
        int padH = dp(host, 8);
        int padV = dp(host, 3);
        role.setPadding(padH, padV, padH, padV);
        GradientDrawable badge = new GradientDrawable();
        badge.setShape(GradientDrawable.RECTANGLE);
        badge.setCornerRadius(dp(host, 99));
        badge.setColor(Color.argb(0x1A, Color.red(accent), Color.green(accent), Color.blue(accent)));
        role.setBackground(badge);
        header.addView(role, new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT));
        body.addView(header);

        String bundleVersion = BuildConfig.BUNDLE_VERSION;
        if (bundleVersion == null || bundleVersion.isEmpty()) {
            bundleVersion = "unknown";
        }
        String versionLine = "Morphe App Patches v" + bundleVersion
                + "  \u00b7  App v" + WarpAboutSettings.appVersionName(host);
        addText(host, body, versionLine, 12f, null, textSecondary, dp(host, 2));
    }

    private static void addLinkButtons(Activity host, LinearLayout body, int accent) {
        LinearLayout links = new LinearLayout(host);
        links.setOrientation(LinearLayout.HORIZONTAL);
        links.setPadding(0, dp(host, 14), 0, 0);

        addLinkButton(host, links, "GitHub", accent, dp(host, 10),
                () -> WarpAboutSettings.openUrl(host, WarpAboutSettings.OWNER_REPO_URL, "GitHub"),
                () -> WarpAboutSettings.copyUrl(host, WarpAboutSettings.OWNER_REPO_URL, "repository URL"));
        addLinkButton(host, links, "Ko-fi", accent, 0,
                () -> WarpAboutSettings.openUrl(host, WarpAboutSettings.DONATION_URL, "Ko-fi"),
                () -> WarpAboutSettings.copyUrl(host, WarpAboutSettings.DONATION_URL, "Ko-fi URL"));
        body.addView(links, new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));
    }

    private static void addLinkButton(Activity host, LinearLayout parent, String label,
            int accent, int rightMargin, Runnable click, Runnable longClick) {
        TextView button = createText(host, label, 14f,
                Typeface.create("sans-serif-medium", Typeface.NORMAL), accent);
        button.setGravity(Gravity.CENTER);
        button.setSingleLine(true);
        button.setClickable(true);
        button.setFocusable(true);
        button.setLongClickable(true);
        button.setPadding(0, 0, 0, 0);
        button.setOnClickListener(v -> click.run());
        button.setOnLongClickListener(v -> {
            longClick.run();
            return true;
        });

        GradientDrawable shape = new GradientDrawable();
        shape.setShape(GradientDrawable.RECTANGLE);
        shape.setCornerRadius(dp(host, 20));
        shape.setColor(Color.argb(0x16, Color.red(accent), Color.green(accent), Color.blue(accent)));
        shape.setStroke(Math.max(1, dp(host, 1)),
                Color.argb(0x38, Color.red(accent), Color.green(accent), Color.blue(accent)));
        RippleDrawable ripple = new RippleDrawable(
                ColorStateList.valueOf(Color.argb(0x24, Color.red(accent), Color.green(accent), Color.blue(accent))),
                shape,
                null);
        button.setBackground(ripple);

        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(0, dp(host, 42), 1f);
        lp.rightMargin = rightMargin;
        parent.addView(button, lp);
    }

    private static void addSectionLabel(Activity host, LinearLayout body, String label,
            int color, int topMargin) {
        TextView view = createText(host, label, 11f, Typeface.DEFAULT_BOLD, color);
        view.setLetterSpacing(0.08f);
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        lp.topMargin = topMargin;
        lp.bottomMargin = dp(host, 2);
        body.addView(view, lp);
    }

    private static void addCreditRow(Activity host, LinearLayout body,
            WarpAboutSettings.CreditRow credit, int accent, int secondary) {
        LinearLayout row = new LinearLayout(host);
        row.setOrientation(LinearLayout.HORIZONTAL);
        row.setGravity(Gravity.CENTER_VERTICAL);
        row.setClickable(true);
        row.setFocusable(true);
        row.setLongClickable(true);
        int padH = dp(host, 6);
        int padV = dp(host, 8);
        row.setPadding(padH, padV, padH, padV);
        applySelectableBackground(host, row);
        row.setOnClickListener(v ->
                WarpAboutSettings.openUrl(host, credit.url, credit.name + " GitHub"));
        row.setOnLongClickListener(v -> {
            WarpAboutSettings.copyUrl(host, credit.url, credit.copyLabel);
            return true;
        });

        TextView name = createText(host, credit.name, 14f,
                Typeface.create("sans-serif-medium", Typeface.NORMAL), accent);
        LinearLayout.LayoutParams nameLp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        nameLp.rightMargin = dp(host, 12);
        row.addView(name, nameLp);

        TextView role = createText(host, compactCreditRole(credit.subtitle), 12f, null, secondary);
        role.setGravity(Gravity.END | Gravity.CENTER_VERTICAL);
        role.setSingleLine(true);
        row.addView(role, new LinearLayout.LayoutParams(
                0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));

        body.addView(row, new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));
    }

    private static void addDisclaimer(Activity host, LinearLayout body,
            int textPrimary, int textSecondary) {
        LinearLayout card = new LinearLayout(host);
        card.setOrientation(LinearLayout.VERTICAL);
        int padH = dp(host, 12);
        int padV = dp(host, 10);
        card.setPadding(padH, padV, padH, padV);
        GradientDrawable background = new GradientDrawable();
        background.setShape(GradientDrawable.RECTANGLE);
        background.setCornerRadius(dp(host, 10));
        background.setColor(Color.argb(0x0D,
                Color.red(textSecondary), Color.green(textSecondary), Color.blue(textSecondary)));
        card.setBackground(background);

        TextView title = createText(host, WarpAboutSettings.DISCLAIMER_TITLE, 12f,
                Typeface.create("sans-serif-medium", Typeface.NORMAL), textPrimary);
        card.addView(title, new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));

        TextView text = createText(host, WarpAboutSettings.DISCLAIMER_TEXT, 12f, null, textSecondary);
        text.setLineSpacing(0f, 1.15f);
        LinearLayout.LayoutParams textLp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        textLp.topMargin = dp(host, 3);
        card.addView(text, textLp);

        LinearLayout.LayoutParams cardLp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        cardLp.topMargin = dp(host, 16);
        body.addView(card, cardLp);
    }

    static String compactCreditRole(String subtitle) {
        if (subtitle == null) {
            return "";
        }
        int separator = subtitle.indexOf(" \u00b7 ");
        if (separator > 0) {
            String tail = subtitle.substring(separator + 3);
            if (tail.startsWith("github.com/")) {
                return subtitle.substring(0, separator);
            }
        }
        return subtitle;
    }

    private static TextView createText(Activity host, String text, float sizeSp,
            Typeface typeface, int color) {
        TextView view = new TextView(host);
        view.setText(text);
        view.setTextSize(TypedValue.COMPLEX_UNIT_SP, sizeSp);
        if (typeface != null) {
            view.setTypeface(typeface);
        }
        view.setTextColor(color);
        return view;
    }

    private static TextView addText(Activity host, LinearLayout body, String text, float sizeSp,
            Typeface typeface, int color, int topMargin) {
        TextView view = createText(host, text, sizeSp, typeface, color);
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        lp.topMargin = topMargin;
        body.addView(view, lp);
        return view;
    }

    private static void applySelectableBackground(Activity host, View view) {
        TypedValue value = new TypedValue();
        if (host.getTheme().resolveAttribute(android.R.attr.selectableItemBackground, value, true)
                && value.resourceId != 0) {
            view.setBackgroundResource(value.resourceId);
        }
    }

    private static int resolveColor(Activity host, int attr, int fallback) {
        TypedValue value = new TypedValue();
        if (host.getTheme().resolveAttribute(attr, value, true)
                && value.type >= TypedValue.TYPE_FIRST_COLOR_INT
                && value.type <= TypedValue.TYPE_LAST_COLOR_INT) {
            return value.data;
        }
        return fallback;
    }

    private static int dp(Activity host, int value) {
        return Math.round(TypedValue.applyDimension(
                TypedValue.COMPLEX_UNIT_DIP, value, host.getResources().getDisplayMetrics()));
    }

    private static final class MaxHeightScrollView extends ScrollView {
        MaxHeightScrollView(Activity host) {
            super(host);
        }

        @Override
        protected void onMeasure(int widthMeasureSpec, int heightMeasureSpec) {
            int maxHeight = Math.round(getResources().getDisplayMetrics().heightPixels
                    * MAX_HEIGHT_FRACTION);
            int cappedSpec = MeasureSpec.makeMeasureSpec(maxHeight, MeasureSpec.AT_MOST);
            super.onMeasure(widthMeasureSpec, cappedSpec);
        }
    }
}
