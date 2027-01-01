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
import android.content.Context;
import android.content.SharedPreferences;
import android.content.res.ColorStateList;
import android.content.res.Configuration;
import android.content.res.Resources;
import android.graphics.Color;
import android.graphics.PorterDuff;
import android.graphics.PorterDuffColorFilter;
import android.graphics.Typeface;
import android.graphics.drawable.Drawable;
import android.os.Build;
import android.os.Bundle;
import android.text.TextUtils;
import android.util.TypedValue;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.view.Window;
import android.view.WindowInsets;
import android.view.WindowInsetsController;
import android.widget.CompoundButton;
import android.widget.ImageButton;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.Switch;
import android.widget.TextView;
import java.util.ArrayList;
import java.util.List;
import me.toidicakhia.extension.shared.settings.BoolSetting;

/**
 * 1.1.1.1 Extra settings screen, built with the same form as the app's own
 * settings screens: stock action bar, #F9F9FA window with white rows,
 * 0.5dp separators, 18sp Roboto medium titles, 12sp dimmed descriptions,
 * framework switches tinted with the app's accent and the app's dark theme.
 */
@SuppressWarnings("deprecation")
public final class WarpExtraActivity extends Activity {

    private static final String PREFS_SUFFIX = "_preferences";
    private static final String KEY_DARK_MODE = "dark_mode";

    // Fallbacks matching 1.1.1.1 6.38.12 when a host resource is unavailable.
    private static final int FALLBACK_BG_SETTINGS_LIGHT = 0xFFF9F9FA;
    private static final int FALLBACK_BG_SETTINGS_DARK = 0xFF000000;
    private static final int FALLBACK_ROW_LIGHT = 0xFFFFFFFF;
    private static final int FALLBACK_ROW_DARK = 0xFF1C1C1C;
    private static final int FALLBACK_TOOLBAR_LIGHT = 0xFFFFFFFF;
    private static final int FALLBACK_TOOLBAR_DARK = 0xFF1C1C1C;
    private static final int FALLBACK_SEPARATOR_LIGHT = 0xFFE4E4E9;
    private static final int FALLBACK_SEPARATOR_DARK = 0xFF333333;
    private static final int FALLBACK_TEXT_PRIMARY_LIGHT = 0xFF222222;
    private static final int FALLBACK_TEXT_PRIMARY_DARK = 0xFFFFFFFF;
    private static final int FALLBACK_TEXT_DIMMED_LIGHT = 0xFF858585;
    private static final int FALLBACK_TEXT_DIMMED_DARK = 0xFF858585;
    private static final int FALLBACK_SWITCH_ACTIVE = 0xFFFF6633;

    private final List<ToggleBinding> toggleRows = new ArrayList<>();

    private boolean darkMode;
    private boolean suppressToggleWrites;
    private int colorBgSettings;
    private int colorRowBackground;
    private int colorToolbar;
    private int colorSeparator;
    private ColorStateList colorTextRegular;
    private ColorStateList colorTextDimmed;
    private int colorSwitchActive;
    private TextView turnOffValue;

    private interface ValueClickListener {
        void onClick(TextView valueView);
    }

    private static final class ToggleBinding {
        final BoolSetting setting;
        final CompoundButton toggle;

        ToggleBinding(BoolSetting setting, CompoundButton toggle) {
            this.setting = setting;
            this.toggle = toggle;
        }
    }

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        applyAppThemeMode();
        super.onCreate(savedInstanceState);
        WarpExtraPreferences.init(this);
        darkMode = readAppDarkMode();
        resolvePalette();
        applyEdgeToEdge();

        LinearLayout root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setBackgroundColor(colorBgSettings);

        root.addView(buildActionBar(), new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, dp(56)));

        ScrollView scroll = new ScrollView(this);
        scroll.setBackgroundColor(colorBgSettings);
        scroll.setFillViewport(false);
        root.addView(scroll, new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, 0, 1f));

        LinearLayout content = new LinearLayout(this);
        content.setOrientation(LinearLayout.VERTICAL);
        content.setPadding(0, dp(16), 0, dp(16));
        scroll.addView(content, new ScrollView.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));

        buildMenu(content);

        root.setOnApplyWindowInsetsListener((view, insets) -> {
            int left;
            int top;
            int right;
            int bottom;
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
                android.graphics.Insets bars = insets.getInsets(WindowInsets.Type.systemBars());
                android.graphics.Insets cutout = insets.getInsets(WindowInsets.Type.displayCutout());
                left = Math.max(bars.left, cutout.left);
                top = Math.max(bars.top, cutout.top);
                right = Math.max(bars.right, cutout.right);
                bottom = Math.max(bars.bottom, cutout.bottom);
            } else {
                left = insets.getSystemWindowInsetLeft();
                top = insets.getSystemWindowInsetTop();
                right = insets.getSystemWindowInsetRight();
                bottom = insets.getSystemWindowInsetBottom();
            }
            view.setPadding(left, top, right, bottom);
            return insets;
        });

        setContentView(root);
        root.requestApplyInsets();
        applySystemBars();
    }

    // ---------------------------------------------------------------------
    // App theme (light/dark) and system bars
    // ---------------------------------------------------------------------

    private boolean readAppDarkMode() {
        try {
            SharedPreferences prefs = getSharedPreferences(
                    getPackageName() + PREFS_SUFFIX, Context.MODE_PRIVATE);
            if (prefs.contains(KEY_DARK_MODE)) {
                return prefs.getBoolean(KEY_DARK_MODE, false);
            }
        } catch (Throwable ignored) {
        }
        return (getResources().getConfiguration().uiMode
                & Configuration.UI_MODE_NIGHT_MASK) == Configuration.UI_MODE_NIGHT_YES;
    }

    /** Aligns the process resources with the app's own "Use dark theme" switch. */
    private void applyAppThemeMode() {
        try {
            boolean dark = readAppDarkMode();
            Resources res = getResources();
            Configuration config = new Configuration(res.getConfiguration());
            int mask = Configuration.UI_MODE_NIGHT_MASK;
            int desired = dark
                    ? Configuration.UI_MODE_NIGHT_YES
                    : Configuration.UI_MODE_NIGHT_NO;
            if ((config.uiMode & mask) != desired) {
                config.uiMode = (config.uiMode & ~mask) | desired;
                res.updateConfiguration(config, res.getDisplayMetrics());
            }
        } catch (Throwable ignored) {
        }
    }

    private void applyEdgeToEdge() {
        try {
            Window window = getWindow();
            if (window == null) {
                return;
            }
            window.setStatusBarColor(Color.TRANSPARENT);
            // Dark navigation icons exist from API 26; keep the stock black
            // navigation bar on API 24-25 so white icons stay visible.
            window.setNavigationBarColor(Build.VERSION.SDK_INT >= Build.VERSION_CODES.O
                    ? Color.TRANSPARENT : Color.BLACK);
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                window.setNavigationBarContrastEnforced(false);
            }
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
                window.setDecorFitsSystemWindows(false);
            } else {
                View decor = window.getDecorView();
                if (decor != null) {
                    int flags = decor.getSystemUiVisibility()
                            | View.SYSTEM_UI_FLAG_LAYOUT_STABLE
                            | View.SYSTEM_UI_FLAG_LAYOUT_FULLSCREEN;
                    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                        flags |= View.SYSTEM_UI_FLAG_LAYOUT_HIDE_NAVIGATION;
                    }
                    decor.setSystemUiVisibility(flags);
                }
            }
        } catch (Throwable ignored) {
        }
    }

    private void applySystemBars() {
        try {
            Window window = getWindow();
            if (window == null) {
                return;
            }
            View decor = window.getDecorView();
            if (decor == null) {
                return;
            }
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
                if (!decor.isAttachedToWindow()) {
                    decor.post(this::applySystemBars);
                    return;
                }
                WindowInsetsController controller = decor.getWindowInsetsController();
                if (controller != null) {
                    int lightAppearance = WindowInsetsController.APPEARANCE_LIGHT_STATUS_BARS
                            | WindowInsetsController.APPEARANCE_LIGHT_NAVIGATION_BARS;
                    controller.setSystemBarsAppearance(
                            darkMode ? 0 : lightAppearance, lightAppearance);
                }
            } else {
                int flags = decor.getSystemUiVisibility();
                if (darkMode) {
                    flags &= ~View.SYSTEM_UI_FLAG_LIGHT_STATUS_BAR;
                    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                        flags &= ~View.SYSTEM_UI_FLAG_LIGHT_NAVIGATION_BAR;
                    }
                } else {
                    flags |= View.SYSTEM_UI_FLAG_LIGHT_STATUS_BAR;
                    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                        flags |= View.SYSTEM_UI_FLAG_LIGHT_NAVIGATION_BAR;
                    }
                }
                decor.setSystemUiVisibility(flags);
            }
        } catch (Throwable ignored) {
        }
    }

    // ---------------------------------------------------------------------
    // Host resources
    // ---------------------------------------------------------------------

    private int hostId(String type, String name) {
        try {
            return getResources().getIdentifier(name, type, getPackageName());
        } catch (Throwable ignored) {
            return 0;
        }
    }

    private int resolveHostColor(String name, int fallbackLight, int fallbackDark) {
        try {
            int id = hostId("color", name);
            if (id != 0) {
                return getResources().getColor(id, getTheme());
            }
        } catch (Throwable ignored) {
        }
        return darkMode ? fallbackDark : fallbackLight;
    }

    private ColorStateList resolveHostColorStateList(String name, int fallback) {
        try {
            int id = hostId("color", name);
            if (id != 0) {
                ColorStateList list = getResources().getColorStateList(id, getTheme());
                if (list != null) {
                    return list;
                }
            }
        } catch (Throwable ignored) {
        }
        return ColorStateList.valueOf(fallback);
    }

    private void resolvePalette() {
        colorBgSettings = resolveHostColor("bg_settings",
                FALLBACK_BG_SETTINGS_LIGHT, FALLBACK_BG_SETTINGS_DARK);
        colorRowBackground = resolveHostColor("bg_warp_settings_item",
                FALLBACK_ROW_LIGHT, FALLBACK_ROW_DARK);
        colorToolbar = resolveHostColor("bg_toolbar",
                FALLBACK_TOOLBAR_LIGHT, FALLBACK_TOOLBAR_DARK);
        colorSeparator = resolveHostColor("separator",
                FALLBACK_SEPARATOR_LIGHT, FALLBACK_SEPARATOR_DARK);
        colorTextRegular = resolveHostColorStateList("text_regular",
                darkMode ? FALLBACK_TEXT_PRIMARY_DARK : FALLBACK_TEXT_PRIMARY_LIGHT);
        colorTextDimmed = resolveHostColorStateList("text_dimmed",
                darkMode ? FALLBACK_TEXT_DIMMED_DARK : FALLBACK_TEXT_DIMMED_LIGHT);
        colorSwitchActive = resolveHostColor("accent_warp",
                FALLBACK_SWITCH_ACTIVE, FALLBACK_SWITCH_ACTIVE);
    }

    /**
     * Applies the host's settings text appearance and falls back to its
     * resolved metrics/typeface when a style is unavailable. The app fonts are
     * AppCompat style attributes, so the Roboto family is set explicitly.
     */
    private void styleText(TextView view, String styleName, float fallbackSizeSp,
            String fallbackFamily, ColorStateList color) {
        int styleId = hostId("style", styleName);
        if (styleId != 0) {
            try {
                view.setTextAppearance(styleId);
            } catch (Throwable ignored) {
            }
        } else {
            view.setTextSize(TypedValue.COMPLEX_UNIT_SP, fallbackSizeSp);
        }
        view.setTypeface(Typeface.create(fallbackFamily, Typeface.NORMAL));
        if (color != null) {
            view.setTextColor(color);
        }
    }

    private Drawable resolveThemeDrawable(int attr) {
        try {
            TypedValue value = new TypedValue();
            if (getTheme().resolveAttribute(attr, value, true) && value.resourceId != 0) {
                return getResources().getDrawable(value.resourceId, getTheme());
            }
        } catch (Throwable ignored) {
        }
        return null;
    }

    // ---------------------------------------------------------------------
    // Layout
    // ---------------------------------------------------------------------

    private View buildActionBar() {
        LinearLayout bar = new LinearLayout(this);
        bar.setOrientation(LinearLayout.HORIZONTAL);
        bar.setGravity(Gravity.CENTER_VERTICAL);
        bar.setBackgroundColor(colorToolbar);
        bar.setElevation(dp(4));

        ImageButton back = new ImageButton(this);
        back.setBackground(resolveThemeDrawable(android.R.attr.selectableItemBackgroundBorderless));
        back.setPadding(dp(16), dp(16), dp(16), dp(16));
        back.setScaleType(android.widget.ImageView.ScaleType.FIT_CENTER);
        Drawable arrow = hostBackArrow();
        back.setImageDrawable(arrow);
        back.setContentDescription("Back");
        back.setOnClickListener(v -> finish());
        bar.addView(back, new LinearLayout.LayoutParams(dp(56), dp(56)));

        TextView title = new TextView(this);
        styleText(title, "ActionBar.TitleTextStyle", 20f,
                "sans-serif-medium", colorTextRegular);
        title.setText("1.1.1.1 Extra");
        title.setSingleLine(true);
        title.setEllipsize(TextUtils.TruncateAt.END);
        title.setGravity(Gravity.CENTER_VERTICAL);
        LinearLayout.LayoutParams titleParams = new LinearLayout.LayoutParams(
                0, ViewGroup.LayoutParams.MATCH_PARENT, 1f);
        titleParams.setMarginStart(dp(16));
        titleParams.setMarginEnd(dp(16));
        bar.addView(title, titleParams);
        return bar;
    }

    private Drawable hostBackArrow() {
        try {
            int arrowId = hostId("drawable", "abc_ic_ab_back_material");
            if (arrowId != 0) {
                Drawable arrow = getResources().getDrawable(arrowId, getTheme()).mutate();
                arrow.setTintList(colorTextRegular);
                return arrow;
            }
        } catch (Throwable ignored) {
        }
        return new BackArrowDrawable(colorTextRegular.getDefaultColor(), dp(24), dp(2));
    }

    private void buildMenu(LinearLayout content) {
        boolean firstSection = true;
        for (WarpExtraMenu.Section section : WarpExtraMenu.sections()) {
            content.addView(buildHeader(section.title, firstSection));
            firstSection = false;
            for (WarpExtraMenu.Row row : section.rows) {
                if (row.kind == WarpExtraMenu.Kind.CUSTOM_SNI) {
                    addValueRow(content, row, WarpSniRuntime.getConfiguredHostname(this),
                            valueView -> WarpSniSettings.showDialog(this, valueView));
                } else if (row.kind == WarpExtraMenu.Kind.TURN_OFF_ACTION) {
                    turnOffValue = addValueRow(content, row,
                            WarpTurnOffSettings.actionLabel(WarpTurnOffSettings.getAction(this)),
                            valueView -> showTurnOffDialog(valueView));
                } else {
                    addToggleRow(content, row);
                }
            }
        }
        addResetRow(content, WarpExtraMenu.resetRow());
    }

    private TextView buildHeader(String label, boolean firstSection) {
        TextView header = new TextView(this);
        styleText(header, "SettingsHeader", 14f, "sans-serif", colorTextRegular);
        header.setAllCaps(true);
        header.setText(label);
        LinearLayout.LayoutParams params = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        params.setMarginStart(dp(16));
        params.setMarginEnd(dp(16));
        params.topMargin = firstSection ? 0 : dp(12);
        params.bottomMargin = dp(4);
        header.setLayoutParams(params);
        return header;
    }

    private LinearLayout createRowContainer() {
        LinearLayout row = new LinearLayout(this);
        row.setOrientation(LinearLayout.HORIZONTAL);
        row.setGravity(Gravity.CENTER_VERTICAL);
        row.setBackgroundColor(colorRowBackground);
        row.setMinimumHeight(dp(56));
        row.setPadding(dp(16), dp(16), dp(16), dp(16));
        row.setClipToPadding(false);
        return row;
    }

    private LinearLayout addTextColumn(LinearLayout row, WarpExtraMenu.Row item,
            boolean withSummary) {
        LinearLayout column = new LinearLayout(this);
        column.setOrientation(LinearLayout.VERTICAL);

        TextView title = new TextView(this);
        styleText(title, "SettingsRowTitle", 18f, "sans-serif-medium", colorTextRegular);
        title.setSingleLine(true);
        title.setEllipsize(TextUtils.TruncateAt.END);
        title.setText(item.title);
        column.addView(title, new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));

        if (withSummary && item.summary != null) {
            TextView summary = new TextView(this);
            styleText(summary, "SettingsRowDescription", 12f,
                    "sans-serif-medium", colorTextDimmed);
            summary.setText(item.summary);
            LinearLayout.LayoutParams summaryParams = new LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
            summaryParams.topMargin = dp(4);
            column.addView(summary, summaryParams);
        }

        row.addView(column, new LinearLayout.LayoutParams(
                0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));
        return column;
    }

    private void addToggleRow(LinearLayout content, WarpExtraMenu.Row item) {
        LinearLayout row = createRowContainer();
        addTextColumn(row, item, true);

        CompoundButton toggle = createHostSwitch(item.title);
        if (toggle != null) {
            LinearLayout.LayoutParams switchParams = new LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
            switchParams.setMarginStart(dp(8));
            row.addView(toggle, switchParams);
            toggle.setChecked(item.setting.get());
            tintSwitch(toggle, toggle.isChecked());
            toggle.setOnCheckedChangeListener((button, checked) -> {
                tintSwitch(button, checked);
                if (!suppressToggleWrites) {
                    item.setting.set(this, checked);
                }
            });
            toggleRows.add(new ToggleBinding(item.setting, toggle));
        }

        content.addView(row, new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));
        addDivider(content);
    }

    /** Uses the same framework Switch widget as the host's own settings screens. */
    private CompoundButton createHostSwitch(String label) {
        CompoundButton toggle;
        try {
            toggle = new Switch(this);
        } catch (Throwable ignored) {
            return null;
        }
        toggle.setContentDescription(label);
        return toggle;
    }

    /**
     * Mirrors ViewExtensionsKt.e(): checked switches are tinted with the app's
     * accent_warp orange; unchecked switches keep the default theme colors.
     */
    private void tintSwitch(CompoundButton button, boolean checked) {
        if (!(button instanceof Switch)) {
            return;
        }
        Switch hostSwitch = (Switch) button;
        PorterDuffColorFilter filter = checked
                ? new PorterDuffColorFilter(colorSwitchActive, PorterDuff.Mode.SRC_ATOP)
                : null;
        Drawable thumb = hostSwitch.getThumbDrawable();
        if (thumb != null) {
            thumb.setColorFilter(filter);
        }
        Drawable track = hostSwitch.getTrackDrawable();
        if (track != null) {
            track.setColorFilter(filter);
        }
    }

    private TextView addValueRow(LinearLayout content, WarpExtraMenu.Row item, String value,
            ValueClickListener listener) {
        LinearLayout row = createRowContainer();

        TextView title = new TextView(this);
        styleText(title, "SettingsRowTitle", 18f, "sans-serif-medium", colorTextRegular);
        title.setSingleLine(true);
        title.setEllipsize(TextUtils.TruncateAt.END);
        title.setText(item.title);
        row.addView(title, new LinearLayout.LayoutParams(
                0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));

        TextView valueView = new TextView(this);
        styleText(valueView, "SettingsRowValue", 16f, "sans-serif", colorTextDimmed);
        valueView.setText(value);
        valueView.setSingleLine(true);
        valueView.setEllipsize(TextUtils.TruncateAt.END);
        valueView.setGravity(Gravity.END | Gravity.CENTER_VERTICAL);
        LinearLayout.LayoutParams valueParams = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        valueParams.setMarginStart(dp(12));
        row.addView(valueView, valueParams);
        makeRowClickable(row, v -> listener.onClick(valueView));

        content.addView(row, new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));
        addDivider(content);
        addOuterDescription(content, item.summary);
        addDivider(content);
        return valueView;
    }

    private void addResetRow(LinearLayout content, WarpExtraMenu.Row item) {
        LinearLayout row = createRowContainer();
        addTextColumn(row, item, true);
        makeRowClickable(row, v -> resetDefaults());
        content.addView(row, new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));
        addDivider(content);
    }

    private void makeRowClickable(LinearLayout row, View.OnClickListener listener) {
        row.setClickable(true);
        row.setFocusable(true);
        Drawable foreground = resolveThemeDrawable(android.R.attr.selectableItemBackground);
        if (foreground != null) {
            row.setForeground(foreground);
        }
        row.setOnClickListener(listener);
    }

    private void addOuterDescription(LinearLayout content, String text) {
        if (text == null) {
            return;
        }
        TextView description = new TextView(this);
        styleText(description, "SettingsRowDescription", 12f, "sans-serif", colorTextDimmed);
        description.setText(text);
        LinearLayout.LayoutParams params = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        params.setMarginStart(dp(16));
        params.setMarginEnd(dp(16));
        params.topMargin = dp(8);
        params.bottomMargin = dp(12);
        content.addView(description, params);
    }

    private void addDivider(LinearLayout content) {
        View divider = new View(this);
        divider.setBackgroundColor(colorSeparator);
        content.addView(divider, new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, dividerHeightPx()));
    }

    private int dividerHeightPx() {
        return Math.max(1, Math.round(TypedValue.applyDimension(
                TypedValue.COMPLEX_UNIT_DIP, 0.5f, getResources().getDisplayMetrics())));
    }

    private void resetDefaults() {
        WarpExtraSettings.reset(this);
        WarpTurnOffSettings.saveAction(this, WarpTurnOffSettings.ACTION_ASK);
        if (turnOffValue != null) {
            turnOffValue.setText(WarpTurnOffSettings.actionLabel(WarpTurnOffSettings.ACTION_ASK));
        }
        suppressToggleWrites = true;
        for (ToggleBinding binding : toggleRows) {
            binding.toggle.setChecked(binding.setting.get());
        }
        suppressToggleWrites = false;
    }

    private void showTurnOffDialog(TextView valueView) {
        if (isFinishing() || isDestroyed()) {
            return;
        }
        String current = WarpTurnOffSettings.getAction(this);
        String[] actions = WarpTurnOffSettings.ACTIONS;
        String[] labels = new String[actions.length];
        int checked = 0;
        for (int i = 0; i < actions.length; i++) {
            labels[i] = WarpTurnOffSettings.actionLabel(actions[i]);
            if (actions[i].equals(current)) {
                checked = i;
            }
        }
        new AlertDialog.Builder(this)
                .setTitle("Turn-off action")
                .setSingleChoiceItems(labels, checked, (dialog, which) -> {
                    String selected = actions[which];
                    WarpTurnOffSettings.saveAction(this, selected);
                    valueView.setText(WarpTurnOffSettings.actionLabel(selected));
                    dialog.dismiss();
                })
                .setNegativeButton("Cancel", null)
                .show();
    }

    private int dp(float value) {
        return Math.round(TypedValue.applyDimension(TypedValue.COMPLEX_UNIT_DIP,
                value, getResources().getDisplayMetrics()));
    }

    /** Fallback back arrow matching abc_ic_ab_back_material when the host drawable is missing. */
    private static final class BackArrowDrawable extends Drawable {
        private final android.graphics.Paint paint = new android.graphics.Paint(
                android.graphics.Paint.ANTI_ALIAS_FLAG);
        private final android.graphics.Path path = new android.graphics.Path();
        private final int size;

        BackArrowDrawable(int color, int size, int stroke) {
            this.size = size;
            paint.setColor(color);
            paint.setStyle(android.graphics.Paint.Style.STROKE);
            paint.setStrokeWidth(stroke);
            paint.setStrokeCap(android.graphics.Paint.Cap.ROUND);
            paint.setStrokeJoin(android.graphics.Paint.Join.ROUND);
            setBounds(0, 0, size, size);
        }

        @Override
        public void draw(android.graphics.Canvas canvas) {
            float left = size * 0.2f;
            float right = size * 0.8f;
            float middle = size / 2f;
            path.reset();
            path.moveTo(right, middle - size * 0.22f);
            path.lineTo(left, middle);
            path.lineTo(right, middle + size * 0.22f);
            path.moveTo(left, middle);
            path.lineTo(right, middle);
            canvas.drawPath(path, paint);
        }

        @Override
        public void setAlpha(int alpha) {
            paint.setAlpha(alpha);
        }

        @Override
        public void setColorFilter(android.graphics.ColorFilter colorFilter) {
            paint.setColorFilter(colorFilter);
        }

        @Override
        public int getOpacity() {
            return android.graphics.PixelFormat.TRANSLUCENT;
        }
    }
}
