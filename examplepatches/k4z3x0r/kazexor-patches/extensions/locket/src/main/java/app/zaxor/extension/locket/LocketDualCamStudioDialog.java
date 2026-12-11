/*
 * KazeXor Patches — Copyright (C) 2026 k4z3x0r (https://github.com/k4z3x0r/kazexor-patches)
 * SPDX-License-Identifier: GPL-3.0-or-later
 *
 * Subject to GPL-3.0 Section 7(b) & 7(c) additional terms in NOTICE:
 * Any redistribution, fork, or derivative work MUST preserve this notice
 * and visibly credit https://github.com/k4z3x0r/kazexor-patches.
 */
// extensions/locket/src/main/java/app/zaxor/extension/locket/LocketDualCamStudioDialog.java
// Java / Android API 26+ / Interactive BeReal-Style Dual-Camera PiP Studio & 2-Photo Gallery Composer

package app.zaxor.extension.locket;

import android.app.Activity;
import android.app.AlertDialog;
import android.app.Dialog;
import android.content.Intent;
import android.content.res.ColorStateList;
import android.graphics.Bitmap;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.LinearGradient;
import android.graphics.Paint;
import android.graphics.Shader;
import android.graphics.Typeface;
import android.graphics.drawable.ColorDrawable;
import android.graphics.drawable.GradientDrawable;
import android.net.Uri;
import android.os.Build;
import android.os.Handler;
import android.os.Looper;
import android.util.TypedValue;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.view.Window;
import android.view.WindowInsetsController;
import android.view.WindowManager;
import android.widget.FrameLayout;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.SeekBar;
import android.widget.TextView;
import android.widget.Toast;

import java.io.File;
import java.io.FileOutputStream;
import java.io.InputStream;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.atomic.AtomicInteger;

/**
 * Interactive Studio for BeReal-style Dual-Camera PiP moments: configure corner, border style,
 * PiP size, swap Main/PiP, arm live 2-shot camera mode, or pick any 2 gallery photos via SAF and
 * export a crisp 1080x1080 composite directly to {@code DCIM/Locket/}.
 */
final class LocketDualCamStudioDialog extends Dialog {

    private static final ExecutorService WORKER = Executors.newSingleThreadExecutor(r -> {
        Thread t = new Thread(r, "ZaxorDualCamStudioWorker");
        t.setDaemon(true);
        return t;
    });

    private final Activity hostActivity;
    private final LocketTheme theme;
    private final Runnable onChanged;
    private final Handler mainHandler = new Handler(Looper.getMainLooper());
    private final AtomicInteger renderGen = new AtomicInteger(0);
    private volatile boolean dismissed;
    private boolean userPickedMain;
    private boolean userPickedPip;

    private String corner;
    private String borderStyle;
    private int scalePct;
    private boolean swapMainPip;

    private volatile Bitmap sampleMain;
    private volatile Bitmap samplePip;
    private Bitmap previewComposite;

    private ImageView previewView;
    private TextView scaleLabel;
    private TextView armBtn;
    private TextView swapBtn;
    private final TextView[] cornerBtns = new TextView[4];
    private final TextView[] borderBtns = new TextView[4];

    private static final String[] CORNERS = {
            LocketDualCamEngine.CORNER_TOP_LEFT,
            LocketDualCamEngine.CORNER_TOP_RIGHT,
            LocketDualCamEngine.CORNER_BOTTOM_LEFT,
            LocketDualCamEngine.CORNER_BOTTOM_RIGHT,
    };
    private static final String[] BORDERS = {
            LocketDualCamEngine.BORDER_GOLD_GLOW,
            LocketDualCamEngine.BORDER_WHITE,
            LocketDualCamEngine.BORDER_POLAROID,
            LocketDualCamEngine.BORDER_DARK,
    };

    LocketDualCamStudioDialog(Activity activity, LocketTheme theme, Runnable onChanged) {
        super(activity, android.R.style.Theme_Translucent_NoTitleBar);
        this.hostActivity = activity;
        this.theme = theme;
        this.onChanged = onChanged;
        this.corner = LocketDualCamEngine.normalizeCorner(
                LocketPatchesSettings.getOptionString(LocketPatchOption.DUAL_CAM_CORNER));
        this.borderStyle = LocketDualCamEngine.normalizeBorderStyle(
                LocketPatchesSettings.getOptionString(LocketPatchOption.DUAL_CAM_BORDER_STYLE));
        this.scalePct = Math.max(22, Math.min(40,
                LocketPatchesSettings.getOptionInt(LocketPatchOption.DUAL_CAM_PIP_SCALE_PCT)));
        this.swapMainPip = LocketPatchesSettings.getOptionBoolean(LocketPatchOption.DUAL_CAM_SWAP_MAIN_PIP);
        this.sampleMain = buildSampleBackdrop(512, 0xFF1D3557, 0xFF457B9D, LocketI18n.tr("CAM SAU • 1×", "BACK CAM • 1×"));
        this.samplePip = buildSampleBackdrop(360, 0xFFE76F51, 0xFFF4A261, LocketI18n.tr("CAM TRƯỚC", "SELFIE"));
        buildUi();
        renderPreview();
    }

    @Override
    protected void onStart() {
        super.onStart();
        LocketSheetComponents.configureEdgeToEdgeWindow(this, false);
    }

    @Override
    protected void onStop() {
        dismissed = true;
        renderGen.incrementAndGet();
        mainHandler.removeCallbacksAndMessages(null);
        LocketPatchesEntry.unregisterDialog(this);
        super.onStop();
        if (previewView != null) {
            previewView.setImageDrawable(null);
        }
        previewComposite = null;
        sampleMain = null;
        samplePip = null;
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
        backdrop.addView(sheet, new FrameLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT, Gravity.BOTTOM));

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

        // Header
        LinearLayout header = new LinearLayout(hostActivity);
        header.setOrientation(LinearLayout.HORIZONTAL);
        header.setGravity(Gravity.CENTER_VERTICAL);
        header.setPadding(theme.dp(20), theme.dp(4), theme.dp(16), theme.dp(8));

        TextView title = new TextView(hostActivity);
        title.setText(LocketI18n.tr("🤳 Studio Camera Kép Dual-Cam PiP", "🤳 Dual-Camera PiP Studio (BeReal)"));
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

        ScrollView scroll = new ScrollView(hostActivity);
        scroll.setVerticalScrollBarEnabled(false);
        LinearLayout body = new LinearLayout(hostActivity);
        body.setOrientation(LinearLayout.VERTICAL);
        body.setPadding(theme.dp(18), theme.dp(4), theme.dp(18), theme.dp(24));

        // 1. Live Square Composite Preview
        previewView = new ImageView(hostActivity);
        previewView.setScaleType(ImageView.ScaleType.FIT_CENTER);
        previewView.setAdjustViewBounds(true);
        LinearLayout.LayoutParams pvp = new LinearLayout.LayoutParams(theme.dp(210), theme.dp(210));
        pvp.gravity = Gravity.CENTER_HORIZONTAL;
        pvp.bottomMargin = theme.dp(12);
        body.addView(previewView, pvp);

        // 2. Arm Live 2-Shot Mode + Swap Buttons
        LinearLayout topRow = new LinearLayout(hostActivity);
        topRow.setOrientation(LinearLayout.HORIZONTAL);

        armBtn = buildChip("", LocketDualCamEngine.isArmed(), accent);
        armBtn.setOnClickListener(v -> {
            boolean nowArmed = LocketDualCamEngine.toggleArmed();
            refreshArmAndSwapLabels(accent);
            Toast.makeText(hostActivity,
                    nowArmed
                            ? LocketI18n.tr("Đã bật Dual-Cam 2 bước! Chụp 2 tấm liên tiếp trên camera", "Dual-Cam armed! Snap 2 photos in a row")
                            : LocketI18n.tr("Đã tắt chế độ chụp Dual-Cam", "Dual-Cam capture disarmed"),
                    Toast.LENGTH_SHORT).show();
        });
        LinearLayout.LayoutParams al1 = new LinearLayout.LayoutParams(0, theme.dp(38), 1.3f);
        al1.rightMargin = theme.dp(6);
        topRow.addView(armBtn, al1);

        swapBtn = buildChip("", swapMainPip, accent);
        swapBtn.setOnClickListener(v -> {
            swapMainPip = !swapMainPip;
            LocketPatchesSettings.setOptionBoolean(hostActivity, LocketPatchOption.DUAL_CAM_SWAP_MAIN_PIP, swapMainPip);
            refreshArmAndSwapLabels(accent);
            renderPreview();
            notifyChanged();
        });
        LinearLayout.LayoutParams al2 = new LinearLayout.LayoutParams(0, theme.dp(38), 1f);
        al2.leftMargin = theme.dp(6);
        topRow.addView(swapBtn, al2);
        body.addView(topRow);

        // 3. Corner Selector
        body.addView(buildSectionLabel(LocketI18n.tr("VỊ TRÍ KHUNG ẢNH PHỤ (GÓC PiP)", "PiP CORNER PLACEMENT")));
        LinearLayout cornerRow = new LinearLayout(hostActivity);
        cornerRow.setOrientation(LinearLayout.HORIZONTAL);
        String[] cornerLabels = {
                LocketI18n.tr("Trên trái", "Top-L"),
                LocketI18n.tr("Trên phải", "Top-R"),
                LocketI18n.tr("Dưới trái", "Bot-L"),
                LocketI18n.tr("Dưới phải", "Bot-R"),
        };
        for (int i = 0; i < CORNERS.length; i++) {
            final String cVal = CORNERS[i];
            TextView chip = buildChip(cornerLabels[i], cVal.equals(corner), accent);
            cornerBtns[i] = chip;
            LinearLayout.LayoutParams clp = new LinearLayout.LayoutParams(0, theme.dp(34), 1f);
            clp.leftMargin = theme.dp(2);
            clp.rightMargin = theme.dp(2);
            chip.setOnClickListener(v -> {
                corner = cVal;
                LocketPatchesSettings.setOptionString(hostActivity, LocketPatchOption.DUAL_CAM_CORNER, cVal);
                refreshSelections(accent);
                renderPreview();
                notifyChanged();
            });
            cornerRow.addView(chip, clp);
        }
        body.addView(cornerRow);

        // 4. Border Style Selector
        body.addView(buildSectionLabel(LocketI18n.tr("KIỂU VIỀN KHUNG PiP", "PiP BORDER STYLE")));
        LinearLayout borderRow = new LinearLayout(hostActivity);
        borderRow.setOrientation(LinearLayout.HORIZONTAL);
        String[] borderLabels = {"Gold Glow", LocketI18n.tr("Trắng", "White"), "Polaroid", LocketI18n.tr("Tối", "Dark")};
        for (int i = 0; i < BORDERS.length; i++) {
            final String bVal = BORDERS[i];
            TextView chip = buildChip(borderLabels[i], bVal.equals(borderStyle), accent);
            borderBtns[i] = chip;
            LinearLayout.LayoutParams blp = new LinearLayout.LayoutParams(0, theme.dp(34), 1f);
            blp.leftMargin = theme.dp(2);
            blp.rightMargin = theme.dp(2);
            chip.setOnClickListener(v -> {
                borderStyle = bVal;
                LocketPatchesSettings.setOptionString(hostActivity, LocketPatchOption.DUAL_CAM_BORDER_STYLE, bVal);
                refreshSelections(accent);
                renderPreview();
                notifyChanged();
            });
            borderRow.addView(chip, blp);
        }
        body.addView(borderRow);

        // 5. Scale SeekBar
        scaleLabel = new TextView(hostActivity);
        scaleLabel.setTextColor(LocketTheme.COLOR_WHITE_60);
        scaleLabel.setTextSize(TypedValue.COMPLEX_UNIT_SP, 12);
        LinearLayout.LayoutParams slp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        slp.topMargin = theme.dp(10);
        scaleLabel.setText(LocketI18n.tr("Kích thước khung phụ: ", "PiP inset scale: ") + scalePct + "%");
        body.addView(scaleLabel, slp);

        SeekBar sb = new SeekBar(hostActivity);
        sb.setMax(18);
        sb.setProgress(scalePct - 22);
        sb.setProgressTintList(ColorStateList.valueOf(accent));
        sb.setThumbTintList(ColorStateList.valueOf(accent));
        sb.setProgressBackgroundTintList(ColorStateList.valueOf(LocketTheme.COLOR_WHITE_20));
        sb.setOnSeekBarChangeListener(new SeekBar.OnSeekBarChangeListener() {
            @Override
            public void onProgressChanged(SeekBar seekBar, int progress, boolean fromUser) {
                scalePct = 22 + progress;
                scaleLabel.setText(LocketI18n.tr("Kích thước khung phụ: ", "PiP inset scale: ") + scalePct + "%");
                renderPreview();
            }

            @Override
            public void onStartTrackingTouch(SeekBar seekBar) {
            }

            @Override
            public void onStopTrackingTouch(SeekBar seekBar) {
                LocketPatchesSettings.setOptionInt(hostActivity, LocketPatchOption.DUAL_CAM_PIP_SCALE_PCT, scalePct);
                notifyChanged();
            }
        });
        body.addView(sb);

        // 6. Gallery 2-Photo Picker + Export
        body.addView(buildSectionLabel(LocketI18n.tr("GHÉP 2 ẢNH THƯ VIỆN & XUẤT DCIM/LOCKET", "GALLERY 2-PHOTO COMPOSER")));
        LinearLayout pickRow = new LinearLayout(hostActivity);
        pickRow.setOrientation(LinearLayout.HORIZONTAL);

        TextView p1 = buildChip(LocketI18n.tr("🖼 Chọn ảnh nền", "🖼 Pick Main Photo"), false, accent);
        p1.setOnClickListener(v -> pickPhotoViaSaf(true));
        LinearLayout.LayoutParams p1lp = new LinearLayout.LayoutParams(0, theme.dp(38), 1f);
        p1lp.rightMargin = theme.dp(5);
        pickRow.addView(p1, p1lp);

        TextView p2 = buildChip(LocketI18n.tr("🤳 Chọn ảnh PiP", "🤳 Pick PiP Photo"), false, accent);
        p2.setOnClickListener(v -> pickPhotoViaSaf(false));
        LinearLayout.LayoutParams p2lp = new LinearLayout.LayoutParams(0, theme.dp(38), 1f);
        p2lp.leftMargin = theme.dp(5);
        pickRow.addView(p2, p2lp);
        body.addView(pickRow);

        TextView exportBtn = new TextView(hostActivity);
        exportBtn.setText(LocketI18n.tr("💾 Xuất ảnh Dual-Cam 1080×1080 vào DCIM/Locket", "💾 Export 1080×1080 Dual-Cam to DCIM/Locket"));
        exportBtn.setGravity(Gravity.CENTER);
        exportBtn.setTextColor(0xFF111114);
        exportBtn.setTextSize(TypedValue.COMPLEX_UNIT_SP, 13.5f);
        exportBtn.setTypeface(Typeface.DEFAULT_BOLD);
        GradientDrawable expBg = new GradientDrawable();
        expBg.setColor(accent);
        expBg.setCornerRadius(theme.dp(14));
        exportBtn.setBackground(expBg);
        LinearLayout.LayoutParams exLp = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, theme.dp(44));
        exLp.topMargin = theme.dp(10);
        exportBtn.setOnClickListener(v -> exportComposite());
        body.addView(exportBtn, exLp);

        scroll.addView(body);
        sheet.addView(scroll, new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));
        LocketSheetComponents.applyBottomInsets(backdrop, sheet, 0, 0, 0, theme.dp(8), false);
        setContentView(backdrop);
        refreshArmAndSwapLabels(accent);
    }

    private void pickPhotoViaSaf(final boolean isMain) {
        Intent pick = new Intent(Intent.ACTION_OPEN_DOCUMENT);
        pick.addCategory(Intent.CATEGORY_OPENABLE);
        pick.setType("image/*");
        pick.addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION);
        LocketResultActivity.launch(hostActivity, pick, (resultCode, data) -> {
            if (resultCode != Activity.RESULT_OK || data == null || data.getData() == null
                    || dismissed || !isShowing() || !LocketTheme.isActivityAlive(hostActivity)) {
                return;
            }
            final File staged = stageUriToTempFile(data.getData());
            if (staged == null) {
                Toast.makeText(hostActivity, LocketI18n.tr("Không đọc được ảnh đã chọn", "Could not decode selected image"), Toast.LENGTH_SHORT).show();
                return;
            }
            WORKER.execute(() -> {
                Bitmap decoded = null;
                try {
                    decoded = LocketBitmapLoader.decodeOriented(staged, 1080);
                } finally {
                    //noinspection ResultOfMethodCallIgnored
                    staged.delete();
                }
                final Bitmap result = decoded;
                mainHandler.post(() -> {
                    if (dismissed || !isShowing() || !LocketTheme.isActivityAlive(hostActivity)) {
                        recycleSafely(result);
                        return;
                    }
                    if (result == null) {
                        Toast.makeText(hostActivity, LocketI18n.tr("Không đọc được ảnh đã chọn", "Could not decode selected image"), Toast.LENGTH_SHORT).show();
                        return;
                    }
                    if (isMain) {
                        sampleMain = result;
                        userPickedMain = true;
                    } else {
                        samplePip = result;
                        userPickedPip = true;
                    }
                    renderPreview();
                });
            });
        });
    }

    private File stageUriToTempFile(Uri uri) {
        try {
            File dir = new File(hostActivity.getCacheDir(), "zaxor_dualcam");
            if (!dir.exists()) {
                //noinspection ResultOfMethodCallIgnored
                dir.mkdirs();
            }
            File dst = new File(dir, "dc_" + System.currentTimeMillis() + ".img");
            try (InputStream is = hostActivity.getContentResolver().openInputStream(uri);
                 FileOutputStream fos = new FileOutputStream(dst)) {
                if (is == null) return null;
                byte[] buf = new byte[16384];
                int n;
                while ((n = is.read(buf)) > 0) {
                    fos.write(buf, 0, n);
                }
                fos.flush();
            }
            return dst.length() > 32L ? dst : null;
        } catch (Throwable t) {
            return null;
        }
    }

    private void exportComposite() {
        if (!userPickedMain && !userPickedPip) {
            app.zaxor.aurora.AuroraComponents.showGlassMessageModal(hostActivity, LocketTheme.brandSpec(hostActivity),
                    LocketI18n.tr("Chưa chọn ảnh thư viện", "Using Placeholder Samples"),
                    LocketI18n.tr("Dual-Camera PiP Studio", "Dual-Camera PiP Studio"),
                    LocketI18n.tr(
                            "Bạn chưa chọn ảnh nền hoặc ảnh PiP từ thư viện. Bạn vẫn muốn xuất khung mẫu minh họa chứ?",
                            "You haven't picked gallery photos yet. Export the placeholder sample anyway?"),
                    false,
                    LocketI18n.tr("Vẫn xuất", "Export Anyway"), this::exportCompositeAsync,
                    LocketI18n.tr("Chọn ảnh trước", "Pick Photos First"), null, null, null);
            return;
        }
        exportCompositeAsync();
    }

    private void exportCompositeAsync() {
        final Bitmap mainSnap = sampleMain;
        final Bitmap pipSnap = samplePip;
        if (mainSnap == null || pipSnap == null) {
            return;
        }
        final String cornerSnap = corner;
        final String borderSnap = borderStyle;
        final int scaleSnap = scalePct;
        final boolean swapSnap = swapMainPip;
        WORKER.execute(() -> {
            Uri saved = null;
            Bitmap out = LocketDualCamEngine.composeDualCam(mainSnap, pipSnap, cornerSnap, borderSnap, scaleSnap, swapSnap);
            if (out != null) {
                try {
                    Bitmap scaled = (out.getWidth() != 1080) ? Bitmap.createScaledBitmap(out, 1080, 1080, true) : out;
                    try {
                        saved = LocketDualCamEngine.exportToGallery(hostActivity, scaled);
                    } finally {
                        if (scaled != out && !scaled.isRecycled()) scaled.recycle();
                    }
                } finally {
                    if (!out.isRecycled()) out.recycle();
                }
            }
            final Uri finalSaved = saved;
            mainHandler.post(() -> {
                if (!LocketTheme.isActivityAlive(hostActivity)) {
                    return;
                }
                if (finalSaved != null) {
                    LocketPatchesLogger.info("DualCam", "Exported Dual-Cam composite -> " + finalSaved);
                    Toast.makeText(hostActivity,
                            LocketI18n.tr("Đã lưu ảnh Dual-Cam vào DCIM/Locket!", "Saved Dual-Cam photo to DCIM/Locket!"),
                            Toast.LENGTH_SHORT).show();
                } else {
                    Toast.makeText(hostActivity, LocketI18n.tr("Xuất ảnh thất bại", "Export failed"), Toast.LENGTH_SHORT).show();
                }
            });
        });
    }

    private void renderPreview() {
        final Bitmap mainSnap = sampleMain;
        final Bitmap pipSnap = samplePip;
        if (previewView == null || mainSnap == null || pipSnap == null) {
            return;
        }
        final int gen = renderGen.incrementAndGet();
        final String cornerSnap = corner;
        final String borderSnap = borderStyle;
        final int scaleSnap = scalePct;
        final boolean swapSnap = swapMainPip;
        WORKER.execute(() -> {
            Bitmap next = LocketDualCamEngine.composeDualCam(mainSnap, pipSnap, cornerSnap, borderSnap, scaleSnap, swapSnap);
            mainHandler.post(() -> {
                if (gen != renderGen.get() || dismissed || !isShowing()
                        || !LocketTheme.isActivityAlive(hostActivity) || previewView == null) {
                    recycleSafely(next);
                    return;
                }
                if (next != null) {
                    previewComposite = next;
                    previewView.setImageBitmap(next);
                }
            });
        });
    }

    private void refreshArmAndSwapLabels(int accent) {
        boolean armed = LocketDualCamEngine.isArmed();
        styleChip(armBtn, armed, accent);
        armBtn.setText(armed
                ? LocketI18n.tr("📸 Đang bật Dual-Cam", "📸 Dual-Cam Armed")
                : LocketI18n.tr("📸 Bật Dual-Cam 2 bước", "📸 Arm 2-Shot Dual-Cam"));
        styleChip(swapBtn, swapMainPip, accent);
        swapBtn.setText(LocketI18n.tr("⇄ Đảo Nền ↔ PiP", "⇄ Swap Main ↔ PiP"));
    }

    private void refreshSelections(int accent) {
        for (int i = 0; i < CORNERS.length; i++) {
            styleChip(cornerBtns[i], CORNERS[i].equals(corner), accent);
        }
        for (int i = 0; i < BORDERS.length; i++) {
            styleChip(borderBtns[i], BORDERS[i].equals(borderStyle), accent);
        }
    }

    private static Bitmap buildSampleBackdrop(int size, int c1, int c2, String label) {
        Bitmap bmp = Bitmap.createBitmap(size, size, Bitmap.Config.ARGB_8888);
        Canvas c = new Canvas(bmp);
        Paint bg = new Paint();
        bg.setShader(new LinearGradient(0f, 0f, size, size, c1, c2, Shader.TileMode.CLAMP));
        c.drawRect(0f, 0f, size, size, bg);
        Paint txt = new Paint(Paint.ANTI_ALIAS_FLAG);
        txt.setColor(0xDDFFFFFF);
        txt.setTypeface(Typeface.DEFAULT_BOLD);
        txt.setTextAlign(Paint.Align.CENTER);
        txt.setTextSize(size * 0.09f);
        c.drawText(label, size * 0.5f, size * 0.54f, txt);
        return bmp;
    }

    private TextView buildSectionLabel(String text) {
        TextView tv = new TextView(hostActivity);
        tv.setText(text);
        tv.setTextColor(LocketTheme.COLOR_WHITE_50);
        tv.setTextSize(TypedValue.COMPLEX_UNIT_SP, 11);
        tv.setTypeface(Typeface.DEFAULT_BOLD);
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        lp.topMargin = theme.dp(10);
        lp.bottomMargin = theme.dp(6);
        tv.setLayoutParams(lp);
        return tv;
    }

    private TextView buildChip(String text, boolean active, int accent) {
        TextView tv = new TextView(hostActivity);
        tv.setText(text);
        tv.setGravity(Gravity.CENTER);
        tv.setTextSize(TypedValue.COMPLEX_UNIT_SP, 11.5f);
        tv.setTypeface(Typeface.DEFAULT_BOLD);
        styleChip(tv, active, accent);
        return tv;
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

    private static void recycleSafely(Bitmap bmp) {
        if (bmp != null && !bmp.isRecycled()) {
            bmp.recycle();
        }
    }

    private void notifyChanged() {
        if (onChanged != null) {
            onChanged.run();
        }
    }
}
