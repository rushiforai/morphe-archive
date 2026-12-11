/*
 * KazeXor Patches — Copyright (C) 2026 k4z3x0r (https://github.com/k4z3x0r/kazexor-patches)
 * SPDX-License-Identifier: GPL-3.0-or-later
 *
 * Subject to GPL-3.0 Section 7(b) & 7(c) additional terms in NOTICE:
 * Any redistribution, fork, or derivative work MUST preserve this notice
 * and visibly credit https://github.com/k4z3x0r/kazexor-patches.
 */
// extensions/locket/src/main/java/app/zaxor/extension/locket/LocketDraftsDialog.java
// Java / Android API 26+ / Private Local Drafts Vault Browser with Gallery Export & Editor Handoff

package app.zaxor.extension.locket;

import android.app.Activity;
import android.app.AlertDialog;
import android.app.Dialog;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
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
import android.view.WindowInsets;
import android.view.WindowInsetsController;
import android.view.WindowManager;
import android.widget.FrameLayout;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;
import android.widget.Toast;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Locale;

/**
 * Interactive 2-column thumbnail browser for {@link LocketDraftsManager}: tap any captured draft
 * to export to {@code DCIM/Locket}, launch {@link LocketPhotoEditorDialog}, or delete it.
 */
final class LocketDraftsDialog extends Dialog {

    private final Activity hostActivity;
    private final LocketTheme theme;
    private final Runnable onChanged;
    private final List<Bitmap> loadedThumbs = new ArrayList<>();

    private TextView subtitleLabel;
    private LinearLayout gridContainer;

    LocketDraftsDialog(Activity activity, LocketTheme theme, Runnable onChanged) {
        super(activity, android.R.style.Theme_Translucent_NoTitleBar);
        this.hostActivity = activity;
        this.theme = theme;
        this.onChanged = onChanged;
        buildUi();
    }

    @Override
    protected void onStart() {
        super.onStart();
        LocketSheetComponents.configureEdgeToEdgeWindow(this, false);
    }

    @Override
    public void dismiss() {
        LocketPatchesEntry.unregisterDialog(this);
        super.dismiss();
        loadedThumbs.clear();
    }

    private void recycleThumbs() {
        // Never call .recycle() synchronously on View-attached thumbnail bitmaps (RenderThread crash).
        loadedThumbs.clear();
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
                ViewGroup.LayoutParams.MATCH_PARENT, (int) (hostActivity.getResources().getDisplayMetrics().heightPixels * 0.80f), Gravity.BOTTOM));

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
        header.setPadding(theme.dp(20), theme.dp(4), theme.dp(16), theme.dp(10));

        LinearLayout tb = new LinearLayout(hostActivity);
        tb.setOrientation(LinearLayout.VERTICAL);
        TextView title = new TextView(hostActivity);
        title.setText(LocketI18n.tr("🗂 Kho Nháp Cục Bộ (Drafts Vault)", "🗂 Local Drafts Vault"));
        title.setTextColor(LocketTheme.COLOR_WHITE);
        title.setTextSize(TypedValue.COMPLEX_UNIT_SP, 17);
        title.setTypeface(Typeface.DEFAULT_BOLD);
        tb.addView(title);

        subtitleLabel = new TextView(hostActivity);
        subtitleLabel.setTextColor(LocketTheme.COLOR_GOLD);
        subtitleLabel.setTextSize(TypedValue.COMPLEX_UNIT_SP, 12);
        tb.addView(subtitleLabel);
        header.addView(tb, new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));

        TextView clearAll = new TextView(hostActivity);
        clearAll.setText(LocketI18n.tr("Dọn sạch", "Clear all"));
        clearAll.setTextColor(0xFFFF6B6B);
        clearAll.setTextSize(TypedValue.COMPLEX_UNIT_SP, 12);
        clearAll.setTypeface(Typeface.DEFAULT_BOLD);
        clearAll.setPadding(theme.dp(10), theme.dp(6), theme.dp(10), theme.dp(6));
        clearAll.setOnClickListener(v -> {
            int n = LocketDraftsManager.clearAllDrafts(hostActivity);
            reloadGrid();
            if (onChanged != null) onChanged.run();
            Toast.makeText(hostActivity,
                    LocketI18n.tr("Đã xóa " + n + " bản nháp", "Cleared " + n + " drafts"),
                    Toast.LENGTH_SHORT).show();
        });
        header.addView(clearAll);

        TextView close = new TextView(hostActivity);
        close.setText("✕");
        close.setTextColor(LocketTheme.COLOR_WHITE_60);
        close.setTextSize(TypedValue.COMPLEX_UNIT_SP, 18);
        close.setPadding(theme.dp(8), theme.dp(6), theme.dp(8), theme.dp(6));
        close.setOnClickListener(v -> dismiss());
        header.addView(close);
        sheet.addView(header);

        ScrollView scroll = new ScrollView(hostActivity);
        scroll.setVerticalScrollBarEnabled(false);
        gridContainer = new LinearLayout(hostActivity);
        gridContainer.setOrientation(LinearLayout.VERTICAL);
        gridContainer.setPadding(theme.dp(16), theme.dp(4), theme.dp(16), theme.dp(28));
        scroll.addView(gridContainer);
        sheet.addView(scroll, new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, 0, 1f));

        setContentView(backdrop);
        backdrop.setOnApplyWindowInsetsListener((v, insets) -> {
            int bottom = Build.VERSION.SDK_INT >= 30
                    ? insets.getInsets(WindowInsets.Type.navigationBars()).bottom
                    : insets.getSystemWindowInsetBottom();
            gridContainer.setPadding(theme.dp(16), theme.dp(4), theme.dp(16), Math.max(theme.dp(28), bottom + theme.dp(16)));
            return insets;
        });

        reloadGrid();
    }

    private void reloadGrid() {
        recycleThumbs();
        gridContainer.removeAllViews();
        List<LocketDraftsManager.DraftItem> items = LocketDraftsManager.listDrafts(hostActivity);
        subtitleLabel.setText(LocketI18n.tr(
                items.size() + " bản nháp • Chạm ảnh để sửa hoặc xuất ra Thư viện",
                items.size() + " drafts • Tap any photo to edit or export to Gallery"
        ));

        if (items.isEmpty()) {
            TextView empty = new TextView(hostActivity);
            empty.setText(LocketI18n.tr(
                    "Chưa có bản nháp nào.\nBật công tắc 'Kho lưu nháp cục bộ' rồi chụp ảnh bằng Locket — mọi ảnh chụp sẽ tự lưu an toàn ở đây kể cả khi bạn bấm hủy (X)!",
                    "No local drafts yet.\nEnable 'Local drafts vault' and snap a photo — every capture is safely archived here even if you cancel review!"
            ));
            empty.setTextColor(LocketTheme.COLOR_WHITE_60);
            empty.setTextSize(TypedValue.COMPLEX_UNIT_SP, 13);
            empty.setGravity(Gravity.CENTER);
            empty.setPadding(theme.dp(16), theme.dp(48), theme.dp(16), theme.dp(48));
            gridContainer.addView(empty);
            return;
        }

        SimpleDateFormat fmt = new SimpleDateFormat("dd/MM HH:mm", Locale.getDefault());
        for (int i = 0; i < items.size(); i += 2) {
            LinearLayout row = new LinearLayout(hostActivity);
            row.setOrientation(LinearLayout.HORIZONTAL);
            LinearLayout.LayoutParams rlp = new LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
            rlp.bottomMargin = theme.dp(10);

            row.addView(buildDraftCard(items.get(i), fmt), new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));
            if (i + 1 < items.size()) {
                View right = buildDraftCard(items.get(i + 1), fmt);
                LinearLayout.LayoutParams lp2 = new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f);
                lp2.leftMargin = theme.dp(10);
                row.addView(right, lp2);
            } else {
                View spacer = new View(hostActivity);
                LinearLayout.LayoutParams lp2 = new LinearLayout.LayoutParams(0, 1, 1f);
                lp2.leftMargin = theme.dp(10);
                row.addView(spacer, lp2);
            }
            gridContainer.addView(row, rlp);
        }
    }

    private View buildDraftCard(LocketDraftsManager.DraftItem item, SimpleDateFormat fmt) {
        LinearLayout card = new LinearLayout(hostActivity);
        card.setOrientation(LinearLayout.VERTICAL);
        GradientDrawable bg = new GradientDrawable();
        bg.setColor(0xFF1D1C22);
        bg.setCornerRadius(theme.dp(16));
        bg.setStroke(theme.dp(1), 0x26FFFFFF);
        card.setBackground(bg);
        card.setClipToOutline(true);

        ImageView iv = new ImageView(hostActivity);
        iv.setScaleType(ImageView.ScaleType.CENTER_CROP);
        Bitmap thumb = decodeThumb(item.imageFile.getAbsolutePath(), 360);
        if (thumb != null) {
            loadedThumbs.add(thumb);
            iv.setImageBitmap(thumb);
        }
        card.addView(iv, new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, theme.dp(150)));

        LinearLayout info = new LinearLayout(hostActivity);
        info.setOrientation(LinearLayout.VERTICAL);
        info.setPadding(theme.dp(10), theme.dp(8), theme.dp(10), theme.dp(8));

        TextView ts = new TextView(hostActivity);
        ts.setText(fmt.format(new Date(item.timestampMs)));
        ts.setTextColor(LocketTheme.COLOR_WHITE);
        ts.setTextSize(TypedValue.COMPLEX_UNIT_SP, 12);
        ts.setTypeface(Typeface.DEFAULT_BOLD);
        info.addView(ts);

        TextView meta = new TextView(hostActivity);
        meta.setText((item.summaryTag.isEmpty() ? LocketI18n.tr("ảnh gốc", "original") : item.summaryTag)
                + (item.width > 0 ? (" • " + item.width + "px") : ""));
        meta.setTextColor(LocketTheme.COLOR_GOLD);
        meta.setTextSize(TypedValue.COMPLEX_UNIT_SP, 11);
        meta.setSingleLine(true);
        info.addView(meta);
        card.addView(info);

        card.setOnClickListener(v -> showDraftActions(item));
        return card;
    }

    private void showDraftActions(LocketDraftsManager.DraftItem item) {
        java.util.List<app.zaxor.aurora.AuroraComponents.SheetAction> actions = new java.util.ArrayList<>();
        actions.add(app.zaxor.aurora.AuroraComponents.SheetAction.of(
                LocketI18n.tr("Mở trong Xưởng Vẽ & Làm mờ", "Open in Doodle & Blur Studio"),
                () -> new LocketPhotoEditorDialog(hostActivity, theme, item.imageFile).show()));
        actions.add(app.zaxor.aurora.AuroraComponents.SheetAction.of(
                LocketI18n.tr("Xuất sang DCIM/Locket để đăng ngay", "Export to DCIM/Locket"),
                () -> {
                    try {
                        String out = LocketDraftsManager.exportDraftToGallery(hostActivity, item);
                        Toast.makeText(hostActivity, LocketI18n.tr("Đã lưu: " + out, "Saved: " + out), Toast.LENGTH_SHORT).show();
                    } catch (Throwable t) {
                        Toast.makeText(hostActivity, LocketI18n.tr("Xuất ảnh thất bại: ", "Export failed: ") + t.getMessage(), Toast.LENGTH_SHORT).show();
                    }
                }));
        actions.add(app.zaxor.aurora.AuroraComponents.SheetAction.of(
                LocketI18n.tr("Xóa bản nháp này", "Delete this draft"),
                () -> {
                    LocketDraftsManager.deleteDraft(item);
                    reloadGrid();
                    if (onChanged != null) onChanged.run();
                }));
        app.zaxor.aurora.AuroraComponents.showGlassActionSheet(hostActivity, LocketTheme.brandSpec(hostActivity),
                item.id, LocketI18n.tr("Bản nháp cục bộ", "Local Draft"), actions,
                LocketI18n.tr("Đóng", "Close"), null);
    }

    private static Bitmap decodeThumb(String path, int reqPx) {
        try {
            BitmapFactory.Options opts = new BitmapFactory.Options();
            opts.inJustDecodeBounds = true;
            BitmapFactory.decodeFile(path, opts);
            int sample = 1;
            int minDim = Math.min(opts.outWidth, opts.outHeight);
            while (minDim / (sample * 2) >= reqPx) {
                sample *= 2;
            }
            opts.inJustDecodeBounds = false;
            opts.inSampleSize = sample;
            return BitmapFactory.decodeFile(path, opts);
        } catch (Throwable ignored) {
            return null;
        }
    }
}
