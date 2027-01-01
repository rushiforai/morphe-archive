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
package me.toidicakhia.extension.wifikey;

import android.app.Activity;
import android.content.res.ColorStateList;
import android.content.res.TypedArray;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Paint;
import android.graphics.Path;
import android.graphics.Typeface;
import android.graphics.drawable.ColorDrawable;
import android.graphics.drawable.Drawable;
import android.graphics.drawable.StateListDrawable;
import android.os.Build;
import android.os.Bundle;
import android.util.TypedValue;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.view.Window;
import android.view.WindowInsets;
import android.view.WindowInsetsController;
import android.widget.CheckBox;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;
import java.util.ArrayList;
import java.util.List;
import me.toidicakhia.extension.shared.settings.BoolSetting;

/**
 * WiFi Master Extra settings screen styled as the app's own App Settings page:
 * blue action bar with a white back chevron and title, white preference list,
 * teal category headers, native Material checkboxes and full-width dividers.
 */
public final class WiFiKeyExtraActivity extends Activity {

    private static final int COLOR_ACTION_BAR = 0xFF0285F0;
    private static final int COLOR_CONTENT = 0xFFFFFFFF;
    private static final int COLOR_WINDOW_BACKGROUND = 0xFFFAFAFA;
    private static final int COLOR_ACCENT = 0xFF008577;
    private static final int COLOR_TEXT_PRIMARY = 0xFF212121;
    private static final int COLOR_TEXT_SECONDARY = 0xFF666666;
    private static final int COLOR_DIVIDER = 0x1F000000;
    private static final int COLOR_ACTION_BAR_PRESSED = 0x80000000;

    private final List<ToggleRow> toggleRows = new ArrayList<>();
    private View statusBarSpacer;

    private static final class ToggleRow {
        final BoolSetting setting;
        final CheckBox checkBox;

        ToggleRow(BoolSetting setting, CheckBox checkBox) {
            this.setting = setting;
            this.checkBox = checkBox;
        }
    }

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        applyStockTheme();
        super.onCreate(savedInstanceState);
        WiFiKeyExtraPreferences.init(this);

        LinearLayout root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setBackgroundColor(COLOR_WINDOW_BACKGROUND);

        root.addView(buildActionBar(), new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));

        ScrollView scroll = new ScrollView(this);
        scroll.setBackgroundColor(COLOR_CONTENT);
        scroll.setFillViewport(true);
        scroll.setOverScrollMode(View.OVER_SCROLL_IF_CONTENT_SCROLLS);
        root.addView(scroll, new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, 0, 1f));

        LinearLayout content = new LinearLayout(this);
        content.setOrientation(LinearLayout.VERTICAL);
        content.setBackgroundColor(COLOR_CONTENT);
        scroll.addView(content, new ScrollView.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));

        buildSettings(content);

        // Match the app's EdgeToEdgeUtilsKt.b(): draw behind the system bars,
        // then pad the list bottom (and the action bar top) from insets.
        applyEdgeToEdge();

        root.setOnApplyWindowInsetsListener((view, insets) -> {
            int left;
            int top;
            int right;
            int bottom;
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
                android.graphics.Insets bars = insets.getInsets(WindowInsets.Type.systemBars());
                android.graphics.Insets cutout = insets.getInsets(WindowInsets.Type.displayCutout());
                top = Math.max(bars.top, cutout.top);
                bottom = Math.max(bars.bottom, cutout.bottom);
                left = Math.max(bars.left, cutout.left);
                right = Math.max(bars.right, cutout.right);
            } else {
                left = insets.getSystemWindowInsetLeft();
                top = insets.getSystemWindowInsetTop();
                right = insets.getSystemWindowInsetRight();
                bottom = insets.getSystemWindowInsetBottom();
            }
            view.setPadding(left, 0, right, bottom);
            ViewGroup.LayoutParams spacerParams = statusBarSpacer.getLayoutParams();
            if (spacerParams.height != top) {
                spacerParams.height = top;
                statusBarSpacer.setLayoutParams(spacerParams);
            }
            return insets;
        });

        setContentView(root);
        root.requestApplyInsets();
        applySystemBars();
    }

    /** Applies the same AppCompat theme as the stock SettingsActivity. */
    private void applyStockTheme() {
        try {
            int theme = getResources().getIdentifier(
                    "Theme.AppCompat.Light.NoActionBar", "style", getPackageName());
            if (theme != 0) {
                setTheme(theme);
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
            // Dark navigation icons only exist from API 26; keep the stock
            // black navigation bar on older releases so the icons stay visible.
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
                    // The blue action bar sits behind the status bar, so keep
                    // white status icons; the white list needs dark nav icons.
                    controller.setSystemBarsAppearance(
                            WindowInsetsController.APPEARANCE_LIGHT_NAVIGATION_BARS,
                            WindowInsetsController.APPEARANCE_LIGHT_STATUS_BARS
                                    | WindowInsetsController.APPEARANCE_LIGHT_NAVIGATION_BARS);
                }
            } else {
                int flags = decor.getSystemUiVisibility();
                flags &= ~View.SYSTEM_UI_FLAG_LIGHT_STATUS_BAR;
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                    flags |= View.SYSTEM_UI_FLAG_LIGHT_NAVIGATION_BAR;
                }
                decor.setSystemUiVisibility(flags);
            }
        } catch (Throwable ignored) {
        }
    }

    private View buildActionBar() {
        LinearLayout actionBar = new LinearLayout(this);
        actionBar.setOrientation(LinearLayout.VERTICAL);
        actionBar.setBackgroundColor(COLOR_ACTION_BAR);

        statusBarSpacer = new View(this);
        actionBar.addView(statusBarSpacer, new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, 0));

        LinearLayout row = new LinearLayout(this);
        row.setOrientation(LinearLayout.HORIZONTAL);
        row.setGravity(Gravity.CENTER_VERTICAL);

        BackChevronView back = new BackChevronView();
        back.setContentDescription("Back");
        back.setOnClickListener(v -> finish());
        row.addView(back, new LinearLayout.LayoutParams(dp(42), dp(60)));

        TextView title = new TextView(this);
        title.setText("WiFi Master Extra");
        title.setTextColor(Color.WHITE);
        title.setTextSize(TypedValue.COMPLEX_UNIT_SP, 18f);
        title.setTypeface(Typeface.create("sans-serif-medium", Typeface.NORMAL));
        title.setGravity(Gravity.START | Gravity.CENTER_VERTICAL);
        title.setMaxLines(2);
        LinearLayout.LayoutParams titleParams = new LinearLayout.LayoutParams(
                0, ViewGroup.LayoutParams.MATCH_PARENT, 1f);
        titleParams.setMarginStart(dp(10));
        titleParams.setMarginEnd(dp(10));
        row.addView(title, titleParams);

        actionBar.addView(row, new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, dp(60)));
        return actionBar;
    }

    private void buildSettings(LinearLayout content) {
        addCategory(content, "Ads & Tracking");
        addToggleRow(content, "Remove Ads",
                "Removes splash, interstitial, banner and native ads, including WebView ads",
                WiFiKeyExtraSettings.REMOVE_ADS);
        addToggleRow(content, "Disable Analytics & Telemetry",
                "Stops the analytics agent and telemetry uploads",
                WiFiKeyExtraSettings.DISABLE_ANALYTICS);
        addToggleRow(content, "Block Installed-App List Upload",
                "Stops uploading the installed-app list through analytics",
                WiFiKeyExtraSettings.BLOCK_APP_LIST_UPLOAD);

        addDivider(content);
        addCategory(content, "Privacy & Security");
        addToggleRow(content, "Block Wi-Fi Password Upload",
                "Stops sharing the connected Wi-Fi password to the cloud",
                WiFiKeyExtraSettings.BLOCK_KEY_SHARE);
        addToggleRow(content, "Spoof Device Identifiers",
                "Returns constant Android ID, Wi-Fi MAC, IMEI and cell identifiers",
                WiFiKeyExtraSettings.SPOOF_DEVICE_IDENTIFIERS);
        addToggleRow(content, "Hide Root Status",
                "Reports the device as not rooted",
                WiFiKeyExtraSettings.HIDE_ROOT_STATUS);
        addToggleRow(content, "Save Wi-Fi Passwords to System Settings",
                "Offers Android's saved-network prompt after a successful connection",
                WiFiKeyExtraSettings.SAVE_PASSWORD_TO_SYSTEM);

        addDivider(content);
        addCategory(content, "Prompts & Updates");
        addToggleRow(content, "Disable In-App Update Check",
                "Skips Play Core update checks and update prompts",
                WiFiKeyExtraSettings.DISABLE_UPDATE_CHECK);
        addToggleRow(content, "Skip Rating & In-App Review Prompts",
                "Suppresses Play Store rating and in-app review prompts",
                WiFiKeyExtraSettings.SKIP_REVIEW_PROMPTS);
        addToggleRow(content, "Skip Region Check",
                "Skips the region probe and China restriction dialog",
                WiFiKeyExtraSettings.SKIP_REGION_CHECK);
        addToggleRow(content, "Skip Foreground Splash Screen",
                "Skips the ad splash shown when returning to the app",
                WiFiKeyExtraSettings.SKIP_HOT_SPLASH);
        addToggleRow(content, "Disable Push Notifications",
                "Drops Firebase push messages and local random pushes",
                WiFiKeyExtraSettings.DISABLE_PUSH_NOTIFICATIONS);

        addDivider(content);
        addCategory(content, "Appearance & Extras");
        addToggleRow(content, "Follow System Dark Mode",
                "Uses a dark palette in night mode; restart WiFi Master after changing",
                WiFiKeyExtraSettings.FOLLOW_SYSTEM_DARK_MODE);
        addToggleRow(content, "Spoof Purchase Success",
                "Reports a successful purchase to the WebView pay page without Play billing",
                WiFiKeyExtraSettings.SPOOF_PURCHASE);

        addDivider(content);
        addCategory(content, "Reset");
        addActionRow(content, "Reset to Defaults",
                "Restores every switch on this screen to its default (on)",
                this::resetDefaults);
    }

    private void addCategory(LinearLayout parent, String label) {
        TextView heading = new TextView(this);
        heading.setText(label);
        heading.setTextSize(TypedValue.COMPLEX_UNIT_SP, 14f);
        heading.setTypeface(Typeface.create("sans-serif-medium", Typeface.NORMAL));
        heading.setTextColor(resolveColor(android.R.attr.colorAccent, COLOR_ACCENT));
        heading.setPadding(dp(16), dp(8), dp(16), dp(8));
        LinearLayout.LayoutParams params = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        params.topMargin = dp(16);
        parent.addView(heading, params);
    }

    private void addToggleRow(LinearLayout parent, String label, String summary, BoolSetting setting) {
        Row row = createRow(parent, label, summary);

        CheckBox checkBox = new CheckBox(this);
        checkBox.setContentDescription(label);
        checkBox.setClickable(true);
        checkBox.setFocusable(true);
        checkBox.setChecked(setting.get());
        checkBox.setOnCheckedChangeListener((button, checked) ->
                setting.set(this, checked));
        LinearLayout.LayoutParams boxParams = new LinearLayout.LayoutParams(dp(32), dp(32));
        boxParams.setMarginStart(dp(16));
        row.container.addView(checkBox, boxParams);

        row.container.setFocusable(false);
        row.container.setOnClickListener(v -> checkBox.toggle());
        toggleRows.add(new ToggleRow(setting, checkBox));
    }

    private void addActionRow(LinearLayout parent, String label, String summary, Runnable action) {
        Row row = createRow(parent, label, summary);
        row.container.setOnClickListener(v -> action.run());
    }

    private Row createRow(LinearLayout parent, String label, String summary) {
        LinearLayout container = new LinearLayout(this);
        container.setOrientation(LinearLayout.HORIZONTAL);
        container.setGravity(Gravity.CENTER_VERTICAL);
        container.setPaddingRelative(dp(16), 0, dp(16), 0);
        container.setClipToPadding(false);
        container.setMinimumHeight(dp(48));
        container.setClickable(true);
        container.setFocusable(true);
        Drawable background = resolveDrawable(android.R.attr.selectableItemBackground);
        if (background != null) {
            container.setBackground(background);
        }

        LinearLayout textColumn = new LinearLayout(this);
        textColumn.setOrientation(LinearLayout.VERTICAL);
        textColumn.setPadding(0, dp(16), 0, dp(16));

        TextView titleView = new TextView(this);
        titleView.setText(label);
        if (!applyTextAppearance(titleView, android.R.attr.textAppearanceListItem)) {
            titleView.setTextColor(COLOR_TEXT_PRIMARY);
        }

        TextView summaryView = new TextView(this);
        summaryView.setText(summary);
        applyTextAppearance(summaryView, android.R.attr.textAppearanceListItemSecondary);
        summaryView.setTextColor(resolveColorStateList(
                android.R.attr.textColorSecondary, COLOR_TEXT_SECONDARY));

        textColumn.addView(titleView, new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));
        textColumn.addView(summaryView, new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));
        container.addView(textColumn, new LinearLayout.LayoutParams(
                0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));

        parent.addView(container, new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));
        return new Row(container);
    }

    private void addDivider(LinearLayout parent) {
        View divider = new View(this);
        divider.setBackgroundColor(COLOR_DIVIDER);
        parent.addView(divider, new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, dp(1)));
    }

    private void resetDefaults() {
        WiFiKeyExtraSettings.reset(this);
        for (ToggleRow row : toggleRows) {
            row.checkBox.setChecked(row.setting.get());
        }
    }

    private boolean applyTextAppearance(TextView view, int attr) {
        TypedValue value = new TypedValue();
        if (getTheme().resolveAttribute(attr, value, true) && value.resourceId != 0) {
            view.setTextAppearance(this, value.resourceId);
            return true;
        }
        if (attr == android.R.attr.textAppearanceListItem) {
            view.setTextSize(TypedValue.COMPLEX_UNIT_SP, 16f);
        } else {
            view.setTextSize(TypedValue.COMPLEX_UNIT_SP, 14f);
        }
        return false;
    }

    private int resolveColor(int attr, int fallback) {
        try {
            TypedValue value = new TypedValue();
            if (getTheme().resolveAttribute(attr, value, true)) {
                if (value.type >= TypedValue.TYPE_FIRST_COLOR_INT
                        && value.type <= TypedValue.TYPE_LAST_COLOR_INT) {
                    return value.data;
                }
                if (value.resourceId != 0) {
                    return getResources().getColor(value.resourceId, getTheme());
                }
                if (value.data != 0) {
                    return value.data;
                }
            }
        } catch (Throwable ignored) {
        }
        return fallback;
    }

    private ColorStateList resolveColorStateList(int attr, int fallback) {
        try {
            TypedArray array = getTheme().obtainStyledAttributes(new int[]{attr});
            try {
                ColorStateList list = array.getColorStateList(0);
                if (list != null) {
                    return list;
                }
            } finally {
                array.recycle();
            }
        } catch (Throwable ignored) {
        }
        return ColorStateList.valueOf(fallback);
    }

    private Drawable resolveDrawable(int attr) {
        try {
            TypedValue value = new TypedValue();
            if (getTheme().resolveAttribute(attr, value, true) && value.resourceId != 0) {
                return getResources().getDrawable(value.resourceId, getTheme());
            }
        } catch (Throwable ignored) {
        }
        return null;
    }

    private int dp(float value) {
        return Math.round(TypedValue.applyDimension(TypedValue.COMPLEX_UNIT_DIP,
                value, getResources().getDisplayMetrics()));
    }

    private static final class Row {
        final LinearLayout container;

        Row(LinearLayout container) {
            this.container = container;
        }
    }

    /** White back chevron drawn in the 42dp slot used by the app's ActionTopBarView. */
    private final class BackChevronView extends View {

        private final Paint paint = new Paint(Paint.ANTI_ALIAS_FLAG);
        private final Path path = new Path();

        BackChevronView() {
            super(WiFiKeyExtraActivity.this);
            setClickable(true);
            setFocusable(true);
            paint.setColor(Color.WHITE);
            paint.setStyle(Paint.Style.STROKE);
            paint.setStrokeWidth(dp(2));
            paint.setStrokeCap(Paint.Cap.ROUND);
            paint.setStrokeJoin(Paint.Join.ROUND);
            StateListDrawable background = new StateListDrawable();
            background.addState(new int[]{android.R.attr.state_pressed},
                    new ColorDrawable(COLOR_ACTION_BAR_PRESSED));
            background.addState(new int[]{}, new ColorDrawable(Color.TRANSPARENT));
            setBackground(background);
        }

        @Override
        protected void onDraw(Canvas canvas) {
            super.onDraw(canvas);
            float top = dp(22);
            float middle = getHeight() / 2f;
            float bottom = getHeight() - dp(22);
            float right = dp(23);
            float left = dp(16);
            path.reset();
            path.moveTo(right, top);
            path.lineTo(left, middle);
            path.lineTo(right, bottom);
            canvas.drawPath(path, paint);
        }
    }
}
