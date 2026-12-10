/*
 * KazeXor Patches — Copyright (C) 2026 k4z3x0r (https://github.com/k4z3x0r/kazexor-patches)
 * SPDX-License-Identifier: GPL-3.0-or-later
 *
 * Subject to GPL-3.0 Section 7(b) & 7(c) additional terms in NOTICE:
 * Any redistribution, fork, or derivative work MUST preserve this notice
 * and visibly credit https://github.com/k4z3x0r/kazexor-patches.
 */
// extensions/locket/src/main/java/app/zaxor/extension/locket/LocketLutStudioDialog.java
// Java / Android API 26+ / Interactive 3D LUT (.cube) Cinema Color Grading Studio with Live Preview & SAF Importer

package app.zaxor.extension.locket;

import android.app.Activity;
import android.app.Dialog;
import android.content.Intent;
import android.content.res.ColorStateList;
import android.database.Cursor;
import android.graphics.Bitmap;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.ColorDrawable;
import android.graphics.drawable.GradientDrawable;
import android.net.Uri;
import android.os.Build;
import android.os.Handler;
import android.os.Looper;
import android.provider.OpenableColumns;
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
import android.widget.SeekBar;
import android.widget.TextView;
import android.widget.Toast;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.InputStream;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.atomic.AtomicInteger;

/**
 * Interactive 3D LUT (`.cube`) Studio allowing users to preview 4 built-in cinema LUT profiles
 * live, adjust blend intensity, or import custom Adobe/DaVinci `.cube` files via SAF.
 */
final class LocketLutStudioDialog extends Dialog {

    private static final ExecutorService WORKER = Executors.newSingleThreadExecutor(r -> {
        Thread t = new Thread(r, "ZaxorLutStudioWorker");
        t.setDaemon(true);
        return t;
    });

    private final Activity hostActivity;
    private final LocketTheme theme;
    private final Runnable onChanged;
    private final Handler mainHandler = new Handler(Looper.getMainLooper());
    private final AtomicInteger renderGen = new AtomicInteger(0);
    private volatile boolean dismissed;

    private final List<TextView> presetChips = new ArrayList<>();
    private final List<String> presetValues = new ArrayList<>();

    private String selectedPreset;
    private int selectedPct;
    private ImageView previewImage;
    private TextView statusLabel;
    private TextView intensityBadge;
    private SeekBar intensitySeek;
    private Bitmap sampleBase;
    private Bitmap currentPreview;

    LocketLutStudioDialog(Activity activity, LocketTheme theme, Runnable onChanged) {
        super(activity, android.R.style.Theme_Translucent_NoTitleBar);
        this.hostActivity = activity;
        this.theme = theme;
        this.onChanged = onChanged;
        LocketLutEngine.init(activity);
        this.selectedPreset = LocketPatchesSettings.getOptionString(LocketPatchOption.LUT_3D_PRESET);
        if (this.selectedPreset == null || this.selectedPreset.isEmpty()) {
            this.selectedPreset = LocketLutEngine.LUT_OFF;
        }
        this.selectedPct = LocketPatchesSettings.getOptionInt(LocketPatchOption.LUT_3D_INTENSITY_PCT);
        if (this.selectedPct < 10 || this.selectedPct > 100) {
            this.selectedPct = 85;
        }
        buildUi();
    }

    @Override
    protected void onStart() {
        super.onStart();
        LocketSheetComponents.configureEdgeToEdgeWindow(this, false);
    }

    @Override
    public void dismiss() {
        dismissed = true;
        renderGen.incrementAndGet();
        mainHandler.removeCallbacksAndMessages(null);
        LocketPatchesEntry.unregisterDialog(this);
        super.dismiss();
        if (previewImage != null) {
            previewImage.setImageDrawable(null);
        }
        // Never call .recycle() synchronously on View-attached bitmaps (Android RenderThread crash).
        currentPreview = null;
        sampleBase = null;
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

        FrameLayout.LayoutParams slp = new FrameLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.WRAP_CONTENT,
                Gravity.BOTTOM
        );
        backdrop.addView(sheet, slp);

        // Handle pill
        View handle = new View(hostActivity);
        GradientDrawable hBg = new GradientDrawable();
        hBg.setColor(0x4DFFFFFF);
        hBg.setCornerRadius(theme.dp(3));
        handle.setBackground(hBg);
        LinearLayout.LayoutParams hlp = new LinearLayout.LayoutParams(theme.dp(40), theme.dp(4));
        hlp.gravity = Gravity.CENTER_HORIZONTAL;
        hlp.topMargin = theme.dp(10);
        hlp.bottomMargin = theme.dp(10);
        sheet.addView(handle, hlp);

        // Header
        LinearLayout header = new LinearLayout(hostActivity);
        header.setOrientation(LinearLayout.HORIZONTAL);
        header.setGravity(Gravity.CENTER_VERTICAL);
        header.setPadding(theme.dp(20), theme.dp(4), theme.dp(16), theme.dp(10));

        LinearLayout titleBox = new LinearLayout(hostActivity);
        titleBox.setOrientation(LinearLayout.VERTICAL);
        TextView title = new TextView(hostActivity);
        title.setText(LocketI18n.tr("🎞 Studio Màu Điện Ảnh 3D LUT (.cube)", "🎞 Cinema 3D LUT (.cube) Studio"));
        title.setTextColor(LocketTheme.COLOR_WHITE);
        title.setTextSize(TypedValue.COMPLEX_UNIT_SP, 17);
        title.setTypeface(Typeface.DEFAULT_BOLD);
        titleBox.addView(title);

        statusLabel = new TextView(hostActivity);
        statusLabel.setTextColor(LocketTheme.COLOR_GOLD);
        statusLabel.setTextSize(TypedValue.COMPLEX_UNIT_SP, 12);
        titleBox.addView(statusLabel);

        header.addView(titleBox, new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));

        TextView closeBtn = new TextView(hostActivity);
        closeBtn.setText("✕");
        closeBtn.setTextColor(LocketTheme.COLOR_WHITE_60);
        closeBtn.setTextSize(TypedValue.COMPLEX_UNIT_SP, 18);
        closeBtn.setPadding(theme.dp(10), theme.dp(6), theme.dp(10), theme.dp(6));
        closeBtn.setOnClickListener(v -> dismiss());
        header.addView(closeBtn);
        sheet.addView(header);

        ScrollView scroll = new ScrollView(hostActivity);
        scroll.setVerticalScrollBarEnabled(false);
        LinearLayout content = new LinearLayout(hostActivity);
        content.setOrientation(LinearLayout.VERTICAL);
        content.setPadding(theme.dp(18), theme.dp(4), theme.dp(18), theme.dp(28));
        scroll.addView(content);

        // Live preview card
        previewImage = new ImageView(hostActivity);
        previewImage.setScaleType(ImageView.ScaleType.CENTER_CROP);
        GradientDrawable pvBg = new GradientDrawable();
        pvBg.setColor(0xFF141418);
        pvBg.setCornerRadius(theme.dp(16));
        previewImage.setBackground(pvBg);
        previewImage.setClipToOutline(true);
        LinearLayout.LayoutParams pvLp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, theme.dp(165));
        pvLp.bottomMargin = theme.dp(14);
        content.addView(previewImage, pvLp);

        // Preset selector grid (2 rows of 3)
        addSectionLabel(content, LocketI18n.tr("CHỌN HỒ SƠ MÀU 3D LUT", "SELECT 3D LUT PROFILE"));
        addChipRow(content, new String[][]{
                {LocketLutEngine.LUT_OFF, LocketI18n.tr("Tắt (Gốc)", "Off (Stock)")},
                {LocketLutEngine.LUT_KODAK_2383, "Kodak 2383"},
                {LocketLutEngine.LUT_FUJI_ETERNA, "Fuji Eterna"},
        }, true);
        addChipRow(content, new String[][]{
                {LocketLutEngine.LUT_TOKYO_NEON, "Tokyo Neon"},
                {LocketLutEngine.LUT_PASTEL_DREAM, "Pastel Film"},
                {LocketLutEngine.LUT_CUSTOM_CUBE, LocketI18n.tr("File .cube", "Custom .cube")},
        }, true);

        // Smooth 10..100% intensity SeekBar
        LinearLayout pctHeader = new LinearLayout(hostActivity);
        pctHeader.setOrientation(LinearLayout.HORIZONTAL);
        pctHeader.setGravity(Gravity.CENTER_VERTICAL);
        TextView pctTitle = new TextView(hostActivity);
        pctTitle.setText(LocketI18n.tr("CƯỜNG ĐỘ HÒA TRỘN LUT (10%–100%)", "LUT BLEND INTENSITY (10%–100%)"));
        pctTitle.setTextColor(LocketTheme.COLOR_WHITE_50);
        pctTitle.setTextSize(TypedValue.COMPLEX_UNIT_SP, 11);
        pctTitle.setTypeface(Typeface.DEFAULT_BOLD);
        pctHeader.addView(pctTitle, new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));

        intensityBadge = new TextView(hostActivity);
        intensityBadge.setText(selectedPct + "%");
        intensityBadge.setTextColor(LocketTheme.COLOR_GOLD);
        intensityBadge.setTextSize(TypedValue.COMPLEX_UNIT_SP, 12.5f);
        intensityBadge.setTypeface(Typeface.DEFAULT_BOLD);
        pctHeader.addView(intensityBadge);
        LinearLayout.LayoutParams phLp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        phLp.topMargin = theme.dp(4);
        phLp.bottomMargin = theme.dp(4);
        content.addView(pctHeader, phLp);

        intensitySeek = new SeekBar(hostActivity);
        intensitySeek.setMax(90); // 10..100%
        intensitySeek.setProgress(Math.max(0, Math.min(90, selectedPct - 10)));
        intensitySeek.setProgressTintList(ColorStateList.valueOf(LocketTheme.COLOR_GOLD));
        intensitySeek.setThumbTintList(ColorStateList.valueOf(LocketTheme.COLOR_GOLD));
        intensitySeek.setProgressBackgroundTintList(ColorStateList.valueOf(LocketTheme.COLOR_WHITE_20));
        intensitySeek.setOnSeekBarChangeListener(new SeekBar.OnSeekBarChangeListener() {
            @Override
            public void onProgressChanged(SeekBar seekBar, int progress, boolean fromUser) {
                selectedPct = 10 + progress;
                if (intensityBadge != null) {
                    intensityBadge.setText(selectedPct + "%");
                }
                if (fromUser) {
                    updateSelectionUi();
                }
            }

            @Override
            public void onStartTrackingTouch(SeekBar seekBar) {
            }

            @Override
            public void onStopTrackingTouch(SeekBar seekBar) {
                LocketPatchesSettings.setOptionInt(hostActivity, LocketPatchOption.LUT_3D_INTENSITY_PCT, selectedPct);
                if (onChanged != null) onChanged.run();
            }
        });
        LinearLayout.LayoutParams prLp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        prLp.bottomMargin = theme.dp(16);
        content.addView(intensitySeek, prLp);

        // Action buttons: Import .cube & Clear custom
        LinearLayout btnRow = new LinearLayout(hostActivity);
        btnRow.setOrientation(LinearLayout.HORIZONTAL);
        TextView importBtn = buildActionButton(
                LocketI18n.tr("📂 Nhập file .cube từ máy", "📂 Import .cube file"),
                LocketTheme.COLOR_GOLD, 0xFF14120B);
        importBtn.setOnClickListener(v -> launchCubePicker());
        btnRow.addView(importBtn, new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1.5f));

        TextView clearBtn = buildActionButton(
                LocketI18n.tr("🗑 Xóa .cube", "🗑 Remove"),
                0xFF28262E, LocketTheme.COLOR_WHITE);
        clearBtn.setOnClickListener(v -> {
            LocketLutEngine.deleteCustomLut(hostActivity);
            selectedPreset = LocketPatchesSettings.getOptionString(LocketPatchOption.LUT_3D_PRESET);
            updateSelectionUi();
            if (onChanged != null) onChanged.run();
            Toast.makeText(hostActivity, LocketI18n.tr("Đã xóa file .cube tùy chỉnh", "Removed custom .cube file"), Toast.LENGTH_SHORT).show();
        });
        LinearLayout.LayoutParams cLp = new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f);
        cLp.leftMargin = theme.dp(8);
        btnRow.addView(clearBtn, cLp);
        content.addView(btnRow);

        sheet.addView(scroll, new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));
        setContentView(backdrop);

        backdrop.setOnApplyWindowInsetsListener((v, insets) -> {
            int bottom = 0;
            if (Build.VERSION.SDK_INT >= 30) {
                bottom = insets.getInsets(WindowInsets.Type.navigationBars()).bottom;
            } else {
                bottom = insets.getSystemWindowInsetBottom();
            }
            content.setPadding(theme.dp(18), theme.dp(4), theme.dp(18), Math.max(theme.dp(28), bottom + theme.dp(16)));
            return insets;
        });

        sampleBase = LocketLutEngine.createPreviewSampleCard(480, 220);
        updateSelectionUi();
    }

    private void launchCubePicker() {
        Intent intent = new Intent(Intent.ACTION_OPEN_DOCUMENT);
        intent.addCategory(Intent.CATEGORY_OPENABLE);
        intent.setType("*/*");
        intent.addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION);
        LocketResultActivity.launch(hostActivity, intent, (resultCode, data) -> {
            if (resultCode != Activity.RESULT_OK || data == null || data.getData() == null
                    || dismissed || !isShowing() || !LocketTheme.isActivityAlive(hostActivity)) {
                return;
            }
            Uri uri = data.getData();
            final String fileName = queryDisplayName(uri);
            // Copy SAF stream into memory while transient URI grant is active, then parse on worker thread.
            byte[] rawBytes;
            try (InputStream is = hostActivity.getContentResolver().openInputStream(uri)) {
                if (is == null) {
                    Toast.makeText(hostActivity, LocketI18n.tr("Không đọc được file .cube", "Cannot open .cube file"), Toast.LENGTH_SHORT).show();
                    return;
                }
                ByteArrayOutputStream baos = new ByteArrayOutputStream();
                byte[] buf = new byte[16384];
                int n;
                int total = 0;
                while ((n = is.read(buf)) > 0) {
                    total += n;
                    if (total > 8 * 1024 * 1024) {
                        Toast.makeText(hostActivity, LocketI18n.tr("File .cube quá lớn (>8MB)", ".cube file too large (>8MB)"), Toast.LENGTH_LONG).show();
                        return;
                    }
                    baos.write(buf, 0, n);
                }
                rawBytes = baos.toByteArray();
            } catch (Throwable ex) {
                Toast.makeText(hostActivity,
                        LocketI18n.tr("Lỗi đọc file .cube: " + ex.getMessage(), "Invalid .cube file: " + ex.getMessage()),
                        Toast.LENGTH_LONG).show();
                return;
            }
            final byte[] cubePayload = rawBytes;
            WORKER.execute(() -> {
                try {
                    LocketLutEngine.LutTable table = LocketLutEngine.importCustomCubeStream(
                            hostActivity, new ByteArrayInputStream(cubePayload), fileName);
                    mainHandler.post(() -> {
                        if (dismissed || !isShowing() || !LocketTheme.isActivityAlive(hostActivity)) {
                            return;
                        }
                        selectedPreset = LocketLutEngine.LUT_CUSTOM_CUBE;
                        LocketPatchesSettings.setEnabled(hostActivity, LocketPatchFeature.CUSTOM_LUT_3D_STUDIO, true);
                        updateSelectionUi();
                        if (onChanged != null) onChanged.run();
                        Toast.makeText(hostActivity,
                                LocketI18n.tr("Đã nạp LUT: " + table.title + " (" + table.size + (table.is3D ? "³)" : "D)"),
                                        "Loaded LUT: " + table.title + " (" + table.size + (table.is3D ? "³)" : "D)")),
                                Toast.LENGTH_SHORT).show();
                    });
                } catch (Throwable ex) {
                    mainHandler.post(() -> {
                        if (!LocketTheme.isActivityAlive(hostActivity)) {
                            return;
                        }
                        Toast.makeText(hostActivity,
                                LocketI18n.tr("Lỗi đọc file .cube: " + ex.getMessage(), "Invalid .cube file: " + ex.getMessage()),
                                Toast.LENGTH_LONG).show();
                    });
                }
            });
        });
    }

    private String queryDisplayName(Uri uri) {
        if (uri == null) return "Custom.cube";
        try (Cursor c = hostActivity.getContentResolver().query(uri, new String[]{OpenableColumns.DISPLAY_NAME}, null, null, null)) {
            if (c != null && c.moveToFirst()) {
                String n = c.getString(0);
                if (n != null && !n.trim().isEmpty()) return n.trim();
            }
        } catch (Throwable ignored) {
        }
        String last = uri.getLastPathSegment();
        return last != null ? last : "Custom.cube";
    }

    private void addChipRow(LinearLayout parent, String[][] items, boolean isPreset) {
        LinearLayout row = new LinearLayout(hostActivity);
        row.setOrientation(LinearLayout.HORIZONTAL);
        LinearLayout.LayoutParams rlp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        rlp.bottomMargin = theme.dp(8);
        for (int i = 0; i < items.length; i++) {
            final String val = items[i][0];
            final String lbl = items[i][1];
            TextView chip = buildChip(lbl);
            chip.setOnClickListener(v -> {
                if (LocketLutEngine.LUT_CUSTOM_CUBE.equals(val) && !LocketLutEngine.hasCustomLutFile(hostActivity)) {
                    launchCubePicker();
                    return;
                }
                selectedPreset = val;
                LocketPatchesSettings.setOptionString(hostActivity, LocketPatchOption.LUT_3D_PRESET, val);
                if (!LocketLutEngine.LUT_OFF.equals(val)) {
                    LocketPatchesSettings.setEnabled(hostActivity, LocketPatchFeature.CUSTOM_LUT_3D_STUDIO, true);
                }
                updateSelectionUi();
                if (onChanged != null) onChanged.run();
            });
            LinearLayout.LayoutParams clp = new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f);
            if (i > 0) clp.leftMargin = theme.dp(8);
            row.addView(chip, clp);
            if (isPreset) {
                presetChips.add(chip);
                presetValues.add(val);
            }
        }
        parent.addView(row, rlp);
    }

    private void updateSelectionUi() {
        for (int i = 0; i < presetChips.size(); i++) {
            styleChip(presetChips.get(i), presetValues.get(i).equals(selectedPreset));
        }
        if (intensityBadge != null) {
            intensityBadge.setText(selectedPct + "%");
        }
        String customName = LocketLutEngine.getCustomLutName();
        String activeName = LocketLutEngine.LUT_CUSTOM_CUBE.equals(selectedPreset) && !customName.isEmpty()
                ? customName : selectedPreset;
        statusLabel.setText(LocketLutEngine.LUT_OFF.equals(selectedPreset)
                ? LocketI18n.tr("Đang tắt • Ảnh giữ màu gốc", "Off • Original colors")
                : LocketI18n.tr("Đang áp dụng: " + activeName + " • " + selectedPct + "%",
                "Active: " + activeName + " • " + selectedPct + "%"));

        final Bitmap base = sampleBase;
        if (base == null || base.isRecycled()) {
            return;
        }
        final String presetSnapshot = selectedPreset;
        final int pctSnapshot = selectedPct;
        final int gen = renderGen.incrementAndGet();
        if (LocketLutEngine.LUT_OFF.equals(presetSnapshot)) {
            currentPreview = base;
            previewImage.setImageBitmap(base);
            return;
        }
        WORKER.execute(() -> {
            Bitmap next = LocketLutEngine.applyLutPreset(base, presetSnapshot, pctSnapshot);
            mainHandler.post(() -> {
                if (gen != renderGen.get() || dismissed || !isShowing()
                        || !LocketTheme.isActivityAlive(hostActivity) || previewImage == null) {
                    if (next != null && next != base && !next.isRecycled()) {
                        next.recycle();
                    }
                    return;
                }
                currentPreview = next != null ? next : base;
                previewImage.setImageBitmap(currentPreview);
            });
        });
    }

    private void addSectionLabel(LinearLayout parent, String text) {
        TextView tv = new TextView(hostActivity);
        tv.setText(text);
        tv.setTextColor(LocketTheme.COLOR_WHITE_50);
        tv.setTextSize(TypedValue.COMPLEX_UNIT_SP, 11);
        tv.setTypeface(Typeface.DEFAULT_BOLD);
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        lp.topMargin = theme.dp(4);
        lp.bottomMargin = theme.dp(6);
        parent.addView(tv, lp);
    }

    private TextView buildChip(String text) {
        TextView tv = new TextView(hostActivity);
        tv.setText(text);
        tv.setGravity(Gravity.CENTER);
        tv.setTextSize(TypedValue.COMPLEX_UNIT_SP, 12);
        tv.setTypeface(Typeface.DEFAULT_BOLD);
        tv.setPadding(theme.dp(8), theme.dp(10), theme.dp(8), theme.dp(10));
        tv.setSingleLine(true);
        return tv;
    }

    private void styleChip(TextView chip, boolean active) {
        GradientDrawable bg = new GradientDrawable();
        bg.setCornerRadius(theme.dp(12));
        bg.setColor(active ? 0x33FFB800 : 0xFF1F1E24);
        bg.setStroke(theme.dp(active ? 2 : 1), active ? LocketTheme.COLOR_GOLD : 0x26FFFFFF);
        chip.setBackground(bg);
        chip.setTextColor(active ? LocketTheme.COLOR_GOLD : LocketTheme.COLOR_WHITE);
    }

    private TextView buildActionButton(String text, int bgColor, int fgColor) {
        TextView btn = new TextView(hostActivity);
        btn.setText(text);
        btn.setGravity(Gravity.CENTER);
        btn.setTextColor(fgColor);
        btn.setTextSize(TypedValue.COMPLEX_UNIT_SP, 13);
        btn.setTypeface(Typeface.DEFAULT_BOLD);
        btn.setPadding(theme.dp(12), theme.dp(12), theme.dp(12), theme.dp(12));
        GradientDrawable bg = new GradientDrawable();
        bg.setColor(bgColor);
        bg.setCornerRadius(theme.dp(14));
        btn.setBackground(bg);
        return btn;
    }
}
