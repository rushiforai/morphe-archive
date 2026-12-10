/*
 * KazeXor Patches — Copyright (C) 2026 k4z3x0r (https://github.com/k4z3x0r/kazexor-patches)
 * SPDX-License-Identifier: GPL-3.0-or-later
 *
 * Subject to GPL-3.0 Section 7(b) & 7(c) additional terms in NOTICE:
 * Any redistribution, fork, or derivative work MUST preserve this notice
 * and visibly credit https://github.com/k4z3x0r/kazexor-patches.
 */
// extensions/locket/src/main/java/app/zaxor/extension/locket/LocketPhotoboothDialog.java
// Java / Android API 26+ / Interactive Photobooth Collage (2x2, 1x2, 4-Strip, Polaroid Duo) Studio

package app.zaxor.extension.locket;

import android.app.Activity;
import android.app.Dialog;
import android.content.ContentResolver;
import android.content.ContentValues;
import android.content.Intent;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Paint;
import android.graphics.Rect;
import android.graphics.RectF;
import android.graphics.Typeface;
import android.graphics.drawable.ColorDrawable;
import android.graphics.drawable.GradientDrawable;
import android.media.MediaScannerConnection;
import android.net.Uri;
import android.os.Build;
import android.os.Environment;
import android.os.Handler;
import android.os.Looper;
import android.provider.MediaStore;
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

import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Locale;
import java.util.TimeZone;
import java.util.concurrent.atomic.AtomicInteger;

/**
 * Built-in Photobooth & Collage Studio for Locket (100% non-root).
 *
 * <p>Picks 2–4 photos via {@link LocketResultActivity} ({@code ACTION_OPEN_DOCUMENT}), composites
 * them into a crisp 1:1 square ({@code 1440x1440}) collage (2x2 Grid, 1x2 Split, 4-Photo Film
 * Strip, or Polaroid Duo), optionally applies the active live filter + Retro Date Stamp, and
 * exports straight into {@code DCIM/Locket} so it appears first in Locket's Gallery picker.
 */
final class LocketPhotoboothDialog extends Dialog {

    static final String LAYOUT_GRID_2X2 = "grid_2x2";
    static final String LAYOUT_SPLIT_1X2 = "split_1x2";
    static final String LAYOUT_SPLIT_2X1 = "split_2x1";
    static final String LAYOUT_STRIP_3 = "strip_3";
    static final String LAYOUT_STRIP_4 = "strip_4";
    static final String LAYOUT_POLAROID_DUO = "polaroid_duo";

    static final String THEME_WHITE = "white";
    static final String THEME_BLACK = "black";
    static final String THEME_CREAM = "cream";
    static final String THEME_PINK = "pink";
    static final String THEME_LAVENDER = "lavender";
    static final String THEME_CHARCOAL = "charcoal";
    static final String THEME_MINT = "mint";
    static final String THEME_SKY = "sky";
    static final String THEME_GOLD = "gold";
    static final String THEME_CHERRY = "cherry";
    static final String THEME_HOLO = "holo";
    static final String THEME_PEACH = "peach";

    private static final int EXPORT_SIZE_PX = 2160;
    private static final int PREVIEW_SIZE_PX = 640;
    private static final java.util.concurrent.ExecutorService PREVIEW_EXECUTOR =
            java.util.concurrent.Executors.newSingleThreadExecutor(r -> {
                Thread t = new Thread(r, "LocketPhotoboothPreview");
                t.setDaemon(true);
                return t;
            });

    private final Activity hostActivity;
    private final LocketTheme theme;
    private final LocketSheetComponents ui;
    private final Handler mainHandler = new Handler(Looper.getMainLooper());
    private final AtomicInteger previewGeneration = new AtomicInteger(0);
    private final AtomicInteger activeExports = new AtomicInteger(0);
    private volatile boolean dismissed;

    private final List<Uri> pickedUris = new ArrayList<>();
    private final List<File> stagedFiles = new ArrayList<>();
    private final List<TextView> layoutChipViews = new ArrayList<>();
    private final List<String> layoutChipValues = new ArrayList<>();
    private final List<TextView> themeChipViews = new ArrayList<>();
    private final List<String> themeChipValues = new ArrayList<>();
    private String selectedLayout = LAYOUT_GRID_2X2;
    private String selectedTheme = THEME_WHITE;
    private boolean applyActiveFilter = true;

    private ImageView previewImageView;
    private TextView statusLabel;
    private TextView exportButton;
    private Bitmap previewBitmap;
    private Runnable syncBurstUi;

    LocketPhotoboothDialog(Activity activity, LocketTheme theme) {
        super(activity, android.R.style.Theme_Translucent_NoTitleBar);
        this.hostActivity = activity;
        this.theme = theme;
        this.ui = new LocketSheetComponents(theme);
        String savedLayout = LocketPatchesSettings.getOptionString(LocketPatchOption.BURST_PHOTOBOOTH_LAYOUT);
        if (isSupportedLayout(savedLayout)) {
            this.selectedLayout = savedLayout;
        }
        String savedTheme = LocketPatchesSettings.getOptionString(LocketPatchOption.BURST_PHOTOBOOTH_THEME);
        if (isSupportedTheme(savedTheme)) {
            this.selectedTheme = savedTheme;
        }
        requestWindowFeature(Window.FEATURE_NO_TITLE);
        setCanceledOnTouchOutside(true);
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
        previewGeneration.incrementAndGet();
        mainHandler.removeCallbacksAndMessages(null);
        LocketPatchesEntry.unregisterDialog(this);
        super.dismiss();
        if (previewImageView != null) {
            previewImageView.setImageDrawable(null);
        }
        previewBitmap = null;
        if (activeExports.get() == 0) {
            clearStagedFiles();
        }
    }

    private synchronized void clearStagedFiles() {
        for (File f : stagedFiles) {
            if (f != null && f.exists()) {
                //noinspection ResultOfMethodCallIgnored
                f.delete();
            }
        }
        stagedFiles.clear();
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
        sheetLp.topMargin = theme.dp(64);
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
        title.setText(LocketI18n.tr("Studio Ghép Ảnh Photobooth", "Photobooth & Collage Studio"));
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

        LinearLayout content = new LinearLayout(hostActivity);
        content.setOrientation(LinearLayout.VERTICAL);
        content.setPadding(theme.dp(16), theme.dp(4), theme.dp(16), theme.dp(28));

        // Preview card
        LinearLayout previewCard = ui.buildCard();
        previewCard.setPadding(theme.dp(14), theme.dp(14), theme.dp(14), theme.dp(14));
        previewCard.setGravity(Gravity.CENTER_HORIZONTAL);

        int previewSide = theme.dp(240);
        previewImageView = new ImageView(hostActivity);
        previewImageView.setScaleType(ImageView.ScaleType.FIT_CENTER);
        previewImageView.setBackground(theme.buildSubCardBackground());
        previewCard.addView(previewImageView, new LinearLayout.LayoutParams(previewSide, previewSide));

        statusLabel = new TextView(hostActivity);
        statusLabel.setText(LocketI18n.tr(
                "Chọn 2–4 ảnh từ thư viện để tạo ảnh ghép vuông 1:1 (1440×1440) sẵn sàng đăng Locket",
                "Pick 2–4 gallery photos to craft a crisp 1:1 (1440×1440) collage ready for Locket"
        ));
        statusLabel.setTextColor(LocketTheme.COLOR_WHITE_60);
        statusLabel.setTextSize(TypedValue.COMPLEX_UNIT_SP, 12.5f);
        statusLabel.setTypeface(theme.fontMedium);
        statusLabel.setGravity(Gravity.CENTER);
        LinearLayout.LayoutParams stLp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        stLp.topMargin = theme.dp(10);
        previewCard.addView(statusLabel, stLp);

        TextView pickBtn = buildButton(
                LocketI18n.tr("Chọn ảnh từ thư viện (2–4 ảnh)", "Pick 2–4 Photos from Gallery"),
                LocketTheme.COLOR_WHITE,
                LocketTheme.COLOR_WHITE_08
        );
        pickBtn.setOnClickListener(v -> launchPhotoPicker());
        LinearLayout.LayoutParams pkLp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        pkLp.topMargin = theme.dp(10);
        previewCard.addView(pickBtn, pkLp);

        content.addView(previewCard);

        // Layout picker
        LinearLayout layoutCard = ui.buildCard();
        layoutCard.setPadding(theme.dp(12), theme.dp(12), theme.dp(12), theme.dp(8));
        addChipRow(layoutCard,
                new String[]{
                        LocketI18n.tr("Lưới 2×2", "2×2 Grid"),
                        LocketI18n.tr("Đôi 1×2", "1×2 Split"),
                        LocketI18n.tr("Trên-Dưới 2×1", "2×1 Top-Bottom"),
                        LocketI18n.tr("3 ảnh Triptych", "3-Shot Triptych"),
                        LocketI18n.tr("Dải 4 ảnh", "4-Strip"),
                        LocketI18n.tr("Polaroid Đôi", "Polaroid Duo"),
                },
                new String[]{LAYOUT_GRID_2X2, LAYOUT_SPLIT_1X2, LAYOUT_SPLIT_2X1, LAYOUT_STRIP_3, LAYOUT_STRIP_4, LAYOUT_POLAROID_DUO},
                true
        );
        ui.addSection(content, LocketI18n.tr("BỐ CỤC GHÉP ẢNH", "COLLAGE LAYOUT"), layoutCard);

        // Frame theme picker
        LinearLayout themeCard = ui.buildCard();
        themeCard.setPadding(theme.dp(12), theme.dp(12), theme.dp(12), theme.dp(8));
        addChipRow(themeCard,
                new String[]{
                        LocketI18n.tr("Trắng Classic", "Classic White"),
                        LocketI18n.tr("Đen Darkroom", "Darkroom Black"),
                        LocketI18n.tr("Kem Film", "Cream Film"),
                        LocketI18n.tr("Hồng Pastel", "Pastel Pink"),
                        LocketI18n.tr("Tím Lavender", "Soft Lavender"),
                        LocketI18n.tr("Than Film", "Film Charcoal"),
                        LocketI18n.tr("Bạc Hà Pastel", "Pastel Mint"),
                        LocketI18n.tr("Xanh Trời", "Pastel Sky"),
                        LocketI18n.tr("Locket Gold", "Locket Gold"),
                        LocketI18n.tr("Cherry Kem", "Cherry Cream"),
                        LocketI18n.tr("Holo Prism", "Holo Prism"),
                        LocketI18n.tr("Đào Sorbet", "Peach Sorbet"),
                },
                new String[]{THEME_WHITE, THEME_BLACK, THEME_CREAM, THEME_PINK, THEME_LAVENDER, THEME_CHARCOAL, THEME_MINT, THEME_SKY, THEME_GOLD, THEME_CHERRY, THEME_HOLO, THEME_PEACH},
                false
        );
        ui.addSection(content, LocketI18n.tr("MÀU KHUNG PHOTOBOOTH", "FRAME PALETTE"), themeCard);

        // Filter/LUT toggle chip so preview and 1440px export stay 1:1 synchronized
        LinearLayout filterCard = ui.buildCard();
        filterCard.setOrientation(LinearLayout.HORIZONTAL);
        filterCard.setGravity(Gravity.CENTER_VERTICAL);
        filterCard.setPadding(theme.dp(14), theme.dp(10), theme.dp(14), theme.dp(10));
        TextView filterLbl = new TextView(hostActivity);
        filterLbl.setText(LocketI18n.tr("🎨 Áp dụng bộ lọc & 3D LUT đang bật", "🎨 Apply active Filter & 3D LUT"));
        filterLbl.setTextColor(LocketTheme.COLOR_WHITE);
        filterLbl.setTextSize(TypedValue.COMPLEX_UNIT_SP, 12.5f);
        filterLbl.setTypeface(theme.fontSemibold);
        filterCard.addView(filterLbl, new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));
        LocketToggleView filterToggle = new LocketToggleView(hostActivity, applyActiveFilter, true);
        filterToggle.setOnToggleListener(checked -> {
            applyActiveFilter = checked;
            renderPreviewAsync();
        });
        filterCard.addView(filterToggle);
        filterCard.setOnClickListener(v -> filterToggle.performClick());
        LinearLayout.LayoutParams fclp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        fclp.topMargin = theme.dp(10);
        content.addView(filterCard, fclp);

        // Live Burst Camera Arming Card (auto-arms when opening Photobooth if no other multi-shot mode is armed)
        if (LocketBurstPhotoboothEngine.isFeatureActive()) {
            if (!LocketBurstPhotoboothEngine.isArmed()
                    && !LocketDualCamEngine.isArmed()
                    && !LocketHalfFrameEngine.isArmed()) {
                LocketBurstPhotoboothEngine.setArmed(true);
            }
            LinearLayout burstCard = ui.buildCard();
            burstCard.setPadding(theme.dp(14), theme.dp(12), theme.dp(14), theme.dp(12));

            final TextView burstStatus = new TextView(hostActivity);
            burstStatus.setTextColor(LocketTheme.COLOR_WHITE_60);
            burstStatus.setTextSize(TypedValue.COMPLEX_UNIT_SP, 12);
            burstStatus.setTypeface(theme.fontMedium);
            burstCard.addView(burstStatus);

            final TextView burstToggleBtn = buildButton("", 0xFF121212, LocketTheme.COLOR_GOLD);
            LinearLayout.LayoutParams btLp = new LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
            btLp.topMargin = theme.dp(8);
            burstCard.addView(burstToggleBtn, btLp);

            syncBurstUi = () -> {
                boolean armed = LocketBurstPhotoboothEngine.isArmed();
                int buf = LocketBurstPhotoboothEngine.getBufferedCount();
                int target = LocketBurstPhotoboothEngine.getActiveTargetShots();
                burstStatus.setText(armed
                        ? LocketBurstPhotoboothEngine.formatProgressLabel(buf, target, LocketI18n.isVietnamese())
                        : LocketI18n.tr(
                                "Chụp " + target + " tấm liên tiếp trực tiếp trên camera — tự ghép Photobooth 2160px (4K XL) vào màn hình đăng!",
                                "Capture " + target + " sequential camera snaps — auto-composes a 2160px (4K XL) Photobooth on the review screen!"
                        ));
                burstToggleBtn.setText(armed
                        ? LocketI18n.tr("⏹ Tắt chế độ chụp liên tiếp Live Burst (" + buf + "/" + target + ")", "⏹ Disarm Live Burst Camera (" + buf + "/" + target + ")")
                        : LocketI18n.tr("📸 Bật chụp liên tiếp " + target + " ảnh Photobooth (Live Burst)", "📸 Arm Live " + target + "-Shot Burst Photobooth"));
                GradientDrawable bg = new GradientDrawable();
                bg.setCornerRadius(theme.dp(13));
                if (armed) {
                    bg.setColor(LocketTheme.COLOR_DANGER_TINT);
                    bg.setStroke(theme.dp(1), LocketTheme.COLOR_DANGER);
                    burstToggleBtn.setTextColor(LocketTheme.COLOR_DANGER);
                } else {
                    bg.setColor(LocketTheme.COLOR_GOLD);
                    burstToggleBtn.setTextColor(0xFF121212);
                }
                burstToggleBtn.setBackground(bg);
            };
            burstToggleBtn.setOnClickListener(v -> {
                boolean nowArmed = LocketBurstPhotoboothEngine.toggleArmed();
                syncBurstUi.run();
                Toast.makeText(
                        hostActivity,
                        nowArmed
                                ? LocketI18n.tr("📸 Đã bật Live Burst Photobooth! Quay lại Camera để chụp từng tấm.", "📸 Live Burst Photobooth armed! Return to Camera to snap.")
                                : LocketI18n.tr("Đã tắt Live Burst Photobooth", "Live Burst Photobooth disarmed"),
                        Toast.LENGTH_SHORT
                ).show();
            });
            syncBurstUi.run();
            ui.addSection(content, LocketI18n.tr("CHỤP LIÊN TIẾP TRỰC TIẾP", "LIVE BURST CAMERA"), burstCard);
        }

        // Export CTA
        exportButton = buildButton(
                LocketI18n.tr("Lưu ảnh ghép 2160px (4K XL) vào DCIM/Locket", "Save 2160px (4K XL) Collage to DCIM/Locket"),
                0xFF121212,
                LocketTheme.COLOR_GOLD
        );
        exportButton.setOnClickListener(v -> exportCollageAsync());
        LinearLayout.LayoutParams exLp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        exLp.topMargin = theme.dp(16);
        content.addView(exportButton, exLp);

        scroll.addView(content);
        sheet.addView(scroll, new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, 0, 1f));

        backdrop.addView(sheet);
        setContentView(backdrop);
        renderPreviewAsync();
    }

    private void addChipRow(LinearLayout parent, String[] labels, String[] values, final boolean isLayout) {
        for (int i = 0; i < labels.length; i += 2) {
            LinearLayout row = new LinearLayout(hostActivity);
            row.setOrientation(LinearLayout.HORIZONTAL);
            for (int c = 0; c < 2 && (i + c) < labels.length; c++) {
                final String val = values[i + c];
                TextView chip = new TextView(hostActivity);
                chip.setText(labels[i + c]);
                chip.setTextColor(LocketTheme.COLOR_WHITE);
                chip.setTextSize(TypedValue.COMPLEX_UNIT_SP, 12.5f);
                chip.setTypeface(theme.fontSemibold);
                chip.setGravity(Gravity.CENTER);
                chip.setPadding(theme.dp(10), theme.dp(9), theme.dp(10), theme.dp(9));
                chip.setBackground(theme.buildValueChipBackground());
                chip.setOnClickListener(v -> {
                    if (isLayout) {
                        selectedLayout = val;
                        if (isSupportedLayout(val)) {
                            LocketPatchesSettings.setOptionString(hostActivity, LocketPatchOption.BURST_PHOTOBOOTH_LAYOUT, val);
                        }
                        refreshStatusLabel();
                    } else {
                        selectedTheme = val;
                        LocketPatchesSettings.setOptionString(hostActivity, LocketPatchOption.BURST_PHOTOBOOTH_THEME, val);
                    }
                    refreshChipHighlights();
                    if (syncBurstUi != null) {
                        syncBurstUi.run();
                    }
                    renderPreviewAsync();
                });
                if (isLayout) {
                    layoutChipViews.add(chip);
                    layoutChipValues.add(val);
                } else {
                    themeChipViews.add(chip);
                    themeChipValues.add(val);
                }
                LinearLayout.LayoutParams cp = new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f);
                if (c == 0) cp.rightMargin = theme.dp(6);
                cp.bottomMargin = theme.dp(6);
                row.addView(chip, cp);
            }
            parent.addView(row);
        }
        refreshChipHighlights();
    }

    private void refreshChipHighlights() {
        applyChipStyles(layoutChipViews, layoutChipValues, selectedLayout);
        applyChipStyles(themeChipViews, themeChipValues, selectedTheme);
    }

    private void applyChipStyles(List<TextView> views, List<String> vals, String activeVal) {
        for (int i = 0; i < views.size() && i < vals.size(); i++) {
            TextView tv = views.get(i);
            boolean active = activeVal != null && activeVal.equals(vals.get(i));
            if (active) {
                GradientDrawable bg = new GradientDrawable();
                bg.setColor(LocketTheme.COLOR_GOLD_TINT);
                bg.setCornerRadius(theme.dp(10));
                bg.setStroke(Math.max(2, theme.dp(2)), LocketTheme.COLOR_GOLD);
                tv.setBackground(bg);
                tv.setTextColor(LocketTheme.COLOR_GOLD);
                tv.setTypeface(theme.fontBold);
            } else {
                tv.setBackground(theme.buildValueChipBackground());
                tv.setTextColor(LocketTheme.COLOR_WHITE);
                tv.setTypeface(theme.fontSemibold);
            }
        }
    }

    private TextView buildButton(String label, int textColor, int bgColor) {
        TextView btn = new TextView(hostActivity);
        btn.setText(label);
        btn.setTextColor(textColor);
        btn.setTextSize(TypedValue.COMPLEX_UNIT_SP, 14f);
        btn.setTypeface(theme.fontBold);
        btn.setGravity(Gravity.CENTER);
        btn.setPadding(theme.dp(14), theme.dp(12), theme.dp(14), theme.dp(12));
        GradientDrawable bg = new GradientDrawable();
        bg.setColor(bgColor);
        bg.setCornerRadius(theme.dp(14));
        btn.setBackground(bg);
        return btn;
    }

    private void launchPhotoPicker() {
        Intent intent = new Intent(Intent.ACTION_OPEN_DOCUMENT);
        intent.addCategory(Intent.CATEGORY_OPENABLE);
        intent.setType("image/*");
        intent.putExtra(Intent.EXTRA_ALLOW_MULTIPLE, true);
        intent.addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION | Intent.FLAG_GRANT_PERSISTABLE_URI_PERMISSION);
        LocketResultActivity.launch(hostActivity, intent, (resultCode, data) -> {
            if (resultCode != Activity.RESULT_OK || data == null
                    || dismissed || !isShowing() || !LocketTheme.isActivityAlive(hostActivity)) {
                return;
            }
            pickedUris.clear();
            clearStagedFiles();
            if (data.getClipData() != null) {
                int count = Math.min(4, data.getClipData().getItemCount());
                for (int i = 0; i < count; i++) {
                    Uri u = data.getClipData().getItemAt(i).getUri();
                    if (u != null) pickedUris.add(u);
                }
            } else if (data.getData() != null) {
                pickedUris.add(data.getData());
            }
            // Immediately stage picked SAF URIs into app-private cache while LocketResultActivity's
            // transient URI read grants are active so subsequent 1440px exports never lose read access.
            stagePickedUrisSynchronously(pickedUris);
            refreshStatusLabel();
            renderPreviewAsync();
        });
    }

    private void refreshStatusLabel() {
        if (statusLabel == null) {
            return;
        }
        if (pickedUris.isEmpty() && stagedFiles.isEmpty()) {
            statusLabel.setText(LocketI18n.tr(
                    "Chọn 2–4 ảnh từ thư viện để tạo ảnh ghép vuông 1:1 (1440×1440) sẵn sàng đăng Locket",
                    "Pick 2–4 gallery photos to craft a crisp 1:1 (1440×1440) collage ready for Locket"
            ));
            return;
        }
        String layoutLabel = layoutDisplayName(selectedLayout);
        statusLabel.setText(LocketI18n.tr(
                "Đã chọn " + pickedUris.size() + " ảnh  •  Bố cục: " + layoutLabel,
                "Selected " + pickedUris.size() + " photo(s)  •  Layout: " + layoutLabel
        ));
    }

    private static boolean isSupportedLayout(String layout) {
        return LAYOUT_GRID_2X2.equals(layout)
                || LAYOUT_SPLIT_1X2.equals(layout)
                || LAYOUT_SPLIT_2X1.equals(layout)
                || LAYOUT_STRIP_3.equals(layout)
                || LAYOUT_STRIP_4.equals(layout)
                || LAYOUT_POLAROID_DUO.equals(layout);
    }

    private static boolean isSupportedTheme(String themeId) {
        return THEME_WHITE.equals(themeId)
                || THEME_BLACK.equals(themeId)
                || THEME_CREAM.equals(themeId)
                || THEME_PINK.equals(themeId)
                || THEME_LAVENDER.equals(themeId)
                || THEME_CHARCOAL.equals(themeId)
                || THEME_MINT.equals(themeId)
                || THEME_SKY.equals(themeId)
                || THEME_GOLD.equals(themeId)
                || THEME_CHERRY.equals(themeId)
                || THEME_HOLO.equals(themeId)
                || THEME_PEACH.equals(themeId);
    }

    private static String layoutDisplayName(String layout) {
        if (LAYOUT_SPLIT_1X2.equals(layout)) return LocketI18n.tr("Đôi 1×2", "1×2 Split");
        if (LAYOUT_SPLIT_2X1.equals(layout)) return LocketI18n.tr("Trên-Dưới 2×1", "2×1 Top-Bottom");
        if (LAYOUT_STRIP_3.equals(layout)) return LocketI18n.tr("3 ảnh Triptych", "3-Shot Triptych");
        if (LAYOUT_STRIP_4.equals(layout)) return LocketI18n.tr("Dải 4 ảnh", "4-Strip");
        if (LAYOUT_POLAROID_DUO.equals(layout)) return LocketI18n.tr("Polaroid Đôi", "Polaroid Duo");
        return LocketI18n.tr("Lưới 2×2", "2×2 Grid");
    }

    private void stagePickedUrisSynchronously(List<Uri> uris) {
        if (uris.isEmpty()) {
            return;
        }
        ContentResolver cr = hostActivity.getContentResolver();
        File dir = new File(hostActivity.getCacheDir(), "zaxor_photobooth");
        if (!dir.exists()) {
            //noinspection ResultOfMethodCallIgnored
            dir.mkdirs();
        }
        byte[] buf = new byte[16 * 1024];
        for (int i = 0; i < uris.size(); i++) {
            Uri uri = uris.get(i);
            try {
                cr.takePersistableUriPermission(uri, Intent.FLAG_GRANT_READ_URI_PERMISSION);
            } catch (Throwable ignored) {
            }
            File dst = new File(dir, "slot_" + i + "_" + System.currentTimeMillis() + ".img");
            try (InputStream in = cr.openInputStream(uri);
                 OutputStream out = new FileOutputStream(dst)) {
                if (in == null) {
                    continue;
                }
                int n;
                while ((n = in.read(buf)) > 0) {
                    out.write(buf, 0, n);
                }
                if (dst.length() > 0L) {
                    stagedFiles.add(dst);
                }
            } catch (Throwable t) {
                LocketPatchesLogger.warn("Photobooth", "Stage URI failed: " + t.getMessage());
            }
        }
    }

    private void renderPreviewAsync() {
        final int gen = previewGeneration.incrementAndGet();
        final List<File> filesCopy;
        synchronized (this) {
            filesCopy = new ArrayList<>(stagedFiles);
        }
        final List<Uri> urisCopy = new ArrayList<>(pickedUris);
        final String layout = selectedLayout;
        final String frameTheme = selectedTheme;
        final boolean gradePhotos = applyActiveFilter;
        PREVIEW_EXECUTOR.execute(() -> {
            if (gen != previewGeneration.get() || dismissed) {
                return;
            }
            List<Bitmap> loaded = decodeSources(filesCopy, urisCopy, PREVIEW_SIZE_PX / 2);
            List<Bitmap> graded = new ArrayList<>(loaded.size());
            try {
                if (gen != previewGeneration.get() || dismissed) {
                    return;
                }
                for (Bitmap src : loaded) {
                    Bitmap proc = gradePhotos ? LocketPhotoProcessor.applyExternalEffectsIfEnabled(src) : src;
                    graded.add(proc != null ? proc : src);
                }
                if (gen != previewGeneration.get() || dismissed) {
                    return;
                }
                final Bitmap rendered = renderCollageBitmap(graded, PREVIEW_SIZE_PX, layout, frameTheme);
                mainHandler.post(() -> {
                    if (gen != previewGeneration.get() || dismissed || !isShowing()
                            || hostActivity.isFinishing() || hostActivity.isDestroyed()) {
                        if (rendered != null && !rendered.isRecycled()) {
                            rendered.recycle();
                        }
                        return;
                    }
                    // Do NOT call .recycle() on the previous previewBitmap; Android's async RenderThread
                    // may still be drawing its display list. NativeAllocationRegistry frees it once detached.
                    previewBitmap = rendered;
                    if (previewImageView != null) {
                        previewImageView.setImageBitmap(rendered);
                    }
                });
            } finally {
                for (int i = 0; i < graded.size(); i++) {
                    Bitmap g = graded.get(i);
                    Bitmap orig = i < loaded.size() ? loaded.get(i) : null;
                    if (g != null && g != orig && !g.isRecycled()) {
                        g.recycle();
                    }
                }
                recycleAll(loaded);
            }
        });
    }

    private void exportCollageAsync() {
        if (pickedUris.isEmpty() && stagedFiles.isEmpty()) {
            Toast.makeText(
                    hostActivity,
                    LocketI18n.tr("Hãy chọn ít nhất 1–4 ảnh trước khi lưu!", "Pick 1–4 photos first!"),
                    Toast.LENGTH_SHORT
            ).show();
            return;
        }
        exportButton.setEnabled(false);
        activeExports.incrementAndGet();
        final List<File> filesCopy;
        synchronized (this) {
            filesCopy = new ArrayList<>(stagedFiles);
        }
        final List<Uri> urisCopy = new ArrayList<>(pickedUris);
        final String layout = selectedLayout;
        final String frameTheme = selectedTheme;
        new Thread(() -> {
            List<Bitmap> loaded = decodeSources(filesCopy, urisCopy, EXPORT_SIZE_PX);
            List<Bitmap> graded = new ArrayList<>(loaded.size());
            Bitmap rendered = null;
            try {
                // Apply optional camera filter/Pro-Mist ONLY to the individual photos inside each
                // collage slot so the archival Polaroid frame & footer stay crisp and un-tinted.
                for (Bitmap src : loaded) {
                    Bitmap proc = applyActiveFilter
                            ? LocketPhotoProcessor.applyExternalEffectsIfEnabled(src)
                            : src;
                    graded.add(proc != null ? proc : src);
                }
                rendered = renderCollageBitmap(graded, EXPORT_SIZE_PX, layout, frameTheme);
                boolean ok = saveCollageToGallery(rendered);
                mainHandler.post(() -> {
                    if (hostActivity.isFinishing() || hostActivity.isDestroyed()) {
                        return;
                    }
                    if (exportButton != null) {
                        exportButton.setEnabled(true);
                    }
                    Toast.makeText(
                            hostActivity,
                            ok
                                    ? LocketI18n.tr("Đã lưu ảnh Photobooth vào DCIM/Locket! Mở Thư viện Locket để đăng ngay.", "Saved Photobooth collage to DCIM/Locket! Ready in Locket Gallery.")
                                    : LocketI18n.tr("Không thể lưu ảnh ghép.", "Failed to save collage."),
                            Toast.LENGTH_LONG
                    ).show();
                });
            } catch (Throwable t) {
                LocketPatchesLogger.warn("Photobooth", "Export failed: " + t.getMessage());
                mainHandler.post(() -> {
                    if (!hostActivity.isFinishing() && !hostActivity.isDestroyed() && exportButton != null) {
                        exportButton.setEnabled(true);
                    }
                });
            } finally {
                if (rendered != null && !rendered.isRecycled()) {
                    rendered.recycle();
                }
                for (int i = 0; i < graded.size(); i++) {
                    Bitmap g = graded.get(i);
                    Bitmap orig = i < loaded.size() ? loaded.get(i) : null;
                    if (g != null && g != orig && !g.isRecycled()) {
                        g.recycle();
                    }
                }
                recycleAll(loaded);
                if (activeExports.decrementAndGet() == 0 && dismissed) {
                    clearStagedFiles();
                }
            }
        }, "LocketPhotoboothExport").start();
    }

    private List<Bitmap> decodeSources(List<File> files, List<Uri> fallbackUris, int maxSide) {
        if (files != null && !files.isEmpty()) {
            List<Bitmap> list = new ArrayList<>(files.size());
            for (File f : files) {
                if (f == null || !f.isFile()) {
                    continue;
                }
                Bitmap b = LocketBitmapLoader.decodeOriented(f, maxSide);
                if (b != null) {
                    list.add(b);
                }
            }
            if (!list.isEmpty()) {
                return list;
            }
        }
        return decodeUris(fallbackUris, maxSide);
    }

    private List<Bitmap> decodeUris(List<Uri> uris, int maxSide) {
        List<Bitmap> list = new ArrayList<>();
        for (Uri uri : uris) {
            Bitmap b = LocketBitmapLoader.decodeOriented(hostActivity, uri, maxSide);
            if (b != null) {
                list.add(b);
            }
        }
        return list;
    }

    /** Renders a square 1:1 Photobooth bitmap with authentic margins, center-crop cells & footer caption. */
    static Bitmap renderCollageBitmap(List<Bitmap> photos, int size, String layout, String themeId) {
        Bitmap out = Bitmap.createBitmap(size, size, Bitmap.Config.ARGB_8888);
        Canvas canvas = new Canvas(out);

        int bgColor;
        int inkColor;
        int cellPlaceholder;
        if (THEME_BLACK.equals(themeId)) {
            bgColor = 0xFF101013;
            inkColor = 0xCCFFFFFF;
            cellPlaceholder = 0xFF202026;
        } else if (THEME_CREAM.equals(themeId)) {
            bgColor = 0xFFF5EFE2;
            inkColor = 0xCC3B332B;
            cellPlaceholder = 0xFFE5DDD0;
        } else if (THEME_PINK.equals(themeId)) {
            bgColor = 0xFFFCE8EE;
            inkColor = 0xCC5C2D3C;
            cellPlaceholder = 0xFFF0D0DA;
        } else if (THEME_LAVENDER.equals(themeId)) {
            bgColor = 0xFFF0EBF8;
            inkColor = 0xCC433262;
            cellPlaceholder = 0xFFDFD5F0;
        } else if (THEME_CHARCOAL.equals(themeId)) {
            bgColor = 0xFF22252B;
            inkColor = 0xCCEBECEE;
            cellPlaceholder = 0xFF32363F;
        } else if (THEME_MINT.equals(themeId)) {
            bgColor = 0xFFE6F7F2;
            inkColor = 0xCC1D5B4C;
            cellPlaceholder = 0xFFCBECE2;
        } else if (THEME_SKY.equals(themeId)) {
            bgColor = 0xFFE8F3FC;
            inkColor = 0xCC1D4B73;
            cellPlaceholder = 0xFFD0E4F7;
        } else if (THEME_GOLD.equals(themeId)) {
            bgColor = 0xFF1B170D;
            inkColor = 0xFFFFC13B;
            cellPlaceholder = 0xFF2B2415;
        } else if (THEME_CHERRY.equals(themeId)) {
            bgColor = 0xFFFFEAD6;
            inkColor = 0xCC960C27;
            cellPlaceholder = 0xFFFFD9C8;
        } else if (THEME_HOLO.equals(themeId)) {
            bgColor = 0xFFF4EBFF;
            inkColor = 0xCC4A2B7A;
            cellPlaceholder = 0xFFE3D5FF;
        } else if (THEME_PEACH.equals(themeId)) {
            bgColor = 0xFFFFE6C2;
            inkColor = 0xCCA84312;
            cellPlaceholder = 0xFFFFD2A0;
        } else {
            bgColor = 0xFFFAF9F6;
            inkColor = 0xCC222226;
            cellPlaceholder = 0xFFE6E4DF;
        }
        canvas.drawColor(bgColor);

        float pad = size * 0.055f;
        float gap = size * 0.024f;
        float footerH = size * 0.105f;
        float contentW = size - pad * 2f;
        float contentH = size - pad - footerH;

        List<RectF> slots = computeCollageSlots(layout, pad, contentW, contentH, gap);
        Paint cellPaint = new Paint(Paint.ANTI_ALIAS_FLAG | Paint.FILTER_BITMAP_FLAG);
        Paint phPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
        phPaint.setColor(cellPlaceholder);
        Paint borderPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
        borderPaint.setStyle(Paint.Style.STROKE);
        borderPaint.setStrokeWidth(Math.max(1.5f, size * 0.002f));
        borderPaint.setColor(THEME_GOLD.equals(themeId) ? 0x66FFB000
                : ((THEME_BLACK.equals(themeId) || THEME_CHARCOAL.equals(themeId)) ? 0x26FFFFFF : 0x1E000000));

        float cellRadius = size * 0.016f;
        for (int i = 0; i < slots.size(); i++) {
            RectF dst = slots.get(i);
            canvas.drawRoundRect(dst, cellRadius, cellRadius, phPaint);
            if (photos != null && !photos.isEmpty()) {
                Bitmap src = photos.get(i % photos.size());
                if (src != null && !src.isRecycled()) {
                    Rect srcRect = computeCenterCropRect(src.getWidth(), src.getHeight(), dst.width() / Math.max(1f, dst.height()));
                    android.graphics.Path clip = new android.graphics.Path();
                    clip.addRoundRect(dst, cellRadius, cellRadius, android.graphics.Path.Direction.CW);
                    canvas.save();
                    canvas.clipPath(clip);
                    canvas.drawBitmap(src, srcRect, dst, cellPaint);
                    canvas.restore();
                }
            }
            canvas.drawRoundRect(dst, cellRadius, cellRadius, borderPaint);
        }

        if (LAYOUT_STRIP_4.equals(layout)) {
            Paint sprocket = new Paint(Paint.ANTI_ALIAS_FLAG);
            sprocket.setColor((THEME_BLACK.equals(themeId) || THEME_CHARCOAL.equals(themeId) || THEME_GOLD.equals(themeId))
                    ? 0x38FFFFFF : 0x28000000);
            float holeW = size * 0.014f;
            float holeH = size * 0.022f;
            float leftX = pad * 0.36f;
            float rightX = size - pad * 0.36f - holeW;
            for (float y = pad; y < size - footerH; y += holeH * 2.2f) {
                canvas.drawRoundRect(new RectF(leftX, y, leftX + holeW, y + holeH), holeW * 0.25f, holeW * 0.25f, sprocket);
                canvas.drawRoundRect(new RectF(rightX, y, rightX + holeW, y + holeH), holeW * 0.25f, holeW * 0.25f, sprocket);
            }
        }

        // Authentic archival photobooth footer strip
        Paint footerPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
        footerPaint.setTypeface(Typeface.create(Typeface.MONOSPACE, Typeface.BOLD));
        footerPaint.setColor(inkColor);
        footerPaint.setTextSize(Math.max(14f, size * 0.025f));
        footerPaint.setTextAlign(Paint.Align.CENTER);
        footerPaint.setLetterSpacing(0.16f);
        String dateText = LocketPhotoProcessor.formatRetroDate(
                System.currentTimeMillis(),
                LocketPhotoProcessor.STAMP_MINIMAL_WHITE,
                TimeZone.getDefault()
        );
        canvas.drawText("LOCKET PHOTOBOOTH  •  " + dateText, size * 0.5f, size - footerH * 0.38f, footerPaint);
        return out;
    }

    static List<RectF> computeCollageSlots(String layout, float pad, float w, float h, float gap) {
        List<RectF> slots = new ArrayList<>();
        if (LAYOUT_SPLIT_1X2.equals(layout)) {
            float cellW = (w - gap) * 0.5f;
            slots.add(new RectF(pad, pad, pad + cellW, pad + h));
            slots.add(new RectF(pad + cellW + gap, pad, pad + w, pad + h));
        } else if (LAYOUT_SPLIT_2X1.equals(layout)) {
            float cellH = (h - gap) * 0.5f;
            slots.add(new RectF(pad, pad, pad + w, pad + cellH));
            slots.add(new RectF(pad, pad + cellH + gap, pad + w, pad + h));
        } else if (LAYOUT_STRIP_3.equals(layout)) {
            // Editorial 3-shot triptych: 1 wide hero panel on top + 2 balanced panels below
            float topH = (h - gap) * 0.52f;
            float botH = h - gap - topH;
            float cellW = (w - gap) * 0.5f;
            slots.add(new RectF(pad, pad, pad + w, pad + topH));
            slots.add(new RectF(pad, pad + topH + gap, pad + cellW, pad + h));
            slots.add(new RectF(pad + cellW + gap, pad + topH + gap, pad + w, pad + h));
        } else if (LAYOUT_STRIP_4.equals(layout)) {
            // Classic twin vertical 4-photo strip aesthetic centered inside square canvas
            float stripW = w * 0.44f;
            float stripGap = w * 0.06f;
            float leftX = pad + (w - stripW * 2f - stripGap) * 0.5f;
            float rightX = leftX + stripW + stripGap;
            float cellH = (h - gap * 3f) * 0.25f;
            for (int r = 0; r < 4; r++) {
                float top = pad + r * (cellH + gap);
                slots.add(new RectF(leftX, top, leftX + stripW, top + cellH));
            }
            for (int r = 0; r < 4; r++) {
                float top = pad + r * (cellH + gap);
                slots.add(new RectF(rightX, top, rightX + stripW, top + cellH));
            }
        } else if (LAYOUT_POLAROID_DUO.equals(layout)) {
            float cellW = (w - gap * 1.4f) * 0.5f;
            float cellH = Math.min(h * 0.84f, cellW * 1.25f);
            float top = pad + (h - cellH) * 0.35f;
            slots.add(new RectF(pad, top, pad + cellW, top + cellH));
            slots.add(new RectF(pad + cellW + gap * 1.4f, top, pad + w, top + cellH));
        } else {
            // Default 2x2 grid
            float cellW = (w - gap) * 0.5f;
            float cellH = (h - gap) * 0.5f;
            slots.add(new RectF(pad, pad, pad + cellW, pad + cellH));
            slots.add(new RectF(pad + cellW + gap, pad, pad + w, pad + cellH));
            slots.add(new RectF(pad, pad + cellH + gap, pad + cellW, pad + h));
            slots.add(new RectF(pad + cellW + gap, pad + cellH + gap, pad + w, pad + h));
        }
        return slots;
    }

    private static Rect computeCenterCropRect(int srcW, int srcH, float dstAspect) {
        float srcAspect = srcW / (float) Math.max(1, srcH);
        if (srcAspect > dstAspect) {
            int cropW = Math.max(1, Math.round(srcH * dstAspect));
            int left = (srcW - cropW) / 2;
            return new Rect(left, 0, left + cropW, srcH);
        }
        int cropH = Math.max(1, Math.round(srcW / Math.max(0.01f, dstAspect)));
        int top = (srcH - cropH) / 2;
        return new Rect(0, top, srcW, top + cropH);
    }

    private boolean saveCollageToGallery(Bitmap bmp) throws IOException {
        String ts = new SimpleDateFormat("yyyyMMdd_HHmmss", Locale.US).format(new Date());
        String name = "Locket_Photobooth_" + ts + ".jpg";
        if (Build.VERSION.SDK_INT >= 29) {
            ContentResolver cr = hostActivity.getContentResolver();
            ContentValues cv = new ContentValues();
            cv.put(MediaStore.Images.Media.DISPLAY_NAME, name);
            cv.put(MediaStore.Images.Media.MIME_TYPE, "image/jpeg");
            cv.put(MediaStore.Images.Media.RELATIVE_PATH, Environment.DIRECTORY_DCIM + "/Locket");
            cv.put(MediaStore.Images.Media.IS_PENDING, 1);
            Uri uri = cr.insert(MediaStore.Images.Media.EXTERNAL_CONTENT_URI, cv);
            if (uri == null) {
                cv.put(MediaStore.Images.Media.RELATIVE_PATH, Environment.DIRECTORY_PICTURES + "/Locket");
                uri = cr.insert(MediaStore.Images.Media.EXTERNAL_CONTENT_URI, cv);
            }
            if (uri == null) return false;
            try (OutputStream out = cr.openOutputStream(uri)) {
                if (out == null || !bmp.compress(Bitmap.CompressFormat.JPEG, 94, out)) {
                    cr.delete(uri, null, null);
                    return false;
                }
            } catch (IOException | RuntimeException ex) {
                cr.delete(uri, null, null);
                throw ex;
            }
            ContentValues done = new ContentValues();
            done.put(MediaStore.Images.Media.IS_PENDING, 0);
            cr.update(uri, done, null, null);
            return true;
        }
        @SuppressWarnings("deprecation")
        File dir = new File(Environment.getExternalStoragePublicDirectory(Environment.DIRECTORY_DCIM), "Locket");
        if (!dir.exists() && !dir.mkdirs()) return false;
        File outFile = new File(dir, name);
        try (FileOutputStream fos = new FileOutputStream(outFile)) {
            bmp.compress(Bitmap.CompressFormat.JPEG, 94, fos);
        }
        MediaScannerConnection.scanFile(hostActivity, new String[]{outFile.getAbsolutePath()}, new String[]{"image/jpeg"}, null);
        return true;
    }

    private static void recycleAll(List<Bitmap> list) {
        for (Bitmap b : list) {
            if (b != null && !b.isRecycled()) b.recycle();
        }
    }

    @SuppressWarnings("deprecation")
    private static int legacyBottomInset(WindowInsets insets) {
        return insets.getSystemWindowInsetBottom();
    }
}
