/*
 * KazeXor Patches — Copyright (C) 2026 k4z3x0r (https://github.com/k4z3x0r/kazexor-patches)
 * SPDX-License-Identifier: GPL-3.0-or-later
 *
 * Subject to GPL-3.0 Section 7(b) & 7(c) additional terms in NOTICE:
 * Any redistribution, fork, or derivative work MUST preserve this notice
 * and visibly credit https://github.com/k4z3x0r/kazexor-patches.
 */
// extensions/locket/src/main/java/app/zaxor/extension/locket/LocketCameraHardwareDialog.java
// Java / Android API 26+ / Interactive VisionCamera 5 Hardware Pro & Quick Zoom Studio

package app.zaxor.extension.locket;

import android.app.Activity;
import android.app.Dialog;
import android.content.res.ColorStateList;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.ColorDrawable;
import android.graphics.drawable.GradientDrawable;
import android.os.Build;
import android.util.TypedValue;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.view.Window;
import android.view.WindowInsetsController;
import android.view.WindowManager;
import android.widget.FrameLayout;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.SeekBar;
import android.widget.TextView;
import android.widget.Toast;

import java.util.Locale;

/**
 * Interactive hardware camera studio inside Locket Patches Settings providing live DSLR sensor
 * telemetry readout, 1-tap Smooth Zoom picker buttons, Night Low-Light Boost / Smooth AF /
 * Distortion Correction toggles, LED Torch Strength dimmer (10–100%), and live AE/AF Lock.
 */
final class LocketCameraHardwareDialog extends Dialog {

    private final Activity hostActivity;
    private final LocketTheme theme;
    private final Runnable onChanged;

    private TextView telemetryLabel;
    private TextView capabilitiesLabel;
    private TextView aeAfLockBtn;
    private TextView torchTestBtn;
    private TextView torchPctLabel;
    private TextView[] zoomPills;
    private double[] zoomStops;
    private int currentTorchPct;
    private int currentAccent;

    LocketCameraHardwareDialog(Activity activity, LocketTheme theme, Runnable onChanged) {
        super(activity, android.R.style.Theme_Translucent_NoTitleBar);
        this.hostActivity = activity;
        this.theme = theme;
        this.onChanged = onChanged;
        this.currentTorchPct = Math.max(10, Math.min(100,
                LocketPatchesSettings.getOptionInt(LocketPatchOption.OPTICAL_TORCH_STRENGTH_PCT)));
        buildUi();
        refreshTelemetry();
    }

    @Override
    protected void onStart() {
        super.onStart();
        LocketSheetComponents.configureEdgeToEdgeWindow(this, false);
    }

    @Override
    protected void onStop() {
        LocketPatchesEntry.unregisterDialog(this);
        super.onStop();
        if (LocketCameraHardwarePro.isTorchTestActive()) {
            LocketCameraHardwarePro.setTorchStrengthLive(currentTorchPct, false);
        }
    }

    private void buildUi() {
        int accent = LocketAccentColorEngine.getActiveAccentArgb();
        currentAccent = accent;

        FrameLayout backdrop = new FrameLayout(hostActivity);
        backdrop.setBackgroundColor(LocketTheme.COLOR_BACKDROP);
        backdrop.setOnClickListener(v -> dismiss());

        LinearLayout sheet = new LinearLayout(hostActivity);
        sheet.setOrientation(LinearLayout.VERTICAL);
        GradientDrawable sheetBg = new GradientDrawable();
        sheetBg.setColor(LocketTheme.COLOR_SHEET_BG);
        float r = theme.dp(24);
        sheetBg.setCornerRadii(new float[]{r, r, r, r, 0, 0, 0, 0});
        sheet.setBackground(sheetBg);
        sheet.setOnClickListener(v -> {});
        backdrop.addView(sheet, new FrameLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT, Gravity.BOTTOM));
        LocketSheetComponents.applyBottomInsets(backdrop, sheet, 0, 0, 0, theme.dp(8), false);

        View handle = new View(hostActivity);
        GradientDrawable hBg = new GradientDrawable();
        hBg.setColor(0x4DFFFFFF);
        hBg.setCornerRadius(theme.dp(3));
        handle.setBackground(hBg);
        LinearLayout.LayoutParams hlp = new LinearLayout.LayoutParams(theme.dp(40), theme.dp(4));
        hlp.gravity = Gravity.CENTER_HORIZONTAL;
        hlp.topMargin = theme.dp(10);
        hlp.bottomMargin = theme.dp(8);
        sheet.addView(handle, hlp);

        // Header
        LinearLayout header = new LinearLayout(hostActivity);
        header.setOrientation(LinearLayout.HORIZONTAL);
        header.setGravity(Gravity.CENTER_VERTICAL);
        header.setPadding(theme.dp(20), theme.dp(4), theme.dp(16), theme.dp(8));

        TextView title = new TextView(hostActivity);
        title.setText(LocketI18n.tr("📷 Studio Phần Cứng Pro & Zoom Nhanh", "📷 Camera Hardware Pro & Zoom Studio"));
        title.setTextColor(LocketTheme.COLOR_WHITE);
        title.setTextSize(TypedValue.COMPLEX_UNIT_SP, 16);
        title.setTypeface(Typeface.DEFAULT_BOLD);
        header.addView(title, new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));

        TextView close = new TextView(hostActivity);
        close.setText("✕");
        close.setTextColor(LocketTheme.COLOR_WHITE_60);
        close.setTextSize(TypedValue.COMPLEX_UNIT_SP, 18);
        close.setPadding(theme.dp(10), theme.dp(4), theme.dp(6), theme.dp(4));
        close.setOnClickListener(v -> dismiss());
        header.addView(close);
        sheet.addView(header);

        ScrollView scroll = new ScrollView(hostActivity);
        scroll.setVerticalScrollBarEnabled(false);
        LinearLayout body = new LinearLayout(hostActivity);
        body.setOrientation(LinearLayout.VERTICAL);
        body.setPadding(theme.dp(18), theme.dp(4), theme.dp(18), theme.dp(24));

        // 1. Live Sensor Telemetry Card
        LinearLayout teleCard = buildCard();
        telemetryLabel = new TextView(hostActivity);
        telemetryLabel.setTypeface(Typeface.MONOSPACE, Typeface.BOLD);
        telemetryLabel.setTextColor(accent);
        telemetryLabel.setTextSize(TypedValue.COMPLEX_UNIT_SP, 13);
        teleCard.addView(telemetryLabel);

        capabilitiesLabel = new TextView(hostActivity);
        capabilitiesLabel.setTextColor(LocketTheme.COLOR_WHITE_60);
        capabilitiesLabel.setTextSize(TypedValue.COMPLEX_UNIT_SP, 11.5f);
        LinearLayout.LayoutParams capLp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        capLp.topMargin = theme.dp(4);
        teleCard.addView(capabilitiesLabel, capLp);
        body.addView(teleCard);

        // 2. Quick Zoom Picker Live Row
        body.addView(buildSectionLabel(LocketI18n.tr("CHỌN NHANH TIÊU CỰ ZOOM (SMOOTH ZOOM)", "QUICK ZOOM PICKER (SMOOTH ANIMATION)")));
        LinearLayout zoomRow = new LinearLayout(hostActivity);
        zoomRow.setOrientation(LinearLayout.HORIZONTAL);
        zoomRow.setGravity(Gravity.CENTER);
        double[] stops = LocketCameraHardwarePro.parseQuickZoomStops(
                LocketPatchesSettings.getOptionString(LocketPatchOption.ZOOM_PICKER_STOPS));
        zoomStops = stops;
        zoomPills = new TextView[stops.length];
        for (int i = 0; i < stops.length; i++) {
            final double stop = stops[i];
            TextView pill = buildPillButton(LocketCameraHardwarePro.formatZoomFactor(stop), false, accent);
            zoomPills[i] = pill;
            LinearLayout.LayoutParams plp = new LinearLayout.LayoutParams(0, theme.dp(38), 1f);
            plp.leftMargin = theme.dp(3);
            plp.rightMargin = theme.dp(3);
            pill.setOnClickListener(v -> {
                boolean smooth = LocketPatchesSettings.getOptionBoolean(LocketPatchOption.ZOOM_PICKER_SMOOTH_ANIM);
                double applied = LocketCameraHardwarePro.setZoomLiveClamped(stop, smooth);
                refreshTelemetry();
                refreshZoomPills();
                LocketGridDrawable.refreshAll();
                if (Double.isNaN(applied)) {
                    Toast.makeText(hostActivity,
                            LocketI18n.tr("Hãy mở màn hình Camera trước khi chỉnh zoom", "Open Camera screen before adjusting zoom"),
                            Toast.LENGTH_SHORT).show();
                } else {
                    Toast.makeText(hostActivity,
                            LocketI18n.tr("Tiêu cự → ", "Zoom -> ") + LocketCameraHardwarePro.formatZoomFactor(applied),
                            Toast.LENGTH_SHORT).show();
                }
            });
            zoomRow.addView(pill, plp);
        }
        body.addView(zoomRow);
        refreshZoomPills();

        // 3. Optical Toggles (Night Low-Light Boost, Smooth AF, Distortion Correction)
        body.addView(buildSectionLabel(LocketI18n.tr("TỐI ƯU QUANG HỌC VISIONCAMERA 5", "VISIONCAMERA 5 OPTICAL CONTROLS")));
        LinearLayout optCard = buildCard();
        addOpticalToggle(optCard, LocketPatchOption.OPTICAL_LOW_LIGHT_BOOST,
                LocketI18n.tr("🌙 Tăng sáng ban đêm (Low-Light Boost)", "🌙 Night Low-Light Boost"));
        addOpticalToggle(optCard, LocketPatchOption.OPTICAL_SMOOTH_AUTOFOCUS,
                LocketI18n.tr("🎯 Lấy nét mượt điện ảnh (Smooth AF)", "🎯 Smooth Cinematic Auto-Focus"));
        addOpticalToggle(optCard, LocketPatchOption.OPTICAL_DISTORTION_CORRECTION,
                LocketI18n.tr("📐 Khử méo góc rộng (Lens Correction)", "📐 Optical Lens Distortion Correction"));
        body.addView(optCard);

        // 4. LED Torch Dimmer + AE/AF Lock Row
        body.addView(buildSectionLabel(LocketI18n.tr("ĐÈN PIN LED DIMMER & KHÓA AE/AF", "LED TORCH DIMMER & AE/AF LOCK")));
        LinearLayout hwCard = buildCard();

        torchPctLabel = new TextView(hostActivity);
        torchPctLabel.setTextColor(LocketTheme.COLOR_WHITE);
        torchPctLabel.setTextSize(TypedValue.COMPLEX_UNIT_SP, 13);
        torchPctLabel.setTypeface(Typeface.DEFAULT_BOLD);
        torchPctLabel.setText(LocketI18n.tr("Độ sáng đèn LED: ", "LED Torch Strength: ") + currentTorchPct + "%");
        hwCard.addView(torchPctLabel);

        SeekBar sb = new SeekBar(hostActivity);
        sb.setMax(90);
        sb.setProgress(currentTorchPct - 10);
        sb.setProgressTintList(ColorStateList.valueOf(accent));
        sb.setThumbTintList(ColorStateList.valueOf(accent));
        sb.setProgressBackgroundTintList(ColorStateList.valueOf(LocketTheme.COLOR_WHITE_20));
        LinearLayout.LayoutParams sblp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        sblp.topMargin = theme.dp(6);
        sblp.bottomMargin = theme.dp(10);
        sb.setOnSeekBarChangeListener(new SeekBar.OnSeekBarChangeListener() {
            @Override
            public void onProgressChanged(SeekBar seekBar, int progress, boolean fromUser) {
                currentTorchPct = 10 + progress;
                torchPctLabel.setText(LocketI18n.tr("Độ sáng đèn LED: ", "LED Torch Strength: ") + currentTorchPct + "%");
                if (fromUser && LocketCameraHardwarePro.isTorchTestActive()) {
                    LocketCameraHardwarePro.setTorchStrengthLive(currentTorchPct, true);
                }
            }

            @Override
            public void onStartTrackingTouch(SeekBar seekBar) {
            }

            @Override
            public void onStopTrackingTouch(SeekBar seekBar) {
                LocketPatchesSettings.setOptionInt(hostActivity, LocketPatchOption.OPTICAL_TORCH_STRENGTH_PCT, currentTorchPct);
                notifyChanged();
            }
        });
        hwCard.addView(sb, sblp);

        LinearLayout actionRow = new LinearLayout(hostActivity);
        actionRow.setOrientation(LinearLayout.HORIZONTAL);

        torchTestBtn = buildPillButton(LocketI18n.tr("🔦 Thử đèn LED", "🔦 Test LED Torch"), false, accent);
        torchTestBtn.setOnClickListener(v -> {
            boolean next = !LocketCameraHardwarePro.isTorchTestActive();
            LocketCameraHardwarePro.setTorchStrengthLive(currentTorchPct, next);
            refreshActionButtons(accent);
        });
        LinearLayout.LayoutParams a1 = new LinearLayout.LayoutParams(0, theme.dp(40), 1f);
        a1.rightMargin = theme.dp(6);
        actionRow.addView(torchTestBtn, a1);

        aeAfLockBtn = buildPillButton(LocketI18n.tr("🔒 Khóa AE/AF", "🔒 Lock AE/AF"), LocketCameraHardwarePro.isAeAfLocked(), accent);
        aeAfLockBtn.setOnClickListener(v -> {
            boolean ok = LocketCameraHardwarePro.toggleAeAfLock();
            refreshActionButtons(accent);
            refreshTelemetry();
            if (!ok) {
                Toast.makeText(hostActivity,
                        LocketI18n.tr("Hãy mở khung ngắm Camera trước khi khóa AE/AF", "Open live Camera viewfinder before locking AE/AF"),
                        Toast.LENGTH_SHORT).show();
            }
        });
        LinearLayout.LayoutParams a2 = new LinearLayout.LayoutParams(0, theme.dp(40), 1f);
        a2.leftMargin = theme.dp(6);
        actionRow.addView(aeAfLockBtn, a2);
        hwCard.addView(actionRow);
        body.addView(hwCard);

        scroll.addView(body);
        sheet.addView(scroll, new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));
        setContentView(backdrop);
        refreshActionButtons(accent);
    }

    private void addOpticalToggle(LinearLayout parent, final LocketPatchOption opt, String label) {
        LinearLayout row = new LinearLayout(hostActivity);
        row.setOrientation(LinearLayout.HORIZONTAL);
        row.setGravity(Gravity.CENTER_VERTICAL);
        row.setPadding(0, theme.dp(7), 0, theme.dp(7));

        TextView tv = new TextView(hostActivity);
        tv.setText(label);
        tv.setTextColor(LocketTheme.COLOR_WHITE);
        tv.setTextSize(TypedValue.COMPLEX_UNIT_SP, 13.5f);
        row.addView(tv, new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));

        final LocketToggleView toggle = new LocketToggleView(
                hostActivity, LocketPatchesSettings.getOptionBoolean(opt), true);
        toggle.setOnToggleListener(next -> {
            LocketPatchesSettings.setOptionBoolean(hostActivity, opt, next);
            LocketCameraHardwarePro.applyLiveOpticalConfig();
            refreshTelemetry();
            notifyChanged();
        });
        row.setOnClickListener(v -> toggle.toggle());
        row.addView(toggle);
        parent.addView(row);
    }

    private void refreshTelemetry() {
        LocketCameraHardwarePro.SensorTelemetry t = LocketCameraHardwarePro.readLiveSensorTelemetry();
        telemetryLabel.setText(LocketCameraHardwarePro.formatTelemetryStrip(t));
        capabilitiesLabel.setText(LocketI18n.isVietnamese()
                ? String.format(Locale.US,
                        "Thiếu sáng: %s  •  HDR Ảnh: %s\nĐèn LED: %s  •  Khóa AE/AF: %s",
                        t.lowLightSupported ? "CÓ" : "TỰ ĐỘNG",
                        t.photoHdrSupported ? "CÓ" : "CHUẨN",
                        t.torchStrengthSupported ? "CHỈNH ĐỘ SÁNG" : "BẬT/TẮT",
                        t.aeAfLocked ? "ĐÃ KHÓA" : "TỰ ĐỘNG")
                : String.format(Locale.US,
                        "Low-Light: %s  •  Photo HDR: %s\nLED Dimmer: %s  •  AE/AF: %s",
                        t.lowLightSupported ? "YES" : "AUTO",
                        t.photoHdrSupported ? "YES" : "STD",
                        t.torchStrengthSupported ? "YES" : "ON/OFF",
                        t.aeAfLocked ? "LOCKED" : "AUTO"));
        refreshZoomPills();
    }

    private void refreshZoomPills() {
        if (zoomPills == null || zoomStops == null) {
            return;
        }
        double cur = LocketCameraHardwarePro.pollLiveZoom();
        double minZ = LocketCameraHardwarePro.getCachedMinZoom();
        double maxZ = LocketCameraHardwarePro.getCachedMaxZoom();
        int activeIdx = LocketCameraHardwarePro.findActiveStopIndex(zoomStops, cur);
        for (int i = 0; i < zoomPills.length; i++) {
            stylePill(zoomPills[i], i == activeIdx, currentAccent);
            boolean supported = zoomStops[i] >= minZ - 0.05d && zoomStops[i] <= maxZ + 0.05d;
            zoomPills[i].setAlpha(supported ? 1f : 0.42f);
        }
    }

    private void refreshActionButtons(int accent) {
        boolean torchOn = LocketCameraHardwarePro.isTorchTestActive();
        stylePill(torchTestBtn, torchOn, accent);
        torchTestBtn.setText(torchOn
                ? LocketI18n.tr("🔦 Tắt đèn LED", "🔦 Turn Off LED")
                : LocketI18n.tr("🔦 Thử đèn LED", "🔦 Test LED Torch"));

        boolean locked = LocketCameraHardwarePro.isAeAfLocked();
        stylePill(aeAfLockBtn, locked, accent);
        aeAfLockBtn.setText(locked
                ? LocketI18n.tr("🔓 Mở khóa AE/AF", "🔓 Unlock AE/AF")
                : LocketI18n.tr("🔒 Khóa AE/AF", "🔒 Lock AE/AF"));
    }

    private LinearLayout buildCard() {
        LinearLayout card = new LinearLayout(hostActivity);
        card.setOrientation(LinearLayout.VERTICAL);
        card.setPadding(theme.dp(14), theme.dp(12), theme.dp(14), theme.dp(12));
        GradientDrawable bg = new GradientDrawable();
        bg.setColor(LocketTheme.COLOR_CARD_BG);
        bg.setCornerRadius(theme.dp(16));
        bg.setStroke(theme.dp(1), LocketTheme.COLOR_WHITE_08);
        card.setBackground(bg);
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        lp.bottomMargin = theme.dp(10);
        card.setLayoutParams(lp);
        return card;
    }

    private TextView buildSectionLabel(String text) {
        TextView tv = new TextView(hostActivity);
        tv.setText(text);
        tv.setTextColor(LocketTheme.COLOR_WHITE_50);
        tv.setTextSize(TypedValue.COMPLEX_UNIT_SP, 11);
        tv.setTypeface(Typeface.DEFAULT_BOLD);
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        lp.topMargin = theme.dp(6);
        lp.bottomMargin = theme.dp(6);
        tv.setLayoutParams(lp);
        return tv;
    }

    private TextView buildPillButton(String text, boolean active, int accent) {
        TextView tv = new TextView(hostActivity);
        tv.setText(text);
        tv.setGravity(Gravity.CENTER);
        tv.setTextSize(TypedValue.COMPLEX_UNIT_SP, 12.5f);
        tv.setTypeface(Typeface.DEFAULT_BOLD);
        stylePill(tv, active, accent);
        return tv;
    }

    private void stylePill(TextView tv, boolean active, int accent) {
        GradientDrawable bg = new GradientDrawable();
        bg.setCornerRadius(theme.dp(12));
        if (active) {
            bg.setColor((accent & 0x00FFFFFF) | 0x33000000);
            bg.setStroke(theme.dp(1), accent);
            tv.setTextColor(accent);
        } else {
            bg.setColor(LocketTheme.COLOR_WHITE_08);
            bg.setStroke(theme.dp(1), 0x22FFFFFF);
            tv.setTextColor(LocketTheme.COLOR_WHITE);
        }
        tv.setBackground(bg);
    }

    private void notifyChanged() {
        if (onChanged != null) {
            onChanged.run();
        }
    }
}
