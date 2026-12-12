/*
 * KazeXor Patches — Copyright (C) 2026 k4z3x0r (https://github.com/k4z3x0r/kazexor-patches)
 * SPDX-License-Identifier: GPL-3.0-or-later
 *
 * Subject to GPL-3.0 Section 7(b) & 7(c) additional terms in NOTICE:
 * Any redistribution, fork, or derivative work MUST preserve this notice
 * and visibly credit https://github.com/k4z3x0r/kazexor-patches.
 */
// extensions/locket/src/main/java/app/zaxor/extension/locket/LocketFontStudioDialog.java
// Java / Android API 26+ / Interactive Global App Font & Custom .TTF/.OTF Importer Studio

package app.zaxor.extension.locket;

import android.app.Activity;
import android.app.Dialog;
import android.content.Intent;
import android.database.Cursor;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.ColorDrawable;
import android.graphics.drawable.GradientDrawable;
import android.net.Uri;
import android.os.Build;
import android.provider.OpenableColumns;
import android.util.TypedValue;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.view.Window;
import android.view.WindowInsets;
import android.view.WindowInsetsController;
import android.view.WindowManager;
import android.widget.FrameLayout;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;
import android.widget.Toast;

import java.util.ArrayList;
import java.util.List;

/**
 * Interactive Studio for choosing Locket's global React Native + native Studio font family or
 * importing a custom {@code .ttf} / {@code .otf} typeface via Android 15-safe SAF.
 */
final class LocketFontStudioDialog extends Dialog {

    private final Activity hostActivity;
    private final LocketTheme theme;
    private final Runnable onChanged;

    private final List<TextView> presetChips = new ArrayList<>();
    private final List<String> presetValues = new ArrayList<>();
    private final List<TextView> scaleChips = new ArrayList<>();
    private static final int[] SCALE_OPTIONS = {85, 92, 100, 108, 115, 125};

    private String selectedPreset;
    private boolean boldWeight;
    private int selectedScalePct;

    private TextView previewHeadline;
    private TextView previewCaption;
    private TextView previewTime;
    private TextView customFileBadge;
    private TextView boldToggleChip;

    LocketFontStudioDialog(Activity activity, LocketTheme theme, Runnable onChanged) {
        super(activity, android.R.style.Theme_Translucent_NoTitleBar);
        this.hostActivity = activity;
        this.theme = theme;
        this.onChanged = onChanged;
        LocketCustomFontManager.init(activity);
        String cur = LocketPatchesSettings.getOptionString(LocketPatchOption.CUSTOM_FONT_PRESET);
        this.selectedPreset = (cur == null || cur.isEmpty()) ? LocketCustomFontManager.PRESET_SYSTEM : cur;
        this.boldWeight = LocketPatchesSettings.getOptionBoolean(LocketPatchOption.CUSTOM_FONT_WEIGHT_BOLD);
        int curScale = LocketPatchesSettings.getOptionInt(LocketPatchOption.CUSTOM_FONT_SCALE_PCT);
        this.selectedScalePct = (curScale >= 85 && curScale <= 125) ? curScale : 100;
        buildUi();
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
        TextView title = new TextView(hostActivity);
        title.setText(LocketI18n.tr("🔤 Studio Phông Chữ Toàn App", "🔤 Global App Font Studio"));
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

        // Live Typography Preview Card
        LinearLayout previewCard = new LinearLayout(hostActivity);
        previewCard.setOrientation(LinearLayout.VERTICAL);
        previewCard.setPadding(theme.dp(18), theme.dp(16), theme.dp(18), theme.dp(16));
        GradientDrawable pvBg = new GradientDrawable();
        pvBg.setColor(0xFF1F1E24);
        pvBg.setCornerRadius(theme.dp(18));
        pvBg.setStroke(theme.dp(1), 0x33FFB800);
        previewCard.setBackground(pvBg);

        previewHeadline = new TextView(hostActivity);
        previewHeadline.setText(LocketI18n.tr("Locket Gold • Khoảnh khắc hôm nay ✨", "Locket Gold • Today's Moment ✨"));
        previewHeadline.setTextColor(LocketTheme.COLOR_WHITE);
        previewHeadline.setTextSize(TypedValue.COMPLEX_UNIT_SP, 18);
        previewCard.addView(previewHeadline);

        previewCaption = new TextView(hostActivity);
        previewCaption.setText(LocketI18n.tr(
                "“Đi cà phê chiều nay không? Tiếng Việt dấu sắc huyền hỏi ngã nặng chuẩn nét!”",
                "“Coffee run at sunset? Crisp typography across Camera, History & Chat!”"
        ));
        previewCaption.setTextColor(LocketTheme.COLOR_WHITE_60);
        previewCaption.setTextSize(TypedValue.COMPLEX_UNIT_SP, 13.5f);
        previewCaption.setPadding(0, theme.dp(8), 0, theme.dp(8));
        previewCard.addView(previewCaption);

        previewTime = new TextView(hostActivity);
        previewTime.setText("20:45  •  12/06/2026  •  0123456789");
        previewTime.setTextColor(LocketAccentColorEngine.getActiveAccentArgb());
        previewTime.setTextSize(TypedValue.COMPLEX_UNIT_SP, 12);
        previewCard.addView(previewTime);

        LinearLayout.LayoutParams pvLp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        pvLp.bottomMargin = theme.dp(14);
        content.addView(previewCard, pvLp);

        // Built-in font grid (3 rows x 3 chips = Stock + 8 curated fonts)
        addLabel(content, LocketI18n.tr("PHÔNG CHỮ DỰNG SẴN (8 KIỂU + GỐC)", "CURATED FONT FAMILIES (8 STYLES + STOCK)"));
        String[][] presets = {
                {LocketCustomFontManager.PRESET_SYSTEM, LocketI18n.tr("Gốc Locket", "Stock")},
                {LocketCustomFontManager.PRESET_SERIF, "Serif"},
                {LocketCustomFontManager.PRESET_MONOSPACE, "Monospace"},
                {LocketCustomFontManager.PRESET_CONDENSED, "Condensed"},
                {LocketCustomFontManager.PRESET_CASUAL, "Casual"},
                {LocketCustomFontManager.PRESET_THIN, "Editorial"},
                {LocketCustomFontManager.PRESET_CURSIVE, "Cursive"},
                {LocketCustomFontManager.PRESET_SANS_LIGHT, "Light"},
                {LocketCustomFontManager.PRESET_SANS_BLACK, "Display"},
        };
        for (int rowIdx = 0; rowIdx < 3; rowIdx++) {
            LinearLayout row = new LinearLayout(hostActivity);
            row.setOrientation(LinearLayout.HORIZONTAL);
            for (int c = 0; c < 3; c++) {
                int idx = rowIdx * 3 + c;
                final String val = presets[idx][0];
                TextView chip = buildChip(presets[idx][1]);
                chip.setOnClickListener(v -> {
                    selectedPreset = val;
                    refreshUi();
                });
                LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f);
                if (c > 0) lp.leftMargin = theme.dp(8);
                row.addView(chip, lp);
                presetChips.add(chip);
                presetValues.add(val);
            }
            LinearLayout.LayoutParams rlp = new LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
            rlp.bottomMargin = theme.dp(8);
            content.addView(row, rlp);
        }

        // UI Font Scale row (85%..125%)
        addLabel(content, LocketI18n.tr("TỶ LỆ CỠ CHỮ GIAO DIỆN (85% – 125%)", "UI TEXT SIZE SCALE (85% – 125%)"));
        LinearLayout scaleRow = new LinearLayout(hostActivity);
        scaleRow.setOrientation(LinearLayout.HORIZONTAL);
        for (int i = 0; i < SCALE_OPTIONS.length; i++) {
            final int pct = SCALE_OPTIONS[i];
            TextView sc = buildChip(pct + "%");
            sc.setTextSize(TypedValue.COMPLEX_UNIT_SP, 11f);
            sc.setPadding(theme.dp(4), theme.dp(9), theme.dp(4), theme.dp(9));
            sc.setOnClickListener(v -> {
                selectedScalePct = pct;
                refreshUi();
            });
            LinearLayout.LayoutParams slp = new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f);
            if (i > 0) slp.leftMargin = theme.dp(5);
            scaleRow.addView(sc, slp);
            scaleChips.add(sc);
        }
        LinearLayout.LayoutParams scRowLp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        scRowLp.bottomMargin = theme.dp(10);
        content.addView(scaleRow, scRowLp);

        // Custom .TTF / .OTF row + Bold weight toggle
        addLabel(content, LocketI18n.tr("PHÔNG TÙY CHỈNH (.TTF / .OTF) & ĐỘ ĐẬM", "CUSTOM FONT FILE & WEIGHT"));
        LinearLayout extraRow = new LinearLayout(hostActivity);
        extraRow.setOrientation(LinearLayout.HORIZONTAL);

        TextView importBtn = buildChip(LocketI18n.tr("📂 Nạp file .TTF / .OTF", "📂 Import .TTF / .OTF"));
        styleChip(importBtn, false);
        importBtn.setOnClickListener(v -> launchFontPicker());
        extraRow.addView(importBtn, new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1.3f));

        boldToggleChip = buildChip(LocketI18n.tr("B Đậm hơn", "B Bold Weight"));
        boldToggleChip.setOnClickListener(v -> {
            boldWeight = !boldWeight;
            refreshUi();
        });
        LinearLayout.LayoutParams bLp = new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f);
        bLp.leftMargin = theme.dp(8);
        extraRow.addView(boldToggleChip, bLp);

        LinearLayout.LayoutParams exLp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        exLp.bottomMargin = theme.dp(6);
        content.addView(extraRow, exLp);

        customFileBadge = new TextView(hostActivity);
        customFileBadge.setTextColor(LocketTheme.COLOR_WHITE_60);
        customFileBadge.setTextSize(TypedValue.COMPLEX_UNIT_SP, 12);
        customFileBadge.setPadding(theme.dp(4), theme.dp(2), theme.dp(4), theme.dp(12));
        customFileBadge.setOnClickListener(v -> {
            if (LocketCustomFontManager.hasImportedCustomFont(hostActivity)) {
                selectedPreset = LocketCustomFontManager.PRESET_CUSTOM_FILE;
                refreshUi();
            }
        });
        content.addView(customFileBadge);

        // Save button
        TextView saveBtn = new TextView(hostActivity);
        saveBtn.setText(LocketI18n.tr("💾 Áp dụng phông & cỡ chữ trực tiếp", "💾 Apply Font & Scale Live"));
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
            LocketPatchesSettings.setOptionString(hostActivity, LocketPatchOption.CUSTOM_FONT_PRESET, selectedPreset);
            LocketPatchesSettings.setOptionBoolean(hostActivity, LocketPatchOption.CUSTOM_FONT_WEIGHT_BOLD, boldWeight);
            LocketPatchesSettings.setOptionInt(hostActivity, LocketPatchOption.CUSTOM_FONT_SCALE_PCT, selectedScalePct);
            LocketPatchesSettings.setEnabled(hostActivity, LocketPatchFeature.CUSTOM_APP_FONT, true);
            LocketCustomFontManager.invalidateCache();
            LocketComposeThemeEngine.refreshLiveHostUi(hostActivity);
            LocketPatchesLogger.info("CustomFont", "Saved font preset=" + selectedPreset + " bold=" + boldWeight + " scale=" + selectedScalePct + "%");
            if (onChanged != null) onChanged.run();
            Toast.makeText(hostActivity,
                    LocketI18n.tr("Đã áp dụng phông chữ & cỡ chữ " + selectedScalePct + "% trực tiếp lên Locket!",
                            "Applied live font & " + selectedScalePct + "% scale across Locket UI!"),
                    Toast.LENGTH_SHORT).show();
            dismiss();
        });
        content.addView(saveBtn);

        sheet.addView(scroll, new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));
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

    private void launchFontPicker() {
        Intent intent = new Intent(Intent.ACTION_OPEN_DOCUMENT);
        intent.addCategory(Intent.CATEGORY_OPENABLE);
        intent.setType("*/*");
        intent.addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION);
        LocketResultActivity.launch(hostActivity, intent, (resultCode, data) -> {
            if (resultCode != Activity.RESULT_OK || data == null || data.getData() == null) {
                return;
            }
            Uri uri = data.getData();
            String name = queryDisplayName(uri);
            boolean ok = LocketCustomFontManager.importCustomFontFromUri(hostActivity, uri, name);
            if (ok) {
                selectedPreset = LocketCustomFontManager.PRESET_CUSTOM_FILE;
                refreshUi();
                if (onChanged != null) onChanged.run();
                Toast.makeText(hostActivity,
                        LocketI18n.tr("Đã nạp phông tùy chỉnh: " + LocketCustomFontManager.getImportedFontLabel(),
                                "Imported custom font: " + LocketCustomFontManager.getImportedFontLabel()),
                        Toast.LENGTH_SHORT).show();
            } else {
                Toast.makeText(hostActivity,
                        LocketI18n.tr("File không phải định dạng phông .ttf / .otf hợp lệ!",
                                "Selected file is not a valid .ttf / .otf font!"),
                        Toast.LENGTH_LONG).show();
            }
        });
    }

    private String queryDisplayName(Uri uri) {
        try (Cursor c = hostActivity.getContentResolver().query(uri, new String[]{OpenableColumns.DISPLAY_NAME}, null, null, null)) {
            if (c != null && c.moveToFirst()) {
                return c.getString(0);
            }
        } catch (Throwable ignored) {
        }
        return "custom_font.ttf";
    }

    private void refreshUi() {
        for (int i = 0; i < presetChips.size(); i++) {
            styleChip(presetChips.get(i), presetValues.get(i).equals(selectedPreset));
        }
        for (int i = 0; i < scaleChips.size(); i++) {
            styleChip(scaleChips.get(i), SCALE_OPTIONS[i] == selectedScalePct);
        }
        styleChip(boldToggleChip, boldWeight);

        boolean hasCustom = LocketCustomFontManager.hasImportedCustomFont(hostActivity);
        if (hasCustom) {
            boolean activeCustom = LocketCustomFontManager.PRESET_CUSTOM_FILE.equals(selectedPreset);
            customFileBadge.setText(LocketI18n.tr(
                    (activeCustom ? "● Đang dùng file: " : "○ Đã lưu sẵn file: ") + LocketCustomFontManager.getImportedFontLabel() + " (chạm để chọn)",
                    (activeCustom ? "● Active custom file: " : "○ Saved custom file: ") + LocketCustomFontManager.getImportedFontLabel() + " (tap to select)"
            ));
            customFileBadge.setTextColor(activeCustom ? LocketTheme.COLOR_GOLD : LocketTheme.COLOR_WHITE_60);
        } else {
            customFileBadge.setText(LocketI18n.tr(
                    "Chưa nạp file .ttf / .otf nào — chọn phông dựng sẵn ở trên hoặc bấm Nạp file",
                    "No custom .ttf / .otf imported yet — pick a preset above or tap Import"
            ));
            customFileBadge.setTextColor(LocketTheme.COLOR_WHITE_50);
        }

        Typeface boldTf = LocketCustomFontManager.buildTypefaceForPreset(selectedPreset, Typeface.BOLD);
        Typeface normTf = LocketCustomFontManager.buildTypefaceForPreset(
                selectedPreset, boldWeight ? Typeface.BOLD : Typeface.NORMAL);
        float scale = LocketCustomFontManager.normalizeFontScaleFactor(selectedScalePct);
        previewHeadline.setTypeface(boldTf != null ? boldTf : theme.fontBold);
        previewHeadline.setTextSize(TypedValue.COMPLEX_UNIT_SP, 18f * scale);
        previewCaption.setTypeface(normTf != null ? normTf : theme.fontMedium);
        previewCaption.setTextSize(TypedValue.COMPLEX_UNIT_SP, 13.5f * scale);
        previewTime.setTypeface(boldTf != null ? boldTf : theme.fontSemibold);
        previewTime.setTextSize(TypedValue.COMPLEX_UNIT_SP, 12f * scale);
    }

    private void addLabel(LinearLayout parent, String text) {
        TextView tv = new TextView(hostActivity);
        tv.setText(text);
        tv.setTextColor(LocketTheme.COLOR_WHITE_50);
        tv.setTextSize(TypedValue.COMPLEX_UNIT_SP, 11);
        tv.setTypeface(Typeface.DEFAULT_BOLD);
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        lp.topMargin = theme.dp(4);
        lp.bottomMargin = theme.dp(6);
        parent.addView(tv, lp);
    }

    private TextView buildChip(String text) {
        TextView tv = new TextView(hostActivity);
        tv.setText(text);
        tv.setGravity(Gravity.CENTER);
        tv.setTextSize(TypedValue.COMPLEX_UNIT_SP, 12);
        tv.setTypeface(Typeface.DEFAULT_BOLD);
        tv.setPadding(theme.dp(8), theme.dp(10), theme.dp(8), theme.dp(10));
        tv.setSingleLine(true);
        return tv;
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
