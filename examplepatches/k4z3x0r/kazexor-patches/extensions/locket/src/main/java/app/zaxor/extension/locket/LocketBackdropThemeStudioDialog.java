/*
 * KazeXor Patches — Copyright (C) 2026 k4z3x0r (https://github.com/k4z3x0r/kazexor-patches)
 * SPDX-License-Identifier: GPL-3.0-or-later
 *
 * Subject to GPL-3.0 Section 7(b) & 7(c) additional terms in NOTICE:
 * Any redistribution, fork, or derivative work MUST preserve this notice
 * and visibly credit https://github.com/k4z3x0r/kazexor-patches.
 */
// extensions/locket/src/main/java/app/zaxor/extension/locket/LocketBackdropThemeStudioDialog.java
// Java / Android API 26+ / Interactive Compose Theme, Card Surface Style, Custom Hex & 1-Tap Lookbook Studio

package app.zaxor.extension.locket;

import android.app.Activity;
import android.app.Dialog;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.os.Build;
import android.text.InputType;
import android.util.TypedValue;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.view.WindowInsets;
import android.widget.EditText;
import android.widget.FrameLayout;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;
import android.widget.Toast;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

/**
 * Interactive Native Compose Theme &amp; Surface Studio for Locket 2.2.3+ (and RN 1.247.3):
 * <ul>
 *   <li>6 1-Tap Lookbook Theme Combos (Backdrop + Surface Style + Gold Accent in one tap).</li>
 *   <li>10 Curated Dark Backdrops + Custom {@code #RRGGBB} Hex picker.</li>
 *   <li>5 Card / Sheet / Chat-Bubble Elevation Styles (Auto, Flat OLED, Accent Tinted, Frosted Glass, High Contrast).</li>
 *   <li>Instant live Compose repaint with zero restart.</li>
 * </ul>
 */
final class LocketBackdropThemeStudioDialog extends Dialog {

    private static final String[][] PRESETS = {
            {LocketBackdropTheme.PRESET_AMOLED_BLACK, "AMOLED", "AMOLED", "#000000"},
            {LocketBackdropTheme.PRESET_MIDNIGHT_NAVY, "Midnight", "Midnight", "#070D19"},
            {LocketBackdropTheme.PRESET_OBSIDIAN_GRAY, "Obsidian", "Obsidian", "#111216"},
            {LocketBackdropTheme.PRESET_ROSE_NOIR, "Hồng Đêm", "Rose Noir", "#170910"},
            {LocketBackdropTheme.PRESET_EMERALD_NIGHT, "Ngọc Lục", "Emerald", "#07140E"},
            {LocketBackdropTheme.PRESET_WARM_ESPRESSO, "Cà Phê", "Espresso", "#160F0A"},
            {LocketBackdropTheme.PRESET_ROYAL_INDIGO, "Chàm Đêm", "Indigo", "#0E0A1D"},
            {LocketBackdropTheme.PRESET_CYBER_VIOLET, "Tím Cyber", "Cyber Violet", "#120822"},
            {LocketBackdropTheme.PRESET_CHERRY_VELVET, "Nhung Đỏ", "Cherry", "#1A080D"},
            {LocketBackdropTheme.PRESET_DEEP_TEAL, "Xanh Biển", "Deep Teal", "#061518"},
    };

    private static final String[][] SURFACES = {
            {LocketComposeThemeEngine.SURFACE_AUTO, "Tự động", "Auto"},
            {LocketComposeThemeEngine.SURFACE_FLAT_OLED, "Phẳng OLED", "Flat OLED"},
            {LocketComposeThemeEngine.SURFACE_ACCENT_TINTED, "Ánh Điểm Nhấn", "Accent Tint"},
            {LocketComposeThemeEngine.SURFACE_FROSTED_GLASS, "Kính Mờ", "Frosted"},
            {LocketComposeThemeEngine.SURFACE_HIGH_CONTRAST, "Tương Phản", "Contrast"},
    };

    private static final String[][] LOOKBOOK_COMBOS = {
            {"Đen OLED + Gold", "OLED + Gold", LocketBackdropTheme.PRESET_AMOLED_BLACK, LocketComposeThemeEngine.SURFACE_FLAT_OLED, LocketAccentColorEngine.HEX_LOCKET_GOLD},
            {"Cyber Cyan", "Cyber Cyan", LocketBackdropTheme.PRESET_MIDNIGHT_NAVY, LocketComposeThemeEngine.SURFACE_ACCENT_TINTED, LocketAccentColorEngine.HEX_CYBER_CYAN},
            {"Sakura Nhung", "Sakura Noir", LocketBackdropTheme.PRESET_ROSE_NOIR, LocketComposeThemeEngine.SURFACE_ACCENT_TINTED, LocketAccentColorEngine.HEX_SAKURA_BLUSH},
            {"Ngọc Matrix", "Emerald Matrix", LocketBackdropTheme.PRESET_EMERALD_NIGHT, LocketComposeThemeEngine.SURFACE_ACCENT_TINTED, LocketAccentColorEngine.HEX_MINT_AURORA},
            {"Tím Lavender", "Royal Violet", LocketBackdropTheme.PRESET_CYBER_VIOLET, LocketComposeThemeEngine.SURFACE_FROSTED_GLASS, LocketAccentColorEngine.HEX_ELECTRIC_VIOLET},
            {"Tối Giản Trắng", "Minimal Pearl", LocketBackdropTheme.PRESET_AMOLED_BLACK, LocketComposeThemeEngine.SURFACE_HIGH_CONTRAST, LocketAccentColorEngine.HEX_PEARL_WHITE},
    };

    private final Activity hostActivity;
    private final LocketTheme theme;
    private final Runnable onChanged;

    private final List<LinearLayout> presetTiles = new ArrayList<>();
    private final List<TextView> surfaceChips = new ArrayList<>();

    private String selectedPreset;
    private String selectedSurface;
    private String customHex;

    private LinearLayout previewCanvas;
    private LinearLayout previewBubbleCard;
    private TextView previewTitle;
    private TextView previewSub;
    private EditText hexInput;

    LocketBackdropThemeStudioDialog(Activity activity, LocketTheme theme, Runnable onChanged) {
        super(activity, android.R.style.Theme_Translucent_NoTitleBar);
        this.hostActivity = activity;
        this.theme = theme;
        this.onChanged = onChanged;
        this.selectedPreset = LocketBackdropTheme.normalizePreset(
                LocketPatchesSettings.getOptionString(LocketPatchOption.BACKDROP_THEME_PRESET));
        this.selectedSurface = LocketComposeThemeEngine.normalizeSurfaceStyle(
                LocketPatchesSettings.getOptionString(LocketPatchOption.BACKDROP_SURFACE_STYLE));
        this.customHex = LocketBackdropTheme.getCustomBackdropHex();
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
        boolean isVi = LocketI18n.isVietnamese();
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
        title.setText(LocketI18n.tr("🌌 Studio Giao Diện AMOLED & Thẻ", "🌌 AMOLED Theme & Surface Studio"));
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

        // Live preview mock screen
        previewCanvas = new LinearLayout(hostActivity);
        previewCanvas.setOrientation(LinearLayout.VERTICAL);
        previewCanvas.setPadding(theme.dp(14), theme.dp(14), theme.dp(14), theme.dp(14));

        previewBubbleCard = new LinearLayout(hostActivity);
        previewBubbleCard.setOrientation(LinearLayout.VERTICAL);
        previewBubbleCard.setPadding(theme.dp(14), theme.dp(12), theme.dp(14), theme.dp(12));

        previewTitle = new TextView(hostActivity);
        previewTitle.setTextColor(LocketTheme.COLOR_WHITE);
        previewTitle.setTextSize(TypedValue.COMPLEX_UNIT_SP, 14);
        previewTitle.setTypeface(Typeface.DEFAULT_BOLD);
        previewBubbleCard.addView(previewTitle);

        previewSub = new TextView(hostActivity);
        previewSub.setTextColor(LocketTheme.COLOR_WHITE_60);
        previewSub.setTextSize(TypedValue.COMPLEX_UNIT_SP, 12);
        previewSub.setPadding(0, theme.dp(4), 0, 0);
        previewBubbleCard.addView(previewSub);

        previewCanvas.addView(previewBubbleCard, new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));
        LinearLayout.LayoutParams pvLp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        pvLp.bottomMargin = theme.dp(14);
        content.addView(previewCanvas, pvLp);

        // 1-Tap Lookbook Combos (Backdrop + Surface + Accent in 1 click)
        addLabel(content, LocketI18n.tr("⚡ BỘ GIAO DIỆN 1 CHẠM (NỀN + THẺ + MÀU NHẤN)", "⚡ 1-TAP THEME COMBOS (BACKDROP + SURFACE + ACCENT)"));
        for (int rIdx = 0; rIdx < 2; rIdx++) {
            LinearLayout row = new LinearLayout(hostActivity);
            row.setOrientation(LinearLayout.HORIZONTAL);
            for (int c = 0; c < 3; c++) {
                final String[] combo = LOOKBOOK_COMBOS[rIdx * 3 + c];
                TextView chip = new TextView(hostActivity);
                chip.setText(isVi ? combo[0] : combo[1]);
                chip.setGravity(Gravity.CENTER);
                chip.setTextColor(LocketTheme.COLOR_WHITE);
                chip.setTextSize(TypedValue.COMPLEX_UNIT_SP, 11.5f);
                chip.setTypeface(Typeface.DEFAULT_BOLD);
                chip.setPadding(theme.dp(8), theme.dp(9), theme.dp(8), theme.dp(9));
                GradientDrawable cBg = new GradientDrawable();
                cBg.setCornerRadius(theme.dp(12));
                cBg.setColor(LocketBackdropTheme.resolveOpaqueColor(combo[2]));
                cBg.setStroke(theme.dp(1), LocketAccentColorEngine.parseHexArgb(combo[4], LocketTheme.COLOR_GOLD));
                chip.setBackground(cBg);
                chip.setOnClickListener(v -> applyComboImmediately(combo));
                LinearLayout.LayoutParams clp = new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f);
                if (c > 0) clp.leftMargin = theme.dp(6);
                row.addView(chip, clp);
            }
            LinearLayout.LayoutParams rlp = new LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
            rlp.bottomMargin = theme.dp(8);
            content.addView(row, rlp);
        }

        // 2x5 Dark Backdrop Swatch Grid
        addLabel(content, LocketI18n.tr("CHỌN 10 NỀN TỐI AMOLED & MÀU ĐÊM", "PICK 10 AMOLED & DARK BACKDROPS"));
        for (int rIdx = 0; rIdx < 2; rIdx++) {
            LinearLayout row = new LinearLayout(hostActivity);
            row.setOrientation(LinearLayout.HORIZONTAL);
            for (int c = 0; c < 5; c++) {
                final String[] item = PRESETS[rIdx * 5 + c];
                LinearLayout tile = new LinearLayout(hostActivity);
                tile.setOrientation(LinearLayout.VERTICAL);
                tile.setGravity(Gravity.CENTER_HORIZONTAL);
                tile.setPadding(theme.dp(4), theme.dp(8), theme.dp(4), theme.dp(8));

                View dot = new View(hostActivity);
                GradientDrawable dBg = new GradientDrawable();
                dBg.setShape(GradientDrawable.OVAL);
                dBg.setColor(LocketAccentColorEngine.parseHexArgb(item[3], 0xFF000000));
                dBg.setStroke(theme.dp(2), 0x66FFFFFF);
                dot.setBackground(dBg);
                LinearLayout.LayoutParams dLp = new LinearLayout.LayoutParams(theme.dp(28), theme.dp(28));
                dLp.bottomMargin = theme.dp(5);
                tile.addView(dot, dLp);

                TextView nm = new TextView(hostActivity);
                nm.setText(isVi ? item[1] : item[2]);
                nm.setTextColor(LocketTheme.COLOR_WHITE);
                nm.setTextSize(TypedValue.COMPLEX_UNIT_SP, 9.5f);
                nm.setGravity(Gravity.CENTER);
                nm.setSingleLine(true);
                tile.addView(nm);

                tile.setOnClickListener(v -> {
                    selectedPreset = item[0];
                    refreshPreview();
                });
                LinearLayout.LayoutParams tLp = new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f);
                if (c > 0) tLp.leftMargin = theme.dp(5);
                row.addView(tile, tLp);
                presetTiles.add(tile);
            }
            LinearLayout.LayoutParams rlp = new LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
            rlp.bottomMargin = theme.dp(8);
            content.addView(row, rlp);
        }

        // Custom #RRGGBB backdrop hex row
        addLabel(content, LocketI18n.tr("HOẶC NHẬP MÃ MÀU NỀN TỰ DO (#RRGGBB)", "OR CUSTOM BACKDROP HEX (#RRGGBB)"));
        LinearLayout hexRow = new LinearLayout(hostActivity);
        hexRow.setOrientation(LinearLayout.HORIZONTAL);
        hexRow.setGravity(Gravity.CENTER_VERTICAL);
        hexInput = new EditText(hostActivity);
        hexInput.setHint("#0A0614");
        hexInput.setText(customHex);
        hexInput.setSingleLine(true);
        hexInput.setInputType(InputType.TYPE_CLASS_TEXT | InputType.TYPE_TEXT_FLAG_CAP_CHARACTERS);
        hexInput.setTextColor(LocketTheme.COLOR_WHITE);
        hexInput.setHintTextColor(LocketTheme.COLOR_WHITE_50);
        hexInput.setTextSize(TypedValue.COMPLEX_UNIT_SP, 13);
        hexInput.setPadding(theme.dp(12), theme.dp(10), theme.dp(12), theme.dp(10));
        GradientDrawable inBg = new GradientDrawable();
        inBg.setColor(0xFF1F1E24);
        inBg.setCornerRadius(theme.dp(12));
        inBg.setStroke(theme.dp(1), 0x33FFFFFF);
        hexInput.setBackground(inBg);
        hexRow.addView(hexInput, new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));

        TextView useHexBtn = new TextView(hostActivity);
        useHexBtn.setText(LocketI18n.tr("Dùng mã này", "Use Hex"));
        useHexBtn.setTextColor(0xFF14120B);
        useHexBtn.setTextSize(TypedValue.COMPLEX_UNIT_SP, 12);
        useHexBtn.setTypeface(Typeface.DEFAULT_BOLD);
        useHexBtn.setPadding(theme.dp(14), theme.dp(11), theme.dp(14), theme.dp(11));
        GradientDrawable uhBg = new GradientDrawable();
        uhBg.setColor(LocketAccentColorEngine.getActiveAccentArgb());
        uhBg.setCornerRadius(theme.dp(12));
        useHexBtn.setBackground(uhBg);
        useHexBtn.setOnClickListener(v -> {
            String raw = hexInput.getText() != null ? hexInput.getText().toString().trim() : "";
            String parsed = LocketAccentColorEngine.normalizeValidHexOrNull(raw);
            if (parsed == null) {
                Toast.makeText(hostActivity,
                        LocketI18n.tr("Mã màu không hợp lệ! Ví dụ đúng: #090612", "Invalid hex! Example: #090612"),
                        Toast.LENGTH_SHORT).show();
                return;
            }
            customHex = parsed;
            selectedPreset = LocketBackdropTheme.PRESET_CUSTOM_HEX;
            refreshPreview();
        });
        LinearLayout.LayoutParams uLp = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        uLp.leftMargin = theme.dp(8);
        hexRow.addView(useHexBtn, uLp);
        LinearLayout.LayoutParams hrLp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        hrLp.bottomMargin = theme.dp(12);
        content.addView(hexRow, hrLp);

        // Card / Sheet / Chat Bubble Elevation Style
        addLabel(content, LocketI18n.tr("PHONG CÁCH THẺ, THANH & BONG BÓNG CHAT", "CARD, SHEET & CHAT BUBBLE SURFACE STYLE"));
        LinearLayout surfRow1 = new LinearLayout(hostActivity);
        surfRow1.setOrientation(LinearLayout.HORIZONTAL);
        LinearLayout surfRow2 = new LinearLayout(hostActivity);
        surfRow2.setOrientation(LinearLayout.HORIZONTAL);
        for (int i = 0; i < SURFACES.length; i++) {
            final String[] s = SURFACES[i];
            TextView chip = new TextView(hostActivity);
            chip.setText(isVi ? s[1] : s[2]);
            chip.setGravity(Gravity.CENTER);
            chip.setTextSize(TypedValue.COMPLEX_UNIT_SP, 12);
            chip.setTypeface(Typeface.DEFAULT_BOLD);
            chip.setPadding(theme.dp(8), theme.dp(10), theme.dp(8), theme.dp(10));
            chip.setOnClickListener(v -> {
                selectedSurface = s[0];
                refreshPreview();
            });
            LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f);
            if (i < 3) {
                if (i > 0) lp.leftMargin = theme.dp(6);
                surfRow1.addView(chip, lp);
            } else {
                if (i > 3) lp.leftMargin = theme.dp(6);
                surfRow2.addView(chip, lp);
            }
            surfaceChips.add(chip);
        }
        LinearLayout.LayoutParams s1Lp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        s1Lp.bottomMargin = theme.dp(6);
        content.addView(surfRow1, s1Lp);
        LinearLayout.LayoutParams s2Lp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        s2Lp.bottomMargin = theme.dp(14);
        content.addView(surfRow2, s2Lp);

        // Apply Live button
        TextView saveBtn = new TextView(hostActivity);
        saveBtn.setText(LocketI18n.tr("✨ Áp dụng giao diện trực tiếp (0 cần khởi động lại)", "✨ Apply Theme Live (Zero Restart)"));
        saveBtn.setGravity(Gravity.CENTER);
        saveBtn.setTextColor(0xFF14120B);
        saveBtn.setTextSize(TypedValue.COMPLEX_UNIT_SP, 14);
        saveBtn.setTypeface(Typeface.DEFAULT_BOLD);
        saveBtn.setPadding(theme.dp(14), theme.dp(13), theme.dp(14), theme.dp(13));
        GradientDrawable sbBg = new GradientDrawable();
        sbBg.setColor(LocketAccentColorEngine.getActiveAccentArgb());
        sbBg.setCornerRadius(theme.dp(14));
        saveBtn.setBackground(sbBg);
        saveBtn.setOnClickListener(v -> {
            if (LocketBackdropTheme.PRESET_CUSTOM_HEX.equals(selectedPreset)) {
                LocketBackdropTheme.setCustomBackdropHex(hostActivity, customHex);
            }
            LocketPatchesSettings.setOptionString(hostActivity, LocketPatchOption.BACKDROP_THEME_PRESET, selectedPreset);
            LocketPatchesSettings.setOptionString(hostActivity, LocketPatchOption.BACKDROP_SURFACE_STYLE, selectedSurface);
            LocketPatchesSettings.setEnabled(hostActivity, LocketPatchFeature.AMOLED_BACKDROP_THEME, true);
            LocketBackdropTheme.refreshAttachedViews();
            LocketComposeThemeEngine.refreshLiveHostUi(hostActivity);
            if (onChanged != null) onChanged.run();
            Toast.makeText(hostActivity,
                    LocketI18n.tr("Đã áp dụng giao diện mới trực tiếp lên Locket!", "Applied live theme across Locket UI!"),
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
        refreshPreview();
    }

    private void applyComboImmediately(String[] combo) {
        selectedPreset = combo[2];
        selectedSurface = combo[3];
        LocketPatchesSettings.setOptionString(hostActivity, LocketPatchOption.BACKDROP_THEME_PRESET, combo[2]);
        LocketPatchesSettings.setOptionString(hostActivity, LocketPatchOption.BACKDROP_SURFACE_STYLE, combo[3]);
        LocketPatchesSettings.setEnabled(hostActivity, LocketPatchFeature.AMOLED_BACKDROP_THEME, true);
        if (LocketPatchesSettings.isApplied(LocketPatchFeature.CUSTOM_GOLD_COLOR)) {
            LocketPatchesSettings.setOptionString(hostActivity, LocketPatchOption.GOLD_ACCENT_COLOR, combo[4]);
            LocketPatchesSettings.setEnabled(hostActivity, LocketPatchFeature.CUSTOM_GOLD_COLOR, true);
        }
        LocketBackdropTheme.refreshAttachedViews();
        LocketComposeThemeEngine.refreshLiveHostUi(hostActivity);
        if (onChanged != null) onChanged.run();
        Toast.makeText(hostActivity,
                LocketI18n.tr("Đã kích hoạt bộ giao diện: " + combo[0], "Activated theme combo: " + combo[1]),
                Toast.LENGTH_SHORT).show();
        dismiss();
    }

    private void addLabel(LinearLayout parent, String text) {
        TextView tv = new TextView(hostActivity);
        tv.setText(text);
        tv.setTextColor(LocketTheme.COLOR_WHITE_50);
        tv.setTextSize(TypedValue.COMPLEX_UNIT_SP, 11);
        tv.setTypeface(Typeface.DEFAULT_BOLD);
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        lp.bottomMargin = theme.dp(7);
        parent.addView(tv, lp);
    }

    private void refreshPreview() {
        int bgArgb = LocketBackdropTheme.PRESET_CUSTOM_HEX.equals(selectedPreset)
                ? LocketAccentColorEngine.parseHexArgb(customHex, 0xFF000000)
                : LocketBackdropTheme.resolveOpaqueColor(selectedPreset);
        int accentArgb = LocketAccentColorEngine.getActiveAccentArgb();
        int cardRgb = LocketComposeThemeEngine.computeElevatedSurfaceRgb(
                bgArgb, selectedSurface, LocketAccentColorEngine.isCustomAccentActive(), accentArgb, 0x242424);

        GradientDrawable canvasBg = new GradientDrawable();
        canvasBg.setColor(bgArgb);
        canvasBg.setCornerRadius(theme.dp(18));
        canvasBg.setStroke(theme.dp(1), 0x33FFFFFF);
        previewCanvas.setBackground(canvasBg);

        GradientDrawable cardBg = new GradientDrawable();
        cardBg.setColor(0xFF000000 | cardRgb);
        cardBg.setCornerRadius(theme.dp(14));
        cardBg.setStroke(theme.dp(1), LocketAccentColorEngine.withAlpha(accentArgb, 0x66));
        previewBubbleCard.setBackground(cardBg);

        String bgHex = String.format(Locale.US, "#%06X", bgArgb & 0x00FFFFFF);
        String cardHex = String.format(Locale.US, "#%06X", cardRgb & 0x00FFFFFF);
        previewTitle.setText(LocketI18n.tr("Nền " + bgHex + "  •  Thẻ/Chat " + cardHex,
                "Backdrop " + bgHex + "  •  Card/Chat " + cardHex));
        previewSub.setText(LocketI18n.tr(
                "Áp dụng trực tiếp cho Jetpack Compose 2.2.3+ — giữ nguyên màu ảnh & camera 100%",
                "Live Jetpack Compose 2.2.3+ tint — preserves photos & camera preview 100%"
        ));

        for (int i = 0; i < presetTiles.size(); i++) {
            boolean sel = PRESETS[i][0].equals(selectedPreset);
            GradientDrawable tBg = new GradientDrawable();
            tBg.setCornerRadius(theme.dp(12));
            tBg.setColor(sel ? 0x26FFFFFF : 0xFF1F1E24);
            tBg.setStroke(theme.dp(sel ? 2 : 1), sel ? accentArgb : 0x22FFFFFF);
            presetTiles.get(i).setBackground(tBg);
        }
        for (int i = 0; i < surfaceChips.size(); i++) {
            boolean sel = SURFACES[i][0].equals(selectedSurface);
            TextView chip = surfaceChips.get(i);
            GradientDrawable cBg = new GradientDrawable();
            cBg.setCornerRadius(theme.dp(12));
            cBg.setColor(sel ? LocketAccentColorEngine.withAlpha(accentArgb, 0x30) : 0xFF1F1E24);
            cBg.setStroke(theme.dp(sel ? 2 : 1), sel ? accentArgb : 0x22FFFFFF);
            chip.setBackground(cBg);
            chip.setTextColor(sel ? accentArgb : LocketTheme.COLOR_WHITE_60);
        }
    }
}
