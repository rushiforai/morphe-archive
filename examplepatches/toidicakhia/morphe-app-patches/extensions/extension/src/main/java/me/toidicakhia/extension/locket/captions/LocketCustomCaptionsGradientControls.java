/*
 * Copyright (C) 2026 k4z3x0r (https://github.com/k4z3x0r/kazexor-patches)
 * Copyright (C) 2026 RyuuseiAkira (https://github.com/RyuuseiAkira/locket-patches)
 * Copyright (C) 2026 toidicakhia
 * Modified by https://github.com/toidicakhia/morphe-app-patches
 * SPDX-License-Identifier: GPL-3.0-or-later
 *
 * This file is part of morphe-app-patches.
 *
 * morphe-app-patches is free software: you can redistribute it and/or modify
 * it under the terms of the GNU General Public License as published by
 * the Free Software Foundation, either version 3 of the License, or
 * (at your option) any later version.
 *
 * morphe-app-patches is distributed in the hope that it will be useful,
 * but WITHOUT ANY WARRANTY; without even the implied warranty of
 * MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE.  See the
 * GNU General Public License for more details.
 *
 * You should have received a copy of the GNU General Public License
 * along with morphe-app-patches.  If not, see <https://www.gnu.org/licenses/>.
 */
// Segmented gradient tabs, presets grid, and 2/3-stop HSV custom gradient controls.

package me.toidicakhia.extension.locket.captions;

import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.text.TextUtils;
import android.util.TypedValue;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;
import me.toidicakhia.extension.locket.LocketStrings;
import me.toidicakhia.extension.locket.ui.LocketUiKit;

/**
 * Package-private helper managing the segmented studio tabs, preset grid, and custom 2/3-stop HSV
 * gradient controls for {@link LocketCustomCaptionsDialog}.
 */
final class LocketCustomCaptionsGradientControls {

    static final class GradientPreset {
        final String name;
        final String nameId;
        final String fromHex;
        final String midHex;
        final String toHex;

        GradientPreset(String name, String nameId, String fromHex, String midHex, String toHex) {
            this.name = name;
            this.nameId = nameId;
            this.fromHex = fromHex;
            this.midHex = midHex;
            this.toHex = toHex;
        }
    }

    static final GradientPreset[] PRESETS = {
        new GradientPreset("Sunset", "locket.sunset", "#FF512F", "", "#F09819"),
        new GradientPreset("Aurora", "locket.aurora", "#00C6FF", "#7B2FF7", "#F107A3"),
        new GradientPreset("Sakura", "locket.sakura", "#EC008C", "", "#FC6767"),
        new GradientPreset("Cyber", "locket.cyber", "#6A11CB", "", "#2575FC"),
        new GradientPreset("Royal Gold", "locket.royal_gold", "#B8860B", "", "#FFB800"),
        new GradientPreset("Ocean", "locket.ocean", "#134E5E", "", "#71B280"),
        new GradientPreset("Cotton Candy", "locket.cotton_candy", "#FF9A9E", "#FAD0C4", "#A1C4FD"),
        new GradientPreset("Neon Lime", "locket.neon_lime", "#A8FF78", "", "#78FFD6"),
        new GradientPreset("Midnight", "locket.midnight", "#0B0F1A", "", "#243B55"),
        new GradientPreset("Espresso", "locket.espresso", "#3E2723", "", "#795548"),
        new GradientPreset("Peach Fuzz", "locket.peach_fuzz", "#FFECD2", "", "#FCB69F"),
        new GradientPreset("Flame", "locket.flame", "#CB2D3E", "", "#EF473A"),
    };

    static final class StopChipViews {
        final LinearLayout root;
        final GradientDrawable bgDrawable;
        final View colorDot;
        final GradientDrawable dotDrawable;
        final TextView titleView;
        final TextView hexView;
        boolean initialized;
        boolean lastActive;
        int lastColor;

        StopChipViews(LinearLayout root, GradientDrawable bgDrawable, View colorDot, GradientDrawable dotDrawable,
                TextView titleView, TextView hexView) {
            this.root = root;
            this.bgDrawable = bgDrawable;
            this.colorDot = colorDot;
            this.dotDrawable = dotDrawable;
            this.titleView = titleView;
            this.hexView = hexView;
        }
    }

    private final LocketCustomCaptionsDialog dialog;

    LocketCustomCaptionsGradientControls(LocketCustomCaptionsDialog dialog) {
        this.dialog = dialog;
    }

    View buildSegmentedTabs() {
        LinearLayout track = new LinearLayout(dialog.getContext());
        track.setOrientation(LinearLayout.HORIZONTAL);
        track.setPaddingRelative(dialog.dp(3), dialog.dp(3), dialog.dp(3), dialog.dp(3));
        GradientDrawable trackBg = new GradientDrawable();
        trackBg.setColor(LocketCustomCaptionsDialog.SEGMENT_TRACK_BG);
        trackBg.setCornerRadius(dialog.dp(13));
        trackBg.setStroke(dialog.dp(1), LocketCustomCaptionsDialog.COLOR_WHITE_08);
        track.setBackground(trackBg);

        LinearLayout.LayoutParams trackLp =
                new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        trackLp.topMargin = dialog.dp(12);
        track.setLayoutParams(trackLp);

        dialog.presetsTabBtn = buildSegmentTabButton(
                LocketStrings.t("locket.presets_2"), () -> switchTab(LocketCustomCaptionsDialog.TAB_PRESETS));
        LinearLayout.LayoutParams leftLp = new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f);
        leftLp.setMarginEnd(dialog.dp(2));
        dialog.presetsTabBtn.setLayoutParams(leftLp);
        track.addView(dialog.presetsTabBtn);

        dialog.customTabBtn = buildSegmentTabButton(
                LocketStrings.t("locket.custom"), () -> switchTab(LocketCustomCaptionsDialog.TAB_CUSTOM));
        LinearLayout.LayoutParams rightLp = new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f);
        rightLp.setMarginStart(dialog.dp(2));
        dialog.customTabBtn.setLayoutParams(rightLp);
        track.addView(dialog.customTabBtn);

        return track;
    }

    private TextView buildSegmentTabButton(String label, Runnable action) {
        TextView btn = new TextView(dialog.getContext());
        btn.setText(LocketStrings.t(label));
        btn.setMinimumHeight(dialog.dp(LocketUiKit.TOUCH_TARGET_DP));
        btn.setTextSize(TypedValue.COMPLEX_UNIT_SP, 13f);
        btn.setTypeface(dialog.fontBold);
        btn.setGravity(Gravity.CENTER);
        btn.setPaddingRelative(dialog.dp(10), dialog.dp(10), dialog.dp(10), dialog.dp(10));
        btn.setClickable(true);
        btn.setFocusable(true);
        btn.setOnClickListener(v -> action.run());
        return btn;
    }

    View buildPresetsPanel() {
        LinearLayout panel = new LinearLayout(dialog.getContext());
        panel.setOrientation(LinearLayout.VERTICAL);
        LinearLayout.LayoutParams panelLp =
                new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        panelLp.topMargin = dialog.dp(12);
        panel.setLayoutParams(panelLp);

        dialog.presetChipViews.clear();
        int cols = 3;
        int rows = (PRESETS.length + cols - 1) / cols;
        for (int r = 0; r < rows; r++) {
            LinearLayout rowLayout = new LinearLayout(dialog.getContext());
            rowLayout.setOrientation(LinearLayout.HORIZONTAL);
            LinearLayout.LayoutParams rowLp = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT,
                    ViewGroup.LayoutParams.WRAP_CONTENT);
            if (r > 0) {
                rowLp.topMargin = dialog.dp(8);
            }
            rowLayout.setLayoutParams(rowLp);

            for (int c = 0; c < cols; c++) {
                int idx = r * cols + c;
                if (idx >= PRESETS.length) {
                    View spacer = new View(dialog.getContext());
                    spacer.setLayoutParams(new LinearLayout.LayoutParams(0, 1, 1f));
                    rowLayout.addView(spacer);
                    continue;
                }
                final int presetIndex = idx;
                GradientPreset p = PRESETS[idx];
                TextView chip = new TextView(dialog.getContext());
                chip.setText(LocketStrings.t(p.nameId));
                chip.setContentDescription(LocketStrings.t("locket.gradient_preset_s", LocketStrings.t(p.nameId)));
                chip.setMinimumHeight(dialog.dp(LocketUiKit.TOUCH_TARGET_DP));
                chip.setTextSize(TypedValue.COMPLEX_UNIT_SP, 12.5f);
                chip.setTypeface(dialog.fontBold);
                chip.setGravity(Gravity.CENTER);
                chip.setSingleLine(true);
                chip.setEllipsize(TextUtils.TruncateAt.END);
                chip.setPaddingRelative(dialog.dp(8), dialog.dp(10), dialog.dp(8), dialog.dp(10));
                chip.setClickable(true);
                chip.setFocusable(true);
                String autoTxt = LocketCaptionPresets.pickAutoTextColor(p.fromHex, p.midHex, p.toHex);
                chip.setTextColor(LocketCaptionPresets.parseCssColorInt(autoTxt, LocketCustomCaptionsDialog.COLOR_WHITE));

                LinearLayout.LayoutParams clp =
                        new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f);
                if (c < cols - 1) {
                    clp.setMarginEnd(dialog.dp(8));
                }
                chip.setLayoutParams(clp);
                chip.setOnClickListener(v -> applyPresetSelection(presetIndex, false));
                dialog.presetChipViews.add(chip);
                rowLayout.addView(chip);
            }
            panel.addView(rowLayout);
        }

        // Bottom bar: Randomize + Customize
        LinearLayout actionsRow = new LinearLayout(dialog.getContext());
        actionsRow.setOrientation(LinearLayout.HORIZONTAL);
        actionsRow.setGravity(Gravity.END | Gravity.CENTER_VERTICAL);
        LinearLayout.LayoutParams actionsLp =
                new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        actionsLp.topMargin = dialog.dp(10);
        actionsRow.setLayoutParams(actionsLp);

        TextView randomizeBtn = buildToolbarButton(LocketStrings.t("locket.randomize"), this::shuffleHarmoniousGradient);
        LinearLayout.LayoutParams randLp =
                new LinearLayout.LayoutParams(ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        randLp.setMarginEnd(dialog.dp(8));
        randomizeBtn.setLayoutParams(randLp);
        actionsRow.addView(randomizeBtn);

        LinearLayout customizeBtn = new LinearLayout(dialog.getContext());
        customizeBtn.setOrientation(LinearLayout.HORIZONTAL);
        customizeBtn.setGravity(Gravity.CENTER);
        customizeBtn.setMinimumHeight(dialog.dp(LocketUiKit.TOUCH_TARGET_DP));
        customizeBtn.setPaddingRelative(dialog.dp(14), dialog.dp(10), dialog.dp(10), dialog.dp(10));
        int cRadius = dialog.dp(10);
        GradientDrawable cBg = LocketUiKit.roundedRect(
                LocketCustomCaptionsDialog.COLOR_GOLD_TINT, cRadius, dialog.dp(1),
                LocketCustomCaptionsDialog.COLOR_GOLD_STROKE);
        customizeBtn.setBackground(LocketUiKit.rippleBackground(cBg, cRadius, LocketUiKit.COLOR_RIPPLE));
        customizeBtn.setClickable(true);
        customizeBtn.setContentDescription(LocketStrings.t("locket.customize_gradient_colors"));
        LocketUiKit.setButtonRole(customizeBtn);

        TextView customizeLabel = new TextView(dialog.getContext());
        customizeLabel.setText(LocketStrings.t("locket.customize"));
        customizeLabel.setTextColor(LocketCustomCaptionsDialog.COLOR_GOLD_LIGHT);
        customizeLabel.setTextSize(TypedValue.COMPLEX_UNIT_SP, 12.5f);
        customizeLabel.setTypeface(dialog.fontBold);
        customizeLabel.setImportantForAccessibility(View.IMPORTANT_FOR_ACCESSIBILITY_NO);
        customizeBtn.addView(customizeLabel);

        ImageView customizeChevron = new ImageView(dialog.getContext());
        customizeChevron.setImageDrawable(
                LocketUiKit.chevronEndDrawable(dialog.getContext(), LocketCustomCaptionsDialog.COLOR_GOLD_LIGHT));
        customizeChevron.setScaleType(ImageView.ScaleType.CENTER_INSIDE);
        customizeChevron.setImportantForAccessibility(View.IMPORTANT_FOR_ACCESSIBILITY_NO);
        LinearLayout.LayoutParams chevLp = new LinearLayout.LayoutParams(dialog.dp(18), dialog.dp(18));
        chevLp.setMarginStart(dialog.dp(4));
        customizeBtn.addView(customizeChevron, chevLp);

        customizeBtn.setOnClickListener(v -> {
            if (dialog.activeTarget == LocketCustomCaptionsDialog.TARGET_MID && !dialog.hasMidStop) {
                dialog.activeTarget = LocketCustomCaptionsDialog.TARGET_TOP;
            }
            switchTab(LocketCustomCaptionsDialog.TAB_CUSTOM);
        });
        actionsRow.addView(customizeBtn);
        panel.addView(actionsRow);

        return panel;
    }

    View buildCustomGradientPanel() {
        LinearLayout panel = new LinearLayout(dialog.getContext());
        panel.setOrientation(LinearLayout.VERTICAL);
        LinearLayout.LayoutParams panelLp =
                new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        panelLp.topMargin = dialog.dp(12);
        panel.setLayoutParams(panelLp);

        // 1. Stop Selector Row (Top | optional Mid | Bottom)
        LinearLayout stopsRow = new LinearLayout(dialog.getContext());
        stopsRow.setOrientation(LinearLayout.HORIZONTAL);
        stopsRow.setGravity(Gravity.CENTER_VERTICAL);
        stopsRow.setLayoutParams(new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.WRAP_CONTENT));

        dialog.topStopChip = buildStopChip(
                LocketStrings.t("locket.top"), () -> selectColorTarget(LocketCustomCaptionsDialog.TARGET_TOP));
        LinearLayout.LayoutParams topLp = new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f);
        topLp.setMarginEnd(dialog.dp(6));
        dialog.topStopChip.root.setLayoutParams(topLp);
        stopsRow.addView(dialog.topStopChip.root);

        dialog.midStopChip = buildStopChip(
                LocketStrings.t("locket.mid"), () -> selectColorTarget(LocketCustomCaptionsDialog.TARGET_MID));
        LinearLayout.LayoutParams midLp = new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f);
        midLp.setMarginEnd(dialog.dp(6));
        dialog.midStopChip.root.setLayoutParams(midLp);
        stopsRow.addView(dialog.midStopChip.root);

        dialog.bottomStopChip = buildStopChip(
                LocketStrings.t("locket.bottom"), () -> selectColorTarget(LocketCustomCaptionsDialog.TARGET_BOTTOM));
        dialog.bottomStopChip.root.setLayoutParams(
                new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));
        stopsRow.addView(dialog.bottomStopChip.root);

        panel.addView(stopsRow);

        // 2. Gradient Toolbar (+ 3rd stop / Remove mid, Flip, Randomize)
        LinearLayout toolbar = new LinearLayout(dialog.getContext());
        toolbar.setOrientation(LinearLayout.HORIZONTAL);
        toolbar.setGravity(Gravity.CENTER_VERTICAL);
        LinearLayout.LayoutParams tbLp =
                new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        tbLp.topMargin = dialog.dp(8);
        toolbar.setLayoutParams(tbLp);

        dialog.toggleMidBtn = buildToolbarButton(LocketStrings.t("locket.3rd_stop"), this::toggleMidStop);
        LinearLayout.LayoutParams tmLp = new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1.2f);
        tmLp.setMarginEnd(dialog.dp(6));
        dialog.toggleMidBtn.setLayoutParams(tmLp);
        toolbar.addView(dialog.toggleMidBtn);

        TextView flipBtn = buildToolbarButton(LocketStrings.t("locket.flip"), this::flipGradientStops);
        flipBtn.setContentDescription(LocketStrings.t("locket.flip_top_and_bottom_gradient_stops"));
        LinearLayout.LayoutParams flipLp = new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 0.9f);
        flipLp.setMarginEnd(dialog.dp(6));
        flipBtn.setLayoutParams(flipLp);
        toolbar.addView(flipBtn);

        TextView shuffleBtn = buildToolbarButton(LocketStrings.t("locket.randomize"), this::shuffleHarmoniousGradient);
        shuffleBtn.setLayoutParams(new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 0.9f));
        toolbar.addView(shuffleBtn);

        panel.addView(toolbar);

        // 3. Embedded Accessible 2D HSV Color Picker + Hue bar + Hex input + 10 anchor dots
        dialog.colorPicker = new LocketHsvColorPickerView(dialog.getContext(), dialog.density, dialog.fontBold);
        LinearLayout.LayoutParams cpLp =
                new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        cpLp.topMargin = dialog.dp(10);
        dialog.colorPicker.setLayoutParams(cpLp);
        dialog.colorPicker.setOnColorChangedListener(dialog::onColorPickedFromPicker);
        panel.addView(dialog.colorPicker);

        // 4. Text Color Strip (Auto | White | Dark | Custom)
        TextView textColTitle = new TextView(dialog.getContext());
        textColTitle.setText(LocketStrings.t("locket.text_color"));
        textColTitle.setTextColor(LocketCustomCaptionsDialog.COLOR_WHITE_50);
        textColTitle.setTextSize(TypedValue.COMPLEX_UNIT_SP, 11f);
        textColTitle.setTypeface(dialog.fontBold);
        textColTitle.setLetterSpacing(0.08f);
        textColTitle.setTextAlignment(View.TEXT_ALIGNMENT_VIEW_START);
        LocketUiKit.setHeadingRole(textColTitle);
        LinearLayout.LayoutParams tcTitleLp =
                new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        tcTitleLp.topMargin = dialog.dp(12);
        tcTitleLp.bottomMargin = dialog.dp(6);
        textColTitle.setLayoutParams(tcTitleLp);
        panel.addView(textColTitle);

        LinearLayout textModeRow = new LinearLayout(dialog.getContext());
        textModeRow.setOrientation(LinearLayout.HORIZONTAL);
        textModeRow.setGravity(Gravity.CENTER_VERTICAL);
        textModeRow.setLayoutParams(new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.WRAP_CONTENT));

        int modeChipRadius = dialog.dp(10);
        dialog.textModeAutoBg = LocketUiKit.roundedRect(
                LocketCustomCaptionsDialog.COLOR_SUBCARD_BG, modeChipRadius, dialog.dp(1),
                LocketCustomCaptionsDialog.COLOR_WHITE_08);
        dialog.textModeAutoBtn = buildTextModeChip(
                LocketStrings.t("locket.auto"), dialog.textModeAutoBg,
                () -> selectTextMode(LocketCustomCaptionsDialog.TEXT_MODE_AUTO));
        LinearLayout.LayoutParams autoLp = new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f);
        autoLp.setMarginEnd(dialog.dp(6));
        dialog.textModeAutoBtn.setLayoutParams(autoLp);
        textModeRow.addView(dialog.textModeAutoBtn);

        dialog.textModeWhiteBg = LocketUiKit.roundedRect(
                LocketCustomCaptionsDialog.COLOR_SUBCARD_BG, modeChipRadius, dialog.dp(1),
                LocketCustomCaptionsDialog.COLOR_WHITE_08);
        dialog.textModeWhiteBtn = buildTextModeChip(
                LocketStrings.t("locket.white"), dialog.textModeWhiteBg,
                () -> selectTextMode(LocketCustomCaptionsDialog.TEXT_MODE_WHITE));
        LinearLayout.LayoutParams whiteLp = new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f);
        whiteLp.setMarginEnd(dialog.dp(6));
        dialog.textModeWhiteBtn.setLayoutParams(whiteLp);
        textModeRow.addView(dialog.textModeWhiteBtn);

        dialog.textModeDarkBg = LocketUiKit.roundedRect(
                LocketCustomCaptionsDialog.COLOR_SUBCARD_BG, modeChipRadius, dialog.dp(1),
                LocketCustomCaptionsDialog.COLOR_WHITE_08);
        dialog.textModeDarkBtn = buildTextModeChip(
                LocketStrings.t("locket.dark"), dialog.textModeDarkBg,
                () -> selectTextMode(LocketCustomCaptionsDialog.TEXT_MODE_DARK));
        LinearLayout.LayoutParams darkLp = new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f);
        darkLp.setMarginEnd(dialog.dp(6));
        dialog.textModeDarkBtn.setLayoutParams(darkLp);
        textModeRow.addView(dialog.textModeDarkBtn);

        dialog.textModeCustomBtn = new LinearLayout(dialog.getContext());
        dialog.textModeCustomBtn.setOrientation(LinearLayout.HORIZONTAL);
        dialog.textModeCustomBtn.setGravity(Gravity.CENTER);
        dialog.textModeCustomBtn.setMinimumHeight(dialog.dp(LocketUiKit.TOUCH_TARGET_DP));
        dialog.textModeCustomBtn.setPaddingRelative(dialog.dp(8), dialog.dp(8), dialog.dp(8), dialog.dp(8));
        dialog.textModeCustomBg = LocketUiKit.roundedRect(
                LocketCustomCaptionsDialog.COLOR_SUBCARD_BG, modeChipRadius, dialog.dp(1),
                LocketCustomCaptionsDialog.COLOR_WHITE_08);
        dialog.textModeCustomBtn.setBackground(
                LocketUiKit.rippleBackground(dialog.textModeCustomBg, modeChipRadius, LocketUiKit.COLOR_RIPPLE));
        dialog.textModeCustomBtn.setClickable(true);
        dialog.textModeCustomBtn.setFocusable(true);
        dialog.textModeCustomBtn.setContentDescription(LocketStrings.t("locket.custom_text_color"));
        dialog.textModeCustomBtn.setLayoutParams(
                new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1.15f));
        dialog.textModeCustomBtn.setOnClickListener(v -> selectTextMode(LocketCustomCaptionsDialog.TEXT_MODE_CUSTOM));

        dialog.textModeCustomDot = new View(dialog.getContext());
        dialog.textModeCustomDot.setImportantForAccessibility(View.IMPORTANT_FOR_ACCESSIBILITY_NO);
        dialog.textModeCustomDotBg = new GradientDrawable();
        dialog.textModeCustomDotBg.setShape(GradientDrawable.OVAL);
        dialog.textModeCustomDotBg.setColor(dialog.customTextColor);
        dialog.textModeCustomDotBg.setStroke(dialog.dp(1), LocketCustomCaptionsDialog.COLOR_WHITE_20);
        dialog.textModeCustomDot.setBackground(dialog.textModeCustomDotBg);
        LinearLayout.LayoutParams cDotLp = new LinearLayout.LayoutParams(dialog.dp(10), dialog.dp(10));
        cDotLp.setMarginEnd(dialog.dp(5));
        dialog.textModeCustomDot.setLayoutParams(cDotLp);
        dialog.textModeCustomBtn.addView(dialog.textModeCustomDot);

        dialog.textModeCustomLabel = new TextView(dialog.getContext());
        dialog.textModeCustomLabel.setText(LocketStrings.t("locket.custom"));
        dialog.textModeCustomLabel.setTextSize(TypedValue.COMPLEX_UNIT_SP, 12);
        dialog.textModeCustomLabel.setTypeface(dialog.fontBold);
        dialog.textModeCustomLabel.setImportantForAccessibility(View.IMPORTANT_FOR_ACCESSIBILITY_NO);
        dialog.textModeCustomBtn.addView(dialog.textModeCustomLabel);
        textModeRow.addView(dialog.textModeCustomBtn);

        panel.addView(textModeRow);
        return panel;
    }

    private StopChipViews buildStopChip(String label, Runnable onClick) {
        int radius = dialog.dp(12);
        LinearLayout chip = new LinearLayout(dialog.getContext());
        chip.setOrientation(LinearLayout.HORIZONTAL);
        chip.setGravity(Gravity.CENTER_VERTICAL);
        chip.setMinimumHeight(dialog.dp(LocketUiKit.TOUCH_TARGET_DP));
        chip.setContentDescription(LocketStrings.t("locket.s_gradient_color_stop", label));
        chip.setPaddingRelative(dialog.dp(9), dialog.dp(8), dialog.dp(9), dialog.dp(8));
        GradientDrawable bgDrawable = LocketUiKit.roundedRect(
                LocketCustomCaptionsDialog.COLOR_SUBCARD_BG, radius, dialog.dp(1),
                LocketCustomCaptionsDialog.COLOR_WHITE_08);
        chip.setBackground(LocketUiKit.rippleBackground(bgDrawable, radius, LocketUiKit.COLOR_RIPPLE));
        chip.setClickable(true);
        chip.setFocusable(true);
        chip.setOnClickListener(v -> onClick.run());

        View dot = new View(dialog.getContext());
        dot.setImportantForAccessibility(View.IMPORTANT_FOR_ACCESSIBILITY_NO);
        GradientDrawable dotDrawable = new GradientDrawable();
        dotDrawable.setShape(GradientDrawable.OVAL);
        dotDrawable.setStroke(dialog.dp(1), LocketCustomCaptionsDialog.COLOR_WHITE_20);
        dot.setBackground(dotDrawable);
        LinearLayout.LayoutParams dotLp = new LinearLayout.LayoutParams(dialog.dp(16), dialog.dp(16));
        dotLp.setMarginEnd(dialog.dp(7));
        dot.setLayoutParams(dotLp);
        chip.addView(dot);

        LinearLayout textCol = new LinearLayout(dialog.getContext());
        textCol.setOrientation(LinearLayout.VERTICAL);
        textCol.setImportantForAccessibility(View.IMPORTANT_FOR_ACCESSIBILITY_NO_HIDE_DESCENDANTS);
        textCol.setLayoutParams(new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));

        TextView titleView = new TextView(dialog.getContext());
        titleView.setText(LocketStrings.t(label));
        titleView.setTextColor(LocketCustomCaptionsDialog.COLOR_WHITE_60);
        titleView.setTextSize(TypedValue.COMPLEX_UNIT_SP, 11f);
        titleView.setTypeface(dialog.fontBold);
        titleView.setSingleLine(true);
        titleView.setTextAlignment(View.TEXT_ALIGNMENT_VIEW_START);
        textCol.addView(titleView);

        TextView hexView = new TextView(dialog.getContext());
        hexView.setTextColor(LocketCustomCaptionsDialog.COLOR_WHITE);
        hexView.setTextSize(TypedValue.COMPLEX_UNIT_SP, 11);
        hexView.setTypeface(Typeface.MONOSPACE, Typeface.BOLD);
        hexView.setSingleLine(true);
        hexView.setTextAlignment(View.TEXT_ALIGNMENT_VIEW_START);
        textCol.addView(hexView);

        chip.addView(textCol);
        return new StopChipViews(chip, bgDrawable, dot, dotDrawable, titleView, hexView);
    }

    private TextView buildToolbarButton(String label, Runnable action) {
        TextView btn = new TextView(dialog.getContext());
        btn.setText(LocketStrings.t(label));
        btn.setMinimumHeight(dialog.dp(LocketUiKit.TOUCH_TARGET_DP));
        btn.setTextColor(LocketCustomCaptionsDialog.COLOR_WHITE);
        btn.setTextSize(TypedValue.COMPLEX_UNIT_SP, 12.5f);
        btn.setTypeface(dialog.fontMedium);
        btn.setGravity(Gravity.CENTER);
        btn.setSingleLine(true);
        btn.setPaddingRelative(dialog.dp(10), dialog.dp(10), dialog.dp(10), dialog.dp(10));
        btn.setBackground(LocketUiKit.rippleBackground(
                dialog.buildSubCardBackground(), dialog.dp(12), LocketUiKit.COLOR_RIPPLE));
        btn.setClickable(true);
        LocketUiKit.setButtonRole(btn);
        btn.setOnClickListener(v -> action.run());
        return btn;
    }

    private TextView buildTextModeChip(String label, GradientDrawable persistentBg, Runnable action) {
        TextView chip = new TextView(dialog.getContext());
        chip.setText(LocketStrings.t(label));
        chip.setMinimumHeight(dialog.dp(LocketUiKit.TOUCH_TARGET_DP));
        chip.setTextSize(TypedValue.COMPLEX_UNIT_SP, 12.5f);
        chip.setTypeface(dialog.fontBold);
        chip.setGravity(Gravity.CENTER);
        chip.setSingleLine(true);
        chip.setPaddingRelative(dialog.dp(8), dialog.dp(10), dialog.dp(8), dialog.dp(10));
        chip.setBackground(LocketUiKit.rippleBackground(persistentBg, dialog.dp(10), LocketUiKit.COLOR_RIPPLE));
        chip.setClickable(true);
        chip.setFocusable(true);
        chip.setOnClickListener(v -> action.run());
        return chip;
    }

    void switchTab(int tab) {
        dialog.activeTab = tab;
        boolean presetsActive = (tab == LocketCustomCaptionsDialog.TAB_PRESETS);

        styleSegmentButton(dialog.presetsTabBtn, presetsActive);
        styleSegmentButton(dialog.customTabBtn, !presetsActive);

        dialog.presetsPanel.setVisibility(presetsActive ? View.VISIBLE : View.GONE);
        dialog.customPanel.setVisibility(presetsActive ? View.GONE : View.VISIBLE);

        if (!presetsActive) {
            refreshCustomControls();
        } else {
            dialog.refreshPresetChipsPackage();
        }
    }

    private void styleSegmentButton(TextView btn, boolean active) {
        int radius = dialog.dp(10);
        if (active) {
            GradientDrawable bg = LocketUiKit.roundedRect(
                    LocketCustomCaptionsDialog.COLOR_CARD_BG, radius, dialog.dp(1),
                    LocketCustomCaptionsDialog.COLOR_GOLD_STROKE);
            btn.setBackground(LocketUiKit.rippleBackground(bg, radius, LocketUiKit.COLOR_RIPPLE));
            btn.setTextColor(LocketCustomCaptionsDialog.COLOR_GOLD_LIGHT);
        } else {
            btn.setBackground(LocketUiKit.rippleBackground(null, radius, LocketUiKit.COLOR_RIPPLE));
            btn.setTextColor(LocketCustomCaptionsDialog.COLOR_WHITE_60);
        }
        LocketUiKit.setSelectedState(btn, active);
    }

    void applyPresetSelection(int index, boolean switchToCustom) {
        if (index < 0 || index >= PRESETS.length) {
            return;
        }
        dialog.selectedPresetIndex = index;
        GradientPreset p = PRESETS[index];
        dialog.topColor = LocketCaptionPresets.parseCssColorInt(p.fromHex, 0xFFFF512F);
        dialog.bottomColor = LocketCaptionPresets.parseCssColorInt(p.toHex, 0xFFF09819);
        dialog.hasMidStop = !p.midHex.isEmpty();
        if (dialog.hasMidStop) {
            dialog.midColor = LocketCaptionPresets.parseCssColorInt(
                    p.midHex, interpolateColor(dialog.topColor, dialog.bottomColor));
        }
        if (!dialog.hasMidStop && dialog.activeTarget == LocketCustomCaptionsDialog.TARGET_MID) {
            dialog.activeTarget = LocketCustomCaptionsDialog.TARGET_TOP;
        }
        dialog.refreshPresetChipsPackage();
        refreshCustomControls();
        dialog.updatePreview();
        if (switchToCustom) {
            switchTab(LocketCustomCaptionsDialog.TAB_CUSTOM);
        }
    }

    private void selectColorTarget(int target) {
        if (target == LocketCustomCaptionsDialog.TARGET_MID && !dialog.hasMidStop) {
            return;
        }
        dialog.activeTarget = target;
        refreshCustomControls();
    }

    private void toggleMidStop() {
        if (dialog.hasMidStop) {
            dialog.hasMidStop = false;
            if (dialog.activeTarget == LocketCustomCaptionsDialog.TARGET_MID) {
                dialog.activeTarget = LocketCustomCaptionsDialog.TARGET_TOP;
            }
        } else {
            dialog.hasMidStop = true;
            dialog.midColor = interpolateColor(dialog.topColor, dialog.bottomColor);
            dialog.activeTarget = LocketCustomCaptionsDialog.TARGET_MID;
        }
        dialog.selectedPresetIndex = -1;
        dialog.refreshPresetChipsPackage();
        refreshCustomControls();
        dialog.updatePreview();
    }

    private void flipGradientStops() {
        int tmp = dialog.topColor;
        dialog.topColor = dialog.bottomColor;
        dialog.bottomColor = tmp;
        dialog.selectedPresetIndex = -1;
        dialog.refreshPresetChipsPackage();
        refreshCustomControls();
        dialog.updatePreview();
    }

    private void shuffleHarmoniousGradient() {
        float baseHue = dialog.random.nextFloat() * 360f;
        float spread = 38f + dialog.random.nextFloat() * 44f;
        float dir = dialog.random.nextBoolean() ? 1f : -1f;
        float satA = 0.62f + dialog.random.nextFloat() * 0.30f;
        float valA = 0.72f + dialog.random.nextFloat() * 0.26f;
        float satB = 0.60f + dialog.random.nextFloat() * 0.32f;
        float valB = 0.66f + dialog.random.nextFloat() * 0.30f;

        dialog.topColor = Color.HSVToColor(0xFF, new float[] {baseHue, satA, valA});
        if (dialog.hasMidStop) {
            float midHue = wrapHue(baseHue + dir * spread);
            float botHue = wrapHue(baseHue + dir * spread * 2f);
            dialog.midColor = Color.HSVToColor(0xFF, new float[] {midHue, (satA + satB) * 0.5f, 0.85f});
            dialog.bottomColor = Color.HSVToColor(0xFF, new float[] {botHue, satB, valB});
        } else {
            float botHue = wrapHue(baseHue + dir * spread);
            dialog.bottomColor = Color.HSVToColor(0xFF, new float[] {botHue, satB, valB});
        }
        dialog.selectedPresetIndex = -1;
        dialog.refreshPresetChipsPackage();
        refreshCustomControls();
        dialog.updatePreview();
    }

    private void selectTextMode(int mode) {
        dialog.textMode = mode;
        if (mode == LocketCustomCaptionsDialog.TEXT_MODE_CUSTOM) {
            dialog.activeTarget = LocketCustomCaptionsDialog.TARGET_TEXT;
        } else if (dialog.activeTarget == LocketCustomCaptionsDialog.TARGET_TEXT) {
            dialog.activeTarget = LocketCustomCaptionsDialog.TARGET_TOP;
        }
        refreshCustomControls();
        dialog.updatePreview();
    }

    void refreshCustomControls() {
        dialog.midStopChip.root.setVisibility(dialog.hasMidStop ? View.VISIBLE : View.GONE);
        dialog.toggleMidBtn.setText(dialog.hasMidStop
                ? LocketStrings.t("locket.remove_mid")
                : LocketStrings.t("locket.3rd_stop"));
        refreshStopChips();
        refreshTextModeChips();
        if (dialog.colorPicker != null) {
            int pickerColor;
            if (dialog.activeTarget == LocketCustomCaptionsDialog.TARGET_MID && dialog.hasMidStop) {
                pickerColor = dialog.midColor;
            } else if (dialog.activeTarget == LocketCustomCaptionsDialog.TARGET_BOTTOM) {
                pickerColor = dialog.bottomColor;
            } else if (dialog.activeTarget == LocketCustomCaptionsDialog.TARGET_TEXT) {
                pickerColor = dialog.customTextColor;
            } else {
                pickerColor = dialog.topColor;
            }
            dialog.colorPicker.setColor(pickerColor);
        }
    }

    void refreshStopChips() {
        styleStopChip(dialog.topStopChip, dialog.topColor,
                dialog.activeTarget == LocketCustomCaptionsDialog.TARGET_TOP);
        styleStopChip(dialog.midStopChip, dialog.midColor,
                dialog.hasMidStop && dialog.activeTarget == LocketCustomCaptionsDialog.TARGET_MID);
        styleStopChip(dialog.bottomStopChip, dialog.bottomColor,
                dialog.activeTarget == LocketCustomCaptionsDialog.TARGET_BOTTOM);
    }

    private void styleStopChip(StopChipViews chip, int color, boolean active) {
        if (!chip.initialized || chip.lastActive != active) {
            chip.bgDrawable.setColor(active
                    ? LocketCustomCaptionsDialog.COLOR_GOLD_TINT
                    : LocketCustomCaptionsDialog.COLOR_SUBCARD_BG);
            chip.bgDrawable.setStroke(dialog.dp(active ? 2 : 1),
                    active ? LocketCustomCaptionsDialog.COLOR_GOLD : LocketCustomCaptionsDialog.COLOR_WHITE_08);
            chip.root.invalidate();
            chip.titleView.setTextColor(active
                    ? LocketCustomCaptionsDialog.COLOR_GOLD_LIGHT
                    : LocketCustomCaptionsDialog.COLOR_WHITE_60);
            LocketUiKit.setSelectedState(chip.root, active);
            chip.lastActive = active;
        }
        if (!chip.initialized || chip.lastColor != color) {
            chip.dotDrawable.setColor(color);
            chip.colorDot.invalidate();
            String hex = LocketHsvColorPickerView.formatHexRgb(color);
            chip.hexView.setText(hex);
            chip.root.setContentDescription(LocketStrings.t("locket.s_stop_s", chip.titleView.getText(), hex));
            chip.lastColor = color;
        }
        chip.initialized = true;
    }

    void refreshTextModeChips() {
        boolean editingTextColor = (dialog.activeTarget == LocketCustomCaptionsDialog.TARGET_TEXT);
        if (!dialog.textModeChipsInitialized
                || dialog.lastStyledTextMode != dialog.textMode
                || dialog.lastStyledEditingTextColor != editingTextColor) {
            styleTextModeChip(dialog.textModeAutoBtn, dialog.textModeAutoBg,
                    dialog.textMode == LocketCustomCaptionsDialog.TEXT_MODE_AUTO);
            styleTextModeChip(dialog.textModeWhiteBtn, dialog.textModeWhiteBg,
                    dialog.textMode == LocketCustomCaptionsDialog.TEXT_MODE_WHITE);
            styleTextModeChip(dialog.textModeDarkBtn, dialog.textModeDarkBg,
                    dialog.textMode == LocketCustomCaptionsDialog.TEXT_MODE_DARK);

            boolean customSelected = (dialog.textMode == LocketCustomCaptionsDialog.TEXT_MODE_CUSTOM);
            dialog.textModeCustomBg.setColor(customSelected
                    ? LocketCustomCaptionsDialog.COLOR_GOLD_TINT
                    : LocketCustomCaptionsDialog.COLOR_SUBCARD_BG);
            dialog.textModeCustomBg.setStroke(dialog.dp(editingTextColor ? 2 : 1),
                    customSelected
                            ? LocketCustomCaptionsDialog.COLOR_GOLD_STROKE
                            : LocketCustomCaptionsDialog.COLOR_WHITE_08);
            dialog.textModeCustomBtn.invalidate();
            dialog.textModeCustomLabel.setTextColor(customSelected
                    ? LocketCustomCaptionsDialog.COLOR_GOLD_LIGHT
                    : LocketCustomCaptionsDialog.COLOR_WHITE_60);
            LocketUiKit.setSelectedState(dialog.textModeCustomBtn, customSelected);

            dialog.lastStyledTextMode = dialog.textMode;
            dialog.lastStyledEditingTextColor = editingTextColor;
        }
        if (!dialog.textModeChipsInitialized || dialog.lastStyledCustomTextColor != dialog.customTextColor) {
            dialog.textModeCustomDotBg.setColor(dialog.customTextColor);
            dialog.textModeCustomDot.invalidate();
            dialog.textModeCustomBtn.setContentDescription(LocketStrings.t(
                    "locket.custom_text_color_s",
                    LocketHsvColorPickerView.formatHexRgb(dialog.customTextColor)));
            dialog.lastStyledCustomTextColor = dialog.customTextColor;
        }
        dialog.textModeChipsInitialized = true;
    }

    private void styleTextModeChip(TextView chip, GradientDrawable bg, boolean active) {
        bg.setColor(active ? LocketCustomCaptionsDialog.COLOR_GOLD_TINT : LocketCustomCaptionsDialog.COLOR_SUBCARD_BG);
        bg.setStroke(dialog.dp(1),
                active ? LocketCustomCaptionsDialog.COLOR_GOLD_STROKE : LocketCustomCaptionsDialog.COLOR_WHITE_08);
        chip.invalidate();
        chip.setTextColor(active
                ? LocketCustomCaptionsDialog.COLOR_GOLD_LIGHT
                : LocketCustomCaptionsDialog.COLOR_WHITE_60);
        LocketUiKit.setSelectedState(chip, active);
    }

    int matchPresetIndex(LocketCaptionPresets.CustomCard card) {
        for (int i = 0; i < PRESETS.length; i++) {
            GradientPreset p = PRESETS[i];
            if (p.fromHex.equalsIgnoreCase(card.fromHex)
                    && p.midHex.equalsIgnoreCase(card.midHex)
                    && p.toHex.equalsIgnoreCase(card.toHex)) {
                return i;
            }
        }
        return -1;
    }

    static int interpolateColor(int colorA, int colorB) {
        int r = (((colorA >> 16) & 0xFF) + ((colorB >> 16) & 0xFF)) / 2;
        int g = (((colorA >> 8) & 0xFF) + ((colorB >> 8) & 0xFF)) / 2;
        int b = ((colorA & 0xFF) + (colorB & 0xFF)) / 2;
        return 0xFF000000 | (r << 16) | (g << 8) | b;
    }

    private static float wrapHue(float hue) {
        float wrapped = hue % 360f;
        return wrapped < 0f ? wrapped + 360f : wrapped;
    }
}
