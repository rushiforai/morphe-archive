/*
 * KazeXor Patches — Copyright (C) 2026 k4z3x0r (https://github.com/k4z3x0r/kazexor-patches)
 * SPDX-License-Identifier: GPL-3.0-or-later
 *
 * Subject to GPL-3.0 Section 7(b) & 7(c) additional terms in NOTICE:
 * Any redistribution, fork, or derivative work MUST preserve this notice
 * and visibly credit https://github.com/k4z3x0r/kazexor-patches.
 */
// extensions/locket/src/main/java/app/zaxor/extension/locket/LocketAppIconDialog.java
// Java / Android API 26+ / Interactive 35-icon visual App Icon Studio bottom sheet

package app.zaxor.extension.locket;

import android.app.Activity;
import android.app.Dialog;
import android.graphics.Color;
import android.graphics.drawable.ColorDrawable;
import android.graphics.drawable.GradientDrawable;
import android.os.Build;
import android.text.TextUtils;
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
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * Locket-styled bottom sheet rendering all 35 built-in {@code MainActivity*} launcher icons
 * discovered from the installed APK manifest with live 1-tap switching & anti-reset lock.
 */
final class LocketAppIconDialog extends Dialog {

    private final Activity hostActivity;
    private final LocketTheme theme;
    private final LocketSheetComponents ui;
    private final Runnable onChanged;
    private LinearLayout listContainer;
    private TextView currentSummaryView;

    LocketAppIconDialog(Activity activity, LocketTheme theme, Runnable onChanged) {
        super(activity, android.R.style.Theme_Translucent_NoTitleBar);
        this.hostActivity = activity;
        this.theme = theme;
        this.ui = new LocketSheetComponents(theme);
        this.onChanged = onChanged;
        requestWindowFeature(Window.FEATURE_NO_TITLE);
        setCanceledOnTouchOutside(true);
        buildUi();
        populateIcons();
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
        sheetLp.topMargin = theme.dp(72);
        sheet.setLayoutParams(sheetLp);

        backdrop.setOnApplyWindowInsetsListener((v, insets) -> {
            int bottomInset = Build.VERSION.SDK_INT >= Build.VERSION_CODES.R
                    ? insets.getInsets(WindowInsets.Type.systemBars()).bottom
                    : legacyBottomInset(insets);
            sheet.setPadding(0, 0, 0, bottomInset);
            return insets;
        });

        sheet.addView(ui.buildGrabber());

        LinearLayout header = new LinearLayout(hostActivity);
        header.setOrientation(LinearLayout.HORIZONTAL);
        header.setGravity(Gravity.CENTER_VERTICAL);
        header.setPadding(theme.dp(20), theme.dp(8), theme.dp(16), theme.dp(8));

        TextView title = new TextView(hostActivity);
        title.setText(LocketI18n.tr("Kho 35 biểu tượng ứng dụng", "App Icon Studio (35 Icons)"));
        title.setTextColor(LocketTheme.COLOR_WHITE);
        title.setTextSize(TypedValue.COMPLEX_UNIT_SP, 19);
        title.setTypeface(theme.fontBold);
        title.setLayoutParams(new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));
        header.addView(title);

        View closeBtn = ui.buildIconBadge(
                "ic_close_v2", LocketTheme.COLOR_WHITE, LocketTheme.COLOR_WHITE_08, theme.dp(32), theme.dp(15));
        closeBtn.setOnClickListener(v -> dismiss());
        header.addView(closeBtn);
        sheet.addView(header);

        ScrollView scroll = new ScrollView(hostActivity);
        scroll.setVerticalScrollBarEnabled(false);

        listContainer = new LinearLayout(hostActivity);
        listContainer.setOrientation(LinearLayout.VERTICAL);
        listContainer.setPadding(theme.dp(16), theme.dp(4), theme.dp(16), theme.dp(28));

        LinearLayout summaryCard = ui.buildCard();
        summaryCard.setPadding(theme.dp(16), theme.dp(12), theme.dp(16), theme.dp(12));
        currentSummaryView = new TextView(hostActivity);
        currentSummaryView.setTextColor(LocketTheme.COLOR_GOLD);
        currentSummaryView.setTextSize(TypedValue.COMPLEX_UNIT_SP, 14.5f);
        currentSummaryView.setTypeface(theme.fontBold);
        summaryCard.addView(currentSummaryView);

        TextView hint = new TextView(hostActivity);
        hint.setText(LocketI18n.tr(
                "Chạm bất kỳ biểu tượng nào để đổi ngay ngoài màn hình chính (100% không cần root, tự khóa chống Locket tự reset).",
                "Tap any icon to switch your home-screen launcher icon immediately (100% non-root, protected against automatic JS resets)."
        ));
        hint.setTextColor(LocketTheme.COLOR_WHITE_60);
        hint.setTextSize(TypedValue.COMPLEX_UNIT_SP, 12f);
        hint.setTypeface(theme.fontMedium);
        hint.setPadding(0, theme.dp(4), 0, 0);
        summaryCard.addView(hint);
        listContainer.addView(summaryCard);

        scroll.addView(listContainer);
        sheet.addView(scroll, new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, 0, 1f));

        backdrop.addView(sheet);
        setContentView(backdrop);
    }

    private void populateIcons() {
        // Keep summary card at index 0; remove any previously rendered category cards.
        while (listContainer.getChildCount() > 1) {
            listContainer.removeViewAt(1);
        }
        List<LocketAppIconManager.IconItem> icons = LocketAppIconManager.discoverAvailableIcons(hostActivity);
        String activeName = LocketAppIconManager.getActiveIconName(hostActivity);
        currentSummaryView.setText(LocketI18n.tr(
                "Đang dùng: " + LocketAppIconManager.formatDisplayLabel(activeName) + "  •  " + icons.size() + " biểu tượng khả dụng",
                "Active: " + LocketAppIconManager.formatDisplayLabel(activeName) + "  •  " + icons.size() + " icons available"
        ));

        Map<String, List<LocketAppIconManager.IconItem>> grouped = new LinkedHashMap<>();
        for (LocketAppIconManager.IconItem item : icons) {
            List<LocketAppIconManager.IconItem> bucket = grouped.get(item.category);
            if (bucket == null) {
                bucket = new ArrayList<>();
                grouped.put(item.category, bucket);
            }
            bucket.add(item);
        }

        for (Map.Entry<String, List<LocketAppIconManager.IconItem>> entry : grouped.entrySet()) {
            LinearLayout card = ui.buildCard();
            card.setPadding(theme.dp(10), theme.dp(12), theme.dp(10), theme.dp(8));

            List<LocketAppIconManager.IconItem> groupItems = entry.getValue();
            int cols = 4;
            for (int i = 0; i < groupItems.size(); i += cols) {
                LinearLayout row = new LinearLayout(hostActivity);
                row.setOrientation(LinearLayout.HORIZONTAL);
                row.setPadding(0, 0, 0, theme.dp(10));
                for (int c = 0; c < cols; c++) {
                    int idx = i + c;
                    if (idx < groupItems.size()) {
                        row.addView(buildIconTile(groupItems.get(idx)));
                    } else {
                        View spacer = new View(hostActivity);
                        row.addView(spacer, new LinearLayout.LayoutParams(0, 1, 1f));
                    }
                }
                card.addView(row);
            }
            ui.addSection(listContainer, translateCategory(entry.getKey()), card);
        }
    }

    private View buildIconTile(final LocketAppIconManager.IconItem item) {
        LinearLayout tile = new LinearLayout(hostActivity);
        tile.setOrientation(LinearLayout.VERTICAL);
        tile.setGravity(Gravity.CENTER_HORIZONTAL);
        tile.setPadding(theme.dp(4), theme.dp(6), theme.dp(4), theme.dp(6));
        tile.setLayoutParams(new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));

        GradientDrawable tileBg = new GradientDrawable();
        tileBg.setCornerRadius(theme.dp(14));
        tileBg.setColor(item.active ? LocketTheme.COLOR_GOLD_TINT : Color.TRANSPARENT);
        if (item.active) {
            tileBg.setStroke(theme.dp(1), LocketTheme.COLOR_GOLD);
        }
        tile.setBackground(tileBg);

        FrameLayout iconWrap = new FrameLayout(hostActivity);
        int iconPx = theme.dp(52);
        FrameLayout.LayoutParams ivLp = new FrameLayout.LayoutParams(iconPx, iconPx);
        ivLp.gravity = Gravity.CENTER;

        ImageView iv = new ImageView(hostActivity);
        iv.setScaleType(ImageView.ScaleType.FIT_CENTER);
        if (item.iconDrawable != null) {
            iv.setImageDrawable(item.iconDrawable);
        } else {
            iv.setImageDrawable(theme.loadLocketDrawable("ic_gold_heart"));
        }
        iconWrap.addView(iv, ivLp);
        tile.addView(iconWrap, new LinearLayout.LayoutParams(iconPx, iconPx));

        TextView lbl = new TextView(hostActivity);
        lbl.setText(item.displayLabel);
        lbl.setTextColor(item.active ? LocketTheme.COLOR_GOLD : LocketTheme.COLOR_WHITE_60);
        lbl.setTextSize(TypedValue.COMPLEX_UNIT_SP, 10.5f);
        lbl.setTypeface(item.active ? theme.fontBold : theme.fontMedium);
        lbl.setGravity(Gravity.CENTER);
        lbl.setMaxLines(2);
        lbl.setEllipsize(TextUtils.TruncateAt.END);
        LinearLayout.LayoutParams lblLp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        lblLp.topMargin = theme.dp(5);
        tile.addView(lbl, lblLp);

        tile.setOnClickListener(v -> {
            if (LocketAppIconManager.applyIcon(hostActivity, item.iconName)) {
                Toast.makeText(
                        hostActivity,
                        LocketI18n.tr(
                                "Đã đổi biểu tượng: " + item.displayLabel + " (chờ 1–3s)",
                                "Icon set: " + item.displayLabel + " (1–3s)"
                        ),
                        Toast.LENGTH_SHORT
                ).show();
                populateIcons();
                if (onChanged != null) {
                    onChanged.run();
                }
            }
        });
        return tile;
    }

    private static String translateCategory(String englishCategory) {
        if (!LocketI18n.isVietnamese()) {
            return englishCategory.toUpperCase(java.util.Locale.ROOT);
        }
        if ("Gold & Classic".equals(englishCategory)) return "GOLD & CỔ ĐIỂN";
        if ("3D Pastel".equals(englishCategory)) return "3D PASTEL";
        if ("Neon & Waves".equals(englishCategory)) return "NEON & SÓNG LƯỢN";
        if ("Flowers & Gems".equals(englishCategory)) return "HOA & ĐÁ QUÝ";
        if ("Minimal Flat".equals(englishCategory)) return "TỐI GIẢN PHẲNG";
        return "ĐẶC BIỆT";
    }

    @SuppressWarnings("deprecation")
    private static int legacyBottomInset(WindowInsets insets) {
        return insets.getSystemWindowInsetBottom();
    }
}
