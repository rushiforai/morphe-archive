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
package me.toidicakhia.extension.httpmock;

import android.app.Activity;
import android.app.Dialog;
import android.content.Context;
import android.content.res.ColorStateList;
import android.graphics.drawable.GradientDrawable;
import android.os.Build;
import android.util.TypedValue;
import android.view.Gravity;
import android.view.View;
import android.view.Window;
import android.view.WindowManager;
import android.widget.FrameLayout;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.Switch;
import android.widget.TextView;
import java.lang.ref.WeakReference;
import java.util.ArrayList;
import java.util.List;
import me.toidicakhia.extension.shared.settings.BoolSetting;

/**
 * Compact dark bottom-sheet with runtime switches for the HTTP Sniffer patches.
 */
public final class HttpMockExtraDialog extends Dialog {

    private static final int COLOR_CARD = 0xFF1C1C1E;
    private static final int COLOR_STROKE = 0x33FFFFFF;
    private static final int COLOR_DIVIDER = 0x1FFFFFFF;
    private static final int COLOR_TEXT_PRIMARY = 0xFFFFFFFF;
    private static final int COLOR_TEXT_SECONDARY = 0xFFA1A1A6;
    private static final int COLOR_ACCENT = 0xFFFFB800;
    private static final int COLOR_DANGER = 0xFFFF6961;
    private static final int COLOR_SWITCH_OFF = 0xFFD1D1D6;
    private static final int COLOR_SWITCH_TRACK_ON = 0x66FFB800;
    private static final int COLOR_SWITCH_TRACK_OFF = 0x33FFFFFF;
    private static final int COLOR_SCRIM = 0xB3000000;

    private static final class ToggleRow {
        final BoolSetting setting;
        final Switch toggle;

        ToggleRow(BoolSetting setting, Switch toggle) {
            this.setting = setting;
            this.toggle = toggle;
        }
    }

    private final WeakReference<Activity> ownerRef;
    private final List<ToggleRow> rows = new ArrayList<>();

    public HttpMockExtraDialog(Activity activity) {
        super(activity, android.R.style.Theme_Translucent_NoTitleBar);
        ownerRef = new WeakReference<>(activity);
        requestWindowFeature(Window.FEATURE_NO_TITLE);
        setCancelable(true);
        setCanceledOnTouchOutside(true);
        build(activity);
    }

    public boolean isForActivity(Activity activity) {
        return activity != null && ownerRef.get() == activity;
    }

    @Override
    public void show() {
        Activity owner = ownerRef.get();
        if (owner == null || owner.isFinishing() || owner.isDestroyed()) {
            return;
        }
        Window window = getWindow();
        if (window != null) {
            window.setLayout(WindowManager.LayoutParams.MATCH_PARENT,
                    WindowManager.LayoutParams.MATCH_PARENT);
            window.setBackgroundDrawableResource(android.R.color.transparent);
        }
        super.show();
    }

    private void build(Activity activity) {
        FrameLayout root = new FrameLayout(activity);
        root.setBackgroundColor(COLOR_SCRIM);
        root.setOnClickListener(v -> dismiss());

        LinearLayout sheet = new LinearLayout(activity);
        sheet.setOrientation(LinearLayout.VERTICAL);
        sheet.setBackground(rounded(dp(activity, 20), COLOR_CARD, COLOR_STROKE, dp(activity, 1)));
        sheet.setPadding(dp(activity, 20), dp(activity, 12), dp(activity, 20), dp(activity, 20));
        sheet.setClickable(true);

        FrameLayout.LayoutParams sheetParams = new FrameLayout.LayoutParams(
                FrameLayout.LayoutParams.MATCH_PARENT,
                FrameLayout.LayoutParams.WRAP_CONTENT,
                Gravity.BOTTOM);
        root.addView(sheet, sheetParams);

        View handle = new View(activity);
        LinearLayout.LayoutParams handleParams = new LinearLayout.LayoutParams(
                dp(activity, 36), dp(activity, 4));
        handleParams.gravity = Gravity.CENTER_HORIZONTAL;
        handleParams.bottomMargin = dp(activity, 12);
        handle.setBackground(rounded(dp(activity, 2), 0x55FFFFFF, 0, 0));
        sheet.addView(handle, handleParams);

        LinearLayout header = new LinearLayout(activity);
        header.setOrientation(LinearLayout.HORIZONTAL);
        header.setGravity(Gravity.CENTER_VERTICAL);
        TextView title = new TextView(activity);
        title.setText("HTTP Sniffer Extra");
        title.setTextColor(COLOR_TEXT_PRIMARY);
        title.setTextSize(TypedValue.COMPLEX_UNIT_SP, 20f);
        title.setTypeface(title.getTypeface(), android.graphics.Typeface.BOLD);
        header.addView(title, new LinearLayout.LayoutParams(0,
                LinearLayout.LayoutParams.WRAP_CONTENT, 1f));
        TextView close = new TextView(activity);
        close.setText("Done");
        close.setTextColor(COLOR_ACCENT);
        close.setTextSize(TypedValue.COMPLEX_UNIT_SP, 14f);
        close.setPadding(dp(activity, 10), dp(activity, 6), 0, dp(activity, 6));
        close.setOnClickListener(v -> dismiss());
        header.addView(close);
        sheet.addView(header);

        TextView subtitle = new TextView(activity);
        subtitle.setText("Runtime switches. Changes apply the next time the app checks a feature.");
        subtitle.setTextColor(COLOR_TEXT_SECONDARY);
        subtitle.setTextSize(TypedValue.COMPLEX_UNIT_SP, 12f);
        LinearLayout.LayoutParams subtitleParams = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT);
        subtitleParams.topMargin = dp(activity, 4);
        subtitleParams.bottomMargin = dp(activity, 10);
        sheet.addView(subtitle, subtitleParams);

        ScrollView scroll = new ScrollView(activity);
        LinearLayout content = new LinearLayout(activity);
        content.setOrientation(LinearLayout.VERTICAL);
        scroll.addView(content);
        sheet.addView(scroll, new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT));

        addRow(activity, content, "Block ads",
                "Blocks banner, interstitial and rewarded ads.", HttpMockExtraSettings.BLOCK_ADS);
        addRow(activity, content, "Unlock pro features",
                "Removes forwarding, cURL copy, bulk rule and decrypt limits.",
                HttpMockExtraSettings.UNLOCK_FEATURES);
        addRow(activity, content, "AI Professional",
                "Grants the AI assistant the Professional tier entitlement.",
                HttpMockExtraSettings.AI_PROFESSIONAL);
        addRow(activity, content, "Unlock themes",
                "Unlocks every theme color and removes theme purchase prompts.",
                HttpMockExtraSettings.UNLOCK_THEMES);

        LinearLayout footer = new LinearLayout(activity);
        footer.setOrientation(LinearLayout.VERTICAL);
        footer.setPadding(0, dp(activity, 12), 0, 0);
        TextView reset = new TextView(activity);
        reset.setText("Reset to defaults");
        reset.setTextColor(COLOR_ACCENT);
        reset.setTextSize(TypedValue.COMPLEX_UNIT_SP, 14f);
        reset.setGravity(Gravity.CENTER);
        reset.setPadding(0, dp(activity, 10), 0, dp(activity, 10));
        reset.setOnClickListener(v -> {
            HttpMockExtraSettings.reset(activity);
            refreshToggles();
        });
        footer.addView(reset, new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT));
        TextView hint = new TextView(activity);
        hint.setText("Deep link: httpsniffer://extra/open");
        hint.setTextColor(COLOR_TEXT_SECONDARY);
        hint.setTextSize(TypedValue.COMPLEX_UNIT_SP, 11f);
        hint.setGravity(Gravity.CENTER);
        footer.addView(hint, new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT));
        sheet.addView(footer, new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT));

        setContentView(root);
    }

    private void addRow(Activity activity, LinearLayout parent, String label, String description,
            BoolSetting setting) {
        if (parent.getChildCount() > 0) {
            View divider = new View(activity);
            divider.setBackgroundColor(COLOR_DIVIDER);
            LinearLayout.LayoutParams dividerParams = new LinearLayout.LayoutParams(
                    LinearLayout.LayoutParams.MATCH_PARENT, dp(activity, 1));
            parent.addView(divider, dividerParams);
        }

        LinearLayout row = new LinearLayout(activity);
        row.setOrientation(LinearLayout.HORIZONTAL);
        row.setGravity(Gravity.CENTER_VERTICAL);
        row.setPadding(0, dp(activity, 12), 0, dp(activity, 12));

        LinearLayout textColumn = new LinearLayout(activity);
        textColumn.setOrientation(LinearLayout.VERTICAL);
        TextView title = new TextView(activity);
        title.setText(label);
        title.setTextColor(COLOR_TEXT_PRIMARY);
        title.setTextSize(TypedValue.COMPLEX_UNIT_SP, 15f);
        textColumn.addView(title);
        TextView detail = new TextView(activity);
        detail.setText(description);
        detail.setTextColor(COLOR_TEXT_SECONDARY);
        detail.setTextSize(TypedValue.COMPLEX_UNIT_SP, 12f);
        LinearLayout.LayoutParams detailParams = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT);
        detailParams.topMargin = dp(activity, 2);
        textColumn.addView(detail, detailParams);
        LinearLayout.LayoutParams textParams = new LinearLayout.LayoutParams(
                0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f);
        textParams.rightMargin = dp(activity, 12);
        row.addView(textColumn, textParams);

        Switch toggle = new Switch(activity);
        toggle.setChecked(setting.get());
        applySwitchTint(toggle, toggle.isChecked());
        toggle.setOnCheckedChangeListener((buttonView, isChecked) -> {
            setting.set(activity, isChecked);
            HttpMockExtraSettings.reload(activity);
            applySwitchTint(toggle, isChecked);
        });
        row.addView(toggle);
        parent.addView(row, new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT));
        rows.add(new ToggleRow(setting, toggle));
    }

    private void refreshToggles() {
        for (ToggleRow row : rows) {
            boolean checked = row.setting.get();
            row.toggle.setChecked(checked);
            applySwitchTint(row.toggle, checked);
        }
    }

    private static void applySwitchTint(Switch toggle, boolean checked) {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.M) {
            return;
        }
        toggle.setThumbTintList(ColorStateList.valueOf(checked ? COLOR_ACCENT : COLOR_SWITCH_OFF));
        toggle.setTrackTintList(ColorStateList.valueOf(
                checked ? COLOR_SWITCH_TRACK_ON : COLOR_SWITCH_TRACK_OFF));
    }

    private static GradientDrawable rounded(int radiusPx, int fill, int stroke, int strokeWidthPx) {
        GradientDrawable drawable = new GradientDrawable();
        drawable.setColor(fill);
        drawable.setCornerRadius(radiusPx);
        if (strokeWidthPx > 0) {
            drawable.setStroke(strokeWidthPx, stroke);
        }
        return drawable;
    }

    private static int dp(Context context, int value) {
        return Math.round(TypedValue.applyDimension(TypedValue.COMPLEX_UNIT_DIP,
                value, context.getResources().getDisplayMetrics()));
    }
}
