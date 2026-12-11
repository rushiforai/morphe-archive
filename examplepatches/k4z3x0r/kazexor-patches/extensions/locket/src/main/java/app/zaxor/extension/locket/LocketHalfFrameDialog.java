/*
 * KazeXor Patches — Copyright (C) 2026 k4z3x0r (https://github.com/k4z3x0r/kazexor-patches)
 * SPDX-License-Identifier: GPL-3.0-or-later
 *
 * Subject to GPL-3.0 Section 7(b) & 7(c) additional terms in NOTICE:
 * Any redistribution, fork, or derivative work MUST preserve this notice
 * and visibly credit https://github.com/k4z3x0r/kazexor-patches.
 */
// extensions/locket/src/main/java/app/zaxor/extension/locket/LocketHalfFrameDialog.java
// Java / Android API 26+ / Interactive Olympus Pen F 35mm Half-Frame Diptych Studio

package app.zaxor.extension.locket;

import android.app.Activity;
import android.app.AlertDialog;
import android.app.Dialog;
import android.content.Intent;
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
import java.io.InputStream;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.atomic.AtomicInteger;

/**
 * Interactive Studio for Olympus Pen F 35mm Half-Frame Diptych photography: live 1:1 split film
 * preview, Arm 2-Shot Half-Frame live capture toggle, Swap Left↔Right, 3 film-strip styles
 * (Kodak Sprocket / Classic Black / Minimal White), 2-photo SAF picker, and 1080×1080 DCIM export.
 */
final class LocketHalfFrameDialog extends Dialog {

    private static final ExecutorService WORKER = Executors.newSingleThreadExecutor(r -> {
        Thread t = new Thread(r, "ZaxorHalfFrameStudioWorker");
        t.setDaemon(true);
        return t;
    });

    private final Activity hostActivity;
    private final LocketTheme theme;
    private final Runnable onChanged;
    private final Handler mainHandler = new Handler(Looper.getMainLooper());
    private final AtomicInteger renderGen = new AtomicInteger(0);
    private volatile boolean dismissed;
    private boolean userPickedLeft;
    private boolean userPickedRight;

    private String style;
    private boolean swapSides;
    private volatile Bitmap sampleLeft;
    private volatile Bitmap sampleRight;
    private Bitmap previewComposite;

    private ImageView previewView;
    private TextView armBtn;
    private TextView swapBtn;
    private final TextView[] styleBtns = new TextView[3];

    private static final String[] STYLES = {
            LocketHalfFrameEngine.STYLE_KODAK_SPROCKET,
            LocketHalfFrameEngine.STYLE_CLASSIC_BLACK,
            LocketHalfFrameEngine.STYLE_MINIMAL_WHITE,
    };

    LocketHalfFrameDialog(Activity activity, LocketTheme theme, Runnable onChanged) {
        super(activity, android.R.style.Theme_Translucent_NoTitleBar);
        this.hostActivity = activity;
        this.theme = theme;
        this.onChanged = onChanged;
        this.style = LocketHalfFrameEngine.normalizeStyle(
                LocketPatchesSettings.getOptionString(LocketPatchOption.HALF_FRAME_STYLE));
        this.swapSides = LocketPatchesSettings.getOptionBoolean(LocketPatchOption.HALF_FRAME_SWAP_SIDES);
        this.sampleLeft = buildSampleHalf(640, 0xFF1D3557, 0xFF457B9D, "17A • LEFT");
        this.sampleRight = buildSampleHalf(640, 0xFF6B2737, 0xFFE07A5F, "18A • RIGHT");
        requestWindowFeature(Window.FEATURE_NO_TITLE);
        setCanceledOnTouchOutside(true);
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
        sampleLeft = null;
        sampleRight = null;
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
        title.setText(LocketI18n.tr("🎞️ Studio Phim Half-Frame 35mm", "🎞️ 35mm Half-Frame Diptych Studio"));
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
        final int baseBottomPad = theme.dp(36);
        body.setPadding(theme.dp(18), theme.dp(4), theme.dp(18), baseBottomPad);
        sheet.setOnApplyWindowInsetsListener((v, insets) -> {
            int bottomInset = Build.VERSION.SDK_INT >= 30
                    ? insets.getInsets(WindowInsets.Type.navigationBars()).bottom
                    : insets.getSystemWindowInsetBottom();
            body.setPadding(theme.dp(18), theme.dp(4), theme.dp(18), baseBottomPad + bottomInset);
            return insets;
        });

        // 1. Live Square Diptych Preview
        previewView = new ImageView(hostActivity);
        previewView.setScaleType(ImageView.ScaleType.FIT_CENTER);
        previewView.setAdjustViewBounds(true);
        LinearLayout.LayoutParams pvp = new LinearLayout.LayoutParams(theme.dp(214), theme.dp(214));
        pvp.gravity = Gravity.CENTER_HORIZONTAL;
        pvp.bottomMargin = theme.dp(12);
        body.addView(previewView, pvp);

        // 2. Arm 2-Shot + Swap
        LinearLayout topRow = new LinearLayout(hostActivity);
        topRow.setOrientation(LinearLayout.HORIZONTAL);

        armBtn = buildChip("", LocketHalfFrameEngine.isArmed(), accent);
        armBtn.setOnClickListener(v -> {
            boolean next = !LocketHalfFrameEngine.isArmed();
            LocketHalfFrameEngine.setArmed(next);
            refreshArmAndSwap(accent);
            Toast.makeText(hostActivity,
                    next
                            ? LocketI18n.tr("🎞️ Đã bật Half-Frame 2 bước! Chụp 2 tấm liên tiếp trên camera",
                                    "🎞️ Half-Frame armed! Snap 2 photos in a row")
                            : LocketI18n.tr("Đã tắt chụp Half-Frame 2 bước", "Half-Frame live mode disarmed"),
                    Toast.LENGTH_SHORT).show();
            notifyChanged();
        });
        LinearLayout.LayoutParams al1 = new LinearLayout.LayoutParams(0, theme.dp(40), 1.35f);
        al1.rightMargin = theme.dp(6);
        topRow.addView(armBtn, al1);

        swapBtn = buildChip("", swapSides, accent);
        swapBtn.setOnClickListener(v -> {
            swapSides = !swapSides;
            LocketPatchesSettings.setOptionBoolean(hostActivity, LocketPatchOption.HALF_FRAME_SWAP_SIDES, swapSides);
            refreshArmAndSwap(accent);
            renderPreview();
            notifyChanged();
        });
        LinearLayout.LayoutParams al2 = new LinearLayout.LayoutParams(0, theme.dp(40), 1f);
        al2.leftMargin = theme.dp(6);
        topRow.addView(swapBtn, al2);
        LinearLayout.LayoutParams trlp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        trlp.bottomMargin = theme.dp(14);
        body.addView(topRow, trlp);

        // 3. Film Style Selector
        body.addView(buildSectionLabel(LocketI18n.tr("KIỂU DẢI PHIM 35MM", "35MM FILM STRIP STYLE")));
        LinearLayout styleRow = new LinearLayout(hostActivity);
        styleRow.setOrientation(LinearLayout.HORIZONTAL);
        String[] styleLabels = {
                LocketI18n.tr("Kodak 35mm", "Kodak Sprocket"),
                LocketI18n.tr("Đen Cổ Điển", "Classic Black"),
                LocketI18n.tr("Trắng Tối Giản", "Minimal White"),
        };
        for (int i = 0; i < STYLES.length; i++) {
            final String sVal = STYLES[i];
            TextView chip = buildChip(styleLabels[i], sVal.equals(style), accent);
            styleBtns[i] = chip;
            chip.setOnClickListener(v -> {
                style = sVal;
                LocketPatchesSettings.setOptionString(hostActivity, LocketPatchOption.HALF_FRAME_STYLE, sVal);
                refreshStyles(accent);
                renderPreview();
                notifyChanged();
            });
            LinearLayout.LayoutParams slp = new LinearLayout.LayoutParams(0, theme.dp(38), 1f);
            if (i > 0) slp.leftMargin = theme.dp(6);
            styleRow.addView(chip, slp);
        }
        LinearLayout.LayoutParams srlp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        srlp.bottomMargin = theme.dp(14);
        body.addView(styleRow, srlp);

        // 4. Pick 2 Gallery Photos
        body.addView(buildSectionLabel(LocketI18n.tr("GHÉP 2 ẢNH TỪ THƯ VIỆN (STUDIO)", "COMPOSE 2 GALLERY PHOTOS")));
        LinearLayout pickRow = new LinearLayout(hostActivity);
        pickRow.setOrientation(LinearLayout.HORIZONTAL);

        TextView pickLeft = buildChip(LocketI18n.tr("🖼️ Ảnh Trái (17A)", "🖼️ Left Shot (17A)"), false, accent);
        pickLeft.setOnClickListener(v -> pickPhotoViaSaf(true));
        LinearLayout.LayoutParams pl1 = new LinearLayout.LayoutParams(0, theme.dp(40), 1f);
        pl1.rightMargin = theme.dp(6);
        pickRow.addView(pickLeft, pl1);

        TextView pickRight = buildChip(LocketI18n.tr("🖼️ Ảnh Phải (18A)", "🖼️ Right Shot (18A)"), false, accent);
        pickRight.setOnClickListener(v -> pickPhotoViaSaf(false));
        LinearLayout.LayoutParams pl2 = new LinearLayout.LayoutParams(0, theme.dp(40), 1f);
        pl2.leftMargin = theme.dp(6);
        pickRow.addView(pickRight, pl2);

        LinearLayout.LayoutParams prlp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        prlp.bottomMargin = theme.dp(14);
        body.addView(pickRow, prlp);

        // 5. Export 1080x1080 button
        TextView exportBtn = new TextView(hostActivity);
        exportBtn.setText(LocketI18n.tr("💾 Xuất Half-Frame 1080×1080 → DCIM/Locket",
                "💾 Export 1080×1080 Half-Frame → DCIM/Locket"));
        exportBtn.setTextColor(Color.BLACK);
        exportBtn.setTextSize(TypedValue.COMPLEX_UNIT_SP, 14);
        exportBtn.setTypeface(Typeface.DEFAULT_BOLD);
        exportBtn.setGravity(Gravity.CENTER);
        GradientDrawable eBg = new GradientDrawable();
        eBg.setColor(accent);
        eBg.setCornerRadius(theme.dp(16));
        exportBtn.setBackground(eBg);
        exportBtn.setOnClickListener(v -> exportHalfFrame());
        body.addView(exportBtn, new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, theme.dp(46)));

        scroll.addView(body);
        sheet.addView(scroll, new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));
        setContentView(backdrop);
        refreshArmAndSwap(accent);
    }

    private void pickPhotoViaSaf(final boolean isLeft) {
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
                Toast.makeText(hostActivity,
                        LocketI18n.tr("Không đọc được ảnh đã chọn", "Could not decode image"),
                        Toast.LENGTH_SHORT).show();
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
                        Toast.makeText(hostActivity,
                                LocketI18n.tr("Không đọc được ảnh đã chọn", "Could not decode image"),
                                Toast.LENGTH_SHORT).show();
                        return;
                    }
                    if (isLeft) {
                        sampleLeft = result;
                        userPickedLeft = true;
                    } else {
                        sampleRight = result;
                        userPickedRight = true;
                    }
                    renderPreview();
                });
            });
        });
    }

    private File stageUriToTempFile(Uri uri) {
        try {
            File dir = new File(hostActivity.getCacheDir(), "zaxor_halfframe");
            if (!dir.exists()) {
                //noinspection ResultOfMethodCallIgnored
                dir.mkdirs();
            }
            File dst = new File(dir, "hf_" + System.currentTimeMillis() + ".img");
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

    private void exportHalfFrame() {
        if (!userPickedLeft && !userPickedRight) {
            app.zaxor.aurora.AuroraComponents.showGlassMessageModal(hostActivity, LocketTheme.brandSpec(hostActivity),
                    LocketI18n.tr("Chưa chọn ảnh thư viện", "Using Placeholder Samples"),
                    LocketI18n.tr("35mm Half-Frame Diptych", "35mm Half-Frame Diptych"),
                    LocketI18n.tr(
                            "Bạn chưa chọn ảnh 17A/18A từ thư viện. Bạn vẫn muốn xuất dải phim mẫu minh họa chứ?",
                            "You haven't picked gallery photos yet. Export the placeholder sample anyway?"),
                    false,
                    LocketI18n.tr("Vẫn xuất", "Export Anyway"), this::exportHalfFrameAsync,
                    LocketI18n.tr("Chọn ảnh trước", "Pick Photos First"), null, null, null);
            return;
        }
        exportHalfFrameAsync();
    }

    private void exportHalfFrameAsync() {
        final Bitmap leftSnap = sampleLeft;
        final Bitmap rightSnap = sampleRight;
        if (leftSnap == null || rightSnap == null) {
            return;
        }
        final String styleSnap = style;
        final boolean swapSnap = swapSides;
        WORKER.execute(() -> {
            Uri saved = null;
            Bitmap out = LocketHalfFrameEngine.composeHalfFrame(leftSnap, rightSnap, styleSnap, swapSnap, 1080);
            if (out != null) {
                try {
                    saved = LocketHalfFrameEngine.exportToGallery(hostActivity, out);
                } finally {
                    recycleSafely(out);
                }
            }
            final Uri finalSaved = saved;
            mainHandler.post(() -> {
                if (!LocketTheme.isActivityAlive(hostActivity)) {
                    return;
                }
                if (finalSaved != null) {
                    LocketPatchesLogger.info("HalfFrame", "Exported Half-Frame Diptych -> " + finalSaved);
                    Toast.makeText(hostActivity,
                            LocketI18n.tr("🎞️ Đã lưu ảnh Half-Frame 1080×1080 vào DCIM/Locket!",
                                    "🎞️ Saved 1080×1080 Half-Frame to DCIM/Locket!"),
                            Toast.LENGTH_SHORT).show();
                } else {
                    Toast.makeText(hostActivity,
                            LocketI18n.tr("Xuất ảnh Half-Frame thất bại", "Half-Frame export failed"),
                            Toast.LENGTH_SHORT).show();
                }
            });
        });
    }

    private void renderPreview() {
        final Bitmap leftSnap = sampleLeft;
        final Bitmap rightSnap = sampleRight;
        if (previewView == null || leftSnap == null || rightSnap == null) {
            return;
        }
        final int gen = renderGen.incrementAndGet();
        final String styleSnap = style;
        final boolean swapSnap = swapSides;
        WORKER.execute(() -> {
            Bitmap scaled = LocketHalfFrameEngine.composeHalfFrame(leftSnap, rightSnap, styleSnap, swapSnap, 512);
            mainHandler.post(() -> {
                if (gen != renderGen.get() || dismissed || !isShowing()
                        || !LocketTheme.isActivityAlive(hostActivity) || previewView == null) {
                    recycleSafely(scaled);
                    return;
                }
                if (scaled != null) {
                    previewView.setImageBitmap(scaled);
                    previewComposite = scaled;
                }
            });
        });
    }

    private void refreshArmAndSwap(int accent) {
        boolean armed = LocketHalfFrameEngine.isArmed();
        styleChip(armBtn, armed, accent);
        armBtn.setText(armed
                ? LocketI18n.tr("🎞️ Đang bật Half-Frame", "🎞️ Half-Frame Armed")
                : LocketI18n.tr("🎞️ Bật chụp 2 bước", "🎞️ Arm 2-Shot Mode"));
        styleChip(swapBtn, swapSides, accent);
        swapBtn.setText(LocketI18n.tr("⇄ Đảo Trái ↔ Phải", "⇄ Swap L ↔ R"));
    }

    private void refreshStyles(int accent) {
        for (int i = 0; i < STYLES.length; i++) {
            styleChip(styleBtns[i], STYLES[i].equals(style), accent);
        }
    }

    private void notifyChanged() {
        if (onChanged != null) {
            onChanged.run();
        }
    }

    private static Bitmap buildSampleHalf(int size, int cTop, int cBot, String caption) {
        Bitmap bmp = Bitmap.createBitmap(size, size, Bitmap.Config.ARGB_8888);
        Canvas c = new Canvas(bmp);
        Paint p = new Paint(Paint.ANTI_ALIAS_FLAG);
        p.setShader(new LinearGradient(0f, 0f, 0f, size, cTop, cBot, Shader.TileMode.CLAMP));
        c.drawRect(0f, 0f, size, size, p);
        Paint tp = new Paint(Paint.ANTI_ALIAS_FLAG);
        tp.setColor(0xDDFFFFFF);
        tp.setTextAlign(Paint.Align.CENTER);
        tp.setTypeface(Typeface.create(Typeface.MONOSPACE, Typeface.BOLD));
        tp.setTextSize(size * 0.068f);
        c.drawText(caption, size / 2f, size * 0.54f, tp);
        return bmp;
    }

    private TextView buildSectionLabel(String text) {
        TextView tv = new TextView(hostActivity);
        tv.setText(text);
        tv.setTextColor(LocketTheme.COLOR_WHITE_60);
        tv.setTextSize(TypedValue.COMPLEX_UNIT_SP, 11);
        tv.setTypeface(Typeface.DEFAULT_BOLD);
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        lp.bottomMargin = theme.dp(6);
        tv.setLayoutParams(lp);
        return tv;
    }

    private TextView buildChip(String text, boolean selected, int accent) {
        TextView tv = new TextView(hostActivity);
        tv.setText(text);
        tv.setGravity(Gravity.CENTER);
        tv.setTextSize(TypedValue.COMPLEX_UNIT_SP, 12);
        tv.setTypeface(Typeface.DEFAULT_BOLD);
        styleChip(tv, selected, accent);
        return tv;
    }

    private void styleChip(TextView tv, boolean selected, int accent) {
        GradientDrawable bg = new GradientDrawable();
        bg.setCornerRadius(theme.dp(12));
        if (selected) {
            bg.setColor(accent);
            tv.setTextColor(Color.BLACK);
        } else {
            bg.setColor(0xFF26262E);
            bg.setStroke(1, 0x33FFFFFF);
            tv.setTextColor(Color.WHITE);
        }
        tv.setBackground(bg);
    }

    private static void recycleSafely(Bitmap bmp) {
        if (bmp != null && !bmp.isRecycled()) {
            bmp.recycle();
        }
    }
}
