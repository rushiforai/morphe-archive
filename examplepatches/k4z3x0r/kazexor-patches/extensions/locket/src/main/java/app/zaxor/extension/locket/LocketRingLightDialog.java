/*
 * KazeXor Patches — Copyright (C) 2026 k4z3x0r (https://github.com/k4z3x0r/kazexor-patches)
 * SPDX-License-Identifier: GPL-3.0-or-later
 *
 * Subject to GPL-3.0 Section 7(b) & 7(c) additional terms in NOTICE:
 * Any redistribution, fork, or derivative work MUST preserve this notice
 * and visibly credit https://github.com/k4z3x0r/kazexor-patches.
 */
// extensions/locket/src/main/java/app/zaxor/extension/locket/LocketRingLightDialog.java
// Java / Android API 26+ / Studio #22: Interactive Studio RGB Selfie Ring Light Picker & Live Audition

package app.zaxor.extension.locket;

import android.app.Activity;
import android.app.Dialog;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.ColorDrawable;
import android.graphics.drawable.GradientDrawable;
import android.os.Build;
import android.os.Handler;
import android.os.Looper;
import android.text.InputFilter;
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

/**
 * Interactive Studio #22 for {@link LocketPatchFeature#SELFIE_SCREEN_FLASH}:
 *
 * <ul>
 *   <li>12 curated Studio RGB fill-light tones (Pure White, Warm Softbox, Rose, Golden Hour,
 *       Peach Glow, Lavender, Cyber Cyan, Neon Pink, Sunset Coral, Mint Studio, Ice Blue, Crimson Noir).</li>
 *   <li>Custom {@code #RRGGBB} hex input with live circular ring-light glow preview.</li>
 *   <li>Adjustable flash brightness level ({@code 60%..100%}) and live 1.5s full-screen flash audition.</li>
 * </ul>
 */
final class LocketRingLightDialog extends Dialog {

    private final Activity hostActivity;
    private final LocketTheme theme;
    private final LocketSheetComponents ui;
    private final Runnable onChanged;
    private final Handler mainHandler = new Handler(Looper.getMainLooper());

    private final String initialTone;
    private final String initialCustomHex;
    private String selectedTone;
    private String customHex;
    private int selectedBrightnessPct;

    private View ringPreviewOuter;
    private View ringPreviewInner;
    private TextView previewTitleLabel;
    private TextView previewHexLabel;
    private EditText hexInput;
    private LinearLayout swatchGrid;
    private LinearLayout brightnessRow;
    private Dialog activeFlashOverlay;
    private Runnable flashDismissTask;

    LocketRingLightDialog(Activity activity, LocketTheme theme, Runnable onChanged) {
        super(activity, android.R.style.Theme_Translucent_NoTitleBar);
        this.hostActivity = activity;
        this.theme = theme;
        this.ui = new LocketSheetComponents(theme);
        this.onChanged = onChanged;
        this.selectedTone = LocketPatchesSettings.getOptionString(LocketPatchOption.SELFIE_FLASH_TONE);
        this.customHex = LocketScreenFlash.getCustomHex(activity);
        this.initialTone = this.selectedTone;
        this.initialCustomHex = this.customHex;
        this.selectedBrightnessPct = LocketPatchesSettings.getOptionInt(LocketPatchOption.SELFIE_FLASH_BRIGHTNESS_PCT);
        requestWindowFeature(Window.FEATURE_NO_TITLE);
        setCanceledOnTouchOutside(true);
        buildUi();
    }

    @Override
    protected void onStart() {
        super.onStart();
        LocketSheetComponents.configureEdgeToEdgeWindow(this, true);
    }

    @Override
    public void dismiss() {
        cancelActiveFlashOverlay();
        mainHandler.removeCallbacksAndMessages(null);
        LocketPatchesEntry.unregisterDialog(this);
        super.dismiss();
    }

    private void cancelActiveFlashOverlay() {
        if (flashDismissTask != null) {
            mainHandler.removeCallbacks(flashDismissTask);
            flashDismissTask = null;
        }
        if (activeFlashOverlay != null) {
            try {
                if (activeFlashOverlay.isShowing()) {
                    activeFlashOverlay.dismiss();
                }
            } catch (Throwable ignored) {
            }
            activeFlashOverlay = null;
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
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT);
        sheetLp.gravity = Gravity.BOTTOM;
        sheetLp.topMargin = theme.dp(60);
        sheet.setLayoutParams(sheetLp);

        backdrop.setOnApplyWindowInsetsListener((v, insets) -> {
            int topInset = Build.VERSION.SDK_INT >= Build.VERSION_CODES.R
                    ? insets.getInsets(WindowInsets.Type.systemBars() | WindowInsets.Type.displayCutout()).top
                    : legacyTopInset(insets);
            int bottomInset = Build.VERSION.SDK_INT >= Build.VERSION_CODES.R
                    ? insets.getInsets(WindowInsets.Type.systemBars() | WindowInsets.Type.ime()).bottom
                    : legacyBottomInset(insets);
            ViewGroup.MarginLayoutParams lp = (ViewGroup.MarginLayoutParams) sheet.getLayoutParams();
            int desiredTop = topInset > 0 ? topInset + theme.dp(28) : theme.dp(60);
            if (lp != null && lp.topMargin != desiredTop) {
                lp.topMargin = desiredTop;
                sheet.setLayoutParams(lp);
            }
            sheet.setPadding(0, 0, 0, bottomInset);
            return insets;
        });

        sheet.addView(ui.buildGrabber());

        // Header
        LinearLayout header = new LinearLayout(hostActivity);
        header.setOrientation(LinearLayout.HORIZONTAL);
        header.setGravity(Gravity.CENTER_VERTICAL);
        header.setPadding(theme.dp(20), theme.dp(8), theme.dp(16), theme.dp(8));

        LinearLayout titleCol = new LinearLayout(hostActivity);
        titleCol.setOrientation(LinearLayout.VERTICAL);
        titleCol.setLayoutParams(new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));

        TextView title = new TextView(hostActivity);
        title.setText(LocketI18n.tr("Studio Đèn Selfie RGB", "Studio RGB Ring Light"));
        title.setTextColor(LocketTheme.COLOR_WHITE);
        title.setTextSize(TypedValue.COMPLEX_UNIT_SP, 19);
        title.setTypeface(theme.fontBold);
        titleCol.addView(title);

        TextView sub = new TextView(hostActivity);
        sub.setText(LocketI18n.tr(
                "12 tông màu đèn trợ sáng Selfie + mã màu #HEX tùy chỉnh & thử nháy trực tiếp",
                "12 curated RGB fill-light tones + custom #HEX color & live full-screen audition"
        ));
        sub.setTextColor(LocketTheme.COLOR_WHITE_60);
        sub.setTextSize(TypedValue.COMPLEX_UNIT_SP, 12);
        sub.setTypeface(theme.fontMedium);
        sub.setPadding(0, theme.dp(2), 0, 0);
        titleCol.addView(sub);
        header.addView(titleCol);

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

        // 1. Live Glowing Ring Preview Card
        LinearLayout previewCard = ui.buildCard();
        previewCard.setPadding(theme.dp(16), theme.dp(18), theme.dp(16), theme.dp(16));
        previewCard.setGravity(Gravity.CENTER_HORIZONTAL);

        FrameLayout ringHolder = new FrameLayout(hostActivity);
        int ringPx = theme.dp(116);
        ringHolder.setLayoutParams(new LinearLayout.LayoutParams(ringPx, ringPx));

        ringPreviewOuter = new View(hostActivity);
        ringHolder.addView(ringPreviewOuter, new FrameLayout.LayoutParams(ringPx, ringPx, Gravity.CENTER));

        int innerPx = theme.dp(74);
        ringPreviewInner = new View(hostActivity);
        GradientDrawable innerBg = new GradientDrawable();
        innerBg.setShape(GradientDrawable.OVAL);
        innerBg.setColor(0xFF141418);
        ringPreviewInner.setBackground(innerBg);
        ringHolder.addView(ringPreviewInner, new FrameLayout.LayoutParams(innerPx, innerPx, Gravity.CENTER));
        previewCard.addView(ringHolder);

        previewTitleLabel = new TextView(hostActivity);
        previewTitleLabel.setTextColor(LocketTheme.COLOR_WHITE);
        previewTitleLabel.setTextSize(TypedValue.COMPLEX_UNIT_SP, 15.5f);
        previewTitleLabel.setTypeface(theme.fontBold);
        previewTitleLabel.setGravity(Gravity.CENTER);
        LinearLayout.LayoutParams ptLp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        ptLp.topMargin = theme.dp(12);
        previewCard.addView(previewTitleLabel, ptLp);

        previewHexLabel = new TextView(hostActivity);
        previewHexLabel.setTextColor(LocketTheme.COLOR_WHITE_60);
        previewHexLabel.setTextSize(TypedValue.COMPLEX_UNIT_SP, 12.5f);
        previewHexLabel.setTypeface(Typeface.MONOSPACE);
        previewHexLabel.setGravity(Gravity.CENTER);
        previewHexLabel.setPadding(0, theme.dp(2), 0, theme.dp(12));
        previewCard.addView(previewHexLabel);

        TextView testFlashBtn = buildActionButton(
                LocketI18n.tr("⚡ Thử nháy đèn toàn màn hình (1.5 giây)", "⚡ Test Full-Screen Flash (1.5s)"),
                LocketTheme.COLOR_WHITE,
                LocketTheme.COLOR_WHITE_08
        );
        testFlashBtn.setOnClickListener(v -> launchLiveFlashPreview());
        previewCard.addView(testFlashBtn);
        content.addView(previewCard);

        // 2. 12 Studio RGB Swatches Grid
        LinearLayout swatchesCard = ui.buildCard();
        swatchesCard.setPadding(theme.dp(12), theme.dp(12), theme.dp(12), theme.dp(8));
        swatchGrid = new LinearLayout(hostActivity);
        swatchGrid.setOrientation(LinearLayout.VERTICAL);
        swatchesCard.addView(swatchGrid);
        ui.addSection(content, LocketI18n.tr("12 TÔNG MÀU STUDIO RGB", "12 STUDIO RGB TONES"), swatchesCard);

        // 3. Custom #RRGGBB Hex Picker
        LinearLayout customCard = ui.buildCard();
        customCard.setPadding(theme.dp(14), theme.dp(12), theme.dp(14), theme.dp(12));

        LinearLayout hexRow = new LinearLayout(hostActivity);
        hexRow.setOrientation(LinearLayout.HORIZONTAL);
        hexRow.setGravity(Gravity.CENTER_VERTICAL);

        hexInput = new EditText(hostActivity);
        hexInput.setText(customHex);
        hexInput.setHint("#FF99CC");
        hexInput.setHintTextColor(LocketTheme.COLOR_WHITE_50);
        hexInput.setTextColor(LocketTheme.COLOR_WHITE);
        hexInput.setTextSize(TypedValue.COMPLEX_UNIT_SP, 14.5f);
        hexInput.setTypeface(Typeface.MONOSPACE);
        hexInput.setSingleLine(true);
        hexInput.setInputType(InputType.TYPE_CLASS_TEXT | InputType.TYPE_TEXT_FLAG_NO_SUGGESTIONS | InputType.TYPE_TEXT_FLAG_CAP_CHARACTERS);
        hexInput.setFilters(new InputFilter[]{new InputFilter.LengthFilter(7)});
        hexInput.setPadding(theme.dp(12), theme.dp(10), theme.dp(12), theme.dp(10));
        GradientDrawable inBg = new GradientDrawable();
        inBg.setColor(LocketTheme.COLOR_SUBCARD_BG);
        inBg.setCornerRadius(theme.dp(12));
        inBg.setStroke(theme.dp(1), LocketTheme.COLOR_WHITE_20);
        hexInput.setBackground(inBg);
        hexRow.addView(hexInput, new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));

        TextView applyHexBtn = new TextView(hostActivity);
        applyHexBtn.setText(LocketI18n.tr("Dùng mã HEX", "Apply HEX"));
        applyHexBtn.setTextColor(LocketTheme.COLOR_SHEET_BG);
        applyHexBtn.setTextSize(TypedValue.COMPLEX_UNIT_SP, 13);
        applyHexBtn.setTypeface(theme.fontBold);
        applyHexBtn.setPadding(theme.dp(14), theme.dp(10), theme.dp(14), theme.dp(10));
        GradientDrawable ahBg = new GradientDrawable();
        ahBg.setColor(LocketTheme.COLOR_GOLD);
        ahBg.setCornerRadius(theme.dp(12));
        applyHexBtn.setBackground(ahBg);
        LinearLayout.LayoutParams ahLp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        ahLp.leftMargin = theme.dp(8);
        applyHexBtn.setLayoutParams(ahLp);
        applyHexBtn.setOnClickListener(v -> onApplyCustomHex());
        hexRow.addView(applyHexBtn);

        customCard.addView(hexRow);
        ui.addSection(content, LocketI18n.tr("MÀU TÙY CHỈNH (#RRGGBB)", "CUSTOM COLOR (#RRGGBB)"), customCard);

        // 4. Peak Brightness Intensity Selector
        LinearLayout brightCard = ui.buildCard();
        brightCard.setPadding(theme.dp(12), theme.dp(12), theme.dp(12), theme.dp(12));
        brightnessRow = new LinearLayout(hostActivity);
        brightnessRow.setOrientation(LinearLayout.HORIZONTAL);
        brightCard.addView(brightnessRow);
        ui.addSection(content, LocketI18n.tr("CƯỜNG ĐỘ SÁNG ĐÈN SELFIE", "FLASH PEAK BRIGHTNESS"), brightCard);

        // 5. Save CTA
        TextView saveBtn = buildActionButton(
                LocketI18n.tr("Lưu cấu hình Đèn Selfie RGB", "Save RGB Ring Light Settings"),
                0xFF121212,
                LocketTheme.COLOR_GOLD
        );
        saveBtn.setOnClickListener(v -> saveAndDismiss());
        LinearLayout.LayoutParams svLp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        svLp.topMargin = theme.dp(16);
        content.addView(saveBtn, svLp);

        scroll.addView(content);
        sheet.addView(scroll, new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, 0, 1f));

        backdrop.addView(sheet);
        setContentView(backdrop);

        renderSwatches();
        renderBrightnessChips();
        refreshPreview();
    }

    private void renderSwatches() {
        swatchGrid.removeAllViews();
        LocketScreenFlash.TonePreset[] presets = LocketScreenFlash.STUDIO_TONES;
        for (int i = 0; i < presets.length; i += 3) {
            LinearLayout row = new LinearLayout(hostActivity);
            row.setOrientation(LinearLayout.HORIZONTAL);
            LinearLayout.LayoutParams rlp = new LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
            rlp.bottomMargin = theme.dp(8);
            row.setLayoutParams(rlp);

            for (int c = 0; c < 3; c++) {
                int idx = i + c;
                if (idx >= presets.length) {
                    View spacer = new View(hostActivity);
                    row.addView(spacer, new LinearLayout.LayoutParams(0, 1, 1f));
                    continue;
                }
                final LocketScreenFlash.TonePreset preset = presets[idx];
                boolean active = preset.id.equals(selectedTone);

                LinearLayout cell = new LinearLayout(hostActivity);
                cell.setOrientation(LinearLayout.VERTICAL);
                cell.setGravity(Gravity.CENTER_HORIZONTAL);
                cell.setPadding(theme.dp(6), theme.dp(8), theme.dp(6), theme.dp(8));
                GradientDrawable bg = new GradientDrawable();
                bg.setColor(active ? LocketTheme.COLOR_GOLD_TINT : LocketTheme.COLOR_SUBCARD_BG);
                bg.setCornerRadius(theme.dp(12));
                bg.setStroke(theme.dp(active ? 2 : 1), active ? LocketTheme.COLOR_GOLD : LocketTheme.COLOR_WHITE_08);
                cell.setBackground(bg);

                View dot = new View(hostActivity);
                GradientDrawable dotBg = new GradientDrawable();
                dotBg.setShape(GradientDrawable.OVAL);
                dotBg.setColor(parseColorSafe(preset.hex));
                dotBg.setStroke(theme.dp(1), 0x44FFFFFF);
                dot.setBackground(dotBg);
                cell.addView(dot, new LinearLayout.LayoutParams(theme.dp(28), theme.dp(28)));

                TextView lbl = new TextView(hostActivity);
                lbl.setText(LocketI18n.tr(preset.viName, preset.enName));
                lbl.setTextColor(active ? LocketTheme.COLOR_GOLD_LIGHT : LocketTheme.COLOR_WHITE);
                lbl.setTextSize(TypedValue.COMPLEX_UNIT_SP, 11);
                lbl.setTypeface(active ? theme.fontBold : theme.fontSemibold);
                lbl.setGravity(Gravity.CENTER);
                lbl.setMaxLines(1);
                lbl.setPadding(0, theme.dp(5), 0, 0);
                cell.addView(lbl);

                cell.setOnClickListener(v -> {
                    selectedTone = preset.id;
                    renderSwatches();
                    refreshPreview();
                });

                LinearLayout.LayoutParams clp = new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f);
                if (c < 2) {
                    clp.rightMargin = theme.dp(6);
                }
                row.addView(cell, clp);
            }
            swatchGrid.addView(row);
        }
    }

    private void renderBrightnessChips() {
        brightnessRow.removeAllViews();
        int[] levels = new int[]{60, 80, 90, 100};
        for (int i = 0; i < levels.length; i++) {
            final int pct = levels[i];
            boolean active = selectedBrightnessPct == pct;
            TextView chip = new TextView(hostActivity);
            chip.setText(pct + "%");
            chip.setGravity(Gravity.CENTER);
            chip.setTextColor(active ? LocketTheme.COLOR_SHEET_BG : LocketTheme.COLOR_WHITE);
            chip.setTextSize(TypedValue.COMPLEX_UNIT_SP, 13);
            chip.setTypeface(active ? theme.fontBold : theme.fontSemibold);
            chip.setPadding(theme.dp(8), theme.dp(9), theme.dp(8), theme.dp(9));
            GradientDrawable bg = new GradientDrawable();
            bg.setColor(active ? LocketTheme.COLOR_GOLD : LocketTheme.COLOR_SUBCARD_BG);
            bg.setCornerRadius(theme.dp(12));
            if (!active) {
                bg.setStroke(theme.dp(1), LocketTheme.COLOR_WHITE_08);
            }
            chip.setBackground(bg);
            chip.setOnClickListener(v -> {
                selectedBrightnessPct = pct;
                renderBrightnessChips();
                refreshPreview();
            });
            LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f);
            if (i < levels.length - 1) {
                lp.rightMargin = theme.dp(8);
            }
            brightnessRow.addView(chip, lp);
        }
    }

    private void onApplyCustomHex() {
        String raw = hexInput.getText() == null ? "" : hexInput.getText().toString().trim();
        String normalized = LocketScreenFlash.normalizeHexOrNull(raw);
        if (normalized == null) {
            Toast.makeText(
                    hostActivity,
                    LocketI18n.tr("Mã màu không hợp lệ (VD: #FF88CC)", "Invalid hex color (e.g. #FF88CC)"),
                    Toast.LENGTH_SHORT
            ).show();
            return;
        }
        customHex = normalized;
        hexInput.setText(normalized);
        selectedTone = LocketScreenFlash.TONE_CUSTOM;
        renderSwatches();
        refreshPreview();
    }

    private void refreshPreview() {
        String activeHex = LocketScreenFlash.TONE_CUSTOM.equals(selectedTone)
                ? customHex
                : LocketScreenFlash.resolveToneHex(selectedTone, customHex);
        int color = parseColorSafe(activeHex);

        GradientDrawable ring = new GradientDrawable();
        ring.setShape(GradientDrawable.OVAL);
        ring.setColor(color);
        ring.setStroke(theme.dp(4), 0x80FFFFFF);
        ringPreviewOuter.setBackground(ring);

        String displayName = LocketScreenFlash.TONE_CUSTOM.equals(selectedTone)
                ? LocketI18n.tr("Màu RGB Tùy Chỉnh", "Custom RGB Color")
                : LocketScreenFlash.getToneDisplayName(selectedTone, LocketI18n.isVietnamese());
        previewTitleLabel.setText(displayName);
        previewHexLabel.setText(activeHex + "  •  " + LocketI18n.tr("Độ sáng ", "Brightness ") + selectedBrightnessPct + "%");
    }

    private void launchLiveFlashPreview() {
        if (hostActivity.isFinishing() || hostActivity.isDestroyed()) {
            return;
        }
        cancelActiveFlashOverlay();
        String activeHex = LocketScreenFlash.TONE_CUSTOM.equals(selectedTone)
                ? customHex
                : LocketScreenFlash.resolveToneHex(selectedTone, customHex);
        int flashColor = parseColorSafe(activeHex);

        final Dialog flashOverlay = new Dialog(hostActivity, android.R.style.Theme_Translucent_NoTitleBar_Fullscreen);
        flashOverlay.requestWindowFeature(Window.FEATURE_NO_TITLE);
        flashOverlay.setCancelable(true);

        FrameLayout full = new FrameLayout(hostActivity);
        full.setBackgroundColor(flashColor);
        full.setOnClickListener(v -> flashOverlay.dismiss());

        TextView hint = new TextView(hostActivity);
        hint.setText(LocketI18n.tr(
                "Đang thử đèn Selfie " + activeHex + " (" + selectedBrightnessPct + "%) — Chạm để đóng",
                "Auditioning Selfie Flash " + activeHex + " (" + selectedBrightnessPct + "%) — Tap to close"
        ));
        hint.setTextColor(isDarkColor(flashColor) ? Color.WHITE : 0xFF121212);
        hint.setTextSize(TypedValue.COMPLEX_UNIT_SP, 13);
        hint.setTypeface(theme.fontBold);
        hint.setGravity(Gravity.CENTER);
        hint.setPadding(theme.dp(20), theme.dp(12), theme.dp(20), theme.dp(12));
        FrameLayout.LayoutParams hlp = new FrameLayout.LayoutParams(
                ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT, Gravity.BOTTOM | Gravity.CENTER_HORIZONTAL);
        hlp.bottomMargin = theme.dp(56);
        full.addView(hint, hlp);

        flashOverlay.setContentView(full);
        Window fw = flashOverlay.getWindow();
        if (fw != null) {
            fw.setLayout(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT);
            WindowManager.LayoutParams lp = fw.getAttributes();
            if (lp != null) {
                lp.screenBrightness = LocketScreenFlash.resolvePeakBrightnessFraction(selectedBrightnessPct);
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) {
                    // Android 15-18 (API 35-38) enforced edge-to-edge rejects SHORT_EDGES on non-floating windows.
                    lp.layoutInDisplayCutoutMode = Build.VERSION.SDK_INT >= Build.VERSION_CODES.R
                            ? WindowManager.LayoutParams.LAYOUT_IN_DISPLAY_CUTOUT_MODE_ALWAYS
                            : WindowManager.LayoutParams.LAYOUT_IN_DISPLAY_CUTOUT_MODE_SHORT_EDGES;
                }
                try {
                    fw.setAttributes(lp);
                } catch (Throwable ignored) { }
            }
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
                fw.getDecorView();
                fw.setDecorFitsSystemWindows(false);
            }
        }
        activeFlashOverlay = flashOverlay;
        flashDismissTask = () -> {
            if (activeFlashOverlay == flashOverlay) {
                activeFlashOverlay = null;
            }
            flashDismissTask = null;
            if (flashOverlay.isShowing() && !hostActivity.isFinishing() && !hostActivity.isDestroyed()) {
                try {
                    flashOverlay.dismiss();
                } catch (Throwable ignored) {
                }
            }
        };
        flashOverlay.setOnDismissListener(d -> {
            if (flashDismissTask != null) {
                mainHandler.removeCallbacks(flashDismissTask);
                flashDismissTask = null;
            }
            if (activeFlashOverlay == flashOverlay) {
                activeFlashOverlay = null;
            }
        });
        flashOverlay.show();
        mainHandler.postDelayed(flashDismissTask, 1500L);
    }

    private void saveAndDismiss() {
        if (hexInput != null && hexInput.getText() != null) {
            String typed = LocketScreenFlash.normalizeHexOrNull(hexInput.getText().toString());
            if (typed != null && !typed.equalsIgnoreCase(customHex)) {
                customHex = typed;
                selectedTone = LocketScreenFlash.TONE_CUSTOM;
            }
        }
        boolean wasEnabled = LocketPatchesSettings.isEnabled(LocketPatchFeature.SELFIE_SCREEN_FLASH);
        boolean toneOrHexChanged = (initialTone == null ? selectedTone != null : !initialTone.equals(selectedTone))
                || (initialCustomHex == null ? customHex != null : !initialCustomHex.equalsIgnoreCase(customHex));
        LocketScreenFlash.setCustomHex(hostActivity, customHex);
        LocketPatchesSettings.setOptionString(hostActivity, LocketPatchOption.SELFIE_FLASH_TONE, selectedTone);
        LocketPatchesSettings.setOptionInt(hostActivity, LocketPatchOption.SELFIE_FLASH_BRIGHTNESS_PCT, selectedBrightnessPct);
        LocketPatchesSettings.setEnabled(hostActivity, LocketPatchFeature.SELFIE_SCREEN_FLASH, true);
        boolean needsRestart = toneOrHexChanged || !wasEnabled;
        if (needsRestart) {
            LocketPatchesSettings.markPendingRestart();
        }
        Toast.makeText(
                hostActivity,
                needsRestart
                        ? LocketI18n.tr(
                                "Đã lưu đèn Selfie RGB — bấm Khởi động lại để áp dụng tông màu mới",
                                "Saved RGB Ring Light — tap Restart to apply new flash tone")
                        : LocketI18n.tr(
                                "Đã lưu độ sáng đèn Selfie — áp dụng ngay lập tức!",
                                "Saved Selfie Flash brightness — active immediately!"),
                Toast.LENGTH_SHORT
        ).show();
        if (onChanged != null) {
            onChanged.run();
        }
        dismiss();
    }

    private TextView buildActionButton(String label, int textColor, int bgColor) {
        TextView btn = new TextView(hostActivity);
        btn.setText(label);
        btn.setTextColor(textColor);
        btn.setTextSize(TypedValue.COMPLEX_UNIT_SP, 14);
        btn.setTypeface(theme.fontBold);
        btn.setGravity(Gravity.CENTER);
        btn.setPadding(theme.dp(16), theme.dp(13), theme.dp(16), theme.dp(13));
        GradientDrawable bg = new GradientDrawable();
        bg.setColor(bgColor);
        bg.setCornerRadius(theme.dp(14));
        btn.setBackground(bg);
        btn.setLayoutParams(new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));
        return btn;
    }

    private static int parseColorSafe(String hex) {
        try {
            return Color.parseColor(hex);
        } catch (Throwable ignored) {
            return Color.WHITE;
        }
    }

    private static boolean isDarkColor(int color) {
        double lum = (0.299 * Color.red(color) + 0.587 * Color.green(color) + 0.114 * Color.blue(color)) / 255.0;
        return lum < 0.5;
    }

    @SuppressWarnings("deprecation")
    private static int legacyTopInset(WindowInsets insets) {
        return insets.getSystemWindowInsetTop();
    }

    @SuppressWarnings("deprecation")
    private static int legacyBottomInset(WindowInsets insets) {
        return insets.getSystemWindowInsetBottom();
    }
}
