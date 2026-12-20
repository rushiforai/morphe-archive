/*
 * Copyright (C) 2026 RyuuseiAkira (https://github.com/RyuuseiAkira/locket-patches)
 * Copyright (C) 2026 toidicakhia
 * Modified by https://github.com/toidicakhia/morphe-app-patches
 * SPDX-License-Identifier: GPL-3.0-or-later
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
// Dark rounded bottom-sheet dialogs for Location, Streak, and Time spoofers.

package me.toidicakhia.extension.locket.spoof;

import android.app.Activity;
import android.app.DatePickerDialog;
import android.app.Dialog;
import android.app.TimePickerDialog;
import android.content.res.ColorStateList;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.os.Handler;
import android.os.Looper;
import android.text.InputType;
import android.text.TextUtils;
import android.util.DisplayMetrics;
import android.util.TypedValue;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.view.Window;
import android.widget.EditText;
import android.widget.FrameLayout;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.Switch;
import android.widget.TextView;
import android.widget.Toast;

import java.lang.ref.WeakReference;
import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.Calendar;
import java.util.Date;
import java.util.Locale;
import java.util.concurrent.atomic.AtomicLong;

import me.toidicakhia.extension.locket.LocketFonts;
import me.toidicakhia.extension.locket.LocketSettings;
import me.toidicakhia.extension.locket.debug.LocketLogger;
import me.toidicakhia.extension.locket.settings.FeatureBoolSetting;
import me.toidicakhia.extension.locket.settings.LocketPreferences;
import me.toidicakhia.extension.locket.ui.LocketBottomSheetChrome;
import me.toidicakhia.extension.locket.ui.LocketTheme;
import me.toidicakhia.extension.locket.ui.LocketUiKit;

/**
 * Reusable dark rounded bottom-sheet configurators for the Location, Streak, and Time spoofers.
 *
 * <p>Opened either from Locket's native Captions bottom sheet shortcuts or from Locket Extra.
 * Built cleanly on {@link LocketBottomSheetChrome} so Phase 5 can unify them onto
 * {@code LocketBaseSheetDialog} and {@code LocketTheme}.
 */
@SuppressWarnings("unused")
public final class LocketSpoofDialogs {

    private static final String LOG_TAG = "LocketSpoofDialogs";
    private static final String TIME_PATTERN = "yyyy-MM-dd HH:mm";
    private static final int MAX_STREAK_DAYS = 36500;

    private static final int COLOR_SCRIM = LocketTheme.COLOR_BACKDROP;
    private static final int COLOR_SHEET_BG = LocketTheme.COLOR_SHEET_BG;
    private static final int COLOR_CARD_BG = LocketTheme.COLOR_CARD_BG;
    private static final int COLOR_INPUT_BG = LocketTheme.COLOR_SUBCARD_BG;
    private static final int COLOR_WHITE = LocketTheme.COLOR_WHITE;
    private static final int COLOR_WHITE_70 = 0xB3FFFFFF;
    private static final int COLOR_WHITE_50 = LocketTheme.COLOR_WHITE_50;
    private static final int COLOR_WHITE_20 = LocketTheme.COLOR_WHITE_20;
    private static final int COLOR_WHITE_12 = 0x1FFFFFFF;
    private static final int COLOR_WHITE_08 = LocketTheme.COLOR_WHITE_08;
    private static final int COLOR_GOLD = LocketTheme.COLOR_GOLD;
    private static final int COLOR_GOLD_LIGHT = LocketTheme.COLOR_GOLD_LIGHT;
    private static final int COLOR_GOLD_TINT = LocketTheme.COLOR_GOLD_TINT;
    private static final int COLOR_GOLD_STROKE = LocketTheme.COLOR_GOLD_STROKE;
    private static final int COLOR_ON_GOLD = LocketTheme.COLOR_SHEET_BG;
    private static final int COLOR_DANGER = LocketTheme.COLOR_DANGER;
    private static final int COLOR_DANGER_TINT = LocketTheme.COLOR_DANGER_TINT;
    private static final int COLOR_DANGER_STROKE = 0x44FF453A;

    private static final class CityPreset {
        final String label;
        final double lat;
        final double lon;

        CityPreset(String label, double lat, double lon) {
            this.label = label;
            this.lat = lat;
            this.lon = lon;
        }
    }

    private static final CityPreset[] WORLD_CITIES = {
            new CityPreset("\uD83C\uDDEF\uD83C\uDDF5 Tokyo", 35.6762, 139.6503),
            new CityPreset("\uD83C\uDDF0\uD83C\uDDF7 Seoul", 37.5665, 126.9780),
            new CityPreset("\uD83C\uDDFA\uD83C\uDDF8 New York", 40.7128, -74.0060),
            new CityPreset("\uD83C\uDDEB\uD83C\uDDF7 Paris", 48.8566, 2.3522),
            new CityPreset("\uD83C\uDDEC\uD83C\uDDE7 London", 51.5074, -0.1278),
            new CityPreset("\uD83C\uDDFB\uD83C\uDDF3 Ho Chi Minh", 10.8231, 106.6297),
            new CityPreset("\uD83C\uDDFB\uD83C\uDDF3 Hanoi", 21.0278, 105.8342),
            new CityPreset("\uD83C\uDDE6\uD83C\uDDFA Sydney", -33.8688, 151.2093),
            new CityPreset("\uD83C\uDDF8\uD83C\uDDEC Singapore", 1.3521, 103.8198),
            new CityPreset("\uD83C\uDDFA\uD83C\uDDF8 Los Angeles", 34.0522, -118.2437),
    };

    private static final int[] STREAK_PRESETS = {7, 30, 100, 365, 500, 999, 1000, 3650};

    private static WeakReference<Dialog> activeDialogRef = new WeakReference<>(null);

    private LocketSpoofDialogs() {
    }

    /**
     * Opens the Location Spoofer dark bottom sheet with live toggle, world city presets,
     * and custom latitude/longitude inputs.
     */
    public static Dialog showLocationSpoofer(Activity activity, Runnable onChanged) {
        return openSheetOnMain(activity, host -> openSheet(host, new LocationSheet(host, onChanged)));
    }

    /**
     * Opens the Streak Spoofer dark bottom sheet with live toggle, quick presets,
     * and custom day-count input.
     */
    public static Dialog showStreakSpoofer(Activity activity, Runnable onChanged) {
        return openSheetOnMain(activity, host -> openSheet(host, new StreakSheet(host, onChanged)));
    }

    /**
     * Opens the Time Spoofer dark bottom sheet with live toggle, native date/time pickers,
     * quick shifts, and reset to real time.
     */
    public static Dialog showTimeSpoofer(Activity activity, Runnable onChanged) {
        return openSheetOnMain(activity, host -> openSheet(host, new TimeSheet(host, onChanged)));
    }

    // ------------------------------------------------------------------
    // Pure-Java validation & formatting helpers (unit-testable)
    // ------------------------------------------------------------------

    static double parseCoordinate(String raw, double min, double max) {
        if (raw == null) {
            return Double.NaN;
        }
        String trimmed = raw.trim().replace(',', '.');
        if (trimmed.isEmpty()) {
            return Double.NaN;
        }
        try {
            double parsed = Double.parseDouble(trimmed);
            if (Double.isNaN(parsed) || Double.isInfinite(parsed)) {
                return Double.NaN;
            }
            return Math.max(min, Math.min(max, parsed));
        } catch (NumberFormatException ignored) {
            return Double.NaN;
        }
    }

    static int parseStreakDays(String raw) {
        if (raw == null) {
            return 0;
        }
        String trimmed = raw.trim();
        if (trimmed.isEmpty()) {
            return 0;
        }
        try {
            long parsed = Long.parseLong(trimmed);
            if (parsed <= 0L) {
                return 0;
            }
            return (int) Math.min(MAX_STREAK_DAYS, parsed);
        } catch (NumberFormatException ignored) {
            if (isPositiveDigits(trimmed)) {
                return MAX_STREAK_DAYS;
            }
            return 0;
        }
    }

    private static boolean isPositiveDigits(String value) {
        int start = value.charAt(0) == '+' ? 1 : 0;
        if (start >= value.length()) {
            return false;
        }
        for (int i = start; i < value.length(); i++) {
            char c = value.charAt(i);
            if (c < '0' || c > '9') {
                return false;
            }
        }
        return true;
    }

    static String formatSpoofTime(long millis) {
        if (millis <= 0L) {
            return "Real device clock";
        }
        return new SimpleDateFormat(TIME_PATTERN, Locale.US).format(new Date(millis));
    }

    static long parseSpoofTime(String raw) {
        if (raw == null) {
            return 0L;
        }
        String trimmed = raw.trim();
        if (trimmed.isEmpty()) {
            return 0L;
        }
        SimpleDateFormat fmt = new SimpleDateFormat(TIME_PATTERN, Locale.US);
        fmt.setLenient(false);
        try {
            Date parsed = fmt.parse(trimmed);
            return parsed != null ? Math.max(0L, parsed.getTime()) : 0L;
        } catch (ParseException ignored) {
            return 0L;
        }
    }

    // ------------------------------------------------------------------
    // Activity / Dialog lifecycle helpers
    // ------------------------------------------------------------------

    private interface ActivityDialogAction {
        Dialog run(Activity host);
    }

    private static Dialog openSheetOnMain(Activity activity, ActivityDialogAction action) {
        if (activity == null || activity.isFinishing() || activity.isDestroyed()) {
            return null;
        }
        if (Looper.myLooper() == Looper.getMainLooper()) {
            return action.run(activity);
        }
        final WeakReference<Activity> ref = new WeakReference<>(activity);
        new Handler(Looper.getMainLooper()).post(() -> {
            Activity host = ref.get();
            if (host != null && !host.isFinishing() && !host.isDestroyed()) {
                action.run(host);
            }
        });
        return null;
    }

    private static Dialog openSheet(Activity activity, BaseSpoofSheet dialog) {
        Dialog existing = activeDialogRef.get();
        if (existing != null) {
            try {
                if (existing.isShowing()) {
                    existing.dismiss();
                }
            } catch (RuntimeException ignored) {
            }
        }
        try {
            LocketPreferences.init(activity);
            dialog.initContent();
            activeDialogRef = new WeakReference<>(dialog);
            dialog.setOnDismissListener(ignored -> {
                if (activeDialogRef.get() == dialog) {
                    activeDialogRef = new WeakReference<>(null);
                }
            });
            dialog.show();
            if (!dialog.isShowing() && activeDialogRef.get() == dialog) {
                activeDialogRef = new WeakReference<>(null);
                return null;
            }
            return dialog.isShowing() ? dialog : null;
        } catch (RuntimeException ex) {
            if (activeDialogRef.get() == dialog) {
                activeDialogRef = new WeakReference<>(null);
            }
            LocketLogger.w(LOG_TAG, "Failed to open spoof dialog: " + ex.getMessage());
            return null;
        }
    }

    private static void notifyChanged(Runnable onChanged) {
        if (onChanged != null) {
            try {
                onChanged.run();
            } catch (Throwable ignored) {
            }
        }
    }

    // ------------------------------------------------------------------
    // Shared dark rounded bottom sheet base
    // ------------------------------------------------------------------

    abstract static class BaseSpoofSheet extends Dialog {

        final Activity hostActivity;
        final Runnable onChanged;
        final float density;
        Typeface fontBold;
        Typeface fontMedium;

        private boolean contentInitialized;
        private boolean suppressTogglePersistence;
        private View backdropView;
        private View sheetContainer;

        BaseSpoofSheet(Activity activity, Runnable onChanged) {
            super(activity, android.R.style.Theme_Translucent_NoTitleBar);
            this.hostActivity = activity;
            this.onChanged = onChanged;
            DisplayMetrics dm = activity.getResources().getDisplayMetrics();
            this.density = dm.density > 0f ? dm.density : 1f;
            requestWindowFeature(Window.FEATURE_NO_TITLE);
            setCancelable(true);
            setCanceledOnTouchOutside(true);
        }

        final void initContent() {
            if (contentInitialized) {
                return;
            }
            contentInitialized = true;
            this.fontBold = resolveTypeface(Typeface.BOLD);
            this.fontMedium = resolveTypeface(Typeface.NORMAL);
            setContentView(buildShell());
        }

        final void setSwitchCheckedProgrammatically(Switch toggle, boolean checked) {
            if (toggle == null || toggle.isChecked() == checked) {
                return;
            }
            suppressTogglePersistence = true;
            try {
                toggle.setChecked(checked);
            } finally {
                suppressTogglePersistence = false;
            }
        }

        abstract String sheetTitle();

        abstract String footerNotice();

        abstract void buildBody(LinearLayout content);

        int dp(float value) {
            return Math.round(value * density);
        }

        private Typeface resolveTypeface(int style) {
            int weight = style == Typeface.BOLD ? LocketFonts.WEIGHT_BOLD : LocketFonts.WEIGHT_MEDIUM;
            return LocketFonts.resolveUiTypeface(hostActivity, weight);
        }

        @Override
        protected void onStart() {
            super.onStart();
            LocketBottomSheetChrome.configureWindow(
                    getWindow(), backdropView, sheetContainer, dp(32), dp(14), true);
            LocketBottomSheetChrome.animateEntrance(sheetContainer, density);
        }

        @Override
        public void show() {
            if (hostActivity == null || hostActivity.isFinishing() || hostActivity.isDestroyed()) {
                return;
            }
            super.show();
            LocketUiKit.trackDialogForLifecycle(hostActivity, this);
        }

        private View buildShell() {
            FrameLayout backdrop = new FrameLayout(getContext());
            backdrop.setBackgroundColor(COLOR_SCRIM);
            backdrop.setLayoutParams(new ViewGroup.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT));
            backdrop.setOnClickListener(v -> dismiss());
            this.backdropView = backdrop;

            LinearLayout sheet = new LinearLayout(getContext());
            sheet.setOrientation(LinearLayout.VERTICAL);
            sheet.setClickable(true);
            sheet.setBackground(LocketBottomSheetChrome.buildSheetBackground(
                    density, COLOR_SHEET_BG, COLOR_WHITE_12));
            sheet.setPadding(0, dp(10), 0, dp(14));
            FrameLayout.LayoutParams sheetLp = new FrameLayout.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT,
                    ViewGroup.LayoutParams.WRAP_CONTENT,
                    Gravity.BOTTOM
            );
            sheetLp.topMargin = dp(32);
            sheet.setLayoutParams(sheetLp);
            this.sheetContainer = sheet;

            sheet.addView(LocketBottomSheetChrome.buildGrabber(getContext(), density, COLOR_WHITE_20));
            sheet.addView(buildHeader());

            ScrollView scroll = new ScrollView(getContext()) {
                @Override
                protected void onMeasure(int widthMeasureSpec, int heightMeasureSpec) {
                    DisplayMetrics dm = getResources().getDisplayMetrics();
                    int maxHeight = Math.max(dp(220), Math.round(dm.heightPixels * 0.72f));
                    int incomingMode = MeasureSpec.getMode(heightMeasureSpec);
                    if (incomingMode != MeasureSpec.UNSPECIFIED) {
                        maxHeight = Math.max(0, Math.min(maxHeight, MeasureSpec.getSize(heightMeasureSpec)));
                    }
                    super.onMeasure(
                            widthMeasureSpec,
                            MeasureSpec.makeMeasureSpec(maxHeight, MeasureSpec.AT_MOST)
                    );
                }
            };
            scroll.setVerticalScrollBarEnabled(false);
            scroll.setLayoutParams(new LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT,
                    ViewGroup.LayoutParams.WRAP_CONTENT,
                    1f));

            LinearLayout content = new LinearLayout(getContext());
            content.setOrientation(LinearLayout.VERTICAL);
            content.setPadding(dp(16), dp(4), dp(16), dp(8));
            content.setLayoutParams(new FrameLayout.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));

            buildBody(content);
            scroll.addView(content);
            sheet.addView(scroll);

            String footer = footerNotice();
            if (footer != null && !footer.isEmpty()) {
                TextView notice = new TextView(getContext());
                notice.setText(footer);
                notice.setTextColor(COLOR_WHITE_50);
                notice.setTextSize(TypedValue.COMPLEX_UNIT_SP, 11.5f);
                notice.setTypeface(fontMedium);
                notice.setGravity(Gravity.CENTER);
                notice.setPadding(dp(16), dp(8), dp(16), dp(2));
                sheet.addView(notice);
            }

            backdrop.addView(sheet);
            return backdrop;
        }

        private View buildHeader() {
            LinearLayout header = new LinearLayout(getContext());
            header.setOrientation(LinearLayout.HORIZONTAL);
            header.setGravity(Gravity.CENTER_VERTICAL);
            header.setPadding(dp(20), dp(4), dp(16), dp(10));

            TextView title = new TextView(getContext());
            title.setText(sheetTitle());
            title.setTextColor(COLOR_WHITE);
            title.setTextSize(TypedValue.COMPLEX_UNIT_SP, 18.5f);
            title.setTypeface(fontBold);
            title.setSingleLine(true);
            title.setEllipsize(TextUtils.TruncateAt.END);
            LinearLayout.LayoutParams titleLp = new LinearLayout.LayoutParams(
                    0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f);
            titleLp.rightMargin = dp(8);
            title.setLayoutParams(titleLp);
            header.addView(title);

            header.addView(LocketBottomSheetChrome.buildCloseButton(
                    getContext(), density, COLOR_WHITE_70, COLOR_WHITE_08,
                    "Close " + sheetTitle(), this::dismiss));
            return header;
        }

        LinearLayout buildCard(int topMarginDp) {
            LinearLayout card = LocketBottomSheetChrome.buildCard(
                    getContext(), density, COLOR_CARD_BG, COLOR_WHITE_08);
            card.setPadding(dp(14), dp(12), dp(14), dp(12));
            LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
            lp.topMargin = dp(topMarginDp);
            card.setLayoutParams(lp);
            return card;
        }

        TextView buildSectionLabel(String text, int topMarginDp) {
            TextView label = new TextView(getContext());
            label.setText(text);
            label.setTextColor(COLOR_WHITE_50);
            label.setTextSize(TypedValue.COMPLEX_UNIT_SP, 11.5f);
            label.setTypeface(fontBold);
            label.setLetterSpacing(0.06f);
            LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
            lp.topMargin = dp(topMarginDp);
            lp.bottomMargin = dp(6);
            lp.leftMargin = dp(2);
            label.setLayoutParams(lp);
            return label;
        }

        EditText buildDarkInput(String hint, String initialText, int inputType) {
            EditText input = new EditText(getContext());
            input.setHint(hint);
            input.setHintTextColor(COLOR_WHITE_50);
            input.setTextColor(COLOR_WHITE);
            input.setTextSize(TypedValue.COMPLEX_UNIT_SP, 14f);
            input.setTypeface(fontMedium);
            input.setSingleLine(true);
            input.setInputType(inputType);
            input.setPadding(dp(12), dp(10), dp(12), dp(10));
            GradientDrawable bg = new GradientDrawable();
            bg.setColor(COLOR_INPUT_BG);
            bg.setCornerRadius(dp(12));
            bg.setStroke(dp(1), COLOR_WHITE_12);
            input.setBackground(bg);
            if (initialText != null) {
                input.setText(initialText);
            }
            return input;
        }

        TextView buildChip(String text, boolean selected) {
            TextView chip = new TextView(getContext());
            chip.setText(text);
            chip.setTextSize(TypedValue.COMPLEX_UNIT_SP, 12.5f);
            chip.setTypeface(fontBold);
            chip.setSingleLine(true);
            chip.setEllipsize(TextUtils.TruncateAt.END);
            chip.setGravity(Gravity.CENTER);
            chip.setMinimumHeight(dp(38));
            chip.setPadding(dp(10), dp(8), dp(10), dp(8));
            styleChip(chip, selected);
            return chip;
        }

        void styleChip(TextView chip, boolean selected) {
            GradientDrawable bg = new GradientDrawable();
            bg.setCornerRadius(dp(12));
            if (selected) {
                bg.setColor(COLOR_GOLD_TINT);
                bg.setStroke(dp(1), COLOR_GOLD_STROKE);
                chip.setTextColor(COLOR_GOLD_LIGHT);
            } else {
                bg.setColor(COLOR_WHITE_08);
                bg.setStroke(dp(1), COLOR_WHITE_12);
                chip.setTextColor(COLOR_WHITE);
            }
            chip.setBackground(bg);
        }

        LinearLayout buildToggleCard(
                String titleText,
                FeatureBoolSetting setting,
                TextView[] subtitleOut,
                Switch[] switchOut,
                Runnable onToggled
        ) {
            LinearLayout card = buildCard(0);
            card.setOrientation(LinearLayout.HORIZONTAL);
            card.setGravity(Gravity.CENTER_VERTICAL);

            LinearLayout textCol = new LinearLayout(getContext());
            textCol.setOrientation(LinearLayout.VERTICAL);
            LinearLayout.LayoutParams colLp = new LinearLayout.LayoutParams(
                    0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f);
            colLp.rightMargin = dp(12);
            textCol.setLayoutParams(colLp);

            TextView title = new TextView(getContext());
            title.setText(titleText);
            title.setTextColor(COLOR_WHITE);
            title.setTextSize(TypedValue.COMPLEX_UNIT_SP, 15f);
            title.setTypeface(fontBold);
            textCol.addView(title);

            TextView subtitle = new TextView(getContext());
            subtitle.setTextColor(COLOR_WHITE_70);
            subtitle.setTextSize(TypedValue.COMPLEX_UNIT_SP, 12.5f);
            subtitle.setTypeface(fontMedium);
            LinearLayout.LayoutParams subLp = new LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
            subLp.topMargin = dp(2);
            subtitle.setLayoutParams(subLp);
            textCol.addView(subtitle);
            card.addView(textCol);

            Switch toggle = new Switch(getContext());
            toggle.setChecked(setting.get());
            ColorStateList thumbTint = new ColorStateList(
                    new int[][]{
                            new int[]{android.R.attr.state_checked},
                            new int[]{}
                    },
                    new int[]{COLOR_GOLD, 0xFFB0B0B6}
            );
            ColorStateList trackTint = new ColorStateList(
                    new int[][]{
                            new int[]{android.R.attr.state_checked},
                            new int[]{}
                    },
                    new int[]{0x55E8B84B, 0x44FFFFFF}
            );
            toggle.setThumbTintList(thumbTint);
            toggle.setTrackTintList(trackTint);
            toggle.setOnCheckedChangeListener((buttonView, isChecked) -> {
                if (suppressTogglePersistence) {
                    return;
                }
                setting.set(hostActivity, isChecked);
                LocketPreferences.flush(hostActivity);
                if (onToggled != null) {
                    onToggled.run();
                }
                notifyChanged(onChanged);
            });
            card.addView(toggle);

            if (subtitleOut != null && subtitleOut.length > 0) {
                subtitleOut[0] = subtitle;
            }
            if (switchOut != null && switchOut.length > 0) {
                switchOut[0] = toggle;
            }
            return card;
        }

        LinearLayout buildActionRow(
                String resetLabel,
                Runnable onReset,
                String saveLabel,
                Runnable onSave
        ) {
            LinearLayout row = new LinearLayout(getContext());
            row.setOrientation(LinearLayout.HORIZONTAL);
            row.setGravity(Gravity.CENTER_VERTICAL);
            LinearLayout.LayoutParams rowLp = new LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
            rowLp.topMargin = dp(14);
            row.setLayoutParams(rowLp);

            TextView resetBtn = new TextView(getContext());
            resetBtn.setText(resetLabel);
            resetBtn.setTextColor(COLOR_DANGER);
            resetBtn.setTextSize(TypedValue.COMPLEX_UNIT_SP, 13.5f);
            resetBtn.setTypeface(fontBold);
            resetBtn.setGravity(Gravity.CENTER);
            resetBtn.setMinimumHeight(dp(44));
            resetBtn.setPadding(dp(14), dp(10), dp(14), dp(10));
            GradientDrawable resetBg = new GradientDrawable();
            resetBg.setColor(COLOR_DANGER_TINT);
            resetBg.setCornerRadius(dp(14));
            resetBg.setStroke(dp(1), COLOR_DANGER_STROKE);
            resetBtn.setBackground(resetBg);
            LinearLayout.LayoutParams resetLp = new LinearLayout.LayoutParams(
                    0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f);
            resetLp.rightMargin = dp(8);
            resetBtn.setLayoutParams(resetLp);
            resetBtn.setOnClickListener(v -> onReset.run());
            row.addView(resetBtn);

            TextView saveBtn = new TextView(getContext());
            saveBtn.setText(saveLabel);
            saveBtn.setTextColor(COLOR_ON_GOLD);
            saveBtn.setTextSize(TypedValue.COMPLEX_UNIT_SP, 14f);
            saveBtn.setTypeface(fontBold);
            saveBtn.setGravity(Gravity.CENTER);
            saveBtn.setMinimumHeight(dp(44));
            saveBtn.setPadding(dp(16), dp(10), dp(16), dp(10));
            GradientDrawable saveBg = new GradientDrawable(
                    GradientDrawable.Orientation.LEFT_RIGHT,
                    new int[]{COLOR_GOLD_LIGHT, COLOR_GOLD}
            );
            saveBg.setCornerRadius(dp(14));
            saveBtn.setBackground(saveBg);
            LinearLayout.LayoutParams saveLp = new LinearLayout.LayoutParams(
                    0, ViewGroup.LayoutParams.WRAP_CONTENT, 1.35f);
            saveBtn.setLayoutParams(saveLp);
            saveBtn.setOnClickListener(v -> onSave.run());
            row.addView(saveBtn);

            return row;
        }
    }

    // ------------------------------------------------------------------
    // 1. Location Spoofer Sheet
    // ------------------------------------------------------------------

    private static final class LocationSheet extends BaseSpoofSheet {

        private TextView statusSubtitle;
        private Switch enabledSwitch;
        private EditText latInput;
        private EditText lonInput;
        private TextView[] cityChips;

        LocationSheet(Activity activity, Runnable onChanged) {
            super(activity, onChanged);
        }

        @Override
        String sheetTitle() {
            return "\uD83D\uDCCD Location Spoofer";
        }

        @Override
        String footerNotice() {
            return "Applies to weather & location overlays";
        }

        @Override
        void buildBody(LinearLayout content) {
            TextView[] subHolder = new TextView[1];
            Switch[] switchHolder = new Switch[1];
            content.addView(buildToggleCard(
                    "Spoof Location",
                    LocketSettings.LOCATION_SPOOF_ENABLED,
                    subHolder,
                    switchHolder,
                    this::refreshStatus
            ));
            this.statusSubtitle = subHolder[0];
            this.enabledSwitch = switchHolder[0];

            content.addView(buildSectionLabel("WORLD CITY PRESETS", 12));
            LinearLayout presetCard = buildCard(0);
            cityChips = new TextView[WORLD_CITIES.length];
            for (int i = 0; i < WORLD_CITIES.length; i += 2) {
                LinearLayout row = new LinearLayout(getContext());
                row.setOrientation(LinearLayout.HORIZONTAL);
                LinearLayout.LayoutParams rowLp = new LinearLayout.LayoutParams(
                        ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
                if (i > 0) {
                    rowLp.topMargin = dp(8);
                }
                row.setLayoutParams(rowLp);

                for (int col = 0; col < 2; col++) {
                    int idx = i + col;
                    if (idx >= WORLD_CITIES.length) {
                        View spacer = new View(getContext());
                        spacer.setLayoutParams(new LinearLayout.LayoutParams(0, 1, 1f));
                        row.addView(spacer);
                        continue;
                    }
                    final CityPreset city = WORLD_CITIES[idx];
                    TextView chip = buildChip(city.label, isSelectedCity(city));
                    LinearLayout.LayoutParams chipLp = new LinearLayout.LayoutParams(
                            0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f);
                    if (col == 0) {
                        chipLp.rightMargin = dp(8);
                    }
                    chip.setLayoutParams(chipLp);
                    chip.setOnClickListener(v -> {
                        latInput.setText(String.format(Locale.US, "%.4f", city.lat));
                        lonInput.setText(String.format(Locale.US, "%.4f", city.lon));
                        setSwitchCheckedProgrammatically(enabledSwitch, true);
                        updateCityHighlights(idx);
                        refreshStatus();
                    });
                    cityChips[idx] = chip;
                    row.addView(chip);
                }
                presetCard.addView(row);
            }
            content.addView(presetCard);

            content.addView(buildSectionLabel("CUSTOM COORDINATES", 12));
            LinearLayout coordCard = buildCard(0);
            LinearLayout inputRow = new LinearLayout(getContext());
            inputRow.setOrientation(LinearLayout.HORIZONTAL);
            int coordInputType = InputType.TYPE_CLASS_NUMBER
                    | InputType.TYPE_NUMBER_FLAG_DECIMAL
                    | InputType.TYPE_NUMBER_FLAG_SIGNED;

            String initLat = LocketSettings.hasSpoofCoordinates()
                    ? String.format(Locale.US, "%.4f", LocketSettings.getSpoofLatitude())
                    : "";
            String initLon = LocketSettings.hasSpoofCoordinates()
                    ? String.format(Locale.US, "%.4f", LocketSettings.getSpoofLongitude())
                    : "";

            latInput = buildDarkInput("Latitude (-90..90)", initLat, coordInputType);
            LinearLayout.LayoutParams latLp = new LinearLayout.LayoutParams(
                    0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f);
            latLp.rightMargin = dp(8);
            latInput.setLayoutParams(latLp);

            lonInput = buildDarkInput("Longitude (-180..180)", initLon, coordInputType);
            lonInput.setLayoutParams(new LinearLayout.LayoutParams(
                    0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));

            inputRow.addView(latInput);
            inputRow.addView(lonInput);
            coordCard.addView(inputRow);
            content.addView(coordCard);

            content.addView(buildActionRow(
                    "Reset to Real",
                    this::resetLocation,
                    "Save Location",
                    this::saveLocation
            ));
            refreshStatus();
        }

        private boolean isSelectedCity(CityPreset city) {
            if (!LocketSettings.hasSpoofCoordinates()) {
                return false;
            }
            return Math.abs(LocketSettings.getSpoofLatitude() - city.lat) < 0.005
                    && Math.abs(LocketSettings.getSpoofLongitude() - city.lon) < 0.005;
        }

        private void updateCityHighlights(int selectedIdx) {
            if (cityChips == null) {
                return;
            }
            for (int i = 0; i < cityChips.length; i++) {
                if (cityChips[i] != null) {
                    styleChip(cityChips[i], i == selectedIdx);
                }
            }
        }

        private void refreshStatus() {
            if (statusSubtitle == null) {
                return;
            }
            boolean on = enabledSwitch != null && enabledSwitch.isChecked();
            double lat = latInput != null
                    ? parseCoordinate(latInput.getText().toString(), -90.0, 90.0)
                    : LocketSettings.getSpoofLatitude();
            double lon = lonInput != null
                    ? parseCoordinate(lonInput.getText().toString(), -180.0, 180.0)
                    : LocketSettings.getSpoofLongitude();
            if (!on) {
                statusSubtitle.setText("Off \u00B7 Using real GPS location");
            } else if (!Double.isNaN(lat) && !Double.isNaN(lon)) {
                statusSubtitle.setText(String.format(Locale.US, "Active \u00B7 %.4f, %.4f", lat, lon));
            } else {
                statusSubtitle.setText("On \u00B7 Pick a city or enter coordinates");
            }
        }

        private void resetLocation() {
            LocketSettings.setSpoofCoordinates(hostActivity, Double.NaN, Double.NaN);
            LocketSettings.LOCATION_SPOOF_ENABLED.set(hostActivity, false);
            LocketPreferences.flush(hostActivity);
            notifyChanged(onChanged);
            Toast.makeText(hostActivity, "Location reset to real GPS", Toast.LENGTH_SHORT).show();
            dismiss();
        }

        private void saveLocation() {
            String rawLat = latInput.getText().toString().trim();
            String rawLon = lonInput.getText().toString().trim();
            if (rawLat.isEmpty() && rawLon.isEmpty()) {
                resetLocation();
                return;
            }
            double lat = parseCoordinate(rawLat, -90.0, 90.0);
            double lon = parseCoordinate(rawLon, -180.0, 180.0);
            if (Double.isNaN(lat) || Double.isNaN(lon)) {
                Toast.makeText(hostActivity, "Enter valid latitude and longitude", Toast.LENGTH_SHORT).show();
                return;
            }
            LocketSettings.setSpoofCoordinates(hostActivity, lat, lon);
            LocketSettings.LOCATION_SPOOF_ENABLED.set(hostActivity, enabledSwitch.isChecked());
            LocketPreferences.flush(hostActivity);
            notifyChanged(onChanged);
            Toast.makeText(
                    hostActivity,
                    String.format(Locale.US, "Spoof location saved (%.4f, %.4f)", lat, lon),
                    Toast.LENGTH_SHORT
            ).show();
            dismiss();
        }
    }

    // ------------------------------------------------------------------
    // 2. Streak Spoofer Sheet
    // ------------------------------------------------------------------

    private static final class StreakSheet extends BaseSpoofSheet {

        private TextView statusSubtitle;
        private Switch enabledSwitch;
        private EditText daysInput;
        private TextView[] presetChips;

        StreakSheet(Activity activity, Runnable onChanged) {
            super(activity, onChanged);
        }

        @Override
        String sheetTitle() {
            return "\uD83D\uDD25 Streak Spoofer";
        }

        @Override
        String footerNotice() {
            return "Display only; server streak is unchanged";
        }

        @Override
        void buildBody(LinearLayout content) {
            TextView[] subHolder = new TextView[1];
            Switch[] switchHolder = new Switch[1];
            content.addView(buildToggleCard(
                    "Spoof Streak",
                    LocketSettings.STREAK_SPOOF_ENABLED,
                    subHolder,
                    switchHolder,
                    this::refreshStatus
            ));
            this.statusSubtitle = subHolder[0];
            this.enabledSwitch = switchHolder[0];

            int currentDays = LocketSettings.STREAK_SPOOF_DAYS.get();

            content.addView(buildSectionLabel("QUICK PRESETS", 12));
            LinearLayout presetCard = buildCard(0);
            presetChips = new TextView[STREAK_PRESETS.length];
            for (int i = 0; i < STREAK_PRESETS.length; i += 4) {
                LinearLayout row = new LinearLayout(getContext());
                row.setOrientation(LinearLayout.HORIZONTAL);
                LinearLayout.LayoutParams rowLp = new LinearLayout.LayoutParams(
                        ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
                if (i > 0) {
                    rowLp.topMargin = dp(8);
                }
                row.setLayoutParams(rowLp);

                for (int col = 0; col < 4; col++) {
                    int idx = i + col;
                    if (idx >= STREAK_PRESETS.length) {
                        View spacer = new View(getContext());
                        spacer.setLayoutParams(new LinearLayout.LayoutParams(0, 1, 1f));
                        row.addView(spacer);
                        continue;
                    }
                    final int days = STREAK_PRESETS[idx];
                    TextView chip = buildChip(days + "d", days == currentDays);
                    LinearLayout.LayoutParams chipLp = new LinearLayout.LayoutParams(
                            0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f);
                    if (col < 3) {
                        chipLp.rightMargin = dp(6);
                    }
                    chip.setLayoutParams(chipLp);
                    chip.setOnClickListener(v -> {
                        daysInput.setText(String.valueOf(days));
                        setSwitchCheckedProgrammatically(enabledSwitch, true);
                        updatePresetHighlights(days);
                        refreshStatus();
                    });
                    presetChips[idx] = chip;
                    row.addView(chip);
                }
                presetCard.addView(row);
            }
            content.addView(presetCard);

            content.addView(buildSectionLabel("CUSTOM DAYS (0 - 36500)", 12));
            LinearLayout inputCard = buildCard(0);
            daysInput = buildDarkInput(
                    "0 = real streak",
                    currentDays > 0 ? String.valueOf(currentDays) : "",
                    InputType.TYPE_CLASS_NUMBER
            );
            daysInput.setLayoutParams(new LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));
            inputCard.addView(daysInput);
            content.addView(inputCard);

            content.addView(buildActionRow(
                    "Reset",
                    this::resetStreak,
                    "Save Streak",
                    this::saveStreak
            ));
            refreshStatus();
        }

        private void updatePresetHighlights(int selectedDays) {
            if (presetChips == null) {
                return;
            }
            for (int i = 0; i < presetChips.length; i++) {
                if (presetChips[i] != null) {
                    styleChip(presetChips[i], STREAK_PRESETS[i] == selectedDays);
                }
            }
        }

        private void refreshStatus() {
            if (statusSubtitle == null) {
                return;
            }
            boolean on = enabledSwitch != null && enabledSwitch.isChecked();
            int days = daysInput != null
                    ? parseStreakDays(daysInput.getText().toString())
                    : LocketSettings.STREAK_SPOOF_DAYS.get();
            if (!on || days <= 0) {
                statusSubtitle.setText("Off \u00B7 Showing real streak");
            } else {
                statusSubtitle.setText("Active \u00B7 Showing " + days + " days");
            }
        }

        private void resetStreak() {
            LocketSettings.STREAK_SPOOF_DAYS.set(hostActivity, 0);
            LocketSettings.STREAK_SPOOF_ENABLED.set(hostActivity, false);
            LocketPreferences.flush(hostActivity);
            notifyChanged(onChanged);
            Toast.makeText(hostActivity, "Streak reset to real count", Toast.LENGTH_SHORT).show();
            dismiss();
        }

        private void saveStreak() {
            int days = parseStreakDays(daysInput.getText().toString());
            LocketSettings.STREAK_SPOOF_DAYS.set(hostActivity, days);
            LocketSettings.STREAK_SPOOF_ENABLED.set(hostActivity, enabledSwitch.isChecked() && days > 0);
            LocketPreferences.flush(hostActivity);
            notifyChanged(onChanged);
            String msg = (enabledSwitch.isChecked() && days > 0)
                    ? "Streak spoof set to " + days + " days"
                    : "Streak spoof cleared";
            Toast.makeText(hostActivity, msg, Toast.LENGTH_SHORT).show();
            dismiss();
        }
    }

    // ------------------------------------------------------------------
    // 3. Time Spoofer Sheet
    // ------------------------------------------------------------------

    private static final class TimeSheet extends BaseSpoofSheet {

        private final AtomicLong selectedMillis = new AtomicLong(0L);
        private TextView statusSubtitle;
        private Switch enabledSwitch;
        private TextView previewValue;
        private EditText manualInput;
        private Dialog activePickerDialog;

        TimeSheet(Activity activity, Runnable onChanged) {
            super(activity, onChanged);
        }

        @Override
        public void dismiss() {
            dismissActivePicker();
            super.dismiss();
        }

        private void dismissActivePicker() {
            Dialog picker = activePickerDialog;
            activePickerDialog = null;
            if (picker != null) {
                try {
                    if (picker.isShowing()) {
                        picker.dismiss();
                    }
                } catch (RuntimeException ignored) {
                }
            }
        }

        @Override
        String sheetTitle() {
            return "\u23F0 Time Spoofer";
        }

        @Override
        String footerNotice() {
            return "Freezes app-level clock for time overlays";
        }

        @Override
        void buildBody(LinearLayout content) {
            long stored = LocketSettings.TIME_SPOOF_MILLIS.get();
            selectedMillis.set(stored > 0L ? stored : System.currentTimeMillis());

            TextView[] subHolder = new TextView[1];
            Switch[] switchHolder = new Switch[1];
            content.addView(buildToggleCard(
                    "Spoof Time",
                    LocketSettings.TIME_SPOOF_ENABLED,
                    subHolder,
                    switchHolder,
                    this::refreshDisplay
            ));
            this.statusSubtitle = subHolder[0];
            this.enabledSwitch = switchHolder[0];

            content.addView(buildSectionLabel("DATE & TIME", 12));
            LinearLayout pickerCard = buildCard(0);

            previewValue = new TextView(getContext());
            previewValue.setTextColor(COLOR_GOLD_LIGHT);
            previewValue.setTextSize(TypedValue.COMPLEX_UNIT_SP, 20f);
            previewValue.setTypeface(fontBold);
            previewValue.setGravity(Gravity.CENTER);
            previewValue.setPadding(dp(12), dp(10), dp(12), dp(10));
            GradientDrawable previewBg = new GradientDrawable();
            previewBg.setColor(COLOR_INPUT_BG);
            previewBg.setCornerRadius(dp(12));
            previewBg.setStroke(dp(1), COLOR_WHITE_12);
            previewValue.setBackground(previewBg);
            pickerCard.addView(previewValue);

            LinearLayout pickerButtons = new LinearLayout(getContext());
            pickerButtons.setOrientation(LinearLayout.HORIZONTAL);
            LinearLayout.LayoutParams pbLp = new LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
            pbLp.topMargin = dp(10);
            pickerButtons.setLayoutParams(pbLp);

            TextView dateBtn = buildChip("\uD83D\uDCC5 Pick Date", false);
            LinearLayout.LayoutParams dateLp = new LinearLayout.LayoutParams(
                    0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f);
            dateLp.rightMargin = dp(8);
            dateBtn.setLayoutParams(dateLp);
            dateBtn.setOnClickListener(v -> openDatePicker());
            pickerButtons.addView(dateBtn);

            TextView timeBtn = buildChip("\uD83D\uDD52 Pick Time", false);
            timeBtn.setLayoutParams(new LinearLayout.LayoutParams(
                    0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));
            timeBtn.setOnClickListener(v -> openTimePicker());
            pickerButtons.addView(timeBtn);
            pickerCard.addView(pickerButtons);

            // Quick shift row
            LinearLayout quickRow = new LinearLayout(getContext());
            quickRow.setOrientation(LinearLayout.HORIZONTAL);
            LinearLayout.LayoutParams qrLp = new LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
            qrLp.topMargin = dp(8);
            quickRow.setLayoutParams(qrLp);

            String[] quickLabels = {"Now", "-1h", "-6h", "Yesterday"};
            long[] quickOffsetsMs = {0L, -3_600_000L, -21_600_000L, -86_400_000L};
            for (int i = 0; i < quickLabels.length; i++) {
                final long offset = quickOffsetsMs[i];
                TextView chip = buildChip(quickLabels[i], false);
                LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(
                        0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f);
                if (i < quickLabels.length - 1) {
                    lp.rightMargin = dp(6);
                }
                chip.setLayoutParams(lp);
                chip.setOnClickListener(v -> {
                    selectedMillis.set(System.currentTimeMillis() + offset);
                    setSwitchCheckedProgrammatically(enabledSwitch, true);
                    refreshDisplay();
                });
                quickRow.addView(chip);
            }
            pickerCard.addView(quickRow);

            manualInput = buildDarkInput(
                    "yyyy-MM-dd HH:mm",
                    formatSpoofTime(selectedMillis.get()),
                    InputType.TYPE_CLASS_TEXT
            );
            LinearLayout.LayoutParams manLp = new LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
            manLp.topMargin = dp(10);
            manualInput.setLayoutParams(manLp);
            pickerCard.addView(manualInput);

            content.addView(pickerCard);

            content.addView(buildActionRow(
                    "Reset to Real",
                    this::resetTime,
                    "Save Time",
                    this::saveTime
            ));
            refreshDisplay();
        }

        private void openDatePicker() {
            if (hostActivity == null || hostActivity.isFinishing() || hostActivity.isDestroyed()) {
                return;
            }
            Calendar cal = Calendar.getInstance();
            cal.setTimeInMillis(selectedMillis.get());
            try {
                dismissActivePicker();
                DatePickerDialog picker = new DatePickerDialog(
                        hostActivity,
                        android.R.style.Theme_Material_Dialog_Alert,
                        (view, year, month, dayOfMonth) -> {
                            Calendar updated = Calendar.getInstance();
                            updated.setTimeInMillis(selectedMillis.get());
                            updated.set(Calendar.YEAR, year);
                            updated.set(Calendar.MONTH, month);
                            updated.set(Calendar.DAY_OF_MONTH, dayOfMonth);
                            selectedMillis.set(updated.getTimeInMillis());
                            setSwitchCheckedProgrammatically(enabledSwitch, true);
                            refreshDisplay();
                        },
                        cal.get(Calendar.YEAR),
                        cal.get(Calendar.MONTH),
                        cal.get(Calendar.DAY_OF_MONTH)
                );
                activePickerDialog = picker;
                picker.setOnDismissListener(ignored -> {
                    if (activePickerDialog == picker) {
                        activePickerDialog = null;
                    }
                });
                picker.show();
                LocketUiKit.trackDialogForLifecycle(hostActivity, picker);
            } catch (RuntimeException ex) {
                LocketLogger.w(LOG_TAG, "Failed to open DatePickerDialog: " + ex.getMessage());
            }
        }

        private void openTimePicker() {
            if (hostActivity == null || hostActivity.isFinishing() || hostActivity.isDestroyed()) {
                return;
            }
            Calendar cal = Calendar.getInstance();
            cal.setTimeInMillis(selectedMillis.get());
            try {
                dismissActivePicker();
                TimePickerDialog picker = new TimePickerDialog(
                        hostActivity,
                        android.R.style.Theme_Material_Dialog_Alert,
                        (view, hourOfDay, minute) -> {
                            Calendar updated = Calendar.getInstance();
                            updated.setTimeInMillis(selectedMillis.get());
                            updated.set(Calendar.HOUR_OF_DAY, hourOfDay);
                            updated.set(Calendar.MINUTE, minute);
                            updated.set(Calendar.SECOND, 0);
                            selectedMillis.set(updated.getTimeInMillis());
                            setSwitchCheckedProgrammatically(enabledSwitch, true);
                            refreshDisplay();
                        },
                        cal.get(Calendar.HOUR_OF_DAY),
                        cal.get(Calendar.MINUTE),
                        true
                );
                activePickerDialog = picker;
                picker.setOnDismissListener(ignored -> {
                    if (activePickerDialog == picker) {
                        activePickerDialog = null;
                    }
                });
                picker.show();
                LocketUiKit.trackDialogForLifecycle(hostActivity, picker);
            } catch (RuntimeException ex) {
                LocketLogger.w(LOG_TAG, "Failed to open TimePickerDialog: " + ex.getMessage());
            }
        }

        private void refreshDisplay() {
            String formatted = formatSpoofTime(selectedMillis.get());
            if (previewValue != null) {
                previewValue.setText(formatted);
            }
            if (manualInput != null && !formatted.equals(manualInput.getText().toString())) {
                manualInput.setText(formatted);
            }
            if (statusSubtitle != null) {
                boolean on = enabledSwitch != null && enabledSwitch.isChecked();
                statusSubtitle.setText(on
                        ? "Active \u00B7 " + formatted
                        : "Off \u00B7 Real device clock");
            }
        }

        private void resetTime() {
            LocketSettings.TIME_SPOOF_MILLIS.set(hostActivity, 0L);
            LocketSettings.TIME_SPOOF_ENABLED.set(hostActivity, false);
            LocketPreferences.flush(hostActivity);
            notifyChanged(onChanged);
            Toast.makeText(hostActivity, "Clock reset to real time", Toast.LENGTH_SHORT).show();
            dismiss();
        }

        private void saveTime() {
            long millis = selectedMillis.get();
            if (manualInput != null) {
                String raw = manualInput.getText().toString().trim();
                if (raw.isEmpty()) {
                    resetTime();
                    return;
                }
                long parsed = parseSpoofTime(raw);
                if (parsed <= 0L) {
                    Toast.makeText(
                            hostActivity,
                            "Use format yyyy-MM-dd HH:mm (e.g. 2026-12-25 09:30)",
                            Toast.LENGTH_SHORT
                    ).show();
                    return;
                }
                millis = parsed;
                selectedMillis.set(millis);
            }
            LocketSettings.TIME_SPOOF_MILLIS.set(hostActivity, millis);
            LocketSettings.TIME_SPOOF_ENABLED.set(hostActivity, enabledSwitch.isChecked());
            LocketPreferences.flush(hostActivity);
            notifyChanged(onChanged);
            Toast.makeText(
                    hostActivity,
                    "Spoofed time saved (" + formatSpoofTime(millis) + ")",
                    Toast.LENGTH_SHORT
            ).show();
            dismiss();
        }
    }
}
