/*
 * KazeXor Patches — Copyright (C) 2026 k4z3x0r (https://github.com/k4z3x0r/kazexor-patches)
 * SPDX-License-Identifier: GPL-3.0-or-later
 *
 * Subject to GPL-3.0 Section 7(b) & 7(c) additional terms in NOTICE:
 * Any redistribution, fork, or derivative work MUST preserve this notice
 * and visibly credit https://github.com/k4z3x0r/kazexor-patches.
 */
// extensions/locket/src/main/java/app/zaxor/extension/locket/LocketVipWidgetDialog.java
// Java / Android API 26+ / Interactive VIP Home Widget Mode, Slideshow & Decorative Frame Studio

package app.zaxor.extension.locket;

import android.app.Activity;
import android.app.Dialog;
import android.graphics.Bitmap;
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
import android.view.WindowInsets;
import android.view.WindowInsetsController;
import android.view.WindowManager;
import android.widget.FrameLayout;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;
import android.widget.Toast;

import java.util.ArrayList;
import java.util.List;

/**
 * Interactive preview & push studio for {@link LocketVipWidgetEngine}: pick VIP-only or Favorites
 * Slideshow photo mode, choose among 4 widget frames (Clean, Gold Glow, Neon Cyber, Polaroid VIP)
 * with live bitmap preview, and broadcast an immediate home-screen widget refresh.
 */
final class LocketVipWidgetDialog extends Dialog {

    private final Activity hostActivity;
    private final LocketTheme theme;
    private final Runnable onChanged;

    private final List<TextView> modeChips = new ArrayList<>();
    private final List<String> modeVals = new ArrayList<>();
    private final List<TextView> frameChips = new ArrayList<>();
    private final List<String> frameVals = new ArrayList<>();

    private String selectedMode;
    private String selectedFrame;
    private ImageView previewImage;
    private TextView statusLabel;
    private Bitmap previewBmp;

    LocketVipWidgetDialog(Activity activity, LocketTheme theme, Runnable onChanged) {
        super(activity, android.R.style.Theme_Translucent_NoTitleBar);
        this.hostActivity = activity;
        this.theme = theme;
        this.onChanged = onChanged;
        this.selectedMode = LocketPatchesSettings.getOptionString(LocketPatchOption.VIP_WIDGET_MODE);
        if (this.selectedMode == null || this.selectedMode.isEmpty()) {
            this.selectedMode = LocketVipWidgetEngine.MODE_OFF;
        }
        this.selectedFrame = LocketPatchesSettings.getOptionString(LocketPatchOption.VIP_WIDGET_FRAME);
        if (this.selectedFrame == null || this.selectedFrame.isEmpty()) {
            this.selectedFrame = LocketVipWidgetEngine.FRAME_NONE;
        }
        buildUi();
    }

    @Override
    protected void onStart() {
        super.onStart();
        LocketSheetComponents.configureEdgeToEdgeWindow(this, false);
    }

    @Override
    public void dismiss() {
        LocketPatchesEntry.unregisterDialog(this);
        super.dismiss();
        if (previewImage != null) {
            previewImage.setImageDrawable(null);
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
        LinearLayout tb = new LinearLayout(hostActivity);
        tb.setOrientation(LinearLayout.VERTICAL);
        TextView title = new TextView(hostActivity);
        title.setText(LocketI18n.tr("💛 Studio Widget VIP & Khung Viền", "💛 VIP Home Widget & Frame Studio"));
        title.setTextColor(LocketTheme.COLOR_WHITE);
        title.setTextSize(TypedValue.COMPLEX_UNIT_SP, 17);
        title.setTypeface(Typeface.DEFAULT_BOLD);
        tb.addView(title);
        statusLabel = new TextView(hostActivity);
        statusLabel.setTextColor(LocketTheme.COLOR_GOLD);
        statusLabel.setTextSize(TypedValue.COMPLEX_UNIT_SP, 12);
        tb.addView(statusLabel);
        header.addView(tb, new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));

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

        // Square Widget Live Preview
        previewImage = new ImageView(hostActivity);
        previewImage.setScaleType(ImageView.ScaleType.FIT_CENTER);
        LinearLayout.LayoutParams pvLp = new LinearLayout.LayoutParams(theme.dp(196), theme.dp(196));
        pvLp.gravity = Gravity.CENTER_HORIZONTAL;
        pvLp.bottomMargin = theme.dp(14);
        content.addView(previewImage, pvLp);

        addLabel(content, LocketI18n.tr("CHẾ ĐỘ NGUỒN ẢNH WIDGET", "WIDGET PHOTO SOURCE MODE"));
        addChipGrid(content, new String[][]{
                {LocketVipWidgetEngine.MODE_OFF, LocketI18n.tr("Tắt (Gốc)", "Off (Stock)")},
                {LocketVipWidgetEngine.MODE_VIP_LATEST, LocketI18n.tr("VIP Mới nhất", "VIP Latest")},
                {LocketVipWidgetEngine.MODE_VIP_SLIDESHOW, LocketI18n.tr("VIP Slideshow", "VIP Slideshow")},
                {LocketVipWidgetEngine.MODE_FAV_SLIDESHOW, LocketI18n.tr("Yêu thích ★", "Favorites ★")},
        }, true);

        addLabel(content, LocketI18n.tr("KHUNG VIỀN WIDGET ĐỘC QUYỀN", "DECORATIVE WIDGET FRAME"));
        addChipGrid(content, new String[][]{
                {LocketVipWidgetEngine.FRAME_NONE, LocketI18n.tr("Sạch tinh", "Clean")},
                {LocketVipWidgetEngine.FRAME_GOLD_GLOW, "Gold Glow"},
                {LocketVipWidgetEngine.FRAME_NEON_CYBER, "Neon Cyber"},
                {LocketVipWidgetEngine.FRAME_POLAROID, "Polaroid VIP"},
                {LocketVipWidgetEngine.FRAME_PASTEL_SAKURA, "Pastel Sakura"},
                {LocketVipWidgetEngine.FRAME_RETRO_VHS, "Retro Film"},
                {LocketVipWidgetEngine.FRAME_MINT_SKY, "Pastel Sky"},
                {LocketVipWidgetEngine.FRAME_Y2K_CHROME, "Y2K Chrome"},
                {LocketVipWidgetEngine.FRAME_STARRY_NIGHT, "Starry Night"},
                {LocketVipWidgetEngine.FRAME_FLORAL_ROSE, "Floral Rose"},
                {LocketVipWidgetEngine.FRAME_CHERRY, "Cherry Cream 🍒"},
                {LocketVipWidgetEngine.FRAME_HOLO, "Holo Prism 🌈"},
                {LocketVipWidgetEngine.FRAME_PEACH, "Peach Sorbet 🍑"},
                {LocketVipWidgetEngine.FRAME_BLUE_CLOUD, "Sky Cloud ☁️"},
                {LocketVipWidgetEngine.FRAME_DAILY_ROTATE, LocketI18n.tr("Xoay theo ngày 🎲", "Daily Auto 🎲")},
        }, false);

        TextView pushBtn = new TextView(hostActivity);
        pushBtn.setText(LocketI18n.tr("📲 Áp dụng & Đẩy lên Widget ngay", "📲 Apply & Push to Home Widget Now"));
        pushBtn.setGravity(Gravity.CENTER);
        pushBtn.setTextColor(0xFF14120B);
        pushBtn.setTextSize(TypedValue.COMPLEX_UNIT_SP, 14);
        pushBtn.setTypeface(Typeface.DEFAULT_BOLD);
        pushBtn.setPadding(theme.dp(14), theme.dp(13), theme.dp(14), theme.dp(13));
        GradientDrawable pbBg = new GradientDrawable();
        pbBg.setColor(LocketTheme.COLOR_GOLD);
        pbBg.setCornerRadius(theme.dp(14));
        pushBtn.setBackground(pbBg);
        pushBtn.setOnClickListener(v -> {
            LocketPatchesSettings.setOptionString(hostActivity, LocketPatchOption.VIP_WIDGET_MODE, selectedMode);
            LocketPatchesSettings.setOptionString(hostActivity, LocketPatchOption.VIP_WIDGET_FRAME, selectedFrame);
            LocketPatchesSettings.setEnabled(hostActivity, LocketPatchFeature.VIP_WIDGET_STUDIO, true);
            LocketCleanWidget.requestWidgetRefresh(hostActivity);
            if (onChanged != null) onChanged.run();
            Toast.makeText(hostActivity,
                    LocketI18n.tr("Đã gửi tín hiệu làm mới Widget màn hình chính!", "Home widget refresh triggered!"),
                    Toast.LENGTH_SHORT).show();
            dismiss();
        });
        LinearLayout.LayoutParams pLp = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        pLp.topMargin = theme.dp(8);
        content.addView(pushBtn, pLp);

        sheet.addView(scroll, new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));
        setContentView(backdrop);

        backdrop.setOnApplyWindowInsetsListener((v, insets) -> {
            int bottom = Build.VERSION.SDK_INT >= 30
                    ? insets.getInsets(WindowInsets.Type.navigationBars()).bottom
                    : insets.getSystemWindowInsetBottom();
            content.setPadding(theme.dp(18), theme.dp(4), theme.dp(18), Math.max(theme.dp(28), bottom + theme.dp(16)));
            return insets;
        });

        refreshUi();
    }

    private void addChipGrid(LinearLayout parent, String[][] pairs, boolean isMode) {
        for (int r = 0; r < pairs.length; r += 2) {
            LinearLayout row = new LinearLayout(hostActivity);
            row.setOrientation(LinearLayout.HORIZONTAL);
            LinearLayout.LayoutParams rlp = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
            rlp.bottomMargin = theme.dp(8);
            for (int c = 0; c < 2 && (r + c) < pairs.length; c++) {
                final String val = pairs[r + c][0];
                final String lbl = pairs[r + c][1];
                TextView chip = new TextView(hostActivity);
                chip.setText(lbl);
                chip.setGravity(Gravity.CENTER);
                chip.setTextSize(TypedValue.COMPLEX_UNIT_SP, 12.5f);
                chip.setTypeface(Typeface.DEFAULT_BOLD);
                chip.setPadding(theme.dp(10), theme.dp(10), theme.dp(10), theme.dp(10));
                chip.setSingleLine(true);
                chip.setOnClickListener(v -> {
                    if (isMode) {
                        selectedMode = val;
                    } else {
                        selectedFrame = val;
                    }
                    refreshUi();
                });
                LinearLayout.LayoutParams clp = new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f);
                if (c > 0) clp.leftMargin = theme.dp(8);
                row.addView(chip, clp);
                if (isMode) {
                    modeChips.add(chip);
                    modeVals.add(val);
                } else {
                    frameChips.add(chip);
                    frameVals.add(val);
                }
            }
            parent.addView(row, rlp);
        }
    }

    private void refreshUi() {
        for (int i = 0; i < modeChips.size(); i++) {
            styleChip(modeChips.get(i), modeVals.get(i).equals(selectedMode));
        }
        for (int i = 0; i < frameChips.size(); i++) {
            styleChip(frameChips.get(i), frameVals.get(i).equals(selectedFrame));
        }
        int avail = LocketVipWidgetEngine.countAvailablePhotos(hostActivity, selectedMode);
        statusLabel.setText(LocketI18n.tr(
                "Sẵn sàng: " + avail + " ảnh VIP / Yêu thích cục bộ",
                "Ready: " + avail + " local VIP / Favorite photo(s)"
        ));
        Bitmap next = LocketVipWidgetEngine.renderPreviewBitmap(hostActivity, selectedMode, selectedFrame, 420);
        previewBmp = next;
        previewImage.setImageBitmap(next);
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

    private void styleChip(TextView chip, boolean active) {
        GradientDrawable bg = new GradientDrawable();
        bg.setCornerRadius(theme.dp(12));
        bg.setColor(active ? 0x33FFB800 : 0xFF1F1E24);
        bg.setStroke(theme.dp(active ? 2 : 1), active ? LocketTheme.COLOR_GOLD : 0x26FFFFFF);
        chip.setBackground(bg);
        chip.setTextColor(active ? LocketTheme.COLOR_GOLD : LocketTheme.COLOR_WHITE);
    }
}
