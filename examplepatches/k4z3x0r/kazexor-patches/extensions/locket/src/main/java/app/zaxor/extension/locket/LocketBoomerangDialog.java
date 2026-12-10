/*
 * KazeXor Patches — Copyright (C) 2026 k4z3x0r (https://github.com/k4z3x0r/kazexor-patches)
 * SPDX-License-Identifier: GPL-3.0-or-later
 *
 * Subject to GPL-3.0 Section 7(b) & 7(c) additional terms in NOTICE:
 * Any redistribution, fork, or derivative work MUST preserve this notice
 * and visibly credit https://github.com/k4z3x0r/kazexor-patches.
 */
// extensions/locket/src/main/java/app/zaxor/extension/locket/LocketBoomerangDialog.java
// Java / Android API 26+ / Studio #26: Boomerang & Photo-to-Video Slideshow Reel Studio (Hardware H.264)

package app.zaxor.extension.locket;

import android.app.Activity;
import android.app.Dialog;
import android.content.Intent;
import android.graphics.Bitmap;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.net.Uri;
import android.os.Build;
import android.util.TypedValue;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.view.Window;
import android.view.WindowInsets;
import android.widget.FrameLayout;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;
import android.widget.Toast;

import java.io.File;
import java.io.FileOutputStream;
import java.io.InputStream;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

/**
 * Interactive Studio #26 for creating Photo-to-Video Slideshow Reels (2–5 photos, Ken Burns /
 * Crossfade / Polaroid Flip / Film Flash) and smooth Forward-&gt;Reverse Video Boomerangs exported
 * as hardware H.264 MP4 files straight to {@code Movies/Locket}.
 */
final class LocketBoomerangDialog extends Dialog {

    private static final int[] DURATIONS = {3, 5, 8};

    private final Activity hostActivity;
    private final LocketTheme theme;
    private final Runnable onChanged;
    private final ExecutorService worker = Executors.newSingleThreadExecutor();
    private final List<File> stagedPhotos = new ArrayList<>();

    private String selectedStyle;
    private int selectedDurationSec;
    private TextView statusLabel;
    private TextView photoCountLabel;
    private volatile boolean encoding;
    private volatile boolean stopped;

    LocketBoomerangDialog(Activity activity, LocketTheme theme, Runnable onChanged) {
        super(activity, android.R.style.Theme_Translucent_NoTitleBar);
        this.hostActivity = activity;
        this.theme = theme;
        this.onChanged = onChanged;
        this.selectedStyle = LocketReelEncoder.normalizeMotionStyle(
                LocketPatchesSettings.getOptionString(LocketPatchOption.REEL_MOTION_STYLE));
        this.selectedDurationSec = Math.max(3, Math.min(8,
                LocketPatchesSettings.getOptionInt(LocketPatchOption.REEL_CLIP_DURATION_SEC)));
        requestWindowFeature(Window.FEATURE_NO_TITLE);
        setCanceledOnTouchOutside(true);
        buildUi();
    }

    @Override
    protected void onStart() {
        super.onStart();
        LocketSheetComponents.configureEdgeToEdgeWindow(this, true);
    }

    @Override
    protected void onStop() {
        stopped = true;
        worker.shutdown();
        if (!encoding) {
            cleanupStagedFiles();
        }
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

        LinearLayout header = new LinearLayout(hostActivity);
        header.setOrientation(LinearLayout.HORIZONTAL);
        header.setGravity(Gravity.CENTER_VERTICAL);
        header.setPadding(theme.dp(20), theme.dp(4), theme.dp(16), theme.dp(8));

        TextView title = new TextView(hostActivity);
        title.setText(LocketI18n.tr("🎞️ Studio Boomerang & Video Slideshow", "🎞️ Boomerang & Photo Reel Studio"));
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
        final int baseBottomPad = theme.dp(34);
        body.setPadding(theme.dp(18), theme.dp(6), theme.dp(18), baseBottomPad);
        sheet.setOnApplyWindowInsetsListener((v, insets) -> {
            int bottomInset = Build.VERSION.SDK_INT >= 30
                    ? insets.getInsets(WindowInsets.Type.navigationBars() | WindowInsets.Type.ime()).bottom
                    : insets.getSystemWindowInsetBottom();
            body.setPadding(theme.dp(18), theme.dp(6), theme.dp(18), baseBottomPad + bottomInset);
            return insets;
        });

        statusLabel = new TextView(hostActivity);
        statusLabel.setText(LocketI18n.tr(
                "Xuất video vuông 720×720 H.264 siêu nét (<10 MB) vào Movies/Locket để đăng thẳng lên Locket.",
                "Exports crisp 720×720 H.264 MP4 clips (<10 MB) straight to Movies/Locket for gallery upload."
        ));
        statusLabel.setTextColor(LocketTheme.COLOR_WHITE_60);
        statusLabel.setTextSize(TypedValue.COMPLEX_UNIT_SP, 12.5f);
        LinearLayout.LayoutParams slp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        slp.bottomMargin = theme.dp(12);
        body.addView(statusLabel, slp);

        // Card 1: Photo-to-Video Slideshow
        LinearLayout slideCard = buildCard();
        TextView scHdr = buildCardTitle(LocketI18n.tr("1. GHÉP 2–5 ẢNH THÀNH VIDEO SLIDESHOW", "1. PHOTO-TO-VIDEO SLIDESHOW REEL"));
        slideCard.addView(scHdr);

        photoCountLabel = new TextView(hostActivity);
        photoCountLabel.setText(LocketI18n.tr("Đã chọn: 0/5 ảnh", "Selected: 0/5 photos"));
        photoCountLabel.setTextColor(accent);
        photoCountLabel.setTextSize(TypedValue.COMPLEX_UNIT_SP, 13f);
        photoCountLabel.setTypeface(Typeface.DEFAULT_BOLD);
        LinearLayout.LayoutParams pclp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        pclp.bottomMargin = theme.dp(8);
        slideCard.addView(photoCountLabel, pclp);

        // Motion style chips
        final TextView[] styleBtns = new TextView[LocketReelEncoder.MOTION_STYLES.length];
        LinearLayout styleRow1 = new LinearLayout(hostActivity);
        styleRow1.setOrientation(LinearLayout.HORIZONTAL);
        LinearLayout styleRow2 = new LinearLayout(hostActivity);
        styleRow2.setOrientation(LinearLayout.HORIZONTAL);
        for (int i = 0; i < LocketReelEncoder.MOTION_STYLES.length; i++) {
            final int idx = i;
            final String st = LocketReelEncoder.MOTION_STYLES[i];
            TextView b = new TextView(hostActivity);
            b.setText(labelForStyle(st));
            b.setTextSize(TypedValue.COMPLEX_UNIT_SP, 12f);
            b.setTypeface(Typeface.DEFAULT_BOLD);
            b.setGravity(Gravity.CENTER);
            b.setPadding(theme.dp(8), theme.dp(8), theme.dp(8), theme.dp(8));
            styleBtns[idx] = b;
            b.setOnClickListener(v -> {
                selectedStyle = st;
                LocketPatchesSettings.setOptionString(hostActivity, LocketPatchOption.REEL_MOTION_STYLE, st);
                updateChips(styleBtns, LocketReelEncoder.MOTION_STYLES, selectedStyle, accent);
                if (onChanged != null) onChanged.run();
            });
            LinearLayout.LayoutParams blp = new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f);
            if (i % 2 == 0) blp.rightMargin = theme.dp(6);
            blp.bottomMargin = theme.dp(6);
            (i < 2 ? styleRow1 : styleRow2).addView(b, blp);
        }
        updateChips(styleBtns, LocketReelEncoder.MOTION_STYLES, selectedStyle, accent);
        slideCard.addView(styleRow1);
        slideCard.addView(styleRow2);

        // Duration chips
        LinearLayout durRow = new LinearLayout(hostActivity);
        durRow.setOrientation(LinearLayout.HORIZONTAL);
        final TextView[] durBtns = new TextView[DURATIONS.length];
        for (int i = 0; i < DURATIONS.length; i++) {
            final int sec = DURATIONS[i];
            TextView b = new TextView(hostActivity);
            b.setText(sec + "s");
            b.setTextSize(TypedValue.COMPLEX_UNIT_SP, 12.5f);
            b.setTypeface(Typeface.DEFAULT_BOLD);
            b.setGravity(Gravity.CENTER);
            b.setPadding(theme.dp(8), theme.dp(7), theme.dp(8), theme.dp(7));
            durBtns[i] = b;
            b.setOnClickListener(v -> {
                selectedDurationSec = sec;
                LocketPatchesSettings.setOptionInt(hostActivity, LocketPatchOption.REEL_CLIP_DURATION_SEC, sec);
                updateDurChips(durBtns, accent);
                if (onChanged != null) onChanged.run();
            });
            LinearLayout.LayoutParams blp = new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f);
            if (i < DURATIONS.length - 1) blp.rightMargin = theme.dp(6);
            durRow.addView(b, blp);
        }
        updateDurChips(durBtns, accent);
        LinearLayout.LayoutParams drlp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        drlp.bottomMargin = theme.dp(10);
        slideCard.addView(durRow, drlp);

        LinearLayout slideBtns = new LinearLayout(hostActivity);
        slideBtns.setOrientation(LinearLayout.HORIZONTAL);
        TextView addPhotoBtn = buildActionBtn(LocketI18n.tr("+ Thêm ảnh", "+ Add Photo"), 0xFF2D2D38, Color.WHITE);
        addPhotoBtn.setOnClickListener(v -> pickPhotoForSlideshow());
        LinearLayout.LayoutParams aplp = new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f);
        aplp.rightMargin = theme.dp(8);
        slideBtns.addView(addPhotoBtn, aplp);

        TextView renderReelBtn = buildActionBtn(LocketI18n.tr("Xuất Video Reel", "Export MP4 Reel"), accent, Color.BLACK);
        renderReelBtn.setOnClickListener(v -> exportSlideshowAsync());
        slideBtns.addView(renderReelBtn, new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1.25f));
        slideCard.addView(slideBtns);

        LinearLayout.LayoutParams sclp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        sclp.bottomMargin = theme.dp(12);
        body.addView(slideCard, sclp);

        // Card 2: Video Boomerang
        LinearLayout boomCard = buildCard();
        boomCard.addView(buildCardTitle(LocketI18n.tr("2. TẠO VIDEO BOOMERANG XUÔI ↔ NGƯỢC", "2. VIDEO BOOMERANG LOOP CREATOR")));
        TextView boomDesc = new TextView(hostActivity);
        boomDesc.setText(LocketI18n.tr(
                "Chọn 1 đoạn video ngắn từ thư viện để tạo vòng lặp Boomerang chạy xuôi rồi đảo ngược mượt mà.",
                "Pick any short video from gallery to generate a smooth Forward -> Reverse Boomerang loop MP4."));
        boomDesc.setTextColor(LocketTheme.COLOR_WHITE_60);
        boomDesc.setTextSize(TypedValue.COMPLEX_UNIT_SP, 12f);
        LinearLayout.LayoutParams bdlp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        bdlp.bottomMargin = theme.dp(10);
        boomCard.addView(boomDesc, bdlp);

        TextView pickVidBtn = buildActionBtn(
                LocketI18n.tr("🎬 Chọn Video & Tạo Boomerang", "🎬 Pick Video & Create Boomerang"),
                accent, Color.BLACK);
        pickVidBtn.setOnClickListener(v -> pickVideoForBoomerang());
        boomCard.addView(pickVidBtn);
        body.addView(boomCard);

        scroll.addView(body);
        sheet.addView(scroll);
        setContentView(backdrop);
        LocketPatchesEntry.registerDialog(this);
    }

    private LinearLayout buildCard() {
        LinearLayout card = new LinearLayout(hostActivity);
        card.setOrientation(LinearLayout.VERTICAL);
        card.setPadding(theme.dp(14), theme.dp(12), theme.dp(14), theme.dp(14));
        GradientDrawable bg = new GradientDrawable();
        bg.setColor(0xFF212129);
        bg.setCornerRadius(theme.dp(16));
        card.setBackground(bg);
        return card;
    }

    private TextView buildCardTitle(String text) {
        TextView tv = new TextView(hostActivity);
        tv.setText(text);
        tv.setTextColor(LocketTheme.COLOR_WHITE_60);
        tv.setTextSize(TypedValue.COMPLEX_UNIT_SP, 11f);
        tv.setTypeface(Typeface.DEFAULT_BOLD);
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        lp.bottomMargin = theme.dp(6);
        tv.setLayoutParams(lp);
        return tv;
    }

    private TextView buildActionBtn(String text, int bgColor, int txtColor) {
        TextView btn = new TextView(hostActivity);
        btn.setText(text);
        btn.setTextColor(txtColor);
        btn.setTextSize(TypedValue.COMPLEX_UNIT_SP, 13f);
        btn.setTypeface(Typeface.DEFAULT_BOLD);
        btn.setGravity(Gravity.CENTER);
        btn.setPadding(theme.dp(12), theme.dp(11), theme.dp(12), theme.dp(11));
        GradientDrawable bg = new GradientDrawable();
        bg.setColor(bgColor);
        bg.setCornerRadius(theme.dp(13));
        btn.setBackground(bg);
        return btn;
    }

    private void updateChips(TextView[] btns, String[] ids, String active, int accent) {
        for (int i = 0; i < btns.length; i++) {
            boolean sel = ids[i].equals(active);
            GradientDrawable bg = new GradientDrawable();
            bg.setColor(sel ? ((accent & 0x00FFFFFF) | 0x33000000) : 0xFF2C2C36);
            bg.setCornerRadius(theme.dp(10));
            bg.setStroke(theme.dp(sel ? 2 : 1), sel ? accent : 0x26FFFFFF);
            btns[i].setBackground(bg);
            btns[i].setTextColor(sel ? accent : Color.WHITE);
        }
    }

    private void updateDurChips(TextView[] btns, int accent) {
        for (int i = 0; i < btns.length; i++) {
            boolean sel = DURATIONS[i] == selectedDurationSec;
            GradientDrawable bg = new GradientDrawable();
            bg.setColor(sel ? ((accent & 0x00FFFFFF) | 0x33000000) : 0xFF2C2C36);
            bg.setCornerRadius(theme.dp(10));
            bg.setStroke(theme.dp(sel ? 2 : 1), sel ? accent : 0x26FFFFFF);
            btns[i].setBackground(bg);
            btns[i].setTextColor(sel ? accent : Color.WHITE);
        }
    }

    private static String labelForStyle(String st) {
        switch (st) {
            case LocketReelEncoder.STYLE_CROSSFADE: return LocketI18n.tr("Chuyển mờ êm", "Crossfade");
            case LocketReelEncoder.STYLE_POLAROID_FLIP: return LocketI18n.tr("Lật Polaroid", "Polaroid Flip");
            case LocketReelEncoder.STYLE_FILM_FLASH: return LocketI18n.tr("Chớp phim", "Film Flash");
            default: return LocketI18n.tr("Zoom Ken Burns", "Ken Burns");
        }
    }

    private void pickPhotoForSlideshow() {
        if (encoding || stopped || worker.isShutdown()) return;
        if (stagedPhotos.size() >= 5) {
            Toast.makeText(hostActivity, LocketI18n.tr("Tối đa 5 ảnh cho mỗi Reel", "Max 5 photos per Reel"), Toast.LENGTH_SHORT).show();
            return;
        }
        Intent intent = new Intent(Intent.ACTION_OPEN_DOCUMENT);
        intent.addCategory(Intent.CATEGORY_OPENABLE);
        intent.addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION);
        intent.setType("image/*");
        LocketResultActivity.launch(hostActivity, intent, (code, data) -> {
            if (stopped || worker.isShutdown() || code != Activity.RESULT_OK || data == null || data.getData() == null) return;
            final InputStream openedIn;
            try {
                openedIn = hostActivity.getContentResolver().openInputStream(data.getData());
            } catch (Throwable ignored) {
                return;
            }
            if (openedIn == null) return;
            final String tmpName = "reel_img_" + System.nanoTime() + ".jpg";
            worker.execute(() -> {
                File staged = copyStreamToCache(openedIn, tmpName, 24L * 1024L * 1024L);
                if (staged == null) return;
                hostActivity.runOnUiThread(() -> {
                    if (stopped || !isShowing() || hostActivity.isFinishing() || hostActivity.isDestroyed()) {
                        //noinspection ResultOfMethodCallIgnored
                        staged.delete();
                        return;
                    }
                    if (stagedPhotos.size() >= 5) {
                        //noinspection ResultOfMethodCallIgnored
                        staged.delete();
                        return;
                    }
                    stagedPhotos.add(staged);
                    photoCountLabel.setText(LocketI18n.tr("Đã chọn: " + stagedPhotos.size() + "/5 ảnh",
                            "Selected: " + stagedPhotos.size() + "/5 photos"));
                });
            });
        });
    }

    private void exportSlideshowAsync() {
        if (encoding || stopped || worker.isShutdown()) return;
        if (stagedPhotos.size() < 2) {
            Toast.makeText(hostActivity,
                    LocketI18n.tr("Vui lòng chọn ít nhất 2 ảnh!", "Please add at least 2 photos!"),
                    Toast.LENGTH_SHORT).show();
            return;
        }
        encoding = true;
        final List<File> copyFiles = new ArrayList<>(stagedPhotos);
        statusLabel.setText(LocketI18n.tr("Đang mã hóa video H.264... 0%", "Encoding H.264 reel... 0%"));
        worker.execute(() -> {
            List<Bitmap> bmps = new ArrayList<>();
            try {
                for (File f : copyFiles) {
                    Bitmap b = LocketBitmapLoader.decodeOriented(f, 960);
                    if (b != null) bmps.add(b);
                }
                String out = LocketReelEncoder.encodeSlideshowReel(
                        hostActivity, bmps, selectedStyle, selectedDurationSec,
                        pct -> hostActivity.runOnUiThread(() -> {
                            if (!stopped && isShowing() && !hostActivity.isFinishing() && !hostActivity.isDestroyed()) {
                                statusLabel.setText(LocketI18n.tr("Đang xuất Reel... " + pct + "%", "Encoding Reel... " + pct + "%"));
                            }
                        }));
                hostActivity.runOnUiThread(() -> {
                    encoding = false;
                    if (stopped) {
                        cleanupStagedFiles();
                        return;
                    }
                    if (!hostActivity.isFinishing() && !hostActivity.isDestroyed()) {
                        Toast.makeText(hostActivity, LocketI18n.tr("Đã xuất Reel: " + out, "Exported Reel: " + out), Toast.LENGTH_LONG).show();
                        if (isShowing()) dismiss();
                    }
                });
            } catch (Throwable t) {
                hostActivity.runOnUiThread(() -> {
                    encoding = false;
                    if (stopped) {
                        cleanupStagedFiles();
                        return;
                    }
                    if (isShowing() && !hostActivity.isFinishing() && !hostActivity.isDestroyed()) {
                        statusLabel.setText(LocketI18n.tr("Lỗi: " + t.getMessage(), "Error: " + t.getMessage()));
                    }
                });
            } finally {
                for (Bitmap b : bmps) if (!b.isRecycled()) b.recycle();
                if (stopped) {
                    for (File f : copyFiles) {
                        //noinspection ResultOfMethodCallIgnored
                        f.delete();
                    }
                }
            }
        });
    }

    private void pickVideoForBoomerang() {
        if (encoding || stopped || worker.isShutdown()) return;
        Intent intent = new Intent(Intent.ACTION_OPEN_DOCUMENT);
        intent.addCategory(Intent.CATEGORY_OPENABLE);
        intent.addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION);
        intent.setType("video/*");
        LocketResultActivity.launch(hostActivity, intent, (code, data) -> {
            if (stopped || worker.isShutdown() || code != Activity.RESULT_OK || data == null || data.getData() == null) return;
            // Open SAF InputStream synchronously before LocketResultActivity finishes (Android 15 safe).
            final InputStream openedIn;
            try {
                openedIn = hostActivity.getContentResolver().openInputStream(data.getData());
            } catch (Throwable t) {
                hostActivity.runOnUiThread(() -> {
                    if (!hostActivity.isFinishing() && !hostActivity.isDestroyed()) {
                        statusLabel.setText(LocketI18n.tr("Không đọc được video: " + t.getMessage(), "Cannot read video: " + t.getMessage()));
                    }
                });
                return;
            }
            if (openedIn == null) return;
            encoding = true;
            hostActivity.runOnUiThread(() -> {
                if (!stopped && isShowing()) {
                    statusLabel.setText(LocketI18n.tr("Đang tạo Boomerang... 0%", "Creating Boomerang... 0%"));
                }
            });
            worker.execute(() -> {
                File tmpVid = null;
                try {
                    tmpVid = copyStreamToCache(openedIn, "boom_src_" + System.nanoTime() + ".mp4", 48L * 1024L * 1024L);
                    if (tmpVid == null) {
                        throw new java.io.IOException("Video exceeds 48 MB limit or could not be staged");
                    }
                    String out = LocketReelEncoder.encodeBoomerangFromVideo(
                            hostActivity, Uri.fromFile(tmpVid),
                            pct -> hostActivity.runOnUiThread(() -> {
                                if (!stopped && isShowing() && !hostActivity.isFinishing() && !hostActivity.isDestroyed()) {
                                    statusLabel.setText(LocketI18n.tr("Đang xử lý Boomerang... " + pct + "%", "Building Boomerang... " + pct + "%"));
                                }
                            }));
                    hostActivity.runOnUiThread(() -> {
                        encoding = false;
                        if (!stopped && !hostActivity.isFinishing() && !hostActivity.isDestroyed()) {
                            Toast.makeText(hostActivity, LocketI18n.tr("Đã xuất Boomerang: " + out, "Saved Boomerang: " + out), Toast.LENGTH_LONG).show();
                            if (isShowing()) dismiss();
                        }
                    });
                } catch (Throwable t) {
                    hostActivity.runOnUiThread(() -> {
                        encoding = false;
                        if (!stopped && isShowing() && !hostActivity.isFinishing() && !hostActivity.isDestroyed()) {
                            statusLabel.setText(LocketI18n.tr("Lỗi Boomerang: " + t.getMessage(), "Boomerang failed: " + t.getMessage()));
                        }
                    });
                } finally {
                    if (tmpVid != null) {
                        //noinspection ResultOfMethodCallIgnored
                        tmpVid.delete();
                    }
                }
            });
        });
    }

    private File copyStreamToCache(InputStream in, String name, long maxBytes) {
        File f = new File(hostActivity.getCacheDir(), name);
        try (InputStream src = in; FileOutputStream out = new FileOutputStream(f)) {
            byte[] buf = new byte[16384];
            long total = 0L;
            int n;
            while ((n = src.read(buf)) > 0) {
                total += n;
                if (total > maxBytes) {
                    throw new java.io.IOException("File exceeds cache limit");
                }
                out.write(buf, 0, n);
            }
            out.flush();
            return f;
        } catch (Throwable ignored) {
            //noinspection ResultOfMethodCallIgnored
            f.delete();
            return null;
        }
    }

    private void cleanupStagedFiles() {
        for (File f : stagedPhotos) {
            try {
                //noinspection ResultOfMethodCallIgnored
                f.delete();
            } catch (Throwable ignored) {
            }
        }
        stagedPhotos.clear();
    }
}
