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
// Saved custom caption cards library, CRUD actions, patch presets view, and ambient preview glow.

package me.toidicakhia.extension.locket.captions;

import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Paint;
import android.graphics.RadialGradient;
import android.graphics.Shader;
import android.graphics.drawable.Drawable;
import android.graphics.drawable.GradientDrawable;
import android.text.TextUtils;
import android.util.TypedValue;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.widget.FrameLayout;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;
import java.util.List;
import me.toidicakhia.extension.locket.LocketSettings;
import me.toidicakhia.extension.locket.LocketStrings;
import me.toidicakhia.extension.locket.ui.LocketUiKit;

/**
 * Package-private helper managing saved custom caption cards, reordering, editing, deletion,
 * read-only patch presets, and the preview stage ambient glow for
 * {@link LocketCustomCaptionsDialog}.
 */
final class LocketCustomCaptionsLibrary {

    private final LocketCustomCaptionsDialog dialog;

    LocketCustomCaptionsLibrary(LocketCustomCaptionsDialog dialog) {
        this.dialog = dialog;
    }

    TextView buildClearAllButton() {
        TextView btn = new TextView(dialog.getContext());
        btn.setText(LocketStrings.t("locket.clear_all_cards"));
        btn.setMinimumHeight(dialog.dp(LocketUiKit.TOUCH_TARGET_DP));
        btn.setTextColor(LocketCustomCaptionsDialog.COLOR_DANGER);
        btn.setTextSize(TypedValue.COMPLEX_UNIT_SP, 14f);
        btn.setTypeface(dialog.fontBold);
        btn.setGravity(Gravity.CENTER);
        btn.setPaddingRelative(dialog.dp(16), dialog.dp(12), dialog.dp(16), dialog.dp(12));
        int radius = dialog.dp(14);
        GradientDrawable bg = LocketUiKit.roundedRect(
                LocketCustomCaptionsDialog.COLOR_DANGER_TINT, radius, dialog.dp(1),
                LocketCustomCaptionsDialog.COLOR_DANGER_STROKE);
        btn.setBackground(LocketUiKit.rippleBackground(bg, radius, LocketUiKit.COLOR_RIPPLE));
        btn.setClickable(true);
        LocketUiKit.setButtonRole(btn);
        LinearLayout.LayoutParams lp =
                new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        lp.topMargin = dialog.dp(10);
        btn.setLayoutParams(lp);
        btn.setOnClickListener(v -> confirmClearAll());
        return btn;
    }

    private void confirmClearAll() {
        if (dialog.cards.isEmpty() || !LocketUiKit.isActivityAlive(dialog.hostActivity)) {
            return;
        }
        LocketUiKit.showConfirmDialog(
                dialog.hostActivity,
                LocketStrings.t("locket.clear_all_custom_captions"),
                LocketStrings.t("locket.remove_all_d_saved_custom_caption_cards", dialog.cards.size()),
                LocketStrings.t("locket.clear_all"),
                true,
                () -> {
                    dialog.cards.clear();
                    dialog.editingIndex = -1;
                    dialog.textInput.setText("");
                    dialog.clearValidationError();
                    dialog.updateEditingChrome();
                    dialog.updateHeaderCounts();
                    persistChanges(false);
                    rebuildCardsList();
                    dialog.updatePreview();
                });
    }

    void saveOrAddCurrentCard() {
        boolean isEditing = dialog.editingIndex >= 0 && dialog.editingIndex < dialog.cards.size();
        if (!isEditing && dialog.cards.size() >= LocketCustomCaptionsDialog.MAX_CUSTOM_CARDS) {
            Toast.makeText(
                            dialog.hostActivity,
                            LocketStrings.t("locket.maximum_16_custom_caption_cards"),
                            Toast.LENGTH_SHORT)
                    .show();
            return;
        }
        String rawEmoji = dialog.emojiInput.getText() == null ? "" : dialog.emojiInput.getText().toString();
        String rawText = dialog.textInput.getText() == null ? "" : dialog.textInput.getText().toString();
        String validationError = LocketCustomCaptionsDialog.validateCaptionFields(rawEmoji, rawText);
        if (validationError != null) {
            boolean badEmoji = LocketCustomCaptionsDialog.containsForbiddenDelimiter(rawEmoji);
            boolean badText = LocketCustomCaptionsDialog.containsForbiddenDelimiter(rawText)
                    || rawText.trim().isEmpty();
            String errorId = LocketCustomCaptionsDialog.containsForbiddenDelimiter(rawEmoji)
                    || LocketCustomCaptionsDialog.containsForbiddenDelimiter(rawText)
                    ? "locket.characters_and_are_not_allowed_in_captions"
                    : "locket.please_enter_caption_text";
            dialog.showValidationError(errorId, badEmoji, badText);
            return;
        }
        dialog.clearValidationError();
        String emoji = rawEmoji.trim();
        String text = rawText.trim();
        String fromHex = LocketHsvColorPickerView.formatHexRgb(dialog.topColor);
        String midHex = dialog.hasMidStop ? LocketHsvColorPickerView.formatHexRgb(dialog.midColor) : "";
        String toHex = LocketHsvColorPickerView.formatHexRgb(dialog.bottomColor);
        String textColorHex = dialog.resolveActiveTextColorHex();

        LocketCaptionPresets.CustomCard built =
                new LocketCaptionPresets.CustomCard(emoji, text, fromHex, midHex, toHex, textColorHex);
        if (built.text.isEmpty()) {
            dialog.showValidationError("locket.please_enter_caption_text", false, true);
            return;
        }
        if (isEditing) {
            dialog.cards.set(dialog.editingIndex, built);
            dialog.editingIndex = -1;
        } else {
            dialog.cards.add(built);
        }
        dialog.textInput.setText("");
        dialog.clearValidationError();
        dialog.updateEditingChrome();
        dialog.updateHeaderCounts();
        persistChanges(true);
        rebuildCardsList();
        dialog.updatePreview();
    }

    private void startEditingCard(int idx) {
        if (idx < 0 || idx >= dialog.cards.size()) {
            return;
        }
        LocketCaptionPresets.CustomCard card = dialog.cards.get(idx);
        dialog.editingIndex = idx;
        dialog.emojiInput.setText(card.emoji);
        dialog.textInput.setText(card.text);
        dialog.textInput.setSelection(card.text.length());

        dialog.topColor = LocketCaptionPresets.parseCssColorInt(card.fromHex, 0xFFFF512F);
        dialog.bottomColor = LocketCaptionPresets.parseCssColorInt(card.toHex, 0xFFF09819);
        dialog.hasMidStop = card.midHex != null && !card.midHex.isEmpty();
        if (dialog.hasMidStop) {
            dialog.midColor = LocketCaptionPresets.parseCssColorInt(
                    card.midHex, LocketCustomCaptionsGradientControls.interpolateColor(
                            dialog.topColor, dialog.bottomColor));
        }

        String autoHex = LocketCaptionPresets.pickAutoTextColor(card.fromHex, card.midHex, card.toHex);
        if (autoHex.equalsIgnoreCase(card.textColorHex)) {
            dialog.textMode = LocketCustomCaptionsDialog.TEXT_MODE_AUTO;
        } else if (LocketCaptionPresets.DEFAULT_TEXT_COLOR.equalsIgnoreCase(card.textColorHex)) {
            dialog.textMode = LocketCustomCaptionsDialog.TEXT_MODE_WHITE;
        } else if (LocketCaptionPresets.AUTO_DARK_TEXT_COLOR.equalsIgnoreCase(card.textColorHex)) {
            dialog.textMode = LocketCustomCaptionsDialog.TEXT_MODE_DARK;
        } else {
            dialog.textMode = LocketCustomCaptionsDialog.TEXT_MODE_CUSTOM;
            dialog.customTextColor = 0xFF000000 | (card.toTextColorInt() & 0x00FFFFFF);
        }

        dialog.selectedPresetIndex = dialog.gradientControls.matchPresetIndex(card);
        dialog.activeTarget = LocketCustomCaptionsDialog.TARGET_TOP;
        dialog.updateEditingChrome();
        dialog.refreshPresetChipsPackage();
        dialog.gradientControls.refreshCustomControls();
        dialog.updatePreview();
        rebuildCardsList();
        if (dialog.mainScrollView != null) {
            dialog.mainScrollView.smoothScrollTo(0, 0);
        }
    }

    void cancelEditMode() {
        dialog.editingIndex = -1;
        dialog.textInput.setText("");
        dialog.updateEditingChrome();
        rebuildCardsList();
        dialog.updatePreview();
    }

    private void moveCard(int fromIdx, int toIdx) {
        if (fromIdx < 0 || fromIdx >= dialog.cards.size()
                || toIdx < 0 || toIdx >= dialog.cards.size() || fromIdx == toIdx) {
            return;
        }
        LocketCaptionPresets.CustomCard item = dialog.cards.remove(fromIdx);
        dialog.cards.add(toIdx, item);
        if (dialog.editingIndex == fromIdx) {
            dialog.editingIndex = toIdx;
            dialog.updateEditingChrome();
        } else if (dialog.editingIndex == toIdx) {
            dialog.editingIndex = fromIdx;
            dialog.updateEditingChrome();
        }
        persistChanges(false);
        rebuildCardsList();
    }

    private void confirmDeleteCard(int idx) {
        if (idx < 0 || idx >= dialog.cards.size() || !LocketUiKit.isActivityAlive(dialog.hostActivity)) {
            return;
        }
        final LocketCaptionPresets.CustomCard card = dialog.cards.get(idx);
        LocketUiKit.showConfirmDialog(
                dialog.hostActivity,
                LocketStrings.t("locket.delete_caption_card"),
                LocketStrings.t("locket.remove_s_from_your_custom_captions", card.text),
                LocketStrings.t("locket.delete"),
                true,
                () -> {
                    int currentIdx = -1;
                    for (int i = 0; i < dialog.cards.size(); i++) {
                        if (dialog.cards.get(i) == card) {
                            currentIdx = i;
                            break;
                        }
                    }
                    if (currentIdx >= 0) {
                        deleteCard(currentIdx);
                    }
                });
    }

    private void deleteCard(int idx) {
        if (idx < 0 || idx >= dialog.cards.size()) {
            return;
        }
        dialog.cards.remove(idx);
        if (dialog.editingIndex == idx) {
            dialog.editingIndex = -1;
            dialog.textInput.setText("");
            dialog.clearValidationError();
            dialog.updateEditingChrome();
        } else if (dialog.editingIndex > idx) {
            dialog.editingIndex--;
            dialog.updateEditingChrome();
        }
        dialog.updateHeaderCounts();
        persistChanges(false);
        rebuildCardsList();
        dialog.updatePreview();
    }

    private void persistChanges(boolean showConfirmation) {
        String encoded = LocketCaptionPresets.serializeCustomCards(dialog.cards);
        LocketSettings.CUSTOM_CAPTIONS_SPEC.set(dialog.hostActivity, encoded);
        boolean syncedLive = LocketCaptionPresets.pushLiveCustomCaptions();
        dialog.updateLiveSyncIndicators(syncedLive || LocketCaptionPresets.isLiveSyncAvailable());
        if (dialog.onChanged != null) {
            dialog.onChanged.run();
        }
        if (showConfirmation) {
            Toast.makeText(
                            dialog.hostActivity,
                            syncedLive
                            ? LocketStrings.t("locket.updated_live_in_the_caption_picker_2")
                            : LocketStrings.t("locket.saved_restart_locket_to_refresh_the_caption_picker"),
                            Toast.LENGTH_SHORT)
                    .show();
        }
    }

    View buildPatchPresetsSection() {
        List<LocketCaptionPresets.CustomCard> patchPresets =
                LocketCaptionPresets.parseCustomCards(LocketCaptionPresets.getPatchCustomPresets());
        if (patchPresets.isEmpty()) {
            return null;
        }
        LinearLayout section = new LinearLayout(dialog.getContext());
        section.setOrientation(LinearLayout.VERTICAL);
        section.setLayoutParams(new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.WRAP_CONTENT));

        section.addView(dialog.buildSectionHeader(LocketStrings.t("locket.patch_presets_d", patchPresets.size())));

        LinearLayout card = dialog.buildCard();
        card.setPaddingRelative(dialog.dp(14), dialog.dp(12), dialog.dp(14), dialog.dp(12));
        card.setLayoutParams(new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.WRAP_CONTENT));

        TextView note = new TextView(dialog.getContext());
        note.setText(LocketStrings.t("locket.preloaded_via_patch_option_read_only_merged_after_studio_car"));
        note.setTextColor(LocketCustomCaptionsDialog.COLOR_WHITE_50);
        note.setTextSize(TypedValue.COMPLEX_UNIT_SP, 12);
        note.setTypeface(dialog.fontMedium);
        note.setTextAlignment(View.TEXT_ALIGNMENT_VIEW_START);
        LinearLayout.LayoutParams noteLp =
                new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        noteLp.bottomMargin = dialog.dp(10);
        note.setLayoutParams(noteLp);
        card.addView(note);

        for (int i = 0; i < patchPresets.size(); i++) {
            LocketCaptionPresets.CustomCard preset = patchPresets.get(i);
            TextView pill = new TextView(dialog.getContext());
            pill.setText(LocketCustomCaptionsDialog.formatCardPillText(preset.emoji, preset.text));
            pill.setTextColor(preset.toTextColorInt());
            pill.setTextSize(TypedValue.COMPLEX_UNIT_SP, 13f);
            pill.setTypeface(dialog.fontBold);
            pill.setSingleLine(true);
            pill.setEllipsize(TextUtils.TruncateAt.END);
            pill.setPaddingRelative(dialog.dp(14), dialog.dp(7), dialog.dp(14), dialog.dp(7));
            GradientDrawable pbg =
                    new GradientDrawable(GradientDrawable.Orientation.TOP_BOTTOM, preset.toGradientColors());
            pbg.setCornerRadius(dialog.dp(18));
            pill.setBackground(pbg);
            LinearLayout.LayoutParams pillLp = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.WRAP_CONTENT,
                    ViewGroup.LayoutParams.WRAP_CONTENT);
            if (i > 0) {
                pillLp.topMargin = dialog.dp(8);
            }
            pill.setLayoutParams(pillLp);
            card.addView(pill);
        }

        section.addView(card);
        return section;
    }

    void rebuildCardsList() {
        dialog.listContainer.removeAllViews();
        if (dialog.cards.isEmpty()) {
            TextView empty = new TextView(dialog.getContext());
            empty.setText(LocketStrings.t("locket.no_custom_cards_yet_design_one_above_and_tap_add_card"));
            empty.setTextColor(LocketCustomCaptionsDialog.COLOR_WHITE_50);
            empty.setTextSize(TypedValue.COMPLEX_UNIT_SP, 13);
            empty.setTypeface(dialog.fontMedium);
            empty.setTextAlignment(View.TEXT_ALIGNMENT_VIEW_START);
            empty.setPaddingRelative(dialog.dp(16), dialog.dp(16), dialog.dp(16), dialog.dp(16));
            empty.setLayoutParams(new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT,
                    ViewGroup.LayoutParams.WRAP_CONTENT));
            dialog.listContainer.addView(empty);
            return;
        }
        for (int i = 0; i < dialog.cards.size(); i++) {
            final int idx = i;
            LocketCaptionPresets.CustomCard card = dialog.cards.get(i);
            if (i > 0) {
                View divider = new View(dialog.getContext());
                divider.setBackgroundColor(LocketCustomCaptionsDialog.COLOR_WHITE_08);
                LinearLayout.LayoutParams divLp = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, 1);
                divLp.setMarginStart(dialog.dp(14));
                divLp.setMarginEnd(dialog.dp(14));
                divider.setLayoutParams(divLp);
                dialog.listContainer.addView(divider);
            }

            LinearLayout row = new LinearLayout(dialog.getContext());
            row.setOrientation(LinearLayout.HORIZONTAL);
            row.setGravity(Gravity.CENTER_VERTICAL);
            row.setPaddingRelative(dialog.dp(12), dialog.dp(6), dialog.dp(4), dialog.dp(6));
            row.setLayoutParams(new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT,
                    ViewGroup.LayoutParams.WRAP_CONTENT));

            FrameLayout pillHolder = new FrameLayout(dialog.getContext());
            pillHolder.setMinimumHeight(dialog.dp(LocketUiKit.TOUCH_TARGET_DP));
            LinearLayout.LayoutParams holderLp =
                    new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f);
            holderLp.setMarginEnd(dialog.dp(4));
            pillHolder.setLayoutParams(holderLp);

            TextView pill = new TextView(dialog.getContext());
            pill.setText(LocketCustomCaptionsDialog.formatCardPillText(card.emoji, card.text));
            pill.setTextColor(card.toTextColorInt());
            pill.setTextSize(TypedValue.COMPLEX_UNIT_SP, 13.5f);
            pill.setTypeface(dialog.fontBold);
            pill.setSingleLine(true);
            pill.setEllipsize(TextUtils.TruncateAt.END);
            pill.setPaddingRelative(dialog.dp(14), dialog.dp(8), dialog.dp(14), dialog.dp(8));
            FrameLayout.LayoutParams pillLp = new FrameLayout.LayoutParams(ViewGroup.LayoutParams.WRAP_CONTENT,
                    ViewGroup.LayoutParams.WRAP_CONTENT, Gravity.START | Gravity.CENTER_VERTICAL);
            pill.setLayoutParams(pillLp);
            int pillRadius = dialog.dp(18);
            GradientDrawable pbg =
                    new GradientDrawable(GradientDrawable.Orientation.TOP_BOTTOM, card.toGradientColors());
            pbg.setCornerRadius(pillRadius);
            if (idx == dialog.editingIndex) {
                pbg.setStroke(dialog.dp(2), LocketCustomCaptionsDialog.COLOR_GOLD);
            }
            pill.setBackground(LocketUiKit.rippleBackground(pbg, pillRadius, LocketUiKit.COLOR_RIPPLE));
            pill.setClickable(true);
            pill.setContentDescription(LocketStrings.t("locket.edit_caption_card_s", card.text));
            LocketUiKit.setButtonRole(pill);
            pill.setOnClickListener(v -> startEditingCard(idx));
            pillHolder.addView(pill);
            row.addView(pillHolder);

            View upBtn = buildCompactActionBtn(
                    LocketUiKit.upDownChevronDrawable(dialog.getContext(), LocketCustomCaptionsDialog.COLOR_WHITE, true),
                    LocketCustomCaptionsDialog.COLOR_WHITE_08,
                    LocketStrings.t("locket.move_s_up", card.text));
            if (idx == 0) {
                upBtn.setAlpha(0.28f);
                upBtn.setEnabled(false);
            } else {
                upBtn.setOnClickListener(v -> moveCard(idx, idx - 1));
            }
            row.addView(upBtn);

            View downBtn = buildCompactActionBtn(
                    LocketUiKit.upDownChevronDrawable(dialog.getContext(), LocketCustomCaptionsDialog.COLOR_WHITE, false),
                    LocketCustomCaptionsDialog.COLOR_WHITE_08,
                    LocketStrings.t("locket.move_s_down", card.text));
            if (idx == dialog.cards.size() - 1) {
                downBtn.setAlpha(0.28f);
                downBtn.setEnabled(false);
            } else {
                downBtn.setOnClickListener(v -> moveCard(idx, idx + 1));
            }
            row.addView(downBtn);

            View delBtn = buildCompactActionBtn(
                    LocketUiKit.closeDrawable(
                            dialog.getContext(), LocketCustomCaptionsDialog.COLOR_DANGER, dialog.dp(16)),
                    LocketCustomCaptionsDialog.COLOR_DANGER_TINT,
                    LocketStrings.t("locket.delete_s", card.text));
            delBtn.setOnClickListener(v -> confirmDeleteCard(idx));
            row.addView(delBtn);

            dialog.listContainer.addView(row);
        }
    }

    private View buildCompactActionBtn(Drawable icon, int bgColor, String contentDesc) {
        int touchSize = dialog.dp(LocketUiKit.TOUCH_TARGET_DP);
        int visualSize = dialog.dp(32);

        GradientDrawable circle = new GradientDrawable();
        circle.setShape(GradientDrawable.OVAL);
        circle.setColor(bgColor);

        ImageView btn = new ImageView(dialog.getContext());
        btn.setImageDrawable(icon);
        btn.setScaleType(ImageView.ScaleType.CENTER);
        btn.setBackground(LocketUiKit.createInsetTouchTarget(circle, visualSize, touchSize));
        btn.setMinimumWidth(touchSize);
        btn.setMinimumHeight(touchSize);
        btn.setLayoutParams(new LinearLayout.LayoutParams(touchSize, touchSize));
        btn.setContentDescription(contentDesc);
        btn.setClickable(true);
        btn.setFocusable(true);
        LocketUiKit.setButtonRole(btn);
        return btn;
    }

    /** Subtle ambient radial glow behind the preview caption pill derived from the active stops. */
    static final class AmbientGlowView extends View {
        private final Paint topGlowPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
        private final Paint bottomGlowPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
        private int glowTop = 0xFFFF512F;
        private int glowBottom = 0xFFF09819;
        private int lastW = -1;
        private int lastH = -1;

        AmbientGlowView(Context context) {
            super(context);
        }

        void setGlowColors(int top, int bottom) {
            if (glowTop == top && glowBottom == bottom) {
                return;
            }
            glowTop = top;
            glowBottom = bottom;
            lastW = -1;
            invalidate();
        }

        private void ensureShaders(int w, int h) {
            if (w <= 0 || h <= 0 || (w == lastW && h == lastH)) {
                return;
            }
            float radius = Math.max(w * 0.55f, h * 0.95f);
            int topCenter = (0x30 << 24) | (glowTop & 0x00FFFFFF);
            int botCenter = (0x26 << 24) | (glowBottom & 0x00FFFFFF);
            topGlowPaint.setShader(
                    new RadialGradient(w * 0.36f, h * 0.25f, radius, topCenter, 0x00000000, Shader.TileMode.CLAMP));
            bottomGlowPaint.setShader(
                    new RadialGradient(w * 0.66f, h * 0.78f, radius, botCenter, 0x00000000, Shader.TileMode.CLAMP));
            lastW = w;
            lastH = h;
        }

        @Override
        protected void onDraw(Canvas canvas) {
            super.onDraw(canvas);
            int w = getWidth();
            int h = getHeight();
            if (w <= 0 || h <= 0) {
                return;
            }
            ensureShaders(w, h);
            canvas.drawRect(0f, 0f, w, h, topGlowPaint);
            canvas.drawRect(0f, 0f, w, h, bottomGlowPaint);
        }
    }
}
