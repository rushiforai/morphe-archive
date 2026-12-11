/*
 * KazeXor Patches — Copyright (C) 2026 k4z3x0r (https://github.com/k4z3x0r/kazexor-patches)
 * SPDX-License-Identifier: GPL-3.0-or-later
 *
 * Subject to GPL-3.0 Section 7(b) & 7(c) additional terms in NOTICE:
 * Any redistribution, fork, or derivative work MUST preserve this notice
 * and visibly credit https://github.com/k4z3x0r/kazexor-patches.
 */
package app.zaxor.extension.zalo.appearance;

import android.app.Dialog;
import android.content.Context;
import android.content.SharedPreferences;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.text.InputFilter;
import android.text.InputType;
import android.text.SpannableString;
import android.text.Spanned;
import android.text.style.ForegroundColorSpan;
import android.text.style.UnderlineSpan;
import android.util.TypedValue;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.view.Window;
import android.view.WindowManager;
import android.view.inputmethod.EditorInfo;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import app.zaxor.extension.zalo.settings.SettingsSearch;
import app.zaxor.extension.zalo.settings.ZaxorPrefs;
import app.zaxor.extension.zalo.ui.ZaloUi;

/**
 * Zaxor Settings rows and full 5-target interactive color-studio modal for {@link ChatTextColor}.
 * Features a live two-bubble chat preview, independent Outgoing/Incoming/Link text and
 * Outgoing/Incoming bubble-background tabs, 12 curated swatches, custom #RRGGBB hex input,
 * and instant reset — zero restart needed.
 */
public final class ChatTextColorPage {
    private ChatTextColorPage() { }

    private static final int TARGET_OUT = 0;
    private static final int TARGET_IN = 1;
    private static final int TARGET_LINK = 2;
    private static final int TARGET_BUBBLE_OUT = 3;
    private static final int TARGET_BUBBLE_IN = 4;
    private static final int TARGET_COUNT = 5;

    public static void addRows(LinearLayout list, Context context, boolean darkMode, boolean vietnamese) {
        SharedPreferences prefs = ZaxorPrefs.of(context);
        LinearLayout group = ZaloUi.linkedRows(list, context, darkMode);

        String toggleLabel = vietnamese ? "Đổi màu chữ & nền bong bóng chat" : "Custom chat text & bubble colors";
        String toggleNote = vietnamese
            ? "Đổi màu chữ gửi/nhận, đường link và màu nền bong bóng chat trực tiếp, không cần khởi động lại"
            : "Customize outgoing/incoming text, links, and bubble backgrounds live (no restart required)";
        String pickerTitle = vietnamese ? "Chọn màu chữ, nền bong bóng & xem trước" : "Pick text & bubble colors + preview";

        GradientDrawable swatch = circleSwatch(context, previewSwatchColor(context, darkMode), darkMode, false);
        View pickerRow = ZaloUi.row(context, pickerTitle, swatch, true, darkMode, null);
        TextView pickerLabel = ZaloUi.rowTitle(pickerRow);

        Runnable updateRow = () -> {
            boolean enabled = ChatTextColor.isEnabled(context);
            ZaloUi.setChildRowVisible(list, pickerRow, enabled, true);
            swatch.setColor(previewSwatchColor(context, darkMode));
            String outHex = ChatTextColor.formatHex(ChatTextColor.outgoingColor(context));
            String inHex = ChatTextColor.formatHex(ChatTextColor.incomingColor(context));
            String linkHex = ChatTextColor.formatHex(ChatTextColor.linkColor(context));
            String bgOutHex = ChatTextColor.formatHex(ChatTextColor.bubbleOutColor(context));
            String bgInHex = ChatTextColor.formatHex(ChatTextColor.bubbleInColor(context));
            StringBuilder summary = new StringBuilder();
            appendSummary(summary, vietnamese ? "Chữ gửi: " : "Out: ", outHex);
            appendSummary(summary, vietnamese ? "Chữ nhận: " : "In: ", inHex);
            appendSummary(summary, "Link: ", linkHex);
            appendSummary(summary, vietnamese ? "Nền gửi: " : "Out BG: ", bgOutHex);
            appendSummary(summary, vietnamese ? "Nền nhận: " : "In BG: ", bgInHex);
            String note = summary.length() > 0
                ? summary.toString()
                : (vietnamese ? "Chưa chọn màu riêng (đang dùng màu Zalo mặc định)" : "No custom colors picked yet (using Zalo defaults)");
            ZaloUi.setRowNote(pickerLabel, pickerTitle, note, darkMode);
        };

        View toggleRow = ZaloUi.toggleRow(group, context, toggleLabel, "edit",
            ChatTextColor.isEnabled(context), darkMode, (button, checked) -> {
                prefs.edit().putBoolean(ZaxorPrefs.CHAT_TEXT_COLOR_ENABLED, checked).apply();
                updateRow.run();
            });
        ZaloUi.setRowNote(ZaloUi.rowTitle(toggleRow), toggleLabel, toggleNote, darkMode);
        SettingsSearch.tagKeywords(toggleRow, "chat text color bubble background font colour mau chu nen tin nhan bong bong doi mau");

        pickerRow.setOnClickListener(view -> showPickerPage(context, darkMode, vietnamese, updateRow));
        SettingsSearch.tagKeywords(pickerRow, "chat text color bubble background picker hex preview mau chu nen bong bong");
        group.addView(pickerRow);
        updateRow.run();
    }

    private static void appendSummary(StringBuilder sb, String label, String hex) {
        if (hex.isEmpty()) return;
        if (sb.length() > 0) sb.append(" · ");
        sb.append(label).append(hex);
    }

    private static int previewSwatchColor(Context context, boolean darkMode) {
        int out = ChatTextColor.outgoingColor(context);
        if (out != 0) return out;
        int in = ChatTextColor.incomingColor(context);
        if (in != 0) return in;
        int link = ChatTextColor.linkColor(context);
        if (link != 0) return link;
        int bgOut = ChatTextColor.bubbleOutColor(context);
        if (bgOut != 0) return bgOut;
        int bgIn = ChatTextColor.bubbleInColor(context);
        if (bgIn != 0) return bgIn;
        return ZaloUi.accentColor(darkMode);
    }

    private static GradientDrawable circleSwatch(Context context, int fill, boolean darkMode, boolean selected) {
        GradientDrawable d = new GradientDrawable();
        d.setShape(GradientDrawable.OVAL);
        d.setColor(fill);
        int strokePx = ZaloUi.px(context, selected ? 3 : 1.5f);
        int idleStroke = darkMode ? 0x55FFFFFF : 0x44000000;
        int strokeColor = selected ? (darkMode ? 0xFFFFFFFF : 0xFF111827) : idleStroke;
        d.setStroke(strokePx, strokeColor);
        return d;
    }

    private static int contrastingMarkColor(int fill) {
        int r = Color.red(fill);
        int g = Color.green(fill);
        int b = Color.blue(fill);
        int luma = (r * 299 + g * 587 + b * 114) / 1000;
        return luma >= 150 ? 0xFF111827 : 0xFFFFFFFF;
    }

    /** Public entry point for Aurora X0R v5.0 Command Studios Deck. */
    public static void show(Context context, boolean darkMode, boolean vietnamese, Runnable onChanged) {
        showPickerPage(context, darkMode, vietnamese, onChanged != null ? onChanged : () -> {});
    }

    private static void showPickerPage(Context context, boolean darkMode, boolean vietnamese, Runnable onChanged) {
        Dialog page = ZaloUi.page(context, vietnamese ? "Màu chữ & bong bóng chat" : "Chat text & bubble colors", darkMode);
        LinearLayout list = page.findViewById(android.R.id.content).findViewWithTag("zaxor-list");
        SharedPreferences prefs = ZaxorPrefs.of(context);
        int pad = ZaloUi.px(context, 16);
        int[] activeTarget = { TARGET_OUT };

        // 1. Live 2-bubble chat preview card
        LinearLayout previewCard = new LinearLayout(context);
        previewCard.setOrientation(LinearLayout.VERTICAL);
        previewCard.setPadding(pad, pad, pad, pad);
        GradientDrawable cardBg = new GradientDrawable();
        cardBg.setCornerRadius(ZaloUi.px(context, 14));
        cardBg.setColor(darkMode ? 0xFF101216 : 0xFFE8EEF5);
        cardBg.setStroke(ZaloUi.px(context, 1), ZaloUi.divider(context, darkMode));
        previewCard.setBackground(cardBg);
        LinearLayout.LayoutParams cardLp = new LinearLayout.LayoutParams(
            ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        cardLp.setMargins(pad, pad, pad, ZaloUi.px(context, 12));
        list.addView(previewCard, cardLp);

        TextView previewHeader = new TextView(context);
        previewHeader.setText(vietnamese ? "XEM TRƯỚC TRỰC TIẾP" : "LIVE PREVIEW");
        previewHeader.setTextSize(TypedValue.COMPLEX_UNIT_SP, 11);
        previewHeader.setTypeface(Typeface.DEFAULT_BOLD);
        previewHeader.setTextColor(ZaloUi.secondaryText(darkMode));
        previewCard.addView(previewHeader);

        TextView inBubble = new TextView(context);
        inBubble.setTextSize(TypedValue.COMPLEX_UNIT_SP, 14.5f);
        inBubble.setPadding(ZaloUi.px(context, 12), ZaloUi.px(context, 9), ZaloUi.px(context, 12), ZaloUi.px(context, 9));
        GradientDrawable inBg = new GradientDrawable();
        inBg.setCornerRadius(ZaloUi.px(context, 14));
        inBg.setColor(darkMode ? 0xFF22262C : 0xFFFFFFFF);
        inBubble.setBackground(inBg);
        LinearLayout.LayoutParams inLp = new LinearLayout.LayoutParams(
            ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        inLp.gravity = Gravity.START;
        inLp.topMargin = ZaloUi.px(context, 10);
        inLp.rightMargin = ZaloUi.px(context, 36);
        previewCard.addView(inBubble, inLp);

        TextView outBubble = new TextView(context);
        outBubble.setTextSize(TypedValue.COMPLEX_UNIT_SP, 14.5f);
        outBubble.setPadding(ZaloUi.px(context, 12), ZaloUi.px(context, 9), ZaloUi.px(context, 12), ZaloUi.px(context, 9));
        GradientDrawable outBg = new GradientDrawable();
        outBg.setCornerRadius(ZaloUi.px(context, 14));
        outBg.setColor(darkMode ? 0xFF1A3A5C : 0xFFD5E9FF);
        outBubble.setBackground(outBg);
        LinearLayout.LayoutParams outLp = new LinearLayout.LayoutParams(
            ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        outLp.gravity = Gravity.END;
        outLp.topMargin = ZaloUi.px(context, 8);
        outLp.leftMargin = ZaloUi.px(context, 36);
        previewCard.addView(outBubble, outLp);

        // 2. Target selector tabs: Row 1 (Text: Out / In / Link) + Row 2 (Bubble BG: Out / In)
        LinearLayout textTabRow = new LinearLayout(context);
        textTabRow.setOrientation(LinearLayout.HORIZONTAL);
        LinearLayout.LayoutParams textTabLp = new LinearLayout.LayoutParams(
            ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        textTabLp.setMargins(pad, 0, pad, ZaloUi.px(context, 8));
        list.addView(textTabRow, textTabLp);

        LinearLayout bubbleTabRow = new LinearLayout(context);
        bubbleTabRow.setOrientation(LinearLayout.HORIZONTAL);
        LinearLayout.LayoutParams bubbleTabLp = new LinearLayout.LayoutParams(
            ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        bubbleTabLp.setMargins(pad, 0, pad, ZaloUi.px(context, 12));
        list.addView(bubbleTabRow, bubbleTabLp);

        String[] tabLabels = {
            vietnamese ? "Chữ gửi đi" : "Out text",
            vietnamese ? "Chữ nhận về" : "In text",
            vietnamese ? "Đường link" : "Links",
            vietnamese ? "Nền bong bóng gửi" : "Outgoing bubble",
            vietnamese ? "Nền bong bóng nhận" : "Incoming bubble",
        };
        TextView[] tabButtons = new TextView[TARGET_COUNT];
        for (int i = 0; i < TARGET_COUNT; i++) {
            final int idx = i;
            TextView chip = new TextView(context);
            chip.setText(tabLabels[i]);
            chip.setGravity(Gravity.CENTER);
            chip.setTextSize(TypedValue.COMPLEX_UNIT_SP, 12.5f);
            chip.setTypeface(Typeface.DEFAULT_BOLD);
            chip.setMinimumHeight(ZaloUi.px(context, 48));
            chip.setPadding(ZaloUi.px(context, 8), ZaloUi.px(context, 9), ZaloUi.px(context, 8), ZaloUi.px(context, 9));
            LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f);
            boolean firstInRow = (i == 0 || i == 3);
            if (!firstInRow) lp.leftMargin = ZaloUi.px(context, 8);
            (i < 3 ? textTabRow : bubbleTabRow).addView(chip, lp);
            tabButtons[i] = chip;
            chip.setTag(idx);
        }

        // 3. Status label + 12-color swatch grid (2 rows x 6 columns)
        TextView currentLabel = new TextView(context);
        currentLabel.setTextSize(TypedValue.COMPLEX_UNIT_SP, 13);
        currentLabel.setTextColor(ZaloUi.secondaryText(darkMode));
        LinearLayout.LayoutParams curLp = new LinearLayout.LayoutParams(
            ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        curLp.setMargins(pad, 0, pad, ZaloUi.px(context, 8));
        list.addView(currentLabel, curLp);

        TextView[] swatchDots = new TextView[ChatTextColor.PRESET_COLORS.length];
        View[] swatchCells = new View[ChatTextColor.PRESET_COLORS.length];
        for (int rowIdx = 0; rowIdx < 2; rowIdx++) {
            LinearLayout rowLayout = new LinearLayout(context);
            rowLayout.setOrientation(LinearLayout.HORIZONTAL);
            rowLayout.setGravity(Gravity.CENTER);
            LinearLayout.LayoutParams rlp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
            rlp.setMargins(pad, ZaloUi.px(context, 4), pad, ZaloUi.px(context, 4));
            list.addView(rowLayout, rlp);

            for (int col = 0; col < 6; col++) {
                final int presetIdx = rowIdx * 6 + col;
                final int colorVal = ChatTextColor.PRESET_COLORS[presetIdx];
                LinearLayout cell = new LinearLayout(context);
                cell.setGravity(Gravity.CENTER);
                cell.setMinimumHeight(ZaloUi.px(context, 48));
                cell.setContentDescription(ChatTextColor.presetName(presetIdx, vietnamese));
                cell.setTag(colorVal);
                TextView dot = new TextView(context);
                dot.setGravity(Gravity.CENTER);
                dot.setTextSize(TypedValue.COMPLEX_UNIT_SP, 16);
                dot.setTypeface(Typeface.DEFAULT_BOLD);
                int dotSize = ZaloUi.px(context, 38);
                cell.addView(dot, new LinearLayout.LayoutParams(dotSize, dotSize));
                rowLayout.addView(cell, new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));
                swatchDots[presetIdx] = dot;
                swatchCells[presetIdx] = cell;
            }
        }

        // 4. Custom #RRGGBB Hex input + Apply button
        LinearLayout hexRow = new LinearLayout(context);
        hexRow.setOrientation(LinearLayout.HORIZONTAL);
        hexRow.setGravity(Gravity.CENTER_VERTICAL);
        LinearLayout.LayoutParams hexLp = new LinearLayout.LayoutParams(
            ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        hexLp.setMargins(pad, ZaloUi.px(context, 14), pad, ZaloUi.px(context, 8));
        list.addView(hexRow, hexLp);

        EditText hexInput = new EditText(context);
        hexInput.setHint(vietnamese ? "Mã màu tùy chọn (#RRGGBB)" : "Custom hex (#RRGGBB)");
        hexInput.setSingleLine(true);
        hexInput.setImeOptions(EditorInfo.IME_ACTION_DONE);
        hexInput.setInputType(InputType.TYPE_CLASS_TEXT | InputType.TYPE_TEXT_FLAG_NO_SUGGESTIONS | InputType.TYPE_TEXT_FLAG_CAP_CHARACTERS);
        hexInput.setFilters(new InputFilter[] { new InputFilter.LengthFilter(16) });
        hexInput.setTextSize(TypedValue.COMPLEX_UNIT_SP, 14);
        hexInput.setTextColor(darkMode ? 0xFFF2F4F8 : 0xFF14181F);
        hexInput.setHintTextColor(ZaloUi.secondaryText(darkMode));
        hexInput.setMinimumHeight(ZaloUi.px(context, 48));
        hexInput.setPadding(ZaloUi.px(context, 12), ZaloUi.px(context, 10), ZaloUi.px(context, 12), ZaloUi.px(context, 10));
        GradientDrawable inputBg = new GradientDrawable();
        inputBg.setCornerRadius(ZaloUi.px(context, 10));
        inputBg.setColor(darkMode ? 0xFF1C2026 : 0xFFF3F5F8);
        inputBg.setStroke(ZaloUi.px(context, 1), ZaloUi.divider(context, darkMode));
        hexInput.setBackground(inputBg);
        hexRow.addView(hexInput, new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));

        TextView applyBtn = new TextView(context);
        applyBtn.setText(vietnamese ? "Áp dụng" : "Apply");
        applyBtn.setTextSize(TypedValue.COMPLEX_UNIT_SP, 14);
        applyBtn.setTypeface(Typeface.DEFAULT_BOLD);
        applyBtn.setTextColor(ZaloUi.onAccentColor(darkMode));
        applyBtn.setGravity(Gravity.CENTER);
        applyBtn.setMinimumHeight(ZaloUi.px(context, 48));
        applyBtn.setPadding(ZaloUi.px(context, 16), ZaloUi.px(context, 10), ZaloUi.px(context, 16), ZaloUi.px(context, 10));
        GradientDrawable applyBg = new GradientDrawable();
        applyBg.setCornerRadius(ZaloUi.px(context, 10));
        applyBg.setColor(ZaloUi.accentColor(darkMode));
        applyBtn.setBackground(applyBg);
        LinearLayout.LayoutParams btnLp = new LinearLayout.LayoutParams(
            ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        btnLp.leftMargin = ZaloUi.px(context, 8);
        hexRow.addView(applyBtn, btnLp);

        // 5. Reset rows
        View resetCurrentRow = ZaloUi.row(context,
            vietnamese ? "Dùng màu Zalo mặc định cho mục đang chọn" : "Use Zalo default for selected target",
            ZaloUi.zdsIcon(context, "auto_counter_clockwise", darkMode), false, darkMode, null);
        View resetAllRow = ZaloUi.row(context,
            vietnamese ? "Đặt lại tất cả màu chữ & nền bong bóng" : "Reset all text & bubble colors",
            ZaloUi.zdsIcon(context, "delete", darkMode), false, darkMode, null);
        list.addView(resetCurrentRow);
        list.addView(resetAllRow);

        Runnable refreshUi = () -> {
            int outCol = ChatTextColor.outgoingColor(context);
            int inCol = ChatTextColor.incomingColor(context);
            int linkCol = ChatTextColor.linkColor(context);
            int bubbleOutCol = ChatTextColor.bubbleOutColor(context);
            int bubbleInCol = ChatTextColor.bubbleInColor(context);
            int defaultText = darkMode ? 0xFFF2F4F8 : 0xFF14181F;
            int defaultLink = darkMode ? 0xFF66B2FF : 0xFF0068FF;
            int defaultInBg = darkMode ? 0xFF22262C : 0xFFFFFFFF;
            int defaultOutBg = darkMode ? 0xFF1A3A5C : 0xFFD5E9FF;

            int shownIn = inCol != 0 ? inCol : defaultText;
            int shownOut = outCol != 0 ? outCol : defaultText;
            int shownLink = linkCol != 0 ? linkCol : defaultLink;

            inBg.setColor(bubbleInCol != 0 ? bubbleInCol : defaultInBg);
            outBg.setColor(bubbleOutCol != 0 ? bubbleOutCol : defaultOutBg);

            String inBody = vietnamese
                ? "Chào bạn! Xem thử màu chữ, nền bong bóng & link zalo.me nhé"
                : "Hey! Previewing incoming bubble, text & zalo.me link";
            SpannableString inSpan = new SpannableString(inBody);
            int linkStart = inBody.indexOf("zalo.me");
            if (linkStart >= 0) {
                inSpan.setSpan(new ForegroundColorSpan(shownLink), linkStart, linkStart + 7, Spanned.SPAN_EXCLUSIVE_EXCLUSIVE);
                inSpan.setSpan(new UnderlineSpan(), linkStart, linkStart + 7, Spanned.SPAN_EXCLUSIVE_EXCLUSIVE);
            }
            inBubble.setTextColor(shownIn);
            inBubble.setText(inSpan);

            outBubble.setTextColor(shownOut);
            outBubble.setText(vietnamese
                ? "Đổi màu chữ & nền bong bóng sống luôn, khỏi cần khởi động lại!"
                : "Text & bubble colors update live with zero restart!");

            int activeColor;
            switch (activeTarget[0]) {
                case TARGET_IN: activeColor = inCol; break;
                case TARGET_LINK: activeColor = linkCol; break;
                case TARGET_BUBBLE_OUT: activeColor = bubbleOutCol; break;
                case TARGET_BUBBLE_IN: activeColor = bubbleInCol; break;
                default: activeColor = outCol; break;
            }
            int accent = ZaloUi.accentColor(darkMode);
            int onAccent = ZaloUi.onAccentColor(darkMode);
            for (int i = 0; i < TARGET_COUNT; i++) {
                boolean sel = activeTarget[0] == i;
                GradientDrawable bg = new GradientDrawable();
                bg.setCornerRadius(ZaloUi.px(context, 10));
                bg.setColor(sel ? accent : (darkMode ? 0xFF1E2229 : 0xFFEDEFF3));
                tabButtons[i].setBackground(bg);
                tabButtons[i].setTextColor(sel ? onAccent : (darkMode ? 0xFFD0D5DD : 0xFF344054));
            }

            String hexStr = ChatTextColor.formatHex(activeColor);
            currentLabel.setText(tabLabels[activeTarget[0]] + ": "
                + (hexStr.isEmpty() ? (vietnamese ? "Mặc định Zalo" : "Zalo default") : hexStr));
            hexInput.setText(hexStr);
            hexInput.setSelection(hexInput.getText().length());

            for (int i = 0; i < swatchDots.length; i++) {
                int c = ChatTextColor.PRESET_COLORS[i];
                boolean selected = activeColor == c;
                swatchDots[i].setBackground(circleSwatch(context, c, darkMode, selected));
                swatchDots[i].setText(selected ? "\u2713" : "");
                swatchDots[i].setTextColor(contrastingMarkColor(c));
            }
        };

        Runnable saveAndRefresh = () -> {
            refreshUi.run();
            if (onChanged != null) onChanged.run();
        };

        for (int i = 0; i < TARGET_COUNT; i++) {
            final int idx = i;
            tabButtons[i].setOnClickListener(v -> {
                activeTarget[0] = idx;
                refreshUi.run();
            });
        }

        for (int i = 0; i < swatchCells.length; i++) {
            final int colorVal = ChatTextColor.PRESET_COLORS[i];
            swatchCells[i].setOnClickListener(v -> {
                String key = keyForTarget(activeTarget[0]);
                prefs.edit()
                    .putBoolean(ZaxorPrefs.CHAT_TEXT_COLOR_ENABLED, true)
                    .putInt(key, colorVal)
                    .apply();
                saveAndRefresh.run();
            });
        }

        applyBtn.setOnClickListener(v -> {
            int parsed = ChatTextColor.parseHexColor(hexInput.getText().toString());
            if (parsed == 0) {
                Toast.makeText(context,
                    vietnamese ? "Mã màu không hợp lệ (ví dụ: #FF5500)" : "Invalid hex color (e.g. #FF5500)",
                    Toast.LENGTH_SHORT).show();
                return;
            }
            prefs.edit()
                .putBoolean(ZaxorPrefs.CHAT_TEXT_COLOR_ENABLED, true)
                .putInt(keyForTarget(activeTarget[0]), parsed)
                .apply();
            saveAndRefresh.run();
        });

        hexInput.setOnEditorActionListener((v, actionId, event) -> {
            if (actionId == EditorInfo.IME_ACTION_DONE || actionId == EditorInfo.IME_ACTION_GO) {
                applyBtn.performClick();
                return true;
            }
            return false;
        });

        resetCurrentRow.setOnClickListener(v -> {
            prefs.edit().remove(keyForTarget(activeTarget[0])).apply();
            saveAndRefresh.run();
        });

        resetAllRow.setOnClickListener(v -> {
            prefs.edit()
                .remove(ZaxorPrefs.CHAT_TEXT_COLOR_OUT)
                .remove(ZaxorPrefs.CHAT_TEXT_COLOR_IN)
                .remove(ZaxorPrefs.CHAT_TEXT_COLOR_LINK)
                .remove(ZaxorPrefs.CHAT_BUBBLE_COLOR_OUT)
                .remove(ZaxorPrefs.CHAT_BUBBLE_COLOR_IN)
                .apply();
            saveAndRefresh.run();
        });

        refreshUi.run();
        ZaloUi.trimGroupDividers(list);
        page.show();
        Window window = page.getWindow();
        if (window != null) {
            window.setLayout(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT);
            window.setSoftInputMode(WindowManager.LayoutParams.SOFT_INPUT_ADJUST_RESIZE);
        }
    }

    private static String keyForTarget(int target) {
        if (target == TARGET_IN) return ZaxorPrefs.CHAT_TEXT_COLOR_IN;
        if (target == TARGET_LINK) return ZaxorPrefs.CHAT_TEXT_COLOR_LINK;
        if (target == TARGET_BUBBLE_OUT) return ZaxorPrefs.CHAT_BUBBLE_COLOR_OUT;
        if (target == TARGET_BUBBLE_IN) return ZaxorPrefs.CHAT_BUBBLE_COLOR_IN;
        return ZaxorPrefs.CHAT_TEXT_COLOR_OUT;
    }
}
