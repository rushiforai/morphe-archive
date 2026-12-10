/*
 * KazeXor Patches — Copyright (C) 2026 k4z3x0r (https://github.com/k4z3x0r/kazexor-patches)
 * SPDX-License-Identifier: GPL-3.0-or-later
 *
 * Subject to GPL-3.0 Section 7(b) & 7(c) additional terms in NOTICE:
 * Any redistribution, fork, or derivative work MUST preserve this notice
 * and visibly credit https://github.com/k4z3x0r/kazexor-patches.
 */
// extensions/locket/src/main/java/app/zaxor/extension/locket/LocketSignatureDialog.java
// Java / Android API 26+ / Interactive EXIF Brand & Corner Photography Signature Customizer Studio

package app.zaxor.extension.locket;

import android.app.Activity;
import android.app.Dialog;
import android.graphics.Bitmap;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Paint;
import android.graphics.Typeface;
import android.graphics.drawable.ColorDrawable;
import android.graphics.drawable.GradientDrawable;
import android.os.Build;
import android.text.Editable;
import android.text.TextWatcher;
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
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;
import android.widget.Toast;

import java.util.ArrayList;
import java.util.List;

/**
 * Interactive Studio for configuring real device EXIF header brand text and corner-safe
 * photography signatures (`Minimal Mono`, `Leica Pill`, `Film Script`) with live preview.
 */
final class LocketSignatureDialog extends Dialog {

    private final Activity hostActivity;
    private final LocketTheme theme;
    private final Runnable onChanged;

    private final List<TextView> styleChips = new ArrayList<>();
    private final List<String> styleVals = new ArrayList<>();
    private final List<TextView> posChips = new ArrayList<>();
    private final List<String> posVals = new ArrayList<>();
    private String selectedStyle;
    private String selectedPosition;
    private EditText brandInput;
    private EditText sigInput;
    private ImageView previewView;
    private Bitmap previewBmp;

    LocketSignatureDialog(Activity activity, LocketTheme theme, Runnable onChanged) {
        super(activity, android.R.style.Theme_Translucent_NoTitleBar);
        this.hostActivity = activity;
        this.theme = theme;
        this.onChanged = onChanged;
        this.selectedStyle = LocketPatchesSettings.getOptionString(LocketPatchOption.PHOTO_SIGNATURE_STYLE);
        if (this.selectedStyle == null || this.selectedStyle.isEmpty()) {
            this.selectedStyle = LocketExifMetadata.STYLE_OFF;
        }
        String pos = LocketPatchesSettings.getOptionString(LocketPatchOption.PHOTO_SIGNATURE_POSITION);
        this.selectedPosition = (LocketExifMetadata.POS_TOP_LEFT.equals(pos)
                || LocketExifMetadata.POS_TOP_RIGHT.equals(pos)
                || LocketExifMetadata.POS_BOTTOM_LEFT.equals(pos))
                ? pos
                : LocketExifMetadata.POS_BOTTOM_LEFT;
        buildUi();
    }

    @Override
    protected void onStart() {
        super.onStart();
        LocketSheetComponents.configureEdgeToEdgeWindow(this, true);
    }

    @Override
    public void dismiss() {
        LocketPatchesEntry.unregisterDialog(this);
        super.dismiss();
        if (previewView != null) {
            previewView.setImageDrawable(null);
        }
        previewBmp = null;
    }

    private void buildUi() {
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
        LocketSheetComponents.applyBottomInsets(backdrop, sheet, 0, 0, 0, theme.dp(8), true);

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
        title.setText(LocketI18n.tr("✒️ Thông Số EXIF & Chữ Ký Ảnh", "✒️ EXIF Metadata & Signature Studio"));
        title.setTextColor(LocketTheme.COLOR_WHITE);
        title.setTextSize(TypedValue.COMPLEX_UNIT_SP, 17);
        title.setTypeface(Typeface.DEFAULT_BOLD);
        header.addView(title, new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));
        TextView close = new TextView(hostActivity);
        close.setText("✕");
        close.setTextColor(LocketTheme.COLOR_WHITE_60);
        close.setTextSize(TypedValue.COMPLEX_UNIT_SP, 18);
        close.setPadding(theme.dp(10), theme.dp(6), theme.dp(10), theme.dp(6));
        close.setOnClickListener(v -> dismiss());
        header.addView(close);
        sheet.addView(header);

        ScrollView scroll = new ScrollView(hostActivity);
        scroll.setVerticalScrollBarEnabled(false);
        LinearLayout content = new LinearLayout(hostActivity);
        content.setOrientation(LinearLayout.VERTICAL);
        content.setPadding(theme.dp(18), theme.dp(4), theme.dp(18), theme.dp(28));
        scroll.addView(content);

        // Preview canvas (exact 2:1 aspect ratio matching 520x260 preview bitmap)
        previewView = new ImageView(hostActivity);
        previewView.setScaleType(ImageView.ScaleType.FIT_CENTER);
        previewView.setAdjustViewBounds(true);
        GradientDrawable pvBg = new GradientDrawable();
        pvBg.setColor(0xFF141418);
        pvBg.setCornerRadius(theme.dp(16));
        previewView.setBackground(pvBg);
        previewView.setClipToOutline(true);
        LinearLayout.LayoutParams pvLp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        pvLp.bottomMargin = theme.dp(12);
        content.addView(previewView, pvLp);

        // Quick camera presets
        addLabel(content, LocketI18n.tr("MẪU NHANH 1 CHẠM", "1-TAP CAMERA PRESETS"));
        LinearLayout presetRow = new LinearLayout(hostActivity);
        presetRow.setOrientation(LinearLayout.HORIZONTAL);
        String[][] presets = {
                {"", "Auto EXIF", ""},
                {"LEICA Q3", "Leica Q3", "Shot on Leica Q3"},
                {"FUJIFILM X100VI", "Fuji X100", "Fujifilm X100VI • Classic"},
                {"HASSELBLAD X2D", "Hasselblad", "Hasselblad Natural Color"},
        };
        for (int i = 0; i < presets.length; i++) {
            final String bVal = presets[i][0];
            final String sVal = presets[i][2];
            TextView pChip = buildChip(presets[i][1]);
            styleChip(pChip, false);
            pChip.setOnClickListener(v -> {
                brandInput.setText(bVal);
                sigInput.setText(sVal);
                if (LocketExifMetadata.STYLE_OFF.equals(selectedStyle) && !sVal.isEmpty()) {
                    selectedStyle = LocketExifMetadata.STYLE_LEICA_PILL;
                }
                refreshPreview();
            });
            LinearLayout.LayoutParams clp = new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f);
            if (i > 0) clp.leftMargin = theme.dp(6);
            presetRow.addView(pChip, clp);
        }
        LinearLayout.LayoutParams prLp = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        prLp.bottomMargin = theme.dp(12);
        content.addView(presetRow, prLp);

        // Brand override input
        addLabel(content, LocketI18n.tr("TÊN MÁY TRÊN KHUNG LEICA (ĐỂ TRỐNG = TỰ ĐỌC EXIF)", "ARCHIVAL FRAME BRAND (EMPTY = REAL DEVICE EXIF)"));
        brandInput = buildInput(
                LocketPatchesSettings.getExtraString(LocketExifMetadata.PREF_EXIF_BRAND_OVERRIDE, ""),
                LocketExifMetadata.buildCleanDeviceLabel()
        );
        content.addView(brandInput);

        // Signature input
        addLabel(content, LocketI18n.tr("CHỮ KÝ GÓC ẢNH (HIỆN KỂ CẢ KHI TẮT KHUNG)", "CORNER PHOTO SIGNATURE (WORKS EVEN WITHOUT FRAME)"));
        sigInput = buildInput(
                LocketPatchesSettings.getExtraString(LocketExifMetadata.PREF_SIGNATURE_TEXT, ""),
                LocketI18n.tr("VD: Shot by Tú • KazeLAB", "e.g. Shot by Alex • Leica")
        );
        content.addView(sigInput);

        // Style chips
        addLabel(content, LocketI18n.tr("KIỂU CHỮ KÝ GÓC ẢNH", "SIGNATURE OVERLAY STYLE"));
        LinearLayout styleRow = new LinearLayout(hostActivity);
        styleRow.setOrientation(LinearLayout.HORIZONTAL);
        String[][] styles = {
                {LocketExifMetadata.STYLE_OFF, LocketI18n.tr("Tắt", "Off")},
                {LocketExifMetadata.STYLE_MINIMAL_MONO, "Mono"},
                {LocketExifMetadata.STYLE_LEICA_PILL, "Leica Pill"},
                {LocketExifMetadata.STYLE_FILM_SCRIPT, "Script"},
        };
        for (int i = 0; i < styles.length; i++) {
            final String sv = styles[i][0];
            TextView chip = buildChip(styles[i][1]);
            chip.setOnClickListener(v -> {
                selectedStyle = sv;
                refreshPreview();
            });
            LinearLayout.LayoutParams clp = new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f);
            if (i > 0) clp.leftMargin = theme.dp(6);
            styleRow.addView(chip, clp);
            styleChips.add(chip);
            styleVals.add(sv);
        }
        LinearLayout.LayoutParams srLp = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        srLp.bottomMargin = theme.dp(12);
        content.addView(styleRow, srLp);

        // Position chips (Top-Left, Top-Right, Bottom-Left)
        addLabel(content, LocketI18n.tr("VỊ TRÍ CHỮ KÝ TRÊN ẢNH", "SIGNATURE CORNER POSITION"));
        LinearLayout posRow = new LinearLayout(hostActivity);
        posRow.setOrientation(LinearLayout.HORIZONTAL);
        String[][] positions = {
                {LocketExifMetadata.POS_TOP_LEFT, LocketI18n.tr("Trên trái", "Top-Left")},
                {LocketExifMetadata.POS_TOP_RIGHT, LocketI18n.tr("Trên phải", "Top-Right")},
                {LocketExifMetadata.POS_BOTTOM_LEFT, LocketI18n.tr("Dưới trái", "Bottom-Left")},
        };
        for (int i = 0; i < positions.length; i++) {
            final String pv = positions[i][0];
            TextView chip = buildChip(positions[i][1]);
            chip.setOnClickListener(v -> {
                selectedPosition = pv;
                refreshPreview();
            });
            LinearLayout.LayoutParams clp = new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f);
            if (i > 0) clp.leftMargin = theme.dp(6);
            posRow.addView(chip, clp);
            posChips.add(chip);
            posVals.add(pv);
        }
        LinearLayout.LayoutParams posRowLp = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        posRowLp.bottomMargin = theme.dp(16);
        content.addView(posRow, posRowLp);

        // Save button
        TextView saveBtn = new TextView(hostActivity);
        saveBtn.setText(LocketI18n.tr("💾 Lưu cấu hình EXIF & Chữ ký", "💾 Save EXIF & Signature"));
        saveBtn.setGravity(Gravity.CENTER);
        saveBtn.setTextColor(0xFF14120B);
        saveBtn.setTextSize(TypedValue.COMPLEX_UNIT_SP, 14);
        saveBtn.setTypeface(Typeface.DEFAULT_BOLD);
        saveBtn.setPadding(theme.dp(14), theme.dp(13), theme.dp(14), theme.dp(13));
        GradientDrawable sbBg = new GradientDrawable();
        sbBg.setColor(LocketTheme.COLOR_GOLD);
        sbBg.setCornerRadius(theme.dp(14));
        saveBtn.setBackground(sbBg);
        saveBtn.setOnClickListener(v -> {
            LocketPatchesSettings.setExtraString(hostActivity, LocketExifMetadata.PREF_EXIF_BRAND_OVERRIDE, brandInput.getText().toString().trim());
            LocketPatchesSettings.setExtraString(hostActivity, LocketExifMetadata.PREF_SIGNATURE_TEXT, sigInput.getText().toString().trim());
            LocketPatchesSettings.setOptionString(hostActivity, LocketPatchOption.PHOTO_SIGNATURE_STYLE, selectedStyle);
            LocketPatchesSettings.setOptionString(hostActivity, LocketPatchOption.PHOTO_SIGNATURE_POSITION, selectedPosition);
            LocketPatchesSettings.setEnabled(hostActivity, LocketPatchFeature.EXIF_WATERMARK_SIGNATURE, true);
            if (onChanged != null) onChanged.run();
            Toast.makeText(hostActivity, LocketI18n.tr("Đã lưu thông số EXIF & Chữ ký!", "Saved EXIF & Signature!"), Toast.LENGTH_SHORT).show();
            dismiss();
        });
        content.addView(saveBtn);

        TextWatcher watcher = new TextWatcher() {
            @Override public void beforeTextChanged(CharSequence s, int start, int count, int after) {}
            @Override public void onTextChanged(CharSequence s, int start, int before, int count) {}
            @Override public void afterTextChanged(Editable s) { refreshPreview(); }
        };
        brandInput.addTextChangedListener(watcher);
        sigInput.addTextChangedListener(watcher);

        sheet.addView(scroll, new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));
        setContentView(backdrop);

        backdrop.setOnApplyWindowInsetsListener((v, insets) -> {
            int bottom = Build.VERSION.SDK_INT >= 30
                    ? insets.getInsets(WindowInsets.Type.navigationBars()).bottom
                    : insets.getSystemWindowInsetBottom();
            content.setPadding(theme.dp(18), theme.dp(4), theme.dp(18), Math.max(theme.dp(28), bottom + theme.dp(16)));
            return insets;
        });
        refreshPreview();
    }

    private void refreshPreview() {
        for (int i = 0; i < styleChips.size(); i++) {
            styleChip(styleChips.get(i), styleVals.get(i).equals(selectedStyle));
        }
        for (int i = 0; i < posChips.size(); i++) {
            styleChip(posChips.get(i), posVals.get(i).equals(selectedPosition));
        }
        Bitmap bmp = LocketLutEngine.createPreviewSampleCard(520, 260);
        Canvas c = new Canvas(bmp);
        // Draw simulated Leica top banner strip with generous top-corner inset so dot & text never clip
        Paint bar = new Paint(Paint.ANTI_ALIAS_FLAG);
        bar.setColor(0xF2FAF9F6);
        c.drawRect(0, 0, 520, 50, bar);
        Paint dot = new Paint(Paint.ANTI_ALIAS_FLAG);
        dot.setColor(0xFFE31D2B);
        c.drawCircle(28, 28, 6, dot);
        String brandTxt = brandInput.getText().toString().trim();
        if (brandTxt.isEmpty()) {
            brandTxt = LocketExifMetadata.buildCleanDeviceLabel();
        }
        Paint bp = new Paint(Paint.ANTI_ALIAS_FLAG);
        bp.setColor(0xFF141416);
        bp.setTypeface(Typeface.create(Typeface.SANS_SERIF, Typeface.BOLD));
        bp.setTextSize(13.5f);
        c.drawText(brandTxt.toUpperCase(java.util.Locale.US), 42, 33, bp);

        Paint mp = new Paint(Paint.ANTI_ALIAS_FLAG);
        mp.setColor(0xAA333338);
        mp.setTypeface(Typeface.create(Typeface.MONOSPACE, Typeface.NORMAL));
        mp.setTextSize(11f);
        mp.setTextAlign(Paint.Align.RIGHT);
        c.drawText("23mm f/1.7 ISO 100", 498, 33, mp);

        if (!LocketExifMetadata.STYLE_OFF.equals(selectedStyle)) {
            String sig = sigInput.getText().toString().trim();
            if (sig.isEmpty()) sig = LocketExifMetadata.resolveSignatureDisplayText();
            // Draw preview inside the photo area below the 50px Leica strip so top_left never hides under bar
            c.save();
            c.translate(0, 50);
            LocketExifMetadata.drawSignatureOverlay(c, 520, 210, selectedStyle, selectedPosition, sig);
            c.restore();
        }
        previewBmp = bmp;
        previewView.setImageBitmap(bmp);
    }

    private void addLabel(LinearLayout parent, String text) {
        TextView tv = new TextView(hostActivity);
        tv.setText(text);
        tv.setTextColor(LocketTheme.COLOR_WHITE_50);
        tv.setTextSize(TypedValue.COMPLEX_UNIT_SP, 11);
        tv.setTypeface(Typeface.DEFAULT_BOLD);
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        lp.topMargin = theme.dp(4);
        lp.bottomMargin = theme.dp(6);
        parent.addView(tv, lp);
    }

    private EditText buildInput(String value, String hint) {
        EditText et = new EditText(hostActivity);
        et.setText(value);
        et.setHint(hint);
        et.setTextColor(LocketTheme.COLOR_WHITE);
        et.setHintTextColor(LocketTheme.COLOR_WHITE_50);
        et.setTextSize(TypedValue.COMPLEX_UNIT_SP, 14);
        et.setSingleLine(true);
        et.setPadding(theme.dp(14), theme.dp(11), theme.dp(14), theme.dp(11));
        GradientDrawable bg = new GradientDrawable();
        bg.setColor(0xFF1F1E24);
        bg.setCornerRadius(theme.dp(12));
        bg.setStroke(theme.dp(1), 0x33FFFFFF);
        et.setBackground(bg);
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        lp.bottomMargin = theme.dp(10);
        et.setLayoutParams(lp);
        return et;
    }

    private TextView buildChip(String text) {
        TextView tv = new TextView(hostActivity);
        tv.setText(text);
        tv.setGravity(Gravity.CENTER);
        tv.setTextSize(TypedValue.COMPLEX_UNIT_SP, 11.5f);
        tv.setTypeface(Typeface.DEFAULT_BOLD);
        tv.setPadding(theme.dp(6), theme.dp(9), theme.dp(6), theme.dp(9));
        tv.setSingleLine(true);
        return tv;
    }

    private void styleChip(TextView chip, boolean active) {
        GradientDrawable bg = new GradientDrawable();
        bg.setCornerRadius(theme.dp(11));
        bg.setColor(active ? 0x33FFB800 : 0xFF1F1E24);
        bg.setStroke(theme.dp(active ? 2 : 1), active ? LocketTheme.COLOR_GOLD : 0x26FFFFFF);
        chip.setBackground(bg);
        chip.setTextColor(active ? LocketTheme.COLOR_GOLD : LocketTheme.COLOR_WHITE);
    }
}
