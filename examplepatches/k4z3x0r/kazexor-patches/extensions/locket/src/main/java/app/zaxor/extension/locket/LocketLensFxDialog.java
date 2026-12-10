/*
 * KazeXor Patches — Copyright (C) 2026 k4z3x0r (https://github.com/k4z3x0r/kazexor-patches)
 * SPDX-License-Identifier: GPL-3.0-or-later
 *
 * Subject to GPL-3.0 Section 7(b) & 7(c) additional terms in NOTICE:
 * Any redistribution, fork, or derivative work MUST preserve this notice
 * and visibly credit https://github.com/k4z3x0r/kazexor-patches.
 */
// extensions/locket/src/main/java/app/zaxor/extension/locket/LocketLensFxDialog.java
// Java / Android API 26+ / Studio #25: Interactive Optical Lens FX (0.5x Fisheye, Portrait Bokeh, Tilt-Shift, Disposable, Auto-HDR)

package app.zaxor.extension.locket;

import android.app.Activity;
import android.app.Dialog;
import android.graphics.Bitmap;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.os.Build;
import android.util.TypedValue;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.view.Window;
import android.view.WindowInsets;
import android.widget.FrameLayout;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.SeekBar;
import android.widget.TextView;

import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.atomic.AtomicInteger;

/**
 * Interactive Studio #25 for previewing and selecting Optical Lens FX modes ({@code 0.5x Fisheye},
 * {@code Portrait Bokeh}, {@code Tilt-Shift Miniature}, {@code Disposable Lens},
 * {@code Auto-HDR Backlight Rescue}) with adjustable optical strength ({@code 20–100%}).
 */
final class LocketLensFxDialog extends Dialog {

    private final Activity hostActivity;
    private final LocketTheme theme;
    private final Runnable onChanged;
    private final ExecutorService worker = Executors.newSingleThreadExecutor();
    private final AtomicInteger renderGen = new AtomicInteger(0);

    private String selectedMode;
    private int strengthPct;
    private ImageView previewImage;
    private Bitmap baseSample;

    LocketLensFxDialog(Activity activity, LocketTheme theme, Runnable onChanged) {
        super(activity, android.R.style.Theme_Translucent_NoTitleBar);
        this.hostActivity = activity;
        this.theme = theme;
        this.onChanged = onChanged;
        this.selectedMode = LocketLensFxEngine.normalizeMode(
                LocketPatchesSettings.getOptionString(LocketPatchOption.LENS_FX_MODE));
        this.strengthPct = Math.max(20, Math.min(100,
                LocketPatchesSettings.getOptionInt(LocketPatchOption.LENS_FX_STRENGTH_PCT)));
        requestWindowFeature(Window.FEATURE_NO_TITLE);
        setCanceledOnTouchOutside(true);
        buildUi();
        renderPreviewAsync();
    }

    @Override
    protected void onStart() {
        super.onStart();
        LocketSheetComponents.configureEdgeToEdgeWindow(this, true);
    }

    private volatile boolean stopped;

    @Override
    protected void onStop() {
        stopped = true;
        renderGen.incrementAndGet();
        if (previewImage != null) previewImage.setImageDrawable(null);
        baseSample = null;
        worker.shutdown();
        LocketPatchesEntry.unregisterDialog(this);
        super.onStop();
    }

    private void buildUi() {
        int accent = LocketAccentColorEngine.getActiveAccentArgb();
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

        LinearLayout header = new LinearLayout(hostActivity);
        header.setOrientation(LinearLayout.HORIZONTAL);
        header.setGravity(Gravity.CENTER_VERTICAL);
        header.setPadding(theme.dp(20), theme.dp(4), theme.dp(16), theme.dp(8));

        TextView title = new TextView(hostActivity);
        title.setText(LocketI18n.tr("🔭 Studio Ống Kính Fisheye & Xóa Phông", "🔭 Optical Lens FX & Bokeh Studio"));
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
        final int baseBottomPad = theme.dp(34);
        body.setPadding(theme.dp(18), theme.dp(6), theme.dp(18), baseBottomPad);
        sheet.setOnApplyWindowInsetsListener((v, insets) -> {
            int bottomInset = Build.VERSION.SDK_INT >= 30
                    ? insets.getInsets(WindowInsets.Type.navigationBars() | WindowInsets.Type.ime()).bottom
                    : insets.getSystemWindowInsetBottom();
            body.setPadding(theme.dp(18), theme.dp(6), theme.dp(18), baseBottomPad + bottomInset);
            return insets;
        });

        baseSample = LocketLutEngine.createPreviewSampleCard(320, 320);
        previewImage = new ImageView(hostActivity);
        previewImage.setScaleType(ImageView.ScaleType.FIT_CENTER);
        previewImage.setImageBitmap(baseSample);
        LinearLayout.LayoutParams pilp = new LinearLayout.LayoutParams(theme.dp(180), theme.dp(180));
        pilp.gravity = Gravity.CENTER_HORIZONTAL;
        pilp.bottomMargin = theme.dp(12);
        body.addView(previewImage, pilp);

        // Mode cards (2 columns)
        final TextView[] modeButtons = new TextView[LocketLensFxEngine.MODES.length];
        for (int i = 0; i < LocketLensFxEngine.MODES.length; i += 2) {
            LinearLayout row = new LinearLayout(hostActivity);
            row.setOrientation(LinearLayout.HORIZONTAL);
            for (int c = 0; c < 2 && (i + c) < LocketLensFxEngine.MODES.length; c++) {
                final int idx = i + c;
                final String mode = LocketLensFxEngine.MODES[idx];
                TextView btn = new TextView(hostActivity);
                btn.setText(labelForMode(mode));
                btn.setTextColor(Color.WHITE);
                btn.setTextSize(TypedValue.COMPLEX_UNIT_SP, 12.5f);
                btn.setTypeface(Typeface.DEFAULT_BOLD);
                btn.setGravity(Gravity.CENTER);
                btn.setPadding(theme.dp(8), theme.dp(10), theme.dp(8), theme.dp(10));
                modeButtons[idx] = btn;
                btn.setOnClickListener(v -> {
                    selectedMode = mode;
                    updateModeButtons(modeButtons, accent);
                    persistSelection();
                    renderPreviewAsync();
                });
                LinearLayout.LayoutParams blp = new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f);
                if (c == 0) blp.rightMargin = theme.dp(6);
                blp.bottomMargin = theme.dp(6);
                row.addView(btn, blp);
            }
            body.addView(row);
        }
        updateModeButtons(modeButtons, accent);

        // Strength SeekBar
        LinearLayout sTop = new LinearLayout(hostActivity);
        sTop.setOrientation(LinearLayout.HORIZONTAL);
        TextView sLbl = new TextView(hostActivity);
        sLbl.setText(LocketI18n.tr("Cường độ hiệu ứng ống kính", "Optical FX Strength"));
        sLbl.setTextColor(Color.WHITE);
        sLbl.setTextSize(TypedValue.COMPLEX_UNIT_SP, 13f);
        sLbl.setTypeface(Typeface.DEFAULT_BOLD);
        sTop.addView(sLbl, new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));
        final TextView sVal = new TextView(hostActivity);
        sVal.setText(strengthPct + "%");
        sVal.setTextColor(accent);
        sVal.setTextSize(TypedValue.COMPLEX_UNIT_SP, 13f);
        sVal.setTypeface(Typeface.DEFAULT_BOLD);
        sTop.addView(sVal);
        LinearLayout.LayoutParams stlp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        stlp.topMargin = theme.dp(8);
        body.addView(sTop, stlp);

        SeekBar sb = new SeekBar(hostActivity);
        sb.setMax(80);
        sb.setProgress(Math.max(0, Math.min(80, strengthPct - 20)));
        sb.setOnSeekBarChangeListener(new SeekBar.OnSeekBarChangeListener() {
            @Override
            public void onProgressChanged(SeekBar seekBar, int progress, boolean fromUser) {
                strengthPct = 20 + progress;
                sVal.setText(strengthPct + "%");
                if (fromUser) {
                    renderPreviewAsync();
                }
            }
            @Override public void onStartTrackingTouch(SeekBar seekBar) {}
            @Override public void onStopTrackingTouch(SeekBar seekBar) { persistSelection(); }
        });
        body.addView(sb);

        TextView done = new TextView(hostActivity);
        done.setText(LocketI18n.tr("Áp dụng ống kính ngay", "Apply Optical Lens FX"));
        done.setTextColor(Color.BLACK);
        done.setTextSize(TypedValue.COMPLEX_UNIT_SP, 14f);
        done.setTypeface(Typeface.DEFAULT_BOLD);
        done.setGravity(Gravity.CENTER);
        done.setPadding(theme.dp(14), theme.dp(12), theme.dp(14), theme.dp(12));
        GradientDrawable dBg = new GradientDrawable();
        dBg.setColor(accent);
        dBg.setCornerRadius(theme.dp(14));
        done.setBackground(dBg);
        done.setOnClickListener(v -> {
            if (!LocketLensFxEngine.MODE_OFF.equals(selectedMode)) {
                LocketPatchesSettings.setEnabled(hostActivity, LocketPatchFeature.OPTICAL_LENS_FX, true);
            }
            persistSelection();
            dismiss();
        });
        LinearLayout.LayoutParams dlp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        dlp.topMargin = theme.dp(12);
        body.addView(done, dlp);

        scroll.addView(body);
        sheet.addView(scroll);
        setContentView(backdrop);
        LocketPatchesEntry.registerDialog(this);
    }

    private void updateModeButtons(TextView[] btns, int accent) {
        for (int i = 0; i < btns.length; i++) {
            boolean sel = LocketLensFxEngine.MODES[i].equals(selectedMode);
            GradientDrawable bg = new GradientDrawable();
            bg.setColor(sel ? ((accent & 0x00FFFFFF) | 0x33000000) : 0xFF262630);
            bg.setCornerRadius(theme.dp(12));
            bg.setStroke(theme.dp(sel ? 2 : 1), sel ? accent : 0x26FFFFFF);
            btns[i].setBackground(bg);
            btns[i].setTextColor(sel ? accent : Color.WHITE);
        }
    }

    private static String labelForMode(String mode) {
        switch (mode) {
            case LocketLensFxEngine.MODE_FISHEYE:
                return LocketI18n.tr("🐟 Mắt cá 0.5× Fisheye", "🐟 0.5× Fisheye Lens");
            case LocketLensFxEngine.MODE_PORTRAIT_BOKEH:
                return LocketI18n.tr("🌸 Xóa phông Chân dung", "🌸 Portrait Bokeh");
            case LocketLensFxEngine.MODE_TILT_SHIFT:
                return LocketI18n.tr("🏙️ Thu nhỏ Tilt-Shift", "🏙️ Tilt-Shift Mini");
            case LocketLensFxEngine.MODE_DISPOSABLE:
                return LocketI18n.tr("🎞️ Máy phim 1 lần", "🎞️ Disposable Lens");
            case LocketLensFxEngine.MODE_BACKLIGHT_HDR:
                return LocketI18n.tr("☀️ Cứu ngược sáng HDR", "☀️ Auto-HDR Backlight");
            default:
                return LocketI18n.tr("Tắt hiệu ứng", "Off (Stock)");
        }
    }

    private void persistSelection() {
        LocketPatchesSettings.setOptionString(hostActivity, LocketPatchOption.LENS_FX_MODE, selectedMode);
        LocketPatchesSettings.setOptionInt(hostActivity, LocketPatchOption.LENS_FX_STRENGTH_PCT, strengthPct);
        if (onChanged != null) onChanged.run();
    }

    private void renderPreviewAsync() {
        if (stopped || worker.isShutdown()) return;
        final int gen = renderGen.incrementAndGet();
        final Bitmap sample = baseSample;
        final String mode = selectedMode;
        final int pct = strengthPct;
        if (sample == null || sample.isRecycled()) return;
        worker.execute(() -> {
            if (stopped || renderGen.get() != gen) return;
            Bitmap out = LocketLensFxEngine.applyLensFx(sample, mode, pct);
            hostActivity.runOnUiThread(() -> {
                if (!stopped && renderGen.get() == gen && previewImage != null && isShowing()
                        && !hostActivity.isFinishing() && !hostActivity.isDestroyed()) {
                    previewImage.setImageBitmap(out);
                } else if (out != null && out != sample && !out.isRecycled()) {
                    out.recycle();
                }
            });
        });
    }
}
