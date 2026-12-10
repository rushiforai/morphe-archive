/*
 * KazeXor Patches — Copyright (C) 2026 k4z3x0r (https://github.com/k4z3x0r/kazexor-patches)
 * SPDX-License-Identifier: GPL-3.0-or-later
 *
 * Subject to GPL-3.0 Section 7(b) & 7(c) additional terms in NOTICE:
 * Any redistribution, fork, or derivative work MUST preserve this notice
 * and visibly credit https://github.com/k4z3x0r/kazexor-patches.
 */
// extensions/locket/src/main/java/app/zaxor/extension/locket/LocketOverlaySpooferDialog.java
// Java / Android API 26+ / Interactive Weather & Location Overlay Spoofer studio bottom sheet

package app.zaxor.extension.locket;

import android.app.Activity;
import android.app.Dialog;
import android.graphics.Color;
import android.graphics.drawable.ColorDrawable;
import android.graphics.drawable.GradientDrawable;
import android.os.Build;
import android.text.InputType;
import android.util.TypedValue;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.view.Window;
import android.view.WindowInsets;
import android.view.WindowInsetsController;
import android.view.WindowManager;
import android.widget.EditText;
import android.widget.FrameLayout;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;
import android.widget.Toast;

import java.lang.ref.WeakReference;

/**
 * Interactive configurator for {@link LocketPatchFeature#WEATHER_LOCATION_SPOOFER}.
 *
 * <p>Lets users customize a synthetic city name + subtitle (with 1-tap world city presets)
 * prepended to Locket's Location overlay search AND custom temperature / condition / day-night
 * values injected into Locket's Weather overlay live.
 */
final class LocketOverlaySpooferDialog extends Dialog {

    static final String PREF_SPOOF_LOC_NAME = "lp_spoof_location_name";
    static final String PREF_SPOOF_LOC_SUBTITLE = "lp_spoof_location_subtitle";

    private static final String[][] CITY_PRESETS = {
            {"Tokyo", "Shibuya, Japan"},
            {"Paris", "Île-de-France, France"},
            {"Seoul", "Gangnam, South Korea"},
            {"New York", "Manhattan, USA"},
            {"London", "Westminster, UK"},
            {"Đà Lạt", "Lâm Đồng, Việt Nam"},
            {"Sài Gòn", "TP. Hồ Chí Minh, Việt Nam"},
            {"Hà Nội", "Hoàn Kiếm, Việt Nam"},
    };

    private static WeakReference<LocketOverlaySpooferDialog> activeDialogRef;

    private final Activity hostActivity;
    private final LocketTheme theme;
    private final LocketSheetComponents ui;
    private final Runnable onChanged;
    private View locationToggleRow;
    private View weatherToggleRow;
    private EditText locNameInput;
    private EditText locSubtitleInput;

    static void show(Activity activity, LocketTheme theme, Runnable onChanged) {
        if (activity == null || activity.isFinishing() || activity.isDestroyed()) {
            return;
        }
        LocketOverlaySpooferDialog existing = activeDialogRef != null ? activeDialogRef.get() : null;
        if (existing != null
                && existing.isShowing()
                && existing.hostActivity == activity
                && !existing.hostActivity.isFinishing()
                && !existing.hostActivity.isDestroyed()) {
            return;
        }
        if (existing != null) {
            existing.dismiss();
        }
        new LocketOverlaySpooferDialog(activity, theme, onChanged).show();
    }

    LocketOverlaySpooferDialog(Activity activity, LocketTheme theme, Runnable onChanged) {
        super(activity, android.R.style.Theme_Translucent_NoTitleBar);
        this.hostActivity = activity;
        this.theme = theme;
        this.ui = new LocketSheetComponents(theme);
        this.onChanged = onChanged;
        requestWindowFeature(Window.FEATURE_NO_TITLE);
        setCanceledOnTouchOutside(true);
        buildUi();
    }

    @Override
    public void show() {
        if (hostActivity == null || hostActivity.isFinishing() || hostActivity.isDestroyed()) {
            return;
        }
        try {
            super.show();
            activeDialogRef = new WeakReference<>(this);
        } catch (RuntimeException ex) {
            if (activeDialogRef != null && activeDialogRef.get() == this) {
                activeDialogRef = null;
            }
            LocketPatchesEntry.unregisterDialog(this);
            LocketPatchesLogger.warn("Spoofer", "Unable to show spoofer dialog: " + ex.getMessage());
        }
    }

    @Override
    protected void onStart() {
        super.onStart();
        LocketSheetComponents.configureEdgeToEdgeWindow(this, true);
    }

    @Override
    protected void onStop() {
        if (activeDialogRef != null && activeDialogRef.get() == this) {
            activeDialogRef = null;
        }
        LocketPatchesEntry.unregisterDialog(this);
        super.onStop();
    }

    @Override
    public void dismiss() {
        if (activeDialogRef != null && activeDialogRef.get() == this) {
            activeDialogRef = null;
        }
        LocketPatchesEntry.unregisterDialog(this);
        try {
            if (isShowing()) {
                super.dismiss();
            }
        } catch (RuntimeException ignored) {
        }
    }

    private void buildUi() {
        FrameLayout backdrop = new FrameLayout(hostActivity);
        backdrop.setBackgroundColor(LocketTheme.COLOR_BACKDROP);
        backdrop.setLayoutParams(new ViewGroup.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT));
        backdrop.setOnClickListener(v -> dismiss());

        LinearLayout sheet = new LinearLayout(hostActivity);
        sheet.setOrientation(LinearLayout.VERTICAL);
        sheet.setClickable(true);
        sheet.setBackground(theme.buildSheetBackground());
        FrameLayout.LayoutParams sheetLp = new FrameLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        sheetLp.gravity = Gravity.BOTTOM;
        sheetLp.topMargin = theme.dp(88);
        sheet.setLayoutParams(sheetLp);

        backdrop.setOnApplyWindowInsetsListener((v, insets) -> {
            int bottomInset = Build.VERSION.SDK_INT >= Build.VERSION_CODES.R
                    ? insets.getInsets(WindowInsets.Type.systemBars() | WindowInsets.Type.ime()).bottom
                    : legacyBottomInset(insets);
            sheet.setPadding(0, 0, 0, bottomInset);
            return insets;
        });

        sheet.addView(ui.buildGrabber());

        LinearLayout header = new LinearLayout(hostActivity);
        header.setOrientation(LinearLayout.HORIZONTAL);
        header.setGravity(Gravity.CENTER_VERTICAL);
        header.setPadding(theme.dp(20), theme.dp(8), theme.dp(16), theme.dp(8));

        TextView title = new TextView(hostActivity);
        title.setText(LocketI18n.tr("Giả lập Địa điểm tùy chỉnh", "Custom Location Spoofer"));
        title.setTextColor(LocketTheme.COLOR_WHITE);
        title.setTextSize(TypedValue.COMPLEX_UNIT_SP, 19);
        title.setTypeface(theme.fontBold);
        title.setLayoutParams(new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));
        header.addView(title);

        View closeBtn = ui.buildIconBadge(
                "ic_close_v2", LocketTheme.COLOR_WHITE, LocketTheme.COLOR_WHITE_08, theme.dp(32), theme.dp(15));
        closeBtn.setOnClickListener(v -> dismiss());
        header.addView(closeBtn);
        sheet.addView(header);

        ScrollView scroll = new ScrollView(hostActivity);
        scroll.setVerticalScrollBarEnabled(false);

        LinearLayout content = new LinearLayout(hostActivity);
        content.setOrientation(LinearLayout.VERTICAL);
        content.setPadding(theme.dp(16), theme.dp(4), theme.dp(16), theme.dp(28));

        // Live ON/OFF status toggles card (Master Spoofer, Spoof Location, Spoof Weather).
        LinearLayout statusCard = ui.buildCard();
        final LocketToggleView masterToggle = new LocketToggleView(
                hostActivity,
                LocketPatchesSettings.isEnabled(LocketPatchFeature.WEATHER_LOCATION_SPOOFER),
                false
        );
        final LocketToggleView locToggle = new LocketToggleView(
                hostActivity,
                LocketPatchesSettings.getOptionBoolean(LocketPatchOption.SPOOF_LOCATION_ENABLED),
                false
        );
        final LocketToggleView weatherToggle = new LocketToggleView(
                hostActivity,
                LocketPatchesSettings.getOptionBoolean(LocketPatchOption.SPOOF_WEATHER_ENABLED),
                false
        );
        boolean masterInit = LocketPatchesSettings.isEnabled(LocketPatchFeature.WEATHER_LOCATION_SPOOFER);
        masterToggle.setOnToggleListener(checked -> {
            LocketPatchesSettings.setEnabled(hostActivity, LocketPatchFeature.WEATHER_LOCATION_SPOOFER, checked);
            LocketOverlayFallback.clearWeatherCache();
            updateSubToggleStates(checked);
            if (onChanged != null) onChanged.run();
        });
        locToggle.setOnToggleListener(checked -> {
            if (checked && !LocketPatchesSettings.isEnabled(LocketPatchFeature.WEATHER_LOCATION_SPOOFER)) {
                LocketPatchesSettings.setEnabled(hostActivity, LocketPatchFeature.WEATHER_LOCATION_SPOOFER, true);
                masterToggle.setChecked(true, true);
                updateSubToggleStates(true);
            }
            LocketPatchesSettings.setOptionBoolean(hostActivity, LocketPatchOption.SPOOF_LOCATION_ENABLED, checked);
            LocketOverlayFallback.clearWeatherCache();
            if (onChanged != null) onChanged.run();
        });
        weatherToggle.setOnToggleListener(checked -> {
            if (checked && !LocketPatchesSettings.isEnabled(LocketPatchFeature.WEATHER_LOCATION_SPOOFER)) {
                LocketPatchesSettings.setEnabled(hostActivity, LocketPatchFeature.WEATHER_LOCATION_SPOOFER, true);
                masterToggle.setChecked(true, true);
                updateSubToggleStates(true);
            }
            LocketPatchesSettings.setOptionBoolean(hostActivity, LocketPatchOption.SPOOF_WEATHER_ENABLED, checked);
            LocketOverlayFallback.clearWeatherCache();
            if (onChanged != null) onChanged.run();
        });
        addSpooferToggleRow(
                statusCard,
                LocketI18n.tr("Bật Giả lập Thời tiết & Vị trí", "Master Weather & Location Spoofer"),
                LocketI18n.tr("Công tắc tổng điều khiển giả lập thời tiết và địa điểm ngay lập tức", "Master live switch controlling custom weather and location injection"),
                masterToggle,
                true
        );
        locationToggleRow = addSpooferToggleRow(
                statusCard,
                LocketI18n.tr("Giả lập Vị trí (Địa điểm)", "Spoof Location Pill"),
                LocketI18n.tr("Ghi đè thẻ Vị trí thành địa điểm tùy chỉnh bên dưới", "Overrides Location overlay pill with your custom place below"),
                locToggle,
                true
        );
        weatherToggleRow = addSpooferToggleRow(
                statusCard,
                LocketI18n.tr("Giả lập Thời tiết", "Spoof Weather Pill"),
                buildWeatherSummarySubtitle(),
                weatherToggle,
                false
        );
        updateSubToggleStates(masterInit);
        ui.addSection(content, LocketI18n.tr("TRẠNG THÁI GIẢ LẬP TRỰC TIẾP", "LIVE SPOOFER STATUS"), statusCard);

        LinearLayout locCard = ui.buildCard();
        locCard.setPadding(theme.dp(16), theme.dp(14), theme.dp(16), theme.dp(14));

        TextView locHint = new TextView(hostActivity);
        locHint.setText(LocketI18n.tr(
                "Khi bật giả lập Vị trí, địa điểm tùy chỉnh sẽ hiện ngay trên thẻ Vị trí và đứng đầu kết quả tìm kiếm.",
                "When Location Spoof is ON, your custom place appears directly on the Location overlay pill and at the top of Location search."
        ));
        locHint.setTextColor(LocketTheme.COLOR_WHITE_60);
        locHint.setTextSize(TypedValue.COMPLEX_UNIT_SP, 12.5f);
        locHint.setTypeface(theme.fontMedium);
        locCard.addView(locHint);

        locNameInput = buildStyledInput(
                LocketI18n.tr("Tên địa điểm (vd: Tokyo, Đà Lạt, Nhà Crush...)", "Place name (e.g. Tokyo, Paris, Home...)"),
                LocketPatchesSettings.getExtraString(PREF_SPOOF_LOC_NAME, "Tokyo")
        );
        LinearLayout.LayoutParams in1Lp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        in1Lp.topMargin = theme.dp(10);
        locCard.addView(locNameInput, in1Lp);

        locSubtitleInput = buildStyledInput(
                LocketI18n.tr("Mô tả phụ (vd: Shibuya, Japan — có thể bỏ trống)", "Subtitle (e.g. Shibuya, Japan — optional)"),
                LocketPatchesSettings.getExtraString(PREF_SPOOF_LOC_SUBTITLE, "Shibuya, Japan")
        );
        LinearLayout.LayoutParams in2Lp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        in2Lp.topMargin = theme.dp(8);
        locCard.addView(locSubtitleInput, in2Lp);

        // Quick city presets (2 columns)
        TextView presetHdr = new TextView(hostActivity);
        presetHdr.setText(LocketI18n.tr("Chọn nhanh thành phố nổi tiếng", "Quick World City Presets"));
        presetHdr.setTextColor(LocketTheme.COLOR_GOLD);
        presetHdr.setTextSize(TypedValue.COMPLEX_UNIT_SP, 12.5f);
        presetHdr.setTypeface(theme.fontSemibold);
        LinearLayout.LayoutParams phLp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        phLp.topMargin = theme.dp(12);
        phLp.bottomMargin = theme.dp(6);
        locCard.addView(presetHdr, phLp);

        for (int i = 0; i < CITY_PRESETS.length; i += 2) {
            LinearLayout row = new LinearLayout(hostActivity);
            row.setOrientation(LinearLayout.HORIZONTAL);
            for (int c = 0; c < 2 && (i + c) < CITY_PRESETS.length; c++) {
                final String[] city = CITY_PRESETS[i + c];
                TextView chip = new TextView(hostActivity);
                chip.setText(city[0]);
                chip.setTextColor(LocketTheme.COLOR_WHITE);
                chip.setTextSize(TypedValue.COMPLEX_UNIT_SP, 12.5f);
                chip.setTypeface(theme.fontSemibold);
                chip.setGravity(Gravity.CENTER);
                chip.setPadding(theme.dp(10), theme.dp(8), theme.dp(10), theme.dp(8));
                chip.setBackground(theme.buildValueChipBackground());
                chip.setOnClickListener(v -> {
                    locNameInput.setText(city[0]);
                    locSubtitleInput.setText(city[1]);
                });
                LinearLayout.LayoutParams cp = new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f);
                if (c == 0) cp.rightMargin = theme.dp(6);
                cp.bottomMargin = theme.dp(6);
                row.addView(chip, cp);
            }
            locCard.addView(row);
        }

        // Save CTA button
        TextView saveBtn = new TextView(hostActivity);
        saveBtn.setText(LocketI18n.tr("Lưu địa điểm & Bật giả lập ngay", "Save Location & Enable Live"));
        saveBtn.setTextColor(0xFF121212);
        saveBtn.setTextSize(TypedValue.COMPLEX_UNIT_SP, 14.5f);
        saveBtn.setTypeface(theme.fontBold);
        saveBtn.setGravity(Gravity.CENTER);
        saveBtn.setPadding(theme.dp(16), theme.dp(12), theme.dp(16), theme.dp(12));
        GradientDrawable btnBg = new GradientDrawable();
        btnBg.setColor(LocketTheme.COLOR_GOLD);
        btnBg.setCornerRadius(theme.dp(14));
        saveBtn.setBackground(btnBg);
        saveBtn.setOnClickListener(v -> {
            String name = locNameInput.getText().toString().trim();
            String sub = locSubtitleInput.getText().toString().trim();
            if (name.isEmpty()) {
                Toast.makeText(
                        hostActivity,
                        LocketI18n.tr("Vui lòng nhập tên địa điểm", "Please enter a location name"),
                        Toast.LENGTH_SHORT
                ).show();
                return;
            }
            LocketPatchesSettings.setExtraString(hostActivity, PREF_SPOOF_LOC_NAME, name);
            LocketPatchesSettings.setExtraString(hostActivity, PREF_SPOOF_LOC_SUBTITLE, sub);
            LocketPatchesSettings.setEnabled(hostActivity, LocketPatchFeature.WEATHER_LOCATION_SPOOFER, true);
            LocketPatchesSettings.setOptionBoolean(hostActivity, LocketPatchOption.SPOOF_LOCATION_ENABLED, true);
            masterToggle.setChecked(true, false);
            locToggle.setChecked(true, false);
            updateSubToggleStates(true);
            LocketOverlayFallback.clearWeatherCache();
            Toast.makeText(
                    hostActivity,
                    LocketI18n.tr("Đã lưu vị trí giả lập: " + name, "Saved spoofed location: " + name),
                    Toast.LENGTH_SHORT
            ).show();
            if (onChanged != null) {
                onChanged.run();
            }
            dismiss();
        });
        LinearLayout.LayoutParams saveLp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        saveLp.topMargin = theme.dp(10);
        locCard.addView(saveBtn, saveLp);

        ui.addSection(content, LocketI18n.tr("ĐỊA ĐIỂM TÙY CHỈNH", "CUSTOM LOCATION"), locCard);

        scroll.addView(content);
        sheet.addView(scroll);
        backdrop.addView(sheet);
        setContentView(backdrop);
    }

    private void updateSubToggleStates(boolean masterEnabled) {
        float alpha = masterEnabled ? 1.0f : 0.45f;
        if (locationToggleRow != null) {
            locationToggleRow.setAlpha(alpha);
        }
        if (weatherToggleRow != null) {
            weatherToggleRow.setAlpha(alpha);
        }
    }

    static String buildWeatherSummarySubtitle() {
        String temp = LocketPatchesSettings.formatOptionValue(LocketPatchOption.SPOOF_WEATHER_TEMP_C);
        String cond = LocketPatchesSettings.formatOptionValue(LocketPatchOption.SPOOF_WEATHER_CONDITION);
        boolean daylight = LocketPatchesSettings.getOptionBoolean(LocketPatchOption.SPOOF_WEATHER_DAYLIGHT);
        return temp + " \u00B7 " + cond + " \u00B7 "
                + LocketI18n.tr(daylight ? "Ban ngày" : "Ban đêm", daylight ? "Day" : "Night")
                + LocketI18n.tr(" (tùy chỉnh chi tiết trong Cài đặt)", " (customize details in Settings)");
    }

    private View addSpooferToggleRow(
            LinearLayout card,
            String titleStr,
            String subtitleStr,
            LocketToggleView toggle,
            boolean addDivider
    ) {
        LinearLayout row = new LinearLayout(hostActivity);
        row.setOrientation(LinearLayout.HORIZONTAL);
        row.setGravity(Gravity.CENTER_VERTICAL);
        row.setPadding(theme.dp(16), theme.dp(12), theme.dp(16), theme.dp(12));

        LinearLayout textCol = new LinearLayout(hostActivity);
        textCol.setOrientation(LinearLayout.VERTICAL);
        TextView tvTitle = new TextView(hostActivity);
        tvTitle.setText(titleStr);
        tvTitle.setTextColor(LocketTheme.COLOR_WHITE);
        tvTitle.setTextSize(TypedValue.COMPLEX_UNIT_SP, 14f);
        tvTitle.setTypeface(theme.fontSemibold);
        textCol.addView(tvTitle);

        TextView tvSub = new TextView(hostActivity);
        tvSub.setText(subtitleStr);
        tvSub.setTextColor(LocketTheme.COLOR_WHITE_50);
        tvSub.setTextSize(TypedValue.COMPLEX_UNIT_SP, 11.5f);
        tvSub.setTypeface(theme.fontMedium);
        LinearLayout.LayoutParams slp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        slp.topMargin = theme.dp(2);
        textCol.addView(tvSub, slp);

        LinearLayout.LayoutParams tlp = new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f);
        tlp.rightMargin = theme.dp(10);
        row.addView(textCol, tlp);
        row.addView(toggle);
        row.setOnClickListener(v -> toggle.toggle());
        card.addView(row);

        if (addDivider) {
            View div = new View(hostActivity);
            div.setBackgroundColor(LocketTheme.COLOR_WHITE_08);
            LinearLayout.LayoutParams dlp = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, 1);
            dlp.leftMargin = theme.dp(16);
            card.addView(div, dlp);
        }
        return row;
    }

    private EditText buildStyledInput(String hintText, String initialValue) {
        EditText et = new EditText(hostActivity);
        et.setHint(hintText);
        et.setHintTextColor(LocketTheme.COLOR_WHITE_50);
        et.setText(initialValue);
        et.setTextColor(LocketTheme.COLOR_WHITE);
        et.setTextSize(TypedValue.COMPLEX_UNIT_SP, 14f);
        et.setTypeface(theme.fontMedium);
        et.setSingleLine(true);
        et.setInputType(InputType.TYPE_CLASS_TEXT | InputType.TYPE_TEXT_FLAG_CAP_WORDS);
        et.setPadding(theme.dp(12), theme.dp(10), theme.dp(12), theme.dp(10));
        et.setBackground(theme.buildSubCardBackground());
        return et;
    }

    @SuppressWarnings("deprecation")
    private static int legacyBottomInset(WindowInsets insets) {
        return insets.getSystemWindowInsetBottom();
    }
}
