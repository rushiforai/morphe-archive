/*
 * KazeXor Patches — Copyright (C) 2026 k4z3x0r (https://github.com/k4z3x0r/kazexor-patches)
 * SPDX-License-Identifier: GPL-3.0-or-later
 *
 * Subject to GPL-3.0 Section 7(b) & 7(c) additional terms in NOTICE:
 * Any redistribution, fork, or derivative work MUST preserve this notice
 * and visibly credit https://github.com/k4z3x0r/kazexor-patches.
 */
// extensions/locket/src/main/java/app/zaxor/extension/locket/LocketCaptionTemplatesDialog.java
// Java / Android API 26+ / Interactive Caption Templates & Aesthetic Snippets Studio

package app.zaxor.extension.locket;

import android.app.Activity;
import android.app.Dialog;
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
import android.view.WindowInsetsController;
import android.view.WindowManager;
import android.widget.EditText;
import android.widget.FrameLayout;
import android.widget.HorizontalScrollView;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;
import android.widget.Toast;

import java.util.List;

/**
 * Interactive Studio browsing 20+ curated bilingual caption templates and managing custom saved
 * snippets with 1-tap clipboard copy for Locket Moments.
 */
final class LocketCaptionTemplatesDialog extends Dialog {

    private static final String CAT_ALL = "All";
    private static final String CAT_CUSTOM = "Custom";
    private static final String[] CATEGORIES = {CAT_ALL, CAT_CUSTOM, "Daily", "Cafe & Food", "Night", "Crush", "Kaomoji", "Work"};

    private final Activity hostActivity;
    private final LocketTheme theme;
    private String selectedCategory = CAT_ALL;
    private LinearLayout listContainer;
    private final TextView[] catChips = new TextView[CATEGORIES.length];

    LocketCaptionTemplatesDialog(Activity activity, LocketTheme theme) {
        super(activity, android.R.style.Theme_Translucent_NoTitleBar);
        this.hostActivity = activity;
        this.theme = theme;
        buildUi();
        rebuildList();
    }

    @Override
    protected void onStart() {
        super.onStart();
        LocketSheetComponents.configureEdgeToEdgeWindow(this, true);
    }

    @Override
    protected void onStop() {
        LocketPatchesEntry.unregisterDialog(this);
        super.onStop();
    }

    private void buildUi() {
        int accent = LocketAccentColorEngine.getActiveAccentArgb();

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
        FrameLayout.LayoutParams slp = new FrameLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT, Gravity.BOTTOM);
        slp.topMargin = theme.dp(92);
        backdrop.addView(sheet, slp);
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

        LinearLayout header = new LinearLayout(hostActivity);
        header.setOrientation(LinearLayout.HORIZONTAL);
        header.setGravity(Gravity.CENTER_VERTICAL);
        header.setPadding(theme.dp(20), theme.dp(4), theme.dp(16), theme.dp(8));

        TextView title = new TextView(hostActivity);
        title.setText(LocketI18n.tr("📝 Kho Mẫu Chú Thích & Kaomoji", "📝 Caption Templates & Snippets"));
        title.setTextColor(LocketTheme.COLOR_WHITE);
        title.setTextSize(TypedValue.COMPLEX_UNIT_SP, 16);
        title.setTypeface(Typeface.DEFAULT_BOLD);
        header.addView(title, new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));

        TextView close = new TextView(hostActivity);
        close.setText("✕");
        close.setTextColor(LocketTheme.COLOR_WHITE_60);
        close.setTextSize(TypedValue.COMPLEX_UNIT_SP, 18);
        close.setPadding(theme.dp(10), theme.dp(4), theme.dp(6), theme.dp(4));
        close.setOnClickListener(v -> dismiss());
        header.addView(close);
        sheet.addView(header);

        // Quick Add Custom Snippet Bar
        LinearLayout addRow = new LinearLayout(hostActivity);
        addRow.setOrientation(LinearLayout.HORIZONTAL);
        addRow.setGravity(Gravity.CENTER_VERTICAL);
        addRow.setPadding(theme.dp(16), theme.dp(2), theme.dp(16), theme.dp(8));

        final EditText input = new EditText(hostActivity);
        input.setHint(LocketI18n.tr("Thêm mẫu chú thích mới của bạn...", "Add a new custom caption snippet..."));
        input.setSingleLine(true);
        input.setTextColor(LocketTheme.COLOR_WHITE);
        input.setHintTextColor(LocketTheme.COLOR_WHITE_50);
        input.setTextSize(TypedValue.COMPLEX_UNIT_SP, 13.5f);
        input.setPadding(theme.dp(12), theme.dp(9), theme.dp(12), theme.dp(9));
        GradientDrawable inBg = new GradientDrawable();
        inBg.setColor(LocketTheme.COLOR_CARD_BG);
        inBg.setCornerRadius(theme.dp(12));
        inBg.setStroke(theme.dp(1), LocketTheme.COLOR_WHITE_08);
        input.setBackground(inBg);
        addRow.addView(input, new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));

        TextView addBtn = new TextView(hostActivity);
        addBtn.setText(LocketI18n.tr("+ Lưu", "+ Save"));
        addBtn.setTextColor(0xFF111114);
        addBtn.setTextSize(TypedValue.COMPLEX_UNIT_SP, 12.5f);
        addBtn.setTypeface(Typeface.DEFAULT_BOLD);
        addBtn.setGravity(Gravity.CENTER);
        addBtn.setPadding(theme.dp(14), theme.dp(10), theme.dp(14), theme.dp(10));
        GradientDrawable addBg = new GradientDrawable();
        addBg.setColor(accent);
        addBg.setCornerRadius(theme.dp(12));
        addBtn.setBackground(addBg);
        LinearLayout.LayoutParams abLp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        abLp.leftMargin = theme.dp(8);
        addBtn.setOnClickListener(v -> {
            String txt = input.getText() != null ? input.getText().toString() : "";
            if (LocketCaptionTemplatesStore.addCustomTemplate(hostActivity, txt)) {
                input.setText("");
                rebuildList();
                Toast.makeText(hostActivity, LocketI18n.tr("Đã lưu mẫu chú thích!", "Saved custom snippet!"), Toast.LENGTH_SHORT).show();
            }
        });
        addRow.addView(addBtn, abLp);
        sheet.addView(addRow);

        // Category Filter Pills
        final HorizontalScrollView hsv = new HorizontalScrollView(hostActivity);
        hsv.setHorizontalScrollBarEnabled(false);
        hsv.setClipToPadding(false);
        hsv.setPadding(theme.dp(16), 0, theme.dp(16), theme.dp(8));
        LinearLayout chipRow = new LinearLayout(hostActivity);
        chipRow.setOrientation(LinearLayout.HORIZONTAL);
        for (int i = 0; i < CATEGORIES.length; i++) {
            final String cat = CATEGORIES[i];
            final TextView chip = new TextView(hostActivity);
            String label = CAT_ALL.equals(cat) ? LocketI18n.tr("Tất cả", "All")
                    : (CAT_CUSTOM.equals(cat) ? LocketI18n.tr("⭐ Tự tạo", "⭐ Custom") : cat);
            chip.setText(label);
            chip.setPadding(theme.dp(12), theme.dp(7), theme.dp(12), theme.dp(7));
            chip.setTextSize(TypedValue.COMPLEX_UNIT_SP, 12);
            chip.setTypeface(Typeface.DEFAULT_BOLD);
            styleChip(chip, cat.equals(selectedCategory), accent);
            catChips[i] = chip;
            LinearLayout.LayoutParams clp = new LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
            clp.rightMargin = theme.dp(6);
            chip.setOnClickListener(v -> {
                selectedCategory = cat;
                for (int k = 0; k < CATEGORIES.length; k++) {
                    styleChip(catChips[k], CATEGORIES[k].equals(selectedCategory), accent);
                }
                hsv.smoothScrollTo(Math.max(0, chip.getLeft() - theme.dp(24)), 0);
                rebuildList();
            });
            chipRow.addView(chip, clp);
        }
        hsv.addView(chipRow);
        sheet.addView(hsv);

        ScrollView scroll = new ScrollView(hostActivity);
        scroll.setVerticalScrollBarEnabled(false);
        scroll.setClipToPadding(false);
        listContainer = new LinearLayout(hostActivity);
        listContainer.setOrientation(LinearLayout.VERTICAL);
        listContainer.setPadding(theme.dp(16), theme.dp(2), theme.dp(16), theme.dp(40));
        scroll.addView(listContainer);
        LinearLayout.LayoutParams listLp = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, 0, 1f);
        listLp.bottomMargin = theme.dp(18);
        sheet.addView(scroll, listLp);
        setContentView(backdrop);
    }

    private void rebuildList() {
        listContainer.removeAllViews();
        int accent = LocketAccentColorEngine.getActiveAccentArgb();

        if (CAT_ALL.equals(selectedCategory) || CAT_CUSTOM.equals(selectedCategory)) {
            List<String> custom = LocketCaptionTemplatesStore.getCustomTemplates();
            for (String item : custom) {
                listContainer.addView(buildSnippetRow(LocketI18n.tr("⭐ Tự tạo", "⭐ Custom"), item, true, accent));
            }
        }
        if (!CAT_CUSTOM.equals(selectedCategory)) {
            List<LocketCaptionTemplatesStore.TemplateItem> curated =
                    LocketCaptionTemplatesStore.getCuratedTemplates(LocketI18n.isVietnamese());
            for (LocketCaptionTemplatesStore.TemplateItem item : curated) {
                if (CAT_ALL.equals(selectedCategory) || item.category.equals(selectedCategory)) {
                    listContainer.addView(buildSnippetRow(item.category, item.text, false, accent));
                }
            }
        }
    }

    private View buildSnippetRow(String cat, final String text, boolean custom, int accent) {
        LinearLayout row = new LinearLayout(hostActivity);
        row.setOrientation(LinearLayout.HORIZONTAL);
        row.setGravity(Gravity.CENTER_VERTICAL);
        row.setPadding(theme.dp(14), theme.dp(11), theme.dp(12), theme.dp(11));
        GradientDrawable bg = new GradientDrawable();
        bg.setColor(LocketTheme.COLOR_CARD_BG);
        bg.setCornerRadius(theme.dp(14));
        bg.setStroke(theme.dp(1), LocketTheme.COLOR_WHITE_08);
        row.setBackground(bg);
        LinearLayout.LayoutParams rlp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        rlp.bottomMargin = theme.dp(8);
        row.setLayoutParams(rlp);

        LinearLayout textCol = new LinearLayout(hostActivity);
        textCol.setOrientation(LinearLayout.VERTICAL);

        TextView catTv = new TextView(hostActivity);
        catTv.setText(cat);
        catTv.setTextColor(custom ? accent : LocketTheme.COLOR_WHITE_50);
        catTv.setTextSize(TypedValue.COMPLEX_UNIT_SP, 10.5f);
        catTv.setTypeface(Typeface.DEFAULT_BOLD);
        textCol.addView(catTv);

        TextView bodyTv = new TextView(hostActivity);
        bodyTv.setText(text);
        bodyTv.setTextColor(LocketTheme.COLOR_WHITE);
        bodyTv.setTextSize(TypedValue.COMPLEX_UNIT_SP, 13.5f);
        textCol.addView(bodyTv);

        row.addView(textCol, new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));

        TextView copyBtn = new TextView(hostActivity);
        copyBtn.setText(LocketI18n.tr("Chép", "Copy"));
        copyBtn.setTextColor(accent);
        copyBtn.setTextSize(TypedValue.COMPLEX_UNIT_SP, 12);
        copyBtn.setTypeface(Typeface.DEFAULT_BOLD);
        copyBtn.setPadding(theme.dp(10), theme.dp(6), theme.dp(10), theme.dp(6));
        GradientDrawable cBg = new GradientDrawable();
        cBg.setColor((accent & 0x00FFFFFF) | 0x22000000);
        cBg.setCornerRadius(theme.dp(9));
        copyBtn.setBackground(cBg);
        View.OnClickListener copyAction = v -> {
            if (LocketCaptionTemplatesStore.copyToClipboard(hostActivity, text)) {
                Toast.makeText(hostActivity, LocketI18n.tr("Đã chép mẫu chú thích!", "Copied snippet!"), Toast.LENGTH_SHORT).show();
            }
        };
        copyBtn.setOnClickListener(copyAction);
        row.setOnClickListener(copyAction);
        row.addView(copyBtn);

        if (custom) {
            TextView del = new TextView(hostActivity);
            del.setText("🗑");
            del.setTextSize(TypedValue.COMPLEX_UNIT_SP, 14);
            del.setPadding(theme.dp(10), theme.dp(4), theme.dp(4), theme.dp(4));
            del.setOnClickListener(v -> {
                LocketCaptionTemplatesStore.removeCustomTemplate(hostActivity, text);
                rebuildList();
            });
            row.addView(del);
        }
        return row;
    }

    private void styleChip(TextView tv, boolean active, int accent) {
        GradientDrawable bg = new GradientDrawable();
        bg.setCornerRadius(theme.dp(11));
        if (active) {
            bg.setColor((accent & 0x00FFFFFF) | 0x33000000);
            bg.setStroke(theme.dp(1), accent);
            tv.setTextColor(accent);
        } else {
            bg.setColor(LocketTheme.COLOR_WHITE_08);
            bg.setStroke(theme.dp(1), 0x22FFFFFF);
            tv.setTextColor(LocketTheme.COLOR_WHITE);
        }
        tv.setBackground(bg);
    }
}
