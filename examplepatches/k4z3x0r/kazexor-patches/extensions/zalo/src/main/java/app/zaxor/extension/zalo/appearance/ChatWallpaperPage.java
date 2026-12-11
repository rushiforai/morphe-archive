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
import android.graphics.Outline;
import android.graphics.Typeface;
import android.graphics.drawable.Drawable;
import android.graphics.drawable.GradientDrawable;
import android.text.InputFilter;
import android.text.InputType;
import android.util.TypedValue;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.view.ViewOutlineProvider;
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
 * Full-screen interactive Wallpaper Studio modal for {@link ChatWallpaper}:
 * live 2-bubble preview, 4 modes (Default / Solid / Doodle / Photo), 12 curated swatches,
 * custom #RRGGBB hex input, dim scrim selector (0–65%), and instant live apply.
 */
public final class ChatWallpaperPage {
    private ChatWallpaperPage() { }

    public static void addRow(LinearLayout list, Context context, boolean darkMode, boolean vietnamese) {
        String title = vietnamese ? "Hình nền khung trò chuyện" : "Custom chat wallpaper";
        GradientDrawable swatch = circleSwatch(context, previewSwatchColor(context, darkMode), darkMode, false);
        View row = ZaloUi.row(context, title, swatch, true, darkMode, null);
        TextView label = ZaloUi.rowTitle(row);

        Runnable updateRow = () -> {
            swatch.setColor(previewSwatchColor(context, darkMode));
            int mode = ChatWallpaper.currentMode(context);
            int dim = ChatWallpaper.currentDim(context);
            String note;
            if (mode == ChatWallpaper.MODE_SOLID) {
                String hex = ChatWallpaper.formatHex(ChatWallpaper.effectiveBaseColor(context, darkMode));
                note = (vietnamese ? "Màu đơn sắc · " : "Solid color · ") + hex
                    + (dim > 0 ? (" · " + (vietnamese ? "Làm tối " : "Dim ") + dim + "%") : "");
            } else if (mode == ChatWallpaper.MODE_DOODLE) {
                String hex = ChatWallpaper.formatHex(ChatWallpaper.effectiveBaseColor(context, darkMode));
                note = (vietnamese ? "Hoa văn Doodle · " : "Doodle pattern · ") + hex
                    + (dim > 0 ? (" · " + (vietnamese ? "Làm tối " : "Dim ") + dim + "%") : "");
            } else if (mode == ChatWallpaper.MODE_PHOTO) {
                note = (vietnamese ? "Ảnh thư viện riêng" : "Custom gallery photo")
                    + (dim > 0 ? (" · " + (vietnamese ? "Làm tối " : "Dim ") + dim + "%") : "");
            } else {
                note = vietnamese ? "Mặc định của Zalo (chạm để tùy chỉnh màu, hoa văn hoặc ảnh)"
                    : "Zalo default (tap to pick solid color, doodle pattern, or photo)";
            }
            ZaloUi.setRowNote(label, title, note, darkMode);
        };

        row.setOnClickListener(view -> showStudioPage(context, darkMode, vietnamese, updateRow));
        SettingsSearch.tagKeywords(row, "chat wallpaper background photo doodle solid dim hinh nen khung tro chuyen anh nen");
        list.addView(row);
        updateRow.run();
    }

    private static int previewSwatchColor(Context context, boolean darkMode) {
        int mode = ChatWallpaper.currentMode(context);
        if (mode == ChatWallpaper.MODE_SOLID || mode == ChatWallpaper.MODE_DOODLE) {
            return ChatWallpaper.effectiveBaseColor(context, darkMode);
        }
        return ZaloUi.accentColor(darkMode);
    }

    private static GradientDrawable circleSwatch(Context context, int fill, boolean darkMode, boolean selected) {
        GradientDrawable d = new GradientDrawable();
        d.setShape(GradientDrawable.OVAL);
        d.setColor(fill);
        int strokePx = ZaloUi.px(context, selected ? 3 : 1.5f);
        int idleStroke = darkMode ? 0x55FFFFFF : 0x44000000;
        d.setStroke(strokePx, selected ? (darkMode ? 0xFFFFFFFF : 0xFF111827) : idleStroke);
        return d;
    }

    private static int contrastingMarkColor(int fill) {
        int luma = (Color.red(fill) * 299 + Color.green(fill) * 587 + Color.blue(fill) * 114) / 1000;
        return luma >= 150 ? 0xFF111827 : 0xFFFFFFFF;
    }

    /** Public entry point for Aurora X0R v5.0 Command Studios Deck. */
    public static void show(Context context, boolean darkMode, boolean vietnamese, Runnable onChanged) {
        showStudioPage(context, darkMode, vietnamese, onChanged != null ? onChanged : () -> {});
    }

    private static void showStudioPage(Context context, boolean darkMode, boolean vietnamese, Runnable onChanged) {
        Dialog page = ZaloUi.page(context, vietnamese ? "Hình nền khung chat" : "Chat wallpaper studio", darkMode);
        LinearLayout list = page.findViewById(android.R.id.content).findViewWithTag("zaxor-list");
        SharedPreferences prefs = ZaxorPrefs.of(context);
        int pad = ZaloUi.px(context, 16);

        // 1. Live 2-bubble wallpaper preview card
        LinearLayout previewCard = new LinearLayout(context);
        previewCard.setOrientation(LinearLayout.VERTICAL);
        previewCard.setPadding(pad, pad, pad, pad);
        previewCard.setMinimumHeight(ZaloUi.px(context, 148));
        final float previewRadius = ZaloUi.px(context, 14);
        previewCard.setOutlineProvider(new ViewOutlineProvider() {
            @Override
            public void getOutline(View view, Outline outline) {
                outline.setRoundRect(0, 0, view.getWidth(), view.getHeight(), previewRadius);
            }
        });
        previewCard.setClipToOutline(true);
        LinearLayout.LayoutParams cardLp = new LinearLayout.LayoutParams(
            ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        cardLp.setMargins(pad, pad, pad, ZaloUi.px(context, 14));
        list.addView(previewCard, cardLp);

        TextView inBubble = new TextView(context);
        inBubble.setText(vietnamese ? "Hình nền chat mới nhìn xịn quá!" : "This custom chat background looks awesome!");
        inBubble.setTextSize(TypedValue.COMPLEX_UNIT_SP, 14);
        inBubble.setTextColor(darkMode ? 0xFFF3F4F6 : 0xFF111827);
        inBubble.setPadding(ZaloUi.px(context, 12), ZaloUi.px(context, 9), ZaloUi.px(context, 12), ZaloUi.px(context, 9));
        GradientDrawable inBg = new GradientDrawable();
        inBg.setCornerRadius(ZaloUi.px(context, 14));
        inBg.setColor(darkMode ? 0xFF22262C : 0xFFFFFFFF);
        inBubble.setBackground(inBg);
        LinearLayout.LayoutParams inLp = new LinearLayout.LayoutParams(
            ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        inLp.gravity = Gravity.START;
        inLp.rightMargin = ZaloUi.px(context, 36);
        previewCard.addView(inBubble, inLp);

        TextView outBubble = new TextView(context);
        outBubble.setText(vietnamese ? "Áp dụng ngay lập tức, không cần khởi động lại." : "Applies live right away, no restart needed.");
        outBubble.setTextSize(TypedValue.COMPLEX_UNIT_SP, 14);
        outBubble.setTextColor(darkMode ? 0xFFEAF3FF : 0xFF0A192F);
        outBubble.setPadding(ZaloUi.px(context, 12), ZaloUi.px(context, 9), ZaloUi.px(context, 12), ZaloUi.px(context, 9));
        GradientDrawable outBg = new GradientDrawable();
        outBg.setCornerRadius(ZaloUi.px(context, 14));
        outBg.setColor(darkMode ? 0xFF1A3A5C : 0xFFD5E9FF);
        outBubble.setBackground(outBg);
        LinearLayout.LayoutParams outLp = new LinearLayout.LayoutParams(
            ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        outLp.gravity = Gravity.END;
        outLp.topMargin = ZaloUi.px(context, 10);
        outLp.leftMargin = ZaloUi.px(context, 36);
        previewCard.addView(outBubble, outLp);

        // 2. Mode selector chips (2x2 grid for clean 48dp touch targets)
        int[] modes = { ChatWallpaper.MODE_DEFAULT, ChatWallpaper.MODE_SOLID, ChatWallpaper.MODE_DOODLE, ChatWallpaper.MODE_PHOTO };
        String[] modeLabels = {
            vietnamese ? "Mặc định" : "Default",
            vietnamese ? "Màu đơn sắc" : "Solid color",
            vietnamese ? "Hoa văn Doodle" : "Doodle pattern",
            vietnamese ? "Ảnh thư viện" : "Gallery photo"
        };
        TextView[] modeChips = new TextView[modes.length];
        for (int r = 0; r < 2; r++) {
            LinearLayout row = new LinearLayout(context);
            row.setOrientation(LinearLayout.HORIZONTAL);
            LinearLayout.LayoutParams rlp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
            rlp.setMargins(pad, 0, pad, ZaloUi.px(context, 8));
            list.addView(row, rlp);
            for (int c = 0; c < 2; c++) {
                int idx = r * 2 + c;
                TextView chip = new TextView(context);
                chip.setText(modeLabels[idx]);
                chip.setGravity(Gravity.CENTER);
                chip.setTextSize(TypedValue.COMPLEX_UNIT_SP, 13);
                chip.setTypeface(Typeface.DEFAULT_BOLD);
                chip.setMinimumHeight(ZaloUi.px(context, 48));
                chip.setPadding(ZaloUi.px(context, 10), ZaloUi.px(context, 10), ZaloUi.px(context, 10), ZaloUi.px(context, 10));
                LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f);
                if (c > 0) lp.leftMargin = ZaloUi.px(context, 8);
                row.addView(chip, lp);
                modeChips[idx] = chip;
            }
        }

        // 3. Curated 12-swatch palette
        TextView paletteTitle = new TextView(context);
        paletteTitle.setText(vietnamese ? "Bảng màu nền (cho Màu đơn sắc & Hoa văn Doodle)" : "Background palette (Solid & Doodle)");
        paletteTitle.setTextSize(TypedValue.COMPLEX_UNIT_SP, 13);
        paletteTitle.setTextColor(ZaloUi.secondaryText(darkMode));
        LinearLayout.LayoutParams ptLp = new LinearLayout.LayoutParams(
            ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        ptLp.setMargins(pad, ZaloUi.px(context, 6), pad, ZaloUi.px(context, 6));
        list.addView(paletteTitle, ptLp);

        TextView[] swatchDots = new TextView[ChatWallpaper.PRESET_COLORS.length];
        View[] swatchCells = new View[ChatWallpaper.PRESET_COLORS.length];
        for (int r = 0; r < 2; r++) {
            LinearLayout row = new LinearLayout(context);
            row.setOrientation(LinearLayout.HORIZONTAL);
            row.setGravity(Gravity.CENTER);
            LinearLayout.LayoutParams rlp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
            rlp.setMargins(pad, ZaloUi.px(context, 4), pad, ZaloUi.px(context, 4));
            list.addView(row, rlp);
            for (int c = 0; c < 6; c++) {
                int idx = r * 6 + c;
                int colorVal = ChatWallpaper.PRESET_COLORS[idx];
                LinearLayout cell = new LinearLayout(context);
                cell.setGravity(Gravity.CENTER);
                cell.setMinimumHeight(ZaloUi.px(context, 48));
                TextView dot = new TextView(context);
                dot.setGravity(Gravity.CENTER);
                dot.setTextSize(TypedValue.COMPLEX_UNIT_SP, 15);
                dot.setTypeface(Typeface.DEFAULT_BOLD);
                cell.addView(dot, new LinearLayout.LayoutParams(ZaloUi.px(context, 38), ZaloUi.px(context, 38)));
                row.addView(cell, new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));
                swatchDots[idx] = dot;
                swatchCells[idx] = cell;
            }
        }

        // 4. Custom #RRGGBB hex input
        LinearLayout hexRow = new LinearLayout(context);
        hexRow.setOrientation(LinearLayout.HORIZONTAL);
        hexRow.setGravity(Gravity.CENTER_VERTICAL);
        LinearLayout.LayoutParams hrLp = new LinearLayout.LayoutParams(
            ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        hrLp.setMargins(pad, ZaloUi.px(context, 8), pad, ZaloUi.px(context, 10));
        list.addView(hexRow, hrLp);

        EditText hexInput = new EditText(context);
        hexInput.setHint("#0E1621");
        hexInput.setSingleLine(true);
        hexInput.setInputType(InputType.TYPE_CLASS_TEXT | InputType.TYPE_TEXT_FLAG_NO_SUGGESTIONS | InputType.TYPE_TEXT_FLAG_CAP_CHARACTERS);
        hexInput.setImeOptions(EditorInfo.IME_ACTION_DONE);
        hexInput.setFilters(new InputFilter[] { new InputFilter.LengthFilter(7) });
        hexInput.setMinimumHeight(ZaloUi.px(context, 48));
        hexInput.setTextColor(darkMode ? 0xFFFFFFFF : 0xFF111827);
        hexInput.setHintTextColor(ZaloUi.secondaryText(darkMode));
        hexInput.setPadding(ZaloUi.px(context, 12), ZaloUi.px(context, 10), ZaloUi.px(context, 12), ZaloUi.px(context, 10));
        GradientDrawable inputBg = new GradientDrawable();
        inputBg.setCornerRadius(ZaloUi.px(context, 10));
        inputBg.setColor(darkMode ? 0xFF1F2329 : 0xFFF3F5F8);
        inputBg.setStroke(ZaloUi.px(context, 1), ZaloUi.divider(context, darkMode));
        hexInput.setBackground(inputBg);
        hexRow.addView(hexInput, new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));

        TextView applyHexBtn = ZaloUi.button(context, vietnamese ? "Áp dụng" : "Apply", true, darkMode);
        applyHexBtn.setMinimumHeight(ZaloUi.px(context, 48));
        LinearLayout.LayoutParams ahLp = new LinearLayout.LayoutParams(
            ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        ahLp.leftMargin = ZaloUi.px(context, 8);
        hexRow.addView(applyHexBtn, ahLp);

        // 5. Dim scrim selector (0% / 25% / 45% / 65%)
        TextView dimTitle = new TextView(context);
        dimTitle.setText(vietnamese ? "Độ làm tối nền (giúp chữ dễ đọc hơn)" : "Wallpaper dim scrim (for text contrast)");
        dimTitle.setTextSize(TypedValue.COMPLEX_UNIT_SP, 13);
        dimTitle.setTextColor(ZaloUi.secondaryText(darkMode));
        LinearLayout.LayoutParams dtLp = new LinearLayout.LayoutParams(
            ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        dtLp.setMargins(pad, ZaloUi.px(context, 4), pad, ZaloUi.px(context, 6));
        list.addView(dimTitle, dtLp);

        int[] dimLevels = { 0, 25, 45, 65 };
        TextView[] dimChips = new TextView[dimLevels.length];
        LinearLayout dimRow = new LinearLayout(context);
        dimRow.setOrientation(LinearLayout.HORIZONTAL);
        LinearLayout.LayoutParams drLp = new LinearLayout.LayoutParams(
            ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        drLp.setMargins(pad, 0, pad, ZaloUi.px(context, 12));
        list.addView(dimRow, drLp);
        for (int i = 0; i < dimLevels.length; i++) {
            TextView chip = new TextView(context);
            chip.setText(dimLevels[i] + "%");
            chip.setGravity(Gravity.CENTER);
            chip.setTextSize(TypedValue.COMPLEX_UNIT_SP, 13);
            chip.setTypeface(Typeface.DEFAULT_BOLD);
            chip.setMinimumHeight(ZaloUi.px(context, 48));
            LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f);
            if (i > 0) lp.leftMargin = ZaloUi.px(context, 8);
            dimRow.addView(chip, lp);
            dimChips[i] = chip;
        }

        // 6. Gallery photo & reset action buttons
        LinearLayout actions = new LinearLayout(context);
        actions.setOrientation(LinearLayout.HORIZONTAL);
        LinearLayout.LayoutParams acLp = new LinearLayout.LayoutParams(
            ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        acLp.setMargins(pad, ZaloUi.px(context, 4), pad, ZaloUi.px(context, 20));
        list.addView(actions, acLp);

        TextView pickPhotoBtn = ZaloUi.button(context, vietnamese ? "Chọn ảnh thư viện" : "Pick gallery photo", true, darkMode);
        pickPhotoBtn.setMinimumHeight(ZaloUi.px(context, 48));
        actions.addView(pickPhotoBtn, new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));

        TextView resetBtn = ZaloUi.button(context, vietnamese ? "Khôi phục mặc định" : "Reset default", false, darkMode);
        resetBtn.setMinimumHeight(ZaloUi.px(context, 48));
        LinearLayout.LayoutParams rsLp = new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f);
        rsLp.leftMargin = ZaloUi.px(context, 8);
        actions.addView(resetBtn, rsLp);

        Runnable render = () -> {
            int mode = ChatWallpaper.currentMode(context);
            int color = ChatWallpaper.effectiveBaseColor(context, darkMode);
            int dim = ChatWallpaper.currentDim(context);
            int accent = ZaloUi.accentColor(darkMode);
            int onAccent = ZaloUi.onAccentColor(darkMode);
            int idleBg = darkMode ? 0xFF23262C : 0xFFF0F2F5;
            int idleText = darkMode ? 0xFFD4D8E0 : 0xFF3D4552;

            Drawable previewBg = ChatWallpaper.buildDrawable(context, darkMode);
            if (previewBg != null) {
                previewCard.setBackground(previewBg);
            } else {
                GradientDrawable defBg = new GradientDrawable();
                defBg.setCornerRadius(ZaloUi.px(context, 14));
                defBg.setColor(darkMode ? 0xFF101216 : 0xFFE8EEF5);
                defBg.setStroke(ZaloUi.px(context, 1), ZaloUi.divider(context, darkMode));
                previewCard.setBackground(defBg);
            }

            for (int i = 0; i < modes.length; i++) {
                boolean active = modes[i] == mode;
                GradientDrawable bg = new GradientDrawable();
                bg.setCornerRadius(ZaloUi.px(context, 10));
                bg.setColor(active ? accent : idleBg);
                modeChips[i].setBackground(bg);
                modeChips[i].setTextColor(active ? onAccent : idleText);
            }

            for (int i = 0; i < ChatWallpaper.PRESET_COLORS.length; i++) {
                int c = ChatWallpaper.PRESET_COLORS[i];
                boolean selected = (mode == ChatWallpaper.MODE_SOLID || mode == ChatWallpaper.MODE_DOODLE) && c == color;
                swatchDots[i].setBackground(circleSwatch(context, c, darkMode, selected));
                swatchDots[i].setText(selected ? "✓" : "");
                swatchDots[i].setTextColor(contrastingMarkColor(c));
            }

            if (!hexInput.hasFocus()) {
                hexInput.setText(ChatWallpaper.formatHex(color));
            }

            for (int i = 0; i < dimLevels.length; i++) {
                boolean active = dimLevels[i] == dim;
                GradientDrawable bg = new GradientDrawable();
                bg.setCornerRadius(ZaloUi.px(context, 10));
                bg.setColor(active ? accent : idleBg);
                dimChips[i].setBackground(bg);
                dimChips[i].setTextColor(active ? onAccent : idleText);
            }

            if (onChanged != null) onChanged.run();
        };

        for (int i = 0; i < modes.length; i++) {
            final int targetMode = modes[i];
            modeChips[i].setOnClickListener(v -> {
                if (targetMode == ChatWallpaper.MODE_PHOTO && !ChatWallpaper.hasSavedPhoto(context)) {
                    if (!ChatWallpaper.pickPhoto(context, render)) {
                        Toast.makeText(context,
                            vietnamese ? "Không thể mở thư viện ảnh" : "Cannot open image picker",
                            Toast.LENGTH_SHORT).show();
                    }
                    return;
                }
                prefs.edit().putInt(ZaxorPrefs.CHAT_WALLPAPER_MODE, targetMode).apply();
                ChatWallpaper.refreshAll();
                render.run();
            });
        }

        for (int i = 0; i < swatchCells.length; i++) {
            final int colorVal = ChatWallpaper.PRESET_COLORS[i];
            swatchCells[i].setOnClickListener(v -> {
                int mode = ChatWallpaper.currentMode(context);
                int nextMode = mode == ChatWallpaper.MODE_DOODLE ? ChatWallpaper.MODE_DOODLE : ChatWallpaper.MODE_SOLID;
                prefs.edit()
                    .putInt(ZaxorPrefs.CHAT_WALLPAPER_COLOR, colorVal)
                    .putInt(ZaxorPrefs.CHAT_WALLPAPER_MODE, nextMode)
                    .apply();
                ChatWallpaper.refreshAll();
                render.run();
            });
        }

        Runnable applyHex = () -> {
            int parsed = ChatWallpaper.parseHex(hexInput.getText().toString());
            if (parsed == 0) {
                Toast.makeText(context,
                    vietnamese ? "Mã màu không hợp lệ (ví dụ #0E1621)" : "Invalid hex color (e.g. #0E1621)",
                    Toast.LENGTH_SHORT).show();
                return;
            }
            int mode = ChatWallpaper.currentMode(context);
            int nextMode = mode == ChatWallpaper.MODE_DOODLE ? ChatWallpaper.MODE_DOODLE : ChatWallpaper.MODE_SOLID;
            prefs.edit()
                .putInt(ZaxorPrefs.CHAT_WALLPAPER_COLOR, parsed)
                .putInt(ZaxorPrefs.CHAT_WALLPAPER_MODE, nextMode)
                .apply();
            ChatWallpaper.refreshAll();
            render.run();
        };
        applyHexBtn.setOnClickListener(v -> applyHex.run());
        hexInput.setOnEditorActionListener((tv, actionId, event) -> {
            if (actionId == EditorInfo.IME_ACTION_DONE) {
                applyHex.run();
                return true;
            }
            return false;
        });

        for (int i = 0; i < dimLevels.length; i++) {
            final int level = dimLevels[i];
            dimChips[i].setOnClickListener(v -> {
                prefs.edit().putInt(ZaxorPrefs.CHAT_WALLPAPER_DIM, level).apply();
                ChatWallpaper.refreshAll();
                render.run();
            });
        }

        pickPhotoBtn.setOnClickListener(v -> {
            if (!ChatWallpaper.pickPhoto(context, render)) {
                Toast.makeText(context,
                    vietnamese ? "Không thể mở thư viện ảnh" : "Cannot open image picker",
                    Toast.LENGTH_SHORT).show();
            }
        });

        resetBtn.setOnClickListener(v -> {
            prefs.edit()
                .putInt(ZaxorPrefs.CHAT_WALLPAPER_MODE, ChatWallpaper.MODE_DEFAULT)
                .putInt(ZaxorPrefs.CHAT_WALLPAPER_COLOR, 0)
                .putInt(ZaxorPrefs.CHAT_WALLPAPER_DIM, 0)
                .apply();
            ChatWallpaper.clearPhoto(context);
            render.run();
        });

        render.run();
        ZaloUi.trimGroupDividers(list);
        page.show();
        Window window = page.getWindow();
        if (window != null) {
            window.setLayout(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT);
            window.setSoftInputMode(WindowManager.LayoutParams.SOFT_INPUT_ADJUST_RESIZE);
        }
    }
}
