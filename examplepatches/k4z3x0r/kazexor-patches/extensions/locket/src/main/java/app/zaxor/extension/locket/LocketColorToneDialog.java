/*
 * KazeXor Patches — Copyright (C) 2026 k4z3x0r (https://github.com/k4z3x0r/kazexor-patches)
 * SPDX-License-Identifier: GPL-3.0-or-later
 *
 * Subject to GPL-3.0 Section 7(b) & 7(c) additional terms in NOTICE:
 * Any redistribution, fork, or derivative work MUST preserve this notice
 * and visibly credit https://github.com/k4z3x0r/kazexor-patches.
 */
// extensions/locket/src/main/java/app/zaxor/extension/locket/LocketColorToneDialog.java
// Java / Android API 26+ / Studio #23: Interactive Pro Color Tone Grading & Live 3D LUT Viewfinder Preview Studio

package app.zaxor.extension.locket;

import android.app.Activity;
import android.app.Dialog;
import android.graphics.Bitmap;
import android.graphics.Color;
import android.graphics.ColorMatrix;
import android.graphics.ColorMatrixColorFilter;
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
import android.widget.Toast;

/**
 * Interactive Studio #23 for tuning real-time Viewfinder, Photo, and Media3 Video color sliders
 * (Temperature, Contrast, Saturation, Matte Film Fade) and Live 3D LUT Viewfinder preview sync.
 */
final class LocketColorToneDialog extends Dialog {

    private final Activity hostActivity;
    private final LocketTheme theme;
    private final Runnable onChanged;

    private ImageView previewImage;
    private Bitmap sampleCard;
    private int tempShift;
    private int contrastShift;
    private int satShift;
    private int fadePct;

    LocketColorToneDialog(Activity activity, LocketTheme theme, Runnable onChanged) {
        super(activity, android.R.style.Theme_Translucent_NoTitleBar);
        this.hostActivity = activity;
        this.theme = theme;
        this.onChanged = onChanged;
        this.tempShift = LocketPatchesSettings.getOptionInt(LocketPatchOption.TONE_TEMP_SHIFT);
        this.contrastShift = LocketPatchesSettings.getOptionInt(LocketPatchOption.TONE_CONTRAST_SHIFT);
        this.satShift = LocketPatchesSettings.getOptionInt(LocketPatchOption.TONE_SATURATION_SHIFT);
        this.fadePct = LocketPatchesSettings.getOptionInt(LocketPatchOption.TONE_FADE_PCT);
        requestWindowFeature(Window.FEATURE_NO_TITLE);
        setCanceledOnTouchOutside(true);
        buildUi();
        refreshPreview();
    }

    @Override
    protected void onStart() {
        super.onStart();
        LocketSheetComponents.configureEdgeToEdgeWindow(this, true);
    }

    @Override
    protected void onStop() {
        if (previewImage != null) {
            previewImage.setImageDrawable(null);
        }
        sampleCard = null;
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
        title.setText(LocketI18n.tr("🎨 Studio Chỉnh Màu Trực Tiếp", "🎨 Live Pro Color Tone Studio"));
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

        // Live preview card
        sampleCard = LocketLutEngine.createPreviewSampleCard(420, 260);
        previewImage = new ImageView(hostActivity);
        previewImage.setScaleType(ImageView.ScaleType.CENTER_CROP);
        previewImage.setImageBitmap(sampleCard);
        LinearLayout.LayoutParams pilp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, theme.dp(156));
        pilp.bottomMargin = theme.dp(12);
        body.addView(previewImage, pilp);

        TextView hint = new TextView(hostActivity);
        hint.setText(LocketI18n.tr(
                "Màu sắc áp dụng tức thì lên khung ngắm Camera trực tiếp (an toàn Vulkan), ảnh chụp & video Media3.",
                "Applies live onto the Camera viewfinder (Vulkan-safe), captured photos, and Media3 video exports."
        ));
        hint.setTextColor(LocketTheme.COLOR_WHITE_60);
        hint.setTextSize(TypedValue.COMPLEX_UNIT_SP, 12f);
        LinearLayout.LayoutParams hintLp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        hintLp.bottomMargin = theme.dp(12);
        body.addView(hint, hintLp);

        // 4 Pro sliders (live preview on drag, persist once on finger release to avoid UI fsync jank)
        addSliderRow(body, LocketI18n.tr("Nhiệt độ màu (Lạnh ↔ Ấm)", "Temperature (Cool ↔ Warm)"),
                -50, 50, tempShift, val -> { tempShift = val; refreshPreview(); });
        addSliderRow(body, LocketI18n.tr("Độ tương phản (Contrast)", "Contrast"),
                -30, 50, contrastShift, val -> { contrastShift = val; refreshPreview(); });
        addSliderRow(body, LocketI18n.tr("Độ bão hòa (Saturation)", "Saturation"),
                -100, 50, satShift, val -> { satShift = val; refreshPreview(); });
        addSliderRow(body, LocketI18n.tr("Mờ đen phim (Matte Fade)", "Matte Film Fade"),
                0, 40, fadePct, val -> { fadePct = val; refreshPreview(); });

        // Live 3D LUT Viewfinder Preview toggle row
        LinearLayout lutRow = new LinearLayout(hostActivity);
        lutRow.setOrientation(LinearLayout.HORIZONTAL);
        lutRow.setGravity(Gravity.CENTER_VERTICAL);
        lutRow.setPadding(theme.dp(12), theme.dp(10), theme.dp(12), theme.dp(10));
        GradientDrawable lrBg = new GradientDrawable();
        lrBg.setColor(0xFF23232A);
        lrBg.setCornerRadius(theme.dp(14));
        lutRow.setBackground(lrBg);

        TextView lutLabel = new TextView(hostActivity);
        lutLabel.setText(LocketI18n.tr(
                "Xem trước 3D LUT ngay trên Camera",
                "Live 3D LUT Preview on Viewfinder"));
        lutLabel.setTextColor(Color.WHITE);
        lutLabel.setTextSize(TypedValue.COMPLEX_UNIT_SP, 13.5f);
        lutLabel.setTypeface(Typeface.DEFAULT_BOLD);
        lutRow.addView(lutLabel, new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));

        LocketToggleView lutToggle = new LocketToggleView(
                hostActivity,
                LocketPatchesSettings.getOptionBoolean(LocketPatchOption.TONE_LIVE_LUT_PREVIEW),
                false);
        lutToggle.setOnToggleListener(checked -> {
            LocketPatchesSettings.setOptionBoolean(hostActivity, LocketPatchOption.TONE_LIVE_LUT_PREVIEW, checked);
            LocketGridDrawable.refreshAll();
            refreshPreview();
            if (onChanged != null) onChanged.run();
        });
        lutRow.addView(lutToggle);
        lutRow.setOnClickListener(v -> lutToggle.toggle());
        LinearLayout.LayoutParams lrlp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        lrlp.topMargin = theme.dp(6);
        lrlp.bottomMargin = theme.dp(14);
        body.addView(lutRow, lrlp);

        // Action row: Reset + Done
        LinearLayout actions = new LinearLayout(hostActivity);
        actions.setOrientation(LinearLayout.HORIZONTAL);

        TextView resetBtn = new TextView(hostActivity);
        resetBtn.setText(LocketI18n.tr("Đặt lại 0", "Reset All"));
        resetBtn.setTextColor(Color.WHITE);
        resetBtn.setTextSize(TypedValue.COMPLEX_UNIT_SP, 13.5f);
        resetBtn.setTypeface(Typeface.DEFAULT_BOLD);
        resetBtn.setGravity(Gravity.CENTER);
        resetBtn.setPadding(theme.dp(14), theme.dp(12), theme.dp(14), theme.dp(12));
        GradientDrawable rbBg = new GradientDrawable();
        rbBg.setColor(0xFF2B2B34);
        rbBg.setCornerRadius(theme.dp(14));
        resetBtn.setBackground(rbBg);
        resetBtn.setOnClickListener(v -> {
            LocketColorToneEngine.resetAllSliders(hostActivity);
            tempShift = 0; contrastShift = 0; satShift = 0; fadePct = 0;
            refreshPreview();
            if (onChanged != null) onChanged.run();
            Toast.makeText(hostActivity, LocketI18n.tr("Đã đưa tất cả thanh màu về 0", "Reset all tone sliders"), Toast.LENGTH_SHORT).show();
            dismiss();
        });
        LinearLayout.LayoutParams rlp = new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f);
        rlp.rightMargin = theme.dp(8);
        actions.addView(resetBtn, rlp);

        TextView doneBtn = new TextView(hostActivity);
        doneBtn.setText(LocketI18n.tr("Áp dụng trực tiếp", "Apply Live"));
        doneBtn.setTextColor(Color.BLACK);
        doneBtn.setTextSize(TypedValue.COMPLEX_UNIT_SP, 14f);
        doneBtn.setTypeface(Typeface.DEFAULT_BOLD);
        doneBtn.setGravity(Gravity.CENTER);
        doneBtn.setPadding(theme.dp(14), theme.dp(12), theme.dp(14), theme.dp(12));
        GradientDrawable dbBg = new GradientDrawable();
        dbBg.setColor(accent);
        dbBg.setCornerRadius(theme.dp(14));
        doneBtn.setBackground(dbBg);
        doneBtn.setOnClickListener(v -> {
            LocketPatchesSettings.setEnabled(hostActivity, LocketPatchFeature.PRO_COLOR_TONE_STUDIO, true);
            persistAndRefresh();
            dismiss();
        });
        actions.addView(doneBtn, new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1.3f));
        body.addView(actions);

        scroll.addView(body);
        sheet.addView(scroll);
        setContentView(backdrop);
        LocketPatchesEntry.registerDialog(this);
    }

    private interface IntConsumer {
        void accept(int value);
    }

    private void addSliderRow(LinearLayout parent, String label, int min, int max, int initial, IntConsumer onUpdate) {
        LinearLayout box = new LinearLayout(hostActivity);
        box.setOrientation(LinearLayout.VERTICAL);
        LinearLayout top = new LinearLayout(hostActivity);
        top.setOrientation(LinearLayout.HORIZONTAL);

        TextView tvLbl = new TextView(hostActivity);
        tvLbl.setText(label);
        tvLbl.setTextColor(Color.WHITE);
        tvLbl.setTextSize(TypedValue.COMPLEX_UNIT_SP, 12.5f);
        tvLbl.setTypeface(Typeface.DEFAULT_BOLD);
        top.addView(tvLbl, new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));

        final TextView tvVal = new TextView(hostActivity);
        tvVal.setText(formatSigned(initial));
        tvVal.setTextColor(LocketTheme.COLOR_GOLD);
        tvVal.setTextSize(TypedValue.COMPLEX_UNIT_SP, 12.5f);
        tvVal.setTypeface(Typeface.DEFAULT_BOLD);
        top.addView(tvVal);
        box.addView(top);

        SeekBar sb = new SeekBar(hostActivity);
        sb.setMax(max - min);
        sb.setProgress(Math.max(0, Math.min(max - min, initial - min)));
        sb.setOnSeekBarChangeListener(new SeekBar.OnSeekBarChangeListener() {
            @Override
            public void onProgressChanged(SeekBar seekBar, int progress, boolean fromUser) {
                int v = min + progress;
                tvVal.setText(formatSigned(v));
                if (fromUser) onUpdate.accept(v);
            }
            @Override public void onStartTrackingTouch(SeekBar seekBar) {}
            @Override public void onStopTrackingTouch(SeekBar seekBar) { persistAndRefresh(); }
        });
        box.addView(sb);

        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        lp.bottomMargin = theme.dp(8);
        parent.addView(box, lp);
    }

    private static String formatSigned(int v) {
        return v > 0 ? ("+" + v) : String.valueOf(v);
    }

    private void persistAndRefresh() {
        LocketPatchesSettings.setOptionInt(hostActivity, LocketPatchOption.TONE_TEMP_SHIFT, tempShift);
        LocketPatchesSettings.setOptionInt(hostActivity, LocketPatchOption.TONE_CONTRAST_SHIFT, contrastShift);
        LocketPatchesSettings.setOptionInt(hostActivity, LocketPatchOption.TONE_SATURATION_SHIFT, satShift);
        LocketPatchesSettings.setOptionInt(hostActivity, LocketPatchOption.TONE_FADE_PCT, fadePct);
        LocketGridDrawable.refreshAll();
        refreshPreview();
        if (onChanged != null) onChanged.run();
    }

    private void refreshPreview() {
        if (previewImage == null) return;
        // Compose current in-dialog tone matrix directly with optional LUT preview (never double-applying tone^2).
        float[] mat = LocketColorToneEngine.buildToneMatrix(tempShift, contrastShift, satShift, fadePct);
        float[] lutApprox = LocketColorToneEngine.shouldPreviewLutOnViewfinder()
                ? LocketLutEngine.extractActiveLutPreviewMatrix()
                : null;
        float[] composed;
        if (mat != null && lutApprox != null && lutApprox.length == 20) {
            composed = LocketColorToneEngine.concat4x5(lutApprox, mat);
        } else {
            composed = mat != null ? mat : lutApprox;
        }
        if (composed != null) {
            previewImage.setColorFilter(new ColorMatrixColorFilter(new ColorMatrix(composed)));
        } else {
            previewImage.clearColorFilter();
        }
    }
}
