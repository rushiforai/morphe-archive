/*
 * KazeXor Patches — Copyright (C) 2026 k4z3x0r (https://github.com/k4z3x0r/kazexor-patches)
 * SPDX-License-Identifier: GPL-3.0-or-later
 *
 * Subject to GPL-3.0 Section 7(b) & 7(c) additional terms in NOTICE:
 * Any redistribution, fork, or derivative work MUST preserve this notice
 * and visibly credit https://github.com/k4z3x0r/kazexor-patches.
 */
// extensions/locket/src/main/java/app/zaxor/extension/locket/LocketAccentColorStudioDialog.java
// Java / Android API 26+ / Interactive Gold Theme & Live Native Accent Color Palette Studio

package app.zaxor.extension.locket;

import android.app.Activity;
import android.app.Dialog;
import android.graphics.Color;
import android.graphics.Typeface;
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

import java.util.ArrayList;
import java.util.List;

/**
 * Interactive palette studio showcasing all 8 curated Locket Gold & Accent colors with live preview
 * of avatar ring, badge pill, and VIP Widget glow tint.
 */
final class LocketAccentColorStudioDialog extends Dialog {

    private final Activity hostActivity;
    private final LocketTheme theme;
    private final Runnable onChanged;

    private final List<LinearLayout> swatchTiles = new ArrayList<>();
    private String selectedHex;

    private FrameLayout previewAvatarRing;
    private TextView previewBadgePill;
    private TextView previewColorMeta;
    private EditText customHexInput;
    private TextView saveBtn;

    LocketAccentColorStudioDialog(Activity activity, LocketTheme theme, Runnable onChanged) {
        super(activity, android.R.style.Theme_Translucent_NoTitleBar);
        this.hostActivity = activity;
        this.theme = theme;
        this.onChanged = onChanged;
        this.selectedHex = LocketAccentColorEngine.normalizeHex(
                LocketPatchesSettings.getOptionString(LocketPatchOption.GOLD_ACCENT_COLOR));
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
        title.setText(LocketI18n.tr("🎨 Bảng Màu Gold & Điểm Nhấn", "🎨 Gold Theme & Accent Studio"));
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

        // Live Gold Ring + Badge preview card
        LinearLayout previewBox = new LinearLayout(hostActivity);
        previewBox.setOrientation(LinearLayout.HORIZONTAL);
        previewBox.setGravity(Gravity.CENTER_VERTICAL);
        previewBox.setPadding(theme.dp(18), theme.dp(16), theme.dp(18), theme.dp(16));
        GradientDrawable pbBg = new GradientDrawable();
        pbBg.setColor(0xFF1F1E24);
        pbBg.setCornerRadius(theme.dp(18));
        pbBg.setStroke(theme.dp(1), 0x26FFFFFF);
        previewBox.setBackground(pbBg);

        previewAvatarRing = new FrameLayout(hostActivity);
        TextView avatarTxt = new TextView(hostActivity);
        avatarTxt.setText("★");
        avatarTxt.setGravity(Gravity.CENTER);
        avatarTxt.setTextColor(LocketTheme.COLOR_WHITE);
        avatarTxt.setTextSize(TypedValue.COMPLEX_UNIT_SP, 22);
        previewAvatarRing.addView(avatarTxt, new FrameLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT));
        LinearLayout.LayoutParams ringLp = new LinearLayout.LayoutParams(theme.dp(62), theme.dp(62));
        ringLp.rightMargin = theme.dp(16);
        previewBox.addView(previewAvatarRing, ringLp);

        LinearLayout metaCol = new LinearLayout(hostActivity);
        metaCol.setOrientation(LinearLayout.VERTICAL);
        previewBadgePill = new TextView(hostActivity);
        previewBadgePill.setText("LOCKET GOLD");
        previewBadgePill.setTextSize(TypedValue.COMPLEX_UNIT_SP, 11.5f);
        previewBadgePill.setTypeface(Typeface.DEFAULT_BOLD);
        previewBadgePill.setPadding(theme.dp(10), theme.dp(4), theme.dp(10), theme.dp(4));
        metaCol.addView(previewBadgePill, new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT));

        previewColorMeta = new TextView(hostActivity);
        previewColorMeta.setTextColor(LocketTheme.COLOR_WHITE_60);
        previewColorMeta.setTextSize(TypedValue.COMPLEX_UNIT_SP, 12.5f);
        previewColorMeta.setPadding(0, theme.dp(6), 0, 0);
        metaCol.addView(previewColorMeta);
        previewBox.addView(metaCol, new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));

        LinearLayout.LayoutParams pLp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        pLp.bottomMargin = theme.dp(14);
        content.addView(previewBox, pLp);

        // 3x4 Palette Grid (12 curated swatches)
        TextView lbl = new TextView(hostActivity);
        lbl.setText(LocketI18n.tr("CHỌN TÔNG MÀU CHỦ ĐẠO (12 MÀU & MÃ HEX TỰ DO)", "PICK ACCENT PALETTE (12 COLORS & CUSTOM HEX)"));
        lbl.setTextColor(LocketTheme.COLOR_WHITE_50);
        lbl.setTextSize(TypedValue.COMPLEX_UNIT_SP, 11);
        lbl.setTypeface(Typeface.DEFAULT_BOLD);
        LinearLayout.LayoutParams lLp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        lLp.bottomMargin = theme.dp(8);
        content.addView(lbl, lLp);

        boolean isVi = LocketI18n.isVietnamese();
        int totalRows = (LocketAccentColorEngine.PALETTE_HEX.length + 3) / 4;
        for (int rIdx = 0; rIdx < totalRows; rIdx++) {
            LinearLayout row = new LinearLayout(hostActivity);
            row.setOrientation(LinearLayout.HORIZONTAL);
            for (int c = 0; c < 4; c++) {
                int idx = rIdx * 4 + c;
                if (idx >= LocketAccentColorEngine.PALETTE_HEX.length) {
                    continue;
                }
                final String hex = LocketAccentColorEngine.PALETTE_HEX[idx];
                LinearLayout tile = new LinearLayout(hostActivity);
                tile.setOrientation(LinearLayout.VERTICAL);
                tile.setGravity(Gravity.CENTER_HORIZONTAL);
                tile.setPadding(theme.dp(6), theme.dp(10), theme.dp(6), theme.dp(10));

                View dot = new View(hostActivity);
                GradientDrawable dBg = new GradientDrawable();
                dBg.setShape(GradientDrawable.OVAL);
                dBg.setColor(LocketAccentColorEngine.parseHexArgb(hex, LocketTheme.COLOR_GOLD));
                dBg.setStroke(theme.dp(2), 0x55FFFFFF);
                dot.setBackground(dBg);
                LinearLayout.LayoutParams dLp = new LinearLayout.LayoutParams(theme.dp(34), theme.dp(34));
                dLp.bottomMargin = theme.dp(6);
                tile.addView(dot, dLp);

                TextView nameTv = new TextView(hostActivity);
                nameTv.setText(LocketAccentColorEngine.displayName(hex, isVi));
                nameTv.setTextColor(LocketTheme.COLOR_WHITE);
                nameTv.setTextSize(TypedValue.COMPLEX_UNIT_SP, 10.5f);
                nameTv.setTypeface(Typeface.DEFAULT_BOLD);
                nameTv.setGravity(Gravity.CENTER);
                nameTv.setSingleLine(true);
                tile.addView(nameTv);

                tile.setOnClickListener(v -> {
                    selectedHex = hex;
                    if (customHexInput != null) {
                        customHexInput.setText(hex);
                    }
                    refreshPreview();
                });

                LinearLayout.LayoutParams tLp = new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f);
                if (c > 0) tLp.leftMargin = theme.dp(8);
                row.addView(tile, tLp);
                swatchTiles.add(tile);
            }
            LinearLayout.LayoutParams rowLp = new LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
            rowLp.bottomMargin = theme.dp(8);
            content.addView(row, rowLp);
        }

        // Custom #RRGGBB hex input
        LinearLayout hexRow = new LinearLayout(hostActivity);
        hexRow.setOrientation(LinearLayout.HORIZONTAL);
        hexRow.setGravity(Gravity.CENTER_VERTICAL);
        customHexInput = new EditText(hostActivity);
        customHexInput.setHint("#FF55AA");
        customHexInput.setText(selectedHex);
        customHexInput.setSingleLine(true);
        customHexInput.setInputType(InputType.TYPE_CLASS_TEXT | InputType.TYPE_TEXT_FLAG_CAP_CHARACTERS);
        customHexInput.setTextColor(LocketTheme.COLOR_WHITE);
        customHexInput.setHintTextColor(LocketTheme.COLOR_WHITE_50);
        customHexInput.setTextSize(TypedValue.COMPLEX_UNIT_SP, 13);
        customHexInput.setPadding(theme.dp(12), theme.dp(10), theme.dp(12), theme.dp(10));
        GradientDrawable inBg = new GradientDrawable();
        inBg.setColor(0xFF1F1E24);
        inBg.setCornerRadius(theme.dp(12));
        inBg.setStroke(theme.dp(1), 0x33FFFFFF);
        customHexInput.setBackground(inBg);
        hexRow.addView(customHexInput, new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));

        TextView previewHexBtn = new TextView(hostActivity);
        previewHexBtn.setText(LocketI18n.tr("Xem mã Hex", "Preview Hex"));
        previewHexBtn.setTextColor(LocketTheme.COLOR_WHITE);
        previewHexBtn.setTextSize(TypedValue.COMPLEX_UNIT_SP, 12);
        previewHexBtn.setTypeface(Typeface.DEFAULT_BOLD);
        previewHexBtn.setPadding(theme.dp(12), theme.dp(11), theme.dp(12), theme.dp(11));
        GradientDrawable phBg = new GradientDrawable();
        phBg.setColor(0x2AFFFFFF);
        phBg.setCornerRadius(theme.dp(12));
        previewHexBtn.setBackground(phBg);
        previewHexBtn.setOnClickListener(v -> {
            String raw = customHexInput.getText() != null ? customHexInput.getText().toString().trim() : "";
            String valid = LocketAccentColorEngine.normalizeValidHexOrNull(raw);
            if (valid == null) {
                Toast.makeText(hostActivity,
                        LocketI18n.tr("Mã màu không hợp lệ! Ví dụ: #FF4081", "Invalid hex! Example: #FF4081"),
                        Toast.LENGTH_SHORT).show();
                return;
            }
            selectedHex = valid;
            refreshPreview();
        });
        LinearLayout.LayoutParams phLp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        phLp.leftMargin = theme.dp(8);
        hexRow.addView(previewHexBtn, phLp);
        LinearLayout.LayoutParams hrLp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        hrLp.bottomMargin = theme.dp(8);
        content.addView(hexRow, hrLp);

        TextView note = new TextView(hostActivity);
        note.setText(LocketI18n.tr(
                "Áp dụng trực tiếp lên nút, huy hiệu, viền Gold trên giao diện Jetpack Compose 2.2.3+ & VIP Widget (0 cần khởi động lại).",
                "Applies live across Locket 2.2.3+ Jetpack Compose Gold buttons, rings, badges & VIP Widget Glow (zero restart)."
        ));
        note.setTextColor(LocketTheme.COLOR_WHITE_50);
        note.setTextSize(TypedValue.COMPLEX_UNIT_SP, 11.5f);
        note.setPadding(theme.dp(2), theme.dp(4), theme.dp(2), theme.dp(14));
        content.addView(note);

        // Save button
        saveBtn = new TextView(hostActivity);
        saveBtn.setText(LocketI18n.tr("💾 Áp dụng màu điểm nhấn ngay", "💾 Apply Accent Color Live"));
        saveBtn.setGravity(Gravity.CENTER);
        saveBtn.setTextSize(TypedValue.COMPLEX_UNIT_SP, 14);
        saveBtn.setTypeface(Typeface.DEFAULT_BOLD);
        saveBtn.setPadding(theme.dp(14), theme.dp(13), theme.dp(14), theme.dp(13));
        saveBtn.setOnClickListener(v -> {
            if (customHexInput != null && customHexInput.getText() != null) {
                String typed = LocketAccentColorEngine.normalizeValidHexOrNull(customHexInput.getText().toString());
                if (typed != null) {
                    selectedHex = typed;
                }
            }
            LocketPatchesSettings.setOptionString(hostActivity, LocketPatchOption.GOLD_ACCENT_COLOR, selectedHex);
            LocketPatchesSettings.setEnabled(hostActivity, LocketPatchFeature.CUSTOM_GOLD_COLOR, true);
            LocketComposeThemeEngine.refreshLiveHostUi(hostActivity);
            LocketPatchesLogger.info("AccentColor", "Applied live accent color=" + selectedHex);
            if (onChanged != null) onChanged.run();
            Toast.makeText(hostActivity,
                    LocketI18n.tr("Đã đổi màu điểm nhấn sang " + LocketAccentColorEngine.displayName(selectedHex, true),
                            "Accent color changed to " + LocketAccentColorEngine.displayName(selectedHex, false)),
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

    private void refreshPreview() {
        int argb = LocketAccentColorEngine.HEX_OBSIDIAN.equals(selectedHex)
                ? 0xFF9E9EA8
                : LocketAccentColorEngine.parseHexArgb(selectedHex, LocketTheme.COLOR_GOLD);

        GradientDrawable ringBg = new GradientDrawable();
        ringBg.setShape(GradientDrawable.OVAL);
        ringBg.setColor(0xFF28262E);
        ringBg.setStroke(theme.dp(4), argb);
        previewAvatarRing.setBackground(ringBg);

        GradientDrawable badgeBg = new GradientDrawable();
        badgeBg.setCornerRadius(theme.dp(20));
        badgeBg.setColor(argb);
        previewBadgePill.setBackground(badgeBg);
        previewBadgePill.setTextColor(isLightColor(argb) ? 0xFF14120B : 0xFFFFFFFF);

        previewColorMeta.setText(LocketAccentColorEngine.displayName(selectedHex, LocketI18n.isVietnamese())
                + "  •  " + selectedHex);

        GradientDrawable sbBg = new GradientDrawable();
        sbBg.setColor(argb);
        sbBg.setCornerRadius(theme.dp(14));
        saveBtn.setBackground(sbBg);
        saveBtn.setTextColor(isLightColor(argb) ? 0xFF14120B : 0xFFFFFFFF);

        for (int i = 0; i < swatchTiles.size(); i++) {
            boolean sel = LocketAccentColorEngine.PALETTE_HEX[i].equals(selectedHex);
            GradientDrawable tBg = new GradientDrawable();
            tBg.setCornerRadius(theme.dp(14));
            tBg.setColor(sel ? 0x26FFFFFF : 0xFF1F1E24);
            tBg.setStroke(theme.dp(sel ? 2 : 1), sel ? argb : 0x22FFFFFF);
            swatchTiles.get(i).setBackground(tBg);
        }
    }

    private static boolean isLightColor(int argb) {
        int r = (argb >>> 16) & 0xFF;
        int g = (argb >>> 8) & 0xFF;
        int b = argb & 0xFF;
        return (r * 299 + g * 587 + b * 114) / 1000 >= 145;
    }
}
